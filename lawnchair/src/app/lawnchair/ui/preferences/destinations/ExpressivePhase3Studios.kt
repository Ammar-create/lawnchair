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
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.TabletAndroid
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.lawnchair.ui.expressive.CookieHorizontalSlider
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
import app.lawnchair.ui.expressive.LocalExpressiveHaptics
import app.lawnchair.ui.expressive.SmoothRoundedShape
import app.lawnchair.ui.expressive.WaveSlider
import app.lawnchair.ui.expressive.expressiveEntrance
import app.lawnchair.ui.expressive.pressScale
import app.lawnchair.ui.expressive.rememberExpressiveSettingsStore
import app.lawnchair.ui.preferences.LocalNavController
import app.lawnchair.ui.preferences.components.WallpaperPreview
import app.lawnchair.ui.preferences.components.WithWallpaper
import app.lawnchair.ui.preferences.components.layout.PreferenceLayout
import app.lawnchair.ui.preferences.navigation.AppDrawer
import app.lawnchair.ui.preferences.navigation.Gestures
import app.lawnchair.ui.preferences.navigation.Quickstep
import app.lawnchair.ui.preferences.navigation.Smartspace
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private val Phase3HapticPresetOptions = listOf(
    ExpressiveHapticPreset.OFF,
    ExpressiveHapticPreset.SUBTLE_TICK,
    ExpressiveHapticPreset.ORION_WAVEFORM,
    ExpressiveHapticPreset.HEAVY_EXPRESSIVE,
)

private val SmartspaceStyleOptions = listOf("pill", "editorial", "compact")
private val DrawerLayoutOptions = listOf("grid", "list", "categorized", "paged")
private val EdgeSideOptions = listOf("left", "right")

private data class HapticPadSpec(
    val label: String,
    val detail: String,
    val event: ExpressiveHapticEvent,
    val icon: ImageVector,
)

private val HapticTestPads = listOf(
    HapticPadSpec("Selection", "30ms tick", ExpressiveHapticEvent.SELECTION, Icons.Rounded.TouchApp),
    HapticPadSpec("Light", "Soft tap", ExpressiveHapticEvent.LIGHT, Icons.Rounded.AutoAwesome),
    HapticPadSpec("Medium", "Crisp thud", ExpressiveHapticEvent.MEDIUM, Icons.Rounded.Vibration),
    HapticPadSpec("Heavy", "Deep pulse", ExpressiveHapticEvent.HEAVY, Icons.Rounded.Bolt),
    HapticPadSpec("Success", "Double beat", ExpressiveHapticEvent.SUCCESS, Icons.Rounded.CheckCircle),
    HapticPadSpec("Drag Snap", "Detent click", ExpressiveHapticEvent.DRAG_SNAP, Icons.Rounded.DragIndicator),
)

// ============================================================================
// Sub-Hub 3 — Motion & Haptics Playground
// ============================================================================

@Composable
fun ExpressiveMotionStudioPreference(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val store = rememberExpressiveSettingsStore()
    val settings by store.state.collectAsStateWithLifecycle()
    val haptics = LocalExpressiveHaptics.current
    val rowSurfaceColor = phase3CardColor()

    PreferenceLayout(
        label = "Motion & Haptics",
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SpringPlaygroundCard(
            stiffnessScale = settings.springStiffnessScale,
            bounceScale = settings.springBounceScale,
            reducedMotion = settings.reducedMotion,
            onTapStage = { haptics.perform(ExpressiveHapticEvent.LIGHT) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .expressiveEntrance(index = 0),
        )

        Phase3SectionCard(
            title = "Spring Physics",
            subtitle = "Tune stiffness and bounce globally across expressive launcher transitions",
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .expressiveEntrance(index = 1),
        ) {
            SliderHeaderRow(
                label = "Spring Stiffness",
                valueLabel = "${String.format(Locale.US, "%.2f", settings.springStiffnessScale)}×",
            )
            CookieHorizontalSlider(
                value = settings.springStiffnessScale,
                onValueChange = { store.setSpringStiffnessScale(it) },
                valueRange = 0.6f..1.5f,
                centerSnapValue = 1.0f,
                onDetentSnap = { haptics.perform(ExpressiveHapticEvent.DRAG_SNAP) },
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(6.dp))

            SliderHeaderRow(
                label = "Spring Bounce",
                valueLabel = "${String.format(Locale.US, "%.2f", settings.springBounceScale)}×",
            )
            WaveSlider(
                value = settings.springBounceScale,
                onValueChange = { store.setSpringBounceScale(it) },
                valueRange = 0.5f..1.4f,
                isActive = !settings.reducedMotion,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .expressiveEntrance(index = 2),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            ExpressiveGroupedRow(
                title = "Reduced Motion",
                subtitle = "Replace spatial springs with instant snaps while preserving subtle fades",
                position = ExpressiveGroupPosition.First,
                containerColor = rowSurfaceColor,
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

            ExpressiveGroupedRow(
                title = "UI Sound Effects",
                subtitle = "Play soft tactile audio cues alongside expressive interactions",
                position = ExpressiveGroupPosition.Last,
                containerColor = rowSurfaceColor,
                leadingIcon = Icons.Rounded.VolumeUp,
                onClick = {
                    val next = !settings.uiSoundEffects
                    haptics.perform(
                        if (next) ExpressiveHapticEvent.TOGGLE_ON else ExpressiveHapticEvent.TOGGLE_OFF,
                    )
                    store.setUiSoundEffects(next)
                },
                trailingContent = {
                    ExpressiveAnimatedSwitch(
                        checked = settings.uiSoundEffects,
                        onCheckedChange = { enabled ->
                            haptics.perform(
                                if (enabled) ExpressiveHapticEvent.TOGGLE_ON else ExpressiveHapticEvent.TOGGLE_OFF,
                            )
                            store.setUiSoundEffects(enabled)
                        },
                    )
                },
            )
        }

        Phase3SectionCard(
            title = "Waveform Haptic Test Pad",
            subtitle = "Choose haptic intensity and tap any pad to feel the live custom waveform",
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .expressiveEntrance(index = 3),
        ) {
            ExpressiveConnectedButtonGroup(
                options = Phase3HapticPresetOptions,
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

            Spacer(modifier = Modifier.height(6.dp))

            var activePadIndex by remember { mutableIntStateOf(-1) }
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                HapticTestPads.chunked(3).forEachIndexed { rowIndex, rowPads ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        rowPads.forEachIndexed { colIndex, pad ->
                            val padIndex = rowIndex * 3 + colIndex
                            HapticPadButton(
                                spec = pad,
                                isHighlighted = activePadIndex == padIndex,
                                onClick = {
                                    activePadIndex = padIndex
                                    haptics.perform(pad.event)
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpringPlaygroundCard(
    stiffnessScale: Float,
    bounceScale: Float,
    reducedMotion: Boolean,
    onTapStage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.5f
    val scope = rememberCoroutineScope()

    val computedDamping = (1.15f - bounceScale * 0.5f).coerceIn(0.32f, 0.95f)
    val computedStiffness = (380f * stiffnessScale).coerceIn(180f, 900f)

    var anchoredRight by remember { mutableStateOf(false) }
    val progress = remember { Animatable(0f) }
    val popScale = remember { Animatable(1f) }
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        modifier = modifier,
        shape = ExpressiveShapes.Hero,
        color = if (isDark) colorScheme.surfaceContainerLow else colorScheme.surfaceContainerLowest,
        border = if (isDark) null else BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.28f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = {
                        onTapStage()
                        val nextTarget = if (anchoredRight) 0f else 1f
                        anchoredRight = !anchoredRight
                        val moveSpec = if (reducedMotion) {
                            snap()
                        } else {
                            spring<Float>(
                                dampingRatio = computedDamping,
                                stiffness = computedStiffness,
                            )
                        }
                        val scaleSpec = if (reducedMotion) {
                            snap()
                        } else {
                            spring<Float>(
                                dampingRatio = computedDamping,
                                stiffness = computedStiffness * 1.1f,
                            )
                        }
                        scope.launch {
                            progress.animateTo(targetValue = nextTarget, animationSpec = moveSpec)
                        }
                        scope.launch {
                            popScale.snapTo(1.18f)
                            popScale.animateTo(targetValue = 1f, animationSpec = scaleSpec)
                        }
                    },
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Spring Playground",
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        color = colorScheme.onSurface,
                    )
                    Text(
                        text = "Tap anywhere on the stage to test live spring bounce",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                }
                Phase3Badge(
                    text = if (reducedMotion) "Snap" else "${computedStiffness.roundToInt()} stf",
                )
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(86.dp)
                    .clip(SmoothRoundedShape(24.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                colorScheme.primaryContainer.copy(alpha = if (isDark) 0.36f else 0.52f),
                                colorScheme.tertiaryContainer.copy(alpha = if (isDark) 0.36f else 0.52f),
                            ),
                        ),
                    )
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                val pillWidth = 104.dp
                val travelPx = with(LocalDensity.current) {
                    (maxWidth - pillWidth).coerceAtLeast(0.dp).toPx()
                }
                val offsetX = (progress.value * travelPx).roundToInt()

                Surface(
                    modifier = Modifier
                        .offset { IntOffset(x = offsetX, y = 0) }
                        .width(pillWidth)
                        .height(52.dp)
                        .graphicsLayer {
                            scaleX = popScale.value
                            scaleY = popScale.value
                        },
                    shape = SmoothRoundedShape(20.dp),
                    color = colorScheme.primary,
                    contentColor = colorScheme.onPrimary,
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Bounce",
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            maxLines = 1,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Phase3Badge(
                    text = "Damping ${String.format(Locale.US, "%.2f", computedDamping)}",
                )
                Phase3Badge(
                    text = "Stiffness ${computedStiffness.roundToInt()}",
                )
            }
        }
    }
}

@Composable
private fun HapticPadButton(
    spec: HapticPadSpec,
    isHighlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val containerColor by animateColorAsState(
        targetValue = if (isHighlighted) {
            colorScheme.primaryContainer
        } else {
            colorScheme.surfaceContainerHigh
        },
        animationSpec = tween(160),
        label = "HapticPadContainer",
    )
    val contentColor by animateColorAsState(
        targetValue = if (isHighlighted) {
            colorScheme.onPrimaryContainer
        } else {
            colorScheme.onSurface
        },
        animationSpec = tween(160),
        label = "HapticPadContent",
    )

    Surface(
        modifier = modifier
            .height(82.dp)
            .pressScale(interactionSource = interactionSource, pressedScale = 0.94f)
            .clip(SmoothRoundedShape(20.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        shape = SmoothRoundedShape(20.dp),
        color = containerColor,
        contentColor = contentColor,
        border = if (isHighlighted) {
            BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.45f))
        } else {
            null
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = spec.icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = spec.label,
                style = MaterialTheme.typography.labelMediumEmphasized,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = spec.detail,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.72f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

// ============================================================================
// Sub-Hub 4 — Smartspace & Widgets
// ============================================================================

@Composable
fun ExpressiveSmartspaceStudioPreference(
    modifier: Modifier = Modifier,
) {
    val store = rememberExpressiveSettingsStore()
    val settings by store.state.collectAsStateWithLifecycle()
    val haptics = LocalExpressiveHaptics.current
    val navController = LocalNavController.current
    val rowSurfaceColor = phase3CardColor()

    PreferenceLayout(
        label = "Smartspace & Widgets",
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        WithWallpaper(displayWallpaperButton = false) { wallpaper ->
            SmartspaceHeroStage(
                wallpaper = wallpaper,
                smartspaceStyle = settings.heroSmartspaceStyle,
                stackedWidgetsEnabled = settings.stackedWidgetsEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .expressiveEntrance(index = 0),
            )
        }

        Phase3SectionCard(
            title = "Hero Smartspace Style",
            subtitle = "Morph the home screen At a Glance header between Pill, Editorial, and Compact",
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .expressiveEntrance(index = 1),
        ) {
            val selectedStyle = settings.heroSmartspaceStyle.takeIf { it in SmartspaceStyleOptions } ?: "pill"
            ExpressiveConnectedButtonGroup(
                options = SmartspaceStyleOptions,
                selectedOption = selectedStyle,
                onOptionSelected = { style ->
                    haptics.perform(ExpressiveHapticEvent.SELECTION)
                    store.setHeroSmartspaceStyle(style)
                },
                label = { style ->
                    when (style) {
                        "editorial" -> "Editorial"
                        "compact" -> "Compact"
                        else -> "Pill"
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .expressiveEntrance(index = 2),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            ExpressiveGroupedRow(
                title = "Stacked Widgets",
                subtitle = "Swipe vertically through layered widgets inside a single home screen slot",
                position = ExpressiveGroupPosition.First,
                containerColor = rowSurfaceColor,
                leadingIcon = Icons.Rounded.Layers,
                onClick = {
                    val next = !settings.stackedWidgetsEnabled
                    haptics.perform(
                        if (next) ExpressiveHapticEvent.TOGGLE_ON else ExpressiveHapticEvent.TOGGLE_OFF,
                    )
                    store.setStackedWidgetsEnabled(next)
                },
                trailingContent = {
                    ExpressiveAnimatedSwitch(
                        checked = settings.stackedWidgetsEnabled,
                        onCheckedChange = { enabled ->
                            haptics.perform(
                                if (enabled) ExpressiveHapticEvent.TOGGLE_ON else ExpressiveHapticEvent.TOGGLE_OFF,
                            )
                            store.setStackedWidgetsEnabled(enabled)
                        },
                    )
                },
            )

            ExpressiveGroupedRow(
                title = "Per-Icon Swipe Actions",
                subtitle = "Trigger secondary shortcuts by swiping up on individual home screen icons",
                position = ExpressiveGroupPosition.Last,
                containerColor = rowSurfaceColor,
                leadingIcon = Icons.Rounded.Swipe,
                onClick = {
                    val next = !settings.perIconSwipeActions
                    haptics.perform(
                        if (next) ExpressiveHapticEvent.TOGGLE_ON else ExpressiveHapticEvent.TOGGLE_OFF,
                    )
                    store.setPerIconSwipeActions(next)
                },
                trailingContent = {
                    ExpressiveAnimatedSwitch(
                        checked = settings.perIconSwipeActions,
                        onCheckedChange = { enabled ->
                            haptics.perform(
                                if (enabled) ExpressiveHapticEvent.TOGGLE_ON else ExpressiveHapticEvent.TOGGLE_OFF,
                            )
                            store.setPerIconSwipeActions(enabled)
                        },
                    )
                },
            )
        }

        ExpressivePrimaryButton(
            text = "Open Native Smartspace Settings",
            icon = Icons.Rounded.Tune,
            onClick = {
                haptics.perform(ExpressiveHapticEvent.MEDIUM)
                navController.navigate(Smartspace)
            },
            size = ExpressivePrimaryButtonSize.Medium,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .expressiveEntrance(index = 3),
        )
    }
}

@Composable
private fun SmartspaceHeroStage(
    wallpaper: Drawable?,
    smartspaceStyle: String,
    stackedWidgetsEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .height(236.dp)
            .clip(ExpressiveShapes.Hero)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        colorScheme.primaryContainer,
                        colorScheme.secondaryContainer,
                        colorScheme.tertiaryContainer,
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
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            colorScheme.scrim.copy(alpha = 0.22f),
                            colorScheme.scrim.copy(alpha = 0.42f),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            AnimatedContent(
                targetState = smartspaceStyle,
                transitionSpec = {
                    (fadeIn(tween(220)) + scaleIn(initialScale = 0.94f, animationSpec = spring(0.7f, 500f))) togetherWith
                        (fadeOut(tween(140)) + scaleOut(targetScale = 0.96f))
                },
                label = "SmartspaceStyleMorph",
            ) { style ->
                when (style) {
                    "editorial" -> {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "MONDAY · NOV 30",
                                style = MaterialTheme.typography.labelSmallEmphasized,
                                color = Color.White.copy(alpha = 0.85f),
                            )
                            Text(
                                text = "72°F Sunny",
                                style = MaterialTheme.typography.headlineSmallEmphasized,
                                color = Color.White,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarToday,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.9f),
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "Design Review · 10:30 AM",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.92f),
                                )
                            }
                        }
                    }

                    "compact" -> {
                        Surface(
                            shape = SmoothRoundedShape(16.dp),
                            color = colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.35f)),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WbSunny,
                                        contentDescription = null,
                                        tint = colorScheme.primary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "Mon 30 · 72°F",
                                        style = MaterialTheme.typography.labelLargeEmphasized,
                                        color = colorScheme.onSurface,
                                    )
                                }
                                Text(
                                    text = "2 events",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    else -> {
                        Surface(
                            shape = ExpressiveShapes.Pill,
                            color = colorScheme.surfaceContainerHigh.copy(alpha = 0.94f),
                            border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.4f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WbSunny,
                                        contentDescription = null,
                                        tint = colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Column {
                                    Text(
                                        text = "72°F · Clear Skies",
                                        style = MaterialTheme.typography.titleSmallEmphasized,
                                        color = colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "Mon, Nov 30 · Design Review at 10:30",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Miniature widget stack indicator
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.BottomCenter,
            ) {
                if (stackedWidgetsEnabled) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .height(44.dp)
                            .offset(y = (-8).dp),
                        shape = SmoothRoundedShape(18.dp),
                        color = colorScheme.surfaceContainer.copy(alpha = 0.62f),
                    ) {}
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = SmoothRoundedShape(20.dp),
                    color = colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.35f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Layers,
                                contentDescription = null,
                                tint = colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = if (stackedWidgetsEnabled) "Widget Stack · 3 cards" else "Single Widget Slot",
                                style = MaterialTheme.typography.labelLargeEmphasized,
                                color = colorScheme.onSurface,
                            )
                        }
                        if (stackedWidgetsEnabled) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(colorScheme.primary),
                                )
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(colorScheme.outlineVariant),
                                )
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(colorScheme.outlineVariant),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// Sub-Hub 5 — Drawer & Spotlight
// ============================================================================

@Composable
fun ExpressiveDrawerStudioPreference(
    modifier: Modifier = Modifier,
) {
    val store = rememberExpressiveSettingsStore()
    val settings by store.state.collectAsStateWithLifecycle()
    val haptics = LocalExpressiveHaptics.current
    val navController = LocalNavController.current
    val rowSurfaceColor = phase3CardColor()

    PreferenceLayout(
        label = "Drawer & Spotlight",
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        DrawerPreviewHeroCard(
            layoutStyle = settings.drawerLayoutStyle,
            fuzzySearch = settings.spotlightFuzzySearch,
            quickActions = settings.spotlightQuickActions,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .expressiveEntrance(index = 0),
        )

        Phase3SectionCard(
            title = "App Drawer Layout",
            subtitle = "Switch between Grid, List, Categorized, and Paged app browsing modes",
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .expressiveEntrance(index = 1),
        ) {
            val selectedLayout = settings.drawerLayoutStyle.takeIf { it in DrawerLayoutOptions } ?: "grid"
            ExpressiveConnectedButtonGroup(
                options = DrawerLayoutOptions,
                selectedOption = selectedLayout,
                onOptionSelected = { layout ->
                    haptics.perform(ExpressiveHapticEvent.SELECTION)
                    store.setDrawerLayoutStyle(layout)
                },
                label = { layout ->
                    when (layout) {
                        "list" -> "List"
                        "categorized" -> "Categorized"
                        "paged" -> "Paged"
                        else -> "Grid"
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .expressiveEntrance(index = 2),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            ExpressiveGroupedRow(
                title = "Spotlight Fuzzy Search",
                subtitle = "Match apps and shortcuts even with typos or partial initials",
                position = ExpressiveGroupPosition.First,
                containerColor = rowSurfaceColor,
                leadingIcon = Icons.Rounded.Search,
                onClick = {
                    val next = !settings.spotlightFuzzySearch
                    haptics.perform(
                        if (next) ExpressiveHapticEvent.TOGGLE_ON else ExpressiveHapticEvent.TOGGLE_OFF,
                    )
                    store.setSpotlightFuzzySearch(next)
                },
                trailingContent = {
                    ExpressiveAnimatedSwitch(
                        checked = settings.spotlightFuzzySearch,
                        onCheckedChange = { enabled ->
                            haptics.perform(
                                if (enabled) ExpressiveHapticEvent.TOGGLE_ON else ExpressiveHapticEvent.TOGGLE_OFF,
                            )
                            store.setSpotlightFuzzySearch(enabled)
                        },
                    )
                },
            )

            ExpressiveGroupedRow(
                title = "Spotlight Quick Actions",
                subtitle = "Show instant toggles, calculator results, and app shortcuts inline",
                position = ExpressiveGroupPosition.Last,
                containerColor = rowSurfaceColor,
                leadingIcon = Icons.Rounded.Bolt,
                onClick = {
                    val next = !settings.spotlightQuickActions
                    haptics.perform(
                        if (next) ExpressiveHapticEvent.TOGGLE_ON else ExpressiveHapticEvent.TOGGLE_OFF,
                    )
                    store.setSpotlightQuickActions(next)
                },
                trailingContent = {
                    ExpressiveAnimatedSwitch(
                        checked = settings.spotlightQuickActions,
                        onCheckedChange = { enabled ->
                            haptics.perform(
                                if (enabled) ExpressiveHapticEvent.TOGGLE_ON else ExpressiveHapticEvent.TOGGLE_OFF,
                            )
                            store.setSpotlightQuickActions(enabled)
                        },
                    )
                },
            )
        }

        ExpressivePrimaryButton(
            text = "Open Native App Drawer Settings",
            icon = Icons.Rounded.Apps,
            onClick = {
                haptics.perform(ExpressiveHapticEvent.MEDIUM)
                navController.navigate(AppDrawer)
            },
            size = ExpressivePrimaryButtonSize.Medium,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .expressiveEntrance(index = 3),
        )
    }
}

@Composable
private fun DrawerPreviewHeroCard(
    layoutStyle: String,
    fuzzySearch: Boolean,
    quickActions: Boolean,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.5f

    Surface(
        modifier = modifier,
        shape = ExpressiveShapes.Hero,
        color = if (isDark) colorScheme.surfaceContainerLow else colorScheme.surfaceContainerLowest,
        border = if (isDark) null else BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.28f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Miniature Phone Frame
            Surface(
                modifier = Modifier
                    .width(214.dp)
                    .height(238.dp),
                shape = SmoothRoundedShape(28.dp),
                color = colorScheme.surfaceContainerHigh,
                border = BorderStroke(2.dp, colorScheme.outlineVariant.copy(alpha = 0.55f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // Mini Spotlight Search Pill
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp),
                        shape = ExpressiveShapes.Pill,
                        color = colorScheme.surfaceContainerLowest,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = colorScheme.primary,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = if (fuzzySearch) "Fuzzy Spotlight" else "Search apps",
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    if (quickActions) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            repeat(3) { idx ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(14.dp)
                                        .clip(ExpressiveShapes.Pill)
                                        .background(
                                            when (idx) {
                                                0 -> colorScheme.primaryContainer
                                                1 -> colorScheme.secondaryContainer
                                                else -> colorScheme.tertiaryContainer
                                            },
                                        ),
                                )
                            }
                        }
                    }

                    // Live Animated Drawer Layout Preview
                    AnimatedContent(
                        targetState = layoutStyle,
                        transitionSpec = {
                            (fadeIn(tween(200)) + scaleIn(initialScale = 0.94f)) togetherWith
                                (fadeOut(tween(130)) + scaleOut(targetScale = 0.96f))
                        },
                        modifier = Modifier.weight(1f),
                        label = "DrawerLayoutPreview",
                    ) { style ->
                        val tileColors = listOf(
                            colorScheme.primaryContainer,
                            colorScheme.secondaryContainer,
                            colorScheme.tertiaryContainer,
                            colorScheme.primary.copy(alpha = 0.28f),
                        )
                        when (style) {
                            "list" -> {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    repeat(4) { row ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(22.dp)
                                                    .clip(SmoothRoundedShape(8.dp))
                                                    .background(tileColors[row % tileColors.size]),
                                            )
                                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                Box(
                                                    modifier = Modifier
                                                        .width(86.dp)
                                                        .height(6.dp)
                                                        .clip(ExpressiveShapes.Pill)
                                                        .background(colorScheme.onSurface.copy(alpha = 0.3f)),
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .width(52.dp)
                                                        .height(4.dp)
                                                        .clip(ExpressiveShapes.Pill)
                                                        .background(colorScheme.onSurfaceVariant.copy(alpha = 0.22f)),
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            "categorized" -> {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    repeat(2) { r ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            repeat(2) { c ->
                                                Surface(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .fillMaxHeight(),
                                                    shape = SmoothRoundedShape(14.dp),
                                                    color = colorScheme.surfaceContainer,
                                                ) {
                                                    Column(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .padding(8.dp),
                                                        verticalArrangement = Arrangement.SpaceBetween,
                                                    ) {
                                                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(16.dp)
                                                                    .clip(SmoothRoundedShape(6.dp))
                                                                    .background(tileColors[(r * 2 + c) % tileColors.size]),
                                                            )
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(16.dp)
                                                                    .clip(SmoothRoundedShape(6.dp))
                                                                    .background(tileColors[(r * 2 + c + 1) % tileColors.size]),
                                                            )
                                                        }
                                                        Box(
                                                            modifier = Modifier
                                                                .width(38.dp)
                                                                .height(4.dp)
                                                                .clip(ExpressiveShapes.Pill)
                                                                .background(colorScheme.onSurfaceVariant.copy(alpha = 0.35f)),
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            "paged" -> {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.SpaceBetween,
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        repeat(2) { r ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceEvenly,
                                            ) {
                                                repeat(3) { c ->
                                                    Box(
                                                        modifier = Modifier
                                                            .size(34.dp)
                                                            .clip(SmoothRoundedShape(11.dp))
                                                            .background(tileColors[(r * 3 + c) % tileColors.size]),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(14.dp)
                                                .height(5.dp)
                                                .clip(ExpressiveShapes.Pill)
                                                .background(colorScheme.primary),
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(colorScheme.outlineVariant),
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(colorScheme.outlineVariant),
                                        )
                                    }
                                }
                            }

                            else -> {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    repeat(3) { r ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            repeat(4) { c ->
                                                Box(
                                                    modifier = Modifier
                                                        .size(28.dp)
                                                        .clip(SmoothRoundedShape(9.dp))
                                                        .background(tileColors[(r + c) % tileColors.size]),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            val styleTitle = when (layoutStyle) {
                "list" -> "Alphabetical List View"
                "categorized" -> "Smart Categorized Folders"
                "paged" -> "Horizontal Paged Grid"
                else -> "Vertical Expressive Grid"
            }
            Text(
                text = styleTitle,
                style = MaterialTheme.typography.titleSmallEmphasized,
                color = colorScheme.onSurface,
            )
        }
    }
}

// ============================================================================
// Sub-Hub 6 — Edge Panel & Gestures
// ============================================================================

@Composable
fun ExpressiveEdgeStudioPreference(
    modifier: Modifier = Modifier,
) {
    val store = rememberExpressiveSettingsStore()
    val settings by store.state.collectAsStateWithLifecycle()
    val haptics = LocalExpressiveHaptics.current
    val navController = LocalNavController.current
    val rowSurfaceColor = phase3CardColor()

    PreferenceLayout(
        label = "Edge Panel & Gestures",
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        EdgePanelPreviewCard(
            enabled = settings.edgePanelEnabled,
            side = settings.edgePanelSide,
            triggerWidthDp = settings.edgePanelTriggerWidthDp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .expressiveEntrance(index = 0),
        )

        ExpressiveGroupedRow(
            title = "Enable Edge Panel",
            subtitle = "Swipe from the screen edge for instant pinned apps and tools",
            position = ExpressiveGroupPosition.Single,
            containerColor = rowSurfaceColor,
            leadingIcon = Icons.Rounded.TouchApp,
            onClick = {
                val next = !settings.edgePanelEnabled
                haptics.perform(
                    if (next) ExpressiveHapticEvent.TOGGLE_ON else ExpressiveHapticEvent.TOGGLE_OFF,
                )
                store.setEdgePanelEnabled(next)
            },
            trailingContent = {
                ExpressiveAnimatedSwitch(
                    checked = settings.edgePanelEnabled,
                    onCheckedChange = { enabled ->
                        haptics.perform(
                            if (enabled) ExpressiveHapticEvent.TOGGLE_ON else ExpressiveHapticEvent.TOGGLE_OFF,
                        )
                        store.setEdgePanelEnabled(enabled)
                    },
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .expressiveEntrance(index = 1),
        )

        Phase3SectionCard(
            title = "Edge Handle Placement & Width",
            subtitle = "Choose which display edge anchors the handle and tune its touch zone",
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .expressiveEntrance(index = 2),
        ) {
            val selectedSide = settings.edgePanelSide.takeIf { it in EdgeSideOptions } ?: "right"
            ExpressiveConnectedButtonGroup(
                options = EdgeSideOptions,
                selectedOption = selectedSide,
                enabled = settings.edgePanelEnabled,
                onOptionSelected = { side ->
                    haptics.perform(ExpressiveHapticEvent.SELECTION)
                    store.setEdgePanelSide(side)
                },
                label = { side ->
                    if (side == "left") "Left" else "Right"
                },
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(8.dp))

            SliderHeaderRow(
                label = "Trigger Width",
                valueLabel = "${settings.edgePanelTriggerWidthDp.roundToInt()} dp",
            )
            WaveSlider(
                value = settings.edgePanelTriggerWidthDp,
                onValueChange = { store.setEdgePanelTriggerWidthDp(it) },
                valueRange = 16f..40f,
                enabled = settings.edgePanelEnabled,
                isActive = settings.edgePanelEnabled,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        ExpressivePrimaryButton(
            text = "Open Native Gestures Settings",
            icon = Icons.Rounded.Swipe,
            onClick = {
                haptics.perform(ExpressiveHapticEvent.MEDIUM)
                navController.navigate(Gestures)
            },
            size = ExpressivePrimaryButtonSize.Medium,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .expressiveEntrance(index = 3),
        )
    }
}

@Composable
private fun EdgePanelPreviewCard(
    enabled: Boolean,
    side: String,
    triggerWidthDp: Float,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.5f
    val isLeft = side == "left"

    val animatedHandleWidth by animateDpAsState(
        targetValue = (triggerWidthDp * 0.42f).coerceIn(6f, 18f).dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "EdgeHandleWidth",
    )
    val animatedHandleAlpha by animateFloatAsState(
        targetValue = if (enabled) 1f else 0.25f,
        animationSpec = tween(180),
        label = "EdgeHandleAlpha",
    )

    Surface(
        modifier = modifier,
        shape = ExpressiveShapes.Hero,
        color = if (isDark) colorScheme.surfaceContainerLow else colorScheme.surfaceContainerLowest,
        border = if (isDark) null else BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.28f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                modifier = Modifier
                    .width(196.dp)
                    .height(216.dp),
                shape = SmoothRoundedShape(28.dp),
                color = colorScheme.surfaceContainerHigh,
                border = BorderStroke(2.dp, colorScheme.outlineVariant.copy(alpha = 0.55f)),
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Subtle miniature home screen icons
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        repeat(3) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                repeat(3) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(SmoothRoundedShape(8.dp))
                                            .background(colorScheme.surfaceContainerHighest),
                                    )
                                }
                            }
                        }
                    }

                    // Glowing Edge Trigger Handle
                    Box(
                        modifier = Modifier
                            .align(if (isLeft) Alignment.CenterStart else Alignment.CenterEnd)
                            .width(animatedHandleWidth + 10.dp)
                            .height(92.dp)
                            .graphicsLayer { alpha = animatedHandleAlpha }
                            .background(
                                Brush.horizontalGradient(
                                    colors = if (isLeft) {
                                        listOf(
                                            colorScheme.primary.copy(alpha = 0.36f),
                                            Color.Transparent,
                                        )
                                    } else {
                                        listOf(
                                            Color.Transparent,
                                            colorScheme.primary.copy(alpha = 0.36f),
                                        )
                                    },
                                ),
                            ),
                        contentAlignment = if (isLeft) Alignment.CenterStart else Alignment.CenterEnd,
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .width((animatedHandleWidth * 0.45f).coerceAtLeast(4.dp))
                                .height(64.dp)
                                .clip(ExpressiveShapes.Pill)
                                .background(colorScheme.primary),
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Phase3Badge(
                    text = if (enabled) {
                        "${if (isLeft) "Left" else "Right"} Edge"
                    } else {
                        "Disabled"
                    },
                )
                Phase3Badge(
                    text = "${triggerWidthDp.roundToInt()} dp zone",
                )
            }
        }
    }
}

// ============================================================================
// Sub-Hub 7 — Tablet, Foldable & QuickStep
// ============================================================================

@Composable
fun ExpressiveTabletStudioPreference(
    modifier: Modifier = Modifier,
) {
    val store = rememberExpressiveSettingsStore()
    val settings by store.state.collectAsStateWithLifecycle()
    val haptics = LocalExpressiveHaptics.current
    val navController = LocalNavController.current
    val rowSurfaceColor = phase3CardColor()

    PreferenceLayout(
        label = "Tablet & QuickStep",
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        TabletQuickStepPreviewCard(
            dualColumnDock = settings.tabletDualColumnDock,
            blurIntensity = settings.quickstepBlurIntensity,
            cardCornerScale = settings.quickstepCardCornerScale,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .expressiveEntrance(index = 0),
        )

        ExpressiveGroupedRow(
            title = "Tablet Dual-Column Dock",
            subtitle = "Split pinned favorites and recent apps into paired taskbar columns on large screens",
            position = ExpressiveGroupPosition.Single,
            containerColor = rowSurfaceColor,
            leadingIcon = Icons.Rounded.TabletAndroid,
            onClick = {
                val next = !settings.tabletDualColumnDock
                haptics.perform(
                    if (next) ExpressiveHapticEvent.TOGGLE_ON else ExpressiveHapticEvent.TOGGLE_OFF,
                )
                store.setTabletDualColumnDock(next)
            },
            trailingContent = {
                ExpressiveAnimatedSwitch(
                    checked = settings.tabletDualColumnDock,
                    onCheckedChange = { enabled ->
                        haptics.perform(
                            if (enabled) ExpressiveHapticEvent.TOGGLE_ON else ExpressiveHapticEvent.TOGGLE_OFF,
                        )
                        store.setTabletDualColumnDock(enabled)
                    },
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .expressiveEntrance(index = 1),
        )

        Phase3SectionCard(
            title = "QuickStep Recents Surfaces",
            subtitle = "Refine overview backdrop blur intensity and task card corner curvature",
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .expressiveEntrance(index = 2),
        ) {
            SliderHeaderRow(
                label = "QuickStep Blur Intensity",
                valueLabel = "${(settings.quickstepBlurIntensity * 100f).roundToInt()}%",
            )
            WaveSlider(
                value = settings.quickstepBlurIntensity,
                onValueChange = { store.setQuickstepBlurIntensity(it) },
                valueRange = 0f..1f,
                isActive = settings.quickstepBlurIntensity > 0.02f,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(8.dp))

            SliderHeaderRow(
                label = "Recents Card Roundness",
                valueLabel = "${String.format(Locale.US, "%.2f", settings.quickstepCardCornerScale)}×",
            )
            CookieHorizontalSlider(
                value = settings.quickstepCardCornerScale,
                onValueChange = { store.setQuickstepCardCornerScale(it) },
                valueRange = 0.5f..1.5f,
                centerSnapValue = 1.0f,
                onDetentSnap = { haptics.perform(ExpressiveHapticEvent.DRAG_SNAP) },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        ExpressivePrimaryButton(
            text = "Open Native QuickStep Settings",
            icon = Icons.Rounded.ViewCarousel,
            onClick = {
                haptics.perform(ExpressiveHapticEvent.MEDIUM)
                navController.navigate(Quickstep)
            },
            size = ExpressivePrimaryButtonSize.Medium,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .expressiveEntrance(index = 3),
        )
    }
}

@Composable
private fun TabletQuickStepPreviewCard(
    dualColumnDock: Boolean,
    blurIntensity: Float,
    cardCornerScale: Float,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.5f
    val animatedCorner by animateDpAsState(
        targetValue = (18f * cardCornerScale).coerceIn(8f, 28f).dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "RecentsCardCorner",
    )
    val recentsCardShape = RoundedCornerShape(animatedCorner)

    Surface(
        modifier = modifier,
        shape = ExpressiveShapes.Hero,
        color = if (isDark) colorScheme.surfaceContainerLow else colorScheme.surfaceContainerLowest,
        border = if (isDark) null else BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.28f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Miniature Landscape Tablet Frame
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(192.dp)
                    .clip(SmoothRoundedShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                colorScheme.primaryContainer,
                                colorScheme.secondaryContainer,
                                colorScheme.tertiaryContainer,
                            ),
                        ),
                    )
                    .border(
                        width = 2.dp,
                        color = colorScheme.outlineVariant.copy(alpha = 0.55f),
                        shape = SmoothRoundedShape(24.dp),
                    ),
            ) {
                // Simulated blur frost overlay scaling with blurIntensity
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            colorScheme.surface.copy(alpha = (blurIntensity * 0.62f).coerceIn(0f, 0.62f)),
                        ),
                )

                // Top-right live blur badge
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                ) {
                    Phase3Badge(
                        text = "Blur ${(blurIntensity * 100f).roundToInt()}%",
                    )
                }

                // Recents Cards Row
                Row(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .offset(y = (-10).dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(0.7f)
                            .height(86.dp),
                        shape = recentsCardShape,
                        color = colorScheme.surfaceContainerHigh.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.4f)),
                    ) {}

                    Surface(
                        modifier = Modifier
                            .weight(1.3f)
                            .height(104.dp),
                        shape = recentsCardShape,
                        color = colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.35f)),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(colorScheme.primary),
                                )
                                Box(
                                    modifier = Modifier
                                        .width(56.dp)
                                        .height(6.dp)
                                        .clip(ExpressiveShapes.Pill)
                                        .background(colorScheme.onSurface.copy(alpha = 0.28f)),
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.85f)
                                        .height(6.dp)
                                        .clip(ExpressiveShapes.Pill)
                                        .background(colorScheme.surfaceContainerHighest),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.55f)
                                        .height(6.dp)
                                        .clip(ExpressiveShapes.Pill)
                                        .background(colorScheme.surfaceContainerHighest),
                                )
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .weight(0.7f)
                            .height(86.dp),
                        shape = recentsCardShape,
                        color = colorScheme.surfaceContainerHigh.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.4f)),
                    ) {}
                }

                // Bottom Tablet Dock (Dual-Column vs Single Pill)
                AnimatedContent(
                    targetState = dualColumnDock,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp),
                    label = "TabletDockPreview",
                ) { isDual ->
                    if (isDual) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            DockPillGroup(
                                dotCount = 3,
                                dotColor = colorScheme.primary,
                            )
                            DockPillGroup(
                                dotCount = 2,
                                dotColor = colorScheme.tertiary,
                            )
                        }
                    } else {
                        DockPillGroup(
                            dotCount = 5,
                            dotColor = colorScheme.primary,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (dualColumnDock) "Dual-Column Taskbar" else "Unified Taskbar Dock",
                    style = MaterialTheme.typography.titleSmallEmphasized,
                    color = colorScheme.onSurface,
                )
                Phase3Badge(
                    text = "${animatedCorner.value.roundToInt()} dp radius",
                )
            }
        }
    }
}

@Composable
private fun DockPillGroup(
    dotCount: Int,
    dotColor: Color,
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = ExpressiveShapes.Pill,
        color = colorScheme.surfaceContainerHigh.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.4f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(dotCount) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(SmoothRoundedShape(4.dp))
                        .background(dotColor.copy(alpha = 0.8f)),
                )
            }
        }
    }
}

// ============================================================================
// Shared Phase 3 Studio Primitives
// ============================================================================

@Composable
private fun phase3CardColor(): Color {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.5f
    return if (isDark) colorScheme.surfaceContainerLow else colorScheme.surfaceContainerLowest
}

@Composable
private fun Phase3SectionCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.5f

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

@Composable
private fun SliderHeaderRow(
    label: String,
    valueLabel: String,
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = colorScheme.onSurface,
        )
        Phase3Badge(text = valueLabel)
    }
}

@Composable
private fun Phase3Badge(
    text: String,
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        shape = ExpressiveShapes.Pill,
        color = colorScheme.secondaryContainer,
        contentColor = colorScheme.onSecondaryContainer,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmallEmphasized,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}
