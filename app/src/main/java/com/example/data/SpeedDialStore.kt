package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.Track
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.speedDialDataStore by preferencesDataStore(name = "razortune_speed_dial")

class SpeedDialStore(private val context: Context) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = true
    }
    private val writeMutex = Mutex()

    private object Keys {
        val PINNED_TRACKS_JSON = stringPreferencesKey("pinned_tracks_json")
    }

    val pinnedTracksFlow: Flow<List<Track>> = context.speedDialDataStore.data
        .catch { emit(androidx.datastore.preferences.core.emptyPreferences()) }
        .map { prefs ->
            decodeTracks(prefs[Keys.PINNED_TRACKS_JSON])
        }

    suspend fun pinTrack(track: Track) {
        if (track.videoId.isBlank()) return
        writeMutex.withLock {
            runCatching {
                context.speedDialDataStore.edit { prefs ->
                    val current = decodeTracks(prefs[Keys.PINNED_TRACKS_JSON])
                    val updated = (listOf(track) + current.filterNot { it.videoId == track.videoId })
                        .distinctBy { it.videoId }
                        .take(12)
                    prefs[Keys.PINNED_TRACKS_JSON] = json.encodeToString(updated)
                }
            }
        }
    }

    suspend fun unpinTrack(videoId: String) {
        if (videoId.isBlank()) return
        writeMutex.withLock {
            runCatching {
                context.speedDialDataStore.edit { prefs ->
                    val current = decodeTracks(prefs[Keys.PINNED_TRACKS_JSON])
                    val updated = current.filterNot { it.videoId == videoId }
                    prefs[Keys.PINNED_TRACKS_JSON] = json.encodeToString(updated)
                }
            }
        }
    }

    private fun decodeTracks(raw: String?): List<Track> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching { json.decodeFromString<List<Track>>(raw) }.getOrDefault(emptyList())
    }
}
