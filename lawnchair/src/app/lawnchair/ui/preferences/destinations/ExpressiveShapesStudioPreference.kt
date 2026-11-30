@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
)

package app.lawnchair.ui.preferences.destinations

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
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
import app.lawnchair.ui.expressive.MaterialShapeCatalog
import app.lawnchair.ui.expressive.MaterialShapeEntry
import app.lawnchair.ui.expressive.MaterialShapeFamily
import app.lawnchair.ui.expressive.MorphBlob
import app.lawnchair.ui.expressive.NormalizedMaterialShape
import app.lawnchair.ui.expressive.SmoothRoundedShape
import app.lawnchair.ui.expressive.WaveSlider
import app.lawnchair.ui.expressive.pressScale
import app.lawnchair.ui.expressive.rememberExpressiveSettingsStore
import app.lawnchair.ui.preferences.LocalNavController
import app.lawnchair.ui.preferences.components.WallpaperPreview
import app.lawnchair.ui.preferences.components.WithWallpaper
import app.lawnchair.ui.preferences.components.layout.PreferenceLayout
import app.lawnchair.ui.preferences.navigation.GeneralAdvancedIcons
import app.lawnchair.ui.preferences.navigation.GeneralIconPack
import app.lawnchair.ui.preferences.navigation.GeneralThemedIcons
import app.lawnchair.ui.theme.isSelectedThemeDark
import kotlin.math.roundToInt

private val CornerStyleOptions = listOf(
    ExpressiveCornerStyle.SQUIRCLE,
    ExpressiveCornerStyle.ROUNDED,
    ExpressiveCornerStyle.CUT,
)

/**
 * OG Expressive Shapes & Surfaces Studio:
 * - Live Wallpaper + 112.dp MorphBlob stage
 * - All 35 real Material 3 Expressive icon shapes wired to [preferenceManager2().iconShape]
 * - Live Surface Corner Style, Corner Scale, and Surface Contrast controls
 * - Merged Icon Pack, Themed Icons, and Advanced Icons links
 */
@Composable
fun ExpressiveShapesStudioPreference(
    modifier: Modifier = Modifier,
) {
    val store = rememberExpressiveSettingsStore()
    val settings by store.state.collectAsStateWithLifecycle()
    val haptics = LocalExpressiveHaptics.current
    val navController = LocalNavController.current
    val iconShapeAdapter = preferenceManager2().iconShape.getAdapter()
    val isDark = isSelectedThemeDark
    val isWideScreen = LocalConfiguration.current.screenWidthDp >= 600

    var selectedFamily by remember { mutableStateOf<MaterialShapeFamily?>(null) }

    val allEntries = MaterialShapeCatalog.all
    val allPolygons = remember(allEntries) { allEntries.map { it.polygon } }
    val selectedIndex = remember(settings.selectedIconShapeId, allEntries) {
        allEntries.indexOfFirst { it.id == settings.selectedIconShapeId }.coerceAtLeast(0)
    }
    val selectedEntry = allEntries[selectedIndex]
    val filteredEntries = remember(selectedFamily) {
        if (selectedFamily == null) allEntries else MaterialShapeCatalog.byFamily(selectedFamily!!)
    }

    PreferenceLayout(
        label = "Shapes & Surfaces",
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // OG Live Wallpaper + 112.dp MorphBlob Stage
        WithWallpaper(displayWallpaperButton = false) { wallpaper ->
            val cs = MaterialTheme.colorScheme
            val scrim = if (isDark) {
                Brush.verticalGradient(
                    listOf(cs.surfaceContainerHigh.copy(alpha = 0.55f), cs.surfaceContainerLowest.copy(alpha = 0.85f)),
                )
            } else {
                Brush.verticalGradient(
                    listOf(cs.primaryContainer.copy(alpha = 0.68f), cs.surfaceContainerLow.copy(alpha = 0.86f)),
                )
            }
            Surface(
                shape = ExpressiveShapes.Hero,
                color = cs.primaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(210.dp)
                    .clip(ExpressiveShapes.Hero),
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (wallpaper != null) {
                        WallpaperPreview(
                            wallpaper = wallpaper,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(210.dp),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .background(scrim),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        MorphBlob(
                            polygons = allPolygons,
                            currentIndex = selectedIndex,
                            color = cs.primaryContainer,
                            modifier = Modifier.size(112.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = cs.onPrimaryContainer,
                                modifier = Modifier.size(36.dp),
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = cs.surfaceContainerHigh.copy(alpha = 0.9f),
                            contentColor = cs.onSurface,
                        ) {
                            Text(
                                text = "${selectedEntry.name} · Applied to Home & Drawer icons",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }
        }

        // Family Filter Pills
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(key = "all") {
                FamilyFilterPill(
                    label = "All",
                    selected = selectedFamily == null,
                    onClick = {
                        haptics.perform(ExpressiveHapticEvent.SELECTION)
                        selectedFamily = null
                    },
                )
            }
            items(MaterialShapeFamily.entries, key = { it.name }) { family ->
                FamilyFilterPill(
                    label = family.name,
                    selected = selectedFamily == family,
                    onClick = {
                        haptics.perform(ExpressiveHapticEvent.SELECTION)
                        selectedFamily = family
                    },
                )
            }
        }

        // 35 Real Icon Shapes Grid
        Surface(
            shape = SmoothRoundedShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            val columns = if (isWideScreen) 7 else 5
            val rows = filteredEntries.chunked(columns)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rows.forEach { rowEntries ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowEntries.forEach { entry ->
                            ShapeTileItem(
                                entry = entry,
                                selected = entry.id == settings.selectedIconShapeId,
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

        // Surface Corner Style, Roundness Scale & Contrast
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
                    text = "Surface Corners",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Corner Roundness",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${(settings.cornerScale * 100f).roundToInt()}%",
                        style = MaterialTheme.typography.labelMedium,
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Surface Contrast",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${(settings.surfaceContrast * 100f).roundToInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                WaveSlider(
                    value = settings.surfaceContrast.coerceIn(0f, 1f),
                    onValueChange = { store.setSurfaceContrast(it) },
                    valueRange = 0f..1f,
                    onValueChangeFinished = { haptics.perform(ExpressiveHapticEvent.LIGHT) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        // Merged Icon Pack, Themed Icons & Advanced Icons links
        Text(
            text = "ICON PACK & THEMING",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 24.dp),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(SmoothRoundedShape(24.dp)),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            IconLinkRow(
                title = "Icon Pack",
                subtitle = "Choose installed icon packs for all apps",
                icon = Icons.Rounded.GridView,
                onClick = {
                    haptics.perform(ExpressiveHapticEvent.SELECTION)
                    navController.navigate(GeneralIconPack)
                },
            )
            IconLinkRow(
                title = "Themed Icons",
                subtitle = "Dynamic Material You monochrome icon styling",
                icon = Icons.Rounded.AutoAwesome,
                onClick = {
                    haptics.perform(ExpressiveHapticEvent.SELECTION)
                    navController.navigate(GeneralThemedIcons)
                },
            )
            IconLinkRow(
                title = "Advanced Icon Options",
                subtitle = "Adaptive icon wrapping and icon sizing",
                icon = Icons.Rounded.Tune,
                onClick = {
                    haptics.perform(ExpressiveHapticEvent.SELECTION)
                    navController.navigate(GeneralAdvancedIcons)
                },
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun IconLinkRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interactionSource, pressedScale = 0.98f)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(SmoothRoundedShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun FamilyFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val bg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        label = "familyPillBg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "familyPillFg",
    )

    Surface(
        shape = CircleShape,
        color = bg,
        contentColor = fg,
        modifier = Modifier
            .pressScale(interactionSource, pressedScale = 0.92f)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun ShapeTileItem(
    entry: MaterialShapeEntry,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = remember(entry.id) { NormalizedMaterialShape(entry.polygon) }
    val tileBg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        label = "shapeTileBg",
    )
    val glyphColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
        label = "shapeGlyphColor",
    )
    val tileBorderColor = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .pressScale(interactionSource, pressedScale = 0.92f)
            .clip(SmoothRoundedShape(14.dp))
            .background(tileBg)
            .border(1.5.dp, tileBorderColor, SmoothRoundedShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(vertical = 8.dp, horizontal = 4.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.68f)
                .aspectRatio(1f)
                .clip(shape)
                .background(glyphColor),
        )
        Text(
            text = entry.name,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}
