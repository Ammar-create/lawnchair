/*
 * Copyright 2026, Lawnchair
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

package app.lawnchair.ui.expressive

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.ColorUtils

/**
 * Surface & theme mode selector for Material 3 Expressive theming.
 */
enum class ExpressiveThemeMode {
    SYSTEM,
    LIGHT,
    DUSK,
    DARK,
    OLED,
}

/**
 * Complete Relay Ember light ColorScheme (warm off-white `#FFF8F6` canvas,
 * `#9F4200` primary, `#006972` tertiary).
 */
val RelayEmberLight: ColorScheme = lightColorScheme(
    primary = Color(0xFF9F4200),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDBCB),
    onPrimaryContainer = Color(0xFF793000),
    inversePrimary = Color(0xFFFFB692),
    secondary = Color(0xFF7C563B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFDCC5),
    onSecondaryContainer = Color(0xFF613F26),
    tertiary = Color(0xFF006972),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF91F1FF),
    onTertiaryContainer = Color(0xFF004F56),
    background = Color(0xFFFFF8F6),
    onBackground = Color(0xFF221A16),
    surface = Color(0xFFFFF8F6),
    onSurface = Color(0xFF221A16),
    surfaceVariant = Color(0xFFF8DDD1),
    onSurfaceVariant = Color(0xFF55433A),
    surfaceTint = Color(0xFF9F4200),
    inverseSurface = Color(0xFF382E2A),
    inverseOnSurface = Color(0xFFFFEDE6),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF93000A),
    outline = Color(0xFF887369),
    outlineVariant = Color(0xFFDBC1B6),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFFFF8F6),
    surfaceDim = Color(0xFFE8D7D0),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFF1EB),
    surfaceContainer = Color(0xFFFCEAE3),
    surfaceContainerHigh = Color(0xFFF6E5DE),
    surfaceContainerHighest = Color(0xFFF0DFD8),
    primaryFixed = Color(0xFFFFDBCB),
    primaryFixedDim = Color(0xFFFFB692),
    onPrimaryFixed = Color(0xFF341100),
    onPrimaryFixedVariant = Color(0xFF793000),
    secondaryFixed = Color(0xFFFFDCC5),
    secondaryFixedDim = Color(0xFFEEBD9B),
    onSecondaryFixed = Color(0xFF2E1502),
    onSecondaryFixedVariant = Color(0xFF613F26),
    tertiaryFixed = Color(0xFF91F1FF),
    tertiaryFixedDim = Color(0xFF73D5E2),
    onTertiaryFixed = Color(0xFF001F23),
    onTertiaryFixedVariant = Color(0xFF004F56),
)

/**
 * Complete Relay Ember dark ColorScheme (warm near-black `#1A120E` canvas,
 * `#FFB692` primary, `#73D5E2` tertiary).
 */
val RelayEmberDark: ColorScheme = darkColorScheme(
    primary = Color(0xFFFFB692),
    onPrimary = Color(0xFF562000),
    primaryContainer = Color(0xFF793000),
    onPrimaryContainer = Color(0xFFFFDBCB),
    inversePrimary = Color(0xFF9F4200),
    secondary = Color(0xFFEEBD9B),
    onSecondary = Color(0xFF472911),
    secondaryContainer = Color(0xFF613F26),
    onSecondaryContainer = Color(0xFFFFDCC5),
    tertiary = Color(0xFF73D5E2),
    onTertiary = Color(0xFF00363C),
    tertiaryContainer = Color(0xFF004F56),
    onTertiaryContainer = Color(0xFF91F1FF),
    background = Color(0xFF1A120E),
    onBackground = Color(0xFFF0DFD8),
    surface = Color(0xFF1A120E),
    onSurface = Color(0xFFF0DFD8),
    surfaceVariant = Color(0xFF55433A),
    onSurfaceVariant = Color(0xFFDBC1B6),
    surfaceTint = Color(0xFFFFB692),
    inverseSurface = Color(0xFFF0DFD8),
    inverseOnSurface = Color(0xFF382E2A),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = Color(0xFFA38C82),
    outlineVariant = Color(0xFF55433A),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF423732),
    surfaceDim = Color(0xFF1A120E),
    surfaceContainerLowest = Color(0xFF140C09),
    surfaceContainerLow = Color(0xFF221A16),
    surfaceContainer = Color(0xFF271E19),
    surfaceContainerHigh = Color(0xFF322823),
    surfaceContainerHighest = Color(0xFF3D332E),
    primaryFixed = Color(0xFFFFDBCB),
    primaryFixedDim = Color(0xFFFFB692),
    onPrimaryFixed = Color(0xFF341100),
    onPrimaryFixedVariant = Color(0xFF793000),
    secondaryFixed = Color(0xFFFFDCC5),
    secondaryFixedDim = Color(0xFFEEBD9B),
    onSecondaryFixed = Color(0xFF2E1502),
    onSecondaryFixedVariant = Color(0xFF613F26),
    tertiaryFixed = Color(0xFF91F1FF),
    tertiaryFixedDim = Color(0xFF73D5E2),
    onTertiaryFixed = Color(0xFF001F23),
    onTertiaryFixedVariant = Color(0xFF004F56),
)

/**
 * Applies surface elevation overrides for [ExpressiveThemeMode.DUSK] and [ExpressiveThemeMode.OLED]
 * when rendering a dark theme.
 */
fun ColorScheme.applySurfaceMode(
    mode: ExpressiveThemeMode,
    isDark: Boolean,
): ColorScheme {
    if (!isDark) return this
    return when (mode) {
        ExpressiveThemeMode.DUSK -> copy(
            background = lerp(background, onSurface, 0.06f),
            surface = lerp(surface, onSurface, 0.06f),
            surfaceDim = lerp(surfaceDim, onSurface, 0.05f),
            surfaceBright = lerp(surfaceBright, onSurface, 0.10f),
            surfaceContainerLowest = lerp(surfaceContainerLowest, onSurface, 0.05f),
            surfaceContainerLow = lerp(surfaceContainerLow, onSurface, 0.06f),
            surfaceContainer = lerp(surfaceContainer, onSurface, 0.07f),
            surfaceContainerHigh = lerp(surfaceContainerHigh, onSurface, 0.085f),
            surfaceContainerHighest = lerp(surfaceContainerHighest, onSurface, 0.10f),
        )

        ExpressiveThemeMode.OLED -> copy(
            background = Color.Black,
            surface = Color.Black,
            surfaceDim = Color.Black,
            surfaceBright = Color(0xFF2A2A2A),
            surfaceContainerLowest = Color.Black,
            surfaceContainerLow = Color(0xFF0A0A0A),
            surfaceContainer = Color(0xFF121212),
            surfaceContainerHigh = Color(0xFF1E1E1E),
            surfaceContainerHighest = Color(0xFF2A2A2A),
        )

        ExpressiveThemeMode.SYSTEM,
        ExpressiveThemeMode.LIGHT,
        ExpressiveThemeMode.DARK,
        -> this
    }
}

private val ColorSchemeEffectsSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = 1600f,
)

/**
 * Smoothly interpolates all [ColorScheme] tokens on theme changes using a single
 * [Animatable] driven by a no-bounce effects spring, or snaps immediately when [reduced] is true.
 */
@Composable
fun animateExpressiveColorScheme(
    target: ColorScheme,
    reduced: Boolean = false,
): ColorScheme {
    var fromScheme by remember { mutableStateOf(target) }
    var toScheme by remember { mutableStateOf(target) }
    val progress = remember { Animatable(1f) }

    val targetKey = remember(
        target.primary,
        target.secondary,
        target.tertiary,
        target.surface,
        target.background,
        target.surfaceContainerLow,
        target.onSurface,
    ) {
        listOf(
            target.primary,
            target.secondary,
            target.tertiary,
            target.surface,
            target.background,
            target.surfaceContainerLow,
            target.onSurface,
        )
    }

    LaunchedEffect(targetKey, reduced) {
        if (reduced) {
            fromScheme = target
            toScheme = target
            progress.snapTo(1f)
            return@LaunchedEffect
        }
        if (!colorSchemesMatch(target, toScheme)) {
            val fraction = progress.value.coerceIn(0f, 1f)
            fromScheme = if (fraction >= 1f) toScheme else lerpColorScheme(fromScheme, toScheme, fraction)
            toScheme = target
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = ColorSchemeEffectsSpring,
            )
        }
    }

    if (reduced) return target
    val fraction = progress.value.coerceIn(0f, 1f)
    return if (fraction >= 1f) {
        toScheme
    } else {
        lerpColorScheme(fromScheme, toScheme, fraction)
    }
}

/**
 * Converts any accent [seed] color into an M3 tonal `(container, onContainer)` pair via HSL.
 */
fun tonalPair(seed: Color, dark: Boolean): Pair<Color, Color> {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(seed.toArgb(), hsl)
    val hue = hsl[0].coerceIn(0f, 360f)
    val saturation = hsl[1].coerceIn(0f, 1f)

    val container = Color.hsl(
        hue = hue,
        saturation = (saturation * 0.7f).coerceAtMost(0.75f),
        lightness = if (dark) 0.26f else 0.88f,
    )
    val onContainer = Color.hsl(
        hue = hue,
        saturation = saturation.coerceAtMost(0.80f),
        lightness = if (dark) 0.82f else 0.30f,
    )
    return container to onContainer
}

private fun lerpColorScheme(
    start: ColorScheme,
    stop: ColorScheme,
    fraction: Float,
): ColorScheme = ColorScheme(
    primary = lerp(start.primary, stop.primary, fraction),
    onPrimary = lerp(start.onPrimary, stop.onPrimary, fraction),
    primaryContainer = lerp(start.primaryContainer, stop.primaryContainer, fraction),
    onPrimaryContainer = lerp(start.onPrimaryContainer, stop.onPrimaryContainer, fraction),
    inversePrimary = lerp(start.inversePrimary, stop.inversePrimary, fraction),
    secondary = lerp(start.secondary, stop.secondary, fraction),
    onSecondary = lerp(start.onSecondary, stop.onSecondary, fraction),
    secondaryContainer = lerp(start.secondaryContainer, stop.secondaryContainer, fraction),
    onSecondaryContainer = lerp(start.onSecondaryContainer, stop.onSecondaryContainer, fraction),
    tertiary = lerp(start.tertiary, stop.tertiary, fraction),
    onTertiary = lerp(start.onTertiary, stop.onTertiary, fraction),
    tertiaryContainer = lerp(start.tertiaryContainer, stop.tertiaryContainer, fraction),
    onTertiaryContainer = lerp(start.onTertiaryContainer, stop.onTertiaryContainer, fraction),
    background = lerp(start.background, stop.background, fraction),
    onBackground = lerp(start.onBackground, stop.onBackground, fraction),
    surface = lerp(start.surface, stop.surface, fraction),
    onSurface = lerp(start.onSurface, stop.onSurface, fraction),
    surfaceVariant = lerp(start.surfaceVariant, stop.surfaceVariant, fraction),
    onSurfaceVariant = lerp(start.onSurfaceVariant, stop.onSurfaceVariant, fraction),
    surfaceTint = lerp(start.surfaceTint, stop.surfaceTint, fraction),
    inverseSurface = lerp(start.inverseSurface, stop.inverseSurface, fraction),
    inverseOnSurface = lerp(start.inverseOnSurface, stop.inverseOnSurface, fraction),
    error = lerp(start.error, stop.error, fraction),
    onError = lerp(start.onError, stop.onError, fraction),
    errorContainer = lerp(start.errorContainer, stop.errorContainer, fraction),
    onErrorContainer = lerp(start.onErrorContainer, stop.onErrorContainer, fraction),
    outline = lerp(start.outline, stop.outline, fraction),
    outlineVariant = lerp(start.outlineVariant, stop.outlineVariant, fraction),
    scrim = lerp(start.scrim, stop.scrim, fraction),
    surfaceBright = lerp(start.surfaceBright, stop.surfaceBright, fraction),
    surfaceDim = lerp(start.surfaceDim, stop.surfaceDim, fraction),
    surfaceContainer = lerp(start.surfaceContainer, stop.surfaceContainer, fraction),
    surfaceContainerHigh = lerp(start.surfaceContainerHigh, stop.surfaceContainerHigh, fraction),
    surfaceContainerHighest = lerp(start.surfaceContainerHighest, stop.surfaceContainerHighest, fraction),
    surfaceContainerLow = lerp(start.surfaceContainerLow, stop.surfaceContainerLow, fraction),
    surfaceContainerLowest = lerp(start.surfaceContainerLowest, stop.surfaceContainerLowest, fraction),
    primaryFixed = lerp(start.primaryFixed, stop.primaryFixed, fraction),
    primaryFixedDim = lerp(start.primaryFixedDim, stop.primaryFixedDim, fraction),
    onPrimaryFixed = lerp(start.onPrimaryFixed, stop.onPrimaryFixed, fraction),
    onPrimaryFixedVariant = lerp(start.onPrimaryFixedVariant, stop.onPrimaryFixedVariant, fraction),
    secondaryFixed = lerp(start.secondaryFixed, stop.secondaryFixed, fraction),
    secondaryFixedDim = lerp(start.secondaryFixedDim, stop.secondaryFixedDim, fraction),
    onSecondaryFixed = lerp(start.onSecondaryFixed, stop.onSecondaryFixed, fraction),
    onSecondaryFixedVariant = lerp(start.onSecondaryFixedVariant, stop.onSecondaryFixedVariant, fraction),
    tertiaryFixed = lerp(start.tertiaryFixed, stop.tertiaryFixed, fraction),
    tertiaryFixedDim = lerp(start.tertiaryFixedDim, stop.tertiaryFixedDim, fraction),
    onTertiaryFixed = lerp(start.onTertiaryFixed, stop.onTertiaryFixed, fraction),
    onTertiaryFixedVariant = lerp(start.onTertiaryFixedVariant, stop.onTertiaryFixedVariant, fraction),
)

private fun colorSchemesMatch(a: ColorScheme, b: ColorScheme): Boolean =
    a.primary == b.primary &&
        a.secondary == b.secondary &&
        a.tertiary == b.tertiary &&
        a.surface == b.surface &&
        a.background == b.background &&
        a.surfaceContainerLow == b.surfaceContainerLow &&
        a.onSurface == b.onSurface
