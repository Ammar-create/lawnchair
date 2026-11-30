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

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.PixelCopy
import android.view.View
import android.view.Window
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect as ComposeRect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.PointerInputModifierNode
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.IntSize
import kotlin.coroutines.resume
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

private const val PIXEL_COPY_TIMEOUT_MS = 120L

private val RevealEffectsSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = 800f,
)

internal data class PendingThemeReveal(
    val id: Long,
    val origin: Offset,
    val onThemeSwitch: () -> Unit,
)

/**
 * Coordinates circular [PixelCopy] theme-reveal transitions across [ThemeRevealHost].
 */
@Stable
class ThemeRevealController {
    private var nextId: Long = 0L

    internal var isAttached: Boolean = false
    internal val requests = Channel<PendingThemeReveal>(Channel.CONFLATED)
    internal var isRevealing by mutableStateOf(false)

    var lastOrigin: Offset by mutableStateOf(Offset.Unspecified)
        private set

    fun updateOrigin(origin: Offset) {
        if (origin != Offset.Unspecified) {
            lastOrigin = origin
        }
    }

    /**
     * Triggers a circular reveal from [origin] (or the most recently tracked origin)
     * and invokes [onThemeSwitch] underneath the captured snapshot.
     */
    fun trigger(
        origin: Offset = lastOrigin,
        onThemeSwitch: () -> Unit,
    ) {
        if (origin != Offset.Unspecified) {
            lastOrigin = origin
        }
        val resolvedOrigin = if (origin != Offset.Unspecified) origin else lastOrigin
        if (!isAttached) {
            onThemeSwitch()
            return
        }
        requests.trySend(
            PendingThemeReveal(
                id = ++nextId,
                origin = resolvedOrigin,
                onThemeSwitch = onThemeSwitch,
            ),
        )
    }
}

val LocalThemeReveal = staticCompositionLocalOf { ThemeRevealController() }

@Composable
fun rememberThemeRevealController(): ThemeRevealController = remember { ThemeRevealController() }

/**
 * Tracks the bounds center (or pointer press location) of this element in root coordinates
 * so [ThemeRevealHost] can originate the circular reveal from the interacted control.
 */
fun Modifier.trackRevealOrigin(controller: ThemeRevealController): Modifier =
    this then TrackRevealOriginElement(controller)

private data class TrackRevealOriginElement(
    val controller: ThemeRevealController,
) : ModifierNodeElement<TrackRevealOriginNode>() {
    override fun create(): TrackRevealOriginNode = TrackRevealOriginNode(controller)

    override fun update(node: TrackRevealOriginNode) {
        node.controller = controller
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "trackRevealOrigin"
        properties["controller"] = controller
    }
}

private class TrackRevealOriginNode(
    var controller: ThemeRevealController,
) : Modifier.Node(), GlobalPositionAwareModifierNode, PointerInputModifierNode {
    private var rootPosition: Offset = Offset.Zero
    private var boundsCenter: Offset = Offset.Unspecified

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        if (!coordinates.isAttached) return
        val pos = coordinates.positionInRoot()
        rootPosition = pos
        boundsCenter = Offset(
            x = pos.x + coordinates.size.width / 2f,
            y = pos.y + coordinates.size.height / 2f,
        )
    }

    override fun onPointerEvent(
        pointerEvent: PointerEvent,
        pass: PointerEventPass,
        bounds: IntSize,
    ) {
        if (pass != PointerEventPass.Initial) return
        if (pointerEvent.type != PointerEventType.Press) return

        val change = pointerEvent.changes.firstOrNull()
        val origin = when {
            boundsCenter != Offset.Unspecified -> boundsCenter
            change != null -> rootPosition + change.position
            else -> Offset.Unspecified
        }
        if (origin != Offset.Unspecified) {
            controller.updateOrigin(origin)
        }
    }

    override fun onCancelPointerInput() = Unit
}

/**
 * Wraps [content] to perform an expanding circular [ClipOp.Difference] reveal whenever
 * [controller] triggers a theme switch. Falls back to an instant switch when [reduced] is true
 * or when [PixelCopy] is unavailable.
 */
@Composable
fun ThemeRevealHost(
    controller: ThemeRevealController = rememberThemeRevealController(),
    reduced: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val view = LocalView.current
    val currentReduced by rememberUpdatedState(reduced)
    val currentView by rememberUpdatedState(view)
    var snapshotBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var snapshotImage by remember { mutableStateOf<ImageBitmap?>(null) }
    var activeOrigin by remember { mutableStateOf(Offset.Unspecified) }
    val revealProgress = remember { Animatable(0f) }
    val clipPath = remember { Path() }

    DisposableEffect(controller) {
        controller.isAttached = true
        onDispose {
            controller.isAttached = false
            controller.isRevealing = false
            snapshotImage = null
            snapshotBitmap?.let { bmp ->
                if (!bmp.isRecycled) bmp.recycle()
            }
            snapshotBitmap = null
        }
    }

    LaunchedEffect(controller) {
        for (request in controller.requests) {
            if (currentReduced || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                request.onThemeSwitch()
                continue
            }

            val targetView = currentView
            val window = targetView.context.findActivity()?.window
            if (window == null || targetView.width <= 0 || targetView.height <= 0) {
                request.onThemeSwitch()
                continue
            }

            val captured = captureViewWithPixelCopy(window, targetView)
            if (captured == null) {
                request.onThemeSwitch()
                continue
            }

            snapshotBitmap?.let { previous ->
                if (!previous.isRecycled) previous.recycle()
            }
            snapshotBitmap = captured
            snapshotImage = captured.asImageBitmap()
            activeOrigin = request.origin
            controller.isRevealing = true

            try {
                revealProgress.snapTo(0f)
                request.onThemeSwitch()
                // Allow one frame for the new theme to compose underneath the frozen snapshot.
                withFrameNanos { }
                revealProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = RevealEffectsSpring,
                )
            } finally {
                controller.isRevealing = false
                snapshotImage = null
                if (!captured.isRecycled) {
                    captured.recycle()
                }
                if (snapshotBitmap === captured) {
                    snapshotBitmap = null
                }
            }
        }
    }

    CompositionLocalProvider(LocalThemeReveal provides controller) {
        Box(modifier = modifier.fillMaxSize()) {
            content()

            val overlay = snapshotImage
            if (overlay != null) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = if (activeOrigin != Offset.Unspecified) {
                        activeOrigin
                    } else {
                        Offset(size.width / 2f, size.height / 2f)
                    }
                    val maxRadius = hypot(size.width.toDouble(), size.height.toDouble()).toFloat() * 1.05f
                    val radius = revealProgress.value.coerceIn(0f, 1f) * maxRadius

                    clipPath.reset()
                    if (radius > 0f) {
                        clipPath.addOval(ComposeRect(center = center, radius = radius))
                    }

                    clipPath(path = clipPath, clipOp = ClipOp.Difference) {
                        drawImage(
                            image = overlay,
                            dstSize = IntSize(
                                width = size.width.roundToInt().coerceAtLeast(1),
                                height = size.height.roundToInt().coerceAtLeast(1),
                            ),
                        )
                    }
                }
            }
        }
    }
}

private suspend fun captureViewWithPixelCopy(
    window: Window,
    view: View,
): Bitmap? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return null
    val width = view.width
    val height = view.height
    if (width <= 0 || height <= 0) return null

    val bitmap = try {
        Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    } catch (_: OutOfMemoryError) {
        return null
    } catch (_: IllegalArgumentException) {
        return null
    }

    val location = IntArray(2)
    view.getLocationInWindow(location)
    val srcRect = Rect(
        location[0],
        location[1],
        location[0] + width,
        location[1] + height,
    )

    val copied = withTimeoutOrNull(PIXEL_COPY_TIMEOUT_MS) {
        suspendCancellableCoroutine { continuation ->
            val handler = Handler(Looper.getMainLooper())
            try {
                PixelCopy.request(
                    window,
                    srcRect,
                    bitmap,
                    { result ->
                        if (continuation.isActive) {
                            continuation.resume(result == PixelCopy.SUCCESS)
                        }
                    },
                    handler,
                )
            } catch (_: IllegalArgumentException) {
                if (continuation.isActive) {
                    continuation.resume(false)
                }
            } catch (_: IllegalStateException) {
                if (continuation.isActive) {
                    continuation.resume(false)
                }
            }
        }
    } == true

    if (!copied) {
        if (!bitmap.isRecycled) bitmap.recycle()
        return null
    }
    return bitmap
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
