package com.sisyphe.framework.view

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.View
import android.view.animation.AccelerateInterpolator
import android.view.animation.Animation
import android.view.animation.Transformation
import android.widget.LinearLayout
import androidx.core.view.NestedScrollingParent
import androidx.core.view.NestedScrollingParentHelper
import androidx.recyclerview.widget.RecyclerView


/**
 * 给RecyclerView提供伸缩效果
 */
class StickyNavLayouts @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : LinearLayout(context, attrs), NestedScrollingParent {

    private var mParentHelper: NestedScrollingParentHelper? = null
    private var mHeaderView: View? = null
    private var mFooterView: AnimatorView? = null
    private var mChildView: RecyclerView? = null

    // 解决多点触控问题
    var isRunAnim = false
    var headMaxWidth = 0
    var footMaxWidth = 0
    private val drag = 2

    interface OnStartActivityListener {
        fun onStart()
    }

    private var mListener: OnStartActivityListener? = null
    fun setOnStartActivity(l: OnStartActivityListener?) {
        mListener = l
    }

    init {
        mHeaderView = View(context)
        mHeaderView?.setBackgroundColor(Color.parseColor("#00FFFFFF"))
        mFooterView = AnimatorView(context)
        mFooterView?.setBackgroundColor(Color.parseColor("#00FFFFFF"))
        mFooterView?.stickyNavLayouts = this
        headMaxWidth = 0
        footMaxWidth = dp2Px(context, 44f)
        mParentHelper = NestedScrollingParentHelper(this)
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onFinishInflate() {
        super.onFinishInflate()
        orientation = HORIZONTAL
        if (getChildAt(0) is RecyclerView) {
            mChildView = getChildAt(0) as RecyclerView
            addView(mHeaderView, 0, LayoutParams(headMaxWidth, LayoutParams.MATCH_PARENT))
            addView(mFooterView, childCount, LayoutParams(footMaxWidth, LayoutParams.MATCH_PARENT))
            // 左移
            scrollBy(headMaxWidth, 0)
            mChildView?.setOnTouchListener { _, _ -> // 保证动画状态中 子view不能滑动
                isRunAnim
            }
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        if (mChildView != null) {
            val params = mChildView?.layoutParams
            params?.width = measuredWidth
        }
    }

    /**
     * 必须要复写 onStartNestedScroll后调用
     */
    override fun onNestedScrollAccepted(child: View, target: View, axes: Int) {
        mParentHelper?.onNestedScrollAccepted(child, target, axes)
    }

    /**
     * 返回true代表处理本次事件
     * 在执行动画时间里不能处理本次事件
     */
    override fun onStartNestedScroll(child: View, target: View, nestedScrollAxes: Int): Boolean {
        return target is RecyclerView && !isRunAnim
    }

    /**
     * 复位初始位置
     * scrollTo 移动到指定坐标
     * scrollBy 在原有坐标上面移动
     */
    override fun onStopNestedScroll(child: View) {
        mParentHelper?.onStopNestedScroll(child)
        // 如果不在RecyclerView滑动范围内
        if (headMaxWidth != scrollX) {
            startAnimation(ProgressAnimation())
        }
        if (scrollX > headMaxWidth + footMaxWidth / 2 && mListener != null) {
            mListener?.onStart()
        }
    }

    /**
     * 回弹动画
     */
    inner class ProgressAnimation : Animation() {
        init {
            isRunAnim = true
        }

        override fun applyTransformation(interpolatedTime: Float, t: Transformation?) {
            scrollBy(((headMaxWidth - scrollX) * interpolatedTime).toInt(), 0)
            if (interpolatedTime == 1f) {
                isRunAnim = false
                mFooterView?.setRelease()
            }
        }

        override fun initialize(width: Int, height: Int, parentWidth: Int, parentHeight: Int) {
            super.initialize(width, height, parentWidth, parentHeight)
            duration = 300
            interpolator = AccelerateInterpolator()
        }
    }

    override fun onNestedScroll(target: View, dxConsumed: Int, dyConsumed: Int, dxUnconsumed: Int, dyUnconsumed: Int) {

    }

    /**
     * @param dx       水平滑动距离
     * @param dy       垂直滑动距离
     * @param consumed 父类消耗掉的距离
     */
    override fun onNestedPreScroll(target: View, dx: Int, dy: Int, consumed: IntArray) {
        parent.requestDisallowInterceptTouchEvent(true)
        // dx>0 往左滑动 dx<0往右滑动
        //System.out.println("dx:" + dx + "=======getScrollX:" + getScrollX() + "==========canScrollHorizontally:" + !ViewCompat.canScrollHorizontally(target, -1));
        val hiddenLeft = dx > 0 && scrollX < headMaxWidth && !target.canScrollHorizontally(-1)
        val showLeft = dx < 0 && !target.canScrollHorizontally(-1)
        val hiddenRight = dx < 0 && scrollX > footMaxWidth && !target.canScrollHorizontally(1)
        val showRight = dx > 0 && !target.canScrollHorizontally(1)
        if (hiddenLeft || showLeft || hiddenRight || showRight) {
            scrollBy(dx / drag, 0)
            consumed[0] = dx
        }
        if (hiddenRight || showRight) {
            mFooterView?.setRefresh(dx / drag)
        }

        // 限制错位问题
        if (dx > 0 && scrollX > footMaxWidth && !target.canScrollHorizontally(-1)) {
            scrollTo(footMaxWidth, 0)
        }
        if (dx < 0 && scrollX < headMaxWidth && !target.canScrollHorizontally(1)) {
            scrollTo(headMaxWidth, 0)
        }
    }

    override fun onNestedFling(target: View, velocityX: Float, velocityY: Float, consumed: Boolean): Boolean {
        return false
    }

    /**
     * 子view是否可以有惯性 解决右滑时快速左滑显示错位问题
     * @return true不可以  false可以
     */
    override fun onNestedPreFling(target: View, velocityX: Float, velocityY: Float): Boolean {
        // 当RecyclerView在界面之内交给它自己惯性滑动
        return scrollX != headMaxWidth
    }

    override fun getNestedScrollAxes(): Int {
        return 0
    }

    /**
     * 限制滑动 移动x轴不能超出最大范围
     */
    override fun scrollTo(x: Int, y: Int) {
        var moveX = x
        if (moveX < 0) {
            moveX = 0
        } else if (x > (headMaxWidth + footMaxWidth)) {
            moveX = (headMaxWidth + footMaxWidth)
        }
        super.scrollTo(moveX, y)
    }

    private fun dp2Px(context: Context, dp: Float): Int {
        val scale = context.resources.displayMetrics.density
        return (dp * scale + 0.5f).toInt()
    }

}