package com.example.playback

import android.app.PendingIntent
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.annotation.OptIn
import androidx.core.net.toUri
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSourceBitmapLoader
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.ResolvingDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.session.CacheBitmapLoader
import androidx.media3.session.CommandButton
import androidx.media3.session.LibraryResult
import androidx.media3.session.MediaConstants
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.MediaSession
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionError
import androidx.media3.session.SessionResult
import com.example.MainActivity
import com.example.R
import com.example.RazorTuneApplication
import com.example.data.AudioQualityMode
import com.example.model.AlbumSummary
import com.example.model.HomeCardItem
import com.example.model.PlaylistSummary
import com.example.model.SearchFilterOption
import com.example.model.SearchResultItem
import com.example.model.Track
import com.google.common.collect.ImmutableList
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.SettableFuture
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

@OptIn(UnstableApi::class)
class RazorTunePlaybackService : MediaLibraryService() {

    private var mediaLibrarySession: MediaLibrarySession? = null
    private var exoPlayer: ExoPlayer? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val playlistCache = ConcurrentHashMap<String, PlaylistSummary>()
    private val albumCache = ConcurrentHashMap<String, AlbumSummary>()
    private val playlistTracksCache = ConcurrentHashMap<String, List<Track>>()
    private val trackCache = ConcurrentHashMap<String, Track>()
    private val searchResultsCache = ConcurrentHashMap<String, List<Track>>()
    private val searchAlbumsCache = ConcurrentHashMap<String, List<AlbumSummary>>()

    // Tracks which browsed container (playlist/album ID, TAB_LIKED_ID, TAB_DOWNLOADED_ID, etc.) each videoId came from
    private val trackOriginCache = ConcurrentHashMap<String, TrackOrigin>()

    @Volatile
    private var lastBrowsedTracks: List<Track> = emptyList()

    @Volatile
    private var lastBrowsedOrigin: TrackOrigin? = null

    @Volatile
    private var homeTracksCache: List<Track> = emptyList()

    @Volatile
    private var likedTracksCache: List<Track> = emptyList()

    @Volatile
    private var downloadedTracksCache: List<Track> = emptyList()

    @Volatile
    private var currentAudioQuality: AudioQualityMode = AudioQualityMode.HIGH

    private data class TrackOrigin(
        val playlistId: String? = null,
        val sourceTag: String? = null,
        val searchQuery: String? = null,
    )

    override fun onCreate() {
        super.onCreate()

        val repository = RazorTuneApplication.instance.repository
        val downloadManager = RazorTuneApplication.instance.downloadManager

        val defaultHeaders = mapOf(
            "User-Agent" to DEFAULT_YT_MUSIC_USER_AGENT,
            "Origin" to YT_MUSIC_ORIGIN,
            "Referer" to YT_MUSIC_REFERER,
        )

        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent(DEFAULT_YT_MUSIC_USER_AGENT)
            .setDefaultRequestProperties(defaultHeaders)
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(15_000)

        val upstreamDataSourceFactory = DefaultDataSource.Factory(this, httpDataSourceFactory)

        val resolvingDataSourceFactory: DataSource.Factory = ResolvingDataSource.Factory(
            upstreamDataSourceFactory,
        ) { dataSpec ->
            if (dataSpec.uri.scheme == SCHEME_RAZORTUNE) {
                val videoId = dataSpec.uri.host
                    ?: dataSpec.uri.lastPathSegment
                    ?: throw IllegalArgumentException("Missing videoId in media URI: ${dataSpec.uri}")

                val localFile = downloadManager.getDownloadedFile(videoId)
                if (localFile?.let { it.exists() && it.length() > 0L } == true) {
                    dataSpec.buildUpon()
                        .setUri(localFile.toUri())
                        .build()
                } else {
                    val isVideo = RazorTuneApplication.instance.playbackController.isVideoMode.value
                    val stream = runBlocking(Dispatchers.IO) {
                        if (isVideo) {
                            repository.resolveVideoStream(videoId)
                        } else {
                            repository.resolveAudioStream(videoId, currentAudioQuality)
                        }
                    }

                    val mergedHeaders = LinkedHashMap<String, String>().apply {
                        put("Origin", YT_MUSIC_ORIGIN)
                        put("Referer", YT_MUSIC_REFERER)
                        put("User-Agent", DEFAULT_YT_MUSIC_USER_AGENT)
                        stream.headers.forEach { (k, v) ->
                            if (v.isNotBlank()) put(k, v)
                        }
                    }

                    mergedHeaders["User-Agent"]?.let { resolvedUa ->
                        httpDataSourceFactory.setUserAgent(resolvedUa)
                    }

                    dataSpec.buildUpon()
                        .setUri(stream.audioUrl.toUri())
                        .setHttpRequestHeaders(mergedHeaders)
                        .build()
                }
            } else {
                dataSpec
            }
        }

        val player = ExoPlayer.Builder(this)
            .setMediaSourceFactory(DefaultMediaSourceFactory(resolvingDataSourceFactory))
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .setSpatializationBehavior(C.SPATIALIZATION_BEHAVIOR_AUTO)
                    .build(),
                true,
            )
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .build()
        exoPlayer = player

        val playbackController = RazorTuneApplication.instance.playbackController
        playbackController.attachAudioEffectsSession(player.audioSessionId)
        player.addListener(
            object : Player.Listener {
                override fun onAudioSessionIdChanged(audioSessionId: Int) {
                    playbackController.attachAudioEffectsSession(audioSessionId)
                }
            },
        )

        serviceScope.launch(Dispatchers.Main.immediate) {
            RazorTuneApplication.instance.performanceStore.settingsFlow.collect { (audioQuality, skipSilence) ->
                currentAudioQuality = audioQuality
                exoPlayer?.skipSilenceEnabled = skipSilence
            }
        }

        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val sessionActivityPendingIntent = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val bitmapLoader = CacheBitmapLoader(
            DataSourceBitmapLoader(DataSourceBitmapLoader.DEFAULT_EXECUTOR_SERVICE.get(), upstreamDataSourceFactory),
        )

        val initialLiked = playbackController.isTrackLiked(
            playbackController.playbackState.value.currentTrack?.videoId,
        )
        mediaLibrarySession = MediaLibrarySession.Builder(this, player, RazorTuneLibraryCallback())
            .setSessionActivity(sessionActivityPendingIntent)
            .setBitmapLoader(bitmapLoader)
            .setCustomLayout(listOf(buildLikeCommandButton(initialLiked)))
            .build()

        serviceScope.launch(Dispatchers.Main.immediate) {
            combine(
                playbackController.playbackState.map { it.currentTrack?.videoId },
                playbackController.likedVideoIds,
            ) { trackId, likedIds ->
                trackId != null && trackId in likedIds
            }
                .distinctUntilChanged()
                .collect { isLiked ->
                    updateLikeCustomLayout(isLiked)
                }
        }
    }

    @Suppress("DEPRECATION")
    private fun buildLikeCommandButton(isLiked: Boolean): CommandButton {
        val iconConstant = if (isLiked) {
            CommandButton.ICON_HEART_FILLED
        } else {
            CommandButton.ICON_UNDEFINED
        }
        return CommandButton.Builder(iconConstant)
            .setDisplayName(if (isLiked) "Liked" else "Like")
            .setSessionCommand(SessionCommand(ACTION_TOGGLE_LIKE, Bundle.EMPTY))
            .setIconResId(if (isLiked) R.drawable.ic_favorite_filled else R.drawable.ic_favorite_border)
            .setEnabled(true)
            .build()
    }

    fun updateLikeCustomLayout(isLiked: Boolean) {
        mediaLibrarySession?.setCustomLayout(listOf(buildLikeCommandButton(isLiked)))
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaLibrarySession? =
        mediaLibrarySession

    override fun onTaskRemoved(rootIntent: Intent?) {
        runCatching {
            RazorTuneApplication.instance.playbackController.flushPendingListenTime()
        }
        val player = mediaLibrarySession?.player
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        runCatching {
            val controller = RazorTuneApplication.instance.playbackController
            controller.flushPendingListenTime()
            controller.releaseAudioEffectsSession()
        }
        serviceScope.cancel()
        mediaLibrarySession?.run {
            player.release()
            release()
        }
        exoPlayer = null
        mediaLibrarySession = null
        super.onDestroy()
    }

    private fun recordBrowsedTracks(tracks: List<Track>, origin: TrackOrigin) {
        if (tracks.isEmpty()) return
        lastBrowsedTracks = tracks
        lastBrowsedOrigin = origin
        tracks.forEach { track ->
            trackCache[track.videoId] = track
            trackOriginCache[track.videoId] = origin
        }
    }

    private inner class RazorTuneLibraryCallback : MediaLibrarySession.Callback {

        private val app get() = RazorTuneApplication.instance
        private val repository get() = app.repository
        private val downloadManager get() = app.downloadManager

        override fun onConnect(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
        ): MediaSession.ConnectionResult {
            val availableSessionCommands =
                MediaSession.ConnectionResult.DEFAULT_SESSION_AND_LIBRARY_COMMANDS
                    .buildUpon()
                    .add(SessionCommand(ACTION_TOGGLE_LIKE, Bundle.EMPTY))
                    .build()
            val activeTrackId = app.playbackController.playbackState.value.currentTrack?.videoId
                ?: session.player.currentMediaItem?.mediaId
            val isLiked = app.playbackController.isTrackLiked(activeTrackId)
            return MediaSession.ConnectionResult.AcceptedResultBuilder(session)
                .setAvailableSessionCommands(availableSessionCommands)
                .setCustomLayout(listOf(buildLikeCommandButton(isLiked)))
                .build()
        }

        override fun onCustomCommand(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
            customCommand: SessionCommand,
            args: Bundle,
        ): ListenableFuture<SessionResult> {
            if (customCommand.customAction != ACTION_TOGGLE_LIKE) {
                return Futures.immediateFuture(SessionResult(SessionError.ERROR_NOT_SUPPORTED))
            }
            val currentTrack = app.playbackController.playbackState.value.currentTrack
                ?: session.player.currentMediaItem?.toTrackFallback()
            if (currentTrack == null || currentTrack.videoId.isBlank()) {
                return Futures.immediateFuture(SessionResult(SessionError.ERROR_INVALID_STATE))
            }

            val targetLiked = !app.playbackController.isTrackLiked(currentTrack.videoId)
            return futureFromSuspend {
                runCatching {
                    ensureAuthReady()
                    val newLiked = repository.setLikeStatus(currentTrack.videoId, targetLiked)
                    withContext(Dispatchers.Main.immediate) {
                        app.playbackController.updateTrackLikedState(currentTrack.videoId, newLiked)
                        updateLikeCustomLayout(newLiked)
                    }
                    SessionResult(SessionResult.RESULT_SUCCESS)
                }.getOrElse {
                    SessionResult(SessionError.ERROR_UNKNOWN)
                }
            }
        }

        override fun onGetLibraryRoot(
            session: MediaLibrarySession,
            browser: MediaSession.ControllerInfo,
            params: LibraryParams?,
        ): ListenableFuture<LibraryResult<MediaItem>> {
            val rootExtras = Bundle(params?.extras ?: Bundle.EMPTY).apply {
                putInt(
                    MediaConstants.EXTRAS_KEY_CONTENT_STYLE_BROWSABLE,
                    MediaConstants.EXTRAS_VALUE_CONTENT_STYLE_GRID_ITEM,
                )
                putInt(
                    MediaConstants.EXTRAS_KEY_CONTENT_STYLE_PLAYABLE,
                    MediaConstants.EXTRAS_VALUE_CONTENT_STYLE_LIST_ITEM,
                )
            }
            val rootParams = LibraryParams.Builder()
                .setOffline(params?.isOffline ?: false)
                .setRecent(params?.isRecent ?: false)
                .setSuggested(params?.isSuggested ?: false)
                .setExtras(rootExtras)
                .build()

            return Futures.immediateFuture(LibraryResult.ofItem(buildRootMediaItem(), rootParams))
        }

        override fun onGetChildren(
            session: MediaLibrarySession,
            browser: MediaSession.ControllerInfo,
            parentId: String,
            page: Int,
            pageSize: Int,
            params: LibraryParams?,
        ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> = futureFromSuspend {
            runCatching {
                when {
                    parentId == ROOT_ID -> {
                        val tabs = listOf(
                            buildPlaylistsTabMediaItem(),
                            buildHomeTabMediaItem(),
                            buildLikedTabMediaItem(),
                            buildDownloadedTabMediaItem(),
                        )
                        LibraryResult.ofItemList(paginate(tabs, page, pageSize), params)
                    }

                    parentId == TAB_HOME_ID -> {
                        ensureAuthReady()
                        val homeFeed = repository.fetchHomeFeed()
                        val shelves = homeFeed.shelves
                        val homeTracks = mutableListOf<Track>()
                        val items = mutableListOf<MediaItem>()

                        shelves.forEach { shelf ->
                            shelf.items.forEach { card ->
                                when (card) {
                                    is HomeCardItem.TrackCard -> {
                                        trackCache[card.track.videoId] = card.track
                                        homeTracks += card.track
                                        items += card.track.toPlayableMediaItem(
                                            sourceTag = TAB_HOME_ID,
                                            groupTitle = shelf.title,
                                        )
                                    }
                                    is HomeCardItem.CollectionCard -> {
                                        if (card.isAlbum) {
                                            albumCache[card.id] = AlbumSummary(
                                                browseId = card.id,
                                                playlistId = null,
                                                title = card.title,
                                                artist = card.subtitle,
                                                thumbnailUrl = card.thumbnailUrl,
                                            )
                                        } else {
                                            playlistCache[card.id] = PlaylistSummary(
                                                id = card.id,
                                                title = card.title,
                                                subtitle = card.subtitle,
                                                thumbnailUrl = card.thumbnailUrl,
                                            )
                                        }
                                        items += card.toBrowsableMediaItem(groupTitle = shelf.title)
                                    }
                                }
                            }
                        }

                        val distinctHome = homeTracks.distinctBy { it.videoId }
                        homeTracksCache = distinctHome
                        recordBrowsedTracks(distinctHome, TrackOrigin(sourceTag = TAB_HOME_ID))
                        val dedupedItems = items.distinctBy { it.mediaId }
                        LibraryResult.ofItemList(paginate(dedupedItems, page, pageSize), params)
                    }

                    parentId == TAB_PLAYLISTS_ID -> {
                        ensureAuthReady()
                        if (!repository.isSignedIn()) {
                            return@runCatching LibraryResult.ofItemList(
                                paginate(listOf(buildSignInNoticeMediaItem()), page, pageSize),
                                params,
                            )
                        }
                        val playlists = repository.fetchLibraryPlaylists()
                        playlists.forEach { playlist ->
                            playlistCache[playlist.id] = playlist
                        }
                        val items = playlists.map { it.toBrowsableMediaItem() }
                        LibraryResult.ofItemList(paginate(items, page, pageSize), params)
                    }

                    parentId == TAB_LIKED_ID -> {
                        ensureAuthReady()
                        if (!repository.isSignedIn()) {
                            return@runCatching LibraryResult.ofItemList(
                                paginate(listOf(buildSignInNoticeMediaItem()), page, pageSize),
                                params,
                            )
                        }
                        val tracks = getOrFetchPlaylistTracks(LIKED_PLAYLIST_ID)
                        likedTracksCache = tracks
                        recordBrowsedTracks(
                            tracks,
                            TrackOrigin(playlistId = LIKED_PLAYLIST_ID, sourceTag = TAB_LIKED_ID),
                        )
                        val items = tracks.map {
                            it.toPlayableMediaItem(playlistId = LIKED_PLAYLIST_ID, sourceTag = TAB_LIKED_ID)
                        }
                        LibraryResult.ofItemList(paginate(items, page, pageSize), params)
                    }

                    parentId.startsWith(SEARCH_ALBUMS_PREFIX) -> {
                        ensureAuthReady()
                        val query = parentId.removePrefix(SEARCH_ALBUMS_PREFIX).trim()
                        val albums = searchAlbumsCache[query] ?: searchAlbumsViaRepository(query).also {
                            searchAlbumsCache[query] = it
                        }
                        val items = albums.map { album ->
                            albumCache[album.browseId] = album
                            album.toBrowsableMediaItem()
                        }
                        LibraryResult.ofItemList(paginate(items, page, pageSize), params)
                    }

                    parentId.startsWith(SEARCH_SONGS_PREFIX) -> {
                        ensureAuthReady()
                        val query = parentId.removePrefix(SEARCH_SONGS_PREFIX).trim()
                        val tracks = searchResultsCache[query] ?: searchSongsViaRepository(query).also {
                            searchResultsCache[query] = it
                        }
                        recordBrowsedTracks(tracks, TrackOrigin(searchQuery = query))
                        val items = tracks.map {
                            it.toPlayableMediaItem(searchQueryTag = query)
                        }
                        LibraryResult.ofItemList(paginate(items, page, pageSize), params)
                    }

                    parentId.startsWith(PLAYLIST_PREFIX) -> {
                        ensureAuthReady()
                        val playlistId = parentId.removePrefix(PLAYLIST_PREFIX)
                        val tracks = getOrFetchPlaylistTracks(playlistId)
                        recordBrowsedTracks(
                            tracks,
                            TrackOrigin(playlistId = playlistId, sourceTag = parentId),
                        )
                        val items = tracks.map {
                            it.toPlayableMediaItem(playlistId = playlistId, sourceTag = parentId)
                        }
                        LibraryResult.ofItemList(paginate(items, page, pageSize), params)
                    }

                    parentId == TAB_DOWNLOADED_ID -> {
                        if (downloadManager.downloadedTracks.value.isEmpty()) {
                            downloadManager.refreshExistingDownloads()
                        }
                        val tracks = downloadManager.downloadedTracks.value.map { it.toTrack() }
                        tracks.forEach { trackCache.putIfAbsent(it.videoId, it) }
                        downloadedTracksCache = tracks
                        recordBrowsedTracks(tracks, TrackOrigin(sourceTag = TAB_DOWNLOADED_ID))
                        val items = tracks.map {
                            it.toPlayableMediaItem(sourceTag = TAB_DOWNLOADED_ID)
                        }
                        LibraryResult.ofItemList(paginate(items, page, pageSize), params)
                    }

                    else -> LibraryResult.ofError(
                        SessionError(SessionError.ERROR_BAD_VALUE, "Unknown folder: $parentId"),
                    )
                }
            }.getOrElse { err ->
                LibraryResult.ofError(
                    SessionError(
                        SessionError.ERROR_IO,
                        err.localizedMessage ?: "Failed to load library items",
                    ),
                )
            }
        }

        override fun onGetItem(
            session: MediaLibrarySession,
            browser: MediaSession.ControllerInfo,
            mediaId: String,
        ): ListenableFuture<LibraryResult<MediaItem>> = futureFromSuspend {
            when {
                mediaId == ROOT_ID -> LibraryResult.ofItem(buildRootMediaItem(), null)
                mediaId == TAB_HOME_ID -> LibraryResult.ofItem(buildHomeTabMediaItem(), null)
                mediaId == TAB_PLAYLISTS_ID -> LibraryResult.ofItem(buildPlaylistsTabMediaItem(), null)
                mediaId == TAB_LIKED_ID -> LibraryResult.ofItem(buildLikedTabMediaItem(), null)
                mediaId == TAB_DOWNLOADED_ID -> LibraryResult.ofItem(buildDownloadedTabMediaItem(), null)
                mediaId == INFO_SIGN_IN_ID -> LibraryResult.ofItem(buildSignInNoticeMediaItem(), null)
                mediaId.startsWith(SEARCH_ALBUMS_PREFIX) -> {
                    val query = mediaId.removePrefix(SEARCH_ALBUMS_PREFIX).trim()
                    LibraryResult.ofItem(buildSearchAlbumsFolderMediaItem(query), null)
                }
                mediaId.startsWith(SEARCH_SONGS_PREFIX) -> {
                    val query = mediaId.removePrefix(SEARCH_SONGS_PREFIX).trim()
                    LibraryResult.ofItem(buildSearchSongsFolderMediaItem(query), null)
                }
                mediaId.startsWith(PLAYLIST_PREFIX) -> {
                    val collectionId = mediaId.removePrefix(PLAYLIST_PREFIX)
                    albumCache[collectionId]?.let { album ->
                        return@futureFromSuspend LibraryResult.ofItem(album.toBrowsableMediaItem(), null)
                    }
                    val cachedPlaylist = playlistCache[collectionId]
                        ?: runCatching {
                            ensureAuthReady()
                            repository.fetchLibraryPlaylists().firstOrNull { it.id == collectionId }
                        }.getOrNull()
                    if (cachedPlaylist != null) {
                        playlistCache[cachedPlaylist.id] = cachedPlaylist
                        LibraryResult.ofItem(cachedPlaylist.toBrowsableMediaItem(), null)
                    } else {
                        LibraryResult.ofError(
                            SessionError(SessionError.ERROR_BAD_VALUE, "Playlist not found: $mediaId"),
                        )
                    }
                }
                else -> {
                    val track = trackCache[mediaId]
                        ?: downloadManager.downloadedTracks.value
                            .firstOrNull { it.videoId == mediaId }
                            ?.toTrack()
                    if (track != null) {
                        trackCache[track.videoId] = track
                        val origin = trackOriginCache[mediaId]
                        LibraryResult.ofItem(
                            track.toPlayableMediaItem(
                                playlistId = origin?.playlistId,
                                sourceTag = origin?.sourceTag,
                                searchQueryTag = origin?.searchQuery,
                            ),
                            null,
                        )
                    } else {
                        LibraryResult.ofError(
                            SessionError(SessionError.ERROR_BAD_VALUE, "Track not found: $mediaId"),
                        )
                    }
                }
            }
        }

        override fun onSearch(
            session: MediaLibrarySession,
            browser: MediaSession.ControllerInfo,
            query: String,
            params: LibraryParams?,
        ): ListenableFuture<LibraryResult<Void>> = futureFromSuspend {
            val trimmed = query.trim()
            if (trimmed.isEmpty()) {
                session.notifySearchResultChanged(browser, query, 0, params)
                return@futureFromSuspend LibraryResult.ofVoid(params)
            }
            runCatching {
                ensureAuthReady()
                val (tracks, albums) = searchSongsAndAlbums(trimmed)
                searchResultsCache[trimmed] = tracks
                searchAlbumsCache[trimmed] = albums
                recordBrowsedTracks(tracks, TrackOrigin(searchQuery = trimmed))
                val folderCount = (if (albums.isNotEmpty()) 1 else 0) + (if (tracks.isNotEmpty()) 1 else 0)
                val totalCount = folderCount + albums.size + tracks.size
                session.notifySearchResultChanged(browser, query, totalCount, params)
                LibraryResult.ofVoid(params)
            }.getOrElse { err ->
                LibraryResult.ofError(
                    SessionError(
                        SessionError.ERROR_IO,
                        err.localizedMessage ?: "Search failed",
                    ),
                )
            }
        }

        override fun onGetSearchResult(
            session: MediaLibrarySession,
            browser: MediaSession.ControllerInfo,
            query: String,
            page: Int,
            pageSize: Int,
            params: LibraryParams?,
        ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> = futureFromSuspend {
            val trimmed = query.trim()
            if (trimmed.isEmpty()) {
                return@futureFromSuspend LibraryResult.ofItemList(emptyList(), params)
            }
            runCatching {
                ensureAuthReady()
                val cachedTracks = searchResultsCache[trimmed]
                val cachedAlbums = searchAlbumsCache[trimmed]
                val (tracks, albums) = if (cachedTracks != null && cachedAlbums != null) {
                    cachedTracks to cachedAlbums
                } else {
                    searchSongsAndAlbums(trimmed).also { (foundTracks, foundAlbums) ->
                        searchResultsCache[trimmed] = foundTracks
                        searchAlbumsCache[trimmed] = foundAlbums
                    }
                }
                recordBrowsedTracks(tracks, TrackOrigin(searchQuery = trimmed))
                albums.forEach { album ->
                    albumCache[album.browseId] = album
                }

                // Filter "chips" as browsable folders at the top of search results
                val filterFolders = buildList {
                    if (albums.isNotEmpty()) {
                        add(buildSearchAlbumsFolderMediaItem(trimmed, albums.size))
                    }
                    if (tracks.isNotEmpty()) {
                        add(buildSearchSongsFolderMediaItem(trimmed, tracks.size))
                    }
                }

                val albumItems = albums.map { it.toBrowsableMediaItem() }
                val trackItems = tracks.map {
                    it.toPlayableMediaItem(searchQueryTag = trimmed)
                }
                val combinedItems = (filterFolders + albumItems + trackItems).distinctBy { it.mediaId }
                val effectivePageSize = maxOf(pageSize, 100)
                LibraryResult.ofItemList(paginate(combinedItems, page, effectivePageSize), params)
            }.getOrElse { err ->
                LibraryResult.ofError(
                    SessionError(
                        SessionError.ERROR_IO,
                        err.localizedMessage ?: "Failed to load search results",
                    ),
                )
            }
        }

        override fun onAddMediaItems(
            mediaSession: MediaSession,
            controller: MediaSession.ControllerInfo,
            mediaItems: List<MediaItem>,
        ): ListenableFuture<List<MediaItem>> = futureFromSuspend {
            resolveRequestedMediaItems(mediaItems)
        }

        override fun onSetMediaItems(
            mediaSession: MediaSession,
            controller: MediaSession.ControllerInfo,
            mediaItems: List<MediaItem>,
            startIndex: Int,
            startPositionMs: Long,
        ): ListenableFuture<MediaSession.MediaItemsWithStartPosition> = futureFromSuspend {
            ensureAuthReady()
            val safeStartPosition = if (startPositionMs == C.TIME_UNSET) 0L else startPositionMs.coerceAtLeast(0L)

            if (mediaItems.size == 1) {
                val single = mediaItems.first()
                val mediaId = single.mediaId
                val extras = single.mediaMetadata.extras
                val requestSearchQuery = single.requestMetadata.searchQuery?.trim()

                if (mediaId.startsWith(PLAYLIST_PREFIX)) {
                    val playlistId = mediaId.removePrefix(PLAYLIST_PREFIX)
                    val tracks = getOrFetchPlaylistTracks(playlistId)
                    recordBrowsedTracks(
                        tracks,
                        TrackOrigin(playlistId = playlistId, sourceTag = mediaId),
                    )
                    val items = tracks.map {
                        it.toPlayableMediaItem(playlistId = playlistId, sourceTag = mediaId)
                    }
                    syncQueueWithPlaybackController(tracks, 0)
                    return@futureFromSuspend MediaSession.MediaItemsWithStartPosition(items, 0, safeStartPosition)
                }

                if (mediaId.isBlank() && !requestSearchQuery.isNullOrBlank()) {
                    val tracks = searchSongsViaRepository(requestSearchQuery)
                    searchResultsCache[requestSearchQuery] = tracks
                    recordBrowsedTracks(tracks, TrackOrigin(searchQuery = requestSearchQuery))
                    val items = tracks.map { it.toPlayableMediaItem(searchQueryTag = requestSearchQuery) }
                    syncQueueWithPlaybackController(tracks, 0)
                    return@futureFromSuspend MediaSession.MediaItemsWithStartPosition(items, 0, safeStartPosition)
                }

                // Android Auto strips mediaMetadata.extras when sending a tapped track back to onSetMediaItems.
                // Resolve origin from extras first, then fall back to the cached origin or active browsed list.
                val cachedOrigin = trackOriginCache[mediaId]
                val playlistId = extras?.getString(EXTRA_PLAYLIST_ID) ?: cachedOrigin?.playlistId
                val sourceTag = extras?.getString(EXTRA_SOURCE_TAG) ?: cachedOrigin?.sourceTag
                val searchTag = extras?.getString(EXTRA_SEARCH_QUERY) ?: cachedOrigin?.searchQuery

                // 1. Check the exact list the user was just browsing on Android Auto
                val browsedSnapshot = lastBrowsedTracks
                val browsedIdx = browsedSnapshot.indexOfFirst { it.videoId == mediaId }
                if (browsedIdx >= 0 && browsedSnapshot.size > 1) {
                    val origin = lastBrowsedOrigin
                    val items = browsedSnapshot.map {
                        it.toPlayableMediaItem(
                            playlistId = origin?.playlistId,
                            sourceTag = origin?.sourceTag,
                            searchQueryTag = origin?.searchQuery,
                        )
                    }
                    syncQueueWithPlaybackController(browsedSnapshot, browsedIdx)
                    return@futureFromSuspend MediaSession.MediaItemsWithStartPosition(items, browsedIdx, safeStartPosition)
                }

                // 2. Resolve from album or playlist ID (including Liked / Favorites "LM")
                if (!playlistId.isNullOrBlank()) {
                    val tracks = getOrFetchPlaylistTracks(playlistId)
                    if (tracks.isNotEmpty()) {
                        val items = tracks.map {
                            it.toPlayableMediaItem(
                                playlistId = playlistId,
                                sourceTag = sourceTag ?: "$PLAYLIST_PREFIX$playlistId",
                            )
                        }
                        val idx = tracks.indexOfFirst { it.videoId == mediaId }.coerceAtLeast(0)
                        syncQueueWithPlaybackController(tracks, idx)
                        return@futureFromSuspend MediaSession.MediaItemsWithStartPosition(items, idx, safeStartPosition)
                    }
                }

                // 3. Resolve from Liked / Favorites tab
                if (sourceTag == TAB_LIKED_ID) {
                    val tracks = likedTracksCache.ifEmpty { getOrFetchPlaylistTracks(LIKED_PLAYLIST_ID) }
                    if (tracks.isNotEmpty()) {
                        val items = tracks.map {
                            it.toPlayableMediaItem(playlistId = LIKED_PLAYLIST_ID, sourceTag = TAB_LIKED_ID)
                        }
                        val idx = tracks.indexOfFirst { it.videoId == mediaId }.coerceAtLeast(0)
                        syncQueueWithPlaybackController(tracks, idx)
                        return@futureFromSuspend MediaSession.MediaItemsWithStartPosition(items, idx, safeStartPosition)
                    }
                }

                // 4. Resolve from Downloaded tab
                if (sourceTag == TAB_DOWNLOADED_ID) {
                    val tracks = downloadManager.downloadedTracks.value
                        .map { it.toTrack() }
                        .ifEmpty { downloadedTracksCache }
                    if (tracks.isNotEmpty()) {
                        val items = tracks.map { it.toPlayableMediaItem(sourceTag = TAB_DOWNLOADED_ID) }
                        val idx = tracks.indexOfFirst { it.videoId == mediaId }.coerceAtLeast(0)
                        syncQueueWithPlaybackController(tracks, idx)
                        return@futureFromSuspend MediaSession.MediaItemsWithStartPosition(items, idx, safeStartPosition)
                    }
                }

                // 5. Resolve from Home tab
                if (sourceTag == TAB_HOME_ID) {
                    val tracks = getOrFetchHomeTracks()
                    if (tracks.isNotEmpty()) {
                        val items = tracks.map { it.toPlayableMediaItem(sourceTag = TAB_HOME_ID) }
                        val idx = tracks.indexOfFirst { it.videoId == mediaId }.coerceAtLeast(0)
                        syncQueueWithPlaybackController(tracks, idx)
                        return@futureFromSuspend MediaSession.MediaItemsWithStartPosition(items, idx, safeStartPosition)
                    }
                }

                // 6. Resolve from Search results
                if (!searchTag.isNullOrBlank()) {
                    val tracks = searchResultsCache[searchTag].orEmpty()
                    if (tracks.isNotEmpty()) {
                        val items = tracks.map { it.toPlayableMediaItem(searchQueryTag = searchTag) }
                        val idx = tracks.indexOfFirst { it.videoId == mediaId }.coerceAtLeast(0)
                        syncQueueWithPlaybackController(tracks, idx)
                        return@futureFromSuspend MediaSession.MediaItemsWithStartPosition(items, idx, safeStartPosition)
                    }
                }
            }

            val resolved = resolveRequestedMediaItems(mediaItems)
            val safeIndex = if (resolved.isEmpty()) {
                0
            } else {
                startIndex.coerceIn(0, resolved.lastIndex)
            }
            if (resolved.isNotEmpty()) {
                val resolvedTracks = resolved.map { item ->
                    val cached = trackCache[item.mediaId]
                    val fallback = item.toTrackFallback()
                    cached?.copy(thumbnailUrl = cached.thumbnailUrl ?: fallback.thumbnailUrl) ?: fallback
                }
                syncQueueWithPlaybackController(resolvedTracks, safeIndex)
            }
            MediaSession.MediaItemsWithStartPosition(resolved, safeIndex, safeStartPosition)
        }

        private suspend fun syncQueueWithPlaybackController(tracks: List<Track>, startIndex: Int) {
            if (tracks.isEmpty()) return
            withContext(Dispatchers.Main.immediate) {
                app.playbackController.playTracksFromAuto(tracks, startIndex)
            }
        }

        private suspend fun searchSongsViaRepository(query: String): List<Track> =
            repository.search(query, SearchFilterOption.SONGS)
                .mapNotNull { (it as? SearchResultItem.SongResult)?.track }

        private suspend fun searchAlbumsViaRepository(query: String): List<AlbumSummary> =
            repository.search(query, SearchFilterOption.ALBUMS)
                .asSequence()
                .mapNotNull { (it as? SearchResultItem.AlbumResult)?.album }
                .distinctBy { it.browseId }
                .toList()

        private suspend fun searchSongsAndAlbums(query: String): Pair<List<Track>, List<AlbumSummary>> =
            coroutineScope {
                val songsDeferred = async {
                    runCatching { searchSongsViaRepository(query) }.getOrDefault(emptyList())
                }
                val albumsDeferred = async {
                    runCatching { searchAlbumsViaRepository(query) }.getOrDefault(emptyList())
                }
                songsDeferred.await() to albumsDeferred.await()
            }

        private suspend fun getOrFetchHomeTracks(): List<Track> {
            val cached = homeTracksCache
            if (cached.isNotEmpty()) return cached
            val homeFeed = repository.fetchHomeFeed()
            val shelves = homeFeed.shelves
            val tracks = shelves.flatMap { shelf ->
                shelf.items.mapNotNull { (it as? HomeCardItem.TrackCard)?.track }
            }.distinctBy { it.videoId }
            tracks.forEach { trackCache[it.videoId] = it }
            homeTracksCache = tracks
            return tracks
        }

        private suspend fun resolveRequestedMediaItems(mediaItems: List<MediaItem>): List<MediaItem> {
            ensureAuthReady()
            val resolved = mutableListOf<MediaItem>()
            for (item in mediaItems) {
                val id = item.mediaId
                val searchQuery = item.requestMetadata.searchQuery?.trim()
                when {
                    id.startsWith(PLAYLIST_PREFIX) -> {
                        val playlistId = id.removePrefix(PLAYLIST_PREFIX)
                        val tracks = getOrFetchPlaylistTracks(playlistId)
                        resolved += tracks.map {
                            it.toPlayableMediaItem(playlistId = playlistId, sourceTag = id)
                        }
                    }
                    id.isBlank() && !searchQuery.isNullOrBlank() -> {
                        val tracks = searchSongsViaRepository(searchQuery)
                        searchResultsCache[searchQuery] = tracks
                        recordBrowsedTracks(tracks, TrackOrigin(searchQuery = searchQuery))
                        resolved += tracks.map { it.toPlayableMediaItem(searchQueryTag = searchQuery) }
                    }
                    id.isNotBlank() -> {
                        val cached = trackCache[id]
                        val origin = trackOriginCache[id]
                        if (cached != null) {
                            resolved += cached.toPlayableMediaItem(
                                playlistId = item.mediaMetadata.extras?.getString(EXTRA_PLAYLIST_ID) ?: origin?.playlistId,
                                sourceTag = item.mediaMetadata.extras?.getString(EXTRA_SOURCE_TAG) ?: origin?.sourceTag,
                                searchQueryTag = item.mediaMetadata.extras?.getString(EXTRA_SEARCH_QUERY) ?: origin?.searchQuery,
                            )
                        } else {
                            val localFile = downloadManager.getDownloadedFile(id)
                            val targetUri = if (localFile?.let { it.exists() && it.length() > 0L } == true) {
                                localFile.toUri()
                            } else {
                                item.localConfiguration?.uri ?: buildMediaUri(id)
                            }
                            val artworkUri = item.mediaMetadata.artworkUri
                                ?: downloadManager.downloadedTracks.value
                                    .firstOrNull { it.videoId == id }
                                    ?.thumbnailUrl
                                    ?.takeIf { it.isNotBlank() }
                                    ?.toUri()
                            val updatedMetadata = if (artworkUri != null && item.mediaMetadata.artworkUri == null) {
                                item.mediaMetadata.buildUpon().setArtworkUri(artworkUri).build()
                            } else {
                                item.mediaMetadata
                            }
                            resolved += item.buildUpon()
                                .setUri(targetUri)
                                .setMediaMetadata(updatedMetadata)
                                .build()
                        }
                    }
                }
            }
            return resolved
        }

        private suspend fun getOrFetchPlaylistTracks(playlistId: String): List<Track> {
            playlistTracksCache[playlistId]?.let { cached ->
                if (cached.isNotEmpty()) return cached
            }
            val fetched = repository.fetchPlaylistTracks(playlistId).tracks
            playlistTracksCache[playlistId] = fetched
            fetched.forEach { track -> trackCache[track.videoId] = track }
            return fetched
        }

        private suspend fun ensureAuthReady() {
            app.isAuthInitialized.first { it }
            if (!repository.isSignedIn()) {
                val saved = app.authStore.getCookie()
                if (!saved.isNullOrBlank()) {
                    repository.setCookie(saved)
                }
            }
        }

        private fun <T> futureFromSuspend(block: suspend () -> T): ListenableFuture<T> {
            val future = SettableFuture.create<T>()
            serviceScope.launch {
                try {
                    future.set(block())
                } catch (t: Throwable) {
                    future.setException(t)
                }
            }
            return future
        }

        private fun <T> paginate(items: List<T>, page: Int, pageSize: Int): List<T> {
            if (items.isEmpty() || page < 0 || pageSize <= 0) return emptyList()
            if (page == 0 && pageSize >= items.size) return items
            val fromIndex = page.toLong() * pageSize.toLong()
            if (fromIndex >= items.size) return emptyList()
            val toIndex = minOf(items.size.toLong(), fromIndex + pageSize.toLong()).toInt()
            return items.subList(fromIndex.toInt(), toIndex)
        }

        private fun buildRootMediaItem(): MediaItem =
            MediaItem.Builder()
                .setMediaId(ROOT_ID)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle("RazorTune")
                        .setIsBrowsable(true)
                        .setIsPlayable(false)
                        .setMediaType(MediaMetadata.MEDIA_TYPE_FOLDER_MIXED)
                        .build(),
                )
                .build()

        private fun buildHomeTabMediaItem(): MediaItem =
            MediaItem.Builder()
                .setMediaId(TAB_HOME_ID)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle("Home")
                        .setIsBrowsable(true)
                        .setIsPlayable(false)
                        .setMediaType(MediaMetadata.MEDIA_TYPE_FOLDER_MIXED)
                        .build(),
                )
                .build()

        private fun buildPlaylistsTabMediaItem(): MediaItem =
            MediaItem.Builder()
                .setMediaId(TAB_PLAYLISTS_ID)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle("Playlists")
                        .setIsBrowsable(true)
                        .setIsPlayable(false)
                        .setMediaType(MediaMetadata.MEDIA_TYPE_FOLDER_MIXED)
                        .build(),
                )
                .build()

        private fun buildLikedTabMediaItem(): MediaItem =
            MediaItem.Builder()
                .setMediaId(TAB_LIKED_ID)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle("Liked")
                        .setIsBrowsable(true)
                        .setIsPlayable(false)
                        .setMediaType(MediaMetadata.MEDIA_TYPE_FOLDER_MIXED)
                        .build(),
                )
                .build()

        private fun buildDownloadedTabMediaItem(): MediaItem =
            MediaItem.Builder()
                .setMediaId(TAB_DOWNLOADED_ID)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle("Downloaded")
                        .setIsBrowsable(true)
                        .setIsPlayable(false)
                        .setMediaType(MediaMetadata.MEDIA_TYPE_FOLDER_MIXED)
                        .build(),
                )
                .build()

        private fun buildSearchAlbumsFolderMediaItem(query: String, count: Int? = null): MediaItem =
            MediaItem.Builder()
                .setMediaId("$SEARCH_ALBUMS_PREFIX$query")
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle("Albums")
                        .setSubtitle(count?.let { "$it albums for \"$query\"" } ?: "Albums for \"$query\"")
                        .setIsBrowsable(true)
                        .setIsPlayable(false)
                        .setMediaType(MediaMetadata.MEDIA_TYPE_FOLDER_ALBUMS)
                        .build(),
                )
                .build()

        private fun buildSearchSongsFolderMediaItem(query: String, count: Int? = null): MediaItem =
            MediaItem.Builder()
                .setMediaId("$SEARCH_SONGS_PREFIX$query")
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle("Songs")
                        .setSubtitle(count?.let { "$it songs for \"$query\"" } ?: "Songs for \"$query\"")
                        .setIsBrowsable(true)
                        .setIsPlayable(false)
                        .setMediaType(MediaMetadata.MEDIA_TYPE_FOLDER_MIXED)
                        .build(),
                )
                .build()

        private fun buildSignInNoticeMediaItem(): MediaItem =
            MediaItem.Builder()
                .setMediaId(INFO_SIGN_IN_ID)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle("Sign in on phone to sync playlists")
                        .setSubtitle("Open RazorTune > Settings > Account & Sync")
                        .setIsBrowsable(false)
                        .setIsPlayable(false)
                        .setMediaType(MediaMetadata.MEDIA_TYPE_MUSIC)
                        .build(),
                )
                .build()

        private fun PlaylistSummary.toBrowsableMediaItem(): MediaItem =
            MediaItem.Builder()
                .setMediaId("$PLAYLIST_PREFIX$id")
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(title)
                        .setSubtitle(songCountText ?: subtitle)
                        .setArtworkUri(thumbnailUrl?.takeIf { it.isNotBlank() }?.toUri())
                        .setIsBrowsable(true)
                        .setIsPlayable(false)
                        .setMediaType(MediaMetadata.MEDIA_TYPE_PLAYLIST)
                        .build(),
                )
                .build()

        private fun AlbumSummary.toBrowsableMediaItem(): MediaItem {
            val subtitleText = year?.let { "$artist • $it" } ?: artist
            return MediaItem.Builder()
                .setMediaId("$PLAYLIST_PREFIX$browseId")
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(title)
                        .setSubtitle(subtitleText)
                        .setArtworkUri(thumbnailUrl?.takeIf { it.isNotBlank() }?.toUri())
                        .setIsBrowsable(true)
                        .setIsPlayable(false)
                        .setMediaType(MediaMetadata.MEDIA_TYPE_ALBUM)
                        .build(),
                )
                .build()
        }

        private fun HomeCardItem.CollectionCard.toBrowsableMediaItem(groupTitle: String? = null): MediaItem {
            val extras = Bundle().apply {
                groupTitle?.let { putString(MediaConstants.EXTRAS_KEY_CONTENT_STYLE_GROUP_TITLE, it) }
            }
            return MediaItem.Builder()
                .setMediaId("$PLAYLIST_PREFIX$id")
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(title)
                        .setSubtitle(subtitle)
                        .setArtworkUri(thumbnailUrl?.takeIf { it.isNotBlank() }?.toUri())
                        .setIsBrowsable(true)
                        .setIsPlayable(false)
                        .setMediaType(
                            if (isAlbum) MediaMetadata.MEDIA_TYPE_ALBUM else MediaMetadata.MEDIA_TYPE_PLAYLIST,
                        )
                        .setExtras(extras)
                        .build(),
                )
                .build()
        }

        private fun Track.toPlayableMediaItem(
            playlistId: String? = null,
            sourceTag: String? = null,
            searchQueryTag: String? = null,
            groupTitle: String? = null,
        ): MediaItem {
            val extras = Bundle().apply {
                playlistId?.let { putString(EXTRA_PLAYLIST_ID, it) }
                sourceTag?.let { putString(EXTRA_SOURCE_TAG, it) }
                searchQueryTag?.let { putString(EXTRA_SEARCH_QUERY, it) }
                groupTitle?.let { putString(MediaConstants.EXTRAS_KEY_CONTENT_STYLE_GROUP_TITLE, it) }
            }
            val localFile = downloadManager.getDownloadedFile(videoId)
            val resolvedUri = if (localFile?.let { it.exists() && it.length() > 0L } == true) {
                localFile.toUri()
            } else {
                buildMediaUri(videoId)
            }
            return MediaItem.Builder()
                .setMediaId(videoId)
                .setUri(resolvedUri)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(title)
                        .setArtist(artist)
                        .setAlbumTitle(album)
                        .setArtworkUri(thumbnailUrl?.takeIf { it.isNotBlank() }?.toUri())
                        .setIsBrowsable(false)
                        .setIsPlayable(true)
                        .setMediaType(MediaMetadata.MEDIA_TYPE_MUSIC)
                        .setExtras(extras)
                        .build(),
                )
                .build()
        }

        private fun MediaItem.toTrackFallback(): Track {
            val meta = mediaMetadata
            val cached = trackCache[mediaId]
            return Track(
                videoId = mediaId,
                title = meta.title?.toString().orEmpty().ifBlank { cached?.title ?: "Untitled Track" },
                artist = meta.artist?.toString().orEmpty().ifBlank { cached?.artist ?: "YouTube Music" },
                album = meta.albumTitle?.toString() ?: cached?.album,
                thumbnailUrl = meta.artworkUri?.toString()?.takeIf { it.isNotBlank() } ?: cached?.thumbnailUrl,
            )
        }
    }

    companion object {
        const val SCHEME_RAZORTUNE = "razortune"
        private const val YT_MUSIC_ORIGIN = "https://music.youtube.com"
        private const val YT_MUSIC_REFERER = "https://music.youtube.com/"
        private const val DEFAULT_YT_MUSIC_USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

        private const val ROOT_ID = "root"
        private const val TAB_HOME_ID = "tab_home"
        private const val TAB_PLAYLISTS_ID = "tab_playlists"
        private const val TAB_LIKED_ID = "tab_liked"
        private const val TAB_DOWNLOADED_ID = "tab_downloaded"
        private const val LIKED_PLAYLIST_ID = "LM"
        private const val INFO_SIGN_IN_ID = "info_sign_in"
        private const val PLAYLIST_PREFIX = "playlist:"
        private const val SEARCH_ALBUMS_PREFIX = "search_albums:"
        private const val SEARCH_SONGS_PREFIX = "search_songs:"
        private const val EXTRA_PLAYLIST_ID = "playlist_id"
        private const val EXTRA_SOURCE_TAG = "source_tag"
        private const val EXTRA_SEARCH_QUERY = "search_query"

        const val ACTION_TOGGLE_LIKE = "com.example.razortune.ACTION_TOGGLE_LIKE"

        fun buildMediaUri(videoId: String): Uri =
            "$SCHEME_RAZORTUNE://$videoId".toUri()
    }
}