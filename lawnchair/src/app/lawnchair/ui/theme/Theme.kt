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

package app.lawnchair.ui.theme

import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.expressiveLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import app.lawnchair.preferences.observeAsState
import app.lawnchair.preferences.preferenceManager
import app.lawnchair.preferences2.asState
import app.lawnchair.preferences2.preferenceManager2
import app.lawnchair.theme.ThemeProvider
import app.lawnchair.theme.toComposeColorScheme
import app.lawnchair.ui.expressive.ExpressiveCornerStyle
import app.lawnchair.ui.expressive.ExpressiveMotion
import app.lawnchair.ui.expressive.ExpressiveSettingsState
import app.lawnchair.ui.expressive.ExpressiveThemeMode
import app.lawnchair.ui.expressive.ExpressiveThemePreset
import app.lawnchair.ui.expressive.LocalExpressiveHaptics
import app.lawnchair.ui.expressive.LocalExpressiveMotion
import app.lawnchair.ui.expressive.LocalThemeReveal
import app.lawnchair.ui.expressive.RelayEmberDark
import app.lawnchair.ui.expressive.RelayEmberLight
import app.lawnchair.ui.expressive.SmoothRoundedShape
import app.lawnchair.ui.expressive.ThemeRevealHost
import app.lawnchair.ui.expressive.animateExpressiveColorScheme
import app.lawnchair.ui.expressive.applySurfaceMode
import app.lawnchair.ui.expressive.rememberExpressiveHaptics
import app.lawnchair.ui.expressive.rememberExpressiveSettingsStore
import app.lawnchair.ui.expressive.rememberThemeRevealController
import app.lawnchair.ui.expressive.withScriptTrackingGuard
import app.lawnchair.ui.preferences.components.ThemeChoice
import app.lawnchair.wallpaper.WallpaperManagerCompat
import com.android.launcher3.Utilities

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LawnchairTheme(
    darkTheme: Boolean = isSelectedThemeDark,
    content: @Composable () -> Unit,
) {
    val inPreview = LocalInspectionMode.current
    val settings = if (inPreview) {
        remember { ExpressiveSettingsState() }
    } else {
        val store = rememberExpressiveSettingsStore()
        val collected by store.state.collectAsState()
        collected
    }

    val targetColorScheme = when (settings.themePreset) {
        ExpressiveThemePreset.DYNAMIC_WALLPAPER -> {
            val base = getColorScheme(darkTheme = darkTheme)
            if (!darkTheme) base.refineLightSurfaceLadderIfNeeded() else base
        }
        ExpressiveThemePreset.RELAY_EMBER -> if (darkTheme) RelayEmberDark else RelayEmberLight
        ExpressiveThemePreset.PURE_BLACK -> {
            val base = getColorScheme(darkTheme = darkTheme)
            if (darkTheme) {
                base.applySurfaceMode(mode = ExpressiveThemeMode.OLED, isDark = true)
            } else {
                base.refineLightSurfaceLadderIfNeeded()
            }
        }
    }
    val animatedColorScheme = animateExpressiveColorScheme(
        target = targetColorScheme,
        reduced = settings.reducedMotion,
    )
    val dynamicShapes = remember(settings.cornerStyle, settings.cornerScale) {
        buildDynamicShapes(
            cornerStyle = settings.cornerStyle,
            cornerScale = settings.cornerScale,
        )
    }
    val guardedTypography = Typography.withScriptTrackingGuard()
    val expressiveMotion = remember(
        settings.reducedMotion,
        settings.springStiffnessScale,
        settings.springBounceScale,
    ) {
        ExpressiveMotion(
            reduced = settings.reducedMotion,
            stiffnessScale = settings.springStiffnessScale,
            bounceScale = settings.springBounceScale,
        )
    }
    val haptics = rememberExpressiveHaptics(preset = settings.hapticPreset, soundEffectsEnabled = settings.uiSoundEffects)
    val revealController = rememberThemeRevealController()

    CompositionLocalProvider(
        LocalExpressiveMotion provides expressiveMotion,
        LocalExpressiveHaptics provides haptics,
        LocalThemeReveal provides revealController,
    ) {
        MaterialExpressiveTheme(
            colorScheme = animatedColorScheme,
            typography = guardedTypography,
            shapes = dynamicShapes,
            motionScheme = expressiveMotion.scheme,
        ) {
            ThemeRevealHost(
                controller = revealController,
                reduced = settings.reducedMotion,
            ) {
                content()
            }
        }
    }
}

private fun ColorScheme.refineLightSurfaceLadderIfNeeded(): ColorScheme = copy(
    background = ComposeColor(0xFFFBF8F6),
    surface = ComposeColor(0xFFFBF8F6),
    surfaceBright = ComposeColor(0xFFFFFBFA),
    surfaceDim = ComposeColor(0xFFE5DED9),
    surfaceContainerLowest = ComposeColor(0xFFFFFFFF),
    surfaceContainerLow = ComposeColor(0xFFF5F0EC),
    surfaceContainer = ComposeColor(0xFFEEE8E3),
    surfaceContainerHigh = ComposeColor(0xFFE7E0DA),
    surfaceContainerHighest = ComposeColor(0xFFDFD8D1),
    onBackground = ComposeColor(0xFF1F1A17),
    onSurface = ComposeColor(0xFF1F1A17),
    onSurfaceVariant = ComposeColor(0xFF534942),
    outline = ComposeColor(0xFF85776E),
    outlineVariant = ComposeColor(0xFFD7CCC4),
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private fun buildDynamicShapes(
    cornerStyle: ExpressiveCornerStyle,
    cornerScale: Float,
): Shapes {
    val scale = cornerScale.coerceIn(0.5f, 1.5f)
    fun cornerShape(baseDp: Float): CornerBasedShape {
        val radius = (baseDp * scale).dp
        return when (cornerStyle) {
            ExpressiveCornerStyle.SQUIRCLE -> SmoothCornerBasedShape(radius)
            ExpressiveCornerStyle.ROUNDED -> RoundedCornerShape(radius)
            ExpressiveCornerStyle.CUT -> CutCornerShape(radius)
        }
    }
    return Shapes(
        extraSmall = cornerShape(4f),
        small = cornerShape(8f),
        medium = cornerShape(12f),
        large = cornerShape(16f),
        largeIncreased = cornerShape(20f),
        extraLarge = cornerShape(28f),
        extraLargeIncreased = cornerShape(32f),
        extraExtraLarge = cornerShape(48f),
    )
}

private class SmoothCornerBasedShape(
    topStart: CornerSize,
    topEnd: CornerSize,
    bottomEnd: CornerSize,
    bottomStart: CornerSize,
    private val smoothing: Float = 0.6f,
) : CornerBasedShape(topStart, topEnd, bottomEnd, bottomStart) {
    constructor(all: Dp, smoothing: Float = 0.6f) : this(
        topStart = CornerSize(all),
        topEnd = CornerSize(all),
        bottomEnd = CornerSize(all),
        bottomStart = CornerSize(all),
        smoothing = smoothing,
    )

    override fun createOutline(
        size: Size,
        topStart: Float,
        topEnd: Float,
        bottomEnd: Float,
        bottomStart: Float,
        layoutDirection: LayoutDirection,
    ): Outline = SmoothRoundedShape(
        topStart = topStart.dp,
        topEnd = topEnd.dp,
        bottomEnd = bottomEnd.dp,
        bottomStart = bottomStart.dp,
        smoothing = smoothing,
    ).createOutline(
        size = size,
        layoutDirection = layoutDirection,
        density = Density(1f),
    )

    override fun copy(
        topStart: CornerSize,
        topEnd: CornerSize,
        bottomEnd: CornerSize,
        bottomStart: CornerSize,
    ): CornerBasedShape = SmoothCornerBasedShape(
        topStart = topStart,
        topEnd = topEnd,
        bottomEnd = bottomEnd,
        bottomStart = bottomStart,
        smoothing = smoothing,
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SmoothCornerBasedShape) return false
        return topStart == other.topStart &&
            topEnd == other.topEnd &&
            bottomEnd == other.bottomEnd &&
            bottomStart == other.bottomStart &&
            smoothing == other.smoothing
    }

    override fun hashCode(): Int {
        var result = topStart.hashCode()
        result = 31 * result + topEnd.hashCode()
        result = 31 * result + bottomEnd.hashCode()
        result = 31 * result + bottomStart.hashCode()
        result = 31 * result + smoothing.hashCode()
        return result
    }
}

@Composable
fun ComponentActivity.EdgeToEdge() {
    val darkTheme = isSelectedThemeDark
    val scrimColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f).toArgb()
    val contentColor = MaterialTheme.colorScheme.onSurface.toArgb()

    LaunchedEffect(darkTheme) {
        val statusBarStyle = SystemBarStyle.auto(
            Color.TRANSPARENT,
            Color.TRANSPARENT,
            detectDarkMode = { darkTheme },
        )

        val navigationBarStyle = if (!darkTheme) {
            SystemBarStyle.light(scrimColor, contentColor)
        } else {
            SystemBarStyle.dark(scrimColor)
        }

        enableEdgeToEdge(
            statusBarStyle = statusBarStyle,
            navigationBarStyle = navigationBarStyle,
        )
    }
}

@Composable
fun getColorScheme(darkTheme: Boolean): ColorScheme {
    if (LocalInspectionMode.current) return getPreviewColorScheme(darkTheme)

    val context = LocalContext.current
    val preferenceManager2 = preferenceManager2()
    val accentColor by preferenceManager2.accentColor.asState()
    val colorStyle by preferenceManager2.colorStyle.asState()

    val colorScheme = remember(accentColor, colorStyle.style) {
        ThemeProvider.INSTANCE.get(context).colorScheme
    }

    return colorScheme.toComposeColorScheme(isDark = darkTheme)
}

private fun getPreviewColorScheme(darkTheme: Boolean) = if (darkTheme) {
    darkColorScheme()
} else {
    expressiveLightColorScheme()
}

val isSelectedThemeDark: Boolean
    @Composable get() {
        if (LocalInspectionMode.current) return isAutoThemeDark

        val themeChoice by preferenceManager().launcherTheme.observeAsState()
        return when (themeChoice) {
            ThemeChoice.LIGHT -> false
            ThemeChoice.DARK -> true
            else -> isAutoThemeDark
        }
    }

val isAutoThemeDark: Boolean @Composable get() =
    if (LocalInspectionMode.current || Utilities.ATLEAST_P) {
        isSystemInDarkTheme()
    } else {
        wallpaperSupportsDarkTheme
    }

val wallpaperSupportsDarkTheme: Boolean
    @Composable get() {
        val wallpaperManager = WallpaperManagerCompat.INSTANCE.get(LocalContext.current)
        var supportsDarkTheme by remember { mutableStateOf(wallpaperManager.supportsDarkTheme) }

        DisposableEffect(wallpaperManager) {
            val listener = object : WallpaperManagerCompat.OnColorsChangedListener {
                override fun onColorsChanged() {
                    supportsDarkTheme = wallpaperManager.supportsDarkTheme
                }
            }
            wallpaperManager.addOnChangeListener(listener)
            onDispose { wallpaperManager.removeOnChangeListener(listener) }
        }
        return supportsDarkTheme
    }
