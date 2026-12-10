package com.example.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.model.ContentLayoutStyle
import com.example.model.DarkThemeMode
import com.example.model.MiniPlayerStyle
import com.example.model.NavBarStyle
import com.example.model.NowPlayingStyle
import com.example.model.PlayerBackgroundStyle
import com.example.model.PlayerSliderStyle
import com.example.model.SurfaceBackgroundStyle
import com.example.model.ThemeSettings
import com.example.model.VisualizerStyle

@Composable
fun LookAndFeelScreen(
    settings: ThemeSettings,
    onBack: () -> Unit,
    onSetDynamicArtworkTheme: (Boolean) -> Unit,
    onSetDarkThemeMode: (DarkThemeMode) -> Unit,
    onSetPureBlack: (Boolean) -> Unit,
    onSetPlayerBackgroundStyle: (PlayerBackgroundStyle) -> Unit,
    onSetLiquidGlass: (Boolean) -> Unit,
    onSetGlassIntensity: (Float) -> Unit,
    onSetNowPlayingStyle: (NowPlayingStyle) -> Unit,
    onSetPlayerSliderStyle: (PlayerSliderStyle) -> Unit,
    onSetMiniPlayerStyle: (MiniPlayerStyle) -> Unit,
    onSetMiniPlayerBackgroundStyle: (SurfaceBackgroundStyle) -> Unit = {},
    onSetNavBarStyle: (NavBarStyle) -> Unit,
    onSetNavBarBackgroundStyle: (SurfaceBackgroundStyle) -> Unit = {},
    onSetContentLayoutStyle: (ContentLayoutStyle) -> Unit,
    onSetMiniPlayerCornerRadiusDp: (Int) -> Unit,
    onSetMiniPlayerShowLike: (Boolean) -> Unit,
    onSetMiniPlayerShowPrevious: (Boolean) -> Unit,
    onSetMiniPlayerSwipeToSkip: (Boolean) -> Unit,
    onSetEnableSwipeToChangeSong: (Boolean) -> Unit = {},
    onSetMiniPlayerSwipeSensitivity: (Float) -> Unit = {},
    onSetThumbnailCornerRadius: (Int) -> Unit,
    onSetShowSpectralVisualizer: (Boolean) -> Unit,
    onSetVisualizerStyle: (VisualizerStyle) -> Unit,
    modifier: Modifier = Modifier,
) {
    AppearanceSettingsScreen(
        settings = settings,
        onBack = onBack,
        onSetDynamicArtworkTheme = onSetDynamicArtworkTheme,
        onSetDarkThemeMode = onSetDarkThemeMode,
        onSetPureBlack = onSetPureBlack,
        onSetPlayerBackgroundStyle = onSetPlayerBackgroundStyle,
        onSetLiquidGlass = onSetLiquidGlass,
        onSetGlassIntensity = onSetGlassIntensity,
        onSetNowPlayingStyle = onSetNowPlayingStyle,
        onSetPlayerSliderStyle = onSetPlayerSliderStyle,
        onSetMiniPlayerStyle = onSetMiniPlayerStyle,
        onSetMiniPlayerBackgroundStyle = onSetMiniPlayerBackgroundStyle,
        onSetNavBarStyle = onSetNavBarStyle,
        onSetNavBarBackgroundStyle = onSetNavBarBackgroundStyle,
        onSetContentLayoutStyle = onSetContentLayoutStyle,
        onSetMiniPlayerCornerRadiusDp = onSetMiniPlayerCornerRadiusDp,
        onSetMiniPlayerShowLike = onSetMiniPlayerShowLike,
        onSetMiniPlayerShowPrevious = onSetMiniPlayerShowPrevious,
        onSetMiniPlayerSwipeToSkip = onSetMiniPlayerSwipeToSkip,
        onSetEnableSwipeToChangeSong = onSetEnableSwipeToChangeSong,
        onSetMiniPlayerSwipeSensitivity = onSetMiniPlayerSwipeSensitivity,
        onSetThumbnailCornerRadius = onSetThumbnailCornerRadius,
        onSetShowSpectralVisualizer = onSetShowSpectralVisualizer,
        onSetVisualizerStyle = onSetVisualizerStyle,
        modifier = modifier,
    )
}