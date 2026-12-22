package com.rotarylauncher.core.ui.haptics

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import com.rotarylauncher.core.model.HapticProfile

interface RotaryHaptics {
    fun tick(profile: HapticProfile, view: View? = null)
    fun confirm(profile: HapticProfile, view: View? = null)
}

open class HapticEngine(private val context: Context) : RotaryHaptics {

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    override fun tick(profile: HapticProfile, view: View?) {
        if (profile == HapticProfile.Off) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val vib = vibrator
                if (vib != null && vib.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_TICK)) {
                    val scale = if (profile == HapticProfile.Authentic) 0.7f else 0.35f
                    val effect = VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, scale)
                        .compose()
                    vib.vibrate(effect)
                    return
                }
            }
            view?.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        } catch (_: SecurityException) {
            // Never crash if VIBRATE permission or OS restriction blocks feedback.
        }
    }

    override fun confirm(profile: HapticProfile, view: View?) {
        if (profile == HapticProfile.Off) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val vib = vibrator
                if (vib != null && vib.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_CLICK)) {
                    val scale = if (profile == HapticProfile.Authentic) 0.9f else 0.5f
                    val effect = VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, scale)
                        .compose()
                    vib.vibrate(effect)
                    return
                }
            }
            view?.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        } catch (_: SecurityException) {
            // Never crash if VIBRATE permission or OS restriction blocks feedback.
        }
    }
}

val LocalHapticEngine = staticCompositionLocalOf<RotaryHaptics?> { null }

@Composable
fun rememberHapticEngine(): RotaryHaptics {
    val override = LocalHapticEngine.current
    if (override != null) return override
    val context = LocalContext.current
    return remember(context) { HapticEngine(context) }
}
