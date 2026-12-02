package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.example.model.DownloadStatus
import com.example.model.DownloadedPlaylistFolder
import com.example.model.DownloadedTrack
import com.example.model.Track
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import okhttp3.Request

class OfflineDownloadManager @JvmOverloads constructor(
    private val context: Context,
    private val repository: Any? = null,
    @Suppress("unused") private val storageStore: Any? = null
) {
    private val appContext = context.applicationContext
    private val offlineDir = File(appContext.filesDir, "audio_downloads").apply { if (!exists()) mkdirs() }
    private val metaDir = File(appContext.filesDir, "download_metadata").apply { if (!exists()) mkdirs() }
    private val legacyDir = File(appContext.filesDir, "downloads")
    private val tempDir = File(appContext.filesDir, "temp_cache").apply { if (!exists()) mkdirs() }

    private val downloadSemaphore = Semaphore(2)
    private val fileMutex = Mutex()
    private val json = Json { ignoreUnknownKeys = true }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .connectionPool(ConnectionPool(10, 60, TimeUnit.SECONDS))
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    // Using read-only getters to bypass interface type argument conflicts entirely
    private val _downloadStates = MutableStateFlow(emptyMap<String, DownloadStatus>())
    val downloadStates get() = _downloadStates.asStateFlow()

    private val _downloadProgress = MutableStateFlow(emptyMap<String, Float>())
    val downloadProgress get() = _downloadProgress.asStateFlow()

    private val _downloadedTracks = MutableStateFlow(emptyList<DownloadedTrack>())
    val downloadedTracks get() = _downloadedTracks.asStateFlow()

    private val _downloadedPlaylists = MutableStateFlow(emptyList<DownloadedPlaylistFolder>())
    val downloadedPlaylists get() = _downloadedPlaylists.asStateFlow()

    private val _singleDownloadedTracks = MutableStateFlow(emptyList<DownloadedTrack>())
    val singleDownloadedTracks get() = _singleDownloadedTracks.asStateFlow()

    private val _totalDownloadedBytes = MutableStateFlow(0L)
    val totalDownloadedBytes get() = _totalDownloadedBytes.asStateFlow()

    init {
        migrateLegacyDownloads()
        refreshExistingDownloads()
    }

    private fun migrateLegacyDownloads() {
        try {
            if (legacyDir.exists() && legacyDir.isDirectory) {
                legacyDir.listFiles()?.forEach { file ->
                    val target = File(offlineDir, file.name)
                    if (!target.exists()) {
                        file.renameTo(target)
                    } else {
                        file.delete()
                    }
                }
                legacyDir.deleteRecursively()
            }
        } catch (_: Exception) {
            Log.e("OfflineDownloadManager", "Legacy download migration failed")
        }
    }

    fun refreshExistingDownloads() {
        try {
            val allTracks = mutableListOf<DownloadedTrack>()
            val statesMap = mutableMapOf<String, DownloadStatus>()
            var totalBytes = 0L

            val singleTracksList = mutableListOf<DownloadedTrack>()
            val playlistFoldersList = mutableListOf<DownloadedPlaylistFolder>()

            // 1. Root single tracks
            offlineDir.listFiles()?.forEach { audioFile ->
                if (audioFile.isFile && audioFile.length() > 0L) {
                    val videoId = audioFile.nameWithoutExtension
                    statesMap[videoId] = DownloadStatus.DOWNLOADED
                    totalBytes += audioFile.length()

                    val metaFile = File(metaDir, "$videoId.json")
                    val metadata = if (metaFile.exists()) {
                        try { json.decodeFromString<DownloadedTrack>(metaFile.readText()) } catch (_: Exception) { null }
                    } else null

                    val downloadedTrack = metadata ?: createDownloadedTrack(
                        videoId = videoId,
                        title = "Downloaded Track ($videoId)",
                        artist = "Unknown Artist",
                        duration = 0,
                        thumbnailUrl = "",
                        fileSize = audioFile.length(),
                        timestamp = audioFile.lastModified()
                    )
                    singleTracksList.add(downloadedTrack)
                    allTracks.add(downloadedTrack)
                }
            }

            // 2. Playlist directories
            offlineDir.listFiles()?.forEach { subDir ->
                if (subDir.isDirectory && subDir.name.startsWith("playlist_")) {
                    val cleanId = subDir.name.removePrefix("playlist_")
                    val subMetaDir = File(metaDir, subDir.name)

                    var playlistTitle = "Playlist $cleanId"
                    val infoFile = File(subMetaDir, "playlist_info.json")
                    if (infoFile.exists()) {
                        try {
                            val jsonObj = json.parseToJsonElement(infoFile.readText()) as? kotlinx.serialization.json.JsonObject
                            playlistTitle = jsonObj?.get("title")?.toString()?.removeSurrounding("\"") ?: playlistTitle
                        } catch (_: Exception) {}
                    }

                    val pTracks = mutableListOf<DownloadedTrack>()
                    var pBytes = 0L

                    subDir.listFiles()?.forEach { audioFile ->
                        if (audioFile.isFile && audioFile.length() > 0L) {
                            val videoId = audioFile.nameWithoutExtension
                            statesMap[videoId] = DownloadStatus.DOWNLOADED
                            totalBytes += audioFile.length()
                            pBytes += audioFile.length()

                            val metaFile = File(subMetaDir, "$videoId.json")
                            val metadata = if (metaFile.exists()) {
                                try { json.decodeFromString<DownloadedTrack>(metaFile.readText()) } catch (_: Exception) { null }
                            } else null

                            val downloadedTrack = metadata ?: createDownloadedTrack(
                                videoId = videoId,
                                title = "Downloaded Track ($videoId)",
                                artist = "Unknown Artist",
                                duration = 0,
                                thumbnailUrl = "",
                                fileSize = audioFile.length(),
                                timestamp = audioFile.lastModified()
                            )
                            pTracks.add(downloadedTrack)
                            if (allTracks.none { getDownloadedTrackId(it) == videoId }) {
                                allTracks.add(downloadedTrack)
                            }
                        }
                    }

                    if (pTracks.isNotEmpty()) {
                        pTracks.sortByDescending { getTrackTimestamp(it) }
                        playlistFoldersList.add(
                            DownloadedPlaylistFolder(
                                playlistId = cleanId,
                                title = playlistTitle,
                                tracks = pTracks,
                                totalSizeBytes = pBytes,
                            )
                        )
                    }
                }
            }

            singleTracksList.sortByDescending { getTrackTimestamp(it) }
            allTracks.sortByDescending { getTrackTimestamp(it) }

            _downloadedTracks.value = allTracks
            _singleDownloadedTracks.value = singleTracksList
            _downloadedPlaylists.value = playlistFoldersList
            _downloadStates.value = statesMap
            _totalDownloadedBytes.value = totalBytes
        } catch (e: Exception) {
            Log.e("OfflineDownloadManager", "Failed to refresh existing downloads", e)
        }
    }

    fun getStatus(videoId: String): DownloadStatus =
        _downloadStates.value[videoId] ?: DownloadStatus.NOT_DOWNLOADED

    fun getDownloadedFile(videoId: String): File? {
        val m4aFile = File(offlineDir, "$videoId.m4a")
        if (m4aFile.exists() && m4aFile.length() > 0L) return m4aFile
        val legacyFile = File(offlineDir, videoId)
        if (legacyFile.exists() && legacyFile.length() > 0L) return legacyFile

        offlineDir.listFiles()?.forEach { subDir ->
            if (subDir.isDirectory && subDir.name.startsWith("playlist_")) {
                val subM4a = File(subDir, "$videoId.m4a")
                if (subM4a.exists() && subM4a.length() > 0L) return subM4a
            }
        }
        return null
    }

    private fun getPlaylistOfflineDir(playlistId: String): File {
        val cleanId = playlistId.removePrefix("VL")
        return File(offlineDir, "playlist_$cleanId").apply { if (!exists()) mkdirs() }
    }

    private fun getPlaylistMetaDir(playlistId: String): File {
        val cleanId = playlistId.removePrefix("VL")
        return File(metaDir, "playlist_$cleanId").apply { if (!exists()) mkdirs() }
    }

    suspend fun deletePlaylistDownloads(playlistId: String) = withContext(Dispatchers.IO) {
        try {
            val cleanId = playlistId.removePrefix("VL")
            val pDir = File(offlineDir, "playlist_$cleanId")
            if (pDir.exists()) {
                pDir.deleteRecursively()
            }
            val mDir = File(metaDir, "playlist_$cleanId")
            if (mDir.exists()) {
                mDir.deleteRecursively()
            }
            refreshExistingDownloads()
        } catch (e: Exception) {
            Log.e("OfflineDownloadManager", "Failed to delete playlist downloads for $playlistId", e)
        }
    }

    @JvmOverloads
    fun downloadPlaylist(
        playlistId: String,
        playlistTitle: String = "Playlist ${playlistId.removePrefix("VL")}",
        tracks: List<Track>,
        onProgress: (completed: Int, total: Int) -> Unit = { _, _ -> },
        onComplete: (successCount: Int, failedCount: Int) -> Unit = { _, _ -> }
    ) {
        scope.launch {
            val mDir = getPlaylistMetaDir(playlistId)
            try {
                val infoFile = File(mDir, "playlist_info.json")
                val infoJson = """{"id":"$playlistId","title":"$playlistTitle"}"""
                infoFile.writeText(infoJson)
            } catch (_: Exception) {}

            downloadTracks(tracks, playlistId = playlistId, onProgress = onProgress, onAllComplete = onComplete)
        }
    }

    private suspend fun downloadTrackInternalToDirs(
        track: Track,
        targetOfflineDir: File,
        targetMetaDir: File
    ): Result<Pair<DownloadedTrack, File>> = withContext(Dispatchers.IO) {
        val trackId = getTrackId(track)
        val trackTitle = getTrackTitle(track)
        val trackUrl = getTrackStreamUrl(track)

        if (_downloadStates.value[trackId] == DownloadStatus.DOWNLOADED) {
            val existingFile = File(targetOfflineDir, "$trackId.m4a")
            if (existingFile.exists()) {
                val metaFile = File(targetMetaDir, "$trackId.json")
                val meta = if (metaFile.exists()) runCatching { json.decodeFromString<DownloadedTrack>(metaFile.readText()) }.getOrNull() else null
                val dt = meta ?: createDownloadedTrack(trackId, trackTitle, getTrackArtist(track), getTrackDuration(track), getTrackThumbnail(track), existingFile.length(), System.currentTimeMillis())
                return@withContext Result.success(dt to existingFile)
            }
        }

        downloadSemaphore.withPermit {
            _downloadStates.update { map -> map + (trackId to DownloadStatus.DOWNLOADING) }
            _downloadProgress.update { map -> map + (trackId to 0f) }

            var attempt = 0
            val maxAttempts = 3
            var lastException: Throwable? = null

            while (attempt < maxAttempts) {
                attempt++
                val targetFile = File(targetOfflineDir, "$trackId.m4a")
                val tempFile = File(tempDir, "$trackId.tmp")

                try {
                    val streamUrl = trackUrl ?: run {
                        throw IOException("No audio stream URL available for track")
                    }

                    val headRequest = Request.Builder().url(streamUrl).head().build()
                    val totalLength = httpClient.newCall(headRequest).execute().use { res ->
                        res.header("Content-Length")?.toLongOrNull() ?: 0L
                    }

                    val chunkSize = 1_048_576L
                    var downloadedBytes = 0L
                    tempFile.delete()

                    FileOutputStream(tempFile, true).use { output ->
                        while (totalLength <= 0L || downloadedBytes < totalLength) {
                            val endRange = if (totalLength > 0L) {
                                minOf(downloadedBytes + chunkSize - 1L, totalLength - 1L)
                            } else {
                                downloadedBytes + chunkSize - 1L
                            }

                            val chunkRequest = Request.Builder()
                                .url(streamUrl)
                                .header("Range", "bytes=$downloadedBytes-$endRange")
                                .get()
                                .build()

                            httpClient.newCall(chunkRequest).execute().use { response ->
                                if (!response.isSuccessful && response.code != 206 && response.code != 200) {
                                    error("Chunk download failed with HTTP ${response.code}")
                                }

                                val body = response.body ?: error("Empty response body")
                                body.byteStream().use { input ->
                                    val buffer = ByteArray(64 * 1024)
                                    var read: Int
                                    while (input.read(buffer).also { read = it } != -1) {
                                        output.write(buffer, 0, read)
                                        downloadedBytes += read

                                        if (totalLength > 0L) {
                                            val progress = (downloadedBytes.toFloat() / totalLength.toFloat()).coerceIn(0f, 0.99f)
                                            _downloadProgress.update { map -> map + (trackId to progress) }
                                        }
                                    }
                                }
                            }

                            if (totalLength <= 0L || downloadedBytes >= totalLength) break
                        }
                        output.flush()
                    }

                    fileMutex.withAction {
                        if (targetFile.exists()) targetFile.delete()
                        tempFile.renameTo(targetFile)
                    }

                    val downloadedTrack = createDownloadedTrack(
                        videoId = trackId,
                        title = trackTitle,
                        artist = getTrackArtist(track),
                        duration = getTrackDuration(track),
                        thumbnailUrl = getTrackThumbnail(track),
                        fileSize = targetFile.length(),
                        timestamp = System.currentTimeMillis()
                    )

                    val metaFile = File(targetMetaDir, "$trackId.json")
                    metaFile.writeText(json.encodeToString(DownloadedTrack.serializer(), downloadedTrack))

                    return@withContext Result.success(downloadedTrack to targetFile)
                } catch (e: Exception) {
                    lastException = e
                    Log.w("OfflineDownloadManager", "Attempt $attempt failed for $trackTitle: ${e.message}")
                    if (attempt < maxAttempts) {
                        delay((2000L * attempt).milliseconds)
                    }
                }
            }

            _downloadStates.update { map -> map + (trackId to DownloadStatus.FAILED) }
            _downloadProgress.update { map -> map.filterKeys { it != trackId } }
            return@withContext Result.failure(lastException ?: IOException("Download failed after $maxAttempts attempts"))
        }
    }

    private suspend fun getTrackStreamUrl(track: Track): String? {
        return try {
            val repo = repository as? InnerTubeRepository ?: return null
            val stream = repo.resolveAudioStream(track.videoId)
            stream.audioUrl
        } catch (e: Exception) {
            Log.e("OfflineDownloadManager", "Failed to resolve audio stream for ${track.videoId}", e)
            null
        }
    }

    fun downloadTrack(track: Track, playlistId: String? = null, onComplete: (Result<File>) -> Unit) {
        scope.launch {
            val trackId = getTrackId(track)
            val pDir = if (playlistId != null) getPlaylistOfflineDir(playlistId) else offlineDir
            val mDir = if (playlistId != null) getPlaylistMetaDir(playlistId) else metaDir
            val result = downloadTrackInternalToDirs(track, pDir, mDir)
            if (result.isSuccess) {
                val (_, targetFile) = result.getOrThrow()
                _downloadStates.update { map -> map + (trackId to DownloadStatus.DOWNLOADED) }
                _downloadProgress.update { map -> map + (trackId to 1f) }
                refreshExistingDownloads()
                onComplete(Result.success(targetFile))
            } else {
                onComplete(Result.failure(result.exceptionOrNull() ?: IOException("Download failed")))
            }
        }
    }

    fun downloadTracks(
        tracks: List<Track>,
        playlistId: String? = null,
        onProgress: (completed: Int, total: Int) -> Unit = { _, _ -> },
        onAllComplete: (successCount: Int, failedCount: Int) -> Unit = { _, _ -> }
    ) {
        scope.launch {
            val pDir = if (playlistId != null) getPlaylistOfflineDir(playlistId) else offlineDir
            val mDir = if (playlistId != null) getPlaylistMetaDir(playlistId) else metaDir
            val tracksToDownload = tracks.filter { 
                val videoId = getTrackId(it)
                val targetFile = File(pDir, "$videoId.m4a")
                !targetFile.exists() || targetFile.length() == 0L
            }
            var successCount = 0
            var failedCount = 0
            var completedCount = 0
            val total = tracksToDownload.size

            for (track in tracksToDownload) {
                val trackId = getTrackId(track)
                val result = downloadTrackInternalToDirs(track, pDir, mDir)
                if (result.isSuccess) {
                    _downloadStates.update { map -> map + (trackId to DownloadStatus.DOWNLOADED) }
                    _downloadProgress.update { map -> map + (trackId to 1f) }
                    refreshExistingDownloads()
                    successCount++
                } else {
                    failedCount++
                }
                completedCount++
                onProgress(completedCount, total)
            }
            onAllComplete(successCount, failedCount)
        }
    }

    fun removeDownload(videoId: String) {
        try {
            getDownloadedFile(videoId)?.delete()
            File(metaDir, "$videoId.json").delete()
            File(offlineDir, "$videoId.art").delete()
            metaDir.listFiles()?.forEach { file ->
                if (file.isDirectory && file.name.startsWith("playlist_")) {
                    File(file, "$videoId.json").delete()
                }
            }
            offlineDir.listFiles()?.forEach { file ->
                if (file.isDirectory && file.name.startsWith("playlist_")) {
                    File(file, "$videoId.art").delete()
                }
            }

            _downloadStates.update { map -> map.filterKeys { it != videoId } }
            _downloadProgress.update { map -> map.filterKeys { it != videoId } }
            refreshExistingDownloads()
        } catch (e: Exception) {
            Log.e("OfflineDownloadManager", "Failed to remove download $videoId", e)
        }
    }

    fun deleteAllDownloads() {
        try {
            offlineDir.listFiles()?.forEach { it.delete() }
            metaDir.listFiles()?.forEach { it.delete() }
            legacyDir.listFiles()?.forEach { it.delete() }
            tempDir.listFiles()?.forEach { it.delete() }

            _downloadStates.value = emptyMap()
            _downloadProgress.value = emptyMap()
            _downloadedTracks.value = emptyList()
            _totalDownloadedBytes.value = 0L
        } catch (e: Exception) {
            Log.e("OfflineDownloadManager", "Failed to delete all downloads", e)
        }
    }

    fun calculateCacheSizeBytes(): Long {
        var size = 0L
        try {
            tempDir.listFiles()?.forEach { file ->
                if (file.isFile) size += file.length()
            }
        } catch (_: Exception) {}
        return size
    }

    fun clearTemporaryCache(): Long {
        var freed = 0L
        try {
            tempDir.listFiles()?.forEach { file ->
                if (file.isFile) {
                    freed += file.length()
                    file.delete()
                }
            }
        } catch (_: Exception) {}
        return freed
    }

    private suspend inline fun <T> Mutex.withAction(action: () -> T): T {
        lock()
        try {
            return action()
        } finally {
            unlock()
        }
    }

    private fun getTrackId(track: Track): String = track.videoId
    private fun getTrackTitle(track: Track): String = track.title
    private fun getTrackArtist(track: Track): String = track.artist
    private fun getTrackDuration(track: Track): Int = track.durationSeconds ?: 0
    private fun getTrackThumbnail(track: Track): String = track.thumbnailUrl ?: ""

    private fun createDownloadedTrack(
        videoId: String,
        title: String,
        artist: String,
        duration: Int,
        thumbnailUrl: String,
        fileSize: Long,
        timestamp: Long
    ): DownloadedTrack {
        return DownloadedTrack(
            videoId = videoId,
            title = title,
            artist = artist,
            album = null,
            durationMs = duration.toLong() * 1000L,
            thumbnailUrl = thumbnailUrl,
            fileSizeBytes = fileSize,
            downloadedAtMs = timestamp
        )
    }

    private fun getDownloadedTrackId(item: DownloadedTrack): String = item.videoId
    private fun getDownloadedTrackSize(item: DownloadedTrack): Long = item.fileSizeBytes
    private fun getTrackTimestamp(item: DownloadedTrack): Long = item.downloadedAtMs

    companion object {
        fun formatBytes(bytes: Long): String {
            if (bytes < 1024) return "$bytes B"
            val kb = bytes / 1024.0
            if (kb < 1024) return String.format(Locale.getDefault(), "%.1f KB", kb)
            val mb = kb / 1024.0
            if (mb < 1024) return String.format(Locale.getDefault(), "%.1f MB", mb)
            val gb = mb / 1024.0
            return String.format(Locale.getDefault(), "%.2f GB", gb)
        }
    }
}