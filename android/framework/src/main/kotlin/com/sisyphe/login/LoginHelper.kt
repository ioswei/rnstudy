package com.sisyphe.login

import android.content.Context
import android.os.CountDownTimer
import android.view.inputmethod.InputMethodManager
import androidx.appcompat.app.AppCompatActivity


object LoginHelper {

    /**
     * 是否可以点击获取验证码按钮
     */
    private var isCanClickGetSmsBtn = true
    private const val TOTAL_TIME: Long = 60 * 1000 //1分钟
    private var mCountdownCallback: CountdownCallback? = null

    /**
     * 是否可以点击发送验证码按钮
     */
    fun getCanClickGetSmsBtn(): Boolean {
        return isCanClickGetSmsBtn
    }

    /**
     * 开启倒计时
     */
    fun startCountDown() {
        isCanClickGetSmsBtn = false
        object : CountDownTimer(TOTAL_TIME, 1000) {
            //1000ms运行一次onTick里面的方法
            override fun onFinish() {
                isCanClickGetSmsBtn = true
                mCountdownCallback?.countTimeFinish()
            }

            override fun onTick(millisUntilFinished: Long) {
                val nowSecond = millisUntilFinished / 1000 % 60
                mCountdownCallback?.countTime(nowSecond)
            }
        }.start()
    }


    fun setCountdownCallback(countdownCallback: CountdownCallback) {
        mCountdownCallback = countdownCallback
    }


    interface CountdownCallback {
        fun countTime(time: Long)

        fun countTimeFinish()
    }

    @Suppress("DEPRECATION")
     fun hideKeyBord(context: Context) {
        val imm = context.getSystemService(AppCompatActivity.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.toggleSoftInput(0, InputMethodManager.HIDE_NOT_ALWAYS)
    }

}