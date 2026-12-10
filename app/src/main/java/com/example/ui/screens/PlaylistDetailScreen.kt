package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.ArtworkPaletteColors
import com.example.model.ContentLayoutStyle
import com.example.model.DownloadStatus
import com.example.model.Track
import com.example.ui.components.TrackRow
import com.example.ui.theme.ArtworkPaletteExtractor
import com.example.ui.viewmodel.PlaylistDetailUiState

@Composable
fun PlaylistDetailScreen(
    fallbackTitle: String,
    uiState: PlaylistDetailUiState,
    currentTrackId: String?,
    thumbnailCornerRadius: Int = 20,
    contentLayoutStyle: ContentLayoutStyle = ContentLayoutStyle.STANDARD,
    downloadStates: Map<String, DownloadStatus> = emptyMap(),
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onPlayTracks: (List<Track>, Int) -> Unit,
    onDownloadAll: (List<Track>) -> Unit = {},
    onOpenTrackMenu: (Track) -> Unit,
    onDeletePlaylist: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var playlistSearchQuery by remember { mutableStateOf("") }
    var showSearchField by remember { mutableStateOf(false) }
    var sortAscending by remember { mutableStateOf(true) }
    var sortOption by remember { mutableStateOf(0) } // 0 = Default, 1 = Title, 2 = Duration
    var isFavorite by remember { mutableStateOf(false) }

    val successState = uiState as? PlaylistDetailUiState.Success
    val playlistTitle = successState?.title ?: fallbackTitle
    var albumPalette by remember { mutableStateOf<ArtworkPaletteColors?>(null) }

    LaunchedEffect(successState?.thumbnailUrl) {
        val url = successState?.thumbnailUrl
        if (!url.isNullOrBlank()) {
            val extracted = ArtworkPaletteExtractor.extract(context, url)
            if (extracted != null) {
                albumPalette = extracted
            }
        }
    }

    val baseBackground = MaterialTheme.colorScheme.background
    val albumAccentColor = remember(albumPalette) {
        albumPalette?.let { Color(it.darkAccentArgb) }
    }
    val scrimTargetColor = albumAccentColor?.copy(alpha = 0.28f) ?: baseBackground
    val screenBackdropModifier = if (albumAccentColor != null) {
        Modifier.background(
            Brush.verticalGradient(
                0.0f to albumAccentColor.copy(alpha = 0.52f),
                0.45f to albumAccentColor.copy(alpha = 0.22f),
                1.0f to baseBackground,
            ),
        )
    } else {
        Modifier.background(baseBackground)
    }

    if (showDeleteConfirmDialog && onDeletePlaylist != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text("Delete playlist?") },
            text = { Text("Are you sure you want to delete \"$playlistTitle\"? This action will also delete any offline downloads for this playlist.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmDialog = false
                        onDeletePlaylist()
                    },
                    modifier = Modifier.testTag("confirm_delete_playlist_button"),
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteConfirmDialog = false },
                    modifier = Modifier.testTag("cancel_delete_playlist_button"),
                ) {
                    Text("Cancel")
                }
            },
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(screenBackdropModifier),
    ) {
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
                // Top Translucent Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("playlist_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = playlistTitle,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (onDeletePlaylist != null) {
                        Box {
                            var menuExpanded by remember { mutableStateOf(false) }
                            IconButton(
                                onClick = { menuExpanded = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("playlist_menu_button"),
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
                                        showDeleteConfirmDialog = true
                                    },
                                    modifier = Modifier.testTag("action_delete_playlist"),
                                )
                            }
                        }
                    }
                }

                when (uiState) {
                    is PlaylistDetailUiState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    is PlaylistDetailUiState.Error -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Text(
                                    text = uiState.message,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.error,
                                )
                                Button(
                                    onClick = onRetry,
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Text("Retry")
                                }
                            }
                        }
                    }

                    is PlaylistDetailUiState.Success -> {
                        val tracks = uiState.tracks
                        val totalSeconds = remember(tracks) {
                            tracks.sumOf { it.durationSeconds ?: 0 }
                        }
                        val hours = totalSeconds / 3600
                        val minutes = (totalSeconds % 3600) / 60
                        val durationText = if (hours > 0) "$hours+ hours" else "$minutes mins"
                        val trackCountText = "${tracks.size} songs • $durationText"

                        val displayedTracks = remember(tracks, playlistSearchQuery, sortAscending, sortOption) {
                            val filtered = if (playlistSearchQuery.isBlank()) {
                                tracks
                            } else {
                                tracks.filter {
                                    it.title.contains(playlistSearchQuery, ignoreCase = true) ||
                                            it.artist.contains(playlistSearchQuery, ignoreCase = true)
                                }
                            }
                            when (sortOption) {
                                1 -> if (sortAscending) filtered.sortedBy { it.title } else filtered.sortedByDescending { it.title }
                                2 -> if (sortAscending) filtered.sortedBy { it.durationSeconds ?: 0 } else filtered.sortedByDescending { it.durationSeconds ?: 0 }
                                else -> if (sortAscending) filtered else filtered.reversed()
                            }
                        }

                        val itemSpacing = when (contentLayoutStyle) {
                            ContentLayoutStyle.COMPACT -> 2.dp
                            ContentLayoutStyle.STANDARD -> 4.dp
                            ContentLayoutStyle.RAZORTUNE_EDITION -> 8.dp
                        }
                        val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("playlist_tracks_list"),
                            contentPadding = PaddingValues(top = 6.dp, bottom = 200.dp + navBarBottom),
                            verticalArrangement = Arrangement.spacedBy(itemSpacing),
                        ) {
                            // 1. Large Hero Cover Art + Overlaid Header Metadata
                            item(key = "hero_cover") {
                                val heroShape = RoundedCornerShape(thumbnailCornerRadius.dp)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(340.dp)
                                        .clip(heroShape)
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                    contentAlignment = Alignment.BottomCenter,
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.PlaylistPlay,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .size(72.dp),
                                    )
                                    if (!uiState.thumbnailUrl.isNullOrBlank()) {
                                        AsyncImage(
                                            model = uiState.thumbnailUrl,
                                            contentDescription = "${uiState.title} artwork",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.matchParentSize(),
                                        )
                                    }

                                    // Smooth gradient fade into dark surface/backdrop
                                    Box(
                                        modifier = Modifier
                                            .matchParentSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    0.0f to Color.Transparent,
                                                    0.42f to Color.Black.copy(alpha = 0.25f),
                                                    0.78f to baseBackground.copy(alpha = 0.84f),
                                                    1.0f to scrimTargetColor.copy(alpha = 0.96f),
                                                ),
                                            ),
                                    )

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp, vertical = 18.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = uiState.title,
                                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onBackground,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = uiState.subtitle ?: trackCountText,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.primary,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = trackCountText,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                }
                            }

                            // 2. Primary Action Row (Shuffle, Play All, Favorite Heart)
                            item(key = "action_row") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Button(
                                        onClick = {
                                            if (tracks.isNotEmpty()) {
                                                onPlayTracks(tracks.shuffled(), 0)
                                            }
                                        },
                                        shape = CircleShape,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            contentColor = MaterialTheme.colorScheme.onSurface,
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("playlist_shuffle_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Shuffle,
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Shuffle", style = MaterialTheme.typography.labelLarge)
                                    }

                                    Button(
                                        onClick = {
                                            if (tracks.isNotEmpty()) {
                                                onPlayTracks(tracks, 0)
                                            }
                                        },
                                        shape = CircleShape,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary,
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("playlist_play_all_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            modifier = Modifier.size(22.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(stringResource(R.string.action_play_all), style = MaterialTheme.typography.labelLarge)
                                    }

                                    FilledTonalIconButton(
                                        onClick = { isFavorite = !isFavorite },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("playlist_favorite_button"),
                                    ) {
                                        Icon(
                                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = "Favorite",
                                            tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }

                            // 3. Filter & Sort Toolbar
                            item(key = "filter_sort_toolbar") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable {
                                                sortOption = (sortOption + 1) % 3
                                            },
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.SwapVert,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Text(
                                                text = when (sortOption) {
                                                    1 -> "Title"
                                                    2 -> "Duration"
                                                    else -> "Playlist order"
                                                },
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = { showSearchField = !showSearchField },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("playlist_search_toggle_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Search,
                                            contentDescription = "Search in playlist",
                                            tint = if (showSearchField) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }

                            // Inline Search Bar Animation
                            item(key = "inline_search_bar") {
                                AnimatedVisibility(visible = showSearchField) {
                                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                        OutlinedTextField(
                                            value = playlistSearchQuery,
                                            onValueChange = { playlistSearchQuery = it },
                                            placeholder = { Text("Filter tracks in playlist…") },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Rounded.Search,
                                                    contentDescription = null,
                                                )
                                            },
                                            shape = CircleShape,
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("playlist_inline_search_input"),
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                    }
                                }
                            }

                            // 4. Track List
                            if (displayedTracks.isEmpty()) {
                                item(key = "empty_tracks") {
                                    Text(
                                        text = "No matching tracks found.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(vertical = 24.dp),
                                    )
                                }
                            } else {
                                itemsIndexed(
                                    items = displayedTracks,
                                    key = { index, track -> "${index}_${track.videoId}" },
                                ) { index, track ->
                                    TrackRow(
                                        track = track,
                                        isCurrentTrack = track.videoId == currentTrackId,
                                        onClick = {
                                            val originalIndex = tracks.indexOfFirst { it.videoId == track.videoId }.coerceAtLeast(0)
                                            onPlayTracks(tracks, originalIndex)
                                        },
                                        thumbnailCornerRadius = thumbnailCornerRadius,
                                        contentLayoutStyle = contentLayoutStyle,
                                        downloadStatus = downloadStates[track.videoId] ?: DownloadStatus.NOT_DOWNLOADED,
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
            }
        }
    }
}
