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

package app.lawnchair.ui.preferences

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.window.layout.DisplayFeature
import app.lawnchair.ui.expressive.ExpressiveShapes
import app.lawnchair.ui.expressive.ExpressiveThemePreset
import app.lawnchair.ui.expressive.MaterialShapeCatalog
import app.lawnchair.ui.expressive.SmoothRoundedShape
import app.lawnchair.ui.expressive.rememberExpressiveSettingsStore
import app.lawnchair.ui.preferences.components.WallpaperPreview
import app.lawnchair.ui.preferences.components.WithWallpaper
import app.lawnchair.ui.preferences.destinations.PreferencesDashboard
import app.lawnchair.ui.preferences.navigation.General
import app.lawnchair.ui.preferences.navigation.IconPicker
import app.lawnchair.ui.preferences.navigation.PreferenceNavigation
import app.lawnchair.ui.preferences.navigation.PreferenceRootRoute
import app.lawnchair.ui.preferences.navigation.PreferenceRoute
import app.lawnchair.ui.preferences.navigation.Root
import app.lawnchair.ui.preferences.navigation.SelectIcon
import app.lawnchair.ui.util.ProvideBottomSheetHandler
import app.lawnchair.util.ProvideLifecycleState
import com.google.accompanist.adaptive.HorizontalTwoPaneStrategy
import com.google.accompanist.adaptive.TwoPane

// todo migrate away from implicit navcontroller
val LocalNavController = staticCompositionLocalOf<NavController> {
    error("CompositionLocal LocalNavController not present")
}

val LocalPreferenceInteractor = staticCompositionLocalOf<PreferenceInteractor> {
    error("CompositionLocal LocalPreferenceInteractor not present")
}

val LocalIsExpandedScreen = compositionLocalOf { false }

val twoPaneBlacklist = setOf(
    IconPicker::class,
    SelectIcon::class,
)

@Composable
fun Preferences(
    windowSizeClass: WindowSizeClass,
    displayFeatures: List<DisplayFeature>,
    modifier: Modifier = Modifier,
    startDestination: PreferenceRoute? = null,
    intent: Intent? = null,
    interactor: PreferenceInteractor = viewModel<PreferenceViewModel>(),
) {
    val navController = rememberNavController()
    val isExpandedScreen = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded &&
        windowSizeClass.heightSizeClass in
        setOf(WindowHeightSizeClass.Expanded, WindowHeightSizeClass.Medium)
    val isMediumWidth = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Medium

    val defaultStartingRoute = if (isExpandedScreen) General else Root
    val startingRoute = startDestination ?: defaultStartingRoute

    val blacklistedRoute = startingRoute::class in twoPaneBlacklist
    val useTwoPane = !blacklistedRoute && isExpandedScreen

    var currentTopRoute by remember { mutableStateOf(defaultStartingRoute) }

    Providers {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = modifier,
        ) {
            CompositionLocalProvider(
                LocalNavController provides navController,
                LocalPreferenceInteractor provides interactor,
                LocalIsExpandedScreen provides isExpandedScreen,
            ) {
                PreferenceScreen(
                    currentTopRoute = currentTopRoute,
                    onRouteChange = {
                        currentTopRoute = it
                    },
                    useTwoPane = useTwoPane,
                    displayFeatures = displayFeatures,
                    isExpandedScreen = isExpandedScreen,
                    isMediumWidth = isMediumWidth,
                    navController = navController,
                ) {
                    PreferenceNavigation(
                        navController = navController,
                        startDestination = startingRoute,
                        intent = intent,
                    )
                }
            }
        }
    }
}

@Composable
private fun PreferenceScreen(
    currentTopRoute: PreferenceRootRoute,
    onRouteChange: (PreferenceRootRoute) -> Unit,
    useTwoPane: Boolean,
    displayFeatures: List<DisplayFeature>,
    isExpandedScreen: Boolean,
    isMediumWidth: Boolean,
    navController: NavHostController,
    navHost: @Composable () -> Unit,
) {
    val moveableNavHost = remember { movableContentOf { navHost() } }
    when {
        useTwoPane -> {
            val showPreviewRail = LocalConfiguration.current.screenWidthDp >= 1100
            TwoPane(
                first = {
                    PreferencesDashboard(
                        currentRoute = currentTopRoute,
                        onNavigate = {
                            navController.navigate(it) {
                                launchSingleTop = true
                                popUpTo(navController.graph.id)
                            }
                            onRouteChange(it)
                        },
                    )
                },
                second = {
                    if (showPreviewRail) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            ) {
                                moveableNavHost()
                            }
                            VerticalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            )
                            ExpressiveLivePreviewRail(
                                modifier = Modifier
                                    .width(240.dp)
                                    .fillMaxHeight(),
                            )
                        }
                    } else {
                        moveableNavHost()
                    }
                },
                strategy = HorizontalTwoPaneStrategy(splitOffset = 420.dp),
                displayFeatures = displayFeatures,
            )
        }

        isExpandedScreen -> {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier.requiredWidth(640.dp),
                ) {
                    moveableNavHost()
                }
            }
        }

        isMediumWidth -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest),
                contentAlignment = Alignment.TopCenter,
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxHeight(),
                ) {
                    moveableNavHost()
                }
            }
        }

        else -> {
            moveableNavHost()
        }
    }
}

@Composable
private fun ExpressiveLivePreviewRail(
    modifier: Modifier = Modifier,
) {
    val store = rememberExpressiveSettingsStore()
    val settings by store.state.collectAsState()
    val presetLabel = when (settings.themePreset) {
        ExpressiveThemePreset.DYNAMIC_WALLPAPER -> "Dynamic"
        ExpressiveThemePreset.RELAY_EMBER -> "Relay Ember"
        ExpressiveThemePreset.PURE_BLACK -> "Pure Black"
    }
    val shapeEntry = remember(settings.selectedIconShapeId) {
        MaterialShapeCatalog.byId(settings.selectedIconShapeId)
    }
    val shapeName = shapeEntry?.name ?: "Circle"
    val previewIconShape = remember(settings.selectedIconShapeId) {
        MaterialShapeCatalog.shapeOf(settings.selectedIconShapeId)
    }

    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(horizontal = 16.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "Live Preview",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
        )

        WithWallpaper(displayWallpaperButton = false) { wallpaper ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.62f)
                    .clip(ExpressiveShapes.Device)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.tertiaryContainer,
                            ),
                        ),
                    )
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                        shape = ExpressiveShapes.Device,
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
                                    Color.Black.copy(alpha = 0.12f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.56f),
                                ),
                            ),
                        ),
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Surface(
                        shape = ExpressiveShapes.Pill,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                    ) {
                        Text(
                            text = presetLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            val swatchColors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.secondary,
                                MaterialTheme.colorScheme.tertiary,
                                MaterialTheme.colorScheme.primaryContainer,
                            )
                            swatchColors.forEach { swatchColor ->
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(previewIconShape)
                                        .background(swatchColor),
                                )
                            }
                        }

                        Surface(
                            shape = ExpressiveShapes.Pill,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.9f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "$presetLabel · $shapeName",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }
        }

        Surface(
            shape = SmoothRoundedShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(previewIconShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = presetLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = shapeName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun Providers(
    content: @Composable () -> Unit,
) {
    ProvideLifecycleState {
        ProvideBottomSheetHandler {
            content()
        }
    }
}
