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

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class ExpressiveThemePreset {
    DYNAMIC_WALLPAPER,
    RELAY_EMBER,
    PURE_BLACK,
}

enum class ExpressiveCornerStyle {
    SQUIRCLE,
    ROUNDED,
    CUT,
}

@Immutable
data class ExpressiveSettingsState(
    val themePreset: ExpressiveThemePreset = ExpressiveThemePreset.DYNAMIC_WALLPAPER,
    val reducedMotion: Boolean = false,
    val hapticPreset: ExpressiveHapticPreset = ExpressiveHapticPreset.ORION_WAVEFORM,
    val cornerStyle: ExpressiveCornerStyle = ExpressiveCornerStyle.SQUIRCLE,
    val cornerScale: Float = 1f,
    val selectedIconShapeId: String = "cookie_4_sided",
    val surfaceContrast: Float = 0.5f,
    val useBentoDashboard: Boolean = true,
    val bentoOrder: List<String> = emptyList(),
    val springStiffnessScale: Float = 1f,
    val springBounceScale: Float = 1f,
    val uiSoundEffects: Boolean = false,
    val heroSmartspaceStyle: String = "pill",
    val stackedWidgetsEnabled: Boolean = true,
    val perIconSwipeActions: Boolean = true,
    val drawerLayoutStyle: String = "grid",
    val spotlightFuzzySearch: Boolean = true,
    val spotlightQuickActions: Boolean = true,
    val edgePanelEnabled: Boolean = false,
    val edgePanelSide: String = "right",
    val edgePanelTriggerWidthDp: Float = 24f,
    val tabletDualColumnDock: Boolean = true,
    val quickstepBlurIntensity: Float = 0.6f,
    val quickstepCardCornerScale: Float = 1f,
)

class ExpressiveSettingsStore private constructor(context: Context) {
    private val prefs: SharedPreferences =
        (context.applicationContext ?: context).getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(loadInitialState())
    val state: StateFlow<ExpressiveSettingsState> = _state.asStateFlow()

    private fun loadInitialState(): ExpressiveSettingsState {
        val defaults = ExpressiveSettingsState()
        val themePreset = prefs.getString(KEY_THEME_PRESET, null)
            ?.let { runCatching { ExpressiveThemePreset.valueOf(it) }.getOrNull() }
            ?: defaults.themePreset
        val reducedMotion = prefs.getBoolean(KEY_REDUCED_MOTION, defaults.reducedMotion)
        val hapticPreset = prefs.getString(KEY_HAPTIC_PRESET, null)
            ?.let { runCatching { ExpressiveHapticPreset.valueOf(it) }.getOrNull() }
            ?: defaults.hapticPreset
        val cornerStyle = prefs.getString(KEY_CORNER_STYLE, null)
            ?.let { runCatching { ExpressiveCornerStyle.valueOf(it) }.getOrNull() }
            ?: defaults.cornerStyle
        val cornerScale = prefs.getFloat(KEY_CORNER_SCALE, defaults.cornerScale)
            .coerceIn(0.5f, 1.5f)
        val selectedIconShapeId = prefs.getString(KEY_SELECTED_ICON_SHAPE_ID, null)
            ?.takeIf { it.isNotBlank() }
            ?: defaults.selectedIconShapeId
        val surfaceContrast = prefs.getFloat(KEY_SURFACE_CONTRAST, defaults.surfaceContrast)
            .coerceIn(0f, 1f)
        val useBentoDashboard = prefs.getBoolean(KEY_USE_BENTO_DASHBOARD, defaults.useBentoDashboard)
        val bentoOrder = prefs.getString(KEY_BENTO_ORDER, null)
            ?.split(',')
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?: defaults.bentoOrder
        val springStiffnessScale = prefs.getFloat(KEY_SPRING_STIFFNESS_SCALE, defaults.springStiffnessScale)
            .coerceIn(0.6f, 1.5f)
        val springBounceScale = prefs.getFloat(KEY_SPRING_BOUNCE_SCALE, defaults.springBounceScale)
            .coerceIn(0.5f, 1.4f)
        val uiSoundEffects = prefs.getBoolean(KEY_UI_SOUND_EFFECTS, defaults.uiSoundEffects)
        val heroSmartspaceStyle = prefs.getString(KEY_HERO_SMARTSPACE_STYLE, null)
            ?.takeIf { it.isNotBlank() }
            ?: defaults.heroSmartspaceStyle
        val stackedWidgetsEnabled = prefs.getBoolean(KEY_STACKED_WIDGETS_ENABLED, defaults.stackedWidgetsEnabled)
        val perIconSwipeActions = prefs.getBoolean(KEY_PER_ICON_SWIPE_ACTIONS, defaults.perIconSwipeActions)
        val drawerLayoutStyle = prefs.getString(KEY_DRAWER_LAYOUT_STYLE, null)
            ?.takeIf { it.isNotBlank() }
            ?: defaults.drawerLayoutStyle
        val spotlightFuzzySearch = prefs.getBoolean(KEY_SPOTLIGHT_FUZZY_SEARCH, defaults.spotlightFuzzySearch)
        val spotlightQuickActions = prefs.getBoolean(KEY_SPOTLIGHT_QUICK_ACTIONS, defaults.spotlightQuickActions)
        val edgePanelEnabled = prefs.getBoolean(KEY_EDGE_PANEL_ENABLED, defaults.edgePanelEnabled)
        val edgePanelSide = prefs.getString(KEY_EDGE_PANEL_SIDE, null)
            ?.takeIf { it.isNotBlank() }
            ?: defaults.edgePanelSide
        val edgePanelTriggerWidthDp = prefs.getFloat(KEY_EDGE_PANEL_TRIGGER_WIDTH_DP, defaults.edgePanelTriggerWidthDp)
            .coerceIn(16f, 40f)
        val tabletDualColumnDock = prefs.getBoolean(KEY_TABLET_DUAL_COLUMN_DOCK, defaults.tabletDualColumnDock)
        val quickstepBlurIntensity = prefs.getFloat(KEY_QUICKSTEP_BLUR_INTENSITY, defaults.quickstepBlurIntensity)
            .coerceIn(0f, 1f)
        val quickstepCardCornerScale = prefs.getFloat(KEY_QUICKSTEP_CARD_CORNER_SCALE, defaults.quickstepCardCornerScale)
            .coerceIn(0.5f, 1.5f)

        return ExpressiveSettingsState(
            themePreset = themePreset,
            reducedMotion = reducedMotion,
            hapticPreset = hapticPreset,
            cornerStyle = cornerStyle,
            cornerScale = cornerScale,
            selectedIconShapeId = selectedIconShapeId,
            surfaceContrast = surfaceContrast,
            useBentoDashboard = useBentoDashboard,
            bentoOrder = bentoOrder,
            springStiffnessScale = springStiffnessScale,
            springBounceScale = springBounceScale,
            uiSoundEffects = uiSoundEffects,
            heroSmartspaceStyle = heroSmartspaceStyle,
            stackedWidgetsEnabled = stackedWidgetsEnabled,
            perIconSwipeActions = perIconSwipeActions,
            drawerLayoutStyle = drawerLayoutStyle,
            spotlightFuzzySearch = spotlightFuzzySearch,
            spotlightQuickActions = spotlightQuickActions,
            edgePanelEnabled = edgePanelEnabled,
            edgePanelSide = edgePanelSide,
            edgePanelTriggerWidthDp = edgePanelTriggerWidthDp,
            tabletDualColumnDock = tabletDualColumnDock,
            quickstepBlurIntensity = quickstepBlurIntensity,
            quickstepCardCornerScale = quickstepCardCornerScale,
        )
    }

    fun setThemePreset(preset: ExpressiveThemePreset) {
        prefs.edit().putString(KEY_THEME_PRESET, preset.name).apply()
        _state.update { it.copy(themePreset = preset) }
    }

    fun setReducedMotion(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_REDUCED_MOTION, enabled).apply()
        _state.update { it.copy(reducedMotion = enabled) }
    }

    fun setHapticPreset(preset: ExpressiveHapticPreset) {
        prefs.edit().putString(KEY_HAPTIC_PRESET, preset.name).apply()
        _state.update { it.copy(hapticPreset = preset) }
    }

    fun setCornerStyle(style: ExpressiveCornerStyle) {
        prefs.edit().putString(KEY_CORNER_STYLE, style.name).apply()
        _state.update { it.copy(cornerStyle = style) }
    }

    fun setCornerScale(scale: Float) {
        val clamped = scale.coerceIn(0.5f, 1.5f)
        prefs.edit().putFloat(KEY_CORNER_SCALE, clamped).apply()
        _state.update { it.copy(cornerScale = clamped) }
    }

    fun setSelectedIconShapeId(id: String) {
        prefs.edit().putString(KEY_SELECTED_ICON_SHAPE_ID, id).apply()
        _state.update { it.copy(selectedIconShapeId = id) }
    }

    fun setSurfaceContrast(contrast: Float) {
        val clamped = contrast.coerceIn(0f, 1f)
        prefs.edit().putFloat(KEY_SURFACE_CONTRAST, clamped).apply()
        _state.update { it.copy(surfaceContrast = clamped) }
    }

    fun setUseBentoDashboard(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_USE_BENTO_DASHBOARD, enabled).apply()
        _state.update { it.copy(useBentoDashboard = enabled) }
    }

    fun setBentoOrder(order: List<String>) {
        val cleaned = order.map { it.trim() }.filter { it.isNotEmpty() }
        prefs.edit().putString(KEY_BENTO_ORDER, cleaned.joinToString(",")).apply()
        _state.update { it.copy(bentoOrder = cleaned) }
    }

    fun resetBentoOrder() {
        prefs.edit().remove(KEY_BENTO_ORDER).apply()
        _state.update { it.copy(bentoOrder = emptyList()) }
    }

    fun setSpringStiffnessScale(value: Float) {
        val clamped = value.coerceIn(0.6f, 1.5f)
        prefs.edit().putFloat(KEY_SPRING_STIFFNESS_SCALE, clamped).apply()
        _state.update { it.copy(springStiffnessScale = clamped) }
    }

    fun setSpringBounceScale(value: Float) {
        val clamped = value.coerceIn(0.5f, 1.4f)
        prefs.edit().putFloat(KEY_SPRING_BOUNCE_SCALE, clamped).apply()
        _state.update { it.copy(springBounceScale = clamped) }
    }

    fun setUiSoundEffects(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_UI_SOUND_EFFECTS, enabled).apply()
        _state.update { it.copy(uiSoundEffects = enabled) }
    }

    fun setHeroSmartspaceStyle(style: String) {
        prefs.edit().putString(KEY_HERO_SMARTSPACE_STYLE, style).apply()
        _state.update { it.copy(heroSmartspaceStyle = style) }
    }

    fun setStackedWidgetsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_STACKED_WIDGETS_ENABLED, enabled).apply()
        _state.update { it.copy(stackedWidgetsEnabled = enabled) }
    }

    fun setPerIconSwipeActions(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_PER_ICON_SWIPE_ACTIONS, enabled).apply()
        _state.update { it.copy(perIconSwipeActions = enabled) }
    }

    fun setDrawerLayoutStyle(style: String) {
        prefs.edit().putString(KEY_DRAWER_LAYOUT_STYLE, style).apply()
        _state.update { it.copy(drawerLayoutStyle = style) }
    }

    fun setSpotlightFuzzySearch(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SPOTLIGHT_FUZZY_SEARCH, enabled).apply()
        _state.update { it.copy(spotlightFuzzySearch = enabled) }
    }

    fun setSpotlightQuickActions(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SPOTLIGHT_QUICK_ACTIONS, enabled).apply()
        _state.update { it.copy(spotlightQuickActions = enabled) }
    }

    fun setEdgePanelEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_EDGE_PANEL_ENABLED, enabled).apply()
        _state.update { it.copy(edgePanelEnabled = enabled) }
    }

    fun setEdgePanelSide(side: String) {
        prefs.edit().putString(KEY_EDGE_PANEL_SIDE, side).apply()
        _state.update { it.copy(edgePanelSide = side) }
    }

    fun setEdgePanelTriggerWidthDp(widthDp: Float) {
        val clamped = widthDp.coerceIn(16f, 40f)
        prefs.edit().putFloat(KEY_EDGE_PANEL_TRIGGER_WIDTH_DP, clamped).apply()
        _state.update { it.copy(edgePanelTriggerWidthDp = clamped) }
    }

    fun setTabletDualColumnDock(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_TABLET_DUAL_COLUMN_DOCK, enabled).apply()
        _state.update { it.copy(tabletDualColumnDock = enabled) }
    }

    fun setQuickstepBlurIntensity(value: Float) {
        val clamped = value.coerceIn(0f, 1f)
        prefs.edit().putFloat(KEY_QUICKSTEP_BLUR_INTENSITY, clamped).apply()
        _state.update { it.copy(quickstepBlurIntensity = clamped) }
    }

    fun setQuickstepCardCornerScale(value: Float) {
        val clamped = value.coerceIn(0.5f, 1.5f)
        prefs.edit().putFloat(KEY_QUICKSTEP_CARD_CORNER_SCALE, clamped).apply()
        _state.update { it.copy(quickstepCardCornerScale = clamped) }
    }

    companion object {
        private const val PREFS_NAME = "lawnchair_expressive_prefs"
        private const val KEY_THEME_PRESET = "theme_preset"
        private const val KEY_REDUCED_MOTION = "reduced_motion"
        private const val KEY_HAPTIC_PRESET = "haptic_preset"
        private const val KEY_CORNER_STYLE = "corner_style"
        private const val KEY_CORNER_SCALE = "corner_scale"
        private const val KEY_SELECTED_ICON_SHAPE_ID = "selected_icon_shape_id"
        private const val KEY_SURFACE_CONTRAST = "surface_contrast"
        private const val KEY_USE_BENTO_DASHBOARD = "use_bento_dashboard"
        private const val KEY_BENTO_ORDER = "bento_order"
        private const val KEY_SPRING_STIFFNESS_SCALE = "spring_stiffness_scale"
        private const val KEY_SPRING_BOUNCE_SCALE = "spring_bounce_scale"
        private const val KEY_UI_SOUND_EFFECTS = "ui_sound_effects"
        private const val KEY_HERO_SMARTSPACE_STYLE = "hero_smartspace_style"
        private const val KEY_STACKED_WIDGETS_ENABLED = "stacked_widgets_enabled"
        private const val KEY_PER_ICON_SWIPE_ACTIONS = "per_icon_swipe_actions"
        private const val KEY_DRAWER_LAYOUT_STYLE = "drawer_layout_style"
        private const val KEY_SPOTLIGHT_FUZZY_SEARCH = "spotlight_fuzzy_search"
        private const val KEY_SPOTLIGHT_QUICK_ACTIONS = "spotlight_quick_actions"
        private const val KEY_EDGE_PANEL_ENABLED = "edge_panel_enabled"
        private const val KEY_EDGE_PANEL_SIDE = "edge_panel_side"
        private const val KEY_EDGE_PANEL_TRIGGER_WIDTH_DP = "edge_panel_trigger_width_dp"
        private const val KEY_TABLET_DUAL_COLUMN_DOCK = "tablet_dual_column_dock"
        private const val KEY_QUICKSTEP_BLUR_INTENSITY = "quickstep_blur_intensity"
        private const val KEY_QUICKSTEP_CARD_CORNER_SCALE = "quickstep_card_corner_scale"

        @Volatile
        private var instance: ExpressiveSettingsStore? = null

        fun getInstance(context: Context): ExpressiveSettingsStore =
            instance ?: synchronized(this) {
                instance ?: ExpressiveSettingsStore(context.applicationContext ?: context).also {
                    instance = it
                }
            }
    }
}

@Composable
fun rememberExpressiveSettingsStore(): ExpressiveSettingsStore {
    val context = LocalContext.current
    return remember(context) { ExpressiveSettingsStore.getInstance(context) }
}
