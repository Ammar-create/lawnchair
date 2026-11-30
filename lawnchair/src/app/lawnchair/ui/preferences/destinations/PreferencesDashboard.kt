/*
 * Copyright 2021, Lawnchair
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package app.lawnchair.ui.preferences.destinations

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.os.Process
import android.provider.Settings
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.getSystemService
import app.lawnchair.LawnchairApp
import app.lawnchair.LawnchairLauncher
import app.lawnchair.preferences.getAdapter
import app.lawnchair.preferences.preferenceManager
import app.lawnchair.preferences2.firstCached
import app.lawnchair.preferences2.preferenceManager2
import app.lawnchair.ui.expressive.ExpressiveCornerStyle
import app.lawnchair.ui.expressive.ExpressiveHapticEvent
import app.lawnchair.ui.expressive.ExpressiveThemePreset
import app.lawnchair.ui.expressive.LocalExpressiveHaptics
import app.lawnchair.ui.expressive.LocalThemeReveal
import app.lawnchair.ui.expressive.MaterialShapeCatalog
import app.lawnchair.ui.expressive.SmoothRoundedShape
import app.lawnchair.ui.expressive.pressScale
import app.lawnchair.ui.expressive.rememberExpressiveSettingsStore
import app.lawnchair.ui.preferences.components.ThemeChoice
import app.lawnchair.ui.preferences.components.layout.PreferenceTemplate
import app.lawnchair.ui.preferences.components.layout.ProvideDescriptionTextStyle
import app.lawnchair.ui.preferences.navigation.AppDrawer
import app.lawnchair.ui.preferences.navigation.BackupAndRestore
import app.lawnchair.ui.preferences.navigation.Dock
import app.lawnchair.ui.preferences.navigation.ExpressiveShapesStudio
import app.lawnchair.ui.preferences.navigation.ExpressiveThemeStudio
import app.lawnchair.ui.preferences.navigation.Folders
import app.lawnchair.ui.preferences.navigation.General
import app.lawnchair.ui.preferences.navigation.Gestures
import app.lawnchair.ui.preferences.navigation.HomeScreen
import app.lawnchair.ui.preferences.navigation.PreferenceRootRoute
import app.lawnchair.ui.preferences.navigation.Quickstep
import app.lawnchair.ui.preferences.navigation.Search
import app.lawnchair.ui.preferences.navigation.Smartspace
import app.lawnchair.ui.theme.isSelectedThemeDark
import app.lawnchair.util.isDefaultLauncher
import com.android.launcher3.BuildConfig
import com.android.launcher3.R
import com.android.launcher3.util.MSDLPlayerWrapper
import com.google.android.msdl.data.model.MSDLToken

private data class BentoTileSpec(
    val id: String,
    val title: String,
    val subtitle: String,
    val route: PreferenceRootRoute,
    val isSelected: Boolean,
    val iconVector: ImageVector? = null,
    @DrawableRes val iconRes: Int? = null,
)

@Composable
fun PreferencesDashboard(
    currentRoute: PreferenceRootRoute,
    onNavigate: (PreferenceRootRoute) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val prefs = preferenceManager()
    val prefs2 = preferenceManager2()
    val expressiveStore = rememberExpressiveSettingsStore()
    val expressiveSettings by expressiveStore.state.collectAsState()
    val haptics = LocalExpressiveHaptics.current
    val themeReveal = LocalThemeReveal.current
    val isDarkTheme = isSelectedThemeDark

    var isReorderMode by remember { mutableStateOf(false) }
    var themeButtonOrigin by remember { mutableStateOf(Offset.Unspecified) }

    val presetLabel = when (expressiveSettings.themePreset) {
        ExpressiveThemePreset.DYNAMIC_WALLPAPER -> "Dynamic"
        ExpressiveThemePreset.RELAY_EMBER -> "Relay Ember"
        ExpressiveThemePreset.PURE_BLACK -> "Pure Black"
    }
    val activeShapeName = remember(expressiveSettings.selectedIconShapeId) {
        MaterialShapeCatalog.byId(expressiveSettings.selectedIconShapeId)?.name ?: "Circle"
    }

    val tileShape = remember(expressiveSettings.cornerStyle, expressiveSettings.cornerScale) {
        val radius = (22f * expressiveSettings.cornerScale.coerceIn(0.5f, 1.5f)).dp
        when (expressiveSettings.cornerStyle) {
            ExpressiveCornerStyle.SQUIRCLE -> SmoothRoundedShape(radius)
            ExpressiveCornerStyle.ROUNDED -> RoundedCornerShape(radius)
            ExpressiveCornerStyle.CUT -> CutCornerShape(radius)
        }
    }

    val deckLayout = prefs2.deckLayout.getAdapter()
    val isSmartspaceEnabled = prefs2.enableSmartspace.firstCached()

    val baseTiles = buildList {
        add(
            BentoTileSpec(
                id = "theme_motion",
                title = "Theme & Motion",
                subtitle = "$presetLabel · Corners & haptics",
                route = ExpressiveThemeStudio,
                isSelected = currentRoute is ExpressiveThemeStudio,
                iconVector = Icons.Rounded.Palette,
            ),
        )
        add(
            BentoTileSpec(
                id = "icons_shapes",
                title = "Icons & Shapes",
                subtitle = "$activeShapeName · Packs & theming",
                route = ExpressiveShapesStudio,
                isSelected = currentRoute is ExpressiveShapesStudio,
                iconVector = Icons.Rounded.Category,
            ),
        )
        add(
            BentoTileSpec(
                id = "home_screen",
                title = stringResource(R.string.home_screen_label),
                subtitle = stringResource(R.string.home_screen_description),
                route = HomeScreen,
                isSelected = currentRoute is HomeScreen,
                iconRes = R.drawable.ic_home_screen,
            ),
        )
        add(
            BentoTileSpec(
                id = "smartspace",
                title = stringResource(id = R.string.smartspace_widget),
                subtitle = stringResource(R.string.smartspace_widget_description),
                route = Smartspace,
                isSelected = currentRoute is Smartspace,
                iconRes = if (isSmartspaceEnabled) R.drawable.ic_smartspace else R.drawable.ic_smartspace_off,
            ),
        )
        add(
            BentoTileSpec(
                id = "dock",
                title = stringResource(R.string.dock_label),
                subtitle = stringResource(R.string.dock_description),
                route = Dock,
                isSelected = currentRoute is Dock,
                iconRes = R.drawable.ic_dock,
            ),
        )
        if (!deckLayout.state.value) {
            add(
                BentoTileSpec(
                    id = "app_drawer",
                    title = stringResource(R.string.app_drawer_label),
                    subtitle = stringResource(R.string.app_drawer_description),
                    route = AppDrawer,
                    isSelected = currentRoute is AppDrawer,
                    iconRes = R.drawable.ic_apps,
                ),
            )
        }
        add(
            BentoTileSpec(
                id = "search",
                title = stringResource(R.string.search_bar_label),
                subtitle = stringResource(R.string.drawer_search_description),
                route = Search(),
                isSelected = currentRoute is Search,
                iconRes = R.drawable.ic_search,
            ),
        )
        add(
            BentoTileSpec(
                id = "folders",
                title = stringResource(R.string.folders_label),
                subtitle = stringResource(R.string.folders_description),
                route = Folders,
                isSelected = currentRoute is Folders,
                iconRes = R.drawable.ic_folder,
            ),
        )
        add(
            BentoTileSpec(
                id = "gestures",
                title = stringResource(id = R.string.gestures_label),
                subtitle = stringResource(R.string.gestures_description),
                route = Gestures,
                isSelected = currentRoute is Gestures,
                iconRes = R.drawable.ic_gestures,
            ),
        )
        if (LawnchairApp.isRecentsEnabled || BuildConfig.DEBUG) {
            add(
                BentoTileSpec(
                    id = "quickstep",
                    title = stringResource(id = R.string.quickstep_label),
                    subtitle = stringResource(id = R.string.quickstep_description),
                    route = Quickstep,
                    isSelected = currentRoute is Quickstep,
                    iconRes = R.drawable.ic_quickstep,
                ),
            )
        }
        add(
            BentoTileSpec(
                id = "general",
                title = stringResource(R.string.general_label),
                subtitle = stringResource(R.string.general_description),
                route = General,
                isSelected = currentRoute is General,
                iconRes = R.drawable.ic_general,
            ),
        )
        add(
            BentoTileSpec(
                id = "backup_restore",
                title = stringResource(R.string.backup_and_restore_label),
                subtitle = stringResource(R.string.backup_and_restore_description),
                route = BackupAndRestore,
                isSelected = currentRoute is BackupAndRestore,
                iconRes = R.drawable.backup_restore,
            ),
        )
    }

    val orderedTiles = remember(baseTiles, expressiveSettings.bentoOrder) {
        applyBentoOrder(baseTiles, expressiveSettings.bentoOrder)
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Clean, seamless top header row (no pinned bar, no 3-dot overflow, no promo banners)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(id = R.string.settings),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (isDarkTheme) "Dark · $presetLabel" else "Light · $presetLabel",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isReorderMode && expressiveSettings.bentoOrder.isNotEmpty()) {
                        HeaderIconPill(
                            icon = Icons.Rounded.RestartAlt,
                            contentDescription = "Reset order",
                            active = false,
                            isDark = isDarkTheme,
                            onClick = {
                                haptics.perform(ExpressiveHapticEvent.LIGHT)
                                expressiveStore.resetBentoOrder()
                            },
                        )
                    }

                    HeaderIconPill(
                        icon = if (isReorderMode) Icons.Rounded.Done else Icons.Rounded.SwapVert,
                        contentDescription = if (isReorderMode) "Done reordering" else "Reorder hub",
                        active = isReorderMode,
                        isDark = isDarkTheme,
                        onClick = {
                            haptics.perform(ExpressiveHapticEvent.SELECTION)
                            isReorderMode = !isReorderMode
                        },
                    )

                    HeaderIconPill(
                        icon = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = if (isDarkTheme) "Switch to light mode" else "Switch to dark mode",
                        active = false,
                        isDark = isDarkTheme,
                        onClick = {
                            haptics.perform(ExpressiveHapticEvent.MEDIUM)
                            val targetChoice = if (isDarkTheme) ThemeChoice.LIGHT else ThemeChoice.DARK
                            themeReveal.trigger(origin = themeButtonOrigin) {
                                prefs.launcherTheme.set(targetChoice)
                            }
                        },
                        modifier = Modifier.onGloballyPositioned { coords ->
                            if (coords.isAttached) {
                                val pos = coords.positionInRoot()
                                themeButtonOrigin = Offset(
                                    x = pos.x + coords.size.width / 2f,
                                    y = pos.y + coords.size.height / 2f,
                                )
                            }
                        },
                    )
                }
            }

            if (!context.isDefaultLauncher()) {
                PreferencesSetDefaultLauncherWarning()
            }

            // Unified 2-column Bento grid: ONE calm tonal surface + ONE disciplined accent color
            val rows = orderedTiles.chunked(2)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                rows.forEachIndexed { rowIndex, rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        rowItems.forEachIndexed { colIndex, tile ->
                            val flatIndex = rowIndex * 2 + colIndex
                            UnifiedBentoTile(
                                tile = tile,
                                shape = tileShape,
                                isDark = isDarkTheme,
                                isReorderMode = isReorderMode,
                                canMoveUp = flatIndex > 0,
                                canMoveDown = flatIndex < orderedTiles.lastIndex,
                                onClick = {
                                    haptics.perform(ExpressiveHapticEvent.SELECTION)
                                    onNavigate(tile.route)
                                },
                                onMoveUp = {
                                    if (flatIndex > 0) {
                                        haptics.perform(ExpressiveHapticEvent.DRAG_SNAP)
                                        val updated = orderedTiles.map { it.id }.toMutableList()
                                        val moved = updated.removeAt(flatIndex)
                                        updated.add(flatIndex - 1, moved)
                                        expressiveStore.setBentoOrder(updated)
                                    }
                                },
                                onMoveDown = {
                                    if (flatIndex < orderedTiles.lastIndex) {
                                        haptics.perform(ExpressiveHapticEvent.DRAG_SNAP)
                                        val updated = orderedTiles.map { it.id }.toMutableList()
                                        val moved = updated.removeAt(flatIndex)
                                        updated.add(flatIndex + 1, moved)
                                        expressiveStore.setBentoOrder(updated)
                                    }
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun HeaderIconPill(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val containerColor = if (active) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val contentColor = if (active) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val borderColor = if (active) {
        MaterialTheme.colorScheme.primary
    } else if (isDark) {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .size(40.dp)
            .pressScale(interactionSource)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun UnifiedBentoTile(
    tile: BentoTileSpec,
    shape: Shape,
    isDark: Boolean,
    isReorderMode: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onClick: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val colorScheme = MaterialTheme.colorScheme
    val cardContainer = colorScheme.surfaceContainerLow
    val cardBorder = if (tile.isSelected) {
        BorderStroke(1.5.dp, colorScheme.primary)
    } else if (isDark) {
        BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.22f))
    } else {
        BorderStroke(1.dp, colorScheme.outlineVariant)
    }
    val badgeBg = if (tile.isSelected) {
        colorScheme.primary
    } else {
        colorScheme.primary.copy(alpha = if (isDark) 0.16f else 0.10f)
    }
    val badgeTint = if (tile.isSelected) {
        colorScheme.onPrimary
    } else {
        colorScheme.primary
    }

    Surface(
        shape = shape,
        color = cardContainer,
        contentColor = colorScheme.onSurface,
        border = cardBorder,
        modifier = modifier
            .heightIn(min = 116.dp)
            .pressScale(interactionSource)
            .clip(shape)
            .clickable(
                enabled = !isReorderMode,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(badgeBg),
                ) {
                    if (tile.iconVector != null) {
                        Icon(
                            imageVector = tile.iconVector,
                            contentDescription = null,
                            tint = badgeTint,
                            modifier = Modifier.size(20.dp),
                        )
                    } else if (tile.iconRes != null) {
                        Icon(
                            painter = painterResource(id = tile.iconRes),
                            contentDescription = null,
                            tint = badgeTint,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                if (isReorderMode) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        ReorderMiniButton(
                            icon = Icons.Rounded.KeyboardArrowUp,
                            contentDescription = "Move up",
                            enabled = canMoveUp,
                            onClick = onMoveUp,
                        )
                        ReorderMiniButton(
                            icon = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Move down",
                            enabled = canMoveDown,
                            onClick = onMoveDown,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = tile.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = tile.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ReorderMiniButton(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val bg = MaterialTheme.colorScheme.surfaceContainerHigh
    val tint = if (enabled) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable(enabled = enabled, onClick = onClick),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(18.dp),
        )
    }
}

private fun applyBentoOrder(
    tiles: List<BentoTileSpec>,
    savedOrder: List<String>,
): List<BentoTileSpec> {
    if (savedOrder.isEmpty()) return tiles
    val byId = tiles.associateBy { it.id }
    val result = mutableListOf<BentoTileSpec>()
    val seen = mutableSetOf<String>()
    for (id in savedOrder) {
        val tile = byId[id]
        if (tile != null && seen.add(id)) {
            result.add(tile)
        }
    }
    for (tile in tiles) {
        if (seen.add(tile.id)) {
            result.add(tile)
        }
    }
    return result
}

@Composable
fun PreferencesSetDefaultLauncherWarning(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val mMSDLPlayerWrapper = MSDLPlayerWrapper.INSTANCE.get(context)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        PreferenceTemplate(
            modifier = Modifier,
            onClick = {
                mMSDLPlayerWrapper.playToken(MSDLToken.TAP_MEDIUM_EMPHASIS)
                Intent(Settings.ACTION_HOME_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    .let { context.startActivity(it) }
                (context as? Activity)?.finish()
            },
            title = {
                ProvideDescriptionTextStyle {
                    Text(
                        text = stringResource(id = R.string.set_default_launcher_tip),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            startWidget = {
                Icon(
                    imageVector = Icons.Rounded.TipsAndUpdates,
                    tint = MaterialTheme.colorScheme.primary,
                    contentDescription = null,
                )
            },
        )
    }
}

fun openAppInfo(context: Context) {
    val launcherApps = context.getSystemService<LauncherApps>()
    val componentName = ComponentName(context, LawnchairLauncher::class.java)
    launcherApps?.startAppDetailsActivity(componentName, Process.myUserHandle(), null, null)
}
