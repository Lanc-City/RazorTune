package com.example.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import com.example.R
import com.example.model.ContentLayoutStyle
import com.example.model.DownloadStatus
import com.example.model.HomeCardItem
import com.example.model.HomeMoodChip
import com.example.model.HomeShelf
import com.example.model.Track
import com.example.ui.components.TrackRow
import com.example.ui.components.liquidGlass
import com.example.ui.viewmodel.HomeUiState
import kotlin.math.abs

private const val SPEED_DIAL_SECTION_TITLE = "Speed dial"

@Composable
fun HomeScreen(
    homeState: HomeUiState,
    currentTrackId: String?,
    thumbnailCornerRadius: Int = 16,
    contentLayoutStyle: ContentLayoutStyle = ContentLayoutStyle.RAZORTUNE_EDITION,
    downloadStates: Map<String, DownloadStatus> = emptyMap(),
    onRefreshHome: () -> Unit,
    onOpenStats: () -> Unit = {},
    onOpenSettings: () -> Unit,
    onOpenAccount: () -> Unit = onOpenSettings,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onOpenTrackMenu: (Track) -> Unit,
    onOpenPlaylistOrAlbum: (id: String, title: String) -> Unit,
    onOpenArtist: (artistId: String, artistName: String) -> Unit = { _, _ -> },
    onExpandShelf: ((HomeShelf) -> Unit)? = null,
    onPlayShelf: ((HomeShelf) -> Unit)? = null,
    moodChips: List<HomeMoodChip> = emptyList(),
    selectedMood: HomeMoodChip? = null,
    isLoadingMood: Boolean = false,
    onSelectMoodChip: (HomeMoodChip) -> Unit = {},
    onUnpinSpeedDial: (String) -> Unit = {},
    onLoadMoreHome: () -> Unit = {},
    accountAvatarUrl: String? = null,
    modifier: Modifier = Modifier,
) {
    var showProfileDropdown by remember { mutableStateOf(false) }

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
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onOpenStats,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("stats_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BarChart,
                                contentDescription = "Listening Stats",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Box {
                            IconButton(
                                onClick = { showProfileDropdown = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("profile_avatar_button"),
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier.size(36.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (!accountAvatarUrl.isNullOrBlank()) {
                                            SubcomposeAsyncImage(
                                                model = accountAvatarUrl,
                                                contentDescription = "Profile and Account",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.matchParentSize(),
                                                error = {
                                                    Icon(
                                                        imageVector = Icons.Rounded.AccountCircle,
                                                        contentDescription = "Profile and Account",
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(26.dp),
                                                    )
                                                },
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Rounded.AccountCircle,
                                                contentDescription = "Profile and Account",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(26.dp),
                                            )
                                        }
                                    }
                                }
                            }

                            DropdownMenu(
                                expanded = showProfileDropdown,
                                onDismissRequest = { showProfileDropdown = false },
                                modifier = Modifier
                                    .width(280.dp)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Account & Sync") },
                                    onClick = {
                                        showProfileDropdown = false
                                        onOpenAccount()
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text("Listening Stats") },
                                    onClick = {
                                        showProfileDropdown = false
                                        onOpenStats()
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text("Settings") },
                                    onClick = {
                                        showProfileDropdown = false
                                        onOpenSettings()
                                    },
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (moodChips.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                            .testTag("home_mood_chips_row"),
                    ) {
                        items(moodChips, key = { it.title }) { chip ->
                            val selected = selectedMood?.title == chip.title
                            val chipContainerColor = if (selected) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                            } else {
                                Color(0xFF141720)
                            }

                            Box(
                                modifier = Modifier
                                    .heightIn(min = 38.dp)
                                    .clip(RoundedCornerShape(50.dp))
                                    .liquidGlass(
                                        cornerRadius = 50.dp,
                                        glassIntensity = if (selected) 0.85f else 0.7f,
                                        containerColor = chipContainerColor,
                                    )
                                    .clickable { onSelectMoodChip(chip) }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                    .testTag("mood_chip_${chip.title.lowercase().replace(" ", "_")}"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = chip.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                    if (isLoadingMood) {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp)
                                .testTag("home_mood_loading_indicator"),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                HomeFeedContent(
                    homeState = homeState,
                    currentTrackId = currentTrackId,
                    thumbnailCornerRadius = thumbnailCornerRadius,
                    contentLayoutStyle = contentLayoutStyle,
                    downloadStates = downloadStates,
                    onRefreshHome = onRefreshHome,
                    onPlayTrack = onPlayTrack,
                    onOpenTrackMenu = onOpenTrackMenu,
                    onOpenPlaylistOrAlbum = onOpenPlaylistOrAlbum,
                    onOpenArtist = onOpenArtist,
                    onExpandShelf = onExpandShelf,
                    onPlayShelf = onPlayShelf,
                    onUnpinSpeedDial = onUnpinSpeedDial,
                    onLoadMoreHome = onLoadMoreHome,
                )
            }
        }
    }
}

@Composable
private fun HomeFeedContent(
    homeState: HomeUiState,
    currentTrackId: String?,
    onRefreshHome: () -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onOpenTrackMenu: (Track) -> Unit,
    onOpenPlaylistOrAlbum: (id: String, title: String) -> Unit,
    modifier: Modifier = Modifier,
    onOpenArtist: (artistId: String, artistName: String) -> Unit = { _, _ -> },
    onExpandShelf: ((HomeShelf) -> Unit)? = null,
    onPlayShelf: ((HomeShelf) -> Unit)? = null,
    thumbnailCornerRadius: Int = 16,
    contentLayoutStyle: ContentLayoutStyle = ContentLayoutStyle.RAZORTUNE_EDITION,
    downloadStates: Map<String, DownloadStatus> = emptyMap(),
    onUnpinSpeedDial: (String) -> Unit = {},
    onLoadMoreHome: () -> Unit = {},
) {
    when (homeState) {
        is HomeUiState.Loading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }

        is HomeUiState.Error -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(24.dp),
                ) {
                    Text(
                        text = homeState.message,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Medium,
                    )
                    IconButton(
                        onClick = onRefreshHome,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_retry_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Retry",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }

        is HomeUiState.Success -> {
            val pinnedVideoIds = homeState.pinnedVideoIds
            val speedDialItems = homeState.speedDialItems
            val visibleShelves = remember(homeState.shelves, contentLayoutStyle) {
                if (contentLayoutStyle == ContentLayoutStyle.RAZORTUNE_EDITION) {
                    homeState.shelves.filterNot { it.title.equals("Quick picks", ignoreCase = true) }
                } else {
                    homeState.shelves
                }
            }
            val shelfSpacing = when (contentLayoutStyle) {
                ContentLayoutStyle.COMPACT -> 16.dp
                ContentLayoutStyle.STANDARD -> 24.dp
                ContentLayoutStyle.RAZORTUNE_EDITION -> 26.dp
            }
            val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .testTag("home_carousels_list"),
                contentPadding = PaddingValues(top = 6.dp, bottom = 184.dp + navBarBottom),
                verticalArrangement = Arrangement.spacedBy(shelfSpacing),
            ) {
                if (speedDialItems.isNotEmpty()) {
                    item(key = "speed_dial_section") {
                        when (contentLayoutStyle) {
                            ContentLayoutStyle.RAZORTUNE_EDITION -> {
                                RazorTuneEditionRail(
                                    items = speedDialItems,
                                    currentTrackId = currentTrackId,
                                    pinnedVideoIds = pinnedVideoIds,
                                    thumbnailCornerRadius = thumbnailCornerRadius,
                                    onPlayTrack = { track ->
                                        val tracks = speedDialItems.filterIsInstance<HomeCardItem.TrackCard>().map { it.track }
                                        val queue = tracks.ifEmpty { listOf(track) }
                                        onPlayTrack(track, queue)
                                    },
                                    onOpenPlaylistOrAlbum = onOpenPlaylistOrAlbum,
                                    onOpenArtist = onOpenArtist,
                                )
                            }
                            ContentLayoutStyle.COMPACT,
                            ContentLayoutStyle.STANDARD -> {
                                SpeedDialGridSection(
                                    items = speedDialItems,
                                    currentTrackId = currentTrackId,
                                    thumbnailCornerRadius = thumbnailCornerRadius,
                                    contentLayoutStyle = contentLayoutStyle,
                                    pinnedVideoIds = pinnedVideoIds,
                                    onUnpinTrack = onUnpinSpeedDial,
                                    onPlayTrack = { track ->
                                        val tracks = speedDialItems.filterIsInstance<HomeCardItem.TrackCard>().map { it.track }
                                        val queue = tracks.ifEmpty { listOf(track) }
                                        onPlayTrack(track, queue)
                                    },
                                    onOpenPlaylistOrAlbum = onOpenPlaylistOrAlbum,
                                    onShuffleAll = {
                                        val tracks = speedDialItems.filterIsInstance<HomeCardItem.TrackCard>().map { it.track }
                                        if (tracks.isNotEmpty()) {
                                            val shuffled = tracks.shuffled()
                                            onPlayTrack(shuffled.first(), shuffled)
                                        }
                                    },
                                )
                            }
                        }
                    }
                }

                itemsIndexed(
                    items = visibleShelves,
                    key = { _, shelf -> shelf.id },
                ) { _, shelf ->
                    val shelfTracks = shelf.items.filterIsInstance<HomeCardItem.TrackCard>().map { it.track }
                    val firstCollection = shelf.items.filterIsInstance<HomeCardItem.CollectionCard>().firstOrNull()
                    val playAllAction: (() -> Unit)? = when {
                        onPlayShelf != null -> { { onPlayShelf(shelf) } }
                        shelfTracks.isNotEmpty() -> { { onPlayTrack(shelfTracks.first(), shelfTracks) } }
                        firstCollection != null -> { { onOpenPlaylistOrAlbum(firstCollection.id, firstCollection.title) } }
                        else -> null
                    }

                    HomeShelfSection(
                        shelf = shelf,
                        currentTrackId = currentTrackId,
                        thumbnailCornerRadius = thumbnailCornerRadius,
                        contentLayoutStyle = contentLayoutStyle,
                        downloadStates = downloadStates,
                        onPlayTrack = onPlayTrack,
                        onOpenTrackMenu = onOpenTrackMenu,
                        onOpenPlaylistOrAlbum = onOpenPlaylistOrAlbum,
                        onPlayAll = playAllAction,
                        onExpandCategory = onExpandShelf?.let { expand -> { expand(shelf) } },
                    )
                }

                if (homeState.continuationToken != null) {
                    item(key = "home_loading_more_footer") {
                        LaunchedEffect(homeState.continuationToken) {
                            onLoadMoreHome()
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SpeedDialGridSection(
    items: List<HomeCardItem>,
    currentTrackId: String?,
    thumbnailCornerRadius: Int,
    onPlayTrack: (Track) -> Unit,
    onOpenPlaylistOrAlbum: (String, String) -> Unit,
    onShuffleAll: () -> Unit,
    contentLayoutStyle: ContentLayoutStyle = ContentLayoutStyle.STANDARD,
    pinnedVideoIds: Set<String> = emptySet(),
    onUnpinTrack: (String) -> Unit = {},
) {
    val haptic = LocalHapticFeedback.current
    var menuExpandedTrackId by remember { mutableStateOf<String?>(null) }
    val columns = when (contentLayoutStyle) {
        ContentLayoutStyle.COMPACT -> 4
        ContentLayoutStyle.STANDARD -> 3
        ContentLayoutStyle.RAZORTUNE_EDITION -> 3
    }
    val maxItems = when (contentLayoutStyle) {
        ContentLayoutStyle.COMPACT -> 8
        ContentLayoutStyle.STANDARD -> 6
        ContentLayoutStyle.RAZORTUNE_EDITION -> 6
    }
    val gridItems = items.take(maxItems)
    val rows = gridItems.chunked(columns)
    val tileShape = RoundedCornerShape(
        if (contentLayoutStyle == ContentLayoutStyle.COMPACT) {
            thumbnailCornerRadius.coerceIn(6, 14).dp
        } else {
            thumbnailCornerRadius.coerceIn(8, 20).dp
        },
    )
    val spacing = when (contentLayoutStyle) {
        ContentLayoutStyle.COMPACT -> 6.dp
        ContentLayoutStyle.STANDARD -> 10.dp
        ContentLayoutStyle.RAZORTUNE_EDITION -> 10.dp
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = SPEED_DIAL_SECTION_TITLE,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
            )
            IconButton(
                onClick = onShuffleAll,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("speed_dial_shuffle_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shuffle,
                    contentDescription = "Shuffle all",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }

        Spacer(modifier = Modifier.height(if (contentLayoutStyle == ContentLayoutStyle.COMPACT) 6.dp else 10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(spacing)) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing),
                ) {
                    rowItems.forEach { item ->
                        val track = (item as? HomeCardItem.TrackCard)?.track
                        val videoId = track?.videoId
                        val isPinned = videoId != null && videoId in pinnedVideoIds
                        val isCurrent = videoId == currentTrackId

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(tileShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .then(
                                    if (isCurrent) {
                                        Modifier.border(2.dp, MaterialTheme.colorScheme.primary, tileShape)
                                    } else {
                                        Modifier
                                    },
                                )
                                .combinedClickable(
                                    onClick = {
                                        when (item) {
                                            is HomeCardItem.CollectionCard -> {
                                                onOpenPlaylistOrAlbum(item.id, item.title)
                                            }
                                            is HomeCardItem.TrackCard -> {
                                                val trk = item.track
                                                //noinspection SpellCheckingInspection
                                                val isAlbumOrPlaylist = !trk.albumId.isNullOrBlank() ||
                                                        trk.videoId.startsWith("MPREb_") ||
                                                        trk.videoId.startsWith("OLAK5uy_") ||
                                                        trk.videoId.startsWith("VL")
                                                if (isAlbumOrPlaylist) {
                                                    onOpenPlaylistOrAlbum(trk.albumId ?: trk.videoId, trk.album ?: trk.title)
                                                } else {
                                                    onPlayTrack(trk)
                                                }
                                            }
                                        }
                                    },
                                    onLongClick = {
                                        if (videoId != null) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            menuExpandedTrackId = videoId
                                        }
                                    },
                                ),
                        ) {
                            if (!item.thumbnailUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = item.thumbnailUrl,
                                    contentDescription = item.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            0.45f to Color.Transparent,
                                            1.0f to Color.Black.copy(alpha = 0.82f),
                                        ),
                                    ),
                            )

                            if (isPinned) {
                                Icon(
                                    imageVector = Icons.Rounded.PushPin,
                                    contentDescription = "Pinned",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .size(16.dp),
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(if (contentLayoutStyle == ContentLayoutStyle.COMPACT) 6.dp else 8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (isCurrent) MaterialTheme.colorScheme.primary else Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (contentLayoutStyle != ContentLayoutStyle.COMPACT) {
                                    Text(
                                        text = item.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.75f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }

                            if (videoId != null && menuExpandedTrackId == videoId) {
                                DropdownMenu(
                                    expanded = true,
                                    onDismissRequest = { menuExpandedTrackId = null },
                                    modifier = Modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Unpin from speed dial", color = MaterialTheme.colorScheme.error) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Rounded.Delete,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.error,
                                            )
                                        },
                                        onClick = {
                                            menuExpandedTrackId = null
                                            onUnpinTrack(videoId)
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

//noinspection SpellCheckingInspection
@Composable
private fun RazorTuneEditionRail(
    items: List<HomeCardItem>,
    currentTrackId: String?,
    thumbnailCornerRadius: Int,
    onPlayTrack: (Track) -> Unit,
    onOpenPlaylistOrAlbum: (String, String) -> Unit,
    onOpenArtist: (String, String) -> Unit = { _, _ -> },
    pinnedVideoIds: Set<String> = emptySet(),
) {
    val orderedItems = remember(items, pinnedVideoIds) {
        val (pinned, rest) = items.partition { card ->
            val vid = (card as? HomeCardItem.TrackCard)?.track?.videoId
            vid != null && vid in pinnedVideoIds
        }
        pinned + rest
    }

    val listState = rememberLazyListState()
    val focusedIndex by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            if (layoutInfo.visibleItemsInfo.isEmpty()) {
                0
            } else {
                val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
                layoutInfo.visibleItemsInfo.minByOrNull { itemInfo ->
                    abs((itemInfo.offset + itemInfo.size / 2) - viewportCenter)
                }?.index ?: 0
            }
        }
    }

    val cardShape = RoundedCornerShape((thumbnailCornerRadius + 6).coerceIn(16, 28).dp)

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Quick picks",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            state = listState,
            horizontalArrangement = Arrangement.spacedBy((-14).dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("razortune_edition_rail"),
        ) {
            itemsIndexed(orderedItems, key = { _, item -> item.key }) { index, item ->
                val isFocused = index == focusedIndex
                val track = (item as? HomeCardItem.TrackCard)?.track
                val isCurrent = track?.videoId != null && track.videoId == currentTrackId

                val cardWidth = if (isFocused) 248.dp else 188.dp
                val cardHeight = if (isFocused) 256.dp else 214.dp
                val scale = if (isFocused) 1f else 0.94f
                val alpha = if (isFocused) 1f else 0.78f

                Box(
                    modifier = Modifier
                        .zIndex(if (isFocused) 2f else 1f)
                        .width(cardWidth)
                        .height(cardHeight)
                        .padding(top = if (isFocused) 0.dp else 20.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            this.alpha = alpha
                        }
                        .clip(cardShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .border(
                            width = if (isFocused || isCurrent) 2.dp else 1.dp,
                            color = if (isFocused || isCurrent) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                            shape = cardShape,
                        )
                        .clickable {
                            when (item) {
                                is HomeCardItem.CollectionCard -> {
                                    onOpenPlaylistOrAlbum(item.id, item.title)
                                }
                                is HomeCardItem.TrackCard -> {
                                    val trk = item.track
                                    if (trk.videoId.startsWith("UC") || trk.videoId.startsWith("FEmusic_artist")) {
                                        onOpenArtist(trk.videoId, trk.artist.ifBlank { trk.title })
                                    } else {
                                        //noinspection SpellCheckingInspection
                                        val isAlbumOrPlaylist = !trk.albumId.isNullOrBlank() ||
                                                trk.videoId.startsWith("MPREb_") ||
                                                trk.videoId.startsWith("OLAK5uy_") ||
                                                trk.videoId.startsWith("VL")
                                        if (isAlbumOrPlaylist) {
                                            onOpenPlaylistOrAlbum(trk.albumId ?: trk.videoId, trk.album ?: trk.title)
                                        } else {
                                            onPlayTrack(trk)
                                        }
                                    }
                                }
                            }
                        }
                        .testTag("razortune_card_${item.key}"),
                ) {
                    if (!item.thumbnailUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = item.thumbnailUrl,
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.35f to Color.Transparent,
                                    1.0f to Color.Black.copy(alpha = 0.88f),
                                ),
                            ),
                    )

                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = item.title,
                                style = if (isFocused) {
                                    MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                } else {
                                    MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                                },
                                color = if (isCurrent) MaterialTheme.colorScheme.primary else Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = item.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        if (track != null && isFocused) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .clickable { onPlayTrack(track) }
                                    .testTag("razortune_play_${item.key}"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isCurrent) Icons.Rounded.GraphicEq else Icons.Rounded.PlayArrow,
                                        contentDescription = "Play ${track.title}",
                                        modifier = Modifier.size(20.dp),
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

@Composable
private fun HomeShelfHeader(
    shelf: HomeShelf,
    onPlayAll: (() -> Unit)? = null,
    onExpandCategory: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = shelf.title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!shelf.strapline.isNullOrBlank()) {
                Text(
                    text = shelf.strapline,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onPlayAll != null) {
                IconButton(
                    onClick = onPlayAll,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("shelf_play_all_${shelf.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Play all ${shelf.title}",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            if (onExpandCategory != null) {
                IconButton(
                    onClick = onExpandCategory,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("shelf_expand_${shelf.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Expand ${shelf.title}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeShelfSection(
    shelf: HomeShelf,
    currentTrackId: String?,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onOpenTrackMenu: (Track) -> Unit,
    onOpenPlaylistOrAlbum: (id: String, title: String) -> Unit,
    onPlayAll: (() -> Unit)? = null,
    onExpandCategory: (() -> Unit)? = null,
    thumbnailCornerRadius: Int = 16,
    contentLayoutStyle: ContentLayoutStyle = ContentLayoutStyle.RAZORTUNE_EDITION,
    downloadStates: Map<String, DownloadStatus> = emptyMap(),
) {
    val shelfTracks = remember(shelf.items) {
        shelf.items.filterIsInstance<HomeCardItem.TrackCard>().map { it.track }
    }

    val isVerticalListShelf = shelf.title.contains("quick picks", ignoreCase = true) ||
            shelf.title.contains("keep listening", ignoreCase = true) ||
            shelf.title.contains("listen again", ignoreCase = true)

    val rowSpacing = when (contentLayoutStyle) {
        ContentLayoutStyle.COMPACT -> 8.dp
        ContentLayoutStyle.STANDARD -> 10.dp
        ContentLayoutStyle.RAZORTUNE_EDITION -> 12.dp
    }

    val listState = rememberLazyListState()
    val snapFlingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val focusedIndex by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            if (layoutInfo.visibleItemsInfo.isEmpty()) {
                0
            } else {
                val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
                layoutInfo.visibleItemsInfo.minByOrNull { itemInfo ->
                    abs((itemInfo.offset + itemInfo.size / 2) - viewportCenter)
                }?.index ?: 0
            }
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        HomeShelfHeader(
            shelf = shelf,
            onPlayAll = onPlayAll,
            onExpandCategory = onExpandCategory,
        )

        Spacer(modifier = Modifier.height(if (contentLayoutStyle == ContentLayoutStyle.COMPACT) 6.dp else 10.dp))

        if (isVerticalListShelf && shelfTracks.isNotEmpty() && contentLayoutStyle == ContentLayoutStyle.STANDARD) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                shelf.items.filterIsInstance<HomeCardItem.TrackCard>().forEach { cardItem ->
                    TrackRow(
                        track = cardItem.track,
                        isCurrentTrack = cardItem.track.videoId == currentTrackId,
                        onClick = { onPlayTrack(cardItem.track, shelfTracks) },
                        thumbnailCornerRadius = thumbnailCornerRadius,
                        contentLayoutStyle = contentLayoutStyle,
                        downloadStatus = downloadStates[cardItem.track.videoId] ?: DownloadStatus.NOT_DOWNLOADED,
                        trailingContent = {
                            IconButton(
                                onClick = { onOpenTrackMenu(cardItem.track) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("track_more_${cardItem.track.videoId}"),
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
        } else {
            LazyRow(
                state = listState,
                flingBehavior = snapFlingBehavior,
                horizontalArrangement = Arrangement.spacedBy(rowSpacing),
                contentPadding = PaddingValues(end = 4.dp),
            ) {
                itemsIndexed(shelf.items, key = { _, item -> item.key }) { index, item ->
                    HomeCarouselCard(
                        item = item,
                        isCurrentTrack = (item as? HomeCardItem.TrackCard)?.track?.videoId == currentTrackId,
                        isFocused = index == focusedIndex,
                        thumbnailCornerRadius = thumbnailCornerRadius,
                        contentLayoutStyle = contentLayoutStyle,
                        onCardClick = {
                            when (item) {
                                is HomeCardItem.CollectionCard -> {
                                    onOpenPlaylistOrAlbum(item.id, item.title)
                                }
                                is HomeCardItem.TrackCard -> {
                                    val trk = item.track
                                    //noinspection SpellCheckingInspection
                                    val isAlbumOrPlaylist = !trk.albumId.isNullOrBlank() ||
                                            trk.videoId.startsWith("MPREb_") ||
                                            trk.videoId.startsWith("OLAK5uy_") ||
                                            trk.videoId.startsWith("VL")
                                    if (isAlbumOrPlaylist) {
                                        onOpenPlaylistOrAlbum(trk.albumId ?: trk.videoId, trk.album ?: trk.title)
                                    } else {
                                        val queue = shelfTracks.ifEmpty { listOf(trk) }
                                        onPlayTrack(trk, queue)
                                    }
                                }
                            }
                        },
                        onPlayClick = {
                            when (item) {
                                is HomeCardItem.CollectionCard -> {
                                    if (shelfTracks.isNotEmpty()) {
                                        onPlayTrack(shelfTracks.first(), shelfTracks)
                                    } else {
                                        onOpenPlaylistOrAlbum(item.id, item.title)
                                    }
                                }
                                is HomeCardItem.TrackCard -> {
                                    val queue = shelfTracks.ifEmpty { listOf(item.track) }
                                    onPlayTrack(item.track, queue)
                                }
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeCarouselCard(
    item: HomeCardItem,
    isCurrentTrack: Boolean,
    isFocused: Boolean,
    onCardClick: () -> Unit,
    onPlayClick: () -> Unit,
    thumbnailCornerRadius: Int = 16,
    contentLayoutStyle: ContentLayoutStyle = ContentLayoutStyle.RAZORTUNE_EDITION,
) {
    val cardSize = when (contentLayoutStyle) {
        ContentLayoutStyle.COMPACT -> 124.dp
        ContentLayoutStyle.STANDARD -> 144.dp
        ContentLayoutStyle.RAZORTUNE_EDITION -> 150.dp
    }
    val cardShape = RoundedCornerShape(thumbnailCornerRadius.dp)
    val fallbackIcon = when (item) {
        is HomeCardItem.TrackCard -> Icons.Rounded.MusicNote
        is HomeCardItem.CollectionCard ->
            if (item.isAlbum) Icons.Rounded.Album else Icons.AutoMirrored.Rounded.PlaylistPlay
    }
    val highlighted = isFocused || isCurrentTrack

    Box(
        modifier = Modifier
            .size(cardSize)
            .graphicsLayer {
                val s = if (isFocused) 1f else 0.96f
                scaleX = s
                scaleY = s
                alpha = if (isFocused) 1f else 0.86f
            }
            .clip(cardShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(
                width = if (highlighted) 2.dp else 1.dp,
                color = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = cardShape,
            )
            .clickable(onClick = onCardClick)
            .testTag("home_card_${item.key}"),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = fallbackIcon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(32.dp),
        )
        if (!item.thumbnailUrl.isNullOrBlank()) {
            AsyncImage(
                model = item.thumbnailUrl,
                contentDescription = "${item.title} artwork",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        }

        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0.38f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = 0.88f),
                    ),
                ),
        )

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = if (isCurrentTrack) MaterialTheme.colorScheme.primary else Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (contentLayoutStyle != ContentLayoutStyle.COMPACT) {
                    Text(
                        text = item.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = if (isCurrentTrack || isFocused) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                },
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onPlayClick)
                    .testTag("home_card_play_${item.key}"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isCurrentTrack) {
                            Icons.Rounded.GraphicEq
                        } else {
                            Icons.Rounded.PlayArrow
                        },
                        contentDescription = if (isCurrentTrack) "Now playing" else "Play",
                        tint = if (isCurrentTrack || isFocused) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}