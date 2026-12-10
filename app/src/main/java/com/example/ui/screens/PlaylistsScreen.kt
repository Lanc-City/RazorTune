package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.OfflineDownloadManager
import com.example.model.ContentLayoutStyle
import com.example.model.DownloadStatus
import com.example.model.DownloadedPlaylistFolder
import com.example.model.DownloadedTrack
import com.example.model.PlaylistSummary
import com.example.model.Track
import com.example.ui.components.StudioEmptyCard
import com.example.ui.components.TrackRow
import com.example.ui.viewmodel.PlaylistsUiState
import kotlin.math.roundToInt

enum class LibraryCategory(val label: String) {
    TRACKS("Tracks"),
    PLAYLISTS("Playlists"),
    ARTISTS("Artists"),
    ALBUMS("Albums"),
}

enum class LibrarySortOption(val label: String) {
    DATE_ADDED("Date added"),
    RECENTLY_ADDED("Recently added"),
    ALPHABETICAL("Alphabetical"),
    CREATOR("Creator"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistsScreen(
    uiState: PlaylistsUiState,
    downloadedTracks: List<DownloadedTrack> = emptyList(),
    downloadedPlaylists: List<DownloadedPlaylistFolder> = emptyList(),
    singleDownloadedTracks: List<DownloadedTrack> = emptyList(),
    downloadStates: Map<String, DownloadStatus> = emptyMap(),
    currentTrackId: String? = null,
    onRefresh: () -> Unit,
    onNavigateToAccount: () -> Unit,
    onOpenPlaylist: (PlaylistSummary) -> Unit,
    onCreatePlaylist: ((String) -> Unit)? = null,
    onPlayTracks: (List<Track>, Int) -> Unit = { _, _ -> },
    onOpenTrackMenu: (Track) -> Unit = {},
    onDeletePlaylist: ((PlaylistSummary) -> Unit)? = null,
    thumbnailCornerRadius: Int = 16,
    contentLayoutStyle: ContentLayoutStyle = ContentLayoutStyle.STANDARD,
    modifier: Modifier = Modifier,
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Library, 1 = Downloaded
    var selectedCategory by rememberSaveable { mutableStateOf<LibraryCategory?>(null) }
    var selectedSortOption by rememberSaveable { mutableStateOf(LibrarySortOption.DATE_ADDED) }
    var isGridView by rememberSaveable(contentLayoutStyle) {
        mutableStateOf(contentLayoutStyle == ContentLayoutStyle.RAZORTUNE_EDITION)
    }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var isSearchExpanded by rememberSaveable { mutableStateOf(false) }

    var pendingDeletePlaylist by remember { mutableStateOf<PlaylistSummary?>(null) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var sortMenuExpanded by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val gridState = rememberLazyGridState()
    val gridColumns = if (contentLayoutStyle == ContentLayoutStyle.COMPACT) 3 else 2
    val itemSpacing = when (contentLayoutStyle) {
        ContentLayoutStyle.COMPACT -> 4.dp
        ContentLayoutStyle.STANDARD -> 8.dp
        ContentLayoutStyle.RAZORTUNE_EDITION -> 12.dp
    }
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomClearance = 200.dp + navBarBottom

    if (showCreatePlaylistDialog) {
        CreatePlaylistDialog(
            onDismiss = { showCreatePlaylistDialog = false },
            onCreate = { title ->
                showCreatePlaylistDialog = false
                onCreatePlaylist?.invoke(title)
            },
        )
    }

    pendingDeletePlaylist?.let { playlistToDelete ->
        AlertDialog(
            onDismissRequest = { pendingDeletePlaylist = null },
            title = { Text("Delete playlist?") },
            text = { Text("Are you sure you want to delete \"${playlistToDelete.title}\"? This action will also delete any offline downloads for this playlist.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        val p = playlistToDelete
                        pendingDeletePlaylist = null
                        onDeletePlaylist?.invoke(p)
                    },
                    modifier = Modifier.testTag("confirm_delete_playlist_button"),
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingDeletePlaylist = null },
                    modifier = Modifier.testTag("cancel_delete_playlist_button"),
                ) {
                    Text("Cancel")
                }
            },
        )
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.nav_playlists),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "Synced Library & Offline Downloads",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        IconButton(
                            onClick = { isSearchExpanded = !isSearchExpanded },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("toggle_library_search_button"),
                        ) {
                            Icon(
                                imageVector = if (isSearchExpanded) Icons.Rounded.Close else Icons.Rounded.Search,
                                contentDescription = "Toggle Search",
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }

                        IconButton(
                            onClick = { isGridView = !isGridView },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("toggle_list_grid_view_button"),
                        ) {
                            Icon(
                                imageVector = if (isGridView) Icons.AutoMirrored.Rounded.ViewList else Icons.Rounded.GridView,
                                contentDescription = if (isGridView) "Switch to List View" else "Switch to Grid View",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }

                        if (selectedTab == 0 && uiState !is PlaylistsUiState.SignedOut) {
                            IconButton(
                                onClick = onRefresh,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("refresh_playlists_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Refresh playlists",
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }

                if (isSearchExpanded || searchQuery.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(if (selectedTab == 0) "Search library..." else "Search downloaded tracks...")
                        },
                        leadingIcon = {
                            Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.testTag("clear_search_query_button"),
                                ) {
                                    Icon(imageVector = Icons.Rounded.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("downloads_library_search_filter"),
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .testTag("playlists_tab_library"),
                        label = { Text("Library") },
                    )
                    SegmentedButton(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .testTag("playlists_tab_downloaded"),
                        label = {
                            val suffix = if (downloadedTracks.isNotEmpty()) " (${downloadedTracks.size})" else ""
                            Text("Downloaded$suffix")
                        },
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp),
                ) {
                    items(LibraryCategory.entries) { category ->
                        val isSelected = selectedCategory == category
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedCategory = if (isSelected) null else category
                            },
                            label = { Text(category.label) },
                            shape = RoundedCornerShape(20.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = MaterialTheme.colorScheme.outlineVariant,
                                selectedBorderColor = MaterialTheme.colorScheme.primary,
                            ),
                            modifier = Modifier.testTag("filter_chip_${category.name.lowercase()}"),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Box {
                        Surface(
                            onClick = { sortMenuExpanded = true },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant,
                            ),
                            modifier = Modifier.testTag("sort_dropdown_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SwapVert,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = selectedSortOption.label,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDropDown,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = sortMenuExpanded,
                            onDismissRequest = { sortMenuExpanded = false },
                        ) {
                            LibrarySortOption.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = option.label,
                                            fontWeight = if (option == selectedSortOption) FontWeight.Bold else FontWeight.Normal,
                                            color = if (option == selectedSortOption) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                        )
                                    },
                                    onClick = {
                                        selectedSortOption = option
                                        sortMenuExpanded = false
                                    },
                                )
                            }
                        }
                    }

                    Text(
                        text = if (isGridView) "Grid view" else "List view",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (selectedTab == 1) {
                    val filteredPlaylists = remember(downloadedPlaylists, searchQuery, selectedCategory, selectedSortOption) {
                        var list = downloadedPlaylists
                        if (selectedCategory != null && selectedCategory != LibraryCategory.PLAYLISTS && selectedCategory != LibraryCategory.ALBUMS) {
                            list = emptyList()
                        } else if (searchQuery.isNotBlank()) {
                            list = list.filter { it.title.contains(searchQuery, ignoreCase = true) }
                        }
                        sortDownloadedPlaylists(list, selectedSortOption)
                    }

                    val filteredSingles = remember(singleDownloadedTracks, searchQuery, selectedCategory, selectedSortOption) {
                        val tracks = singleDownloadedTracks.map { it.toTrack() }
                        val list = if (selectedCategory != null && selectedCategory != LibraryCategory.TRACKS) {
                            emptyList()
                        } else if (searchQuery.isNotBlank()) {
                            tracks.filter {
                                it.title.contains(searchQuery, ignoreCase = true) ||
                                        it.artist.contains(searchQuery, ignoreCase = true)
                            }
                        } else {
                            tracks
                        }
                        sortTracks(list, selectedSortOption)
                    }

                    val totalOfflineBytes = remember(downloadedTracks) {
                        downloadedTracks.sumOf { it.fileSizeBytes }
                    }

                    val hasAnyDownloads = downloadedPlaylists.isNotEmpty() || singleDownloadedTracks.isNotEmpty() || downloadedTracks.isNotEmpty()
                    val hasMatchingResults = filteredPlaylists.isNotEmpty() || filteredSingles.isNotEmpty()

                    if (!hasAnyDownloads) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(24.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DownloadDone,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(48.dp),
                                )
                                Text(
                                    text = "No offline songs yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Tap the 3-dot menu on any track or Download All inside a playlist to listen without internet.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else if (!hasMatchingResults) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "No matching downloaded content found",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        if (isGridView) {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(gridColumns),
                                state = gridState,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("downloaded_tracks_list"),
                                contentPadding = PaddingValues(top = 4.dp, bottom = bottomClearance),
                                horizontalArrangement = Arrangement.spacedBy(itemSpacing),
                                verticalArrangement = Arrangement.spacedBy(itemSpacing),
                            ) {
                                items(filteredPlaylists, key = { "dl_p_${it.playlistId}" }) { folder ->
                                    val summary = PlaylistSummary(
                                        id = folder.playlistId,
                                        title = folder.title,
                                        subtitle = "${folder.tracks.size} offline songs",
                                        songCountText = "${folder.tracks.size} songs",
                                        thumbnailUrl = folder.tracks.firstOrNull()?.thumbnailUrl,
                                    )
                                    PlaylistGridCard(
                                        playlist = summary,
                                        thumbnailCornerRadius = thumbnailCornerRadius,
                                        onClick = { onOpenPlaylist(summary) },
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("downloaded_tracks_list"),
                                contentPadding = PaddingValues(top = 4.dp, bottom = bottomClearance),
                                verticalArrangement = Arrangement.spacedBy(itemSpacing),
                            ) {
                                item(key = "offline_header") {
                                    Text(
                                        text = "${downloadedTracks.size} tracks • ${OfflineDownloadManager.formatBytes(totalOfflineBytes)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(bottom = 8.dp),
                                    )
                                }

                                if (filteredPlaylists.isNotEmpty()) {
                                    items(filteredPlaylists, key = { "dl_p_${it.playlistId}" }) { folder ->
                                        val summary = PlaylistSummary(
                                            id = folder.playlistId,
                                            title = folder.title,
                                            subtitle = "${folder.tracks.size} offline songs • ${OfflineDownloadManager.formatBytes(folder.totalSizeBytes)}",
                                            songCountText = "${folder.tracks.size} songs",
                                            thumbnailUrl = folder.tracks.firstOrNull()?.thumbnailUrl,
                                        )
                                        PlaylistCardRow(
                                            playlist = summary,
                                            thumbnailCornerRadius = thumbnailCornerRadius,
                                            onClick = { onOpenPlaylist(summary) },
                                        )
                                    }
                                }

                                if (filteredSingles.isNotEmpty()) {
                                    itemsIndexed(
                                        items = filteredSingles,
                                        key = { index, track -> "offline_single_${index}_${track.videoId}" },
                                    ) { index, track ->
                                        TrackRow(
                                            track = track,
                                            isCurrentTrack = track.videoId == currentTrackId,
                                            onClick = { onPlayTracks(filteredSingles, index) },
                                            thumbnailCornerRadius = thumbnailCornerRadius,
                                            contentLayoutStyle = contentLayoutStyle,
                                            downloadStatus = downloadStates[track.videoId] ?: DownloadStatus.DOWNLOADED,
                                            trailingContent = {
                                                IconButton(
                                                    onClick = { onOpenTrackMenu(track) },
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .testTag("track_more_${track.videoId}"),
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
                                }
                            }
                        }
                    }
                } else {
                    when (uiState) {
                        is PlaylistsUiState.SignedOut -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                StudioEmptyCard(
                                    title = stringResource(R.string.playlists_signed_out_title),
                                    subtitle = stringResource(R.string.playlists_signed_out_subtitle),
                                    actionLabel = stringResource(R.string.action_go_to_account),
                                    actionTestTag = "go_to_account_button",
                                    onActionClick = onNavigateToAccount,
                                )
                            }
                        }

                        is PlaylistsUiState.Loading -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                    Text(
                                        text = "Syncing your YouTube Music library…",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        is PlaylistsUiState.Error -> {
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
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = onRefresh,
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("playlists_retry_button"),
                                        ) {
                                            Text("Retry Sync")
                                        }
                                        if (downloadedTracks.isNotEmpty()) {
                                            Button(
                                                onClick = { selectedTab = 1 },
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("playlists_open_downloaded_button"),
                                            ) {
                                                Text("Open Downloaded")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        is PlaylistsUiState.Success -> {
                            val filteredPlaylists = remember(uiState.playlists, searchQuery, selectedCategory, selectedSortOption) {
                                var list = uiState.playlists
                                val category = selectedCategory
                                if (category != null) {
                                    list = when (category) {
                                        LibraryCategory.PLAYLISTS -> list.filter { !it.isLikedSongs }
                                        LibraryCategory.TRACKS -> list.filter { it.isLikedSongs }
                                        LibraryCategory.ALBUMS -> list.filter { it.subtitle.contains("Album", ignoreCase = true) }
                                        LibraryCategory.ARTISTS -> list.filter { it.subtitle.contains("Artist", ignoreCase = true) }
                                    }
                                }
                                if (searchQuery.isNotBlank()) {
                                    list = list.filter {
                                        it.title.contains(searchQuery, ignoreCase = true) ||
                                                it.subtitle.contains(searchQuery, ignoreCase = true)
                                    }
                                }
                                sortPlaylists(list, selectedSortOption)
                            }

                            if (uiState.playlists.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "No playlists found in your YouTube Music library.",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            } else if (filteredPlaylists.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "No matching items found for \"$searchQuery\"",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            } else {
                                if (isGridView) {
                                    LazyVerticalGrid(
                                        columns = GridCells.Fixed(gridColumns),
                                        state = gridState,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .testTag("playlists_list"),
                                        contentPadding = PaddingValues(top = 4.dp, bottom = bottomClearance),
                                        horizontalArrangement = Arrangement.spacedBy(itemSpacing),
                                        verticalArrangement = Arrangement.spacedBy(itemSpacing),
                                    ) {
                                        items(filteredPlaylists, key = { "grid_${it.id}" }) { playlist ->
                                            PlaylistGridCard(
                                                playlist = playlist,
                                                thumbnailCornerRadius = thumbnailCornerRadius,
                                                onClick = { onOpenPlaylist(playlist) },
                                                onDeletePlaylist = { p -> pendingDeletePlaylist = p },
                                            )
                                        }
                                    }
                                } else {
                                    LazyColumn(
                                        state = listState,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .testTag("playlists_list"),
                                        contentPadding = PaddingValues(top = 4.dp, bottom = bottomClearance),
                                        verticalArrangement = Arrangement.spacedBy(itemSpacing),
                                    ) {
                                        items(filteredPlaylists, key = { "list_${it.id}" }) { playlist ->
                                            PlaylistCardRow(
                                                playlist = playlist,
                                                thumbnailCornerRadius = thumbnailCornerRadius,
                                                onClick = { onOpenPlaylist(playlist) },
                                                onDeletePlaylist = { p -> pendingDeletePlaylist = p },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (selectedTab == 0 && uiState is PlaylistsUiState.Success) {
            Surface(
                onClick = { showCreatePlaylistDialog = true },
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shadowElevation = 6.dp,
                tonalElevation = 2.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 80.dp, end = 16.dp)
                    .testTag("create_playlist_fab"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "New playlist",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
    }
}

@Composable
private fun CreatePlaylistDialog(
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit,
) {
    var titleText by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New playlist") },
        text = {
            Column {
                Text(
                    text = "Give your playlist a title",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = titleText,
                    onValueChange = { titleText = it },
                    placeholder = { Text("Playlist name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_playlist_title_input"),
                )
            }
        },
        confirmButton = {
            Button(
                enabled = titleText.isNotBlank(),
                onClick = { onCreate(titleText.trim()) },
                modifier = Modifier.testTag("create_playlist_confirm_button"),
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("create_playlist_cancel_button"),
            ) {
                Text("Cancel")
            }
        },
    )
}

private fun sortPlaylists(playlists: List<PlaylistSummary>, sortOption: LibrarySortOption): List<PlaylistSummary> {
    return when (sortOption) {
        LibrarySortOption.DATE_ADDED -> playlists
        LibrarySortOption.RECENTLY_ADDED -> playlists.reversed()
        LibrarySortOption.ALPHABETICAL -> playlists.sortedBy { it.title.lowercase() }
        LibrarySortOption.CREATOR -> playlists.sortedBy { it.subtitle.lowercase() }
    }
}

private fun sortDownloadedPlaylists(folders: List<DownloadedPlaylistFolder>, sortOption: LibrarySortOption): List<DownloadedPlaylistFolder> {
    return when (sortOption) {
        LibrarySortOption.DATE_ADDED -> folders
        LibrarySortOption.RECENTLY_ADDED -> folders.reversed()
        LibrarySortOption.ALPHABETICAL -> folders.sortedBy { it.title.lowercase() }
        LibrarySortOption.CREATOR -> folders.sortedBy {
            (it.tracks.firstOrNull()?.artist ?: it.title).lowercase()
        }
    }
}

private fun sortTracks(tracks: List<Track>, sortOption: LibrarySortOption): List<Track> {
    return when (sortOption) {
        LibrarySortOption.DATE_ADDED -> tracks
        LibrarySortOption.RECENTLY_ADDED -> tracks.reversed()
        LibrarySortOption.ALPHABETICAL -> tracks.sortedBy { it.title.lowercase() }
        LibrarySortOption.CREATOR -> tracks.sortedBy { it.artist.lowercase() }
    }
}

@Composable
private fun PlaylistGridCard(
    playlist: PlaylistSummary,
    thumbnailCornerRadius: Int,
    onClick: () -> Unit,
    onDeletePlaylist: ((PlaylistSummary) -> Unit)? = null,
) {
    val thumbRadius = (thumbnailCornerRadius * 12f / 16f).roundToInt().coerceIn(0, 28).dp
    val cardShape = RoundedCornerShape((thumbnailCornerRadius + 2).coerceIn(10, 22).dp)
    val thumbShape = RoundedCornerShape(thumbRadius)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = cardShape,
            )
            .clickable(onClick = onClick)
            .testTag("playlist_card_${playlist.id}"),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = cardShape,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(thumbShape)
                        .background(
                            if (playlist.isLikedSongs) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                        )
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant,
                            shape = thumbShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (playlist.isLikedSongs) {
                            Icons.Rounded.Favorite
                        } else {
                            Icons.AutoMirrored.Rounded.PlaylistPlay
                        },
                        contentDescription = null,
                        tint = if (playlist.isLikedSongs) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(38.dp),
                    )
                    if (!playlist.thumbnailUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = playlist.thumbnailUrl,
                            contentDescription = "${playlist.title} cover",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize(),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = playlist.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = playlist.songCountText ?: playlist.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (!playlist.isLikedSongs && playlist.id != "LM" && playlist.id != "VLLM" && onDeletePlaylist != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp),
                ) {
                    var menuExpanded by remember { mutableStateOf(false) }
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(36.dp)
                            .testTag("playlist_grid_menu_${playlist.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "Playlist options",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text("Delete playlist", color = MaterialTheme.colorScheme.error) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onDeletePlaylist(playlist)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaylistCardRow(
    playlist: PlaylistSummary,
    thumbnailCornerRadius: Int = 16,
    onClick: () -> Unit,
    onDeletePlaylist: ((PlaylistSummary) -> Unit)? = null,
) {
    val thumbRadius = (thumbnailCornerRadius * 12f / 16f).roundToInt().coerceIn(0, 28).dp
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = MaterialTheme.shapes.medium,
            )
            .clickable(onClick = onClick)
            .testTag("playlist_card_${playlist.id}"),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.medium,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 76.dp)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(thumbRadius))
                    .background(
                        if (playlist.isLikedSongs) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (playlist.isLikedSongs) {
                        Icons.Rounded.Favorite
                    } else {
                        Icons.AutoMirrored.Rounded.PlaylistPlay
                    },
                    contentDescription = null,
                    tint = if (playlist.isLikedSongs) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(28.dp),
                )
                if (!playlist.thumbnailUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = playlist.thumbnailUrl,
                        contentDescription = "${playlist.title} cover",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize(),
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = playlist.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = playlist.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (!playlist.isLikedSongs && playlist.id != "LM" && playlist.id != "VLLM" && onDeletePlaylist != null) {
                var menuExpanded by remember { mutableStateOf(false) }
                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("playlist_card_menu_${playlist.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "Playlist options",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text("Delete playlist", color = MaterialTheme.colorScheme.error) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onDeletePlaylist(playlist)
                            },
                        )
                    }
                }
            } else {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = "Open playlist",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
