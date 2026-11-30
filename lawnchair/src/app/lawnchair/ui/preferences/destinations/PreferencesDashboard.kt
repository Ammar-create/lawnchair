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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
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
import app.lawnchair.preferences.observeAsState
import app.lawnchair.preferences.preferenceManager
import app.lawnchair.preferences2.firstCached
import app.lawnchair.preferences2.preferenceManager2
import app.lawnchair.ui.OverflowMenuGrouped
import app.lawnchair.ui.expressive.ExpressiveHapticEvent
import app.lawnchair.ui.expressive.ExpressiveShapes
import app.lawnchair.ui.expressive.ExpressiveThemePreset
import app.lawnchair.ui.expressive.LocalExpressiveHaptics
import app.lawnchair.ui.expressive.LocalThemeReveal
import app.lawnchair.ui.expressive.MaterialShapeCatalog
import app.lawnchair.ui.expressive.SmoothRoundedShape
import app.lawnchair.ui.expressive.pressScale
import app.lawnchair.ui.expressive.rememberExpressiveSettingsStore
import app.lawnchair.ui.expressive.trackRevealOrigin
import app.lawnchair.ui.preferences.components.AnnouncementPreference
import app.lawnchair.ui.preferences.components.ThemeChoice
import app.lawnchair.ui.preferences.components.WallpaperPreview
import app.lawnchair.ui.preferences.components.WithWallpaper
import app.lawnchair.ui.preferences.components.controls.PreferenceCategory
import app.lawnchair.ui.preferences.components.controls.WarningPreference
import app.lawnchair.ui.preferences.components.layout.ClickableIcon
import app.lawnchair.ui.preferences.components.layout.ExpandAndShrink
import app.lawnchair.ui.preferences.components.layout.PreferenceGroup
import app.lawnchair.ui.preferences.components.layout.PreferenceLayout
import app.lawnchair.ui.preferences.components.layout.PreferenceTemplate
import app.lawnchair.ui.preferences.components.layout.ProvideDescriptionTextStyle
import app.lawnchair.ui.preferences.data.liveinfo.SyncLiveInformation
import app.lawnchair.ui.preferences.navigation.About
import app.lawnchair.ui.preferences.navigation.AppDrawer
import app.lawnchair.ui.preferences.navigation.BackupAndRestore
import app.lawnchair.ui.preferences.navigation.DebugMenu
import app.lawnchair.ui.preferences.navigation.Dock
import app.lawnchair.ui.preferences.navigation.ExperimentalFeatures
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
import app.lawnchair.ui.util.addIf
import app.lawnchair.util.isDefaultLauncher
import app.lawnchair.util.restartLauncher
import com.android.launcher3.BuildConfig
import com.android.launcher3.R
import com.android.launcher3.util.MSDLPlayerWrapper
import com.google.android.msdl.data.model.MSDLToken

private data class BentoTileSpec(
    val id: String,
    val route: PreferenceRootRoute,
    val isSelected: Boolean,
    val title: String,
    val subtitle: String,
    val iconVector: ImageVector? = null,
    @DrawableRes val iconRes: Int? = null,
    val containerColor: Color,
    val contentColor: Color,
    val iconContainerColor: Color,
    val iconTint: Color,
    val iconBadgeShape: Shape = SmoothRoundedShape(14.dp),
)

@Composable
fun PreferencesDashboard(
    currentRoute: PreferenceRootRoute,
    onNavigate: (PreferenceRootRoute) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    SyncLiveInformation()
    val prefs = preferenceManager()
    val prefs2 = preferenceManager2()
    val expressiveStore = rememberExpressiveSettingsStore()
    val expressiveSettings by expressiveStore.state.collectAsState()
    val haptics = LocalExpressiveHaptics.current
    val themeReveal = LocalThemeReveal.current
    val isDarkTheme = isSelectedThemeDark

    val aboutDescrption = if (prefs.hideVersionInfo.get()) {
        prefs.pseudonymVersion.get()
    } else {
        "${context.getString(R.string.derived_app_name)} ${BuildConfig.MAJOR_VERSION}"
    }

    val presetLabel = when (expressiveSettings.themePreset) {
        ExpressiveThemePreset.DYNAMIC_WALLPAPER -> "Dynamic"
        ExpressiveThemePreset.RELAY_EMBER -> "Relay Ember"
        ExpressiveThemePreset.PURE_BLACK -> "Pure Black"
    }
    val activeShapeName = remember(expressiveSettings.selectedIconShapeId) {
        MaterialShapeCatalog.byId(expressiveSettings.selectedIconShapeId)?.name ?: "Circle"
    }
    val activeIconShape = remember(expressiveSettings.selectedIconShapeId) {
        MaterialShapeCatalog.shapeOf(expressiveSettings.selectedIconShapeId)
    }

    var isReorderMode by remember { mutableStateOf(false) }

    PreferenceLayout(
        label = stringResource(id = R.string.settings),
        modifier = modifier,
        verticalArrangement = Arrangement.Top,
        backArrowVisible = false,
        actions = { PreferencesOverflowMenu(currentRoute = currentRoute, onNavigate = onNavigate) },
    ) {
        AnnouncementPreference()

        if (BuildConfig.APPLICATION_ID.contains("nightly") || BuildConfig.DEBUG) {
            PreferencesDebugWarning()
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (!context.isDefaultLauncher()) {
            PreferencesSetDefaultLauncherWarning()
            Spacer(modifier = Modifier.height(8.dp))
        }

        val deckLayout = prefs2.deckLayout.getAdapter()
        val isSmartspaceEnabled = prefs2.enableSmartspace.firstCached()

        if (expressiveSettings.useBentoDashboard) {
            WithWallpaper(displayWallpaperButton = false) { wallpaper ->
                ExpressiveHeroBanner(
                    wallpaper = wallpaper,
                    subtitle = aboutDescrption,
                    presetLabel = presetLabel,
                    shapeName = activeShapeName,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = {
                        haptics.perform(
                            if (isDarkTheme) ExpressiveHapticEvent.TOGGLE_OFF else ExpressiveHapticEvent.TOGGLE_ON,
                        )
                        themeReveal.trigger {
                            prefs.launcherTheme.set(
                                if (isDarkTheme) ThemeChoice.LIGHT else ThemeChoice.DARK,
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            BentoReorderControlsRow(
                isReorderMode = isReorderMode,
                onToggleReorderMode = {
                    haptics.perform(ExpressiveHapticEvent.SELECTION)
                    isReorderMode = !isReorderMode
                },
                onResetOrder = {
                    haptics.perform(ExpressiveHapticEvent.MEDIUM)
                    expressiveStore.resetBentoOrder()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            )

            Spacer(modifier = Modifier.height(10.dp))

            val colorScheme = MaterialTheme.colorScheme
            val visibleTiles = buildList {
                add(
                    BentoTileSpec(
                        id = "expressive_theme",
                        route = ExpressiveThemeStudio,
                        isSelected = currentRoute is ExpressiveThemeStudio,
                        title = "Theme & Material",
                        subtitle = presetLabel,
                        iconVector = Icons.Rounded.Palette,
                        containerColor = colorScheme.primaryContainer,
                        contentColor = colorScheme.onPrimaryContainer,
                        iconContainerColor = colorScheme.primary.copy(alpha = 0.16f),
                        iconTint = colorScheme.onPrimaryContainer,
                    ),
                )
                add(
                    BentoTileSpec(
                        id = "expressive_shapes",
                        route = ExpressiveShapesStudio,
                        isSelected = currentRoute is ExpressiveShapesStudio,
                        title = "Shapes & Surfaces",
                        subtitle = activeShapeName,
                        iconVector = Icons.Rounded.Category,
                        containerColor = colorScheme.tertiaryContainer,
                        contentColor = colorScheme.onTertiaryContainer,
                        iconContainerColor = colorScheme.tertiary.copy(alpha = 0.18f),
                        iconTint = colorScheme.onTertiaryContainer,
                        iconBadgeShape = activeIconShape,
                    ),
                )
                add(
                    BentoTileSpec(
                        id = "general",
                        route = General,
                        isSelected = currentRoute is General,
                        title = stringResource(R.string.general_label),
                        subtitle = stringResource(R.string.general_description),
                        iconRes = R.drawable.ic_general,
                        containerColor = colorScheme.secondaryContainer,
                        contentColor = colorScheme.onSecondaryContainer,
                        iconContainerColor = colorScheme.secondary.copy(alpha = 0.16f),
                        iconTint = colorScheme.onSecondaryContainer,
                    ),
                )
                add(
                    BentoTileSpec(
                        id = "home_screen",
                        route = HomeScreen,
                        isSelected = currentRoute is HomeScreen,
                        title = stringResource(R.string.home_screen_label),
                        subtitle = stringResource(R.string.home_screen_description),
                        iconRes = R.drawable.ic_home_screen,
                        containerColor = colorScheme.surfaceContainerHigh,
                        contentColor = colorScheme.onSurface,
                        iconContainerColor = colorScheme.primaryContainer,
                        iconTint = colorScheme.onPrimaryContainer,
                    ),
                )
                add(
                    BentoTileSpec(
                        id = "smartspace",
                        route = Smartspace,
                        isSelected = currentRoute is Smartspace,
                        title = stringResource(id = R.string.smartspace_widget),
                        subtitle = stringResource(R.string.smartspace_widget_description),
                        iconRes = if (isSmartspaceEnabled) R.drawable.ic_smartspace else R.drawable.ic_smartspace_off,
                        containerColor = colorScheme.surfaceContainerHigh,
                        contentColor = colorScheme.onSurface,
                        iconContainerColor = colorScheme.secondaryContainer,
                        iconTint = colorScheme.onSecondaryContainer,
                    ),
                )
                add(
                    BentoTileSpec(
                        id = "dock",
                        route = Dock,
                        isSelected = currentRoute is Dock,
                        title = stringResource(R.string.dock_label),
                        subtitle = stringResource(R.string.dock_description),
                        iconRes = R.drawable.ic_dock,
                        containerColor = colorScheme.surfaceContainerHigh,
                        contentColor = colorScheme.onSurface,
                        iconContainerColor = colorScheme.tertiaryContainer,
                        iconTint = colorScheme.onTertiaryContainer,
                    ),
                )
                if (!deckLayout.state.value) {
                    add(
                        BentoTileSpec(
                            id = "app_drawer",
                            route = AppDrawer,
                            isSelected = currentRoute is AppDrawer,
                            title = stringResource(R.string.app_drawer_label),
                            subtitle = stringResource(R.string.app_drawer_description),
                            iconRes = R.drawable.ic_apps,
                            containerColor = colorScheme.surfaceContainerHigh,
                            contentColor = colorScheme.onSurface,
                            iconContainerColor = colorScheme.primaryContainer,
                            iconTint = colorScheme.onPrimaryContainer,
                        ),
                    )
                }
                add(
                    BentoTileSpec(
                        id = "search",
                        route = Search(),
                        isSelected = currentRoute is Search,
                        title = stringResource(R.string.search_bar_label),
                        subtitle = stringResource(R.string.drawer_search_description),
                        iconRes = R.drawable.ic_search,
                        containerColor = colorScheme.surfaceContainerHigh,
                        contentColor = colorScheme.onSurface,
                        iconContainerColor = colorScheme.secondaryContainer,
                        iconTint = colorScheme.onSecondaryContainer,
                    ),
                )
                add(
                    BentoTileSpec(
                        id = "folders",
                        route = Folders,
                        isSelected = currentRoute is Folders,
                        title = stringResource(R.string.folders_label),
                        subtitle = stringResource(R.string.folders_description),
                        iconRes = R.drawable.ic_folder,
                        containerColor = colorScheme.surfaceContainerHigh,
                        contentColor = colorScheme.onSurface,
                        iconContainerColor = colorScheme.tertiaryContainer,
                        iconTint = colorScheme.onTertiaryContainer,
                    ),
                )
                add(
                    BentoTileSpec(
                        id = "gestures",
                        route = Gestures,
                        isSelected = currentRoute is Gestures,
                        title = stringResource(id = R.string.gestures_label),
                        subtitle = stringResource(R.string.gestures_description),
                        iconRes = R.drawable.ic_gestures,
                        containerColor = colorScheme.surfaceContainerHigh,
                        contentColor = colorScheme.onSurface,
                        iconContainerColor = colorScheme.primaryContainer,
                        iconTint = colorScheme.onPrimaryContainer,
                    ),
                )
                if (LawnchairApp.isRecentsEnabled || BuildConfig.DEBUG) {
                    add(
                        BentoTileSpec(
                            id = "quickstep",
                            route = Quickstep,
                            isSelected = currentRoute is Quickstep,
                            title = stringResource(id = R.string.quickstep_label),
                            subtitle = stringResource(id = R.string.quickstep_description),
                            iconRes = R.drawable.ic_quickstep,
                            containerColor = colorScheme.surfaceContainerHigh,
                            contentColor = colorScheme.onSurface,
                            iconContainerColor = colorScheme.secondaryContainer,
                            iconTint = colorScheme.onSecondaryContainer,
                        ),
                    )
                }
                add(
                    BentoTileSpec(
                        id = "backup_restore",
                        route = BackupAndRestore,
                        isSelected = currentRoute is BackupAndRestore,
                        title = stringResource(R.string.backup_and_restore_label),
                        subtitle = stringResource(R.string.backup_and_restore_description),
                        iconRes = R.drawable.backup_restore,
                        containerColor = colorScheme.surfaceContainer,
                        contentColor = colorScheme.onSurface,
                        iconContainerColor = colorScheme.surfaceContainerHighest,
                        iconTint = colorScheme.onSurfaceVariant,
                    ),
                )
                add(
                    BentoTileSpec(
                        id = "about",
                        route = About,
                        isSelected = currentRoute is About,
                        title = stringResource(R.string.about_label),
                        subtitle = aboutDescrption,
                        iconRes = R.drawable.ic_about,
                        containerColor = colorScheme.surfaceContainer,
                        contentColor = colorScheme.onSurface,
                        iconContainerColor = colorScheme.surfaceContainerHighest,
                        iconTint = colorScheme.onSurfaceVariant,
                    ),
                )
            }

            val orderedTiles = remember(visibleTiles, expressiveSettings.bentoOrder) {
                if (expressiveSettings.bentoOrder.isEmpty()) {
                    visibleTiles
                } else {
                    val tilesById = visibleTiles.associateBy { it.id }
                    val ordered = expressiveSettings.bentoOrder.mapNotNull { tilesById[it] }
                    val orderedIds = ordered.mapTo(mutableSetOf()) { it.id }
                    val remaining = visibleTiles.filter { it.id !in orderedIds }
                    ordered + remaining
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val rows = orderedTiles.chunked(2)
                rows.forEachIndexed { rowIndex, rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        rowItems.forEachIndexed { colIndex, tile ->
                            val flatIndex = rowIndex * 2 + colIndex
                            ExpressiveBentoTile(
                                tile = tile,
                                isReorderMode = isReorderMode,
                                canMoveUp = flatIndex > 0,
                                canMoveDown = flatIndex < orderedTiles.lastIndex,
                                onClick = {
                                    haptics.perform(ExpressiveHapticEvent.SELECTION)
                                    onNavigate(tile.route)
                                },
                                onMoveUp = {
                                    if (flatIndex > 0) {
                                        val mutableIds = orderedTiles.map { it.id }.toMutableList()
                                        val swapped = mutableIds[flatIndex - 1]
                                        mutableIds[flatIndex - 1] = mutableIds[flatIndex]
                                        mutableIds[flatIndex] = swapped
                                        haptics.perform(ExpressiveHapticEvent.DRAG_SNAP)
                                        expressiveStore.setBentoOrder(mutableIds)
                                    }
                                },
                                onMoveDown = {
                                    if (flatIndex < orderedTiles.lastIndex) {
                                        val mutableIds = orderedTiles.map { it.id }.toMutableList()
                                        val swapped = mutableIds[flatIndex + 1]
                                        mutableIds[flatIndex + 1] = mutableIds[flatIndex]
                                        mutableIds[flatIndex] = swapped
                                        haptics.perform(ExpressiveHapticEvent.DRAG_SNAP)
                                        expressiveStore.setBentoOrder(mutableIds)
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

            Spacer(modifier = Modifier.height(16.dp))
        } else {
            PreferenceGroup {
                ExpressiveClassicCategory(
                    label = "Theme & Material",
                    description = presetLabel,
                    iconVector = Icons.Rounded.Palette,
                    onNavigate = { onNavigate(ExpressiveThemeStudio) },
                    isSelected = currentRoute is ExpressiveThemeStudio,
                )

                ExpressiveClassicCategory(
                    label = "Shapes & Surfaces",
                    description = activeShapeName,
                    iconVector = Icons.Rounded.Category,
                    onNavigate = { onNavigate(ExpressiveShapesStudio) },
                    isSelected = currentRoute is ExpressiveShapesStudio,
                )

                PreferenceCategory(
                    label = stringResource(R.string.general_label),
                    description = stringResource(R.string.general_description),
                    iconResource = R.drawable.ic_general,
                    onNavigate = { onNavigate(General) },
                    isSelected = currentRoute is General,
                )

                PreferenceCategory(
                    label = stringResource(R.string.home_screen_label),
                    description = stringResource(R.string.home_screen_description),
                    iconResource = R.drawable.ic_home_screen,
                    onNavigate = { onNavigate(HomeScreen) },
                    isSelected = currentRoute is HomeScreen,
                )

                PreferenceCategory(
                    label = stringResource(id = R.string.smartspace_widget),
                    description = stringResource(R.string.smartspace_widget_description),
                    iconResource = if (isSmartspaceEnabled) R.drawable.ic_smartspace else R.drawable.ic_smartspace_off,
                    onNavigate = { onNavigate(Smartspace) },
                    isSelected = currentRoute is Smartspace,
                )

                PreferenceCategory(
                    label = stringResource(R.string.dock_label),
                    description = stringResource(R.string.dock_description),
                    iconResource = R.drawable.ic_dock,
                    onNavigate = { onNavigate(Dock) },
                    isSelected = currentRoute is Dock,
                )

                ExpandAndShrink(
                    visible = !deckLayout.state.value,
                ) {
                    PreferenceCategory(
                        label = stringResource(R.string.app_drawer_label),
                        description = stringResource(R.string.app_drawer_description),
                        iconResource = R.drawable.ic_apps,
                        onNavigate = { onNavigate(AppDrawer) },
                        isSelected = currentRoute is AppDrawer,
                    )
                }

                PreferenceCategory(
                    label = stringResource(R.string.search_bar_label),
                    description = stringResource(R.string.drawer_search_description),
                    iconResource = R.drawable.ic_search,
                    onNavigate = { onNavigate(Search()) },
                    isSelected = currentRoute is Search,
                )

                PreferenceCategory(
                    label = stringResource(R.string.folders_label),
                    description = stringResource(R.string.folders_description),
                    iconResource = R.drawable.ic_folder,
                    onNavigate = { onNavigate(Folders) },
                    isSelected = currentRoute is Folders,
                )

                PreferenceCategory(
                    label = stringResource(id = R.string.gestures_label),
                    description = stringResource(R.string.gestures_description),
                    iconResource = R.drawable.ic_gestures,
                    onNavigate = { onNavigate(Gestures) },
                    isSelected = currentRoute is Gestures,
                )

                ExpandAndShrink(
                    visible = LawnchairApp.isRecentsEnabled || BuildConfig.DEBUG,
                ) {
                    PreferenceCategory(
                        label = stringResource(id = R.string.quickstep_label),
                        description = stringResource(id = R.string.quickstep_description),
                        iconResource = R.drawable.ic_quickstep,
                        onNavigate = { onNavigate(Quickstep) },
                        isSelected = currentRoute is Quickstep,
                    )
                }

                PreferenceCategory(
                    label = stringResource(R.string.backup_and_restore_label),
                    description = stringResource(R.string.backup_and_restore_description),
                    iconResource = R.drawable.backup_restore,
                    onNavigate = { onNavigate(BackupAndRestore) },
                    isSelected = currentRoute is BackupAndRestore,
                )

                PreferenceCategory(
                    label = stringResource(R.string.about_label),
                    description = aboutDescrption,
                    iconResource = R.drawable.ic_about,
                    onNavigate = { onNavigate(About) },
                    isSelected = currentRoute is About,
                )
            }
        }
    }
}

@Composable
private fun ExpressiveHeroBanner(
    wallpaper: android.graphics.drawable.Drawable?,
    subtitle: String,
    presetLabel: String,
    shapeName: String,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val themeReveal = LocalThemeReveal.current
    val toggleInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .height(176.dp)
            .clip(ExpressiveShapes.Hero)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.tertiaryContainer,
                    ),
                ),
            ),
    ) {
        WallpaperPreview(
            wallpaper = wallpaper,
            modifier = Modifier.fillMaxSize(),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.22f),
                            Color.Black.copy(alpha = 0.70f),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = ExpressiveShapes.Pill,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                ) {
                    Text(
                        text = "$presetLabel · $shapeName",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
                    modifier = Modifier
                        .size(44.dp)
                        .trackRevealOrigin(themeReveal)
                        .pressScale(toggleInteraction)
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = toggleInteraction,
                            indication = null,
                            onClick = onToggleTheme,
                        ),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = if (isDarkTheme) "Switch to light theme" else "Switch to dark theme",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Lawnchair Expressive",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun BentoReorderControlsRow(
    isReorderMode: Boolean,
    onToggleReorderMode: () -> Unit,
    onResetOrder: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val toggleInteraction = remember { MutableInteractionSource() }
    val resetInteraction = remember { MutableInteractionSource() }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = if (isReorderMode) "Reorder tiles" else "Expressive Hub",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )

        if (isReorderMode) {
            Surface(
                shape = ExpressiveShapes.Pill,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier
                    .pressScale(resetInteraction)
                    .clip(ExpressiveShapes.Pill)
                    .clickable(
                        interactionSource = resetInteraction,
                        indication = null,
                        onClick = onResetOrder,
                    ),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Reset Order",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Surface(
            shape = ExpressiveShapes.Pill,
            color = if (isReorderMode) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            },
            modifier = Modifier
                .pressScale(toggleInteraction)
                .clip(ExpressiveShapes.Pill)
                .clickable(
                    interactionSource = toggleInteraction,
                    indication = null,
                    onClick = onToggleReorderMode,
                ),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = if (isReorderMode) Icons.Rounded.Done else Icons.Rounded.SwapVert,
                    contentDescription = null,
                    tint = if (isReorderMode) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = if (isReorderMode) "Done" else "Reorder Hub",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = if (isReorderMode) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}

@Composable
private fun ExpressiveBentoTile(
    tile: BentoTileSpec,
    isReorderMode: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onClick: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardShape = remember { SmoothRoundedShape(26.dp) }
    val interactionSource = remember { MutableInteractionSource() }
    val selectedBorderColor = MaterialTheme.colorScheme.primary

    Surface(
        shape = cardShape,
        color = tile.containerColor,
        contentColor = tile.contentColor,
        modifier = modifier
            .heightIn(min = 124.dp)
            .pressScale(interactionSource)
            .addIf(tile.isSelected) {
                Modifier.border(
                    width = 2.dp,
                    color = selectedBorderColor,
                    shape = cardShape,
                )
            }
            .clip(cardShape)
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
                .padding(16.dp),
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
                        .size(40.dp)
                        .clip(tile.iconBadgeShape)
                        .background(tile.iconContainerColor),
                ) {
                    if (tile.iconVector != null) {
                        Icon(
                            imageVector = tile.iconVector,
                            contentDescription = null,
                            tint = tile.iconTint,
                            modifier = Modifier.size(22.dp),
                        )
                    } else if (tile.iconRes != null) {
                        Icon(
                            painter = painterResource(id = tile.iconRes),
                            contentDescription = null,
                            tint = tile.iconTint,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                if (isReorderMode) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        BentoReorderArrowButton(
                            icon = Icons.Rounded.KeyboardArrowUp,
                            contentDescription = "Move up",
                            enabled = canMoveUp,
                            onClick = onMoveUp,
                        )
                        BentoReorderArrowButton(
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
                    color = tile.contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = tile.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = tile.contentColor.copy(alpha = 0.78f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun BentoReorderArrowButton(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = if (enabled) 0.9f else 0.4f),
        modifier = Modifier
            .size(30.dp)
            .pressScale(interactionSource)
            .clip(CircleShape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else 0.35f),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun ExpressiveClassicCategory(
    label: String,
    description: String,
    iconVector: ImageVector,
    onNavigate: () -> Unit,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalExpressiveHaptics.current
    PreferenceTemplate(
        title = {
            Text(
                text = label,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            )
        },
        modifier = modifier.background(
            if (isSelected) MaterialTheme.colorScheme.surfaceColorAtElevation(4.dp) else Color.Transparent,
        ),
        description = { Text(text = description) },
        startWidget = {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(32.dp),
            ) {
                Icon(
                    imageVector = iconVector,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        onClick = {
            haptics.perform(ExpressiveHapticEvent.SELECTION)
            onNavigate()
        },
    )
}

@Composable
fun RowScope.PreferencesOverflowMenu(
    currentRoute: PreferenceRootRoute,
    onNavigate: (PreferenceRootRoute) -> Unit,
    modifier: Modifier = Modifier,
) {
    val enableDebug by preferenceManager().enableDebugMenu.observeAsState()
    val expressiveStore = rememberExpressiveSettingsStore()
    val expressiveSettings by expressiveStore.state.collectAsState()
    val haptics = LocalExpressiveHaptics.current
    val highlightColor = MaterialTheme.colorScheme.surfaceColorAtElevation(4.dp)
    val highlightShape = MaterialTheme.shapes.large

    if (enableDebug) {
        ClickableIcon(
            imageVector = Icons.Rounded.Build,
            onClick = { onNavigate(DebugMenu) },
            modifier = Modifier.addIf(currentRoute == DebugMenu) {
                Modifier
                    .clip(highlightShape)
                    .background(highlightColor)
            },
        )
    }
    val context = LocalContext.current

    OverflowMenuGrouped(
        modifier = modifier.addIf(
            listOf(ExperimentalFeatures).any {
                currentRoute == it
            },
        ) {
            Modifier
                .clip(highlightShape)
                .background(highlightColor)
        },
    ) {
        DropdownMenuGroup(
            shapes = MenuDefaults.groupShape(0, 1),
        ) {
            DropdownMenuItem(
                leadingIcon = {
                    Icon(
                        imageVector = if (expressiveSettings.useBentoDashboard) {
                            Icons.Rounded.ViewAgenda
                        } else {
                            Icons.Rounded.GridView
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                onClick = {
                    haptics.perform(ExpressiveHapticEvent.SELECTION)
                    expressiveStore.setUseBentoDashboard(!expressiveSettings.useBentoDashboard)
                    hideMenu()
                },
                text = {
                    Text(
                        text = if (expressiveSettings.useBentoDashboard) {
                            "Classic list layout"
                        } else {
                            "Expressive Bento hub"
                        },
                    )
                },
            )
            DropdownMenuItem(
                leadingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_about),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                onClick = {
                    openAppInfo(context)
                    hideMenu()
                },
                text = {
                    Text(text = stringResource(id = R.string.app_info_drop_target_label))
                },
            )
            DropdownMenuItem(
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                onClick = {
                    restartLauncher(context)
                    hideMenu()
                },
                text = {
                    Text(text = stringResource(id = R.string.debug_restart_launcher))
                },
            )
            DropdownMenuItem(
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Science,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                onClick = {
                    onNavigate(ExperimentalFeatures)
                    hideMenu()
                },
                text = {
                    Text(text = stringResource(id = R.string.experimental_features_label))
                },
            )
        }

        Spacer(Modifier.height(MenuDefaults.GroupSpacing))
    }
}

@Composable
fun PreferencesDebugWarning(
    modifier: Modifier = Modifier,
) {
    WarningPreference(
        // Don't move to strings.xml, no need to translate this warning
        text = "You are using a development build, which may contain bugs and broken features. Use at your own risk!",
        modifier = modifier.padding(horizontal = 16.dp),
        standalone = true,
        colors = ListItemDefaults.segmentedColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
        ),
    )
}

@Composable
fun PreferencesSetDefaultLauncherWarning(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val mMSDLPlayerWrapper = MSDLPlayerWrapper.INSTANCE.get(context)
    Surface(
        modifier = modifier.padding(horizontal = 16.dp),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant,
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
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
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
