package com.sisyphe.framework.widget

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.WindowManager
import android.view.animation.Animation
import android.widget.FrameLayout
import androidx.annotation.ColorInt
import androidx.annotation.FloatRange
import androidx.annotation.IntDef
import androidx.annotation.StyleRes
import androidx.core.view.contains
import androidx.fragment.app.DialogFragment
import com.airbnb.lottie.LottieAnimationView
import com.sisyphe.framework.R
import com.sisyphe.toolkit.roundPx


/**
 * DialogFragment框架
 */
abstract class BaseDialogFragment : DialogFragment() {

    private val lottieAnimationView by lazy {
        LottieAnimationView(context).apply {
            setAnimation("book_flipping_white.json")
            repeatCount = Animation.INFINITE
        }
    }

    private val modalView by lazy {
        context?.let {
            FrameLayout(it).apply {
                setBackgroundColor(Color.TRANSPARENT)
                addView(FrameLayout(context).apply {
                    setBackgroundResource(R.drawable.lib_framework_ic_base_dialog_progress_bg)
                    addView(
                        lottieAnimationView.apply { playAnimation() },
                        FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT).apply {
                            gravity = Gravity.CENTER
                        })
                }, FrameLayout.LayoutParams(72.roundPx(), 72.roundPx()).apply {
                    gravity = Gravity.CENTER
                })

                setOnClickListener(null)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        dialog?.apply {
            setCanceledOnTouchOutside(getCanceledOnTouchOutside())
            setCancelable(getCancelable())
        }?.window?.let {
            it.setBackgroundDrawable(ColorDrawable(getBackgroundColor()))
            val windowParams = it.attributes
            windowParams.gravity = getGravity()
            windowParams.width = getWidth()
            windowParams.height = getHeight()
            windowParams.dimAmount = getDimAmount()
            it.attributes = windowParams
            it.setWindowAnimations(getAnimationRes())
        }
    }

    /**
     * 设置背景暗淡值 0.0f ~ 1.0f 数值越大越暗淡
     */
    @FloatRange(from = 0.0, to = 1.0)
    protected open fun getDimAmount(): Float = .6f

    @ColorInt
    protected open fun getBackgroundColor(): Int = Color.TRANSPARENT

    @StyleRes
    protected open fun getAnimationRes(): Int = R.style.lib_framework_theme_dialog_up_animation

    @Anchor
    protected open fun getGravity(): Int = Gravity.BOTTOM

    protected open fun getCanceledOnTouchOutside() = true

    protected open fun getCancelable() = true

    protected open fun getWidth() = WindowManager.LayoutParams.MATCH_PARENT

    protected open fun getHeight() = WindowManager.LayoutParams.WRAP_CONTENT

    /**
     * 开启模态框
     */
    protected fun openModalProgress() {
        dialog?.window?.apply {
            if (decorView is FrameLayout) {
                (decorView as FrameLayout).apply {
                    modalView?.let {
                        if (!contains(it)) {
                            addView(it, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))
                        }
                    }
                }
            }
        }
    }

    /**
     * 关闭模态框
     */
    protected fun closeModalProgress() {
        dialog?.window?.apply {
            if (decorView is FrameLayout) {
                (decorView as FrameLayout).apply {
                    modalView?.let {
//                        lottieAnimationView.cancelAnimation()
                        removeView(it)
                    }
                }
            }
        }
    }

    @IntDef(
        value = [
            Gravity.START,
            Gravity.END,
            Gravity.TOP,
            Gravity.BOTTOM,
            Gravity.CENTER,
            Gravity.CENTER_HORIZONTAL,
            Gravity.CENTER_VERTICAL,
            Gravity.FILL,
            Gravity.FILL_HORIZONTAL,
            Gravity.FILL_VERTICAL,
            Gravity.CLIP_HORIZONTAL,
            Gravity.CLIP_VERTICAL,
        ]
    )
    annotation class Anchor

}