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

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.roundToInt
import kotlin.math.roundToLong

private const val LIGHT_EVENT_DEBOUNCE_MS = 40L

/**
 * Intensity preset scaling the custom waveform haptics.
 */
enum class ExpressiveHapticPreset {
    OFF,
    SUBTLE_TICK,
    ORION_WAVEFORM,
    HEAVY_EXPRESSIVE,
}

/**
 * Semantic haptic events mapped to Orion custom waveform timings and amplitudes.
 */
enum class ExpressiveHapticEvent {
    SELECTION,
    LIGHT,
    MEDIUM,
    HEAVY,
    SUCCESS,
    WARNING,
    ERROR,
    TOGGLE_ON,
    TOGGLE_OFF,
    DRAG_SNAP,
}

private class WaveformSpec(
    val timings: LongArray,
    val amplitudes: IntArray,
)

/**
 * Custom waveform haptic engine using [VibrationEffect.createWaveform] with debounce
 * protection on rapid light/selection ticks and graceful fallback when hardware or
 * permissions are unavailable.
 */
@Stable
class ExpressiveHaptics private constructor(
    private val vibrator: Vibrator?,
    private val audioManager: AudioManager?,
    val preset: ExpressiveHapticPreset,
    val soundEffectsEnabled: Boolean = false,
) {
    private val lastLightTickMs = AtomicLong(0L)

    constructor(
        context: Context,
        preset: ExpressiveHapticPreset = ExpressiveHapticPreset.ORION_WAVEFORM,
        soundEffectsEnabled: Boolean = false,
    ) : this(
        vibrator = resolveVibrator(context),
        audioManager = resolveAudioManager(context),
        preset = preset,
        soundEffectsEnabled = soundEffectsEnabled,
    )

    operator fun invoke(event: ExpressiveHapticEvent) = perform(event)

    /**
     * Plays a distinct, unmistakable signature pulse for the active [preset] so the user can
     * immediately feel the difference between Subtle, Default, and Crisp.
     */
    @SuppressLint("MissingPermission")
    fun playPresetDemo() {
        if (soundEffectsEnabled) {
            try {
                audioManager?.playSoundEffect(AudioManager.FX_KEYPRESS_RETURN, 0.7f)
            } catch (_: RuntimeException) {
            }
        }
        if (preset == ExpressiveHapticPreset.OFF) return
        val activeVibrator = vibrator ?: return
        val spec = when (preset) {
            ExpressiveHapticPreset.OFF -> return
            ExpressiveHapticPreset.SUBTLE_TICK -> WaveformSpec(
                timings = longArrayOf(0L, 14L),
                amplitudes = intArrayOf(0, 85),
            )
            ExpressiveHapticPreset.ORION_WAVEFORM -> WaveformSpec(
                timings = longArrayOf(0L, 20L, 28L, 18L),
                amplitudes = intArrayOf(0, 185, 0, 165),
            )
            ExpressiveHapticPreset.HEAVY_EXPRESSIVE -> WaveformSpec(
                timings = longArrayOf(0L, 30L, 24L, 26L, 20L, 22L),
                amplitudes = intArrayOf(0, 255, 0, 240, 0, 220),
            )
        }
        try {
            if (!activeVibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                activeVibrator.vibrate(VibrationEffect.createWaveform(spec.timings, spec.amplitudes, -1))
            } else {
                @Suppress("DEPRECATION")
                activeVibrator.vibrate(spec.timings, -1)
            }
        } catch (_: SecurityException) {
        } catch (_: RuntimeException) {
        }
    }

    @SuppressLint("MissingPermission")
    fun perform(event: ExpressiveHapticEvent) {
        if (soundEffectsEnabled) {
            try {
                val effect = when (event) {
                    ExpressiveHapticEvent.TOGGLE_ON -> AudioManager.FX_KEYPRESS_SPACEBAR
                    ExpressiveHapticEvent.TOGGLE_OFF -> AudioManager.FX_KEYPRESS_DELETE
                    ExpressiveHapticEvent.SUCCESS -> AudioManager.FX_KEYPRESS_RETURN
                    else -> AudioManager.FX_KEY_CLICK
                }
                audioManager?.playSoundEffect(effect, 0.6f)
            } catch (_: RuntimeException) {
                // Audio service unavailable.
            }
        }
        if (preset == ExpressiveHapticPreset.OFF) return
        val activeVibrator = vibrator ?: return

        if (event == ExpressiveHapticEvent.SELECTION || event == ExpressiveHapticEvent.LIGHT) {
            val now = SystemClock.elapsedRealtime()
            val previous = lastLightTickMs.get()
            if (now - previous < LIGHT_EVENT_DEBOUNCE_MS) return
            if (!lastLightTickMs.compareAndSet(previous, now)) return
        }

        val spec = waveformFor(event)
        val scaled = scaleWaveform(spec, preset)

        try {
            if (!activeVibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = VibrationEffect.createWaveform(
                    scaled.timings,
                    scaled.amplitudes,
                    -1,
                )
                activeVibrator.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                activeVibrator.vibrate(scaled.timings, -1)
            }
        } catch (_: SecurityException) {
            // VIBRATE permission missing or restricted by OS policy.
        } catch (_: RuntimeException) {
            // Hardware vibrator unavailable or Binder failure.
        }
    }

    companion object {
        val NoOp: ExpressiveHaptics = ExpressiveHaptics(
            vibrator = null,
            audioManager = null,
            preset = ExpressiveHapticPreset.OFF,
            soundEffectsEnabled = false,
        )

        private val SELECTION_WAVE = WaveformSpec(
            timings = longArrayOf(0L, 30L),
            amplitudes = intArrayOf(0, 120),
        )
        private val LIGHT_WAVE = WaveformSpec(
            timings = longArrayOf(0L, 50L),
            amplitudes = intArrayOf(0, 110),
        )
        private val MEDIUM_WAVE = WaveformSpec(
            timings = longArrayOf(0L, 43L),
            amplitudes = intArrayOf(0, 180),
        )
        private val HEAVY_WAVE = WaveformSpec(
            timings = longArrayOf(0L, 60L),
            amplitudes = intArrayOf(0, 255),
        )
        private val SUCCESS_WAVE = WaveformSpec(
            timings = longArrayOf(0L, 35L, 65L, 21L),
            amplitudes = intArrayOf(0, 250, 0, 180),
        )
        private val WARNING_WAVE = WaveformSpec(
            timings = longArrayOf(0L, 30L, 40L, 30L),
            amplitudes = intArrayOf(0, 255, 0, 255),
        )
        private val ERROR_WAVE = WaveformSpec(
            timings = longArrayOf(0L, 27L, 45L, 50L),
            amplitudes = intArrayOf(0, 120, 0, 250),
        )
        private val TOGGLE_ON_WAVE = WaveformSpec(
            timings = longArrayOf(0L, 22L, 35L, 28L),
            amplitudes = intArrayOf(0, 120, 0, 200),
        )
        private val TOGGLE_OFF_WAVE = WaveformSpec(
            timings = longArrayOf(0L, 24L),
            amplitudes = intArrayOf(0, 110),
        )
        private val DRAG_SNAP_WAVE = WaveformSpec(
            timings = longArrayOf(0L, 18L),
            amplitudes = intArrayOf(0, 160),
        )

        private fun waveformFor(event: ExpressiveHapticEvent): WaveformSpec = when (event) {
            ExpressiveHapticEvent.SELECTION -> SELECTION_WAVE
            ExpressiveHapticEvent.LIGHT -> LIGHT_WAVE
            ExpressiveHapticEvent.MEDIUM -> MEDIUM_WAVE
            ExpressiveHapticEvent.HEAVY -> HEAVY_WAVE
            ExpressiveHapticEvent.SUCCESS -> SUCCESS_WAVE
            ExpressiveHapticEvent.WARNING -> WARNING_WAVE
            ExpressiveHapticEvent.ERROR -> ERROR_WAVE
            ExpressiveHapticEvent.TOGGLE_ON -> TOGGLE_ON_WAVE
            ExpressiveHapticEvent.TOGGLE_OFF -> TOGGLE_OFF_WAVE
            ExpressiveHapticEvent.DRAG_SNAP -> DRAG_SNAP_WAVE
        }

        private fun scaleWaveform(
            spec: WaveformSpec,
            preset: ExpressiveHapticPreset,
        ): WaveformSpec = when (preset) {
            ExpressiveHapticPreset.ORION_WAVEFORM,
            ExpressiveHapticPreset.OFF,
            -> spec

            ExpressiveHapticPreset.SUBTLE_TICK -> WaveformSpec(
                timings = LongArray(spec.timings.size) { index ->
                    val raw = spec.timings[index]
                    if (raw <= 0L) 0L else (raw * 0.75f).roundToLong().coerceAtLeast(10L)
                },
                amplitudes = IntArray(spec.amplitudes.size) { index ->
                    val raw = spec.amplitudes[index]
                    if (raw <= 0) 0 else (raw * 0.55f).roundToInt().coerceIn(1, 255)
                },
            )

            ExpressiveHapticPreset.HEAVY_EXPRESSIVE -> WaveformSpec(
                timings = LongArray(spec.timings.size) { index ->
                    val raw = spec.timings[index]
                    if (raw <= 0L) 0L else (raw * 1.15f).roundToLong().coerceAtLeast(1L)
                },
                amplitudes = IntArray(spec.amplitudes.size) { index ->
                    val raw = spec.amplitudes[index]
                    if (raw <= 0) 0 else (raw * 1.25f).roundToInt().coerceIn(1, 255)
                },
            )
        }

        private fun resolveAudioManager(context: Context): AudioManager? = try {
            val appContext = context.applicationContext ?: context
            appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        } catch (_: RuntimeException) {
            null
        }

        private fun resolveVibrator(context: Context): Vibrator? = try {
            val appContext = context.applicationContext ?: context
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (_: RuntimeException) {
            null
        }
    }
}

val LocalExpressiveHaptics = staticCompositionLocalOf { ExpressiveHaptics.NoOp }

@Composable
fun rememberExpressiveHaptics(
    preset: ExpressiveHapticPreset = ExpressiveHapticPreset.ORION_WAVEFORM,
    soundEffectsEnabled: Boolean = false,
): ExpressiveHaptics {
    if (LocalInspectionMode.current || (preset == ExpressiveHapticPreset.OFF && !soundEffectsEnabled)) {
        return ExpressiveHaptics.NoOp
    }
    val context = LocalContext.current
    return remember(context, preset, soundEffectsEnabled) {
        ExpressiveHaptics(
            context = context,
            preset = preset,
            soundEffectsEnabled = soundEffectsEnabled,
        )
    }
}
