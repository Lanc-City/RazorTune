package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.RecentSearchItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.searchHistoryDataStore by preferencesDataStore(name = "razortune_search_history")

class SearchHistoryStore(private val context: Context) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = true
    }
    private val writeMutex = Mutex()

    private object Keys {
        val RECENT_QUERIES_JSON = stringPreferencesKey("recent_queries_json")
        val RECENT_ITEMS_JSON = stringPreferencesKey("recent_items_json")
    }

    val recentQueriesFlow: Flow<List<String>> = context.searchHistoryDataStore.data
        .catch { emit(androidx.datastore.preferences.core.emptyPreferences()) }
        .map { prefs ->
            decodeQueries(prefs[Keys.RECENT_QUERIES_JSON])
        }

    val recentItemsFlow: Flow<List<RecentSearchItem>> = context.searchHistoryDataStore.data
        .catch { emit(androidx.datastore.preferences.core.emptyPreferences()) }
        .map { prefs ->
            decodeItems(prefs[Keys.RECENT_ITEMS_JSON])
        }

    suspend fun addQuery(query: String) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return
        writeMutex.withLock {
            runCatching {
                context.searchHistoryDataStore.edit { prefs ->
                    val current = decodeQueries(prefs[Keys.RECENT_QUERIES_JSON])
                    val updated = (listOf(trimmed) + current.filterNot { it.equals(trimmed, ignoreCase = true) })
                        .take(15)
                    prefs[Keys.RECENT_QUERIES_JSON] = json.encodeToString(updated)
                }
            }
        }
    }

    suspend fun removeQuery(query: String) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return
        writeMutex.withLock {
            runCatching {
                context.searchHistoryDataStore.edit { prefs ->
                    val current = decodeQueries(prefs[Keys.RECENT_QUERIES_JSON])
                    val updated = current.filterNot { it.equals(trimmed, ignoreCase = true) }
                    prefs[Keys.RECENT_QUERIES_JSON] = json.encodeToString(updated)
                }
            }
        }
    }

    suspend fun clearQueries() {
        writeMutex.withLock {
            runCatching {
                context.searchHistoryDataStore.edit { prefs ->
                    prefs.remove(Keys.RECENT_QUERIES_JSON)
                }
            }
        }
    }

    suspend fun addRecentItem(item: RecentSearchItem) {
        if (item.id.isBlank()) return
        writeMutex.withLock {
            runCatching {
                context.searchHistoryDataStore.edit { prefs ->
                    val current = decodeItems(prefs[Keys.RECENT_ITEMS_JSON])
                    val updated = (listOf(item) + current.filterNot { it.id == item.id })
                        .take(12)
                    prefs[Keys.RECENT_ITEMS_JSON] = json.encodeToString(updated)
                }
            }
        }
    }

    suspend fun removeRecentItem(id: String) {
        if (id.isBlank()) return
        writeMutex.withLock {
            runCatching {
                context.searchHistoryDataStore.edit { prefs ->
                    val current = decodeItems(prefs[Keys.RECENT_ITEMS_JSON])
                    val updated = current.filterNot { it.id == id }
                    prefs[Keys.RECENT_ITEMS_JSON] = json.encodeToString(updated)
                }
            }
        }
    }

    suspend fun clearRecentItems() {
        writeMutex.withLock {
            runCatching {
                context.searchHistoryDataStore.edit { prefs ->
                    prefs.remove(Keys.RECENT_ITEMS_JSON)
                }
            }
        }
    }

    private fun decodeQueries(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching { json.decodeFromString<List<String>>(raw) }.getOrDefault(emptyList())
    }

    private fun decodeItems(raw: String?): List<RecentSearchItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching { json.decodeFromString<List<RecentSearchItem>>(raw) }.getOrDefault(emptyList())
    }
}
