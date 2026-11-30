@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
)

package app.lawnchair.ui.preferences.destinations

import android.graphics.drawable.Drawable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.lawnchair.preferences.getAdapter
import app.lawnchair.preferences.preferenceManager
import app.lawnchair.ui.expressive.ExpressiveConnectedButtonGroup
import app.lawnchair.ui.expressive.ExpressiveHapticEvent
import app.lawnchair.ui.expressive.ExpressivePrimaryButton
import app.lawnchair.ui.expressive.ExpressivePrimaryButtonSize
import app.lawnchair.ui.expressive.ExpressiveShapes
import app.lawnchair.ui.expressive.ExpressiveThemePreset
import app.lawnchair.ui.expressive.LocalExpressiveHaptics
import app.lawnchair.ui.expressive.LocalThemeReveal
import app.lawnchair.ui.expressive.SmoothRoundedShape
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

/**
 * OG Expressive Theme & Material Studio:
 * - Live Wallpaper Hero Card + animated 5-token palette swatch strip
 * - Working System / Light / Dark and Dynamic / Relay Ember / Pure Black circular reveals
 * (Motion & Haptics live cleanly in their dedicated Motion & Haptics playground)
 */
@Composable
fun ExpressiveThemeStudioPreference(
    modifier: Modifier = Modifier,
) {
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
        // OG Live Wallpaper Hero Card
        WithWallpaper(displayWallpaperButton = false) { wallpaper ->
            ThemeHeroWallpaperCard(
                wallpaper = wallpaper,
                activePreset = settings.themePreset,
                activeThemeChoice = currentTheme,
                isDark = isDark,
                onPreviewActionClick = {
                    haptics.perform(ExpressiveHapticEvent.SUCCESS)
                },
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        // Theme Mode (System / Light / Dark) with working circular PixelCopy reveal
        Surface(
            shape = SmoothRoundedShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Theme Mode",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Switch between System, Light, and Dark with circular reveal",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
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
        }

        // Palette Preset + Live 5-Token Swatch Strip
        Surface(
            shape = SmoothRoundedShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Palette Preset",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Wallpaper Material You, Relay Ember, or OLED Pure Black",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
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

                Spacer(modifier = Modifier.height(4.dp))

                // Live 5-token animated swatch strip
                val cs = MaterialTheme.colorScheme
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    PaletteSwatchDot("Primary", cs.primary)
                    PaletteSwatchDot("Secondary", cs.secondary)
                    PaletteSwatchDot("Tertiary", cs.tertiary)
                    PaletteSwatchDot("Container", cs.primaryContainer)
                    PaletteSwatchDot("Surface", cs.surfaceContainerHigh)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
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
    val cs = MaterialTheme.colorScheme
    val presetTitle = when (activePreset) {
        ExpressiveThemePreset.DYNAMIC_WALLPAPER -> "Dynamic Wallpaper"
        ExpressiveThemePreset.RELAY_EMBER -> "Relay Ember"
        ExpressiveThemePreset.PURE_BLACK -> "Pure Black OLED"
    }
    val modeLabel = when (activeThemeChoice) {
        ThemeChoice.LIGHT -> "Light mode"
        ThemeChoice.DARK -> "Dark mode"
        else -> "System mode"
    }
    val scrim = if (isDark) {
        Brush.verticalGradient(
            listOf(cs.surfaceContainerHigh.copy(alpha = 0.55f), cs.surfaceContainerLowest.copy(alpha = 0.85f)),
        )
    } else {
        Brush.verticalGradient(
            listOf(cs.primaryContainer.copy(alpha = 0.72f), cs.surfaceContainerLow.copy(alpha = 0.88f)),
        )
    }

    Surface(
        shape = ExpressiveShapes.Hero,
        color = cs.primaryContainer,
        modifier = modifier
            .fillMaxWidth()
            .clip(ExpressiveShapes.Hero),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (wallpaper != null) {
                WallpaperPreview(
                    wallpaper = wallpaper,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(196.dp),
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(196.dp)
                    .background(scrim),
            )
            Surface(
                shape = SmoothRoundedShape(26.dp),
                color = cs.surfaceContainerLow.copy(alpha = 0.92f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = presetTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onSurface,
                    )
                    Text(
                        text = "$modeLabel · Live Material tokens",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TokenPill("Primary", cs.primaryContainer, cs.onPrimaryContainer, Modifier.weight(1f))
                        TokenPill("Secondary", cs.secondaryContainer, cs.onSecondaryContainer, Modifier.weight(1f))
                        TokenPill("Tertiary", cs.tertiaryContainer, cs.onTertiaryContainer, Modifier.weight(1f))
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
private fun TokenPill(
    label: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = CircleShape,
        color = bg,
        contentColor = fg,
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier.padding(vertical = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun PaletteSwatchDot(
    label: String,
    color: Color,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(SmoothRoundedShape(14.dp))
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
