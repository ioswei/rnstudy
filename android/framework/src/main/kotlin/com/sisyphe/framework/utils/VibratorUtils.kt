package com.sisyphe.framework.utils

import android.annotation.SuppressLint
import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.annotation.IntRange

object VibratorUtils {

    /**
     * 轻微震动
     */
    @SuppressLint("MissingPermission")
    fun showSoftVibrator(context: Context, duration: Long = 100L) {
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        vibrator.vibrate(duration)
    }

    /**
     * @param context
     * @param duration 震动时长 ms
     * @param amplitude 震动强度 1~255
     */
    fun vibrator(context: Context, duration: Long = 100L, @IntRange(from = 1, to = 255) amplitude: Int) {
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (vibrator.hasVibrator()) {
            val vibratorEffect = VibrationEffect.createOneShot(duration, amplitude)
            vibrator.vibrate(vibratorEffect)
        }
    }

    enum class FeedbackLevel { LIGHT, MEDIUM, HEAVY }

    fun triggerHaptic(context: Context, level: FeedbackLevel) {
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (vibrator.hasVibrator()) {
            val effect = when (level) {
                FeedbackLevel.LIGHT -> VibrationEffect.createOneShot(30, 50)
                FeedbackLevel.MEDIUM -> VibrationEffect.createOneShot(50, 150)
                FeedbackLevel.HEAVY -> VibrationEffect.createOneShot(80, 255)
            }
            vibrator.vibrate(effect)
        }
    }

}