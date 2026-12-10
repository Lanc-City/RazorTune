package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LibraryAdd
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.RazorTuneApplication
import com.example.model.DownloadStatus
import com.example.model.PlaylistSummary
import com.example.model.Track
import com.example.ui.viewmodel.PlaylistsUiState
import com.example.ui.viewmodel.TrackStreamDetailsUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackActionsSheet(
    track: Track,
    downloadStatus: DownloadStatus,
    isLiked: Boolean,
    thumbnailCornerRadius: Int = 16,
    onDismiss: () -> Unit,
    onAddToQueue: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onDownload: () -> Unit,
    onAddToLibrary: () -> Unit,
    onViewArtist: () -> Unit,
    onViewAlbum: () -> Unit,
    onShare: () -> Unit,
    onToggleLyrics: () -> Unit,
    onDetails: () -> Unit,
    onPinToSpeedDial: (() -> Unit)? = null,
    onRemoveFromPlaylist: (() -> Unit)? = null,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()
    val cardShape = RoundedCornerShape(24.dp)
    val handlePinToSpeedDial = onPinToSpeedDial ?: {
        coroutineScope.launch(Dispatchers.IO) {
            RazorTuneApplication.instance.speedDialStore.pinTrack(track)
        }
        Unit
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top Mini-Player Header Card
            Surface(
                shape = cardShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val thumbRadius = (thumbnailCornerRadius * 10f / 16f).roundToInt().coerceIn(0, 26).dp
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(thumbRadius))
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                        contentAlignment = Alignment.Center,
                    ) {
                        SubcomposeAsyncImage(
                            model = track.thumbnailUrl,
                            contentDescription = "${track.title} artwork",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize(),
                            error = {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            },
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "Now Playing",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = track.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = track.artist,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Quick Actions Tile Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ActionCardTile(
                    icon = Icons.AutoMirrored.Rounded.PlaylistAdd,
                    label = "Queue",
                    testTag = "action_add_to_queue",
                    modifier = Modifier.weight(1f),
                    onClick = { onDismiss(); onAddToQueue() },
                )
                ActionCardTile(
                    icon = Icons.AutoMirrored.Rounded.QueueMusic,
                    label = "Playlist",
                    testTag = "action_add_to_playlist",
                    modifier = Modifier.weight(1f),
                    onClick = { onDismiss(); onAddToPlaylist() },
                )
                val downloadLabel = when (downloadStatus) {
                    DownloadStatus.DOWNLOADED -> "Downloaded"
                    DownloadStatus.DOWNLOADING -> "Downloading"
                    DownloadStatus.FAILED -> "Retry"
                    DownloadStatus.NOT_DOWNLOADED -> "Download"
                }
                val downloadIcon = when (downloadStatus) {
                    DownloadStatus.DOWNLOADED -> Icons.Rounded.DownloadDone
                    else -> Icons.Rounded.Download
                }
                ActionCardTile(
                    icon = downloadIcon,
                    label = downloadLabel,
                    testTag = "action_download",
                    modifier = Modifier.weight(1f),
                    isLoading = downloadStatus == DownloadStatus.DOWNLOADING,
                    onClick = { onDismiss(); onDownload() },
                )
            }

            // Artist & Album Card
            Surface(
                shape = cardShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    ActionCardRow(
                        icon = Icons.Rounded.Person,
                        label = "View artist",
                        testTag = "action_view_artist",
                        onClick = { onDismiss(); onViewArtist() },
                    )
                    ActionCardRow(
                        icon = Icons.Rounded.Album,
                        label = "View album",
                        testTag = "action_view_album",
                        onClick = { onDismiss(); onViewAlbum() },
                    )
                }
            }

            // Library, Share, Lyrics & Details Card
            Surface(
                shape = cardShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    ActionCardRow(
                        icon = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.LibraryAdd,
                        label = if (isLiked) "Added to library" else "Add to library",
                        testTag = "action_add_to_library",
                        onClick = { onDismiss(); onAddToLibrary() },
                    )
                    ActionCardRow(
                        icon = Icons.Rounded.Share,
                        label = "Share",
                        testTag = "action_share",
                        onClick = { onDismiss(); onShare() },
                    )
                    ActionCardRow(
                        icon = Icons.Rounded.PushPin,
                        label = "Pin to Speed dial",
                        testTag = "action_pin_speed_dial",
                        onClick = {
                            onDismiss()
                            handlePinToSpeedDial()
                        },
                    )
                    ActionCardRow(
                        icon = Icons.Rounded.Lyrics,
                        label = "Toggle lyrics",
                        testTag = "action_toggle_lyrics",
                        onClick = { onDismiss(); onToggleLyrics() },
                    )
                    ActionCardRow(
                        icon = Icons.Rounded.Info,
                        label = "Details",
                        testTag = "action_details",
                        onClick = { onDismiss(); onDetails() },
                    )
                }
            }

            if (onRemoveFromPlaylist != null) {
                Surface(
                    shape = cardShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        ActionCardRow(
                            icon = Icons.Rounded.DeleteOutline,
                            label = "Remove from playlist",
                            testTag = "action_remove_from_playlist",
                            onClick = { onDismiss(); onRemoveFromPlaylist() },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ActionCardTile(
    icon: ImageVector,
    label: String,
    testTag: String,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier
            .height(82.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ActionCardRow(
    icon: ImageVector,
    label: String,
    testTag: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
fun AddToPlaylistDialog(
    track: Track,
    playlistsState: PlaylistsUiState,
    onSelectPlaylist: (PlaylistSummary) -> Unit,
    onCreateNewPlaylistClicked: () -> Unit,
    onOpenAccountSync: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Add to playlist",
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            when (playlistsState) {
                is PlaylistsUiState.SignedOut -> {
                    Text(
                        text = "Sign in via Settings > Account & Sync to add \"${track.title}\" to your YouTube Music playlists.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                is PlaylistsUiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is PlaylistsUiState.Error -> {
                    Text(
                        text = playlistsState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                is PlaylistsUiState.Success -> {
                    val editable = playlistsState.playlists.filterNot { it.isLikedSongs || it.id == "VLLM" || it.id == "LM" }
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 280.dp),
                    ) {
                        item(key = "create_new_playlist") {
                            Surface(
                                onClick = onCreateNewPlaylistClicked,
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "New playlist",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "New playlist",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            HorizontalDivider(
                                modifier = Modifier.padding(bottom = 8.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                        }

                        if (editable.isEmpty()) {
                            item(key = "empty_playlists") {
                                Text(
                                    text = "No editable playlists found in your library.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(vertical = 8.dp),
                                )
                            }
                        } else {
                            items(editable, key = { it.id }) { playlist ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            onSelectPlaylist(playlist)
                                            onDismiss()
                                        }
                                        .padding(horizontal = 8.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = playlist.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = playlist.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (playlistsState is PlaylistsUiState.SignedOut) {
                TextButton(
                    onClick = {
                        onDismiss()
                        onOpenAccountSync()
                    },
                ) {
                    Text("Account & Sync")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        },
    )
}

@Composable
fun TrackDetailsDialog(
    track: Track,
    downloadStatus: DownloadStatus,
    streamDetailsState: TrackStreamDetailsUiState,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Track Details",
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DetailRow("Title", track.title)
                DetailRow("Artist", track.artist)
                DetailRow("Album", track.album?.takeIf { it.isNotBlank() } ?: "Single / Unknown")
                DetailRow("Video ID", track.videoId)
                DetailRow(
                    "Duration",
                    track.formattedDuration.ifEmpty { "Unknown" },
                )
                DetailRow(
                    "Offline cache",
                    when (downloadStatus) {
                        DownloadStatus.DOWNLOADED -> "Downloaded locally"
                        DownloadStatus.DOWNLOADING -> "Downloading…"
                        DownloadStatus.NOT_DOWNLOADED -> "Streaming only"
                        DownloadStatus.FAILED -> "Download failed"
                    },
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                when (streamDetailsState) {
                    is TrackStreamDetailsUiState.Loading -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Text(
                                text = "Inspecting audio stream…",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    is TrackStreamDetailsUiState.Error -> {
                        DetailRow("Audio stream", streamDetailsState.message)
                    }
                    is TrackStreamDetailsUiState.Loaded -> {
                        val details = streamDetailsState.details
                        DetailRow("Codec", details.codec)
                        DetailRow(
                            "Bitrate",
                            details.bitrateKbps?.let { "$it kbps" } ?: "Variable",
                        )
                        details.mimeType?.let { DetailRow("MIME type", it) }
                        details.contentLengthBytes?.let { bytes ->
                            val mb = bytes.toDouble() / (1024.0 * 1024.0)
                            DetailRow("Stream size", "%.2f MB".format(mb))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        },
    )
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}