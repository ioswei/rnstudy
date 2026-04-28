package com.sisyphe.mobile.view

import android.content.Context
import android.os.CountDownTimer
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.mobile.databinding.LayoutAdCountdownBarBinding


/**
 * 首页开屏广告页面之
 * 广告页面倒计时View
 */
class AdCountdownView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr) {

    private var mTotalTime = 4 * 1000L //倒计时总时长
    private var mBinding = LayoutAdCountdownBarBinding.inflate(LayoutInflater.from(context), this, true)
    private var mClickCallback: ClickListener? = null

    init {
        mBinding.layoutAdCountdownBar.setOnClickListener {
            clickCallback()
        }
        startCountDown()
    }


    /**
     * 开启倒计时功能
     */
    private fun startCountDown() {
        object : CountDownTimer(mTotalTime, 1000) {
            //1000ms运行一次onTick里面的方法
            override fun onFinish() {
                clickCallback()
            }

            override fun onTick(millisUntilFinished: Long) {
                val time = millisUntilFinished / 1000
                mBinding.layoutAdCountdownBarTime.text = String.format("%ds", time)
            }
        }.start()
    }

    private fun clickCallback() {
        mClickCallback?.clickCallback()
        mClickCallback = null
    }


    fun setClickListener(clickCallback: ClickListener) {
        mClickCallback = clickCallback
    }


    interface ClickListener {
        fun clickCallback()
    }


}