package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.RazorTuneApplication
import com.example.data.PlayEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class HistorySortOrder(val label: String) {
    NEWEST("Newest"),
    OLDEST("Oldest"),
    MOST_PLAYED("Most played"),
}

data class HistoryUiState(
    val events: List<PlayEvent> = emptyList(),
    val searchQuery: String = "",
    val sortOrder: HistorySortOrder = HistorySortOrder.NEWEST,
    val isLoading: Boolean = false,
)

class HistoryViewModel : ViewModel() {
    private val statsStore = RazorTuneApplication.instance.statsStore

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _sortOrder = MutableStateFlow(HistorySortOrder.NEWEST)
    val sortOrder: StateFlow<HistorySortOrder> = _sortOrder.asStateFlow()

    val uiState: StateFlow<HistoryUiState> = combine(
        statsStore.eventsFlow,
        _searchQuery,
        _sortOrder,
    ) { allEvents, query, sort ->
        val filtered = if (query.isBlank()) {
            allEvents
        } else {
            allEvents.filter {
                it.title.contains(query, ignoreCase = true) ||
                it.artist.contains(query, ignoreCase = true) ||
                (it.album?.contains(query, ignoreCase = true) == true)
            }
        }

        val sorted = when (sort) {
            HistorySortOrder.NEWEST -> filtered.sortedByDescending { it.timestampMs }
            HistorySortOrder.OLDEST -> filtered.sortedBy { it.timestampMs }
            HistorySortOrder.MOST_PLAYED -> {
                val playCounts = filtered.groupingBy { it.videoId }.eachCount()
                filtered.sortedWith(
                    compareByDescending<PlayEvent> { playCounts[it.videoId] ?: 0 }
                        .thenByDescending { it.timestampMs },
                )
            }
        }

        HistoryUiState(
            events = sorted,
            searchQuery = query,
            sortOrder = sort,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = HistoryUiState(isLoading = true),
    )

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun onSortOrderChange(order: HistorySortOrder) {
        _sortOrder.value = order
    }

    fun deleteHistoryEntry(timestampMs: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            statsStore.deleteEvent(timestampMs)
        }
    }

    fun clearHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            statsStore.clearStats()
        }
    }
}
