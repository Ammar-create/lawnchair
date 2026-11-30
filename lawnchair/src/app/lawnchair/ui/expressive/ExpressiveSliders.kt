package app.lawnchair.ui.expressive

import android.graphics.Matrix
import android.graphics.RectF
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.CornerRounding
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.star
import androidx.graphics.shapes.toPath
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Interactive Material 3 Expressive wavy seek/value slider wrapping [LinearWavyProgressIndicator].
 *
 * The wave amplitude flattens smoothly (`1f -> 0f`) when [isActive] is `false` and the user is not
 * actively scrubbing. While scrubbing, the thumb morphs from a `16.dp` circle into a `6.dp x 24.dp`
 * vertical pill over `250ms` with [FastOutSlowInEasing].
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun WaveSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    onValueChangeFinished: (() -> Unit)? = null,
    isActive: Boolean = true,
    strokeWidth: Dp = 5.dp,
    waveAmplitude: Dp = 4.dp,
    wavelength: Dp = 36.dp,
    activeTrackColor: Color = MaterialTheme.colorScheme.primary,
    inactiveTrackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    thumbColor: Color = MaterialTheme.colorScheme.primary,
) {
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentOnValueChangeFinished by rememberUpdatedState(onValueChangeFinished)
    val currentValueRange by rememberUpdatedState(valueRange)

    var isDragging by remember { mutableStateOf(false) }
    var trackWidthPx by remember { mutableIntStateOf(0) }

    val normalizedValue = remember(value, valueRange) {
        normalizeValue(value, valueRange)
    }

    val targetAmplitude = if (enabled && (isActive || isDragging)) 1f else 0f
    val animatedAmplitude by animateFloatAsState(
        targetValue = targetAmplitude,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "WaveSliderAmplitude",
    )

    val thumbMorphSpec = remember {
        tween<Dp>(durationMillis = 250, easing = FastOutSlowInEasing)
    }
    val thumbWidth by animateDpAsState(
        targetValue = if (isDragging) 6.dp else 16.dp,
        animationSpec = thumbMorphSpec,
        label = "WaveSliderThumbWidth",
    )
    val thumbHeight by animateDpAsState(
        targetValue = if (isDragging) 24.dp else 16.dp,
        animationSpec = thumbMorphSpec,
        label = "WaveSliderThumbHeight",
    )

    val strokePx = with(density) { strokeWidth.toPx() }
    val trackStroke = remember(strokePx) {
        Stroke(width = strokePx, cap = StrokeCap.Round)
    }
    val thumbWidthPx = with(density) { thumbWidth.toPx() }
    val indicatorHeight = strokeWidth + waveAmplitude * 2

    val effectiveActiveColor = if (enabled) activeTrackColor else activeTrackColor.copy(alpha = 0.38f)
    val effectiveInactiveColor = if (enabled) inactiveTrackColor else inactiveTrackColor.copy(alpha = 0.24f)
    val effectiveThumbColor = if (enabled) thumbColor else thumbColor.copy(alpha = 0.38f)

    fun updateFromX(xPx: Float) {
        val width = trackWidthPx.toFloat()
        if (width <= 0f) return
        val rawFraction = (xPx / width).coerceIn(0f, 1f)
        val fraction = if (layoutDirection == LayoutDirection.Rtl) 1f - rawFraction else rawFraction
        currentOnValueChange(denormalizeValue(fraction, currentValueRange))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp)
            .onSizeChanged { trackWidthPx = it.width }
            .semantics {
                setProgress { target ->
                    if (!enabled) return@setProgress false
                    val clamped = target.coerceIn(currentValueRange.start, currentValueRange.endInclusive)
                    currentOnValueChange(clamped)
                    currentOnValueChangeFinished?.invoke()
                    true
                }
            }
            .pointerInput(enabled, layoutDirection) {
                if (!enabled) return@pointerInput
                detectTapGestures(
                    onPress = { offset ->
                        isDragging = true
                        updateFromX(offset.x)
                        tryAwaitRelease()
                        isDragging = false
                        currentOnValueChangeFinished?.invoke()
                    },
                )
            }
            .pointerInput(enabled, layoutDirection) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        isDragging = true
                        updateFromX(offset.x)
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        updateFromX(change.position.x)
                    },
                    onDragEnd = {
                        isDragging = false
                        currentOnValueChangeFinished?.invoke()
                    },
                    onDragCancel = {
                        isDragging = false
                        currentOnValueChangeFinished?.invoke()
                    },
                )
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        LinearWavyProgressIndicator(
            progress = { normalizedValue },
            modifier = Modifier
                .fillMaxWidth()
                .height(indicatorHeight),
            color = effectiveActiveColor,
            trackColor = effectiveInactiveColor,
            stroke = trackStroke,
            trackStroke = trackStroke,
            amplitude = { animatedAmplitude },
            wavelength = wavelength,
        )

        if (trackWidthPx > 0) {
            val usableWidth = (trackWidthPx - thumbWidthPx).coerceAtLeast(0f)
            val thumbOffsetX = (normalizedValue * usableWidth).roundToInt()

            Box(
                modifier = Modifier
                    .offset { IntOffset(x = thumbOffsetX, y = 0) }
                    .size(width = thumbWidth, height = thumbHeight)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(effectiveThumbColor),
            )
        }
    }
}

/**
 * Expressive horizontal slider featuring an 8-sided rounded star thumb (`24.dp`) that scales to
 * `1.25f` with bouncy spring physics on drag, rotates `normalizedValue * 360f` degrees as dragged,
 * and supports an optional [centerSnapValue] detent with an [onDetentSnap] callback.
 */
@Composable
fun CookieHorizontalSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    onValueChangeFinished: (() -> Unit)? = null,
    centerSnapValue: Float? = null,
    snapThresholdFraction: Float = 0.04f,
    onDetentSnap: () -> Unit = {},
    thumbSize: Dp = 24.dp,
    trackHeight: Dp = 6.dp,
    activeTrackColor: Color = MaterialTheme.colorScheme.primary,
    inactiveTrackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    thumbColor: Color = MaterialTheme.colorScheme.primary,
    detentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
) {
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentOnValueChangeFinished by rememberUpdatedState(onValueChangeFinished)
    val currentOnDetentSnap by rememberUpdatedState(onDetentSnap)
    val currentValueRange by rememberUpdatedState(valueRange)
    val currentCenterSnap by rememberUpdatedState(centerSnapValue)

    var isDragging by remember { mutableStateOf(false) }
    var wasSnapped by remember { mutableStateOf(false) }
    var trackWidthPx by remember { mutableIntStateOf(0) }

    val normalizedValue = remember(value, valueRange) {
        normalizeValue(value, valueRange)
    }

    val thumbScale by animateFloatAsState(
        targetValue = if (isDragging) 1.25f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "CookieSliderThumbScale",
    )

    val animatedRotation by animateFloatAsState(
        targetValue = normalizedValue * 360f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessHigh,
        ),
        label = "CookieSliderThumbRotation",
    )
    val thumbRotation = if (isDragging) normalizedValue * 360f else animatedRotation

    val starShape = remember { EightSidedCookieStarShape() }
    val thumbSizePx = with(density) { thumbSize.toPx() }
    val trackHeightPx = with(density) { trackHeight.toPx() }

    val effectiveActiveColor = if (enabled) activeTrackColor else activeTrackColor.copy(alpha = 0.38f)
    val effectiveInactiveColor = if (enabled) inactiveTrackColor else inactiveTrackColor.copy(alpha = 0.24f)
    val effectiveThumbColor = if (enabled) thumbColor else thumbColor.copy(alpha = 0.38f)

    fun updateFromX(xPx: Float) {
        val width = trackWidthPx.toFloat()
        if (width <= 0f) return
        val halfThumb = thumbSizePx / 2f
        val usableWidth = (width - thumbSizePx).coerceAtLeast(1f)
        val rawFraction = ((xPx - halfThumb) / usableWidth).coerceIn(0f, 1f)
        val fraction = if (layoutDirection == LayoutDirection.Rtl) 1f - rawFraction else rawFraction
        val range = currentValueRange
        val snapTarget = currentCenterSnap

        if (snapTarget != null && snapTarget in range) {
            val snapFraction = normalizeValue(snapTarget, range)
            if (abs(fraction - snapFraction) <= snapThresholdFraction) {
                if (!wasSnapped) {
                    wasSnapped = true
                    currentOnDetentSnap()
                }
                currentOnValueChange(snapTarget)
                return
            } else {
                wasSnapped = false
            }
        }
        currentOnValueChange(denormalizeValue(fraction, range))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .onSizeChanged { trackWidthPx = it.width }
            .semantics {
                setProgress { target ->
                    if (!enabled) return@setProgress false
                    val clamped = target.coerceIn(currentValueRange.start, currentValueRange.endInclusive)
                    currentOnValueChange(clamped)
                    currentOnValueChangeFinished?.invoke()
                    true
                }
            }
            .pointerInput(enabled, layoutDirection) {
                if (!enabled) return@pointerInput
                detectTapGestures(
                    onPress = { offset ->
                        isDragging = true
                        updateFromX(offset.x)
                        tryAwaitRelease()
                        isDragging = false
                        currentOnValueChangeFinished?.invoke()
                    },
                )
            }
            .pointerInput(enabled, layoutDirection) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        isDragging = true
                        updateFromX(offset.x)
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        updateFromX(change.position.x)
                    },
                    onDragEnd = {
                        isDragging = false
                        currentOnValueChangeFinished?.invoke()
                    },
                    onDragCancel = {
                        isDragging = false
                        currentOnValueChangeFinished?.invoke()
                    },
                )
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(trackHeight),
        ) {
            val centerY = size.height / 2f
            val padX = thumbSizePx / 2f
            val startX = padX.coerceAtMost(size.width / 2f)
            val endX = (size.width - padX).coerceAtLeast(startX)
            val span = (endX - startX).coerceAtLeast(0f)
            val isRtl = layoutDirection == LayoutDirection.Rtl

            drawLine(
                color = effectiveInactiveColor,
                start = Offset(startX, centerY),
                end = Offset(endX, centerY),
                strokeWidth = trackHeightPx,
                cap = StrokeCap.Round,
            )

            val thumbCenterX = if (isRtl) {
                endX - normalizedValue * span
            } else {
                startX + normalizedValue * span
            }

            val anchorFraction = centerSnapValue
                ?.takeIf { it in valueRange }
                ?.let { normalizeValue(it, valueRange) }
                ?: 0f
            val anchorX = if (isRtl) {
                endX - anchorFraction * span
            } else {
                startX + anchorFraction * span
            }

            drawLine(
                color = effectiveActiveColor,
                start = Offset(anchorX, centerY),
                end = Offset(thumbCenterX, centerY),
                strokeWidth = trackHeightPx,
                cap = StrokeCap.Round,
            )

            if (centerSnapValue != null && centerSnapValue in valueRange) {
                drawCircle(
                    color = detentColor,
                    radius = (trackHeightPx * 0.45f).coerceAtLeast(2f),
                    center = Offset(anchorX, centerY),
                )
            }
        }

        if (trackWidthPx > 0) {
            val usableWidth = (trackWidthPx - thumbSizePx).coerceAtLeast(0f)
            val thumbOffsetX = (normalizedValue * usableWidth).roundToInt()

            Box(
                modifier = Modifier
                    .offset { IntOffset(x = thumbOffsetX, y = 0) }
                    .size(thumbSize)
                    .graphicsLayer {
                        scaleX = thumbScale
                        scaleY = thumbScale
                        rotationZ = thumbRotation
                    }
                    .clip(starShape)
                    .background(effectiveThumbColor),
            )
        }
    }
}

@Immutable
private class EightSidedCookieStarShape : Shape {
    private val polygon: RoundedPolygon = RoundedPolygon.star(
        numVerticesPerRadius = 8,
        innerRadius = 0.78f,
        rounding = CornerRounding(radius = 0.2f),
    )

    private var cachedSize: Size = Size.Unspecified
    private var cachedOutline: Outline? = null

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        if (size == cachedSize && cachedOutline != null) {
            return cachedOutline!!
        }
        val androidPath = polygon.toPath()
        val bounds = RectF()
        androidPath.computeBounds(bounds, true)
        if (bounds.width() > 0f && bounds.height() > 0f) {
            val matrix = Matrix().apply {
                postTranslate(-bounds.centerX(), -bounds.centerY())
                postScale(size.width / bounds.width(), size.height / bounds.height())
                postTranslate(size.width / 2f, size.height / 2f)
            }
            androidPath.transform(matrix)
        }
        val outline = Outline.Generic(androidPath.asComposePath())
        cachedSize = size
        cachedOutline = outline
        return outline
    }
}

private fun normalizeValue(value: Float, valueRange: ClosedFloatingPointRange<Float>): Float {
    val span = valueRange.endInclusive - valueRange.start
    if (span <= 0f) return 0f
    return ((value - valueRange.start) / span).coerceIn(0f, 1f)
}

private fun denormalizeValue(fraction: Float, valueRange: ClosedFloatingPointRange<Float>): Float {
    val span = valueRange.endInclusive - valueRange.start
    if (span <= 0f) return valueRange.start
    return (valueRange.start + fraction.coerceIn(0f, 1f) * span)
        .coerceIn(valueRange.start, valueRange.endInclusive)
}
