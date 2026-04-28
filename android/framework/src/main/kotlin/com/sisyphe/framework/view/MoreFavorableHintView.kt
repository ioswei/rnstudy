package com.sisyphe.framework.view

import android.annotation.SuppressLint
import android.content.Context
import android.os.CountDownTimer
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkViewMoreFavorableBinding

/**
 * 更加优惠提示
 */
class MoreFavorableHintView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private var binding: LibFrameworkViewMoreFavorableBinding? = null

    private var clickBlock: (() -> Unit)? = null

    /**
     * 总时长3秒
     */
    private var totalTime: Long = 3 * 1000

    private var countDownTimer: CountDownTimer? = null

    init {
        binding = LibFrameworkViewMoreFavorableBinding.inflate(LayoutInflater.from(context), this, true)
    }

    @SuppressLint("SetTextI18n")
    fun refreshData(hintStr: String? = "", moneyNum: String? = "0.00", clickBlock: (() -> Unit)? = null) {
        if (!hintStr.isNullOrEmpty() && !moneyNum.isNullOrEmpty()) {
            this.clickBlock = clickBlock
            binding?.libFrameworkViewMoreFavorableContent?.apply {
                text = hintStr
            }
            binding?.libFrameworkViewMoreFavorableGo?.apply {
                text = "立省￥${String.format("%.2f", moneyNum.toFloat())}"
                setRepeatClickListener { clickBlock?.invoke() }
            }
            binding?.libFrameworkViewMoreFavorableClose?.setRepeatClickListener {
                visibility = View.GONE
                stopDownTime()
            }
            startDownTime()
            visibility = View.VISIBLE
        } else {
            visibility = View.GONE
        }
    }

    private fun startDownTime() {
        stopDownTime()
        countDownTimer = object : CountDownTimer(totalTime, 1000) {

            override fun onTick(p0: Long) {}

            override fun onFinish() {
                visibility = View.GONE
            }

        }
        countDownTimer?.start()
    }

    private fun stopDownTime() {
        if (countDownTimer != null) {
            countDownTimer?.cancel()
            countDownTimer = null
        }
    }

    override fun onDetachedFromWindow() {
        stopDownTime()
        super.onDetachedFromWindow()
    }
}