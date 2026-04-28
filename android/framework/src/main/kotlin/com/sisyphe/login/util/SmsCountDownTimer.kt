package com.sisyphe.login.util

import android.os.CountDownTimer


/**
 * 短信验证码（60秒）计时器
 */
internal class SmsCountDownTimer {

    private var countDownTimer: CountDownTimer? = null
    private var isFinish = true
    private fun initCountDownTimer(callback: CountDownTimerCallback) {
        if (!isFinish) {
            return
        }
        countDownTimer = object : CountDownTimer(60000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                callback.onTick(millisUntilFinished / 1000)
            }

            override fun onFinish() {
                callback.onFinish()
                isFinish = true
            }
        }
    }

    fun startCountDownTimer() {
        countDownTimer?.start()
        isFinish = false
    }

    fun endCountDownTimer() {
        countDownTimer?.cancel()
        countDownTimer = null
    }

    fun fastStartCountDownTimer(callback: CountDownTimerCallback) {
        initCountDownTimer(callback)
        startCountDownTimer()
    }

    interface CountDownTimerCallback {
        fun onTick(second: Long)
        fun onFinish()
    }
}
