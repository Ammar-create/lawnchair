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
import android.graphics.drawable.Drawable
import android.os.Process
import android.provider.Settings
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.SwipeRight
import androidx.compose.material.icons.rounded.TabletAndroid
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.lerp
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
import app.lawnchair.preferences.preferenceManager
import app.lawnchair.preferences2.firstCached
import app.lawnchair.preferences2.preferenceManager2
import app.lawnchair.ui.expressive.ExpressiveCornerStyle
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
import app.lawnchair.ui.preferences.components.ThemeChoice
import app.lawnchair.ui.preferences.components.WallpaperPreview
import app.lawnchair.ui.preferences.components.WithWallpaper
import app.lawnchair.ui.preferences.components.controls.PreferenceCategory
import app.lawnchair.ui.preferences.components.layout.ExpandAndShrink
import app.lawnchair.ui.preferences.components.layout.PreferenceGroup
import app.lawnchair.ui.preferences.components.layout.PreferenceTemplate
import app.lawnchair.ui.preferences.components.layout.ProvideDescriptionTextStyle
import app.lawnchair.ui.preferences.data.liveinfo.SyncLiveInformation
import app.lawnchair.ui.preferences.navigation.AppDrawer
import app.lawnchair.ui.preferences.navigation.BackupAndRestore
import app.lawnchair.ui.preferences.navigation.Dock
import app.lawnchair.ui.preferences.navigation.ExpressiveDrawerStudio
import app.lawnchair.ui.preferences.navigation.ExpressiveEdgeStudio
import app.lawnchair.ui.preferences.navigation.ExpressiveMotionStudio
import app.lawnchair.ui.preferences.navigation.ExpressiveShapesStudio
import app.lawnchair.ui.preferences.navigation.ExpressiveSmartspaceStudio
import app.lawnchair.ui.preferences.navigation.ExpressiveTabletStudio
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
import com.android.launcher3.BuildConfig
import com.android.launcher3.R
import com.android.launcher3.util.MSDLPlayerWrapper
import com.google.android.msdl.data.model.MSDLToken

private data class BentoTileTone(
    val containerColor: Color,
    val contentColor: Color,
    val iconContainerColor: Color,
    val iconTint: Color,
)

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

    val versionSubtitle = if (prefs.hideVersionInfo.get()) {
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
    val bentoTileShape = rememberBentoTileShape(
        cornerStyle = expressiveSettings.cornerStyle,
        cornerScale = expressiveSettings.cornerScale,
    )

    var isReorderMode by remember { mutableStateOf(false) }

    val deckLayout = prefs2.deckLayout.getAdapter()
    val isSmartspaceEnabled = prefs2.enableSmartspace.firstCached()

    val colorScheme = MaterialTheme.colorScheme
    val tonalPalette = remember(colorScheme, isDarkTheme) {
        val blendTarget = if (isDarkTheme) {
            colorScheme.surfaceContainerHigh
        } else {
            colorScheme.surfaceContainerLowest
        }
        val badgeAlpha = if (isDarkTheme) 0.24f else 0.16f
        val softBadgeAlpha = if (isDarkTheme) 0.22f else 0.14f
        listOf(
            BentoTileTone(
                containerColor = colorScheme.primaryContainer,
                contentColor = colorScheme.onPrimaryContainer,
                iconContainerColor = colorScheme.primary.copy(alpha = badgeAlpha),
                iconTint = colorScheme.onPrimaryContainer,
            ),
            BentoTileTone(
                containerColor = colorScheme.tertiaryContainer,
                contentColor = colorScheme.onTertiaryContainer,
                iconContainerColor = colorScheme.tertiary.copy(alpha = badgeAlpha),
                iconTint = colorScheme.onTertiaryContainer,
            ),
            BentoTileTone(
                containerColor = colorScheme.secondaryContainer,
                contentColor = colorScheme.onSecondaryContainer,
                iconContainerColor = colorScheme.secondary.copy(alpha = badgeAlpha),
                iconTint = colorScheme.onSecondaryContainer,
            ),
            BentoTileTone(
                containerColor = lerp(colorScheme.primaryContainer, blendTarget, 0.34f),
                contentColor = colorScheme.onPrimaryContainer,
                iconContainerColor = colorScheme.primary.copy(alpha = softBadgeAlpha),
                iconTint = colorScheme.onPrimaryContainer,
            ),
            BentoTileTone(
                containerColor = lerp(colorScheme.tertiaryContainer, blendTarget, 0.34f),
                contentColor = colorScheme.onTertiaryContainer,
                iconContainerColor = colorScheme.tertiary.copy(alpha = softBadgeAlpha),
                iconTint = colorScheme.onTertiaryContainer,
            ),
            BentoTileTone(
                containerColor = lerp(colorScheme.secondaryContainer, blendTarget, 0.34f),
                contentColor = colorScheme.onSecondaryContainer,
                iconContainerColor = colorScheme.secondary.copy(alpha = softBadgeAlpha),
                iconTint = colorScheme.onSecondaryContainer,
            ),
        )
    }

    val tileBorderColor = if (isDarkTheme) {
        Color.Transparent
    } else {
        colorScheme.outlineVariant.copy(alpha = 0.25f)
    }

    Surface(
        color = colorScheme.surface,
        modifier = modifier.fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(top = 12.dp, bottom = 20.dp),
        ) {
            if (!context.isDefaultLauncher()) {
                PreferencesSetDefaultLauncherWarning()
                Spacer(modifier = Modifier.height(10.dp))
            }

            if (expressiveSettings.useBentoDashboard) {
                WithWallpaper(displayWallpaperButton = false) { wallpaper ->
                    ExpressiveHeroBanner(
                        wallpaper = wallpaper,
                        subtitle = versionSubtitle,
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

                BentoControlsRow(
                    useBentoDashboard = true,
                    isReorderMode = isReorderMode,
                    isDarkTheme = isDarkTheme,
                    onToggleReorderMode = {
                        haptics.perform(ExpressiveHapticEvent.SELECTION)
                        isReorderMode = !isReorderMode
                    },
                    onResetOrder = {
                        haptics.perform(ExpressiveHapticEvent.MEDIUM)
                        expressiveStore.resetBentoOrder()
                    },
                    onToggleLayout = {
                        haptics.perform(ExpressiveHapticEvent.SELECTION)
                        isReorderMode = false
                        expressiveStore.setUseBentoDashboard(false)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                )

                Spacer(modifier = Modifier.height(10.dp))

                val generalTitle = stringResource(R.string.general_label)
                val generalDesc = stringResource(R.string.general_description)
                val homeTitle = stringResource(R.string.home_screen_label)
                val homeDesc = stringResource(R.string.home_screen_description)
                val smartspaceTitle = stringResource(id = R.string.smartspace_widget)
                val smartspaceDesc = stringResource(R.string.smartspace_widget_description)
                val dockTitle = stringResource(R.string.dock_label)
                val dockDesc = stringResource(R.string.dock_description)
                val drawerTitle = stringResource(R.string.app_drawer_label)
                val drawerDesc = stringResource(R.string.app_drawer_description)
                val searchTitle = stringResource(R.string.search_bar_label)
                val searchDesc = stringResource(R.string.drawer_search_description)
                val foldersTitle = stringResource(R.string.folders_label)
                val foldersDesc = stringResource(R.string.folders_description)
                val gesturesTitle = stringResource(id = R.string.gestures_label)
                val gesturesDesc = stringResource(R.string.gestures_description)
                val quickstepTitle = stringResource(id = R.string.quickstep_label)
                val quickstepDesc = stringResource(id = R.string.quickstep_description)
                val backupTitle = stringResource(R.string.backup_and_restore_label)
                val backupDesc = stringResource(R.string.backup_and_restore_description)

                val visibleTiles = buildList {
                    fun addTonedTile(
                        id: String,
                        route: PreferenceRootRoute,
                        isSelected: Boolean,
                        title: String,
                        subtitle: String,
                        iconVector: ImageVector? = null,
                        @DrawableRes iconRes: Int? = null,
                        iconBadgeShape: Shape = SmoothRoundedShape(14.dp),
                    ) {
                        val tone = tonalPalette[size % tonalPalette.size]
                        add(
                            BentoTileSpec(
                                id = id,
                                route = route,
                                isSelected = isSelected,
                                title = title,
                                subtitle = subtitle,
                                iconVector = iconVector,
                                iconRes = iconRes,
                                containerColor = tone.containerColor,
                                contentColor = tone.contentColor,
                                iconContainerColor = tone.iconContainerColor,
                                iconTint = tone.iconTint,
                                iconBadgeShape = iconBadgeShape,
                            ),
                        )
                    }

                    addTonedTile(
                        id = "expressive_theme",
                        route = ExpressiveThemeStudio,
                        isSelected = currentRoute is ExpressiveThemeStudio,
                        title = "Theme & Material",
                        subtitle = presetLabel,
                        iconVector = Icons.Rounded.Palette,
                    )
                    addTonedTile(
                        id = "expressive_shapes",
                        route = ExpressiveShapesStudio,
                        isSelected = currentRoute is ExpressiveShapesStudio,
                        title = "Shapes & Surfaces",
                        subtitle = activeShapeName,
                        iconVector = Icons.Rounded.Category,
                        iconBadgeShape = activeIconShape,
                    )
                    addTonedTile(
                        id = "expressive_motion",
                        route = ExpressiveMotionStudio,
                        isSelected = currentRoute is ExpressiveMotionStudio,
                        title = "Motion & Haptics",
                        subtitle = "Springs & test pad",
                        iconVector = Icons.Rounded.Animation,
                    )
                    addTonedTile(
                        id = "expressive_smartspace",
                        route = ExpressiveSmartspaceStudio,
                        isSelected = currentRoute is ExpressiveSmartspaceStudio,
                        title = "Smartspace & Widgets",
                        subtitle = "Hero glance & stacks",
                        iconVector = Icons.Rounded.Widgets,
                    )
                    addTonedTile(
                        id = "expressive_drawer",
                        route = ExpressiveDrawerStudio,
                        isSelected = currentRoute is ExpressiveDrawerStudio,
                        title = "Drawer & Spotlight",
                        subtitle = "4 layouts & fuzzy search",
                        iconVector = Icons.Rounded.Apps,
                    )
                    addTonedTile(
                        id = "expressive_edge",
                        route = ExpressiveEdgeStudio,
                        isSelected = currentRoute is ExpressiveEdgeStudio,
                        title = "Edge & Gestures",
                        subtitle = "Side handle & swipes",
                        iconVector = Icons.Rounded.SwipeRight,
                    )
                    addTonedTile(
                        id = "expressive_tablet",
                        route = ExpressiveTabletStudio,
                        isSelected = currentRoute is ExpressiveTabletStudio,
                        title = "Tablet & Recents",
                        subtitle = "Foldables & QuickStep",
                        iconVector = Icons.Rounded.TabletAndroid,
                    )
                    addTonedTile(
                        id = "general",
                        route = General,
                        isSelected = currentRoute is General,
                        title = generalTitle,
                        subtitle = generalDesc,
                        iconRes = R.drawable.ic_general,
                    )
                    addTonedTile(
                        id = "home_screen",
                        route = HomeScreen,
                        isSelected = currentRoute is HomeScreen,
                        title = homeTitle,
                        subtitle = homeDesc,
                        iconRes = R.drawable.ic_home_screen,
                    )
                    addTonedTile(
                        id = "smartspace",
                        route = Smartspace,
                        isSelected = currentRoute is Smartspace,
                        title = smartspaceTitle,
                        subtitle = smartspaceDesc,
                        iconRes = if (isSmartspaceEnabled) R.drawable.ic_smartspace else R.drawable.ic_smartspace_off,
                    )
                    addTonedTile(
                        id = "dock",
                        route = Dock,
                        isSelected = currentRoute is Dock,
                        title = dockTitle,
                        subtitle = dockDesc,
                        iconRes = R.drawable.ic_dock,
                    )
                    if (!deckLayout.state.value) {
                        addTonedTile(
                            id = "app_drawer",
                            route = AppDrawer,
                            isSelected = currentRoute is AppDrawer,
                            title = drawerTitle,
                            subtitle = drawerDesc,
                            iconRes = R.drawable.ic_apps,
                        )
                    }
                    addTonedTile(
                        id = "search",
                        route = Search(),
                        isSelected = currentRoute is Search,
                        title = searchTitle,
                        subtitle = searchDesc,
                        iconRes = R.drawable.ic_search,
                    )
                    addTonedTile(
                        id = "folders",
                        route = Folders,
                        isSelected = currentRoute is Folders,
                        title = foldersTitle,
                        subtitle = foldersDesc,
                        iconRes = R.drawable.ic_folder,
                    )
                    addTonedTile(
                        id = "gestures",
                        route = Gestures,
                        isSelected = currentRoute is Gestures,
                        title = gesturesTitle,
                        subtitle = gesturesDesc,
                        iconRes = R.drawable.ic_gestures,
                    )
                    if (LawnchairApp.isRecentsEnabled || BuildConfig.DEBUG) {
                        addTonedTile(
                            id = "quickstep",
                            route = Quickstep,
                            isSelected = currentRoute is Quickstep,
                            title = quickstepTitle,
                            subtitle = quickstepDesc,
                            iconRes = R.drawable.ic_quickstep,
                        )
                    }
                    addTonedTile(
                        id = "backup_restore",
                        route = BackupAndRestore,
                        isSelected = currentRoute is BackupAndRestore,
                        title = backupTitle,
                        subtitle = backupDesc,
                        iconRes = R.drawable.backup_restore,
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
                                    cardShape = bentoTileShape,
                                    subtleBorderColor = tileBorderColor,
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
            } else {
                BentoControlsRow(
                    useBentoDashboard = false,
                    isReorderMode = false,
                    isDarkTheme = isDarkTheme,
                    onToggleReorderMode = {},
                    onResetOrder = {},
                    onToggleLayout = {
                        haptics.perform(ExpressiveHapticEvent.SELECTION)
                        expressiveStore.setUseBentoDashboard(true)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                )

                Spacer(modifier = Modifier.height(10.dp))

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

                    ExpressiveClassicCategory(
                        label = "Motion & Haptics",
                        description = "Springs & test pad",
                        iconVector = Icons.Rounded.Animation,
                        onNavigate = { onNavigate(ExpressiveMotionStudio) },
                        isSelected = currentRoute is ExpressiveMotionStudio,
                    )

                    ExpressiveClassicCategory(
                        label = "Smartspace & Widgets",
                        description = "Hero glance & stacks",
                        iconVector = Icons.Rounded.Widgets,
                        onNavigate = { onNavigate(ExpressiveSmartspaceStudio) },
                        isSelected = currentRoute is ExpressiveSmartspaceStudio,
                    )

                    ExpressiveClassicCategory(
                        label = "Drawer & Spotlight",
                        description = "4 layouts & fuzzy search",
                        iconVector = Icons.Rounded.Apps,
                        onNavigate = { onNavigate(ExpressiveDrawerStudio) },
                        isSelected = currentRoute is ExpressiveDrawerStudio,
                    )

                    ExpressiveClassicCategory(
                        label = "Edge & Gestures",
                        description = "Side handle & swipes",
                        iconVector = Icons.Rounded.SwipeRight,
                        onNavigate = { onNavigate(ExpressiveEdgeStudio) },
                        isSelected = currentRoute is ExpressiveEdgeStudio,
                    )

                    ExpressiveClassicCategory(
                        label = "Tablet & Recents",
                        description = "Foldables & QuickStep",
                        iconVector = Icons.Rounded.TabletAndroid,
                        onNavigate = { onNavigate(ExpressiveTabletStudio) },
                        isSelected = currentRoute is ExpressiveTabletStudio,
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
                }
            }
        }
    }
}

@Composable
private fun rememberBentoTileShape(
    cornerStyle: ExpressiveCornerStyle,
    cornerScale: Float,
): Shape {
    val radiusDp = (26f * cornerScale.coerceIn(0.5f, 1.5f)).dp
    return remember(cornerStyle, radiusDp) {
        when (cornerStyle) {
            ExpressiveCornerStyle.SQUIRCLE -> SmoothRoundedShape(radiusDp)
            ExpressiveCornerStyle.ROUNDED -> RoundedCornerShape(radiusDp)
            ExpressiveCornerStyle.CUT -> CutCornerShape(radiusDp)
        }
    }
}

@Composable
private fun ExpressiveHeroBanner(
    wallpaper: Drawable?,
    subtitle: String,
    presetLabel: String,
    shapeName: String,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val themeReveal = LocalThemeReveal.current
    val toggleInteraction = remember { MutableInteractionSource() }

    val heroOverlayBrush = if (isDarkTheme) {
        Brush.verticalGradient(
            colors = listOf(
                colorScheme.surfaceContainerLowest.copy(alpha = 0.24f),
                colorScheme.scrim.copy(alpha = 0.72f),
            ),
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                colorScheme.surfaceContainerLowest.copy(alpha = 0.82f),
                colorScheme.primaryContainer.copy(alpha = 0.88f),
            ),
        )
    }

    val headlineColor = if (isDarkTheme) Color.White else colorScheme.onPrimaryContainer
    val subtitleColor = if (isDarkTheme) {
        Color.White.copy(alpha = 0.84f)
    } else {
        colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
    }
    val statusChipBg = if (isDarkTheme) {
        colorScheme.surfaceContainerHigh.copy(alpha = 0.88f)
    } else {
        colorScheme.surfaceContainerLowest.copy(alpha = 0.92f)
    }
    val statusChipBorder = if (isDarkTheme) {
        null
    } else {
        BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.28f))
    }
    val togglePillBg = if (isDarkTheme) {
        colorScheme.primaryContainer.copy(alpha = 0.92f)
    } else {
        colorScheme.surfaceContainerLowest.copy(alpha = 0.94f)
    }
    val togglePillContent = if (isDarkTheme) {
        colorScheme.onPrimaryContainer
    } else {
        colorScheme.onSurface
    }
    val heroBorderColor = colorScheme.outlineVariant.copy(alpha = 0.28f)

    Box(
        modifier = modifier
            .height(176.dp)
            .clip(ExpressiveShapes.Hero)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        colorScheme.primaryContainer,
                        colorScheme.tertiaryContainer,
                    ),
                ),
            )
            .addIf(!isDarkTheme) {
                Modifier.border(
                    width = 1.dp,
                    color = heroBorderColor,
                    shape = ExpressiveShapes.Hero,
                )
            },
    ) {
        WallpaperPreview(
            wallpaper = wallpaper,
            modifier = Modifier.fillMaxSize(),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(heroOverlayBrush),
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
                    color = statusChipBg,
                    border = statusChipBorder,
                ) {
                    Text(
                        text = "$presetLabel · $shapeName",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }

                Surface(
                    shape = ExpressiveShapes.Pill,
                    color = togglePillBg,
                    border = statusChipBorder,
                    modifier = Modifier
                        .trackRevealOrigin(themeReveal)
                        .pressScale(toggleInteraction)
                        .clip(ExpressiveShapes.Pill)
                        .clickable(
                            interactionSource = toggleInteraction,
                            indication = null,
                            onClick = onToggleTheme,
                        ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = if (isDarkTheme) "Switch to light theme" else "Switch to dark theme",
                            tint = togglePillContent,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = if (isDarkTheme) "Light" else "Dark",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = togglePillContent,
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Lawnchair Expressive",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = headlineColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = subtitleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun BentoControlsRow(
    useBentoDashboard: Boolean,
    isReorderMode: Boolean,
    isDarkTheme: Boolean,
    onToggleReorderMode: () -> Unit,
    onResetOrder: () -> Unit,
    onToggleLayout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val toggleInteraction = remember { MutableInteractionSource() }
    val resetInteraction = remember { MutableInteractionSource() }
    val layoutInteraction = remember { MutableInteractionSource() }

    val pillBg = if (isDarkTheme) {
        colorScheme.surfaceContainerHigh
    } else {
        colorScheme.surfaceContainerLowest
    }
    val pillBorder = if (isDarkTheme) {
        null
    } else {
        BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.25f))
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = when {
                !useBentoDashboard -> "Classic Settings"
                isReorderMode -> "Reorder tiles"
                else -> "Expressive Hub"
            },
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )

        if (useBentoDashboard && isReorderMode) {
            Surface(
                shape = ExpressiveShapes.Pill,
                color = pillBg,
                border = pillBorder,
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
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = null,
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Reset",
                        style = MaterialTheme.typography.labelMedium,
                        color = colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        if (useBentoDashboard) {
            Surface(
                shape = ExpressiveShapes.Pill,
                color = if (isReorderMode) colorScheme.primaryContainer else pillBg,
                border = if (isReorderMode) null else pillBorder,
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
                            colorScheme.onPrimaryContainer
                        } else {
                            colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = if (isReorderMode) "Done" else "Reorder Hub",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = if (isReorderMode) {
                            colorScheme.onPrimaryContainer
                        } else {
                            colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
        }

        Surface(
            shape = ExpressiveShapes.Pill,
            color = pillBg,
            border = pillBorder,
            modifier = Modifier
                .pressScale(layoutInteraction)
                .clip(ExpressiveShapes.Pill)
                .clickable(
                    interactionSource = layoutInteraction,
                    indication = null,
                    onClick = onToggleLayout,
                ),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = if (useBentoDashboard) Icons.Rounded.ViewAgenda else Icons.Rounded.GridView,
                    contentDescription = if (useBentoDashboard) "Switch to Classic layout" else "Switch to Bento layout",
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = if (useBentoDashboard) "Classic" else "Bento",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ExpressiveBentoTile(
    tile: BentoTileSpec,
    cardShape: Shape,
    subtleBorderColor: Color,
    isReorderMode: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onClick: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val selectedBorderColor = MaterialTheme.colorScheme.primary
    val hasSubtleBorder = subtleBorderColor.alpha > 0f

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
            .addIf(!tile.isSelected && hasSubtleBorder) {
                Modifier.border(
                    width = 1.dp,
                    color = subtleBorderColor,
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
