@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
)

package app.lawnchair.ui.preferences.destinations

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.lawnchair.ui.expressive.CookieHorizontalSlider
import app.lawnchair.ui.expressive.ExpressiveAnimatedSwitch
import app.lawnchair.ui.expressive.ExpressiveConnectedButtonGroup
import app.lawnchair.ui.expressive.ExpressiveHapticEvent
import app.lawnchair.ui.expressive.ExpressiveHapticPreset
import app.lawnchair.ui.expressive.ExpressiveHaptics
import app.lawnchair.ui.expressive.ExpressivePrimaryButton
import app.lawnchair.ui.expressive.ExpressivePrimaryButtonSize
import app.lawnchair.ui.expressive.ExpressiveShapes
import app.lawnchair.ui.expressive.LocalExpressiveHaptics
import app.lawnchair.ui.expressive.LocalExpressiveMotion
import app.lawnchair.ui.expressive.SmoothRoundedShape
import app.lawnchair.ui.expressive.WaveSlider
import app.lawnchair.ui.expressive.pressScale
import app.lawnchair.ui.expressive.rememberExpressiveSettingsStore
import app.lawnchair.ui.preferences.components.layout.PreferenceLayout
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlinx.coroutines.launch

private val MotionHapticPresets = listOf(
    ExpressiveHapticPreset.OFF,
    ExpressiveHapticPreset.SUBTLE_TICK,
    ExpressiveHapticPreset.ORION_WAVEFORM,
    ExpressiveHapticPreset.HEAVY_EXPRESSIVE,
)

private data class HapticPadSpec(
    val label: String,
    val event: ExpressiveHapticEvent,
    val icon: ImageVector,
)

private val HapticTestPads = listOf(
    HapticPadSpec("Selection", ExpressiveHapticEvent.SELECTION, Icons.Rounded.TouchApp),
    HapticPadSpec("Light", ExpressiveHapticEvent.LIGHT, Icons.Rounded.Vibration),
    HapticPadSpec("Medium", ExpressiveHapticEvent.MEDIUM, Icons.Rounded.Vibration),
    HapticPadSpec("Heavy", ExpressiveHapticEvent.HEAVY, Icons.Rounded.Bolt),
    HapticPadSpec("Success", ExpressiveHapticEvent.SUCCESS, Icons.Rounded.CheckCircle),
    HapticPadSpec("Drag Snap", ExpressiveHapticEvent.DRAG_SNAP, Icons.Rounded.DragIndicator),
)

/**
 * Interactive Motion & Haptics Playground:
 * - Side-by-side live spring comparison (Your Spring vs Standard 100%) + live oscillation curve
 * - Auto-bounces when sliders release so you immediately SEE the physics change
 * - Distinct Haptic Feel presets with dedicated "Feel Selected Preset" preview + 6-pad tester
 */
@Composable
fun ExpressiveMotionStudioPreference(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val store = rememberExpressiveSettingsStore()
    val settings by store.state.collectAsStateWithLifecycle()
    val motion = LocalExpressiveMotion.current
    val haptics = LocalExpressiveHaptics.current
    val scope = rememberCoroutineScope()

    val customX = remember { Animatable(0f) }
    val standardX = remember { Animatable(0f) }
    var raceRight by remember { mutableStateOf(false) }

    val triggerSpringRace: () -> Unit = {
        raceRight = !raceRight
        val target = if (raceRight) 1f else 0f
        scope.launch {
            launch {
                customX.animateTo(
                    targetValue = target,
                    animationSpec = motion.spatial(),
                )
            }
            launch {
                standardX.animateTo(
                    targetValue = target,
                    animationSpec = spring(dampingRatio = 0.8f, stiffness = 380f),
                )
            }
        }
    }

    val curveColor = MaterialTheme.colorScheme.primary
    val baselineColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.32f)

    PreferenceLayout(
        label = "Motion & Haptics",
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Side-by-side Live Spring Race + Real-Time Spring Curve Stage
        Surface(
            shape = ExpressiveShapes.Hero,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(ExpressiveShapes.Hero)
                .clickable {
                    haptics.perform(ExpressiveHapticEvent.MEDIUM)
                    triggerSpringRace()
                },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Live Spring Comparison",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Tap to race",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                // Live spring oscillation curve preview
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                ) {
                    val midY = size.height * 0.55f
                    drawLine(
                        color = baselineColor,
                        start = Offset(0f, midY),
                        end = Offset(size.width, midY),
                        strokeWidth = 2f,
                    )
                    val zeta = (0.8f * (1.55f - 0.85f * settings.springBounceScale.coerceIn(0.5f, 1.4f)))
                        .coerceIn(0.28f, 0.96f)
                    val omega = 8f * settings.springStiffnessScale.coerceIn(0.6f, 1.5f)
                    val path = Path()
                    val steps = 80
                    for (i in 0..steps) {
                        val t = (i.toFloat() / steps) * 1.4f
                        val x = (i.toFloat() / steps) * size.width
                        val damped = exp(-zeta * omega * t)
                        val wd = omega * sqrt((1f - zeta * zeta).coerceAtLeast(0.01f))
                        val value = if (settings.reducedMotion) 1f else 1f - damped * cos(wd * t)
                        val y = size.height - (value * (size.height * 0.55f) + size.height * 0.12f)
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    drawPath(
                        path = path,
                        color = curveColor,
                        style = Stroke(width = 5f, cap = StrokeCap.Round),
                    )
                }

                // Track 1: Your Spring
                SpringRaceTrack(
                    label = "Your Spring (${(settings.springStiffnessScale * 100f).roundToInt()}% speed · ${(settings.springBounceScale * 100f).roundToInt()}% bounce)",
                    progress = customX.value,
                    pillColor = MaterialTheme.colorScheme.primary,
                    pillContentColor = MaterialTheme.colorScheme.onPrimary,
                )

                // Track 2: Standard 100% baseline
                SpringRaceTrack(
                    label = "Standard 100% (reference)",
                    progress = standardX.value,
                    pillColor = MaterialTheme.colorScheme.secondaryContainer,
                    pillContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
        }

        // Spring Tuning Card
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Spring Stiffness (Speed)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${(settings.springStiffnessScale * 100f).roundToInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                CookieHorizontalSlider(
                    value = settings.springStiffnessScale,
                    onValueChange = { store.setSpringStiffnessScale(it) },
                    valueRange = 0.6f..1.5f,
                    centerSnapValue = 1.0f,
                    onDetentSnap = { haptics.perform(ExpressiveHapticEvent.DRAG_SNAP) },
                    onValueChangeFinished = { triggerSpringRace() },
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Spring Bounce (Overshoot)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${(settings.springBounceScale * 100f).roundToInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                WaveSlider(
                    value = settings.springBounceScale,
                    onValueChange = { store.setSpringBounceScale(it) },
                    valueRange = 0.5f..1.4f,
                    onValueChangeFinished = {
                        haptics.perform(ExpressiveHapticEvent.LIGHT)
                        triggerSpringRace()
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        // Reduced Motion Toggle Card
        Surface(
            shape = SmoothRoundedShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Animation,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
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
                        text = "Collapse spatial springs to instant snaps",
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

        // Real UI Sound Effects Toggle Card
        Surface(
            shape = SmoothRoundedShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "UI Sound Effects",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Play soft tactile audio cues on taps and switches",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                ExpressiveAnimatedSwitch(
                    checked = settings.uiSoundEffects,
                    onCheckedChange = { enabled ->
                        store.setUiSoundEffects(enabled)
                        if (enabled) {
                            ExpressiveHaptics(context, settings.hapticPreset, soundEffectsEnabled = true)
                                .perform(ExpressiveHapticEvent.TOGGLE_ON)
                        }
                    },
                )
            }
        }

        // Haptic Feel Preset Card with explicit "Feel Selected Preset" preview button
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
                    text = "Haptic Feel",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = when (settings.hapticPreset) {
                        ExpressiveHapticPreset.OFF -> "Vibration disabled across launcher controls"
                        ExpressiveHapticPreset.SUBTLE_TICK -> "Subtle: gentle single light tick (low amplitude)"
                        ExpressiveHapticPreset.ORION_WAVEFORM -> "Default: balanced double-pulse waveform"
                        ExpressiveHapticPreset.HEAVY_EXPRESSIVE -> "Crisp: strong punchy triple-pulse feedback"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                ExpressiveConnectedButtonGroup(
                    options = MotionHapticPresets,
                    selectedOption = settings.hapticPreset,
                    onOptionSelected = { preset ->
                        store.setHapticPreset(preset)
                        ExpressiveHaptics(context, preset, settings.uiSoundEffects).playPresetDemo()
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
                ExpressivePrimaryButton(
                    text = "Feel Selected Preset",
                    icon = Icons.Rounded.Vibration,
                    onClick = {
                        ExpressiveHaptics(context, settings.hapticPreset, settings.uiSoundEffects).playPresetDemo()
                    },
                    size = ExpressivePrimaryButtonSize.Medium,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        // 6-Pad Live Waveform Haptic Test Pad
        Text(
            text = "WAVEFORM HAPTIC TEST PAD",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 24.dp),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HapticTestPads.chunked(3).forEach { rowPads ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowPads.forEach { pad ->
                        val interactionSource = remember { MutableInteractionSource() }
                        val padShape = SmoothRoundedShape(20.dp)
                        Surface(
                            shape = padShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .weight(1f)
                                .pressScale(interactionSource, pressedScale = 0.92f)
                                .clip(padShape)
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null,
                                    onClick = { haptics.perform(pad.event) },
                                ),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = pad.icon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp),
                                )
                                Text(
                                    text = pad.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun SpringRaceTrack(
    label: String,
    progress: Float,
    pillColor: androidx.compose.ui.graphics.Color,
    pillContentColor: androidx.compose.ui.graphics.Color,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        translationX = progress * 170f * density
                    }
                    .size(width = 52.dp, height = 26.dp)
                    .clip(CircleShape)
                    .background(pillColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Animation,
                    contentDescription = null,
                    tint = pillContentColor,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}
