package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AppearanceSettingsScreen(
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
    onSetEnableSwipeToChangeSong: (Boolean) -> Unit,
    onSetMiniPlayerSwipeSensitivity: (Float) -> Unit,
    onSetThumbnailCornerRadius: (Int) -> Unit,
    onSetShowSpectralVisualizer: (Boolean) -> Unit,
    onSetVisualizerStyle: (VisualizerStyle) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("appearance_settings_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to Settings",
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Appearance & Layout",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ToggleSettingCard(
                    title = "Enable dynamic theme",
                    subtitle = "Take the app's colours from the cover of the playing track.",
                    checked = settings.dynamicArtworkTheme,
                    onCheckedChange = onSetDynamicArtworkTheme,
                    testTag = "switch_dynamic_theme",
                )

                SelectorSettingCard(
                    title = "Dark theme",
                    subtitle = "Choose when RazorTune uses dark surfaces.",
                ) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        DarkThemeMode.entries.forEachIndexed { index, mode ->
                            SegmentedButton(
                                selected = settings.darkThemeMode == mode,
                                onClick = { onSetDarkThemeMode(mode) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = DarkThemeMode.entries.size,
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("dark_theme_${mode.name.lowercase()}"),
                                label = {
                                    Text(
                                        text = mode.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                },
                            )
                        }
                    }
                }

                ToggleSettingCard(
                    title = "Pure black",
                    subtitle = "Use true black instead of dark grey on OLED screens.",
                    checked = settings.pureBlack,
                    onCheckedChange = onSetPureBlack,
                    testTag = "switch_pure_black",
                )

                val visibleNowPlayingStyles = NowPlayingStyle.entries.filter { it.name != "PRISM" }
                SelectorSettingCard(
                    title = "Now Playing Style",
                    subtitle = "Choose between Classic, Minimalist, Modern, Pixel, Editorial Magazine, and Editorial layouts.",
                ) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        visibleNowPlayingStyles.forEach { style ->
                            val selected = settings.nowPlayingStyle == style
                            FilterChip(
                                selected = selected,
                                onClick = { onSetNowPlayingStyle(style) },
                                label = {
                                    Text(
                                        text = style.label,
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                },
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                                    selectedBorderColor = MaterialTheme.colorScheme.primary,
                                    borderWidth = 1.dp,
                                    selectedBorderWidth = 1.5.dp,
                                ),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                    labelColor = MaterialTheme.colorScheme.onSurface,
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                                modifier = Modifier
                                    .heightIn(min = 44.dp)
                                    .testTag("now_playing_style_${style.name.lowercase()}"),
                            )
                        }
                    }
                }

                ToggleSettingCard(
                    title = "Spectral Bar Visualizer",
                    subtitle = "Display a live audio frequency visualizer under artwork in Now Playing.",
                    checked = settings.showSpectralVisualizer,
                    onCheckedChange = onSetShowSpectralVisualizer,
                    testTag = "switch_spectral_visualizer",
                )

                AnimatedVisibility(visible = settings.showSpectralVisualizer) {
                    SelectorSettingCard(
                        title = "Visualizer style",
                        subtitle = "Choose how frequencies are rendered under album artwork.",
                    ) {
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            VisualizerStyle.entries.forEachIndexed { index, style ->
                                SegmentedButton(
                                    selected = settings.visualizerStyle == style,
                                    onClick = { onSetVisualizerStyle(style) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = VisualizerStyle.entries.size,
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("visualizer_style_${style.name.lowercase()}"),
                                    label = {
                                        Text(
                                            text = style.label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            style = MaterialTheme.typography.labelLarge,
                                        )
                                    },
                                )
                            }
                        }
                    }
                }

                SelectorSettingCard(
                    title = "Player slider style",
                    subtitle = "Customize the progress track style on the Now Playing screen.",
                ) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        PlayerSliderStyle.entries.forEachIndexed { index, style ->
                            SegmentedButton(
                                selected = settings.playerSliderStyle == style,
                                onClick = { onSetPlayerSliderStyle(style) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = PlayerSliderStyle.entries.size,
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("player_slider_${style.name.lowercase()}"),
                                label = {
                                    Text(
                                        text = style.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                },
                            )
                        }
                    }
                }

                SelectorSettingCard(
                    title = "Player background style",
                    subtitle = "Customize the backdrop behind the Now Playing screen.",
                ) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        PlayerBackgroundStyle.entries.forEachIndexed { index, style ->
                            SegmentedButton(
                                selected = settings.playerBackgroundStyle == style,
                                onClick = { onSetPlayerBackgroundStyle(style) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = PlayerBackgroundStyle.entries.size,
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("player_bg_${style.name.lowercase()}"),
                                label = {
                                    Text(
                                        text = style.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                },
                            )
                        }
                    }
                }

                ToggleSettingCard(
                    title = "Enable swipe to change song",
                    subtitle = "Swipe left or right across album art or mini player to change track.",
                    checked = settings.enableSwipeToChangeSong,
                    onCheckedChange = onSetEnableSwipeToChangeSong,
                    testTag = "switch_enable_swipe_to_change_song",
                )

                AnimatedVisibility(visible = settings.enableSwipeToChangeSong) {
                    SliderSettingCard(
                        title = "Mini player swipe sensitivity",
                        subtitle = "Higher percentage triggers track skips with shorter drag gestures.",
                        value = settings.miniPlayerSwipeSensitivity,
                        enabled = true,
                        onValueChange = onSetMiniPlayerSwipeSensitivity,
                        testTag = "slider_mini_player_swipe_sensitivity",
                    )
                }

                SelectorSettingCard(
                    title = "Navigation Bar Style",
                    subtitle = "Choose the shape and layout of the bottom navigation bar.",
                ) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        NavBarStyle.entries.forEach { style ->
                            val selected = settings.navBarStyle == style
                            FilterChip(
                                selected = selected,
                                onClick = { onSetNavBarStyle(style) },
                                label = {
                                    Text(
                                        text = style.label,
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                                modifier = Modifier
                                    .heightIn(min = 44.dp)
                                    .testTag("nav_bar_style_${style.name.lowercase()}"),
                            )
                        }
                    }
                }

                SelectorSettingCard(
                    title = "Navigation bar background style",
                    subtitle = "Follow the active theme or force liquid glass on the navigation bar.",
                ) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SurfaceBackgroundStyle.entries.forEachIndexed { index, style ->
                            SegmentedButton(
                                selected = settings.navBarBackgroundStyle == style,
                                onClick = { onSetNavBarBackgroundStyle(style) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = SurfaceBackgroundStyle.entries.size,
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("nav_bar_bg_${style.name.lowercase()}"),
                                label = {
                                    Text(
                                        text = style.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                },
                            )
                        }
                    }
                }

                SelectorSettingCard(
                    title = "Content Layout Style",
                    subtitle = "Choose density across Home shelves, Search results, and Playlists.",
                ) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        ContentLayoutStyle.entries.forEachIndexed { index, style ->
                            SegmentedButton(
                                selected = settings.contentLayoutStyle == style,
                                onClick = { onSetContentLayoutStyle(style) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = ContentLayoutStyle.entries.size,
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("content_layout_${style.name.lowercase()}"),
                                label = {
                                    Text(
                                        text = style.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                },
                            )
                        }
                    }
                }

                SelectorSettingCard(
                    title = "Mini-Player style",
                    subtitle = "Choose how the persistent bottom Mini-Player is docked or styled.",
                ) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        MiniPlayerStyle.entries.forEachIndexed { index, style ->
                            SegmentedButton(
                                selected = settings.miniPlayerStyle == style,
                                onClick = { onSetMiniPlayerStyle(style) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = MiniPlayerStyle.entries.size,
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("mini_player_style_${style.name.lowercase()}"),
                                label = {
                                    Text(
                                        text = style.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                },
                            )
                        }
                    }
                }

                SelectorSettingCard(
                    title = "Mini-player background style",
                    subtitle = "Follow the active theme or force liquid glass on the mini-player.",
                ) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SurfaceBackgroundStyle.entries.forEachIndexed { index, style ->
                            SegmentedButton(
                                selected = settings.miniPlayerBackgroundStyle == style,
                                onClick = { onSetMiniPlayerBackgroundStyle(style) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = SurfaceBackgroundStyle.entries.size,
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("mini_player_bg_${style.name.lowercase()}"),
                                label = {
                                    Text(
                                        text = style.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                },
                            )
                        }
                    }
                }

                val isDocked = settings.miniPlayerStyle == MiniPlayerStyle.DOCKED
                IntSliderSettingCard(
                    title = "Mini-Player corner radius",
                    subtitle = if (isDocked) "Corner radius is locked to 0dp in Docked mode." else "Adjust curvature of the mini-player container.",
                    value = if (isDocked) 0 else settings.miniPlayerCornerRadiusDp,
                    valueRange = 0..32,
                    unitLabel = "dp",
                    enabled = !isDocked,
                    onValueChange = onSetMiniPlayerCornerRadiusDp,
                    testTag = "slider_mini_player_radius",
                )

                ThumbnailRadiusSettingCard(
                    title = "Customize thumbnail corner radius",
                    subtitle = "Adjust corner curvature for album covers throughout RazorTune.",
                    value = settings.thumbnailCornerRadius,
                    valueRange = 0..32,
                    onValueChange = onSetThumbnailCornerRadius,
                    testTag = "slider_thumbnail_corner_radius",
                )

                ToggleSettingCard(
                    title = "Show Like button on Mini-Player",
                    subtitle = "Add a quick Like/Unlike heart button directly on the Mini-Player.",
                    checked = settings.miniPlayerShowLike,
                    onCheckedChange = onSetMiniPlayerShowLike,
                    testTag = "switch_mini_player_like",
                )

                ToggleSettingCard(
                    title = "Show Previous button on Mini-Player",
                    subtitle = "Add a Previous track button beside Play/Pause and Next.",
                    checked = settings.miniPlayerShowPrevious,
                    onCheckedChange = onSetMiniPlayerShowPrevious,
                    testTag = "switch_mini_player_prev",
                )

                ToggleSettingCard(
                    title = "Swipe to skip on Mini-Player",
                    subtitle = "Swipe left/right on the Mini-Player to skip tracks.",
                    checked = settings.miniPlayerSwipeToSkip,
                    onCheckedChange = onSetMiniPlayerSwipeToSkip,
                    testTag = "switch_mini_player_swipe",
                )

                ToggleSettingCard(
                    title = "Liquid glass",
                    subtitle = "Floating glass panels for navigation and transport controls.",
                    checked = settings.liquidGlass,
                    onCheckedChange = onSetLiquidGlass,
                    testTag = "switch_liquid_glass",
                )

                SliderSettingCard(
                    title = "Glass intensity",
                    subtitle = "Higher is more transparent and refracted; lower is closer to solid.",
                    value = settings.glassIntensity,
                    enabled = settings.liquidGlass ||
                            settings.navBarBackgroundStyle == SurfaceBackgroundStyle.LIQUID_GLASS ||
                            settings.miniPlayerBackgroundStyle == SurfaceBackgroundStyle.LIQUID_GLASS,
                    onValueChange = onSetGlassIntensity,
                    testTag = "slider_glass_intensity",
                )
            }

            Spacer(modifier = Modifier.height(140.dp))
        }
    }
}

@Composable
private fun ToggleSettingCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    val shape = RoundedCornerShape(20.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = shape,
            )
            .clickable { onCheckedChange(!checked) }
            .testTag(testTag),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = shape,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
            )
        }
    }
}

@Composable
private fun SelectorSettingCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = shape,
            ),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = shape,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            content()
        }
    }
}

@Composable
private fun SliderSettingCard(
    title: String,
    subtitle: String,
    value: Float,
    enabled: Boolean,
    onValueChange: (Float) -> Unit,
    testTag: String,
) {
    val shape = RoundedCornerShape(20.dp)
    val percent = (value.coerceIn(0f, 1f) * 100f).roundToInt()
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.52f)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = shape,
            ),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = shape,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Slider(
                value = value.coerceIn(0f, 1f),
                onValueChange = onValueChange,
                enabled = enabled,
                modifier = Modifier.testTag(testTag),
            )
        }
    }
}

@Composable
private fun IntSliderSettingCard(
    title: String,
    subtitle: String,
    value: Int,
    valueRange: IntRange,
    unitLabel: String,
    enabled: Boolean,
    onValueChange: (Int) -> Unit,
    testTag: String,
) {
    val shape = RoundedCornerShape(20.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.52f)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = shape,
            ),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = shape,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "$value$unitLabel",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip,
                )
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Slider(
                value = value.toFloat(),
                onValueChange = { onValueChange(it.roundToInt()) },
                valueRange = valueRange.first.toFloat()..valueRange.last.toFloat(),
                enabled = enabled,
                modifier = Modifier.testTag(testTag),
            )
        }
    }
}

@Composable
private fun ThumbnailRadiusSettingCard(
    title: String,
    subtitle: String,
    value: Int,
    valueRange: IntRange,
    onValueChange: (Int) -> Unit,
    testTag: String,
) {
    IntSliderSettingCard(
        title = title,
        subtitle = subtitle,
        value = value,
        valueRange = valueRange,
        unitLabel = "dp",
        enabled = true,
        onValueChange = onValueChange,
        testTag = testTag,
    )
}