package com.example.model

import androidx.compose.runtime.Immutable

enum class DarkThemeMode(val label: String) {
    FOLLOW_SYSTEM("Follow system"),
    ON("On"),
    OFF("Off"),
}

enum class PlayerBackgroundStyle(val label: String) {
    BLUR("Blur"),
    GRADIENT("Gradient"),
    SOLID("Solid"),
}

enum class PlayerSliderStyle(val label: String) {
    STANDARD("Standard"),
    WAVY("Wavy"),
    THICK("Thick"),
    GLOW("Glow"),
}

enum class MiniPlayerStyle(val label: String) {
    FLOATING_CARD("Floating Card"),
    DOCKED("Docked"),
    COMPACT_PILL("Compact Pill"),
}

enum class NavBarStyle(val label: String) {
    FLOATING_GLASS("Floating Glass"),
    ARCHIVE_PILL("Archive Pill"),
    COMPACT_PILL("Compact Pill"),
    DOCKED("Docked"),
    MINIMAL_ICONS("Minimal Icons"),
}

enum class SurfaceBackgroundStyle(val label: String) {
    FOLLOW_THEME("Follow theme"),
    LIQUID_GLASS("Liquid glass"),
}

enum class ContentLayoutStyle(val label: String) {
    STANDARD("Standard"),
    COMPACT("Compact"),
    RAZORTUNE_EDITION("RazorTune Edition"),
}

enum class VisualizerStyle(val label: String) {
    BARS("Classic Bars"),
    MIRRORED("Mirrored Wave"),
    DOT_PEAKS("Glowing Peaks"),
}

@Immutable
data class ThemeSettings(
    val dynamicArtworkTheme: Boolean = false,
    val darkThemeMode: DarkThemeMode = DarkThemeMode.FOLLOW_SYSTEM,
    val pureBlack: Boolean = false,
    val playerBackgroundStyle: PlayerBackgroundStyle = PlayerBackgroundStyle.BLUR,
    val liquidGlass: Boolean = false,
    val glassIntensity: Float = 0.6f,
    val nowPlayingStyle: NowPlayingStyle = NowPlayingStyle.MODERN,
    val playerSliderStyle: PlayerSliderStyle = PlayerSliderStyle.GLOW,
    val miniPlayerStyle: MiniPlayerStyle = MiniPlayerStyle.COMPACT_PILL,
    val miniPlayerBackgroundStyle: SurfaceBackgroundStyle = SurfaceBackgroundStyle.FOLLOW_THEME,
    val navBarStyle: NavBarStyle = NavBarStyle.ARCHIVE_PILL,
    val navBarBackgroundStyle: SurfaceBackgroundStyle = SurfaceBackgroundStyle.FOLLOW_THEME,
    val contentLayoutStyle: ContentLayoutStyle = ContentLayoutStyle.RAZORTUNE_EDITION,
    val miniPlayerCornerRadiusDp: Int = 20,
    val miniPlayerShowLike: Boolean = false,
    val miniPlayerShowPrevious: Boolean = false,
    val miniPlayerSwipeToSkip: Boolean = true,
    val enableSwipeToChangeSong: Boolean = true,
    val miniPlayerSwipeSensitivity: Float = 0.5f,
    val thumbnailCornerRadius: Int = 16,
    val showSpectralVisualizer: Boolean = true,
    val visualizerStyle: VisualizerStyle = VisualizerStyle.BARS,
    val customDnsEnabled: Boolean = false,
)

@Immutable
data class ArtworkPaletteColors(
    val primaryArgb: Int,
    val secondaryArgb: Int,
    val tertiaryArgb: Int,
    val darkAccentArgb: Int,
)
