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

package app.lawnchair.ui.expressive

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Reduced-motion [MotionScheme] that collapses spatial springs to instant [snap] transitions
 * while preserving brief non-spatial fades for color and opacity changes.
 */
object ReducedMotionScheme : MotionScheme {
    override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> = snap()

    override fun <T> fastSpatialSpec(): FiniteAnimationSpec<T> = snap()

    override fun <T> slowSpatialSpec(): FiniteAnimationSpec<T> = snap()

    override fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T> = tween(durationMillis = 120)

    override fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> = tween(durationMillis = 90)

    override fun <T> slowEffectsSpec(): FiniteAnimationSpec<T> = tween(durationMillis = 150)
}

/**
 * Two-family Material 3 Expressive spring physics engine separating spatial movement
 * (position, size, shape, weight) from critically damped effects (color, opacity), with
 * automatic [reduced]-motion fallbacks.
 */
@Immutable
data class ExpressiveMotion(
    val reduced: Boolean = false,
    val stiffnessScale: Float = 1f,
    val bounceScale: Float = 1f,
) {
    private fun scaledDamping(base: Float): Float {
        // Higher bounceScale => lower dampingRatio (more visible overshoot)
        val b = bounceScale.coerceIn(0.5f, 1.4f)
        val mapped = base * (1.55f - 0.85f * b)
        return mapped.coerceIn(0.28f, 0.96f)
    }

    private fun scaledStiffness(base: Float): Float {
        val s = stiffnessScale.coerceIn(0.6f, 1.5f)
        return (base * s * s).coerceIn(120f, 1800f)
    }

    fun <T> spatialFast(): FiniteAnimationSpec<T> =
        if (reduced) snap() else spring(dampingRatio = scaledDamping(0.6f), stiffness = scaledStiffness(800f))

    fun <T> spatial(): FiniteAnimationSpec<T> =
        if (reduced) snap() else spring(dampingRatio = scaledDamping(0.8f), stiffness = scaledStiffness(380f))

    fun <T> spatialSlow(): FiniteAnimationSpec<T> =
        if (reduced) snap() else spring(dampingRatio = scaledDamping(0.8f), stiffness = scaledStiffness(200f))

    fun <T> weightFlex(): FiniteAnimationSpec<T> =
        if (reduced) snap() else spring(dampingRatio = scaledDamping(0.6f), stiffness = scaledStiffness(500f))

    fun <T> effectsFast(): FiniteAnimationSpec<T> =
        if (reduced) tween(durationMillis = 90) else spring(dampingRatio = 1f, stiffness = 3800f)

    fun <T> effects(): FiniteAnimationSpec<T> =
        if (reduced) tween(durationMillis = 120) else spring(dampingRatio = 1f, stiffness = 1600f)

    fun <T> effectsSlow(): FiniteAnimationSpec<T> =
        if (reduced) tween(durationMillis = 150) else spring(dampingRatio = 1f, stiffness = 800f)

    val scheme: MotionScheme
        get() = if (reduced) ReducedMotionScheme else MotionScheme.expressive()
}

/**
 * CompositionLocal providing the active [ExpressiveMotion] instance down the UI tree.
 */
val LocalExpressiveMotion = staticCompositionLocalOf { ExpressiveMotion(reduced = false) }

/**
 * Applies physical press-squish scaling driven by [interactionSource] with a minimum
 * [holdMillis] quick-tap hold guarantee so brief taps still register visibly.
 *
 * Uses [ExpressiveMotion.effectsFast] on press down and [ExpressiveMotion.spatialFast] on release.
 */
fun Modifier.pressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.96f,
    holdMillis: Long = 110L,
): Modifier = composed {
    val motion = LocalExpressiveMotion.current
    val isPressed by interactionSource.collectIsPressedAsState()
    var visuallyPressed by remember { mutableStateOf(false) }
    var pressStartMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(isPressed) {
        if (isPressed) {
            pressStartMs = SystemClock.uptimeMillis()
            visuallyPressed = true
        } else if (visuallyPressed) {
            val elapsed = SystemClock.uptimeMillis() - pressStartMs
            val remaining = (holdMillis - elapsed).coerceAtLeast(0L)
            if (remaining > 0L) {
                delay(remaining)
            }
            visuallyPressed = false
        }
    }

    val scale by animateFloatAsState(
        targetValue = if (visuallyPressed) pressedScale else 1f,
        animationSpec = if (visuallyPressed) motion.effectsFast() else motion.spatialFast(),
        label = "pressScale",
    )

    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Staggered entrance animation rising `20.dp` upward while scaling `0.98f -> 1f` on
 * [ExpressiveMotion.spatialSlow] with `45L * index` ms stagger delay.
 */
fun Modifier.expressiveEntrance(
    index: Int = 0,
    play: Boolean = true,
): Modifier = composed {
    val motion = LocalExpressiveMotion.current
    val risePx = with(LocalDensity.current) { 20.dp.toPx() }

    val alpha = remember { Animatable(if (play && motion.reduced) 1f else 0f) }
    val scale = remember { Animatable(if (motion.reduced) 1f else 0.98f) }
    val translationY = remember { Animatable(if (motion.reduced) 0f else risePx) }

    LaunchedEffect(play, index, motion.reduced) {
        if (!play) {
            alpha.snapTo(0f)
            scale.snapTo(if (motion.reduced) 1f else 0.98f)
            translationY.snapTo(if (motion.reduced) 0f else risePx)
            return@LaunchedEffect
        }

        if (motion.reduced) {
            scale.snapTo(1f)
            translationY.snapTo(0f)
            alpha.animateTo(1f, animationSpec = motion.effects())
            return@LaunchedEffect
        }

        val staggerMs = 45L * index.coerceAtLeast(0)
        if (staggerMs > 0L) {
            delay(staggerMs)
        }

        launch { alpha.animateTo(1f, animationSpec = motion.effects()) }
        launch { scale.animateTo(1f, animationSpec = motion.spatialSlow()) }
        launch { translationY.animateTo(0f, animationSpec = motion.spatialSlow()) }
    }

    graphicsLayer {
        this.alpha = alpha.value
        this.scaleX = scale.value
        this.scaleY = scale.value
        this.translationY = translationY.value
    }
}

/**
 * Drives an outward horizontal flinch (`0f -> ±flinchPx -> 0f` over `250ms` with
 * [FastOutSlowInEasing]) whenever a direct neighbor (`abs(index - selectedIndex) == 1`)
 * becomes selected.
 */
fun Modifier.neighborFlinch(
    index: Int,
    selectedIndex: Int,
    flinchPx: Float = 12f,
): Modifier = composed {
    val motion = LocalExpressiveMotion.current
    val translationX = remember { Animatable(0f) }
    var previousSelectedIndex by remember { mutableIntStateOf(selectedIndex) }

    LaunchedEffect(selectedIndex, motion.reduced) {
        val changed = selectedIndex != previousSelectedIndex
        previousSelectedIndex = selectedIndex

        if (!changed || motion.reduced || abs(index - selectedIndex) != 1) {
            return@LaunchedEffect
        }

        val direction = if (index < selectedIndex) -1f else 1f
        val peak = direction * flinchPx
        translationX.snapTo(0f)
        translationX.animateTo(
            targetValue = 0f,
            animationSpec = keyframes {
                durationMillis = 250
                peak at 125 using FastOutSlowInEasing
                0f at 250 using FastOutSlowInEasing
            },
        )
    }

    graphicsLayer {
        this.translationX = translationX.value
    }
}
