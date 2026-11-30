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
    val edgePanelEnabled: Boolean = false,
    val edgePanelSide: String = "right",
    val edgePanelTriggerWidthDp: Float = 24f,
)

class ExpressiveSettingsStore private constructor(context: Context) {
    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE,
    )

    private val _state = MutableStateFlow(loadInitialState())
    val state: StateFlow<ExpressiveSettingsState> = _state.asStateFlow()

    private fun loadInitialState(): ExpressiveSettingsState {
        val themePreset = prefs.getString(KEY_THEME_PRESET, null)
            ?.let { runCatching { ExpressiveThemePreset.valueOf(it) }.getOrNull() }
            ?: ExpressiveThemePreset.DYNAMIC_WALLPAPER
        val reducedMotion = prefs.getBoolean(KEY_REDUCED_MOTION, false)
        val hapticPreset = prefs.getString(KEY_HAPTIC_PRESET, null)
            ?.let { runCatching { ExpressiveHapticPreset.valueOf(it) }.getOrNull() }
            ?: ExpressiveHapticPreset.ORION_WAVEFORM
        val cornerStyle = prefs.getString(KEY_CORNER_STYLE, null)
            ?.let { runCatching { ExpressiveCornerStyle.valueOf(it) }.getOrNull() }
            ?: ExpressiveCornerStyle.SQUIRCLE
        val cornerScale = prefs.getFloat(KEY_CORNER_SCALE, 1f).coerceIn(0.5f, 1.5f)
        val selectedIconShapeId = prefs.getString(KEY_SELECTED_ICON_SHAPE_ID, "cookie_4_sided")
            .orEmpty()
            .ifBlank { "cookie_4_sided" }
        val surfaceContrast = prefs.getFloat(KEY_SURFACE_CONTRAST, 0.5f).coerceIn(0f, 1f)
        val useBentoDashboard = prefs.getBoolean(KEY_USE_BENTO_DASHBOARD, true)
        val bentoOrder = prefs.getString(KEY_BENTO_ORDER, "")
            .orEmpty()
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        val springStiffnessScale = prefs.getFloat(KEY_SPRING_STIFFNESS_SCALE, 1f).coerceIn(0.6f, 1.5f)
        val springBounceScale = prefs.getFloat(KEY_SPRING_BOUNCE_SCALE, 1f).coerceIn(0.5f, 1.4f)
        val uiSoundEffects = prefs.getBoolean(KEY_UI_SOUND_EFFECTS, false)
        val edgePanelEnabled = prefs.getBoolean(KEY_EDGE_PANEL_ENABLED, false)
        val edgePanelSide = prefs.getString(KEY_EDGE_PANEL_SIDE, "right")
            ?.takeIf { it == "left" || it == "right" } ?: "right"
        val edgePanelTriggerWidthDp = prefs.getFloat(KEY_EDGE_PANEL_WIDTH_DP, 24f).coerceIn(16f, 40f)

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
            edgePanelEnabled = edgePanelEnabled,
            edgePanelSide = edgePanelSide,
            edgePanelTriggerWidthDp = edgePanelTriggerWidthDp,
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
        val cleaned = id.trim().ifBlank { "cookie_4_sided" }
        prefs.edit().putString(KEY_SELECTED_ICON_SHAPE_ID, cleaned).apply()
        _state.update { it.copy(selectedIconShapeId = cleaned) }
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
        val cleaned = order.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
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

    fun setEdgePanelEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_EDGE_PANEL_ENABLED, enabled).apply()
        _state.update { it.copy(edgePanelEnabled = enabled) }
    }

    fun setEdgePanelSide(side: String) {
        val cleaned = if (side == "left") "left" else "right"
        prefs.edit().putString(KEY_EDGE_PANEL_SIDE, cleaned).apply()
        _state.update { it.copy(edgePanelSide = cleaned) }
    }

    fun setEdgePanelTriggerWidthDp(widthDp: Float) {
        val clamped = widthDp.coerceIn(16f, 40f)
        prefs.edit().putFloat(KEY_EDGE_PANEL_WIDTH_DP, clamped).apply()
        _state.update { it.copy(edgePanelTriggerWidthDp = clamped) }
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
        private const val KEY_EDGE_PANEL_ENABLED = "edge_panel_enabled"
        private const val KEY_EDGE_PANEL_SIDE = "edge_panel_side"
        private const val KEY_EDGE_PANEL_WIDTH_DP = "edge_panel_width_dp"

        @Volatile
        private var instance: ExpressiveSettingsStore? = null

        fun getInstance(context: Context): ExpressiveSettingsStore =
            instance ?: synchronized(this) {
                instance ?: ExpressiveSettingsStore(context).also { instance = it }
            }
    }
}

@Composable
fun rememberExpressiveSettingsStore(): ExpressiveSettingsStore {
    val context = LocalContext.current
    return remember(context) { ExpressiveSettingsStore.getInstance(context) }
}
