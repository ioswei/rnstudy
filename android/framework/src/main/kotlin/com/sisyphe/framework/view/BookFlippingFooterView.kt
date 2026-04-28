package com.sisyphe.framework.view

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.util.Log
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.animation.Animation
import android.widget.FrameLayout
import android.widget.TextView
import com.airbnb.lottie.LottieAnimationView
import com.scwang.smart.refresh.layout.api.RefreshFooter
import com.scwang.smart.refresh.layout.api.RefreshKernel
import com.scwang.smart.refresh.layout.api.RefreshLayout
import com.scwang.smart.refresh.layout.constant.RefreshState
import com.scwang.smart.refresh.layout.constant.SpinnerStyle
import com.sisyphe.toolkit.roundPx

/**
 * 上拉加载更多页脚翻书动画
 */
@SuppressLint("RestrictedApi")
class BookFlippingFooterView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0, theme: Theme = Theme.BLACK
) : FrameLayout(context, attrs, defStyleAttr), RefreshFooter {

    private val lottieAnimationView by lazy { LottieAnimationView(context) }

    private val noMoreDataTipsView by lazy { TextView(context) }

    enum class Theme {
        WHITE, BLACK
    }

    init {
        removeAllViews()
        addView(lottieAnimationView.apply {
            when (theme) {
                Theme.WHITE -> {
                    setAnimation("book_flipping_white.json")
                }

                Theme.BLACK -> {
                    setAnimation("book_flipping_green.json")
                }
            }

            repeatCount = Animation.INFINITE
            playAnimation()
        }, LayoutParams(50.roundPx(), 50.roundPx()).apply {
            gravity = Gravity.CENTER
        })

        addView(noMoreDataTipsView.apply {
            visibility = View.GONE
            text = "- 到底了 -"
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f)
            when (theme) {
                Theme.WHITE -> {
                    setTextColor(Color.parseColor("#80FFFFFF"))
                }

                Theme.BLACK -> {
                    setTextColor(Color.parseColor("#80000000"))
                }
            }

        }, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
            gravity = Gravity.CENTER
        })
    }

    private fun startAnimate() {
        if (!lottieAnimationView.isAnimating) {
            lottieAnimationView.playAnimation()
        }
    }

    private fun stopAnimate() {
        if (lottieAnimationView.isAnimating) {
            lottieAnimationView.cancelAnimation()
            lottieAnimationView.clearAnimation()
        }
    }

    override fun onStateChanged(refreshLayout: RefreshLayout, oldState: RefreshState, newState: RefreshState) {
        Log.d("TAG", "onStateChanged: $newState")
        when (newState) {
            RefreshState.PullUpToLoad -> {
                startAnimate()
            }

            RefreshState.None -> {
                stopAnimate()
            }

            else -> {
            }
        }
    }

    override fun getView(): View {
        return this
    }

    override fun getSpinnerStyle(): SpinnerStyle {
        return SpinnerStyle.Translate
    }

    override fun setPrimaryColors(vararg colors: Int) {
    }

    override fun onInitialized(kernel: RefreshKernel, height: Int, maxDragHeight: Int) {
    }

    override fun onMoving(isDragging: Boolean, percent: Float, offset: Int, height: Int, maxDragHeight: Int) {
    }

    override fun onReleased(refreshLayout: RefreshLayout, height: Int, maxDragHeight: Int) {
    }

    override fun onStartAnimator(refreshLayout: RefreshLayout, height: Int, maxDragHeight: Int) {
    }

    override fun onFinish(refreshLayout: RefreshLayout, success: Boolean): Int {
        Handler(Looper.getMainLooper()).postDelayed({
            stopAnimate()
        }, 800)
        return 500
    }

    override fun onHorizontalDrag(percentX: Float, offsetX: Int, offsetMax: Int) {
    }

    override fun isSupportHorizontalDrag(): Boolean {
        return false
    }

    override fun autoOpen(duration: Int, dragRate: Float, animationOnly: Boolean): Boolean {
        return false
    }

    override fun setNoMoreData(noMoreData: Boolean): Boolean {
        if (noMoreData) {
            lottieAnimationView.apply {
                visibility = View.GONE
                stopAnimate()
            }
            noMoreDataTipsView.visibility = View.VISIBLE
        } else {
            lottieAnimationView.apply {
                visibility = View.VISIBLE
                startAnimate()
            }
            noMoreDataTipsView.visibility = View.GONE
        }
        return noMoreData
    }

}