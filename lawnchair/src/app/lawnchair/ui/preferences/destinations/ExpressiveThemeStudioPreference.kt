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

@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
)

package app.lawnchair.ui.preferences.destinations

import android.graphics.drawable.Drawable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.lawnchair.preferences.getAdapter
import app.lawnchair.preferences.preferenceManager
import app.lawnchair.ui.expressive.ExpressiveAnimatedSwitch
import app.lawnchair.ui.expressive.ExpressiveConnectedButtonGroup
import app.lawnchair.ui.expressive.ExpressiveGroupPosition
import app.lawnchair.ui.expressive.ExpressiveGroupedRow
import app.lawnchair.ui.expressive.ExpressiveHapticEvent
import app.lawnchair.ui.expressive.ExpressiveHapticPreset
import app.lawnchair.ui.expressive.ExpressiveHaptics
import app.lawnchair.ui.expressive.ExpressivePrimaryButton
import app.lawnchair.ui.expressive.ExpressivePrimaryButtonSize
import app.lawnchair.ui.expressive.ExpressiveShapes
import app.lawnchair.ui.expressive.ExpressiveThemePreset
import app.lawnchair.ui.expressive.LocalExpressiveHaptics
import app.lawnchair.ui.expressive.LocalThemeReveal
import app.lawnchair.ui.expressive.SmoothRoundedShape
import app.lawnchair.ui.expressive.expressiveEntrance
import app.lawnchair.ui.expressive.rememberExpressiveSettingsStore
import app.lawnchair.ui.expressive.trackRevealOrigin
import app.lawnchair.ui.preferences.components.ThemeChoice
import app.lawnchair.ui.preferences.components.WallpaperPreview
import app.lawnchair.ui.preferences.components.WithWallpaper
import app.lawnchair.ui.preferences.components.layout.PreferenceLayout
import app.lawnchair.ui.theme.isSelectedThemeDark

private val ThemeModeOptions = listOf(
    ThemeChoice.SYSTEM,
    ThemeChoice.LIGHT,
    ThemeChoice.DARK,
)

private val PalettePresetOptions = listOf(
    ExpressiveThemePreset.DYNAMIC_WALLPAPER,
    ExpressiveThemePreset.RELAY_EMBER,
    ExpressiveThemePreset.PURE_BLACK,
)

private val HapticPresetOptions = listOf(
    ExpressiveHapticPreset.OFF,
    ExpressiveHapticPreset.SUBTLE_TICK,
    ExpressiveHapticPreset.ORION_WAVEFORM,
    ExpressiveHapticPreset.HEAVY_EXPRESSIVE,
)

@Composable
fun ExpressiveThemeStudioPreference(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val store = rememberExpressiveSettingsStore()
    val settings by store.state.collectAsStateWithLifecycle()
    val themeAdapter = preferenceManager().launcherTheme.getAdapter()
    val currentTheme by themeAdapter.state
    val revealController = LocalThemeReveal.current
    val haptics = LocalExpressiveHaptics.current
    val isDark = isSelectedThemeDark

    var themeModeOrigin by remember { mutableStateOf(Offset.Unspecified) }
    var palettePresetOrigin by remember { mutableStateOf(Offset.Unspecified) }

    PreferenceLayout(
        label = "Theme & Material",
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Live Wallpaper Hero Card
        WithWallpaper(displayWallpaperButton = false) { wallpaper ->
            ThemeHeroWallpaperCard(
                wallpaper = wallpaper,
                activePreset = settings.themePreset,
                activeThemeChoice = currentTheme,
                isDark = isDark,
                onPreviewActionClick = {
                    haptics.perform(ExpressiveHapticEvent.SUCCESS)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .expressiveEntrance(index = 0),
            )
        }

        // Theme Mode (with Live Circular PixelCopy Reveal)
        StudioSectionCard(
            title = "Theme Mode",
            subtitle = "Switch between system, light, and dark surfaces with circular reveal",
            isDark = isDark,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .expressiveEntrance(index = 1),
        ) {
            val activeChoice = if (currentTheme in ThemeModeOptions) {
                currentTheme
            } else {
                ThemeChoice.SYSTEM
            }
            ExpressiveConnectedButtonGroup(
                options = ThemeModeOptions,
                selectedOption = activeChoice,
                onOptionSelected = { choice ->
                    haptics.perform(ExpressiveHapticEvent.MEDIUM)
                    revealController.trigger(origin = themeModeOrigin) {
                        themeAdapter.onChange(choice)
                    }
                },
                label = { choice ->
                    when (choice) {
                        ThemeChoice.LIGHT -> "Light"
                        ThemeChoice.DARK -> "Dark"
                        else -> "System"
                    }
                },
                icon = { choice ->
                    when (choice) {
                        ThemeChoice.LIGHT -> Icons.Rounded.LightMode
                        ThemeChoice.DARK -> Icons.Rounded.DarkMode
                        else -> Icons.Rounded.BrightnessAuto
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .trackRevealOrigin(revealController)
                    .onGloballyPositioned { coordinates ->
                        if (coordinates.isAttached) {
                            val pos = coordinates.positionInRoot()
                            themeModeOrigin = Offset(
                                x = pos.x + coordinates.size.width / 2f,
                                y = pos.y + coordinates.size.height / 2f,
                            )
                        }
                    },
            )
        }

        // Palette Preset Selector
        StudioSectionCard(
            title = "Palette Preset",
            subtitle = "Choose between wallpaper-extracted Material You, Relay Ember, or OLED black",
            isDark = isDark,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .expressiveEntrance(index = 2),
        ) {
            ExpressiveConnectedButtonGroup(
                options = PalettePresetOptions,
                selectedOption = settings.themePreset,
                onOptionSelected = { preset ->
                    haptics.perform(ExpressiveHapticEvent.MEDIUM)
                    revealController.trigger(origin = palettePresetOrigin) {
                        store.setThemePreset(preset)
                    }
                },
                label = { preset ->
                    when (preset) {
                        ExpressiveThemePreset.DYNAMIC_WALLPAPER -> "Dynamic"
                        ExpressiveThemePreset.RELAY_EMBER -> "Relay Ember"
                        ExpressiveThemePreset.PURE_BLACK -> "Pure Black"
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .trackRevealOrigin(revealController)
                    .onGloballyPositioned { coordinates ->
                        if (coordinates.isAttached) {
                            val pos = coordinates.positionInRoot()
                            palettePresetOrigin = Offset(
                                x = pos.x + coordinates.size.width / 2f,
                                y = pos.y + coordinates.size.height / 2f,
                            )
                        }
                    },
            )

            Spacer(modifier = Modifier.height(14.dp))

            LiveSwatchStrip(
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // Motion & Haptics Controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .expressiveEntrance(index = 3),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Motion & Haptics",
                style = MaterialTheme.typography.titleSmallEmphasized,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 4.dp),
            )

            ExpressiveGroupedRow(
                title = "Reduced Motion",
                subtitle = "Replace spatial springs with instant snaps while preserving subtle fades",
                position = ExpressiveGroupPosition.Single,
                leadingIcon = Icons.Rounded.Animation,
                onClick = {
                    val next = !settings.reducedMotion
                    haptics.perform(
                        if (next) ExpressiveHapticEvent.TOGGLE_ON else ExpressiveHapticEvent.TOGGLE_OFF,
                    )
                    store.setReducedMotion(next)
                },
                trailingContent = {
                    ExpressiveAnimatedSwitch(
                        checked = settings.reducedMotion,
                        onCheckedChange = { enabled ->
                            haptics.perform(
                                if (enabled) ExpressiveHapticEvent.TOGGLE_ON else ExpressiveHapticEvent.TOGGLE_OFF,
                            )
                            store.setReducedMotion(enabled)
                        },
                    )
                },
            )

            StudioSectionCard(
                title = "Haptic Feel",
                subtitle = "Tune custom waveform intensity with live feedback on tap",
                isDark = isDark,
                modifier = Modifier.fillMaxWidth(),
            ) {
                ExpressiveConnectedButtonGroup(
                    options = HapticPresetOptions,
                    selectedOption = settings.hapticPreset,
                    onOptionSelected = { preset ->
                        store.setHapticPreset(preset)
                        if (preset != ExpressiveHapticPreset.OFF) {
                            ExpressiveHaptics(context = context, preset = preset)
                                .perform(ExpressiveHapticEvent.MEDIUM)
                        }
                    },
                    label = { preset ->
                        when (preset) {
                            ExpressiveHapticPreset.OFF -> "Off"
                            ExpressiveHapticPreset.SUBTLE_TICK -> "Subtle"
                            ExpressiveHapticPreset.ORION_WAVEFORM -> "Default"
                            ExpressiveHapticPreset.HEAVY_EXPRESSIVE -> "Crisp"
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun ThemeHeroWallpaperCard(
    wallpaper: Drawable?,
    activePreset: ExpressiveThemePreset,
    activeThemeChoice: String,
    isDark: Boolean,
    onPreviewActionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val presetLabel = when (activePreset) {
        ExpressiveThemePreset.DYNAMIC_WALLPAPER -> "Dynamic Wallpaper"
        ExpressiveThemePreset.RELAY_EMBER -> "Relay Ember"
        ExpressiveThemePreset.PURE_BLACK -> "Pure Black"
    }
    val modeLabel = when (activeThemeChoice) {
        ThemeChoice.LIGHT -> "Light"
        ThemeChoice.DARK -> "Dark"
        else -> "System"
    }

    val overlayBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                colorScheme.scrim.copy(alpha = 0.36f),
            ),
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                colorScheme.surfaceContainerLowest.copy(alpha = 0.28f),
                colorScheme.primaryContainer.copy(alpha = 0.64f),
            ),
        )
    }

    val outerBorder = if (isDark) {
        null
    } else {
        BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.28f))
    }

    val innerCardColor = if (isDark) {
        colorScheme.surfaceContainerHigh
    } else {
        colorScheme.surfaceContainerLowest.copy(alpha = 0.94f)
    }

    val innerCardBorder = BorderStroke(
        width = 1.dp,
        color = colorScheme.outlineVariant.copy(alpha = if (isDark) 0.40f else 0.28f),
    )

    Surface(
        modifier = modifier.height(252.dp),
        shape = ExpressiveShapes.Hero,
        border = outerBorder,
        color = Color.Transparent,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            colorScheme.primaryContainer,
                            colorScheme.tertiaryContainer,
                            if (isDark) colorScheme.surfaceContainerHighest else colorScheme.surfaceContainerLowest,
                        ),
                    ),
                ),
        ) {
            if (wallpaper != null) {
                WallpaperPreview(
                    wallpaper = wallpaper,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(overlayBrush),
            )

            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = SmoothRoundedShape(28.dp),
                color = innerCardColor,
                border = innerCardBorder,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = presetLabel,
                                style = MaterialTheme.typography.titleMediumEmphasized,
                                color = colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "$modeLabel mode · Live Material tokens",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        HeroTokenPill(
                            label = "Primary",
                            containerColor = colorScheme.primaryContainer,
                            contentColor = colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f),
                        )
                        HeroTokenPill(
                            label = "Secondary",
                            containerColor = colorScheme.secondaryContainer,
                            contentColor = colorScheme.onSecondaryContainer,
                            modifier = Modifier.weight(1f),
                        )
                        HeroTokenPill(
                            label = "Tertiary",
                            containerColor = colorScheme.tertiaryContainer,
                            contentColor = colorScheme.onTertiaryContainer,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    ExpressivePrimaryButton(
                        text = "Live Palette Preview",
                        icon = Icons.Rounded.AutoAwesome,
                        onClick = onPreviewActionClick,
                        size = ExpressivePrimaryButtonSize.Medium,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroTokenPill(
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = ExpressiveShapes.Pill,
        color = containerColor,
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmallEmphasized,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun LiveSwatchStrip(
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val swatches = listOf(
        "Primary" to colorScheme.primary,
        "Secondary" to colorScheme.secondary,
        "Tertiary" to colorScheme.tertiary,
        "Container" to colorScheme.primaryContainer,
        "Surface" to colorScheme.surfaceContainerHigh,
    )
    val swatchShape = remember { SmoothRoundedShape(18.dp) }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        swatches.forEach { (label, color) ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(swatchShape)
                        .background(color)
                        .border(
                            width = 1.dp,
                            color = colorScheme.outlineVariant.copy(alpha = 0.6f),
                            shape = swatchShape,
                        ),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun StudioSectionCard(
    title: String,
    subtitle: String,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = SmoothRoundedShape(24.dp),
        color = if (isDark) colorScheme.surfaceContainerLow else colorScheme.surfaceContainerLowest,
        border = if (isDark) null else BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.28f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    color = colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                )
            }
            content()
        }
    }
}
