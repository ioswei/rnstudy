package com.sisyphe.scan.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.databinding.LibFrameworkLayoutCalendarScannerTipsBinding

class CalendarScannerTipsView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), OnStateChangedListener {

    private val binding = LibFrameworkLayoutCalendarScannerTipsBinding.inflate(LayoutInflater.from(context), this, true)

    var state = OnStateChangedListener.State.HIDDEN
        private set

    init {
        binding.root.setOnClickListener {}
    }

    /**
     * 用于外部状态变化通知内部更新
     */
    fun getOnStateChangedListener() = this

    override fun onChanged(state: OnStateChangedListener.State) {
        this.state = state
        when (state) {
            OnStateChangedListener.State.UPLOADING -> {
                binding.libFrameworkLayoutCalendarScannerTipsErrorIcon.visibility = View.GONE
                binding.libFrameworkLayoutCalendarScannerTipsErrorTitle.visibility = View.GONE
                binding.libFrameworkLayoutCalendarScannerTipsErrorDescription.visibility = View.GONE
                binding.libFrameworkLayoutCalendarScannerTipsBuffering.apply {
                    visibility = View.VISIBLE
                    playAnimation()
                }

                visibility = View.VISIBLE
            }

            OnStateChangedListener.State.HIDDEN, OnStateChangedListener.State.SUCCESS -> {
                binding.libFrameworkLayoutCalendarScannerTipsErrorIcon.visibility = View.GONE
                binding.libFrameworkLayoutCalendarScannerTipsErrorTitle.visibility = View.GONE
                binding.libFrameworkLayoutCalendarScannerTipsErrorDescription.visibility = View.GONE
                binding.libFrameworkLayoutCalendarScannerTipsBuffering.apply {
                    visibility = View.GONE
                }

                visibility = View.GONE
            }

            OnStateChangedListener.State.FAILURE -> {
                /* 失败时显示出错提示界面 */
                binding.libFrameworkLayoutCalendarScannerTipsErrorIcon.visibility = View.VISIBLE
                binding.libFrameworkLayoutCalendarScannerTipsErrorTitle.visibility = View.VISIBLE
                binding.libFrameworkLayoutCalendarScannerTipsErrorDescription.visibility = View.VISIBLE
                binding.libFrameworkLayoutCalendarScannerTipsBuffering.apply {
                    visibility = View.GONE
                }

                visibility = View.VISIBLE
            }
        }
    }
}

interface OnStateChangedListener {

    enum class State {
        HIDDEN,
        UPLOADING,
        SUCCESS,
        FAILURE
    }

    fun onChanged(state: State)

}