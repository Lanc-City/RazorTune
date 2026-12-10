package com.example.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.NavBarStyle
import com.example.model.SurfaceBackgroundStyle

data class BottomNavTabItem(
    val id: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val selected: Boolean,
    val testTag: String,
)

@Composable
fun RazorTuneBottomNavBar(
    navBarStyle: NavBarStyle,
    backgroundStyle: SurfaceBackgroundStyle = SurfaceBackgroundStyle.FOLLOW_THEME,
    glassIntensity: Float = 0.6f,
    pureBlack: Boolean = false,
    tabs: List<BottomNavTabItem>,
    onSelectTab: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val glassT = glassIntensity.coerceIn(0f, 1f)
    val useGlass = backgroundStyle == SurfaceBackgroundStyle.LIQUID_GLASS
    val solidPillSurface = if (pureBlack) Color(0xFF141414) else MaterialTheme.colorScheme.surfaceContainerHigh
    val glassBaseColor = if (pureBlack) Color(0xFF141414) else MaterialTheme.colorScheme.surfaceContainerHigh
    val fallbackBorderColor = if (pureBlack) {
        Color.White.copy(alpha = 0.12f)
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    when (navBarStyle) {
        NavBarStyle.FLOATING_GLASS -> {
            val navShape = RoundedCornerShape(26.dp)
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(start = 12.dp, end = 12.dp, top = 2.dp, bottom = 4.dp),
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(navShape)
                        .then(
                            if (useGlass) {
                                Modifier.liquidGlass(
                                    cornerRadius = 26.dp,
                                    glassIntensity = glassT,
                                    containerColor = glassBaseColor,
                                )
                            } else {
                                Modifier.border(width = 1.dp, color = fallbackBorderColor, shape = navShape)
                            },
                        ),
                    color = if (useGlass) Color.Transparent else solidPillSurface,
                    shape = navShape,
                    shadowElevation = if (useGlass) (8f + 10f * glassT).dp else 6.dp,
                ) {
                    NavigationBar(
                        containerColor = Color.Transparent,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets(0, 0, 0, 0),
                    ) {
                        tabs.forEach { tab ->
                            NavigationBarItem(
                                selected = tab.selected,
                                onClick = { onSelectTab(tab.id) },
                                icon = {
                                    Icon(
                                        imageVector = if (tab.selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(text = tab.label) },
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }
            }
        }

        NavBarStyle.ARCHIVE_PILL -> {
            val pillShape = RoundedCornerShape(50.dp)
            val elevation = if (useGlass) (8f + 8f * glassT).dp else 6.dp

            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = pillShape,
                    color = if (useGlass) Color.Transparent else solidPillSurface,
                    shadowElevation = elevation,
                    modifier = Modifier
                        .clip(pillShape)
                        .then(
                            if (useGlass) {
                                Modifier.liquidGlass(
                                    cornerRadius = 28.dp,
                                    glassIntensity = glassT,
                                    containerColor = glassBaseColor,
                                )
                            } else {
                                Modifier.border(width = 1.dp, color = fallbackBorderColor, shape = pillShape)
                            },
                        ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        tabs.forEach { tab ->
                            Surface(
                                shape = pillShape,
                                color = if (tab.selected) {
                                    MaterialTheme.colorScheme.secondaryContainer
                                } else {
                                    Color.Transparent
                                },
                                modifier = Modifier
                                    .animateContentSize()
                                    .heightIn(min = 44.dp)
                                    .clip(pillShape)
                                    .clickable { onSelectTab(tab.id) }
                                    .testTag(tab.testTag),
                            ) {
                                if (tab.selected) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = tab.selectedIcon,
                                            contentDescription = tab.label,
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            maxLines = 1,
                                        )
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier.size(44.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = tab.unselectedIcon,
                                            contentDescription = tab.label,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        NavBarStyle.COMPACT_PILL -> {
            val pillShape = RoundedCornerShape(50.dp)
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(start = 32.dp, end = 32.dp, top = 2.dp, bottom = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = pillShape,
                    color = if (useGlass) Color.Transparent else solidPillSurface,
                    shadowElevation = if (useGlass) (8f + 8f * glassT).dp else 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(pillShape)
                        .then(
                            if (useGlass) {
                                Modifier.liquidGlass(
                                    cornerRadius = 28.dp,
                                    glassIntensity = glassT,
                                    containerColor = glassBaseColor,
                                )
                            } else {
                                Modifier.border(width = 1.dp, color = fallbackBorderColor, shape = pillShape)
                            },
                        ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        tabs.forEach { tab ->
                            Surface(
                                shape = pillShape,
                                color = if (tab.selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    Color.Transparent
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(pillShape)
                                    .clickable { onSelectTab(tab.id) }
                                    .testTag(tab.testTag),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = if (tab.selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                        tint = if (tab.selected) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (tab.selected) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        NavBarStyle.DOCKED -> {
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .then(
                        if (useGlass) {
                            Modifier.liquidGlass(
                                cornerRadius = 0.dp,
                                glassIntensity = glassT,
                                containerColor = glassBaseColor,
                            )
                        } else {
                            Modifier.background(solidPillSurface)
                        },
                    ),
            ) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
                NavigationBar(
                    containerColor = Color.Transparent,
                    tonalElevation = 0.dp,
                ) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = tab.selected,
                            onClick = { onSelectTab(tab.id) },
                            icon = {
                                Icon(
                                    imageVector = if (tab.selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label,
                                )
                            },
                            label = { Text(text = tab.label) },
                            modifier = Modifier.testTag(tab.testTag),
                        )
                    }
                }
            }
        }

        NavBarStyle.MINIMAL_ICONS -> {
            val barShape = RoundedCornerShape(28.dp)
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(start = 28.dp, end = 28.dp, top = 2.dp, bottom = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = barShape,
                    color = if (useGlass) Color.Transparent else solidPillSurface,
                    shadowElevation = if (useGlass) (8f + 8f * glassT).dp else 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(barShape)
                        .then(
                            if (useGlass) {
                                Modifier.liquidGlass(
                                    cornerRadius = 28.dp,
                                    glassIntensity = glassT,
                                    containerColor = glassBaseColor,
                                )
                            } else {
                                Modifier.border(width = 1.dp, color = fallbackBorderColor, shape = barShape)
                            },
                        ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        tabs.forEach { tab ->
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .heightIn(min = 44.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { onSelectTab(tab.id) }
                                    .padding(horizontal = 20.dp, vertical = 6.dp)
                                    .testTag(tab.testTag),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (tab.selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label,
                                    tint = if (tab.selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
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