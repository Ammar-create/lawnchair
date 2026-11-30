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

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.CornerRounding
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.rectangle
import androidx.graphics.shapes.toPath

/**
 * Converts an AndroidX [RoundedPolygon] into a Compose [Path].
 */
fun RoundedPolygon.toComposePath(): Path = toPath().asComposePath()

/**
 * Converts an AndroidX [Morph] at [progress] (`0f..1f`) into a Compose [Path].
 */
fun Morph.toComposePath(progress: Float): Path = toPath(progress).asComposePath()

/**
 * Continuous-curvature squircle [Shape] backed by [RoundedPolygon.rectangle] with
 * [CornerRounding] smoothing (default `0.6f`), avoiding the curvature kink of circular arcs
 * at large corner radii.
 */
@Immutable
class SmoothRoundedShape(
    private val topStart: Dp,
    private val topEnd: Dp,
    private val bottomEnd: Dp,
    private val bottomStart: Dp,
    private val smoothing: Float = 0.6f,
) : Shape {
    constructor(all: Dp, smoothing: Float = 0.6f) : this(all, all, all, all, smoothing)

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        if (size.width <= 0f || size.height <= 0f) {
            return Outline.Rectangle(Rect(0f, 0f, size.width, size.height))
        }
        val maxRadius = minOf(size.width, size.height) / 2f
        fun rounding(corner: Dp): CornerRounding = with(density) {
            CornerRounding(
                radius = corner.toPx().coerceIn(0f, maxRadius),
                smoothing = smoothing,
            )
        }

        val (tl, tr) = if (layoutDirection == LayoutDirection.Ltr) {
            topStart to topEnd
        } else {
            topEnd to topStart
        }
        val (bl, br) = if (layoutDirection == LayoutDirection.Ltr) {
            bottomStart to bottomEnd
        } else {
            bottomEnd to bottomStart
        }

        // Vertex order of RoundedPolygon.rectangle: [bottomRight, bottomLeft, topLeft, topRight].
        val polygon = RoundedPolygon.rectangle(
            width = size.width,
            height = size.height,
            perVertexRounding = listOf(rounding(br), rounding(bl), rounding(tl), rounding(tr)),
            centerX = size.width / 2f,
            centerY = size.height / 2f,
        )
        return Outline.Generic(polygon.toComposePath())
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SmoothRoundedShape) return false
        return topStart == other.topStart &&
            topEnd == other.topEnd &&
            bottomEnd == other.bottomEnd &&
            bottomStart == other.bottomStart &&
            smoothing == other.smoothing
    }

    override fun hashCode(): Int {
        var result = topStart.hashCode()
        result = 31 * result + topEnd.hashCode()
        result = 31 * result + bottomEnd.hashCode()
        result = 31 * result + bottomStart.hashCode()
        result = 31 * result + smoothing.hashCode()
        return result
    }
}

/**
 * Wraps any [RoundedPolygon] as a Compose [Shape] by measuring its actual path bounds,
 * scaling X and Y independently to fill the container without clipping, centering via a
 * [Matrix], and caching the resulting [Outline.Generic] per [Size].
 */
class NormalizedMaterialShape(
    private val polygon: RoundedPolygon,
) : Shape {
    private var cachedSize: Size = Size.Unspecified
    private var cachedOutline: Outline.Generic? = null

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        if (size.width <= 0f || size.height <= 0f) {
            return Outline.Rectangle(Rect(0f, 0f, size.width, size.height))
        }
        cachedOutline?.let { outline ->
            if (cachedSize == size) return outline
        }

        val path = polygon.toComposePath()
        val bounds = path.getBounds()
        if (bounds.width <= 0f || bounds.height <= 0f) {
            return Outline.Rectangle(Rect(0f, 0f, size.width, size.height))
        }

        val scaleX = size.width / bounds.width
        val scaleY = size.height / bounds.height
        val matrix = Matrix().apply {
            translate(
                x = size.width / 2f - bounds.center.x * scaleX,
                y = size.height / 2f - bounds.center.y * scaleY,
            )
            scale(x = scaleX, y = scaleY)
        }
        path.transform(matrix)

        val outline = Outline.Generic(path)
        cachedSize = size
        cachedOutline = outline
        return outline
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is NormalizedMaterialShape) return false
        return polygon == other.polygon
    }

    override fun hashCode(): Int = polygon.hashCode()
}

/**
 * Semantic groupings for all 35 Material 3 Expressive [MaterialShapes] polygons.
 */
enum class MaterialShapeFamily {
    Basic,
    Organic,
    Playful,
    Cookie,
    Whimsical,
    Special,
    Pixel,
}

/**
 * Catalog entry pairing a [MaterialShapes] [RoundedPolygon] with its stable [id],
 * display [name], [family], and lazily cached [NormalizedMaterialShape].
 */
@Immutable
data class MaterialShapeEntry(
    val id: String,
    val name: String,
    val family: MaterialShapeFamily,
    val polygon: RoundedPolygon,
) {
    fun toShape(): Shape = NormalizedMaterialShape(polygon)
}

/**
 * Complete catalog of all 35 Material 3 Expressive [MaterialShapes] polygons across 7 families.
 */
object MaterialShapeCatalog {
    val all: List<MaterialShapeEntry> = listOf(
        // Basic (7)
        MaterialShapeEntry("circle", "Circle", MaterialShapeFamily.Basic, MaterialShapes.Circle),
        MaterialShapeEntry("square", "Square", MaterialShapeFamily.Basic, MaterialShapes.Square),
        MaterialShapeEntry("oval", "Oval", MaterialShapeFamily.Basic, MaterialShapes.Oval),
        MaterialShapeEntry("pill", "Pill", MaterialShapeFamily.Basic, MaterialShapes.Pill),
        MaterialShapeEntry("diamond", "Diamond", MaterialShapeFamily.Basic, MaterialShapes.Diamond),
        MaterialShapeEntry("triangle", "Triangle", MaterialShapeFamily.Basic, MaterialShapes.Triangle),
        MaterialShapeEntry("pentagon", "Pentagon", MaterialShapeFamily.Basic, MaterialShapes.Pentagon),

        // Organic (4)
        MaterialShapeEntry("flower", "Flower", MaterialShapeFamily.Organic, MaterialShapes.Flower),
        MaterialShapeEntry("clover_4_leaf", "Clover 4-Leaf", MaterialShapeFamily.Organic, MaterialShapes.Clover4Leaf),
        MaterialShapeEntry("clover_8_leaf", "Clover 8-Leaf", MaterialShapeFamily.Organic, MaterialShapes.Clover8Leaf),
        MaterialShapeEntry("heart", "Heart", MaterialShapeFamily.Organic, MaterialShapes.Heart),

        // Playful (6)
        MaterialShapeEntry("boom", "Boom", MaterialShapeFamily.Playful, MaterialShapes.Boom),
        MaterialShapeEntry("soft_boom", "Soft Boom", MaterialShapeFamily.Playful, MaterialShapes.SoftBoom),
        MaterialShapeEntry("burst", "Burst", MaterialShapeFamily.Playful, MaterialShapes.Burst),
        MaterialShapeEntry("soft_burst", "Soft Burst", MaterialShapeFamily.Playful, MaterialShapes.SoftBurst),
        MaterialShapeEntry("sunny", "Sunny", MaterialShapeFamily.Playful, MaterialShapes.Sunny),
        MaterialShapeEntry("very_sunny", "Very Sunny", MaterialShapeFamily.Playful, MaterialShapes.VerySunny),

        // Cookie (5)
        MaterialShapeEntry("cookie_4_sided", "Cookie 4-Sided", MaterialShapeFamily.Cookie, MaterialShapes.Cookie4Sided),
        MaterialShapeEntry("cookie_6_sided", "Cookie 6-Sided", MaterialShapeFamily.Cookie, MaterialShapes.Cookie6Sided),
        MaterialShapeEntry("cookie_7_sided", "Cookie 7-Sided", MaterialShapeFamily.Cookie, MaterialShapes.Cookie7Sided),
        MaterialShapeEntry("cookie_9_sided", "Cookie 9-Sided", MaterialShapeFamily.Cookie, MaterialShapes.Cookie9Sided),
        MaterialShapeEntry("cookie_12_sided", "Cookie 12-Sided", MaterialShapeFamily.Cookie, MaterialShapes.Cookie12Sided),

        // Whimsical (6)
        MaterialShapeEntry("ghostish", "Ghostish", MaterialShapeFamily.Whimsical, MaterialShapes.Ghostish),
        MaterialShapeEntry("puffy", "Puffy", MaterialShapeFamily.Whimsical, MaterialShapes.Puffy),
        MaterialShapeEntry("puffy_diamond", "Puffy Diamond", MaterialShapeFamily.Whimsical, MaterialShapes.PuffyDiamond),
        MaterialShapeEntry("bun", "Bun", MaterialShapeFamily.Whimsical, MaterialShapes.Bun),
        MaterialShapeEntry("fan", "Fan", MaterialShapeFamily.Whimsical, MaterialShapes.Fan),
        MaterialShapeEntry("arrow", "Arrow", MaterialShapeFamily.Whimsical, MaterialShapes.Arrow),

        // Special (5)
        MaterialShapeEntry("arch", "Arch", MaterialShapeFamily.Special, MaterialShapes.Arch),
        MaterialShapeEntry("clam_shell", "Clam Shell", MaterialShapeFamily.Special, MaterialShapes.ClamShell),
        MaterialShapeEntry("gem", "Gem", MaterialShapeFamily.Special, MaterialShapes.Gem),
        MaterialShapeEntry("semi_circle", "Semi Circle", MaterialShapeFamily.Special, MaterialShapes.SemiCircle),
        MaterialShapeEntry("slanted", "Slanted", MaterialShapeFamily.Special, MaterialShapes.Slanted),

        // Pixel (2)
        MaterialShapeEntry("pixel_circle", "Pixel Circle", MaterialShapeFamily.Pixel, MaterialShapes.PixelCircle),
        MaterialShapeEntry("pixel_triangle", "Pixel Triangle", MaterialShapeFamily.Pixel, MaterialShapes.PixelTriangle),
    )

    private val entriesById: Map<String, MaterialShapeEntry> = all.associateBy { it.id }
    private val entriesByFamily: Map<MaterialShapeFamily, List<MaterialShapeEntry>> = all.groupBy { it.family }

    fun byFamily(family: MaterialShapeFamily): List<MaterialShapeEntry> =
        entriesByFamily[family].orEmpty()

    fun byId(id: String): MaterialShapeEntry? = entriesById[id]

    fun polygonOf(id: String): RoundedPolygon =
        entriesById[id]?.polygon ?: MaterialShapes.Circle

    fun shapeOf(id: String): Shape =
        NormalizedMaterialShape(polygonOf(id))
}

/**
 * Continuous polygon-morphing [Shape] driven by [Morph] at [progress] (`0f..1f`) with
 * optional center-anchored [rotation] in degrees.
 */
@Immutable
class MorphShape(
    private val morph: Morph,
    private val progress: Float,
    private val rotation: Float = 0f,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        if (size.width <= 0f || size.height <= 0f) {
            return Outline.Rectangle(Rect(0f, 0f, size.width, size.height))
        }
        val path = morph.toComposePath(progress.coerceIn(0f, 1f))
        val matrix = Matrix().apply {
            if (rotation != 0f) {
                translate(x = size.width / 2f, y = size.height / 2f)
                rotateZ(rotation)
                translate(x = -size.width / 2f, y = -size.height / 2f)
            }
            scale(x = size.width, y = size.height)
        }
        path.transform(matrix)
        return Outline.Generic(path)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is MorphShape) return false
        return morph == other.morph &&
            progress == other.progress &&
            rotation == other.rotation
    }

    override fun hashCode(): Int {
        var result = morph.hashCode()
        result = 31 * result + progress.hashCode()
        result = 31 * result + rotation.hashCode()
        return result
    }
}

/**
 * Container that morphs smoothly between [polygons] whenever [currentIndex] changes,
 * rotating a `90f` quarter-turn per morph on `MaterialTheme.motionScheme.slowSpatialSpec()`.
 */
@Composable
fun MorphBlob(
    polygons: List<RoundedPolygon>,
    currentIndex: Int,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primaryContainer,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit = {},
) {
    require(polygons.isNotEmpty()) { "MorphBlob requires at least one RoundedPolygon." }

    val safeIndex = currentIndex.floorMod(polygons.size)
    var previousIndex by remember { mutableIntStateOf(safeIndex) }
    var targetIndex by remember { mutableIntStateOf(safeIndex) }
    val progress = remember { Animatable(1f) }
    val motionScheme = MaterialTheme.motionScheme

    val morph = remember(polygons, previousIndex, targetIndex) {
        Morph(
            start = polygons[previousIndex.coerceIn(polygons.indices)],
            end = polygons[targetIndex.coerceIn(polygons.indices)],
        )
    }

    LaunchedEffect(safeIndex) {
        if (safeIndex != targetIndex) {
            previousIndex = targetIndex
            targetIndex = safeIndex
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = motionScheme.slowSpatialSpec(),
            )
        }
    }

    val rotation = (targetIndex + progress.value - 1f) * 90f
    val shape = MorphShape(
        morph = morph,
        progress = progress.value,
        rotation = rotation,
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(color),
        contentAlignment = contentAlignment,
        content = content,
    )
}

private fun Int.floorMod(modulus: Int): Int {
    val rem = this % modulus
    return if (rem < 0) rem + modulus else rem
}

/**
 * Material 3 Expressive shape token hierarchy for Lawnchair surfaces, cards, pills, and modals.
 */
object ExpressiveShapes {
    val Hero: Shape = SmoothRoundedShape(44.dp, 44.dp, 44.dp, 18.dp)
    val HeroPressed: Shape = SmoothRoundedShape(36.dp, 56.dp, 56.dp, 28.dp)
    val Device: Shape = SmoothRoundedShape(32.dp)
    val DevicePressed: Shape = SmoothRoundedShape(44.dp)
    val Action: Shape = SmoothRoundedShape(32.dp)
    val Transfer: Shape = SmoothRoundedShape(40.dp)
    val Pill: Shape = RoundedCornerShape(percent = 50)
    val Small: Shape = SmoothRoundedShape(20.dp)
    val ExtraSmall: Shape = RoundedCornerShape(10.dp)
    val Dialog: Shape = SmoothRoundedShape(36.dp)
    val BottomSheet: Shape = SmoothRoundedShape(36.dp, 36.dp, 0.dp, 0.dp)
}

/**
 * Position of an item inside a grouped tonal list, producing larger [outer] corners at the
 * group boundary and tighter [inner] corners between adjacent rows.
 */
enum class GroupedListPosition {
    Single,
    First,
    Middle,
    Last,
    ;

    fun shape(outer: Dp = 24.dp, inner: Dp = 6.dp): Shape = when (this) {
        Single -> SmoothRoundedShape(outer)
        First -> SmoothRoundedShape(
            topStart = outer,
            topEnd = outer,
            bottomEnd = inner,
            bottomStart = inner,
        )
        Middle -> SmoothRoundedShape(inner)
        Last -> SmoothRoundedShape(
            topStart = inner,
            topEnd = inner,
            bottomEnd = outer,
            bottomStart = outer,
        )
    }

    companion object {
        fun fromIndex(index: Int, count: Int): GroupedListPosition = when {
            count <= 1 -> Single
            index <= 0 -> First
            index >= count - 1 -> Last
            else -> Middle
        }
    }
}
