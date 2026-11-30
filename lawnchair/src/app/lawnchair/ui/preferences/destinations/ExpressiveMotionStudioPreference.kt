@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
)

package app.lawnchair.ui.preferences.destinations

import androidx.compose.animation.core.Animatable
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
import app.lawnchair.ui.expressive.ExpressiveShapes
import app.lawnchair.ui.expressive.LocalExpressiveHaptics
import app.lawnchair.ui.expressive.LocalExpressiveMotion
import app.lawnchair.ui.expressive.SmoothRoundedShape
import app.lawnchair.ui.expressive.WaveSlider
import app.lawnchair.ui.expressive.pressScale
import app.lawnchair.ui.expressive.rememberExpressiveSettingsStore
import app.lawnchair.ui.preferences.components.layout.PreferenceLayout
import kotlin.math.roundToInt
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
 * Real Motion & Haptics Playground:
 * - Spring Stiffness & Bounce sliders live-wired into [ExpressiveMotion] across the app
 * - Reduced Motion toggle & Haptic intensity preset
 * - 6-pad real waveform haptic test pad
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

    val bounceOffset = remember { Animatable(0f) }
    val bounceScaleAnim = remember { Animatable(1f) }
    var toggledRight by remember { mutableStateOf(false) }

    PreferenceLayout(
        label = "Motion & Haptics",
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Live Spring Physics Playground Stage
        Surface(
            shape = ExpressiveShapes.Hero,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(ExpressiveShapes.Hero)
                .clickable {
                    haptics.perform(ExpressiveHapticEvent.MEDIUM)
                    toggledRight = !toggledRight
                    val targetX = if (toggledRight) 56f else -56f
                    scope.launch {
                        bounceScaleAnim.snapTo(0.86f)
                        launch {
                            bounceOffset.animateTo(
                                targetValue = targetX,
                                animationSpec = motion.spatial(),
                            )
                        }
                        launch {
                            bounceScaleAnim.animateTo(
                                targetValue = 1f,
                                animationSpec = motion.spatialFast(),
                            )
                        }
                    }
                },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .graphicsLayer {
                            translationX = bounceOffset.value * density
                            scaleX = bounceScaleAnim.value
                            scaleY = bounceScaleAnim.value
                        }
                        .clip(SmoothRoundedShape(24.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Animation,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(32.dp),
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Tap Stage to Feel Live Springs",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Stiffness ${(settings.springStiffnessScale * 100f).roundToInt()}% · Bounce ${(settings.springBounceScale * 100f).roundToInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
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
                        text = "Spring Stiffness",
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
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Spring Bounce",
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
                    onValueChangeFinished = { haptics.perform(ExpressiveHapticEvent.LIGHT) },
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

        // Real UI Sound Effects Toggle Card (plays real AudioManager tactile clicks)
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

        // Haptic Intensity Preset Card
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
                    text = "Haptic Feel",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Scales custom waveform haptics across every control",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                ExpressiveConnectedButtonGroup(
                    options = MotionHapticPresets,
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
