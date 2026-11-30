@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
)

package app.lawnchair.ui.preferences.destinations

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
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
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.lawnchair.preferences.getAdapter
import app.lawnchair.preferences.preferenceManager
import app.lawnchair.ui.expressive.CookieHorizontalSlider
import app.lawnchair.ui.expressive.ExpressiveAnimatedSwitch
import app.lawnchair.ui.expressive.ExpressiveConnectedButtonGroup
import app.lawnchair.ui.expressive.ExpressiveCornerStyle
import app.lawnchair.ui.expressive.ExpressiveHapticEvent
import app.lawnchair.ui.expressive.ExpressiveHapticPreset
import app.lawnchair.ui.expressive.ExpressiveHaptics
import app.lawnchair.ui.expressive.ExpressiveThemePreset
import app.lawnchair.ui.expressive.LocalExpressiveHaptics
import app.lawnchair.ui.expressive.LocalThemeReveal
import app.lawnchair.ui.expressive.SmoothRoundedShape
import app.lawnchair.ui.expressive.rememberExpressiveSettingsStore
import app.lawnchair.ui.expressive.trackRevealOrigin
import app.lawnchair.ui.preferences.components.ThemeChoice
import app.lawnchair.ui.preferences.components.layout.PreferenceLayout
import app.lawnchair.ui.theme.isSelectedThemeDark
import kotlin.math.roundToInt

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

private val CornerStyleOptions = listOf(
    ExpressiveCornerStyle.SQUIRCLE,
    ExpressiveCornerStyle.ROUNDED,
    ExpressiveCornerStyle.CUT,
)

private val HapticPresetOptions = listOf(
    ExpressiveHapticPreset.OFF,
    ExpressiveHapticPreset.SUBTLE_TICK,
    ExpressiveHapticPreset.ORION_WAVEFORM,
    ExpressiveHapticPreset.HEAVY_EXPRESSIVE,
)

/**
 * Unified Theme, Surfaces, Motion & Haptics hub.
 * Every control maps directly to a live working Lawnchair theme, shape, motion, or haptic behavior.
 */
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
        label = "Theme & Motion",
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Section 1: Theme Mode (System / Light / Dark)
        StudioSectionLabel("APPEARANCE")
        StudioSurfaceCard(isDark = isDark) {
            Text(
                text = "Theme Mode",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Switch between System, Light, and Dark mode",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            val activeChoice = if (currentTheme in ThemeModeOptions) currentTheme else ThemeChoice.SYSTEM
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
                    .onGloballyPositioned { coords ->
                        if (coords.isAttached) {
                            val pos = coords.positionInRoot()
                            themeModeOrigin = Offset(
                                x = pos.x + coords.size.width / 2f,
                                y = pos.y + coords.size.height / 2f,
                            )
                        }
                    },
            )
        }

        // Section 2: Palette Preset
        StudioSurfaceCard(isDark = isDark) {
            Text(
                text = "Palette Preset",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Dynamic wallpaper colors, Relay Ember, or OLED Pure Black",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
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
                    .onGloballyPositioned { coords ->
                        if (coords.isAttached) {
                            val pos = coords.positionInRoot()
                            palettePresetOrigin = Offset(
                                x = pos.x + coords.size.width / 2f,
                                y = pos.y + coords.size.height / 2f,
                            )
                        }
                    },
            )
        }

        // Section 3: Live Surface Corners (directly controls MaterialTheme.shapes)
        StudioSectionLabel("SURFACES")
        StudioSurfaceCard(isDark = isDark) {
            Text(
                text = "Corner Style",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Reshapes cards, buttons, and tiles across settings",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            ExpressiveConnectedButtonGroup(
                options = CornerStyleOptions,
                selectedOption = settings.cornerStyle,
                onOptionSelected = { style ->
                    haptics.perform(ExpressiveHapticEvent.SELECTION)
                    store.setCornerStyle(style)
                },
                label = { style ->
                    when (style) {
                        ExpressiveCornerStyle.SQUIRCLE -> "Squircle"
                        ExpressiveCornerStyle.ROUNDED -> "Rounded"
                        ExpressiveCornerStyle.CUT -> "Cut"
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Corner Roundness",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "${(settings.cornerScale * 100f).roundToInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            CookieHorizontalSlider(
                value = settings.cornerScale.coerceIn(0.5f, 1.5f),
                onValueChange = { store.setCornerScale(it) },
                valueRange = 0.5f..1.5f,
                centerSnapValue = 1.0f,
                onDetentSnap = { haptics.perform(ExpressiveHapticEvent.DRAG_SNAP) },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // Section 4: Motion & Haptics (single unified home — no duplicate sub-hub)
        StudioSectionLabel("MOTION & HAPTICS")
        StudioSurfaceCard(isDark = isDark) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.16f else 0.10f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Animation,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Reduced Motion",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Replace spring animations with instant transitions",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                ExpressiveAnimatedSwitch(
                    checked = settings.reducedMotion,
                    onCheckedChange = { enabled ->
                        haptics.perform(
                            if (enabled) ExpressiveHapticEvent.TOGGLE_ON else ExpressiveHapticEvent.TOGGLE_OFF,
                        )
                        store.setReducedMotion(enabled)
                    },
                )
            }
        }

        StudioSurfaceCard(isDark = isDark) {
            Text(
                text = "Haptic Feedback",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Adjust vibration intensity across controls",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            ExpressiveConnectedButtonGroup(
                options = HapticPresetOptions,
                selectedOption = settings.hapticPreset,
                onOptionSelected = { preset ->
                    store.setHapticPreset(preset)
                    if (preset != ExpressiveHapticPreset.OFF) {
                        ExpressiveHaptics(context, preset).perform(ExpressiveHapticEvent.MEDIUM)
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

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun StudioSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp),
    )
}

@Composable
private fun StudioSurfaceCard(
    isDark: Boolean,
    content: @Composable () -> Unit,
) {
    val borderColor = if (isDark) {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f)
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    Surface(
        shape = SmoothRoundedShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            content()
        }
    }
}
