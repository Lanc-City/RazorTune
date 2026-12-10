@file:OptIn(ExperimentalMaterial3Api::class)
@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)

package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.SubcomposeAsyncImage
import com.example.model.ArtworkPaletteColors
import com.example.model.DownloadStatus
import com.example.model.NowPlayingStyle
import com.example.model.PlaybackUiState
import com.example.model.PlayerBackgroundStyle
import com.example.model.PlayerSliderStyle
import com.example.model.PlaylistSummary
import com.example.model.SleepTimerState
import com.example.model.ThemeSettings
import com.example.model.Track
import com.example.model.VisualizerStyle
import com.example.playback.PlaybackController
import com.example.ui.viewmodel.LyricsUiState
import java.util.Locale
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

enum class PlaybackContentMode {
    SONG, VIDEO
}

enum class ResolvedPlayerStyle {
    CLASSIC,
    MINIMALIST,
    MODERN,
    PIXEL,
    EDITORIAL_MAGAZINE,
    EDITORIAL,
    SERATO,
}

private fun resolvePlayerStyle(rawStyle: NowPlayingStyle): ResolvedPlayerStyle {
    return when (rawStyle.name.uppercase(Locale.US)) {
        "CLASSIC" -> ResolvedPlayerStyle.CLASSIC
        "MINIMALIST" -> ResolvedPlayerStyle.MINIMALIST
        "MODERN", "MATERIAL" -> ResolvedPlayerStyle.MODERN
        "PIXEL", "CINEMATIC" -> ResolvedPlayerStyle.PIXEL
        "EDITORIAL_MAGAZINE", "FULL_SCREEN" -> ResolvedPlayerStyle.EDITORIAL_MAGAZINE
        "EDITORIAL" -> ResolvedPlayerStyle.EDITORIAL
        "SERATO", "CHROMA" -> ResolvedPlayerStyle.SERATO
        else -> ResolvedPlayerStyle.CLASSIC
    }
}

@Composable
fun NowPlayingSheet(
    playbackState: PlaybackUiState,
    themeSettings: ThemeSettings = ThemeSettings(),
    artworkColors: ArtworkPaletteColors? = null,
    isLiked: Boolean = false,
    showLyrics: Boolean = false,
    lyricsState: LyricsUiState = LyricsUiState.Idle,
    sleepTimerState: SleepTimerState = SleepTimerState.Off,
    downloadStates: Map<String, DownloadStatus> = emptyMap(),
    playlists: List<PlaylistSummary> = emptyList(),
    reduceVisualEffects: Boolean = false,
    visualizerMagnitudes: List<Float> = emptyList(),
    hasPromptedAudioPermission: Boolean = false,
    onMarkAudioPermissionPrompted: () -> Unit = {},
    onVisualizerActiveChange: (Boolean) -> Unit = {},
    onDismiss: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSelectQueueIndex: (Int) -> Unit,
    onToggleLike: () -> Unit,
    onShare: () -> Unit,
    onToggleLyrics: () -> Unit,
    onStartSleepTimerMinutes: (Int) -> Unit,
    onStartSleepTimerEndOfTrack: () -> Unit,
    onCancelSleepTimer: () -> Unit,
    onAddToPlaylist: (Track, PlaylistSummary) -> Unit = { _, _ -> },
    onCreatePlaylist: (String) -> Unit = {},
    onOpenMoreMenu: () -> Unit,
    onOpenQueueTrackMenu: (Track) -> Unit,
) {
    val track = playbackState.currentTrack ?: return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current

    val canShowVisualizer = themeSettings.showSpectralVisualizer && !reduceVisualEffects
    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO,
            ) == PackageManager.PERMISSION_GRANTED,
        )
    }
    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasAudioPermission = granted
    }

    LaunchedEffect(canShowVisualizer, hasAudioPermission, hasPromptedAudioPermission) {
        if (canShowVisualizer && !hasAudioPermission && !hasPromptedAudioPermission) {
            onMarkAudioPermissionPrompted()
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val visualizerShouldRun = canShowVisualizer && playbackState.isPlaying && hasAudioPermission
    DisposableEffect(visualizerShouldRun) {
        onVisualizerActiveChange(visualizerShouldRun)
        onDispose {
            onVisualizerActiveChange(false)
        }
    }

    var isDragging by remember(track.videoId) { mutableStateOf(false) }
    var dragFraction by remember(track.videoId) { mutableFloatStateOf(0f) }
    var showSleepTimerDialog by remember { mutableStateOf(false) }
    var showQueueSheet by rememberSaveable { mutableStateOf(false) }
    var contentMode by remember(track.videoId) { mutableStateOf(PlaybackContentMode.SONG) }

    val durationMs = playbackState.durationMs.coerceAtLeast(1L)
    val currentFraction = if (isDragging) {
        dragFraction
    } else {
        (playbackState.positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    }
    val displayedPositionMs = if (isDragging) {
        (dragFraction * durationMs).toLong()
    } else {
        playbackState.positionMs
    }

    val resolvedStyle = resolvePlayerStyle(themeSettings.nowPlayingStyle)
    val glassT = themeSettings.glassIntensity.coerceIn(0f, 1f)
    val isGlassActive = themeSettings.liquidGlass || resolvedStyle == ResolvedPlayerStyle.PIXEL

    val primaryAccent: Color = if (themeSettings.dynamicArtworkTheme && artworkColors?.primaryArgb != null) {
        Color(artworkColors.primaryArgb)
    } else {
        MaterialTheme.colorScheme.primary
    }
    val buttonContentColor = MaterialTheme.colorScheme.onPrimary
    val secondaryAccent: Color = artworkColors?.secondaryArgb?.let { Color(it) } ?: MaterialTheme.colorScheme.secondary
    val darkAccent: Color = artworkColors?.darkAccentArgb?.let { Color(it) } ?: MaterialTheme.colorScheme.surfaceContainerHigh
    val baseSurface = MaterialTheme.colorScheme.surface
    val sheetShape = when (resolvedStyle) {
        ResolvedPlayerStyle.CLASSIC -> RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        ResolvedPlayerStyle.MINIMALIST -> RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ResolvedPlayerStyle.MODERN -> RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ResolvedPlayerStyle.PIXEL -> RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
        ResolvedPlayerStyle.EDITORIAL_MAGAZINE, ResolvedPlayerStyle.EDITORIAL, ResolvedPlayerStyle.SERATO -> {
            RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        }
    }

    val swipeSensitivity = themeSettings.miniPlayerSwipeSensitivity.coerceIn(0.1f, 1.0f)
    val swipeThresholdPx = lerp(260f, 35f, swipeSensitivity)

    val swipeGestureModifier = if (themeSettings.enableSwipeToChangeSong) {
        Modifier.pointerInput(track.videoId, swipeThresholdPx) {
            detectHorizontalDragGestures { _, dragAmount ->
                if (dragAmount > swipeThresholdPx) {
                    if (playbackState.hasPrevious || playbackState.positionMs > 0L) {
                        onSkipPrevious()
                    }
                } else if (dragAmount < -swipeThresholdPx) {
                    if (playbackState.hasNext) {
                        onSkipNext()
                    }
                }
            }
        }
    } else {
        Modifier
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        dragHandle = null,
        modifier = Modifier.fillMaxSize(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(sheetShape)
                .background(baseSurface),
        ) {
            PlayerBackgroundLayer(
                thumbnailUrl = track.thumbnailUrl,
                backgroundStyle = themeSettings.playerBackgroundStyle,
                resolvedStyle = resolvedStyle,
                primaryAccent = primaryAccent,
                secondaryAccent = secondaryAccent,
                darkAccent = darkAccent,
                baseSurface = baseSurface,
                isGlassActive = isGlassActive,
                glassT = glassT,
                reduceVisualEffects = reduceVisualEffects,
            )

            val commonParams = NowPlayingLayoutParameters(
                playbackState = playbackState,
                themeSettings = themeSettings,
                resolvedStyle = resolvedStyle,
                artworkColors = artworkColors,
                isLiked = isLiked,
                showLyrics = showLyrics,
                lyricsState = lyricsState,
                sleepTimerState = sleepTimerState,
                reduceVisualEffects = reduceVisualEffects,
                visualizerMagnitudes = visualizerMagnitudes,
                hasAudioPermission = hasAudioPermission,
                contentMode = contentMode,
                currentFraction = currentFraction,
                displayedPositionMs = displayedPositionMs,
                durationMs = durationMs,
                primaryAccent = primaryAccent,
                buttonContentColor = buttonContentColor,
                secondaryAccent = secondaryAccent,
                swipeGestureModifier = swipeGestureModifier,
                onDismiss = onDismiss,
                onTogglePlayPause = onTogglePlayPause,
                onSkipNext = onSkipNext,
                onSkipPrevious = onSkipPrevious,
                onSeekTo = onSeekTo,
                onToggleLike = onToggleLike,
                onShare = onShare,
                onToggleLyrics = onToggleLyrics,
                onOpenMoreMenu = onOpenMoreMenu,
                onOpenQueue = { showQueueSheet = true },
                onOpenSleepTimer = { showSleepTimerDialog = true },
                onContentModeChange = { contentMode = it },
                onAudioPermissionRequest = {
                    onMarkAudioPermissionPrompted()
                    audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                },
            )

            key(
                resolvedStyle,
                themeSettings.playerBackgroundStyle,
                themeSettings.playerSliderStyle,
                themeSettings.showSpectralVisualizer,
                themeSettings.visualizerStyle,
                themeSettings.enableSwipeToChangeSong,
            ) {
                when (resolvedStyle) {
                    ResolvedPlayerStyle.CLASSIC -> ClassicNowPlayingLayout(commonParams)
                    ResolvedPlayerStyle.MINIMALIST -> MinimalistNowPlayingLayout(commonParams)
                    ResolvedPlayerStyle.MODERN -> ModernNowPlayingLayout(commonParams)
                    ResolvedPlayerStyle.PIXEL -> PixelNowPlayingLayout(commonParams)
                    ResolvedPlayerStyle.EDITORIAL_MAGAZINE -> EditorialMagazineNowPlayingLayout(commonParams)
                    ResolvedPlayerStyle.EDITORIAL -> EditorialNowPlayingLayout(commonParams)
                    ResolvedPlayerStyle.SERATO -> SeratoNowPlayingLayout(commonParams)
                }
            }
        }
    }

    if (showSleepTimerDialog) {
        SleepTimerDialog(
            sleepTimerState = sleepTimerState,
            onSelectMinutes = { mins ->
                onStartSleepTimerMinutes(mins)
                showSleepTimerDialog = false
            },
            onSelectEndOfTrack = {
                onStartSleepTimerEndOfTrack()
                showSleepTimerDialog = false
            },
            onTurnOff = {
                onCancelSleepTimer()
                showSleepTimerDialog = false
            },
            onDismiss = { showSleepTimerDialog = false },
        )
    }

    if (showQueueSheet) {
        val queueSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
        ModalBottomSheet(
            onDismissRequest = { showQueueSheet = false },
            sheetState = queueSheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 8.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.75f)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val countText = if (playbackState.queue.size == 1) "1 track" else "${playbackState.queue.size} tracks"
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Up Next • $countText",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (playbackState.queue.isNotEmpty() && playbackState.currentIndex in playbackState.queue.indices) {
                            Text(
                                text = "Playing: ${playbackState.queue[playbackState.currentIndex].title}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    IconButton(
                        onClick = { showQueueSheet = false },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("close_queue_sheet_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close queue",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(bottom = 8.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                )

                val queueListState = rememberLazyListState(
                    initialFirstVisibleItemIndex = playbackState.currentIndex.coerceIn(0, (playbackState.queue.size - 1).coerceAtLeast(0)),
                )

                LazyColumn(
                    state = queueListState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("now_playing_queue_list"),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    itemsIndexed(
                        items = playbackState.queue,
                        key = { index, item -> "${index}_${item.videoId}" },
                    ) { index, queueTrack ->
                        TrackRow(
                            track = queueTrack,
                            isCurrentTrack = index == playbackState.currentIndex,
                            onClick = { onSelectQueueIndex(index) },
                            thumbnailCornerRadius = themeSettings.thumbnailCornerRadius,
                            downloadStatus = downloadStates[queueTrack.videoId] ?: DownloadStatus.NOT_DOWNLOADED,
                            trailingContent = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (index == playbackState.currentIndex) {
                                        Icon(
                                            imageVector = Icons.Rounded.GraphicEq,
                                            contentDescription = "Now playing",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier
                                                .size(20.dp)
                                                .padding(end = 4.dp),
                                        )
                                    }
                                    IconButton(
                                        onClick = { onOpenQueueTrackMenu(queueTrack) },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("queue_track_more_${queueTrack.videoId}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MoreVert,
                                            contentDescription = "Track options",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CreatePlaylistDialog(
    onDismiss: () -> Unit,
    onCreatePlaylist: (String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Playlist") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                label = { Text("Playlist name") },
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isNotEmpty()) {
                        onCreatePlaylist(trimmed)
                        onDismiss()
                    }
                },
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@Composable
private fun PlayerBackgroundLayer(
    thumbnailUrl: String?,
    backgroundStyle: PlayerBackgroundStyle,
    resolvedStyle: ResolvedPlayerStyle,
    primaryAccent: Color,
    secondaryAccent: Color,
    darkAccent: Color,
    baseSurface: Color,
    isGlassActive: Boolean,
    glassT: Float,
    reduceVisualEffects: Boolean,
) {
    when (backgroundStyle) {
        PlayerBackgroundStyle.BLUR -> {
            if (reduceVisualEffects) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    primaryAccent.copy(alpha = if (isGlassActive) lerp(0.32f, 0.54f, glassT) else 0.42f),
                                    darkAccent.copy(alpha = if (isGlassActive) lerp(0.18f, 0.36f, glassT) else 0.24f),
                                    baseSurface,
                                ),
                            ),
                        ),
                )
            } else {
                val blurDp = when (resolvedStyle) {
                    ResolvedPlayerStyle.CLASSIC -> 72.dp
                    ResolvedPlayerStyle.MINIMALIST -> 64.dp
                    ResolvedPlayerStyle.MODERN -> 56.dp
                    ResolvedPlayerStyle.PIXEL,
                    ResolvedPlayerStyle.EDITORIAL_MAGAZINE,
                    ResolvedPlayerStyle.EDITORIAL,
                    ResolvedPlayerStyle.SERATO -> 44.dp
                }
                SubcomposeAsyncImage(
                    model = thumbnailUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .blur(blurDp),
                )
                val (topAlpha, midAlpha, bottomAlpha) = when (resolvedStyle) {
                    ResolvedPlayerStyle.CLASSIC -> Triple(0.45f, 0.68f, 0.92f)
                    ResolvedPlayerStyle.MINIMALIST -> Triple(0.84f, 0.94f, 0.98f)
                    ResolvedPlayerStyle.MODERN -> Triple(0.76f, 0.88f, 0.96f)
                    ResolvedPlayerStyle.PIXEL,
                    ResolvedPlayerStyle.EDITORIAL_MAGAZINE,
                    ResolvedPlayerStyle.EDITORIAL,
                    ResolvedPlayerStyle.SERATO -> Triple(0.38f, 0.60f, 0.86f)
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    darkAccent.copy(alpha = topAlpha),
                                    baseSurface.copy(alpha = midAlpha),
                                    baseSurface.copy(alpha = bottomAlpha),
                                ),
                            ),
                        ),
                )
                if (isGlassActive || resolvedStyle == ResolvedPlayerStyle.PIXEL || resolvedStyle == ResolvedPlayerStyle.SERATO) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        primaryAccent.copy(alpha = lerp(0.12f, 0.38f, glassT)),
                                        secondaryAccent.copy(alpha = lerp(0.06f, 0.22f, glassT)),
                                        Color.Transparent,
                                    ),
                                ),
                            ),
                    )
                }
            }
        }

        PlayerBackgroundStyle.GRADIENT -> {
            val topAlpha = if (isGlassActive) lerp(0.52f, 0.85f, glassT) else 0.62f
            val midAlpha = if (isGlassActive) lerp(0.26f, 0.54f, glassT) else 0.32f
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                primaryAccent.copy(alpha = topAlpha),
                                secondaryAccent.copy(alpha = midAlpha),
                                darkAccent.copy(alpha = 0.22f),
                                baseSurface,
                            ),
                        ),
                    ),
            )
        }

        PlayerBackgroundStyle.SOLID -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(baseSurface),
            )
        }
    }
}

data class NowPlayingLayoutParameters(
    val playbackState: PlaybackUiState,
    val themeSettings: ThemeSettings,
    val resolvedStyle: ResolvedPlayerStyle,
    val artworkColors: ArtworkPaletteColors?,
    val isLiked: Boolean,
    val showLyrics: Boolean,
    val lyricsState: LyricsUiState,
    val sleepTimerState: SleepTimerState,
    val reduceVisualEffects: Boolean,
    val visualizerMagnitudes: List<Float>,
    val hasAudioPermission: Boolean,
    val contentMode: PlaybackContentMode,
    val currentFraction: Float,
    val displayedPositionMs: Long,
    val durationMs: Long,
    val primaryAccent: Color,
    val buttonContentColor: Color,
    val secondaryAccent: Color,
    val swipeGestureModifier: Modifier,
    val onDismiss: () -> Unit,
    val onTogglePlayPause: () -> Unit,
    val onSkipNext: () -> Unit,
    val onSkipPrevious: () -> Unit,
    val onSeekTo: (Long) -> Unit,
    val onToggleLike: () -> Unit,
    val onShare: () -> Unit,
    val onToggleLyrics: () -> Unit,
    val onOpenMoreMenu: () -> Unit,
    val onOpenQueue: () -> Unit,
    val onOpenSleepTimer: () -> Unit,
    val onContentModeChange: (PlaybackContentMode) -> Unit,
    val onAudioPermissionRequest: () -> Unit,
)

@Composable
private fun VideoSurfaceBox(
    cornerRadius: Dp = 18.dp,
    playbackController: PlaybackController = com.example.RazorTuneApplication.instance.playbackController,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(cornerRadius))
            .background(Color.Black)
            .testTag("now_playing_video_surface"),
        contentAlignment = Alignment.Center,
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    setShutterBackgroundColor(android.graphics.Color.TRANSPARENT)
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    player = playbackController.getPlayer()
                }
            },
            update = { view ->
                view.player = playbackController.getPlayer()
            },
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun NowPlayingSlider(
    style: PlayerSliderStyle,
    currentFraction: Float,
    durationMs: Long,
    primaryColor: Color,
    reduceVisualEffects: Boolean,
    isPlaying: Boolean,
    onSeekTo: (Long) -> Unit,
    compactTrack: Boolean = false,
) {
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    val currentDurationMs by rememberUpdatedState(durationMs.coerceAtLeast(1L))
    val currentOnSeekTo by rememberUpdatedState(onSeekTo)
    val fractionToUse = if (isDragging) dragFraction else currentFraction
    val trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f)

    when (style) {
        PlayerSliderStyle.WAVY -> {
            val shouldAnimateWave = !reduceVisualEffects && isPlaying && durationMs > 0L
            val phaseAnim = if (shouldAnimateWave) {
                rememberInfiniteTransition(label = "wavy_slider").animateFloat(
                    initialValue = 0f,
                    targetValue = 2f * Math.PI.toFloat(),
                    animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart),
                    label = "wavy_phase",
                ).value
            } else {
                0f
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val f = (offset.x / size.width).coerceIn(0f, 1f)
                            currentOnSeekTo((f * currentDurationMs).toLong())
                        }
                    }
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onDragStart = { isDragging = true },
                            onDragEnd = {
                                isDragging = false
                                currentOnSeekTo((dragFraction * currentDurationMs).toLong())
                            },
                            onDragCancel = { isDragging = false },
                        ) { change, dragAmount ->
                            isDragging = true
                            val newX = (change.position.x + dragAmount).coerceIn(0f, size.width.toFloat())
                            dragFraction = (newX / size.width).coerceIn(0f, 1f)
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp),
                ) {
                    val w = size.width
                    val h = size.height
                    val cy = h / 2f
                    val activeW = w * fractionToUse

                    drawLine(trackColor, Offset(0f, cy), Offset(w, cy), 3.dp.toPx(), StrokeCap.Round)

                    val path = Path().apply {
                        moveTo(0f, cy)
                        val freq = 0.1f
                        val baseAmplitude = 3.5.dp.toPx()
                        var x = 0f
                        while (x <= activeW) {
                            val edgeTaper = if (activeW > 1f) {
                                val startFactor = (x / 24f).coerceIn(0f, 1f)
                                val endFactor = ((activeW - x) / 24f).coerceIn(0f, 1f)
                                min(startFactor, endFactor)
                            } else {
                                0f
                            }
                            val y = cy + baseAmplitude * edgeTaper * sin((x * freq + phaseAnim).toDouble()).toFloat()
                            lineTo(x, y)
                            x += 3f
                        }
                    }
                    drawPath(path, primaryColor, style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round))
                    drawCircle(primaryColor, 5.dp.toPx(), Offset(activeW, cy))
                }
            }
        }

        PlayerSliderStyle.THICK -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val f = (offset.x / size.width).coerceIn(0f, 1f)
                            currentOnSeekTo((f * currentDurationMs).toLong())
                        }
                    }
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onDragStart = { isDragging = true },
                            onDragEnd = {
                                isDragging = false
                                currentOnSeekTo((dragFraction * currentDurationMs).toLong())
                            },
                            onDragCancel = { isDragging = false },
                        ) { change, dragAmount ->
                            isDragging = true
                            val newX = (change.position.x + dragAmount).coerceIn(0f, size.width.toFloat())
                            dragFraction = (newX / size.width).coerceIn(0f, 1f)
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp),
                ) {
                    val w = size.width
                    val h = size.height
                    val activeW = w * fractionToUse
                    val r = h / 2f
                    drawRoundRect(trackColor, Offset.Zero, Size(w, h), CornerRadius(r, r))
                    drawRoundRect(primaryColor, Offset.Zero, Size(activeW, h), CornerRadius(r, r))
                }
            }
        }

        PlayerSliderStyle.GLOW -> {
            Slider(
                value = fractionToUse,
                onValueChange = {
                    isDragging = true
                    dragFraction = it.coerceIn(0f, 1f)
                },
                onValueChangeFinished = {
                    isDragging = false
                    currentOnSeekTo((dragFraction * currentDurationMs).toLong())
                },
                colors = SliderDefaults.colors(
                    thumbColor = primaryColor,
                    activeTrackColor = primaryColor,
                    inactiveTrackColor = trackColor,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(10.dp, RoundedCornerShape(50.dp), spotColor = primaryColor)
                    .testTag("now_playing_seek_slider"),
            )
        }

        else -> {
            if (compactTrack) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp)
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                val f = (offset.x / size.width).coerceIn(0f, 1f)
                                currentOnSeekTo((f * currentDurationMs).toLong())
                            }
                        }
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures(
                                onDragStart = { isDragging = true },
                                onDragEnd = {
                                    isDragging = false
                                    currentOnSeekTo((dragFraction * currentDurationMs).toLong())
                                },
                                onDragCancel = { isDragging = false },
                            ) { change, dragAmount ->
                                isDragging = true
                                val newX = (change.position.x + dragAmount).coerceIn(0f, size.width.toFloat())
                                dragFraction = (newX / size.width).coerceIn(0f, 1f)
                            }
                        }
                        .testTag("now_playing_seek_slider"),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp),
                    ) {
                        val w = size.width
                        val cy = size.height / 2f
                        val activeW = w * fractionToUse
                        drawLine(trackColor, Offset(0f, cy), Offset(w, cy), 3.dp.toPx(), StrokeCap.Round)
                        drawLine(primaryColor, Offset(0f, cy), Offset(activeW, cy), 3.dp.toPx(), StrokeCap.Round)
                        drawCircle(primaryColor, 5.dp.toPx(), Offset(activeW, cy))
                    }
                }
            } else {
                Slider(
                    value = fractionToUse,
                    onValueChange = {
                        isDragging = true
                        dragFraction = it.coerceIn(0f, 1f)
                    },
                    onValueChangeFinished = {
                        isDragging = false
                        currentOnSeekTo((dragFraction * currentDurationMs).toLong())
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = primaryColor,
                        activeTrackColor = primaryColor,
                        inactiveTrackColor = trackColor,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("now_playing_seek_slider"),
                )
            }
        }
    }
}

/**
 * STYLE 7: SERATO / CHROMA SIGNATURE
 */
@Composable
private fun SeratoNowPlayingLayout(p: NowPlayingLayoutParameters) {
    val track = p.playbackState.currentTrack ?: return
    val prevEnabled = p.playbackState.hasPrevious || p.playbackState.positionMs > 0L

    val bgColor = if (p.themeSettings.pureBlack) Color(0xFF000000) else Color(0xFF070709)
    val amberAccent = if (p.themeSettings.dynamicArtworkTheme && p.artworkColors?.primaryArgb != null) {
        p.primaryAccent
    } else {
        Color(0xFFFFA726)
    }
    val coralAccent = if (p.themeSettings.dynamicArtworkTheme && p.artworkColors?.secondaryArgb != null) {
        p.secondaryAccent
    } else {
        Color(0xFFFF5A5F)
    }

    var isScrubbing by remember { mutableStateOf(false) }
    var scrubFraction by remember { mutableFloatStateOf(0f) }
    val currentDurationMs by rememberUpdatedState(p.durationMs.coerceAtLeast(1L))
    val currentOnSeekTo by rememberUpdatedState(p.onSeekTo)
    val effectiveFraction = if (isScrubbing) scrubFraction else p.currentFraction
    val effectivePositionMs = if (isScrubbing) {
        (scrubFraction * currentDurationMs).toLong()
    } else {
        p.displayedPositionMs
    }

    val barCount = 36
    val animPhase = if (p.playbackState.isPlaying && !p.reduceVisualEffects) {
        rememberInfiniteTransition(label = "serato_eq").animateFloat(
            initialValue = 0f,
            targetValue = 2f * Math.PI.toFloat(),
            animationSpec = infiniteRepeatable(tween(850, easing = LinearEasing), RepeatMode.Restart),
            label = "serato_eq_phase",
        ).value
    } else {
        0f
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .then(p.swipeGestureModifier),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.00f to amberAccent.copy(alpha = 0.14f),
                        0.32f to Color.Transparent,
                        0.72f to coralAccent.copy(alpha = 0.08f),
                        1.00f to bgColor,
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = p.onDismiss,
                    modifier = Modifier
                        .size(42.dp)
                        .testTag("now_playing_collapse_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Collapse",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(26.dp),
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "RAZORTUNE",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.6.sp,
                        ),
                        color = amberAccent,
                    )
                    Text(
                        text = "SIGNATURE • CHROMA AUDIO",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.1.sp,
                        ),
                        color = Color.White.copy(alpha = 0.65f),
                    )
                }

                IconButton(
                    onClick = p.onOpenMoreMenu,
                    modifier = Modifier
                        .size(42.dp)
                        .testTag("now_playing_more_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "More options",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .aspectRatio(1f)
                        .padding(6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF141418)),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (p.contentMode == PlaybackContentMode.VIDEO) {
                            VideoSurfaceBox(cornerRadius = 16.dp)
                        } else if (p.showLyrics) {
                            LyricsBoxContent(p.lyricsState, p.onSeekTo, p.onToggleLyrics)
                        } else {
                            SubcomposeAsyncImage(
                                model = track.thumbnailUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val bracketLen = 28.dp.toPx()
                        val strokeW = 2.5.dp.toPx()

                        drawLine(
                            color = amberAccent,
                            start = Offset(0f, bracketLen),
                            end = Offset(0f, 0f),
                            strokeWidth = strokeW,
                            cap = StrokeCap.Round,
                        )
                        drawLine(
                            color = amberAccent,
                            start = Offset(0f, 0f),
                            end = Offset(bracketLen, 0f),
                            strokeWidth = strokeW,
                            cap = StrokeCap.Round,
                        )
                        drawLine(
                            color = amberAccent,
                            start = Offset(w - bracketLen, 0f),
                            end = Offset(w, 0f),
                            strokeWidth = strokeW,
                            cap = StrokeCap.Round,
                        )
                        drawLine(
                            color = amberAccent,
                            start = Offset(w, 0f),
                            end = Offset(w, bracketLen),
                            strokeWidth = strokeW,
                            cap = StrokeCap.Round,
                        )
                        drawLine(
                            color = coralAccent,
                            start = Offset(0f, h - bracketLen),
                            end = Offset(0f, h),
                            strokeWidth = strokeW,
                            cap = StrokeCap.Round,
                        )
                        drawLine(
                            color = coralAccent,
                            start = Offset(0f, h),
                            end = Offset(bracketLen, h),
                            strokeWidth = strokeW,
                            cap = StrokeCap.Round,
                        )
                        drawLine(
                            color = coralAccent,
                            start = Offset(w - bracketLen, h),
                            end = Offset(w, h),
                            strokeWidth = strokeW,
                            cap = StrokeCap.Round,
                        )
                        drawLine(
                            color = coralAccent,
                            start = Offset(w, h),
                            end = Offset(w, h - bracketLen),
                            strokeWidth = strokeW,
                            cap = StrokeCap.Round,
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 32.sp,
                            lineHeight = 36.sp,
                            fontWeight = FontWeight.Black,
                        ),
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = (track.album?.takeIf { it.isNotBlank() } ?: track.artist).uppercase(Locale.US),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.4.sp,
                        ),
                        color = Color.White.copy(alpha = 0.92f),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        color = Color.White.copy(alpha = 0.72f),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("serato_visor_eq"),
                ) {
                    val w = size.width
                    val h = size.height
                    val dotMargin = 8.dp.toPx()
                    val usableH = (h - dotMargin).coerceAtLeast(8.dp.toPx())
                    val barW = (w / barCount.toFloat()) * 0.62f
                    val gap = (w - (barW * barCount)) / (barCount - 1).coerceAtLeast(1)

                    for (i in 0 until barCount) {
                        val centerBias = 1f - (kotlin.math.abs(i - (barCount / 2f)) / (barCount / 2f)) * 0.45f
                        val mag = p.visualizerMagnitudes.getOrNull(i)
                            ?: if (p.playbackState.isPlaying) {
                                (((sin((i * 0.34f + animPhase).toDouble()).toFloat() + 1f) / 2f) * 0.78f + 0.14f) * centerBias
                            } else {
                                0.18f * centerBias
                            }
                        val barH = (mag * usableH).coerceIn(5.dp.toPx(), usableH)
                        val x = i * (barW + gap)
                        val topY = h - barH
                        val blendT = i.toFloat() / (barCount - 1).coerceAtLeast(1)
                        val barColor = if (blendT < 0.5f) amberAccent else coralAccent

                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(x, topY),
                            size = Size(barW, barH),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                        )
                        val peakY = (topY - 5.dp.toPx()).coerceAtLeast(3.dp.toPx())
                        drawCircle(
                            color = amberAccent.copy(alpha = 0.9f),
                            radius = 2.dp.toPx(),
                            center = Offset(x + barW / 2f, peakY),
                        )
                    }
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(30.dp)
                            .pointerInput(Unit) {
                                detectTapGestures { offset ->
                                    val f = (offset.x / size.width).coerceIn(0f, 1f)
                                    currentOnSeekTo((f * currentDurationMs).toLong())
                                }
                            }
                            .pointerInput(Unit) {
                                detectHorizontalDragGestures(
                                    onDragStart = { isScrubbing = true },
                                    onDragEnd = {
                                        isScrubbing = false
                                        currentOnSeekTo((scrubFraction * currentDurationMs).toLong())
                                    },
                                    onDragCancel = { isScrubbing = false },
                                ) { change, dragAmount ->
                                    isScrubbing = true
                                    val newX = (change.position.x + dragAmount).coerceIn(0f, size.width.toFloat())
                                    scrubFraction = (newX / size.width).coerceIn(0f, 1f)
                                }
                            }
                            .testTag("serato_seek_bar"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(22.dp),
                        ) {
                            val w = size.width
                            val cy = size.height / 2f
                            val thumbX = (w * effectiveFraction).coerceIn(0f, w)

                            drawLine(
                                color = Color.White.copy(alpha = 0.18f),
                                start = Offset(0f, cy),
                                end = Offset(w, cy),
                                strokeWidth = 3.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                            drawLine(
                                color = amberAccent,
                                start = Offset(0f, cy),
                                end = Offset(thumbX, cy),
                                strokeWidth = 3.5.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                            drawCircle(
                                color = bgColor,
                                radius = 7.5.dp.toPx(),
                                center = Offset(thumbX, cy),
                            )
                            drawCircle(
                                color = amberAccent,
                                radius = 7.5.dp.toPx(),
                                center = Offset(thumbX, cy),
                                style = Stroke(width = 2.5.dp.toPx()),
                            )
                            drawCircle(
                                color = coralAccent,
                                radius = 2.5.dp.toPx(),
                                center = Offset(thumbX, cy),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = formatTimeMs(effectivePositionMs),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.72f),
                        )
                        Text(
                            text = formatTimeMs(currentDurationMs),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.72f),
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("transport_controls_serato"),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = p.onToggleLike,
                        modifier = Modifier
                            .size(46.dp)
                            .testTag("now_playing_like_button"),
                    ) {
                        Icon(
                            imageVector = if (p.isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Like",
                            tint = if (p.isLiked) coralAccent else amberAccent,
                            modifier = Modifier.size(24.dp),
                        )
                    }

                    IconButton(
                        onClick = p.onSkipPrevious,
                        enabled = prevEnabled,
                        modifier = Modifier
                            .size(50.dp)
                            .testTag("now_playing_prev"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = "Previous",
                            tint = if (prevEnabled) amberAccent else amberAccent.copy(alpha = 0.3f),
                            modifier = Modifier.size(30.dp),
                        )
                    }

                    Box(
                        modifier = Modifier.size(84.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val r = size.minDimension / 2f - 4.dp.toPx()
                            drawCircle(
                                color = coralAccent.copy(alpha = 0.55f),
                                radius = r,
                                style = Stroke(width = 2.dp.toPx()),
                            )
                            drawCircle(
                                color = amberAccent.copy(alpha = 0.85f),
                                radius = r - 5.dp.toPx(),
                                style = Stroke(width = 2.5.dp.toPx()),
                            )
                        }

                        FilledIconButton(
                            onClick = p.onTogglePlayPause,
                            shape = CircleShape,
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = Color(0xFF141418),
                                contentColor = amberAccent,
                            ),
                            modifier = Modifier
                                .size(64.dp)
                                .testTag("now_playing_play_pause"),
                        ) {
                            if (p.playbackState.isBuffering && !p.playbackState.isPlaying) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.dp,
                                    color = amberAccent,
                                )
                            } else {
                                Icon(
                                    imageVector = if (p.playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Play/Pause",
                                    modifier = Modifier.size(34.dp),
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = p.onSkipNext,
                        enabled = p.playbackState.hasNext,
                        modifier = Modifier
                            .size(50.dp)
                            .testTag("now_playing_next"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Next",
                            tint = if (p.playbackState.hasNext) amberAccent else amberAccent.copy(alpha = 0.3f),
                            modifier = Modifier.size(30.dp),
                        )
                    }

                    IconButton(
                        onClick = p.onOpenQueue,
                        modifier = Modifier
                            .size(46.dp)
                            .testTag("now_playing_queue_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                            contentDescription = "Queue",
                            tint = amberAccent,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.04f),
                    border = BorderStroke(1.dp, amberAccent.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable(onClick = p.onToggleLyrics)
                                .padding(horizontal = 8.dp)
                                .testTag("now_playing_lyrics_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lyrics,
                                contentDescription = null,
                                tint = if (p.showLyrics) coralAccent else amberAccent,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Lyrics",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White.copy(alpha = 0.9f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        VerticalDivider(
                            modifier = Modifier.height(22.dp),
                            color = Color.White.copy(alpha = 0.14f),
                        )

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable(onClick = p.onOpenSleepTimer)
                                .padding(horizontal = 8.dp)
                                .testTag("now_playing_sleep_timer_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bedtime,
                                contentDescription = null,
                                tint = if (p.sleepTimerState !is SleepTimerState.Off) coralAccent else amberAccent,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Sleep Timer",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White.copy(alpha = 0.9f),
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

/**
 * STYLE 1: CLASSIC
 */
@Composable
private fun ClassicNowPlayingLayout(p: NowPlayingLayoutParameters) {
    val track = p.playbackState.currentTrack ?: return
    val prevEnabled = p.playbackState.hasPrevious || p.playbackState.positionMs > 0L

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 600.dp)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 22.dp)
            .then(p.swipeGestureModifier),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Surface(
                onClick = p.onDismiss,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                modifier = Modifier
                    .size(38.dp)
                    .testTag("now_playing_collapse_button"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Collapse",
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f))
                    .padding(3.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                listOf(
                    PlaybackContentMode.SONG to Icons.Rounded.Headphones,
                    PlaybackContentMode.VIDEO to Icons.Rounded.SmartDisplay,
                ).forEach { (mode, icon) ->
                    val isSelected = p.contentMode == mode
                    Surface(
                        onClick = { p.onContentModeChange(mode) },
                        shape = CircleShape,
                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                        contentColor = if (isSelected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        modifier = Modifier
                            .width(44.dp)
                            .height(30.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = icon,
                                contentDescription = if (mode == PlaybackContentMode.SONG) "Song" else "Video",
                                modifier = Modifier.size(17.dp),
                            )
                        }
                    }
                }
            }

            Surface(
                onClick = p.onToggleLyrics,
                shape = CircleShape,
                color = if (p.showLyrics) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                contentColor = if (p.showLyrics) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .size(38.dp)
                    .testTag("now_playing_lyrics_top_button"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Lyrics,
                        contentDescription = "Lyrics",
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly,
        ) {
            if (p.contentMode == PlaybackContentMode.VIDEO) {
                VideoSurfaceBox(cornerRadius = 18.dp)
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .shadow(16.dp, RoundedCornerShape(18.dp), spotColor = Color.Black.copy(alpha = 0.5f))
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center,
                ) {
                    if (p.showLyrics) {
                        LyricsBoxContent(p.lyricsState, p.onSeekTo, p.onToggleLyrics)
                    } else {
                        SubcomposeAsyncImage(
                            model = track.thumbnailUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }

            if (p.themeSettings.showSpectralVisualizer && p.hasAudioPermission && !p.reduceVisualEffects) {
                SpectralVisualizerBar(
                    magnitudes = p.visualizerMagnitudes,
                    style = p.themeSettings.visualizerStyle,
                    primaryColor = MaterialTheme.colorScheme.onSurface,
                    secondaryColor = p.primaryAccent,
                    isPlaying = p.playbackState.isPlaying,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(20.dp),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = p.onShare,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.onSurface,
                        contentColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.size(38.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Share, contentDescription = "Share", modifier = Modifier.size(18.dp))
                        }
                    }
                    Surface(
                        onClick = p.onOpenMoreMenu,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f),
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("now_playing_more_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.MoreHoriz, contentDescription = "More", modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                NowPlayingSlider(
                    style = p.themeSettings.playerSliderStyle,
                    currentFraction = p.currentFraction,
                    durationMs = p.durationMs,
                    primaryColor = MaterialTheme.colorScheme.onSurface,
                    reduceVisualEffects = p.reduceVisualEffects,
                    isPlaying = p.playbackState.isPlaying,
                    onSeekTo = p.onSeekTo,
                    compactTrack = true,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = formatTimeMs(p.displayedPositionMs),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                    )
                    Text(
                        text = formatTimeMs(p.durationMs),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transport_controls_classic"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = p.onOpenQueue,
                    modifier = Modifier.size(44.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                        contentDescription = "Queue",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                        modifier = Modifier.size(22.dp),
                    )
                }

                IconButton(
                    onClick = p.onSkipPrevious,
                    enabled = prevEnabled,
                    modifier = Modifier
                        .size(50.dp)
                        .testTag("now_playing_prev"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Previous",
                        tint = if (prevEnabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                        modifier = Modifier.size(30.dp),
                    )
                }

                FilledIconButton(
                    onClick = p.onTogglePlayPause,
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.onSurface,
                        contentColor = MaterialTheme.colorScheme.surface,
                    ),
                    modifier = Modifier
                        .size(72.dp)
                        .testTag("now_playing_play_pause"),
                ) {
                    if (p.playbackState.isBuffering && !p.playbackState.isPlaying) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(26.dp),
                            strokeWidth = 2.5.dp,
                            color = MaterialTheme.colorScheme.surface,
                        )
                    } else {
                        Icon(
                            imageVector = if (p.playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play/Pause",
                            modifier = Modifier.size(36.dp),
                        )
                    }
                }

                IconButton(
                    onClick = p.onSkipNext,
                    enabled = p.playbackState.hasNext,
                    modifier = Modifier
                        .size(50.dp)
                        .testTag("now_playing_next"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next",
                        tint = if (p.playbackState.hasNext) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                        modifier = Modifier.size(30.dp),
                    )
                }

                IconButton(
                    onClick = p.onToggleLike,
                    modifier = Modifier.size(44.dp),
                ) {
                    Icon(
                        imageVector = if (p.isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (p.isLiked) p.primaryAccent else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                InlineTextAction(
                    icon = Icons.AutoMirrored.Rounded.QueueMusic,
                    label = "Queue",
                    active = false,
                    testTag = "now_playing_queue_button",
                    onClick = p.onOpenQueue,
                )
                val sleepText = when (p.sleepTimerState) {
                    is SleepTimerState.Off -> "Sleep timer"
                    is SleepTimerState.EndOfTrack -> "End of track"
                    is SleepTimerState.Countdown -> formatTimeMs(p.sleepTimerState.remainingSeconds * 1000L)
                }
                InlineTextAction(
                    icon = Icons.Rounded.Bedtime,
                    label = sleepText,
                    active = p.sleepTimerState !is SleepTimerState.Off,
                    testTag = "now_playing_sleep_timer_button",
                    onClick = p.onOpenSleepTimer,
                )
                InlineTextAction(
                    icon = Icons.Rounded.Lyrics,
                    label = if (p.showLyrics) "Artwork" else "Lyrics",
                    active = p.showLyrics,
                    testTag = "now_playing_lyrics_button",
                    onClick = p.onToggleLyrics,
                )
            }
        }
    }
}

/**
 * STYLE 2: MINIMALIST
 */
@Composable
private fun MinimalistNowPlayingLayout(p: NowPlayingLayoutParameters) {
    val track = p.playbackState.currentTrack ?: return
    val prevEnabled = p.playbackState.hasPrevious || p.playbackState.positionMs > 0L

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 600.dp)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 28.dp)
            .then(p.swipeGestureModifier),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(
                onClick = p.onDismiss,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("now_playing_collapse_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Collapse",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Box(
                modifier = Modifier
                    .width(36.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)),
            )

            IconButton(
                onClick = {
                    p.onContentModeChange(
                        if (p.contentMode == PlaybackContentMode.SONG) PlaybackContentMode.VIDEO else PlaybackContentMode.SONG,
                    )
                },
                modifier = Modifier
                    .size(36.dp)
                    .testTag("now_playing_mode_button"),
            ) {
                Icon(
                    imageVector = if (p.contentMode == PlaybackContentMode.SONG) Icons.Rounded.Videocam else Icons.Rounded.MusicNote,
                    contentDescription = "Switch Song/Video",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly,
        ) {
            if (p.contentMode == PlaybackContentMode.VIDEO) {
                VideoSurfaceBox(cornerRadius = 16.dp)
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow),
                    contentAlignment = Alignment.Center,
                ) {
                    if (p.showLyrics) {
                        LyricsBoxContent(p.lyricsState, p.onSeekTo, p.onToggleLyrics)
                    } else {
                        SubcomposeAsyncImage(
                            model = track.thumbnailUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }

            if (p.themeSettings.showSpectralVisualizer && p.hasAudioPermission && !p.reduceVisualEffects) {
                SpectralVisualizerBar(
                    magnitudes = p.visualizerMagnitudes,
                    style = p.themeSettings.visualizerStyle,
                    primaryColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    secondaryColor = p.primaryAccent,
                    isPlaying = p.playbackState.isPlaying,
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .height(16.dp),
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = track.artist,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                NowPlayingSlider(
                    style = p.themeSettings.playerSliderStyle,
                    currentFraction = p.currentFraction,
                    durationMs = p.durationMs,
                    primaryColor = MaterialTheme.colorScheme.onSurface,
                    reduceVisualEffects = p.reduceVisualEffects,
                    isPlaying = p.playbackState.isPlaying,
                    onSeekTo = p.onSeekTo,
                    compactTrack = true,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = formatTimeMs(p.displayedPositionMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = formatTimeMs(p.durationMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transport_controls_minimalist"),
                horizontalArrangement = Arrangement.spacedBy(28.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = p.onSkipPrevious,
                    enabled = prevEnabled,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("now_playing_prev"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Previous",
                        tint = if (prevEnabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                        modifier = Modifier.size(30.dp),
                    )
                }

                IconButton(
                    onClick = p.onTogglePlayPause,
                    modifier = Modifier
                        .size(64.dp)
                        .testTag("now_playing_play_pause"),
                ) {
                    if (p.playbackState.isBuffering && !p.playbackState.isPlaying) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(26.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    } else {
                        Icon(
                            imageVector = if (p.playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play/Pause",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(42.dp),
                        )
                    }
                }

                IconButton(
                    onClick = p.onSkipNext,
                    enabled = p.playbackState.hasNext,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("now_playing_next"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next",
                        tint = if (p.playbackState.hasNext) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                        modifier = Modifier.size(30.dp),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = p.onToggleLike, modifier = Modifier.size(40.dp)) {
                    Icon(
                        imageVector = if (p.isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (p.isLiked) p.primaryAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(
                    onClick = p.onToggleLyrics,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("now_playing_lyrics_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lyrics,
                        contentDescription = "Lyrics",
                        tint = if (p.showLyrics) p.primaryAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(
                    onClick = p.onOpenQueue,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("now_playing_queue_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                        contentDescription = "Queue",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(
                    onClick = p.onOpenSleepTimer,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("now_playing_sleep_timer_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bedtime,
                        contentDescription = "Sleep Timer",
                        tint = if (p.sleepTimerState !is SleepTimerState.Off) p.primaryAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
                IconButton(
                    onClick = p.onOpenMoreMenu,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("now_playing_more_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreHoriz,
                        contentDescription = "More",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

/**
 * STYLE 3: MODERN
 */
@Composable
private fun ModernNowPlayingLayout(p: NowPlayingLayoutParameters) {
    val track = p.playbackState.currentTrack ?: return
    val prevEnabled = p.playbackState.hasPrevious || p.playbackState.positionMs > 0L

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 600.dp)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
            .then(p.swipeGestureModifier),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { p.onDismiss() }
                .padding(top = 10.dp, bottom = 6.dp)
                .testTag("now_playing_collapse_button"),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Now Playing",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = track.album?.takeIf { it.isNotBlank() } ?: track.artist,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly,
        ) {
            if (p.contentMode == PlaybackContentMode.VIDEO) {
                VideoSurfaceBox(cornerRadius = 24.dp)
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .shadow(18.dp, RoundedCornerShape(24.dp), spotColor = Color.Black.copy(alpha = 0.6f))
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center,
                ) {
                    if (p.showLyrics) {
                        LyricsBoxContent(p.lyricsState, p.onSeekTo, p.onToggleLyrics)
                    } else {
                        SubcomposeAsyncImage(
                            model = track.thumbnailUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }

            if (p.themeSettings.showSpectralVisualizer && p.hasAudioPermission && !p.reduceVisualEffects) {
                SpectralVisualizerBar(
                    magnitudes = p.visualizerMagnitudes,
                    style = p.themeSettings.visualizerStyle,
                    primaryColor = MaterialTheme.colorScheme.onSurface,
                    secondaryColor = p.primaryAccent,
                    isPlaying = p.playbackState.isPlaying,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(20.dp),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = p.onShare,
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Share, contentDescription = "Share", modifier = Modifier.size(19.dp))
                        }
                    }
                    Surface(
                        onClick = p.onToggleLike,
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor = if (p.isLiked) p.primaryAccent else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (p.isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "Like",
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                NowPlayingSlider(
                    style = p.themeSettings.playerSliderStyle,
                    currentFraction = p.currentFraction,
                    durationMs = p.durationMs,
                    primaryColor = MaterialTheme.colorScheme.onSurface,
                    reduceVisualEffects = p.reduceVisualEffects,
                    isPlaying = p.playbackState.isPlaying,
                    onSeekTo = p.onSeekTo,
                    compactTrack = true,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = formatTimeMs(p.displayedPositionMs),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = formatTimeMs(p.durationMs),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transport_controls_modern"),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    onClick = p.onSkipPrevious,
                    enabled = prevEnabled,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp)
                        .testTag("now_playing_prev"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.FastRewind,
                            contentDescription = "Previous",
                            tint = if (prevEnabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }

                Surface(
                    onClick = p.onTogglePlayPause,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.onSurface,
                    contentColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .weight(1.35f)
                        .height(66.dp)
                        .testTag("now_playing_play_pause"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (p.playbackState.isBuffering && !p.playbackState.isPlaying) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(26.dp),
                                strokeWidth = 2.5.dp,
                                color = MaterialTheme.colorScheme.surface,
                            )
                        } else {
                            Icon(
                                imageVector = if (p.playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Play/Pause",
                                modifier = Modifier.size(32.dp),
                            )
                        }
                    }
                }

                Surface(
                    onClick = p.onSkipNext,
                    enabled = p.playbackState.hasNext,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp)
                        .testTag("now_playing_next"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.FastForward,
                            contentDescription = "Next",
                            tint = if (p.playbackState.hasNext) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedSquareIconButton(
                        icon = Icons.AutoMirrored.Rounded.QueueMusic,
                        contentDescription = "Queue",
                        active = false,
                        testTag = "now_playing_queue_button",
                        onClick = p.onOpenQueue,
                    )
                    OutlinedSquareIconButton(
                        icon = Icons.Rounded.Bedtime,
                        contentDescription = "Sleep Timer",
                        active = p.sleepTimerState !is SleepTimerState.Off,
                        testTag = "now_playing_sleep_timer_button",
                        onClick = p.onOpenSleepTimer,
                    )
                    OutlinedSquareIconButton(
                        icon = Icons.Rounded.Lyrics,
                        contentDescription = "Lyrics",
                        active = p.showLyrics,
                        testTag = "now_playing_lyrics_button",
                        onClick = p.onToggleLyrics,
                    )
                    OutlinedSquareIconButton(
                        icon = if (p.contentMode == PlaybackContentMode.SONG) Icons.Rounded.Videocam else Icons.Rounded.MusicNote,
                        contentDescription = "Switch Song/Video",
                        active = p.contentMode == PlaybackContentMode.VIDEO,
                        testTag = "now_playing_mode_button",
                        onClick = {
                            p.onContentModeChange(
                                if (p.contentMode == PlaybackContentMode.SONG) PlaybackContentMode.VIDEO else PlaybackContentMode.SONG,
                            )
                        },
                    )
                }

                Surface(
                    onClick = p.onOpenMoreMenu,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.onSurface,
                    contentColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .size(42.dp)
                        .testTag("now_playing_more_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.MoreVert, contentDescription = "More", modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

/**
 * STYLE 4: PIXEL
 */
@Composable
private fun PixelNowPlayingLayout(p: NowPlayingLayoutParameters) {
    val track = p.playbackState.currentTrack ?: return
    val prevEnabled = p.playbackState.hasPrevious || p.playbackState.positionMs > 0L

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 600.dp)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 22.dp)
            .then(p.swipeGestureModifier),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Surface(
                onClick = p.onDismiss,
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("now_playing_collapse_button"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Collapse")
                }
            }

            Surface(
                onClick = {
                    p.onContentModeChange(
                        if (p.contentMode == PlaybackContentMode.SONG) PlaybackContentMode.VIDEO else PlaybackContentMode.SONG,
                    )
                },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = if (p.contentMode == PlaybackContentMode.SONG) Icons.Rounded.Headphones else Icons.Rounded.Videocam,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = if (p.contentMode == PlaybackContentMode.SONG) "Pixel Audio • Song" else "Pixel Video",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp),
                    )
                }
            }

            Surface(
                onClick = p.onShare,
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Share, contentDescription = "Share", modifier = Modifier.size(18.dp))
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly,
        ) {
            if (p.contentMode == PlaybackContentMode.VIDEO) {
                VideoSurfaceBox(cornerRadius = 36.dp)
            } else {
                Surface(
                    shape = RoundedCornerShape(36.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, p.primaryAccent.copy(alpha = 0.35f)),
                    shadowElevation = 12.dp,
                    modifier = Modifier.size(258.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (p.showLyrics) {
                            LyricsBoxContent(p.lyricsState, p.onSeekTo, p.onToggleLyrics)
                        } else {
                            SubcomposeAsyncImage(
                                model = track.thumbnailUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            }

            if (p.themeSettings.showSpectralVisualizer && p.hasAudioPermission && !p.reduceVisualEffects) {
                SpectralVisualizerBar(
                    magnitudes = p.visualizerMagnitudes,
                    style = p.themeSettings.visualizerStyle,
                    primaryColor = p.primaryAccent,
                    secondaryColor = p.secondaryAccent,
                    isPlaying = p.playbackState.isPlaying,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Surface(
                    onClick = p.onToggleLike,
                    shape = RoundedCornerShape(18.dp),
                    color = if (p.isLiked) p.primaryAccent else MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = if (p.isLiked) p.buttonContentColor else MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (p.isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Like",
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                NowPlayingSlider(
                    style = p.themeSettings.playerSliderStyle,
                    currentFraction = p.currentFraction,
                    durationMs = p.durationMs,
                    primaryColor = p.primaryAccent,
                    reduceVisualEffects = p.reduceVisualEffects,
                    isPlaying = p.playbackState.isPlaying,
                    onSeekTo = p.onSeekTo,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = formatTimeMs(p.displayedPositionMs),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = formatTimeMs(p.durationMs),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transport_controls_pixel"),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    onClick = p.onSkipPrevious,
                    enabled = prevEnabled,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier
                        .size(width = 64.dp, height = 56.dp)
                        .testTag("now_playing_prev"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = "Previous",
                            tint = if (prevEnabled) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.35f),
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }

                FilledIconButton(
                    onClick = p.onTogglePlayPause,
                    shape = RoundedCornerShape(24.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = p.primaryAccent,
                        contentColor = p.buttonContentColor,
                    ),
                    modifier = Modifier
                        .size(width = 92.dp, height = 68.dp)
                        .testTag("now_playing_play_pause"),
                ) {
                    if (p.playbackState.isBuffering && !p.playbackState.isPlaying) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(26.dp),
                            strokeWidth = 2.5.dp,
                            color = p.buttonContentColor,
                        )
                    } else {
                        Icon(
                            imageVector = if (p.playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play/Pause",
                            modifier = Modifier.size(36.dp),
                        )
                    }
                }

                Surface(
                    onClick = p.onSkipNext,
                    enabled = p.playbackState.hasNext,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier
                        .size(width = 64.dp, height = 56.dp)
                        .testTag("now_playing_next"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Next",
                            tint = if (p.playbackState.hasNext) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.35f),
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
            }

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PlayerSecondaryButton(
                        icon = Icons.Rounded.Lyrics,
                        label = if (p.showLyrics) "Art" else "Lyrics",
                        active = p.showLyrics,
                        testTag = "now_playing_lyrics_button",
                        onClick = p.onToggleLyrics,
                    )
                    val sleepLabel = when (p.sleepTimerState) {
                        is SleepTimerState.Off -> "Sleep"
                        is SleepTimerState.EndOfTrack -> "End"
                        is SleepTimerState.Countdown -> formatTimeMs(p.sleepTimerState.remainingSeconds * 1000L)
                    }
                    PlayerSecondaryButton(
                        icon = Icons.Rounded.Bedtime,
                        label = sleepLabel,
                        active = p.sleepTimerState !is SleepTimerState.Off,
                        testTag = "now_playing_sleep_timer_button",
                        onClick = p.onOpenSleepTimer,
                    )
                    PlayerSecondaryButton(
                        icon = Icons.AutoMirrored.Rounded.QueueMusic,
                        label = "Queue",
                        active = false,
                        testTag = "now_playing_queue_button",
                        onClick = p.onOpenQueue,
                    )
                    PlayerSecondaryButton(
                        icon = Icons.Rounded.MoreVert,
                        label = "More",
                        active = false,
                        testTag = "now_playing_more_button",
                        onClick = p.onOpenMoreMenu,
                    )
                }
            }
        }
    }
}

/**
 * STYLE 5: EDITORIAL MAGAZINE
 */
@Composable
private fun EditorialMagazineNowPlayingLayout(p: NowPlayingLayoutParameters) {
    val track = p.playbackState.currentTrack ?: return
    val prevEnabled = p.playbackState.hasPrevious || p.playbackState.positionMs > 0L

    val canvasColor = if (p.themeSettings.pureBlack) Color(0xFF000000) else Color(0xFF0A0C0E)
    val badgeSurface = Color.White.copy(alpha = 0.08f)
    val badgeBorder = Color.White.copy(alpha = 0.14f)
    val releaseLabel = track.album?.takeIf { it.isNotBlank() } ?: track.artist.uppercase(Locale.US)
    val pillDetail = p.sleepTimerState.takeIf { it !is SleepTimerState.Off }?.let { "SLEEP TIMER ACTIVE" }
        ?: "RAZORTUNE EDITORIAL"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(canvasColor)
            .then(p.swipeGestureModifier),
    ) {
        if (p.contentMode == PlaybackContentMode.VIDEO) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.72f)
                    .align(Alignment.TopCenter),
            ) {
                VideoSurfaceBox(cornerRadius = 0.dp)
            }
        } else if (!p.showLyrics) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.74f)
                    .align(Alignment.TopCenter),
            ) {
                SubcomposeAsyncImage(
                    model = track.thumbnailUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.00f to canvasColor.copy(alpha = 0.45f),
                        0.28f to canvasColor.copy(alpha = 0.15f),
                        0.52f to canvasColor.copy(alpha = 0.68f),
                        0.72f to canvasColor.copy(alpha = 0.96f),
                        1.00f to canvasColor,
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = p.onDismiss,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("now_playing_collapse_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Collapse",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(28.dp),
                    )
                }

                IconButton(
                    onClick = p.onOpenMoreMenu,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("now_playing_more_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "More options",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
            ) {
                if (p.showLyrics) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(vertical = 8.dp)
                            .clip(RoundedCornerShape(20.dp)),
                    ) {
                        LyricsBoxContent(p.lyricsState, p.onSeekTo, p.onToggleLyrics)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Text(
                    text = track.title,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 68.sp,
                        lineHeight = 64.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-1.6).sp,
                    ),
                    color = Color.White.copy(alpha = 0.92f),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = releaseLabel.uppercase(Locale.US),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = track.artist,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.72f),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeSurface,
                    border = BorderStroke(1.dp, badgeBorder),
                ) {
                    Text(
                        text = pillDetail,
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.5.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        color = Color.White.copy(alpha = 0.68f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }

                if (p.themeSettings.showSpectralVisualizer && p.hasAudioPermission && !p.reduceVisualEffects) {
                    Spacer(modifier = Modifier.height(12.dp))
                    SpectralVisualizerBar(
                        magnitudes = p.visualizerMagnitudes,
                        style = p.themeSettings.visualizerStyle,
                        primaryColor = Color.White.copy(alpha = 0.85f),
                        secondaryColor = p.primaryAccent,
                        isPlaying = p.playbackState.isPlaying,
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .height(16.dp),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp, bottom = 12.dp)
                    .testTag("transport_controls_editorial_magazine"),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = p.onToggleLike,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("now_playing_like_button"),
                ) {
                    Icon(
                        imageVector = if (p.isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (p.isLiked) p.primaryAccent else Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(24.dp),
                    )
                }

                IconButton(
                    onClick = p.onSkipPrevious,
                    enabled = prevEnabled,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("now_playing_prev_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Previous",
                        tint = if (prevEnabled) Color.White else Color.White.copy(alpha = 0.3f),
                        modifier = Modifier.size(30.dp),
                    )
                }

                IconButton(
                    onClick = p.onTogglePlayPause,
                    modifier = Modifier
                        .size(58.dp)
                        .testTag("now_playing_play_pause_button"),
                ) {
                    if (p.playbackState.isBuffering && !p.playbackState.isPlaying) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(26.dp),
                            strokeWidth = 2.dp,
                            color = Color.White,
                        )
                    } else {
                        Icon(
                            imageVector = if (p.playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (p.playbackState.isPlaying) "Pause" else "Play",
                            tint = Color.White,
                            modifier = Modifier.size(38.dp),
                        )
                    }
                }

                IconButton(
                    onClick = p.onSkipNext,
                    enabled = p.playbackState.hasNext,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("now_playing_next_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next",
                        tint = if (p.playbackState.hasNext) Color.White else Color.White.copy(alpha = 0.3f),
                        modifier = Modifier.size(30.dp),
                    )
                }

                IconButton(
                    onClick = p.onOpenQueue,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("now_playing_queue_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                        contentDescription = "Queue",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}

/**
 * STYLE 6: EDITORIAL
 */
@Composable
private fun EditorialNowPlayingLayout(p: NowPlayingLayoutParameters) {
    val track = p.playbackState.currentTrack ?: return
    val prevEnabled = p.playbackState.hasPrevious || p.playbackState.positionMs > 0L

    val surfaceTone = remember(
        p.themeSettings.pureBlack,
        p.artworkColors?.darkAccentArgb,
        p.primaryAccent,
    ) {
        when {
            p.themeSettings.pureBlack -> Color(0xFF000000)
            p.artworkColors?.darkAccentArgb != null -> Color(p.artworkColors.darkAccentArgb).copy(alpha = 0.96f)
            else -> p.primaryAccent.copy(alpha = 0.28f)
        }
    }

    val pillContainerColor = Color.Black.copy(alpha = 0.34f)
    val softButtonColor = Color.White.copy(alpha = 0.14f)
    val playPillColor = p.primaryAccent.copy(alpha = 0.85f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(surfaceTone)
            .then(p.swipeGestureModifier),
    ) {
        if (p.contentMode == PlaybackContentMode.SONG) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.66f)
                    .align(Alignment.TopCenter),
            ) {
                SubcomposeAsyncImage(
                    model = track.thumbnailUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Black.copy(alpha = 0.35f),
                                0.55f to Color.Transparent,
                                1.0f to surfaceTone,
                            ),
                        ),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    onClick = p.onDismiss,
                    shape = CircleShape,
                    color = pillContainerColor,
                    modifier = Modifier
                        .size(42.dp)
                        .testTag("now_playing_collapse_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Collapse",
                            tint = Color.White,
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = p.onOpenQueue,
                        shape = RoundedCornerShape(14.dp),
                        color = pillContainerColor,
                        contentColor = Color.White,
                        modifier = Modifier
                            .size(42.dp)
                            .testTag("now_playing_queue_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                                contentDescription = "Queue",
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }

                    Surface(
                        onClick = p.onShare,
                        shape = RoundedCornerShape(14.dp),
                        color = pillContainerColor,
                        contentColor = Color.White,
                        modifier = Modifier
                            .size(42.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Share",
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
            ) {
                if (p.contentMode == PlaybackContentMode.VIDEO) {
                    VideoSurfaceBox(cornerRadius = 20.dp)
                    Spacer(modifier = Modifier.height(14.dp))
                } else if (p.showLyrics) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .shadow(16.dp, RoundedCornerShape(20.dp), spotColor = Color.Black.copy(alpha = 0.6f))
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.Black.copy(alpha = 0.65f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        LyricsBoxContent(p.lyricsState, p.onSeekTo, p.onToggleLyrics)
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                if (p.themeSettings.showSpectralVisualizer && p.hasAudioPermission && !p.reduceVisualEffects) {
                    SpectralVisualizerBar(
                        magnitudes = p.visualizerMagnitudes,
                        style = p.themeSettings.visualizerStyle,
                        primaryColor = Color.White,
                        secondaryColor = p.primaryAccent,
                        isPlaying = p.playbackState.isPlaying,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(22.dp),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp),
                    ) {
                        Text(
                            text = track.title,
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = track.artist,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Surface(
                        onClick = p.onToggleLike,
                        shape = CircleShape,
                        color = softButtonColor,
                        contentColor = if (p.isLiked) p.primaryAccent else Color.White,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("now_playing_like_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (p.isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "Like",
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column(modifier = Modifier.fillMaxWidth()) {
                    NowPlayingSlider(
                        style = p.themeSettings.playerSliderStyle,
                        currentFraction = p.currentFraction,
                        durationMs = p.durationMs,
                        primaryColor = Color.White,
                        reduceVisualEffects = p.reduceVisualEffects,
                        isPlaying = p.playbackState.isPlaying,
                        onSeekTo = p.onSeekTo,
                        compactTrack = true,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = formatTimeMs(p.displayedPositionMs),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.78f),
                        )
                        Text(
                            text = formatTimeMs(p.durationMs),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.78f),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("transport_controls_editorial"),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = p.onTogglePlayPause,
                        shape = RoundedCornerShape(24.dp),
                        color = playPillColor,
                        contentColor = Color.White,
                        modifier = Modifier
                            .weight(1.35f)
                            .height(68.dp)
                            .testTag("now_playing_play_pause_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (p.playbackState.isBuffering && !p.playbackState.isPlaying) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(26.dp),
                                    strokeWidth = 2.5.dp,
                                    color = Color.White,
                                )
                            } else {
                                Icon(
                                    imageVector = if (p.playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (p.playbackState.isPlaying) "Pause" else "Play",
                                    modifier = Modifier.size(34.dp),
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = p.onSkipPrevious,
                        enabled = prevEnabled,
                        shape = CircleShape,
                        color = softButtonColor,
                        modifier = Modifier
                            .size(68.dp)
                            .testTag("now_playing_prev_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.SkipPrevious,
                                contentDescription = "Previous",
                                tint = if (prevEnabled) Color.White else Color.White.copy(alpha = 0.35f),
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }

                    Surface(
                        onClick = p.onSkipNext,
                        enabled = p.playbackState.hasNext,
                        shape = CircleShape,
                        color = softButtonColor,
                        modifier = Modifier
                            .size(68.dp)
                            .testTag("now_playing_next_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = "Next",
                                tint = if (p.playbackState.hasNext) Color.White else Color.White.copy(alpha = 0.35f),
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = pillContainerColor,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(
                                onClick = p.onOpenSleepTimer,
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("now_playing_sleep_timer_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bedtime,
                                    contentDescription = "Sleep timer",
                                    tint = if (p.sleepTimerState !is SleepTimerState.Off) p.primaryAccent else Color.White,
                                    modifier = Modifier.size(21.dp),
                                )
                            }

                            IconButton(
                                onClick = { p.onSeekTo(0L) },
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("now_playing_replay_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Replay,
                                    contentDescription = "Replay track",
                                    tint = Color.White,
                                    modifier = Modifier.size(21.dp),
                                )
                            }

                            IconButton(
                                onClick = p.onToggleLyrics,
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("now_playing_lyrics_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lyrics,
                                    contentDescription = "Lyrics",
                                    tint = if (p.showLyrics) p.primaryAccent else Color.White,
                                    modifier = Modifier.size(21.dp),
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = p.onOpenMoreMenu,
                        shape = CircleShape,
                        color = pillContainerColor,
                        contentColor = Color.White,
                        modifier = Modifier
                            .size(54.dp)
                            .testTag("now_playing_more_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.MoreHoriz,
                                contentDescription = "More",
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InlineTextAction(
    icon: ImageVector,
    label: String,
    active: Boolean,
    testTag: String,
    onClick: () -> Unit,
) {
    val tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = tint,
            maxLines = 1,
        )
    }
}

@Composable
private fun OutlinedSquareIconButton(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    testTag: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (active) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
        border = BorderStroke(
            width = 1.dp,
            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
        ),
        modifier = Modifier
            .size(42.dp)
            .testTag(testTag),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (active) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

private fun formatTimeMs(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return String.format(Locale.US, "%d:%02d", minutes, seconds)
}

@Composable
private fun PlayerSecondaryButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    testTag: String,
    onClick: () -> Unit,
) {
    val color = if (active) MaterialTheme.colorScheme.primary else Color.Transparent
    val contentColor = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = color,
        contentColor = contentColor,
        modifier = Modifier
            .height(36.dp)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(16.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
            )
        }
    }
}

@Composable
private fun SleepTimerDialog(
    sleepTimerState: SleepTimerState,
    onSelectMinutes: (Int) -> Unit,
    onSelectEndOfTrack: () -> Unit,
    onTurnOff: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Sleep Timer") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(10, 15, 30, 45, 60).forEach { mins ->
                    TextButton(onClick = { onSelectMinutes(mins) }, modifier = Modifier.fillMaxWidth()) {
                        Text("$mins minutes")
                    }
                }
                TextButton(onClick = onSelectEndOfTrack, modifier = Modifier.fillMaxWidth()) {
                    Text("End of track")
                }
                if (sleepTimerState !is SleepTimerState.Off) {
                    TextButton(onClick = onTurnOff, modifier = Modifier.fillMaxWidth()) {
                        Text("Turn off sleep timer", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
private fun LyricsBoxContent(
    lyricsState: LyricsUiState,
    onSeekTo: (Long) -> Unit,
    onCloseLyrics: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        IconButton(
            onClick = onCloseLyrics,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(32.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Close lyrics",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
        when (lyricsState) {
            is LyricsUiState.Idle, is LyricsUiState.Loading -> {
                CircularProgressIndicator()
            }
            is LyricsUiState.Loaded -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    items(lyricsState.lyrics.lines) { line ->
                        Text(
                            text = line.text,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.clickable {
                                onSeekTo(line.startTimeMs ?: 0L)
                            },
                        )
                    }
                }
            }
            is LyricsUiState.Unavailable -> {
                Text(
                    text = lyricsState.reason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun SpectralVisualizerBar(
    magnitudes: List<Float>,
    style: VisualizerStyle,
    primaryColor: Color,
    secondaryColor: Color,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
) {
    val barCount = 32
    val animProgress = if (isPlaying) {
        rememberInfiniteTransition(label = "viz").animateFloat(
            initialValue = 0f,
            targetValue = 2f * Math.PI.toFloat(),
            animationSpec = infiniteRepeatable(tween(800, easing = LinearEasing), RepeatMode.Restart),
            label = "viz_anim",
        ).value
    } else {
        0f
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        when (style) {
            VisualizerStyle.BARS -> {
                val barWidth = (w / barCount.toFloat()) * 0.72f
                val gap = (w - (barWidth * barCount)) / (barCount - 1).coerceAtLeast(1)
                for (i in 0 until barCount) {
                    val raw = magnitudes.getOrNull(i)
                        ?: (if (isPlaying) ((sin((i * 0.3f + animProgress).toDouble()).toFloat() + 1f) / 2f) * 0.75f else 0.15f)
                    val barH = (raw * h).coerceIn(4.dp.toPx(), h)
                    val x = i * (barWidth + gap)
                    val y = h - barH
                    drawRoundRect(
                        color = primaryColor,
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barH),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                    )
                    drawRoundRect(
                        color = secondaryColor,
                        topLeft = Offset(x, (y - 4.dp.toPx()).coerceAtLeast(0f)),
                        size = Size(barWidth, 2.dp.toPx()),
                        cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx()),
                    )
                }
            }

            VisualizerStyle.MIRRORED -> {
                val cy = h / 2f
                drawLine(
                    color = primaryColor.copy(alpha = 0.25f),
                    start = Offset(0f, cy),
                    end = Offset(w, cy),
                    strokeWidth = 1.dp.toPx(),
                )
                val topPath = Path()
                val bottomPath = Path()
                val step = (w / (barCount - 1).coerceAtLeast(1))
                for (i in 0 until barCount) {
                    val raw = magnitudes.getOrNull(i)
                        ?: (if (isPlaying) ((cos((i * 0.28f + animProgress).toDouble()).toFloat() + 1f) / 2f) * 0.75f else 0.14f)
                    val amp = (raw * cy).coerceIn(2.dp.toPx(), cy)
                    val x = i * step
                    if (i == 0) {
                        topPath.moveTo(x, cy - amp)
                        bottomPath.moveTo(x, cy + amp)
                    } else {
                        topPath.lineTo(x, cy - amp)
                        bottomPath.lineTo(x, cy + amp)
                    }
                }
                drawPath(topPath, color = primaryColor, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))
                drawPath(bottomPath, color = secondaryColor, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))
            }

            VisualizerStyle.DOT_PEAKS -> {
                val dotCount = 24
                val spacing = w / (dotCount - 1).coerceAtLeast(1)
                for (i in 0 until dotCount) {
                    val raw = magnitudes.getOrNull(i)
                        ?: (if (isPlaying) ((sin((i * 0.4f + animProgress * 1.5f).toDouble()).toFloat() + 1f) / 2f) * 0.8f else 0.2f)
                    val y = h - (raw * (h - 6.dp.toPx())).coerceIn(4.dp.toPx(), h - 4.dp.toPx())
                    val x = i * spacing
                    drawCircle(
                        color = if (i % 2 == 0) primaryColor else secondaryColor,
                        radius = 4.dp.toPx(),
                        center = Offset(x, y),
                    )
                }
            }
        }
    }
}