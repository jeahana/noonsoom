package com.noonsoom.app.core.feedback

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HapticFeedbackManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun pulseSingle() {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        v.vibrate(VibrationEffect.createOneShot(45L, 120))
    }

    /** 원거리/근거리 전환 타이밍 알림용 짧은 2회 진동 */
    fun pulsePhaseTransition() {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        val timings = longArrayOf(0L, 65L, 90L, 65L)
        val amplitudes = intArrayOf(0, 150, 0, 180)
        v.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
    }

    fun pulseComplete() {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        val timings = longArrayOf(0L, 80L, 70L, 140L)
        val amplitudes = intArrayOf(0, 140, 0, 210)
        v.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
    }
}
