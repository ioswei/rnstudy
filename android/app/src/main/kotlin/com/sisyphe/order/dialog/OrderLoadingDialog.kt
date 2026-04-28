package com.sisyphe.order.dialog

import android.app.Dialog
import android.content.Context
import android.view.LayoutInflater
import android.view.animation.Animation
import android.view.animation.LinearInterpolator
import android.view.animation.RotateAnimation
import android.widget.ImageView
import android.widget.TextView
import com.sisyphe.mobile.R

/**
 * 订单详情页-加载中的弹窗
 */
class OrderLoadingDialog {
    private var dialog: Dialog? = null
    private var tvLoadingNote: TextView? = null
    private var ivLoadingImage: ImageView? = null
    private var rotateAnimation: RotateAnimation? = null

    fun build(context: Context?): OrderLoadingDialog {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.lib_order_dialog_loading, null)
        dialog = Dialog(context!!, R.style.lib_order_CustomDialogStyle)
        dialog?.setCanceledOnTouchOutside(false)
        dialog?.setContentView(dialogView)
        tvLoadingNote = dialogView.findViewById(R.id.text_view)
        ivLoadingImage = dialogView.findViewById(R.id.image_view)
        return this
    }

    /**
     * 设置当前弹窗状态
     */
    fun setLoadingStatus(status: LoadingStatus, msg: String?) {
        setLoadingNote(msg)
        when (status) {
            LoadingStatus.LOADING -> {
                rotateAnimation = RotateAnimation(0f, 360f, Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f)
                val lin = LinearInterpolator()
                rotateAnimation?.interpolator = lin //设置插值器
                rotateAnimation?.duration = 1000 //设置动画持续周期
                rotateAnimation?.repeatCount = Animation.INFINITE //设置重复次数
                ivLoadingImage?.setImageResource(R.drawable.lib_order_detail_ic_loading_progress)
                ivLoadingImage?.startAnimation(rotateAnimation)
            }
            LoadingStatus.SUCCESS -> {
                ivLoadingImage?.setImageResource(R.drawable.lib_order_detail_ic_loading_success)
                ivLoadingImage?.clearAnimation()
            }
            LoadingStatus.FAILED -> {
                ivLoadingImage?.setImageResource(R.drawable.lib_order_detail_ic_loading_failed)
                ivLoadingImage?.clearAnimation()
            }
            LoadingStatus.WARN -> {
                ivLoadingImage?.setImageResource(R.drawable.lib_order_detail_ic_loading_wait)
                ivLoadingImage?.clearAnimation()
            }
        }
    }

    /**
     * 设置提示的文案
     * @param noteStr
     * @return
     */
    private fun setLoadingNote(noteStr: String?): OrderLoadingDialog {
        tvLoadingNote?.text = noteStr
        return this
    }

    val isShowing: Boolean
        get() = dialog != null && dialog!!.isShowing

    fun show() {
        if (dialog != null && !dialog!!.isShowing) {
            dialog!!.show()
        }
    }

    fun dismiss() {
        if (dialog != null && dialog!!.isShowing) {
            dialog!!.dismiss()
        }
    }

    enum class LoadingStatus {
        LOADING,
        SUCCESS,
        FAILED,
        WARN,
    }
}