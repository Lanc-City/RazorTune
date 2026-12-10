package com.example

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.OfflineDownloadManager
import com.example.model.DarkThemeMode
import com.example.model.DownloadStatus
import com.example.model.HomeMoodChip
import com.example.model.PlaylistSummary
import com.example.model.SearchFilterOption
import com.example.model.Track
import com.example.ui.components.AddToPlaylistDialog
import com.example.ui.components.BottomNavTabItem
import com.example.ui.components.CreatePlaylistDialog
import com.example.ui.components.MiniPlayerBar
import com.example.ui.components.NowPlayingSheet
import com.example.ui.components.RazorTuneBottomNavBar
import com.example.ui.components.TrackActionsSheet
import com.example.ui.components.TrackDetailsDialog
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AppearanceSettingsScreen
import com.example.ui.screens.ArtistScreen
import com.example.ui.screens.AudioEffectsScreen
import com.example.ui.screens.BatteryPerformanceScreen
import com.example.ui.screens.DedicatedSearchScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PlaybackSettingsScreen
import com.example.ui.screens.PlaylistDetailScreen
import com.example.ui.screens.PlaylistsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.StorageScreen
import com.example.ui.theme.RazorTuneTheme
import com.example.ui.viewmodel.AccountViewModel
import com.example.ui.viewmodel.ArtistDetailViewModel
import com.example.ui.viewmodel.AudioEffectsViewModel
import com.example.ui.viewmodel.HistoryViewModel
import com.example.ui.viewmodel.PerformanceViewModel
import com.example.ui.viewmodel.PlaylistDetailViewModel
import com.example.ui.viewmodel.PlaylistsUiState
import com.example.ui.viewmodel.PlaylistsViewModel
import com.example.ui.viewmodel.SearchViewModel
import com.example.ui.viewmodel.StatsViewModel
import com.example.ui.viewmodel.StorageViewModel
import com.example.ui.viewmodel.ThemeViewModel
import com.example.ui.viewmodel.TrackActionsViewModel
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

@Serializable
data object SearchRoute

@Serializable
data object PlaylistsRoute

@Serializable
data object SettingsRoute

@Serializable
data object LookAndFeelRoute

@Serializable
data object PlaybackSettingsRoute

@Serializable
data object AccountRoute

@Serializable
data object StorageRoute

@Serializable
data object StatsRoute

@Serializable
data object HistoryRoute

@Serializable
data object BatteryPerformanceRoute

@Serializable
data object AudioEffectsRoute

@Serializable
data object AboutRoute

@Serializable
data class PlaylistDetailRoute(
    val playlistId: String,
    val title: String,
)

@Serializable
data class ArtistRoute(
    val artistId: String,
    val name: String,
)

private data class TopLevelTab(
    val route: Any,
    val labelRes: Int,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val testTag: String,
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        setContent {
            val themeViewModel: ThemeViewModel = viewModel()
            val themeSettings by themeViewModel.settings.collectAsStateWithLifecycle()
            val artworkColors by themeViewModel.artworkColors.collectAsStateWithLifecycle()

            val isDark = when (themeSettings.darkThemeMode) {
                DarkThemeMode.FOLLOW_SYSTEM -> isSystemInDarkTheme()
                DarkThemeMode.ON -> true
                DarkThemeMode.OFF -> false
            }

            DisposableEffect(isDark) {
                val barStyle = if (isDark) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle,
                )
                onDispose {}
            }

            RazorTuneTheme(
                settings = themeSettings,
                artworkColors = artworkColors,
            ) {
                RazorTuneApp(themeViewModel = themeViewModel)
            }
        }
    }
}

@Composable
fun RazorTuneApp(
    themeViewModel: ThemeViewModel = viewModel(),
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val playbackController = RazorTuneApplication.instance.playbackController
    val coroutineScope = rememberCoroutineScope()

    val searchViewModel: SearchViewModel = viewModel()
    val playlistsViewModel: PlaylistsViewModel = viewModel()
    val accountViewModel: AccountViewModel = viewModel()
    val trackActionsViewModel: TrackActionsViewModel = viewModel()
    val storageViewModel: StorageViewModel = viewModel()
    val performanceViewModel: PerformanceViewModel = viewModel()
    val audioEffectsViewModel: AudioEffectsViewModel = viewModel()

    val playbackState by playbackController.playbackState.collectAsStateWithLifecycle()
    val sleepTimerState by playbackController.sleepTimerState.collectAsStateWithLifecycle()
    val audioSessionId by playbackController.audioSessionId.collectAsStateWithLifecycle()
    val visualizerMagnitudes by playbackController.audioVisualizerManager.magnitudes.collectAsStateWithLifecycle()
    val accountState by accountViewModel.uiState.collectAsStateWithLifecycle()
    val playlistsState by playlistsViewModel.uiState.collectAsStateWithLifecycle()
    val themeSettings by themeViewModel.settings.collectAsStateWithLifecycle()
    val artworkColors by themeViewModel.artworkColors.collectAsStateWithLifecycle()
    val performanceSettings by performanceViewModel.settings.collectAsStateWithLifecycle()
    val audioEffectsSettings by audioEffectsViewModel.settings.collectAsStateWithLifecycle()

    var updateInfo by remember { mutableStateOf<UpdateInfo?>(null) }

    LaunchedEffect(Unit) {
        val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        val currentVersion = pInfo.versionName ?: "1.0.0"
        updateInfo = GitHubUpdateChecker.checkForUpdate(currentVersion)
    }

    LaunchedEffect(themeSettings.customDnsEnabled) {
        RazorTuneApplication.instance.innerTubeRepository.setCustomDnsEnabled(themeSettings.customDnsEnabled)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val powerManager = remember(context) {
        context.getSystemService(Context.POWER_SERVICE) as? PowerManager
    }
    var isSystemPowerSaveMode by remember {
        mutableStateOf<Boolean>(powerManager?.isPowerSaveMode ?: false)
    }
    var isUnrestrictedBattery by remember {
        mutableStateOf<Boolean>(powerManager?.isIgnoringBatteryOptimizations(context.packageName) ?: false)
    }
    DisposableEffect(lifecycleOwner, context, powerManager) {
        fun refreshPowerFlags() {
            isSystemPowerSaveMode = powerManager?.isPowerSaveMode ?: false
            isUnrestrictedBattery =
                powerManager?.isIgnoringBatteryOptimizations(context.packageName) ?: false
        }
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refreshPowerFlags()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                refreshPowerFlags()
            }
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            runCatching { context.unregisterReceiver(receiver) }
        }
    }
    val reduceVisualEffects = performanceSettings.reduceVisualEffects ||
            (performanceSettings.autoReduceOnLowBattery && isSystemPowerSaveMode)

    val downloadStates: Map<String, DownloadStatus> by trackActionsViewModel.downloadStates.collectAsStateWithLifecycle()
    val downloadedTracks by storageViewModel.downloadedTracks.collectAsStateWithLifecycle()
    val downloadedPlaylists by storageViewModel.downloadedPlaylists.collectAsStateWithLifecycle()
    val singleDownloadedTracks by storageViewModel.singleDownloadedTracks.collectAsStateWithLifecycle()
    val totalDownloadedBytes by storageViewModel.totalDownloadedBytes.collectAsStateWithLifecycle()
    val cacheSizeBytes by storageViewModel.cacheSizeBytes.collectAsStateWithLifecycle()
    val downloadOverWifiOnly by storageViewModel.downloadOverWifiOnly.collectAsStateWithLifecycle()
    val likedVideoIds by trackActionsViewModel.likedVideoIds.collectAsStateWithLifecycle()
    val lyricsState by trackActionsViewModel.lyricsState.collectAsStateWithLifecycle()
    val streamDetailsState by trackActionsViewModel.streamDetailsState.collectAsStateWithLifecycle()

    var showNowPlayingSheet by rememberSaveable { mutableStateOf(false) }
    var showLyrics by rememberSaveable { mutableStateOf(false) }
    var showCreatePlaylistForPicker by rememberSaveable { mutableStateOf(false) }
    var notificationRequested by rememberSaveable { mutableStateOf(false) }
    var audioPermissionRequested by rememberSaveable { mutableStateOf(false) }

    var menuTrack by remember { mutableStateOf<Track?>(null) }
    var activeRemoveFromPlaylist by remember { mutableStateOf<(() -> Unit)?>(null) }
    var playlistPickerTrack by remember { mutableStateOf<Track?>(null) }
    var detailsTrack by remember { mutableStateOf<Track?>(null) }

    val messageHostState = remember { androidx.compose.material3.SnackbarHostState() }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { _ -> }

    fun showFeedback(message: String) {
        coroutineScope.launch {
            messageHostState.showSnackbar(message)
        }
    }

    fun ensureNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notificationRequested) {
            notificationRequested = true
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    fun playTracks(tracks: List<Track>, startIndex: Int) {
        ensureNotificationPermissionIfNeeded()
        playbackController.playQueue(tracks, startIndex)
    }

    fun playSingleWithQueue(track: Track, queue: List<Track>) {
        ensureNotificationPermissionIfNeeded()
        playbackController.playTrack(track, queue)
    }

    fun shareTrack(track: Track) {
        val shareText = "${track.title} — ${track.artist}\nhttps://music.youtube.com/watch?v=${track.videoId}"
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "${track.title} — ${track.artist}")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        val chooser = Intent.createChooser(sendIntent, "Share track")
        runCatching { context.startActivity(chooser) }
            .onFailure { showFeedback("Unable to open share sheet") }
    }

    LaunchedEffect(playbackState.errorMessage) {
        val error = playbackState.errorMessage ?: return@LaunchedEffect
        messageHostState.showSnackbar(error)
        playbackController.clearError()
    }

    LaunchedEffect(accountState.statusMessage) {
        val message = accountState.statusMessage ?: return@LaunchedEffect
        messageHostState.showSnackbar(message)
        accountViewModel.clearStatusMessage()
    }

    LaunchedEffect(showLyrics, playbackState.currentTrack?.videoId) {
        val currentId = playbackState.currentTrack?.videoId
        if (showLyrics && !currentId.isNullOrBlank()) {
            trackActionsViewModel.loadLyricsForTrack(currentId)
        }
    }

    val tabs = remember {
        listOf(
            TopLevelTab(
                route = HomeRoute,
                labelRes = R.string.nav_home,
                selectedIcon = Icons.Rounded.Home,
                unselectedIcon = Icons.Outlined.Home,
                testTag = "nav_tab_home",
            ),
            TopLevelTab(
                route = SearchRoute,
                labelRes = R.string.nav_search,
                selectedIcon = Icons.Rounded.Search,
                unselectedIcon = Icons.Outlined.Search,
                testTag = "nav_tab_search",
            ),
            TopLevelTab(
                route = PlaylistsRoute,
                labelRes = R.string.nav_playlists,
                selectedIcon = Icons.AutoMirrored.Rounded.QueueMusic,
                unselectedIcon = Icons.AutoMirrored.Outlined.QueueMusic,
                testTag = "nav_tab_playlists",
            ),
        )
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isInSettingsFlow = currentDestination?.hasRoute<SettingsRoute>() == true ||
            currentDestination?.hasRoute<LookAndFeelRoute>() == true ||
            currentDestination?.hasRoute<PlaybackSettingsRoute>() == true ||
            currentDestination?.hasRoute<AccountRoute>() == true ||
            currentDestination?.hasRoute<StorageRoute>() == true ||
            currentDestination?.hasRoute<StatsRoute>() == true ||
            currentDestination?.hasRoute<BatteryPerformanceRoute>() == true ||
            currentDestination?.hasRoute<AudioEffectsRoute>() == true ||
            currentDestination?.hasRoute<AboutRoute>() == true

    fun navigateToTab(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val liquidGlass = themeSettings.liquidGlass
    val glassT = themeSettings.glassIntensity.coerceIn(0f, 1f)
    val screenBackground = if (themeSettings.pureBlack) Color(0xFF000000) else MaterialTheme.colorScheme.background

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBackground),
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = screenBackground,
            snackbarHost = { androidx.compose.material3.SnackbarHost(hostState = messageHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(screenBackground)
                    .padding(top = innerPadding.calculateTopPadding())
                    .windowInsetsPadding(WindowInsets.statusBars),
            ) {
                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        NavHost(
                            navController = navController,
                            startDestination = HomeRoute,
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            composable<HomeRoute> {
                                val homeState by searchViewModel.homeState.collectAsStateWithLifecycle()
                                val moodChips by searchViewModel.moodChips.collectAsStateWithLifecycle()
                                val selectedMood by searchViewModel.selectedMood.collectAsStateWithLifecycle()
                                val isLoadingMood by searchViewModel.isLoadingMood.collectAsStateWithLifecycle()

                                HomeScreen(
                                    homeState = homeState,
                                    currentTrackId = playbackState.currentTrack?.videoId,
                                    thumbnailCornerRadius = themeSettings.thumbnailCornerRadius,
                                    contentLayoutStyle = themeSettings.contentLayoutStyle,
                                    downloadStates = downloadStates,
                                    onRefreshHome = { searchViewModel.refreshHome() },
                                    onOpenStats = { navController.navigate(StatsRoute) },
                                    onOpenSettings = { navController.navigate(SettingsRoute) },
                                    onOpenAccount = { navController.navigate(AccountRoute) },
                                    onPlayTrack = { track: Track, queue: List<Track> -> playSingleWithQueue(track, queue) },
                                    onOpenPlaylistOrAlbum = { id: String, title: String ->
                                        navController.navigate(PlaylistDetailRoute(id, title))
                                    },
                                    onOpenArtist = { artistId: String, artistName: String ->
                                        navController.navigate(ArtistRoute(artistId, artistName))
                                    },
                                    moodChips = moodChips,
                                    selectedMood = selectedMood,
                                    isLoadingMood = isLoadingMood,
                                    onSelectMoodChip = { chip: HomeMoodChip -> searchViewModel.selectMoodChip(chip) },
                                    onOpenTrackMenu = { track: Track -> menuTrack = track },
                                    onUnpinSpeedDial = { videoId -> searchViewModel.unpinSpeedDialTrack(videoId) },
                                    onLoadMoreHome = { searchViewModel.loadMoreHome() },
                                    accountAvatarUrl = accountState.accountAvatarUrl ?: accountState.accountInfo?.thumbnailUrl,
                                )
                            }

                            composable<SearchRoute> {
                                val query by searchViewModel.query.collectAsStateWithLifecycle()
                                val selectedFilter by searchViewModel.selectedFilter.collectAsStateWithLifecycle()
                                val uiState by searchViewModel.uiState.collectAsStateWithLifecycle()
                                val recentQueries by searchViewModel.recentQueries.collectAsStateWithLifecycle()
                                val recentItems by searchViewModel.recentItems.collectAsStateWithLifecycle()

                                DedicatedSearchScreen(
                                    query = query,
                                    selectedFilter = selectedFilter,
                                    uiState = uiState,
                                    recentQueries = recentQueries,
                                    recentItems = recentItems,
                                    currentTrackId = playbackState.currentTrack?.videoId,
                                    thumbnailCornerRadius = themeSettings.thumbnailCornerRadius,
                                    contentLayoutStyle = themeSettings.contentLayoutStyle,
                                    downloadStates = downloadStates,
                                    onQueryChange = { q: String -> searchViewModel.onQueryChange(q) },
                                    onSelectFilter = { f: SearchFilterOption -> searchViewModel.selectFilter(f) },
                                    onSubmitSearch = { searchViewModel.submitSearch() },
                                    onRemoveQuery = { q -> searchViewModel.removeRecentQuery(q) },
                                    onClearQueries = { searchViewModel.clearRecentQueries() },
                                    onRemoveRecentItem = { id -> searchViewModel.removeRecentItem(id) },
                                    onClearRecentItems = { searchViewModel.clearRecentItems() },
                                    onAddRecentItem = { item -> searchViewModel.addRecentItem(item) },
                                    onOpenStats = { navController.navigate(StatsRoute) },
                                    onOpenSettings = { navController.navigate(SettingsRoute) },
                                    onOpenAccount = { navController.navigate(AccountRoute) },
                                    onPlayTrack = { track: Track, queue: List<Track> -> playSingleWithQueue(track, queue) },
                                    onOpenPlaylistOrAlbum = { id: String, title: String ->
                                        navController.navigate(PlaylistDetailRoute(id, title))
                                    },
                                    onOpenArtist = { artistId: String, artistName: String ->
                                        navController.navigate(ArtistRoute(artistId, artistName))
                                    },
                                    onLoadMore = { searchViewModel.loadMoreResults() },
                                    onOpenTrackMenu = { track: Track -> menuTrack = track },
                                )
                            }

                            composable<PlaylistsRoute> {
                                PlaylistsScreen(
                                    uiState = playlistsState,
                                    downloadedTracks = downloadedTracks,
                                    downloadedPlaylists = downloadedPlaylists,
                                    singleDownloadedTracks = singleDownloadedTracks,
                                    downloadStates = downloadStates,
                                    currentTrackId = playbackState.currentTrack?.videoId,
                                    thumbnailCornerRadius = themeSettings.thumbnailCornerRadius,
                                    contentLayoutStyle = themeSettings.contentLayoutStyle,
                                    onRefresh = { playlistsViewModel.refresh() },
                                    onNavigateToAccount = { navController.navigate(AccountRoute) },
                                    onOpenPlaylist = { playlist ->
                                        navController.navigate(
                                            PlaylistDetailRoute(playlist.id, playlist.title),
                                        )
                                    },
                                    onCreatePlaylist = { title ->
                                        playlistsViewModel.createPlaylist(
                                            title = title,
                                            onFeedback = ::showFeedback,
                                            onComplete = { playlistsViewModel.refresh() },
                                        )
                                    },
                                    onDeletePlaylist = { playlist ->
                                        playlistsViewModel.deletePlaylist(
                                            playlistId = playlist.id,
                                            onFeedback = ::showFeedback,
                                            onComplete = { playlistsViewModel.refresh() },
                                        )
                                    },
                                    onPlayTracks = { tracks, idx -> playTracks(tracks, idx) },
                                    onOpenTrackMenu = { track -> menuTrack = track },
                                )
                            }

                            composable<PlaylistDetailRoute> { backStackEntry ->
                                val route = backStackEntry.toRoute<PlaylistDetailRoute>()
                                val detailViewModel: PlaylistDetailViewModel = viewModel(
                                    viewModelStoreOwner = backStackEntry,
                                )
                                val detailState by detailViewModel.uiState.collectAsStateWithLifecycle()

                                LaunchedEffect(route.playlistId) {
                                    detailViewModel.load(route.playlistId, route.title)
                                }

                                PlaylistDetailScreen(
                                    fallbackTitle = route.title,
                                    uiState = detailState,
                                    currentTrackId = playbackState.currentTrack?.videoId,
                                    thumbnailCornerRadius = themeSettings.thumbnailCornerRadius,
                                    contentLayoutStyle = themeSettings.contentLayoutStyle,
                                    downloadStates = downloadStates,
                                    onBack = { navController.popBackStack() },
                                    onRetry = {
                                        detailViewModel.reload(route.playlistId, route.title)
                                    },
                                    onPlayTracks = { tracks, idx -> playTracks(tracks, idx) },
                                    onDownloadAll = { tracks ->
                                        trackActionsViewModel.downloadPlaylist(route.playlistId, route.title, tracks, ::showFeedback)
                                    },
                                    onOpenTrackMenu = { track ->
                                        menuTrack = track
                                        activeRemoveFromPlaylist = {
                                            detailViewModel.removeTrackFromPlaylist(route.playlistId, track, ::showFeedback)
                                        }
                                    },
                                    onDeletePlaylist = {
                                        detailViewModel.deletePlaylist(
                                            playlistId = route.playlistId,
                                            onFeedback = ::showFeedback,
                                            onComplete = {
                                                playlistsViewModel.refresh()
                                                navController.popBackStack()
                                            },
                                        )
                                    },
                                )
                            }

                            composable<ArtistRoute> { backStackEntry ->
                                val route = backStackEntry.toRoute<ArtistRoute>()
                                val artistViewModel: ArtistDetailViewModel = viewModel(
                                    viewModelStoreOwner = backStackEntry,
                                )
                                val artistState by artistViewModel.uiState.collectAsStateWithLifecycle()

                                LaunchedEffect(route.artistId) {
                                    artistViewModel.load(route.artistId)
                                }

                                ArtistScreen(
                                    fallbackName = route.name,
                                    uiState = artistState,
                                    currentTrackId = playbackState.currentTrack?.videoId,
                                    thumbnailCornerRadius = themeSettings.thumbnailCornerRadius,
                                    contentLayoutStyle = themeSettings.contentLayoutStyle,
                                    downloadStates = downloadStates,
                                    onBack = { navController.popBackStack() },
                                    onRetry = { artistViewModel.reload(route.artistId) },
                                    onPlayTracks = { tracks, idx -> playTracks(tracks, idx) },
                                    onOpenAlbum = { albumBrowseId, albumTitle ->
                                        navController.navigate(PlaylistDetailRoute(albumBrowseId, albumTitle))
                                    },
                                    onOpenTrackMenu = { track -> menuTrack = track },
                                )
                            }

                            composable<SettingsRoute> {
                                val songWord = if (downloadedTracks.size == 1) "1 song" else "${downloadedTracks.size} songs"
                                val storageSummary = "${OfflineDownloadManager.formatBytes(totalDownloadedBytes)} offline • $songWord"
                                val batteryStatusText = if (isUnrestrictedBattery) {
                                    "Unrestricted battery"
                                } else {
                                    "Battery optimization active"
                                }
                                val batteryPerformanceSummary = "${performanceSettings.audioQuality.shortLabel} quality • $batteryStatusText"
                                val audioEffectsSummary = if (audioEffectsSettings.enabled) {
                                    buildString {
                                        append(audioEffectsSettings.preset.label)
                                        if (audioEffectsSettings.loudnessGainMb > 0) {
                                            append(" • +${String.format(java.util.Locale.US, "%.1f", audioEffectsSettings.loudnessGainMb / 100f)} dB")
                                        }
                                        if (audioEffectsSettings.bassBoostStrength > 0) {
                                            append(" • Bass ${audioEffectsSettings.bassBoostStrength / 10}%")
                                        }
                                    }
                                } else {
                                    "Off"
                                }
                                SettingsScreen(
                                    accountState = accountState,
                                    themeSettings = themeSettings,
                                    storageSummary = storageSummary,
                                    batteryPerformanceSummary = batteryPerformanceSummary,
                                    audioEffectsSummary = audioEffectsSummary,
                                    onBack = { navController.popBackStack() },
                                    onOpenAccountAndSync = { navController.navigate(AccountRoute) },
                                    onOpenLookAndFeel = { navController.navigate(LookAndFeelRoute) },
                                    onOpenPlaybackSettings = { navController.navigate(PlaybackSettingsRoute) },
                                    onToggleCustomDns = { enabled: Boolean ->
                                        themeViewModel.setCustomDnsEnabled(enabled)
                                        showFeedback(if (enabled) "Cloudflare DoH Enabled" else "Cloudflare DoH Disabled")
                                    },
                                    onOpenStorage = { navController.navigate(StorageRoute) },
                                    onOpenStats = { navController.navigate(StatsRoute) },
                                    onOpenHistory = { navController.navigate(HistoryRoute) },
                                    onOpenBatteryPerformance = { navController.navigate(BatteryPerformanceRoute) },
                                    onOpenAudioEffects = { navController.navigate(AudioEffectsRoute) },
                                    onOpenAbout = { navController.navigate(AboutRoute) },
                                )
                            }

                            composable<StatsRoute> { backStackEntry ->
                                val statsViewModel: StatsViewModel = viewModel(
                                    viewModelStoreOwner = backStackEntry,
                                )
                                val selectedRange by statsViewModel.selectedRange.collectAsStateWithLifecycle()
                                val statsUiState by statsViewModel.uiState.collectAsStateWithLifecycle()

                                StatsScreen(
                                    selectedRange = selectedRange,
                                    uiState = statsUiState,
                                    thumbnailCornerRadius = themeSettings.thumbnailCornerRadius,
                                    onBack = { navController.popBackStack() },
                                    onSelectRange = { range -> statsViewModel.selectRange(range) },
                                    onClearStats = {
                                        statsViewModel.clearStats()
                                        showFeedback("Cleared listening history")
                                    },
                                    onOpenArtist = { track ->
                                        trackActionsViewModel.resolveArtist(
                                            track = track,
                                            onResolved = { artistId, artistName ->
                                                navController.navigate(ArtistRoute(artistId, artistName))
                                            },
                                            onUnavailable = ::showFeedback,
                                        )
                                    },
                                    onPlayTrack = { track: Track, queue: List<Track> -> playSingleWithQueue(track, queue) },
                                    onShuffleTopTracks = { tracks ->
                                        val shuffled = tracks.shuffled()
                                        if (shuffled.isNotEmpty()) {
                                            playTracks(shuffled, 0)
                                        }
                                    },
                                    onExploreMusic = {
                                        navController.popBackStack(SearchRoute, inclusive = false)
                                    },
                                )
                            }

                            composable<HistoryRoute> { backStackEntry ->
                                val historyViewModel: HistoryViewModel = viewModel(
                                    viewModelStoreOwner = backStackEntry,
                                )
                                val historyUiState by historyViewModel.uiState.collectAsStateWithLifecycle()

                                HistoryScreen(
                                    uiState = historyUiState,
                                    thumbnailCornerRadius = themeSettings.thumbnailCornerRadius,
                                    onBack = { navController.popBackStack() },
                                    onSearchQueryChange = { query -> historyViewModel.onSearchQueryChange(query) },
                                    onSortOrderChange = { order -> historyViewModel.onSortOrderChange(order) },
                                    onPlayTrack = { track -> playSingleWithQueue(track, listOf(track)) },
                                    onPlayNext = { track -> playbackController.addToQueue(track) },
                                    onAddToQueue = { track -> playbackController.addToQueue(track) },
                                    onDownloadTrack = { track ->
                                        RazorTuneApplication.instance.downloadManager.downloadTrack(track) { }
                                    },
                                    onDeleteEntry = { timestamp -> historyViewModel.deleteHistoryEntry(timestamp) },
                                    onClearHistory = {
                                        historyViewModel.clearHistory()
                                        showFeedback("Cleared listening history")
                                    },
                                    onShowFeedback = ::showFeedback,
                                )
                            }

                            composable<LookAndFeelRoute> {
                                AppearanceSettingsScreen(
                                    settings = themeSettings,
                                    onBack = { navController.popBackStack() },
                                    onSetDynamicArtworkTheme = { b -> themeViewModel.setDynamicArtworkTheme(b) },
                                    onSetDarkThemeMode = { mode -> themeViewModel.setDarkThemeMode(mode) },
                                    onSetPureBlack = { b -> themeViewModel.setPureBlack(b) },
                                    onSetPlayerBackgroundStyle = { style -> themeViewModel.setPlayerBackgroundStyle(style) },
                                    onSetLiquidGlass = { b -> themeViewModel.setLiquidGlass(b) },
                                    onSetGlassIntensity = { intensity -> themeViewModel.setGlassIntensity(intensity) },
                                    onSetNowPlayingStyle = { style -> themeViewModel.setNowPlayingStyle(style) },
                                    onSetPlayerSliderStyle = { style -> themeViewModel.setPlayerSliderStyle(style) },
                                    onSetMiniPlayerStyle = { style -> themeViewModel.setMiniPlayerStyle(style) },
                                    onSetMiniPlayerBackgroundStyle = { style -> themeViewModel.setMiniPlayerBackgroundStyle(style) },
                                    onSetNavBarStyle = { style -> themeViewModel.setNavBarStyle(style) },
                                    onSetNavBarBackgroundStyle = { style -> themeViewModel.setNavBarBackgroundStyle(style) },
                                    onSetContentLayoutStyle = { style -> themeViewModel.setContentLayoutStyle(style) },
                                    onSetMiniPlayerCornerRadiusDp = { r -> themeViewModel.setMiniPlayerCornerRadiusDp(r) },
                                    onSetMiniPlayerShowLike = { b -> themeViewModel.setMiniPlayerShowLike(b) },
                                    onSetMiniPlayerShowPrevious = { b -> themeViewModel.setMiniPlayerShowPrevious(b) },
                                    onSetMiniPlayerSwipeToSkip = { b -> themeViewModel.setMiniPlayerSwipeToSkip(b) },
                                    onSetEnableSwipeToChangeSong = { b -> themeViewModel.setEnableSwipeToChangeSong(b) },
                                    onSetMiniPlayerSwipeSensitivity = { s -> themeViewModel.setMiniPlayerSwipeSensitivity(s) },
                                    onSetThumbnailCornerRadius = { r -> themeViewModel.setThumbnailCornerRadius(r) },
                                    onSetShowSpectralVisualizer = { b -> themeViewModel.setShowSpectralVisualizer(b) },
                                    onSetVisualizerStyle = { style -> themeViewModel.setVisualizerStyle(style) },
                                )
                            }

                            composable<PlaybackSettingsRoute> {
                                PlaybackSettingsScreen(
                                    settings = performanceSettings,
                                    onBack = { navController.popBackStack() },
                                    onSetAutoplayEnabled = { b -> performanceViewModel.setAutoplayEnabled(b) },
                                    onSetAudioQuality = { mode -> performanceViewModel.setAudioQuality(mode) },
                                    onSetSkipSilence = { b -> performanceViewModel.setSkipSilence(b) },
                                    onSetPreloadNextTrack = { b -> performanceViewModel.setPreloadNextTrack(b) },
                                )
                            }

                            composable<AccountRoute> {
                                AccountScreen(
                                    uiState = accountState,
                                    isSyncingPlaylists = playlistsState is PlaylistsUiState.Loading,
                                    onBack = { navController.popBackStack() },
                                    onCookieCaptured = { cookie -> accountViewModel.onCookieCaptured(cookie) },
                                    onSyncPlaylistsNow = {
                                        playlistsViewModel.refresh()
                                        showFeedback("Syncing YouTube Music playlists…")
                                    },
                                    onSignOut = accountViewModel::signOut,
                                    onBrowsePlaylists = { navigateToTab(PlaylistsRoute) },
                                    onOpenHistory = { navController.navigate(HistoryRoute) },
                                )
                            }

                            composable<StorageRoute> {
                                StorageScreen(
                                    downloadedTracks = downloadedTracks,
                                    totalDownloadedBytes = totalDownloadedBytes,
                                    cacheSizeBytes = cacheSizeBytes,
                                    downloadOverWifiOnly = downloadOverWifiOnly,
                                    onBack = { navController.popBackStack() },
                                    onRefreshStats = { storageViewModel.refreshStorageStats() },
                                    onSetDownloadOverWifiOnly = { b -> storageViewModel.setDownloadOverWifiOnly(b) },
                                    onRemoveTrack = { videoId ->
                                        storageViewModel.removeDownloadedTrack(videoId)
                                        showFeedback("Removed offline song")
                                    },
                                    onDeleteAllDownloads = {
                                        storageViewModel.deleteAllDownloads {
                                            showFeedback("Deleted all offline downloads")
                                        }
                                    },
                                    onClearCache = {
                                        storageViewModel.clearTemporaryCache { freedBytes ->
                                            showFeedback("Cleared ${OfflineDownloadManager.formatBytes(freedBytes)} of temporary cache")
                                        }
                                    },
                                )
                            }

                            composable<BatteryPerformanceRoute> {
                                BatteryPerformanceScreen(
                                    settings = performanceSettings,
                                    onBack = { navController.popBackStack() },
                                    onSetReduceVisualEffects = { b -> performanceViewModel.setReduceVisualEffects(b) },
                                    onSetAutoReduceOnLowBattery = { b -> performanceViewModel.setAutoReduceOnLowBattery(b) },
                                )
                            }

                            composable<AudioEffectsRoute> {
                                AudioEffectsScreen(
                                    settings = audioEffectsSettings,
                                    audioSessionId = audioSessionId,
                                    onBack = { navController.popBackStack() },
                                    onSetEnabled = { b -> audioEffectsViewModel.setEnabled(b) },
                                    onSelectPreset = { p -> audioEffectsViewModel.selectPreset(p) },
                                    onSetBandLevel = { band, level -> audioEffectsViewModel.setBandLevel(band, level) },
                                    onSetBassBoost = { strength -> audioEffectsViewModel.setBassBoost(strength) },
                                    onSetVirtualizer = { strength -> audioEffectsViewModel.setVirtualizer(strength) },
                                    onSetLoudnessGain = { gain -> audioEffectsViewModel.setLoudnessGain(gain) },
                                    onResetAll = {
                                        audioEffectsViewModel.resetAll()
                                        showFeedback("Reset Audio Effects & EQ to Flat")
                                    },
                                )
                            }

                            composable<AboutRoute> {
                                AboutScreen(
                                    onBack = { navController.popBackStack() },
                                    onOpenLicenses = {
                                        showFeedback("Open source libraries & licenses")
                                    },
                                    onOpenGitHub = {
                                        val intent = Intent(
                                            Intent.ACTION_VIEW,
                                            "https://github.com".toUri(),
                                        )
                                        runCatching { context.startActivity(intent) }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .then(
                    if (isInSettingsFlow) {
                        Modifier.navigationBarsPadding()
                    } else {
                        Modifier
                    },
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MiniPlayerBar(
                playbackState = playbackState,
                liquidGlass = liquidGlass,
                glassIntensity = glassT,
                miniPlayerStyle = themeSettings.miniPlayerStyle,
                backgroundStyle = themeSettings.miniPlayerBackgroundStyle,
                cornerRadiusDp = themeSettings.miniPlayerCornerRadiusDp,
                thumbnailCornerRadius = themeSettings.thumbnailCornerRadius,
                showLike = themeSettings.miniPlayerShowLike,
                showPrevious = themeSettings.miniPlayerShowPrevious,
                swipeToSkip = themeSettings.miniPlayerSwipeToSkip,
                swipeSensitivity = themeSettings.miniPlayerSwipeSensitivity,
                isLiked = playbackState.currentTrack?.videoId in likedVideoIds,
                onExpand = { showNowPlayingSheet = true },
                onTogglePlayPause = { playbackController.togglePlayPause() },
                onSkipNext = { playbackController.skipToNext() },
                onSkipPrevious = { playbackController.skipToPrevious() },
                onToggleLike = {
                    playbackState.currentTrack?.let { trackActionsViewModel.toggleLike(it, ::showFeedback) }
                },
            )

            if (!isInSettingsFlow) {
                val navItems = tabs.map { tab ->
                    val tabKey = when (tab.route) {
                        is HomeRoute -> "home"
                        is SearchRoute -> "search"
                        is PlaylistsRoute -> "playlists"
                        else -> tab.testTag
                    }
                    BottomNavTabItem(
                        id = tabKey,
                        label = stringResource(tab.labelRes),
                        selectedIcon = tab.selectedIcon,
                        unselectedIcon = tab.unselectedIcon,
                        selected = isTabSelected(tab, currentDestination),
                        testTag = tab.testTag,
                    )
                }

                RazorTuneBottomNavBar(
                    navBarStyle = themeSettings.navBarStyle,
                    backgroundStyle = themeSettings.navBarBackgroundStyle,
                    glassIntensity = glassT,
                    pureBlack = themeSettings.pureBlack,
                    tabs = navItems,
                    onSelectTab = { id ->
                        when (id) {
                            "home" -> navigateToTab(HomeRoute)
                            "search" -> navigateToTab(SearchRoute)
                            "playlists" -> navigateToTab(PlaylistsRoute)
                        }
                    },
                )
            }
        }
    }

    updateInfo?.let { info ->
        AlertDialog(
            onDismissRequest = { updateInfo = null },
            title = { Text("Update Available (${info.version})") },
            text = { Text(info.releaseNotes) },
            confirmButton = {
                Button(onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, info.downloadUrl.toUri())
                    context.startActivity(intent)
                }) {
                    Text("Download Update")
                }
            },
            dismissButton = {
                TextButton(onClick = { updateInfo = null }) {
                    Text("Later")
                }
            },
        )
    }

    val currentTrack = playbackState.currentTrack
    if (showNowPlayingSheet && currentTrack != null) {
        NowPlayingSheet(
            playbackState = playbackState,
            themeSettings = themeSettings,
            artworkColors = artworkColors,
            isLiked = currentTrack.videoId in likedVideoIds,
            showLyrics = showLyrics,
            lyricsState = lyricsState,
            sleepTimerState = sleepTimerState,
            downloadStates = downloadStates,
            playlists = (playlistsState as? PlaylistsUiState.Success)?.playlists ?: emptyList(),
            reduceVisualEffects = reduceVisualEffects,
            visualizerMagnitudes = visualizerMagnitudes,
            hasPromptedAudioPermission = audioPermissionRequested,
            onMarkAudioPermissionPrompted = { audioPermissionRequested = true },
            onVisualizerActiveChange = { active -> playbackController.audioVisualizerManager.setActive(active) },
            onDismiss = { showNowPlayingSheet = false },
            onTogglePlayPause = { playbackController.togglePlayPause() },
            onSkipNext = { playbackController.skipToNext() },
            onSkipPrevious = { playbackController.skipToPrevious() },
            onSeekTo = { pos -> playbackController.seekTo(pos) },
            onSelectQueueIndex = { idx -> playbackController.skipToQueueIndex(idx) },
            onToggleLike = { trackActionsViewModel.toggleLike(currentTrack, ::showFeedback) },
            onShare = { shareTrack(currentTrack) },
            onToggleLyrics = { showLyrics = !showLyrics },
            onStartSleepTimerMinutes = { minutes ->
                playbackController.startSleepTimerMinutes(minutes)
                showFeedback("Sleep timer set for $minutes minutes")
            },
            onStartSleepTimerEndOfTrack = {
                playbackController.startSleepTimerEndOfTrack()
                showFeedback("Sleep timer set for end of track")
            },
            onCancelSleepTimer = {
                playbackController.cancelSleepTimer()
                showFeedback("Sleep timer turned off")
            },
            onOpenMoreMenu = { menuTrack = currentTrack },
            onOpenQueueTrackMenu = { track -> menuTrack = track },
            onAddToPlaylist = { track, playlist ->
                trackActionsViewModel.addToPlaylist(playlist, track, ::showFeedback)
            },
            onCreatePlaylist = { playlistName ->
                playlistsViewModel.createPlaylist(
                    title = playlistName,
                    onComplete = { newPlaylistId ->
                        val newPlaylist = PlaylistSummary(
                            id = newPlaylistId,
                            title = playlistName,
                            subtitle = "Custom Playlist",
                            songCountText = "1 song",
                            thumbnailUrl = null,
                        )
                        trackActionsViewModel.addToPlaylist(newPlaylist, currentTrack, ::showFeedback)
                        playlistsViewModel.refresh()
                    },
                    onFeedback = ::showFeedback,
                )
            },
        )
    }

    menuTrack?.let { selectedTrack ->
        val downloadStatus = downloadStates[selectedTrack.videoId] ?: DownloadStatus.NOT_DOWNLOADED
        TrackActionsSheet(
            track = selectedTrack,
            downloadStatus = downloadStatus,
            isLiked = selectedTrack.videoId in likedVideoIds,
            thumbnailCornerRadius = themeSettings.thumbnailCornerRadius,
            onDismiss = {
                menuTrack = null
                activeRemoveFromPlaylist = null
            },
            onRemoveFromPlaylist = activeRemoveFromPlaylist?.let { removeAction ->
                {
                    removeAction()
                }
            },
            onAddToQueue = {
                playbackController.addToQueue(selectedTrack)
                showFeedback("Added \"${selectedTrack.title}\" to queue")
            },
            onAddToPlaylist = {
                playlistPickerTrack = selectedTrack
            },
            onDownload = {
                trackActionsViewModel.downloadOrRemove(selectedTrack, ::showFeedback)
            },
            onAddToLibrary = {
                trackActionsViewModel.addToLibrary(selectedTrack, ::showFeedback)
            },
            onViewArtist = {
                trackActionsViewModel.resolveArtist(
                    track = selectedTrack,
                    onResolved = { artistId, artistName ->
                        showNowPlayingSheet = false
                        navController.navigate(ArtistRoute(artistId, artistName))
                    },
                    onUnavailable = ::showFeedback,
                )
            },
            onViewAlbum = {
                trackActionsViewModel.resolveAlbum(
                    track = selectedTrack,
                    onResolved = { albumBrowseId, albumTitle ->
                        showNowPlayingSheet = false
                        navController.navigate(PlaylistDetailRoute(albumBrowseId, albumTitle))
                    },
                    onUnavailable = ::showFeedback,
                )
            },
            onShare = {
                shareTrack(selectedTrack)
            },
            onToggleLyrics = {
                val activeId = playbackState.currentTrack?.videoId
                if (activeId == selectedTrack.videoId) {
                    showLyrics = !showLyrics
                } else {
                    playSingleWithQueue(selectedTrack, listOf(selectedTrack))
                    showLyrics = true
                }
                showNowPlayingSheet = true
            },
            onDetails = {
                trackActionsViewModel.loadStreamDetails(selectedTrack)
                detailsTrack = selectedTrack
            },
        )
    }

    playlistPickerTrack?.let { targetTrack ->
        AddToPlaylistDialog(
            track = targetTrack,
            playlistsState = playlistsState,
            onSelectPlaylist = { playlist ->
                trackActionsViewModel.addToPlaylist(playlist, targetTrack, ::showFeedback)
            },
            onCreateNewPlaylistClicked = {
                showCreatePlaylistForPicker = true
            },
            onOpenAccountSync = {
                showNowPlayingSheet = false
                navController.navigate(AccountRoute)
            },
            onDismiss = { playlistPickerTrack = null },
        )
    }

    if (showCreatePlaylistForPicker && playlistPickerTrack != null) {
        val targetTrack = playlistPickerTrack!!
        CreatePlaylistDialog(
            onDismiss = { showCreatePlaylistForPicker = false },
            onCreatePlaylist = { playlistName ->
                playlistsViewModel.createPlaylist(
                    title = playlistName,
                    onComplete = { newPlaylistId ->
                        val newPlaylist = PlaylistSummary(
                            id = newPlaylistId,
                            title = playlistName,
                            subtitle = "Custom Playlist",
                            songCountText = "1 song",
                            thumbnailUrl = null,
                        )
                        trackActionsViewModel.addToPlaylist(newPlaylist, targetTrack, ::showFeedback)
                        playlistsViewModel.refresh()
                        playlistPickerTrack = null
                    },
                    onFeedback = ::showFeedback,
                )
                showCreatePlaylistForPicker = false
            },
        )
    }

    detailsTrack?.let { targetTrack ->
        TrackDetailsDialog(
            track = targetTrack,
            downloadStatus = downloadStates[targetTrack.videoId] ?: DownloadStatus.NOT_DOWNLOADED,
            streamDetailsState = streamDetailsState,
            onDismiss = { detailsTrack = null },
        )
    }
}

private fun isTabSelected(
    tab: TopLevelTab,
    currentDestination: androidx.navigation.NavDestination?,
): Boolean = when (tab.route) {
    is HomeRoute -> currentDestination?.hasRoute<HomeRoute>() == true
    is SearchRoute -> currentDestination?.hasRoute<SearchRoute>() == true
    is PlaylistsRoute ->
        currentDestination?.hasRoute<PlaylistsRoute>() == true ||
                currentDestination?.hasRoute<PlaylistDetailRoute>() == true
    else -> false
}
