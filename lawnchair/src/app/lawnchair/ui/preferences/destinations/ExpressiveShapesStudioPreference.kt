@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
)

package app.lawnchair.ui.preferences.destinations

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
import app.lawnchair.ui.expressive.ExpressiveHapticEvent
import app.lawnchair.ui.expressive.LocalExpressiveHaptics
import app.lawnchair.ui.expressive.MaterialShapeCatalog
import app.lawnchair.ui.expressive.MaterialShapeEntry
import app.lawnchair.ui.expressive.MaterialShapeFamily
import app.lawnchair.ui.expressive.MorphBlob
import app.lawnchair.ui.expressive.NormalizedMaterialShape
import app.lawnchair.ui.expressive.SmoothRoundedShape
import app.lawnchair.ui.expressive.pressScale
import app.lawnchair.ui.expressive.rememberExpressiveSettingsStore
import app.lawnchair.ui.preferences.LocalNavController
import app.lawnchair.ui.preferences.components.layout.PreferenceLayout
import app.lawnchair.ui.preferences.navigation.GeneralAdvancedIcons
import app.lawnchair.ui.preferences.navigation.GeneralIconPack
import app.lawnchair.ui.preferences.navigation.GeneralThemedIcons
import app.lawnchair.ui.theme.isSelectedThemeDark

/**
 * Unified Icons & Shapes studio:
 * - Real 35-shape launcher icon picker wired directly to [preferenceManager2().iconShape]
 * - Direct grouped rows for Icon Pack, Themed Icons, and Advanced Icon settings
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

    val cardBorderColor = if (isDark) {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f)
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    PreferenceLayout(
        label = "Icons & Shapes",
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Live Icon Shape Stage
        Surface(
            shape = SmoothRoundedShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, cardBorderColor),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                MorphBlob(
                    polygons = allPolygons,
                    currentIndex = selectedIndex,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(84.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(30.dp),
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = selectedEntry.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Applied to Home Screen & App Drawer icons",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Section: Icon Pack & Theming (merged directly here)
        Text(
            text = "ICON PACK & THEMING",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            IconLinkRow(
                title = "Icon Pack",
                subtitle = "Choose installed icon packs for all apps",
                icon = Icons.Rounded.GridView,
                isDark = isDark,
                onClick = {
                    haptics.perform(ExpressiveHapticEvent.SELECTION)
                    navController.navigate(GeneralIconPack)
                },
            )
            IconLinkRow(
                title = "Themed Icons",
                subtitle = "Dynamic Material You monochrome icon styling",
                icon = Icons.Rounded.AutoAwesome,
                isDark = isDark,
                onClick = {
                    haptics.perform(ExpressiveHapticEvent.SELECTION)
                    navController.navigate(GeneralThemedIcons)
                },
            )
            IconLinkRow(
                title = "Advanced Icon Options",
                subtitle = "Adaptive icon wrapping and icon sizing",
                icon = Icons.Rounded.Tune,
                isDark = isDark,
                onClick = {
                    haptics.perform(ExpressiveHapticEvent.SELECTION)
                    navController.navigate(GeneralAdvancedIcons)
                },
            )
        }

        // Section: 35 Real Icon Shapes
        Text(
            text = "ICON SHAPE (${allEntries.size} SHAPES)",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp),
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(key = "all") {
                FamilyFilterPill(
                    label = "All",
                    selected = selectedFamily == null,
                    isDark = isDark,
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
                    isDark = isDark,
                    onClick = {
                        haptics.perform(ExpressiveHapticEvent.SELECTION)
                        selectedFamily = family
                    },
                )
            }
        }

        Surface(
            shape = SmoothRoundedShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, cardBorderColor),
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

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun IconLinkRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isDark: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val borderColor = if (isDark) {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f)
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    val rowShape = SmoothRoundedShape(18.dp)

    Surface(
        shape = rowShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interactionSource)
            .clip(rowShape)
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
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.16f else 0.10f)),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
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
    isDark: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val bg by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        label = "familyPillBg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "familyPillFg",
    )
    val border = if (selected) {
        MaterialTheme.colorScheme.primary
    } else if (isDark) {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f)
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        shape = CircleShape,
        color = bg,
        contentColor = fg,
        border = BorderStroke(1.dp, border),
        modifier = Modifier
            .pressScale(interactionSource)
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
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = remember(entry.id) { NormalizedMaterialShape(entry.polygon) }
    val tileBg by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.22f else 0.12f)
        } else {
            Color.Transparent
        },
        label = "shapeTileBg",
    )
    val glyphColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
        },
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
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}
