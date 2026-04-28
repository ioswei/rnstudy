import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.Gravity
import android.view.View
import android.view.animation.Animation
import android.widget.FrameLayout
import com.airbnb.lottie.LottieAnimationView
import com.scwang.smart.refresh.layout.api.RefreshHeader
import com.scwang.smart.refresh.layout.api.RefreshKernel
import com.scwang.smart.refresh.layout.api.RefreshLayout
import com.scwang.smart.refresh.layout.constant.RefreshState
import com.scwang.smart.refresh.layout.constant.SpinnerStyle
import com.sisyphe.toolkit.roundPx

/**
 * 下拉刷新头部翻书动画
 */
@SuppressLint("RestrictedApi")
class BookFlippingHeaderView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0, theme: Theme = Theme.BLACK
) : FrameLayout(context, attrs, defStyleAttr), RefreshHeader {

    private val lottieAnimationView by lazy { LottieAnimationView(context) }

    enum class Theme {
        WHITE, BLACK, TRANSPARENT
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

                Theme.TRANSPARENT -> {
                }
            }
            repeatCount = Animation.INFINITE
            playAnimation()
        }, LayoutParams(50.roundPx(), 50.roundPx()).apply {
            gravity = Gravity.CENTER
        })
    }

    private fun startAnimate() {
        if (lottieAnimationView.isAttachedToWindow) {
            if (!lottieAnimationView.isAnimating) {
                lottieAnimationView.playAnimation()
            }
        }
    }

    private fun stopAnimate() {
        if (lottieAnimationView.isAttachedToWindow) {
            if (lottieAnimationView.isAnimating) {
                lottieAnimationView.cancelAnimation()
                lottieAnimationView.clearAnimation()
            }
        }
    }

    override fun onStateChanged(refreshLayout: RefreshLayout, oldState: RefreshState, newState: RefreshState) {
        when (newState) {
            RefreshState.PullDownToRefresh -> {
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

}