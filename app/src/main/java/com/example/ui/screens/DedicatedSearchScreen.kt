package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.ContentLayoutStyle
import com.example.model.DownloadStatus
import com.example.model.RecentItemType
import com.example.model.RecentSearchItem
import com.example.model.SearchFilterOption
import com.example.model.SearchResultItem
import com.example.model.Track
import com.example.ui.components.TrackRow
import com.example.ui.viewmodel.SearchUiState

@Composable
fun DedicatedSearchScreen(
    query: String,
    selectedFilter: SearchFilterOption,
    uiState: SearchUiState,
    recentQueries: List<String>,
    recentItems: List<RecentSearchItem>,
    currentTrackId: String?,
    thumbnailCornerRadius: Int = 16,
    contentLayoutStyle: ContentLayoutStyle = ContentLayoutStyle.STANDARD,
    downloadStates: Map<String, DownloadStatus> = emptyMap(),
    onQueryChange: (String) -> Unit,
    onSelectFilter: (SearchFilterOption) -> Unit,
    onSubmitSearch: () -> Unit,
    onRemoveQuery: (String) -> Unit,
    onClearQueries: () -> Unit,
    onRemoveRecentItem: (String) -> Unit,
    onClearRecentItems: () -> Unit,
    onAddRecentItem: (RecentSearchItem) -> Unit,
    onOpenStats: () -> Unit = {},
    onOpenSettings: () -> Unit,
    onOpenAccount: () -> Unit = onOpenSettings,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onOpenTrackMenu: (Track) -> Unit,
    onOpenPlaylistOrAlbum: (id: String, title: String) -> Unit,
    onOpenArtist: (artistId: String, artistName: String) -> Unit,
    onLoadMore: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    var showProfileDropdown by remember { mutableStateOf(false) }

    val voiceSearchLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenText = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spokenText.isNullOrBlank()) {
                onQueryChange(spokenText)
                onSubmitSearch()
            }
        }
    }

    LaunchedEffect(Unit) {
        if (query.isBlank()) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                // Top Search Bar Section with Full-Width CircleShape Pill Box
                OutlinedTextField(
                    value = query,
                    onValueChange = { q -> onQueryChange(q) },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (query.isNotBlank()) {
                                IconButton(
                                    onClick = {
                                        onQueryChange("")
                                        focusManager.clearFocus()
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("dedicated_search_clear_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear search",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            } else {
                                IconButton(
                                    onClick = {
                                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                            putExtra(
                                                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
                                            )
                                            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to search RazorTune…")
                                        }
                                        runCatching { voiceSearchLauncher.launch(intent) }
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("dedicated_search_voice_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Mic,
                                        contentDescription = "Voice search",
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }

                            // Profile avatar button on top right of search bar
                            Box {
                                IconButton(
                                    onClick = { showProfileDropdown = true },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("dedicated_search_profile_button"),
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        modifier = Modifier.size(32.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.AccountCircle,
                                                contentDescription = "Profile and Account",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(24.dp),
                                            )
                                        }
                                    }
                                }

                                DropdownMenu(
                                    expanded = showProfileDropdown,
                                    onDismissRequest = { showProfileDropdown = false },
                                    modifier = Modifier
                                        .width(260.dp)
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Account & Sync") },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.Login,
                                                contentDescription = null,
                                            )
                                        },
                                        onClick = {
                                            showProfileDropdown = false
                                            onOpenAccount()
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Listening Stats") },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Rounded.BarChart,
                                                contentDescription = null,
                                            )
                                        },
                                        onClick = {
                                            showProfileDropdown = false
                                            onOpenStats()
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Settings") },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Rounded.Settings,
                                                contentDescription = null,
                                            )
                                        },
                                        onClick = {
                                            showProfileDropdown = false
                                            onOpenSettings()
                                        },
                                    )
                                }
                            }
                        }
                    },
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            focusManager.clearFocus()
                            onSubmitSearch()
                        },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .testTag("dedicated_search_input"),
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Active Query Filter Chips Row
                if (query.isNotBlank()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        items(SearchFilterOption.entries, key = { it.name }) { option ->
                            val selected = selectedFilter == option
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectFilter(option) },
                                label = {
                                    Text(
                                        text = option.label,
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                },
                                shape = CircleShape,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }

            // Body Area: Empty-Query State vs Active-Query State
            if (query.isBlank()) {
                // Empty Query State: "From recent searches" + "Recent searches"
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("search_idle_state_list"),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 144.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    // Section 1: From recent searches (horizontal row of tapped items)
                    if (recentItems.isNotEmpty()) {
                        item(key = "from_recent_searches_section") {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "From recent searches",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    IconButton(
                                        onClick = onClearRecentItems,
                                        modifier = Modifier.size(32.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Clear recent items",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    contentPadding = PaddingValues(end = 4.dp),
                                ) {
                                    items(recentItems, key = { it.id }) { recent ->
                                        val cardShape = RoundedCornerShape(thumbnailCornerRadius.dp)
                                        Surface(
                                            shape = cardShape,
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            modifier = Modifier
                                                .width(130.dp)
                                                .clip(cardShape)
                                                .clickable {
                                                    when (recent.type) {
                                                        RecentItemType.SONG -> {
                                                            onPlayTrack(
                                                                Track(
                                                                    videoId = recent.id,
                                                                    title = recent.title,
                                                                    artist = recent.subtitle,
                                                                    thumbnailUrl = recent.thumbnailUrl,
                                                                ),
                                                                emptyList(),
                                                            )
                                                        }
                                                        RecentItemType.ALBUM, RecentItemType.PLAYLIST -> {
                                                            onOpenPlaylistOrAlbum(recent.id, recent.title)
                                                        }
                                                        RecentItemType.ARTIST -> {
                                                            onOpenArtist(recent.id, recent.title)
                                                        }
                                                    }
                                                },
                                        ) {
                                            Box {
                                                Column(
                                                    modifier = Modifier.padding(8.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                ) {
                                                    Surface(
                                                        shape = cardShape,
                                                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                                        modifier = Modifier
                                                            .size(114.dp)
                                                            .clip(cardShape),
                                                    ) {
                                                        if (!recent.thumbnailUrl.isNullOrBlank()) {
                                                            AsyncImage(
                                                                model = recent.thumbnailUrl,
                                                                contentDescription = recent.title,
                                                                contentScale = ContentScale.Crop,
                                                                modifier = Modifier.fillMaxSize(),
                                                            )
                                                        } else {
                                                            Box(contentAlignment = Alignment.Center) {
                                                                Icon(
                                                                    imageVector = when (recent.type) {
                                                                        RecentItemType.SONG -> Icons.Rounded.MusicNote
                                                                        RecentItemType.ALBUM -> Icons.Rounded.Album
                                                                        RecentItemType.PLAYLIST -> Icons.AutoMirrored.Rounded.PlaylistPlay
                                                                        RecentItemType.ARTIST -> Icons.Rounded.Person
                                                                    },
                                                                    contentDescription = null,
                                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                )
                                                            }
                                                        }
                                                    }

                                                    Spacer(modifier = Modifier.height(6.dp))

                                                    Text(
                                                        text = recent.title,
                                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        textAlign = TextAlign.Center,
                                                    )
                                                    Text(
                                                        text = recent.subtitle,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        textAlign = TextAlign.Center,
                                                    )
                                                }

                                                IconButton(
                                                    onClick = { onRemoveRecentItem(recent.id) },
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .size(28.dp)
                                                        .padding(2.dp),
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Close,
                                                        contentDescription = "Remove item",
                                                        tint = Color.White,
                                                        modifier = Modifier
                                                            .size(16.dp)
                                                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                                            .padding(2.dp),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Section 2: Recent searches (query history list)
                    if (recentQueries.isNotEmpty()) {
                        item(key = "recent_queries_section_header") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Recent searches",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                IconButton(
                                    onClick = onClearQueries,
                                    modifier = Modifier.size(32.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear search history",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }

                        items(recentQueries, key = { "query_$it" }) { queryItem ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.small)
                                    .clickable {
                                        onQueryChange(queryItem)
                                        onSubmitSearch()
                                    }
                                    .padding(vertical = 10.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.History,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )

                                Spacer(modifier = Modifier.width(14.dp))

                                Text(
                                    text = queryItem,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )

                                // Trailing diagonal arrow auto-fills query into text box
                                IconButton(
                                    onClick = { onQueryChange(queryItem) },
                                    modifier = Modifier.size(32.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = "Fill search text",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }

                                IconButton(
                                    onClick = { onRemoveQuery(queryItem) },
                                    modifier = Modifier.size(32.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Remove query",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }

                    if (recentQueries.isEmpty() && recentItems.isEmpty()) {
                        item(key = "search_history_empty_placeholder") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                    modifier = Modifier.size(48.dp),
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = stringResource(R.string.search_idle_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(R.string.search_idle_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            } else {
                // Active Query Results State
                val allSongs = remember(uiState) {
                    if (uiState is SearchUiState.Success) {
                        uiState.results
                            .filterIsInstance<SearchResultItem.SongResult>()
                            .map { it.track }
                    } else {
                        emptyList()
                    }
                }

                when (uiState) {
                    is SearchUiState.Idle -> Unit
                    is SearchUiState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                CircularProgressIndicator()
                                Text(
                                    text = "Searching ${selectedFilter.label.lowercase()}…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    is SearchUiState.Error -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(24.dp),
                            ) {
                                Text(
                                    text = uiState.message,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.error,
                                    textAlign = TextAlign.Center,
                                )
                                Button(
                                    onClick = onSubmitSearch,
                                    modifier = Modifier.testTag("dedicated_search_retry_button"),
                                ) {
                                    Text("Retry")
                                }
                            }
                        }
                    }

                    is SearchUiState.Success -> {
                        if (uiState.results.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "No results found for \"$query\"",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        } else {
                            val resultSpacing = when (contentLayoutStyle) {
                                ContentLayoutStyle.COMPACT -> 2.dp
                                ContentLayoutStyle.STANDARD -> 4.dp
                                ContentLayoutStyle.RAZORTUNE_EDITION -> 8.dp
                            }

                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("dedicated_search_results_list"),
                                contentPadding = PaddingValues(top = 4.dp, bottom = 144.dp),
                                verticalArrangement = Arrangement.spacedBy(resultSpacing),
                            ) {
                                items(
                                    items = uiState.results,
                                    key = { it.key },
                                ) { item ->
                                    when (item) {
                                        is SearchResultItem.SongResult -> {
                                            TrackRow(
                                                track = item.track,
                                                isCurrentTrack = item.track.videoId == currentTrackId,
                                                onClick = {
                                                    onAddRecentItem(
                                                        RecentSearchItem(
                                                            id = item.track.videoId,
                                                            title = item.track.title,
                                                            subtitle = item.track.artist,
                                                            thumbnailUrl = item.track.thumbnailUrl,
                                                            type = RecentItemType.SONG,
                                                        ),
                                                    )
                                                    onPlayTrack(item.track, allSongs)
                                                },
                                                thumbnailCornerRadius = thumbnailCornerRadius,
                                                contentLayoutStyle = contentLayoutStyle,
                                                downloadStatus = downloadStates[item.track.videoId]
                                                    ?: DownloadStatus.NOT_DOWNLOADED,
                                                trailingContent = {
                                                    IconButton(
                                                        onClick = { onOpenTrackMenu(item.track) },
                                                        modifier = Modifier
                                                            .minimumInteractiveComponentSize()
                                                            .testTag("dedicated_track_more_${item.track.videoId}"),
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.MoreVert,
                                                            contentDescription = "Track options",
                                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        )
                                                    }
                                                },
                                            )
                                        }

                                        is SearchResultItem.AlbumResult -> {
                                            CollectionResultRow(
                                                title = item.album.title,
                                                subtitle = "Album • ${item.album.artist}",
                                                thumbnailUrl = item.album.thumbnailUrl,
                                                fallbackIcon = Icons.Rounded.Album,
                                                thumbnailCornerRadius = thumbnailCornerRadius,
                                                contentLayoutStyle = contentLayoutStyle,
                                                onClick = {
                                                    onAddRecentItem(
                                                        RecentSearchItem(
                                                            id = item.album.browseId,
                                                            title = item.album.title,
                                                            subtitle = "Album • ${item.album.artist}",
                                                            thumbnailUrl = item.album.thumbnailUrl,
                                                            type = RecentItemType.ALBUM,
                                                        ),
                                                    )
                                                    onOpenPlaylistOrAlbum(
                                                        item.album.browseId,
                                                        item.album.title,
                                                    )
                                                },
                                            )
                                        }

                                        is SearchResultItem.PlaylistResult -> {
                                            CollectionResultRow(
                                                title = item.playlist.title,
                                                subtitle = item.playlist.subtitle,
                                                thumbnailUrl = item.playlist.thumbnailUrl,
                                                fallbackIcon = Icons.AutoMirrored.Rounded.PlaylistPlay,
                                                thumbnailCornerRadius = thumbnailCornerRadius,
                                                contentLayoutStyle = contentLayoutStyle,
                                                onClick = {
                                                    onAddRecentItem(
                                                        RecentSearchItem(
                                                            id = item.playlist.id,
                                                            title = item.playlist.title,
                                                            subtitle = item.playlist.subtitle,
                                                            thumbnailUrl = item.playlist.thumbnailUrl,
                                                            type = RecentItemType.PLAYLIST,
                                                        ),
                                                    )
                                                    onOpenPlaylistOrAlbum(
                                                        item.playlist.id,
                                                        item.playlist.title,
                                                    )
                                                },
                                            )
                                        }

                                        is SearchResultItem.ArtistResult -> {
                                            ArtistResultRow(
                                                name = item.artist.name,
                                                subtitle = item.artist.subtitle ?: "Artist",
                                                thumbnailUrl = item.artist.thumbnailUrl,
                                                contentLayoutStyle = contentLayoutStyle,
                                                onClick = {
                                                    onAddRecentItem(
                                                        RecentSearchItem(
                                                            id = item.artist.id,
                                                            title = item.artist.name,
                                                            subtitle = item.artist.subtitle ?: "Artist",
                                                            thumbnailUrl = item.artist.thumbnailUrl,
                                                            type = RecentItemType.ARTIST,
                                                        ),
                                                    )
                                                    onOpenArtist(
                                                        item.artist.id,
                                                        item.artist.name,
                                                    )
                                                },
                                            )
                                        }
                                    }
                                }

                                if (uiState.continuationToken != null) {
                                    item(key = "dedicated_search_loading_more_footer") {
                                        LaunchedEffect(Unit) {
                                            onLoadMore()
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 16.dp)
                                                .testTag("dedicated_search_loading_more_footer"),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CollectionResultRow(
    title: String,
    subtitle: String,
    thumbnailUrl: String?,
    fallbackIcon: ImageVector,
    thumbnailCornerRadius: Int = 16,
    contentLayoutStyle: ContentLayoutStyle = ContentLayoutStyle.STANDARD,
    onClick: () -> Unit,
) {
    val cornerDp = (thumbnailCornerRadius * 10f / 16f).dp
    val thumbShape = RoundedCornerShape(cornerDp)
    val minRowHeight = when (contentLayoutStyle) {
        ContentLayoutStyle.COMPACT -> 48.dp
        ContentLayoutStyle.STANDARD -> 64.dp
        ContentLayoutStyle.RAZORTUNE_EDITION -> 76.dp
    }
    val thumbSize = when (contentLayoutStyle) {
        ContentLayoutStyle.COMPACT -> 40.dp
        ContentLayoutStyle.STANDARD -> 52.dp
        ContentLayoutStyle.RAZORTUNE_EDITION -> 60.dp
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = minRowHeight)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(thumbSize)
                .clip(thumbShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = thumbShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = fallbackIcon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp),
            )
            if (!thumbnailUrl.isNullOrBlank()) {
                AsyncImage(
                    model = thumbnailUrl,
                    contentDescription = "$title artwork",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ArtistResultRow(
    name: String,
    subtitle: String,
    thumbnailUrl: String?,
    contentLayoutStyle: ContentLayoutStyle = ContentLayoutStyle.STANDARD,
    onClick: () -> Unit,
) {
    val minRowHeight = when (contentLayoutStyle) {
        ContentLayoutStyle.COMPACT -> 48.dp
        ContentLayoutStyle.STANDARD -> 64.dp
        ContentLayoutStyle.RAZORTUNE_EDITION -> 76.dp
    }
    val thumbSize = when (contentLayoutStyle) {
        ContentLayoutStyle.COMPACT -> 40.dp
        ContentLayoutStyle.STANDARD -> 52.dp
        ContentLayoutStyle.RAZORTUNE_EDITION -> 60.dp
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = minRowHeight)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(thumbSize)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp),
            )
            if (!thumbnailUrl.isNullOrBlank()) {
                AsyncImage(
                    model = thumbnailUrl,
                    contentDescription = "$name artwork",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
