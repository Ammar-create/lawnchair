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
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.lawnchair.icons.shape.IconShape
import app.lawnchair.preferences.getAdapter
import app.lawnchair.preferences2.preferenceManager2
import app.lawnchair.ui.expressive.CookieHorizontalSlider
import app.lawnchair.ui.expressive.ExpressiveConnectedButtonGroup
import app.lawnchair.ui.expressive.ExpressiveCornerStyle
import app.lawnchair.ui.expressive.ExpressiveHapticEvent
import app.lawnchair.ui.expressive.ExpressiveShapes
import app.lawnchair.ui.expressive.LocalExpressiveHaptics
import app.lawnchair.ui.expressive.LocalExpressiveMotion
import app.lawnchair.ui.expressive.MaterialShapeCatalog
import app.lawnchair.ui.expressive.MaterialShapeEntry
import app.lawnchair.ui.expressive.MaterialShapeFamily
import app.lawnchair.ui.expressive.MorphBlob
import app.lawnchair.ui.expressive.NormalizedMaterialShape
import app.lawnchair.ui.expressive.SmoothRoundedShape
import app.lawnchair.ui.expressive.WaveSlider
import app.lawnchair.ui.expressive.expressiveEntrance
import app.lawnchair.ui.expressive.pressScale
import app.lawnchair.ui.expressive.rememberExpressiveSettingsStore
import app.lawnchair.ui.preferences.components.WallpaperPreview
import app.lawnchair.ui.preferences.components.WithWallpaper
import app.lawnchair.ui.preferences.components.layout.PreferenceLayout
import app.lawnchair.ui.theme.isSelectedThemeDark
import java.util.Locale
import kotlin.math.roundToInt

private val CornerStyleOptions = listOf(
    ExpressiveCornerStyle.SQUIRCLE,
    ExpressiveCornerStyle.ROUNDED,
    ExpressiveCornerStyle.CUT,
)

@Composable
fun ExpressiveShapesStudioPreference(
    modifier: Modifier = Modifier,
) {
    val store = rememberExpressiveSettingsStore()
    val settings by store.state.collectAsStateWithLifecycle()
    val iconShapeAdapter = preferenceManager2().iconShape.getAdapter()
    val haptics = LocalExpressiveHaptics.current
    val isDark = isSelectedThemeDark
    val colorScheme = MaterialTheme.colorScheme

    val allShapes = MaterialShapeCatalog.all
    val allPolygons = remember { allShapes.map { it.polygon } }
    val selectedEntry = remember(settings.selectedIconShapeId) {
        MaterialShapeCatalog.byId(settings.selectedIconShapeId) ?: allShapes.first()
    }
    val selectedIndex = remember(selectedEntry) {
        allShapes.indexOf(selectedEntry).coerceAtLeast(0)
    }

    var selectedFamily by remember { mutableStateOf<MaterialShapeFamily?>(null) }
    val visibleShapes = remember(selectedFamily) {
        val family = selectedFamily
        if (family == null) allShapes else MaterialShapeCatalog.byFamily(family)
    }

    val columns = if (LocalConfiguration.current.screenWidthDp >= 600) 7 else 5
    val shapeRows = remember(visibleShapes, columns) {
        visibleShapes.chunked(columns)
    }

    val cardContainerColor = if (isDark) {
        colorScheme.surfaceContainerLow
    } else {
        colorScheme.surfaceContainerLowest
    }
    val cardBorder = if (isDark) {
        null
    } else {
        BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.28f))
    }

    PreferenceLayout(
        label = "Shapes & Surfaces",
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Live MorphBlob + Wallpaper Stage
        WithWallpaper(displayWallpaperButton = false) { wallpaper ->
            MorphBlobWallpaperStage(
                wallpaper = wallpaper,
                polygons = allPolygons,
                currentIndex = selectedIndex,
                selectedEntry = selectedEntry,
                isDark = isDark,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .expressiveEntrance(index = 0),
            )
        }

        // Shape Family Filter Row
        ShapeFamilyFilterRow(
            selectedFamily = selectedFamily,
            onFamilySelected = { family ->
                haptics.perform(ExpressiveHapticEvent.SELECTION)
                selectedFamily = family
            },
            modifier = Modifier
                .fillMaxWidth()
                .expressiveEntrance(index = 1),
        )

        // Interactive 35-Shape Grid (non-scrolling Column of Rows)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .expressiveEntrance(index = 2),
            shape = SmoothRoundedShape(24.dp),
            color = cardContainerColor,
            border = cardBorder,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = selectedFamily?.name ?: "All Material Shapes",
                        style = MaterialTheme.typography.titleSmallEmphasized,
                        color = colorScheme.onSurface,
                    )
                    Text(
                        text = "${visibleShapes.size} shapes",
                        style = MaterialTheme.typography.labelMedium,
                        color = colorScheme.onSurfaceVariant,
                    )
                }

                shapeRows.forEach { rowEntries ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowEntries.forEach { entry ->
                            ShapeGridCell(
                                entry = entry,
                                selected = entry.id == selectedEntry.id,
                                isDark = isDark,
                                onClick = {
                                    haptics.perform(ExpressiveHapticEvent.SELECTION)
                                    store.setSelectedIconShapeId(entry.id)
                                    iconShapeAdapter.onChange(IconShape.ExpressivePolygon(entry.id))
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(columns - rowEntries.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Surface Corner Controls & Live Preview Card
        SurfaceCornerControlsSection(
            cornerStyle = settings.cornerStyle,
            cornerScale = settings.cornerScale,
            surfaceContrast = settings.surfaceContrast,
            isDark = isDark,
            onCornerStyleChange = { style ->
                haptics.perform(ExpressiveHapticEvent.SELECTION)
                store.setCornerStyle(style)
            },
            onCornerScaleChange = { scale ->
                store.setCornerScale(scale)
            },
            onCornerScaleDetentSnap = {
                haptics.perform(ExpressiveHapticEvent.DRAG_SNAP)
            },
            onSurfaceContrastChange = { contrast ->
                store.setSurfaceContrast(contrast)
            },
            onSurfaceContrastFinished = {
                haptics.perform(ExpressiveHapticEvent.LIGHT)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .expressiveEntrance(index = 3),
        )
    }
}

@Composable
private fun MorphBlobWallpaperStage(
    wallpaper: Drawable?,
    polygons: List<androidx.graphics.shapes.RoundedPolygon>,
    currentIndex: Int,
    selectedEntry: MaterialShapeEntry,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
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
                colorScheme.surfaceContainerLowest.copy(alpha = 0.54f),
                colorScheme.primaryContainer.copy(alpha = 0.72f),
            ),
        )
    }
    val outerBorder = if (isDark) {
        null
    } else {
        BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.28f))
    }
    val pillColor = if (isDark) {
        colorScheme.surfaceContainerHigh.copy(alpha = 0.94f)
    } else {
        colorScheme.surfaceContainerLowest.copy(alpha = 0.94f)
    }
    val subtitleColor = if (isDark) {
        Color.White.copy(alpha = 0.86f)
    } else {
        colorScheme.onPrimaryContainer.copy(alpha = 0.82f)
    }

    Surface(
        modifier = modifier.height(244.dp),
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
                            colorScheme.secondaryContainer,
                            colorScheme.primaryContainer,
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

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                MorphBlob(
                    polygons = polygons,
                    currentIndex = currentIndex,
                    modifier = Modifier.size(108.dp),
                    color = colorScheme.primaryContainer,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Widgets,
                        contentDescription = null,
                        tint = colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(44.dp),
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = ExpressiveShapes.Pill,
                    color = pillColor,
                    border = BorderStroke(
                        width = 1.dp,
                        color = colorScheme.outlineVariant.copy(alpha = if (isDark) 0.45f else 0.28f),
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = selectedEntry.name,
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            color = colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Surface(
                            shape = ExpressiveShapes.Pill,
                            color = colorScheme.secondaryContainer,
                        ) {
                            Text(
                                text = selectedEntry.family.name,
                                style = MaterialTheme.typography.labelSmallEmphasized,
                                color = colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Applies to Home Screen & App Drawer icons",
                    style = MaterialTheme.typography.bodySmall,
                    color = subtitleColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ShapeFamilyFilterRow(
    selectedFamily: MaterialShapeFamily?,
    onFamilySelected: (MaterialShapeFamily?) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "family_all") {
            val interactionSource = remember { MutableInteractionSource() }
            FilterChip(
                selected = selectedFamily == null,
                onClick = { onFamilySelected(null) },
                label = { Text("All") },
                shape = ExpressiveShapes.Pill,
                interactionSource = interactionSource,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                modifier = Modifier.pressScale(interactionSource = interactionSource),
            )
        }

        items(
            items = MaterialShapeFamily.entries,
            key = { it.name },
        ) { family ->
            val interactionSource = remember { MutableInteractionSource() }
            FilterChip(
                selected = selectedFamily == family,
                onClick = { onFamilySelected(family) },
                label = { Text(family.name) },
                shape = ExpressiveShapes.Pill,
                interactionSource = interactionSource,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                modifier = Modifier.pressScale(interactionSource = interactionSource),
            )
        }
    }
}

@Composable
private fun ShapeGridCell(
    entry: MaterialShapeEntry,
    selected: Boolean,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val motion = LocalExpressiveMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val normalizedShape = remember(entry.id) { NormalizedMaterialShape(entry.polygon) }

    val unselectedTileColor = if (isDark) {
        colorScheme.surfaceContainerHigh
    } else {
        colorScheme.surfaceContainerLow
    }

    val tileColor by animateColorAsState(
        targetValue = if (selected) {
            colorScheme.primaryContainer
        } else {
            unselectedTileColor
        },
        animationSpec = motion.effectsFast(),
        label = "ShapeCellTileColor",
    )
    val glyphColor by animateColorAsState(
        targetValue = if (selected) {
            colorScheme.primary
        } else {
            colorScheme.onSurfaceVariant.copy(alpha = 0.76f)
        },
        animationSpec = motion.effectsFast(),
        label = "ShapeCellGlyphColor",
    )

    Column(
        modifier = modifier
            .pressScale(interactionSource = interactionSource, pressedScale = 0.92f)
            .clip(SmoothRoundedShape(16.dp))
            .background(tileColor)
            .then(
                if (selected) {
                    Modifier.border(
                        width = 1.5.dp,
                        color = colorScheme.primary,
                        shape = SmoothRoundedShape(16.dp),
                    )
                } else {
                    Modifier
                },
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.72f)
                .aspectRatio(1f)
                .clip(normalizedShape)
                .background(glyphColor),
        )
        Text(
            text = entry.name,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SurfaceCornerControlsSection(
    cornerStyle: ExpressiveCornerStyle,
    cornerScale: Float,
    surfaceContrast: Float,
    isDark: Boolean,
    onCornerStyleChange: (ExpressiveCornerStyle) -> Unit,
    onCornerScaleChange: (Float) -> Unit,
    onCornerScaleDetentSnap: () -> Unit,
    onSurfaceContrastChange: (Float) -> Unit,
    onSurfaceContrastFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val clampedScale = cornerScale.coerceIn(0.5f, 1.5f)
    val clampedContrast = surfaceContrast.coerceIn(0f, 1f)
    val previewShape = rememberDynamicSurfaceShape(
        cornerStyle = cornerStyle,
        cornerScale = clampedScale,
    )
    val previewContainerColor = lerp(
        start = colorScheme.surfaceContainerLow,
        stop = colorScheme.surfaceContainerHighest,
        fraction = clampedContrast,
    )
    val previewBorderColor = colorScheme.outline.copy(
        alpha = 0.16f + 0.56f * clampedContrast,
    )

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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Surface Geometry",
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    color = colorScheme.onSurface,
                )
                Text(
                    text = "Customize card corners, roundness scale, and tonal contrast",
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                )
            }

            ExpressiveConnectedButtonGroup(
                options = CornerStyleOptions,
                selectedOption = cornerStyle,
                onOptionSelected = onCornerStyleChange,
                label = { style ->
                    when (style) {
                        ExpressiveCornerStyle.SQUIRCLE -> "Squircle"
                        ExpressiveCornerStyle.ROUNDED -> "Rounded"
                        ExpressiveCornerStyle.CUT -> "Cut"
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )

            // Corner Roundness Scale slider (CookieHorizontalSlider)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Corner Roundness Scale",
                        style = MaterialTheme.typography.labelLarge,
                        color = colorScheme.onSurface,
                    )
                    Text(
                        text = String.format(Locale.US, "%.2fx", clampedScale),
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        color = colorScheme.primary,
                    )
                }
                CookieHorizontalSlider(
                    value = clampedScale,
                    onValueChange = onCornerScaleChange,
                    valueRange = 0.5f..1.5f,
                    centerSnapValue = 1.0f,
                    onDetentSnap = onCornerScaleDetentSnap,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Surface Contrast slider (WaveSlider)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Surface Contrast",
                        style = MaterialTheme.typography.labelLarge,
                        color = colorScheme.onSurface,
                    )
                    Text(
                        text = "${(clampedContrast * 100f).roundToInt()}%",
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        color = colorScheme.primary,
                    )
                }
                WaveSlider(
                    value = clampedContrast,
                    onValueChange = onSurfaceContrastChange,
                    valueRange = 0f..1f,
                    onValueChangeFinished = onSurfaceContrastFinished,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Live Preview Card dynamically styled with cornerStyle, cornerScale, and surfaceContrast
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = previewShape,
                color = previewContainerColor,
                border = BorderStroke(1.dp, previewBorderColor),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(
                                rememberDynamicSurfaceShape(
                                    cornerStyle = cornerStyle,
                                    cornerScale = clampedScale * 0.72f,
                                ),
                            )
                            .background(colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "Live Surface Preview",
                            style = MaterialTheme.typography.titleSmallEmphasized,
                            color = colorScheme.onSurface,
                        )
                        val styleName = when (cornerStyle) {
                            ExpressiveCornerStyle.SQUIRCLE -> "Squircle"
                            ExpressiveCornerStyle.ROUNDED -> "Rounded"
                            ExpressiveCornerStyle.CUT -> "Cut"
                        }
                        Text(
                            text = "$styleName · ${(24f * clampedScale).roundToInt()}dp · ${(clampedContrast * 100f).roundToInt()}% contrast",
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

@Composable
private fun rememberDynamicSurfaceShape(
    cornerStyle: ExpressiveCornerStyle,
    cornerScale: Float,
): Shape {
    val radiusDp = (24f * cornerScale.coerceIn(0.25f, 1.5f)).dp
    return remember(cornerStyle, radiusDp) {
        when (cornerStyle) {
            ExpressiveCornerStyle.SQUIRCLE -> SmoothRoundedShape(radiusDp)
            ExpressiveCornerStyle.ROUNDED -> RoundedCornerShape(radiusDp)
            ExpressiveCornerStyle.CUT -> CutCornerShape(radiusDp)
        }
    }
}
