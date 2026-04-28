package com.sisyphe.framework.view.heavyTabView

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewTreeObserver
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import androidx.core.view.forEachIndexed
import androidx.core.view.size
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx
import kotlin.math.abs


/**
 * 首页重磅顶部布局
 * 万人瑞需求原型：1，选择后，item的位置在第一位  2，背景跟随动画移动
 *
 * 大体的设计思路（参考FlycoTabLayout源码，高度定制）
 * 1 最里层为HorizontalScrollView，主要用来实现滚动具体位置
 * 2 第二层为LinearLayout来装载item布局
 * 3 实现HorizontalScrollView的onDraw方法，来绘制背景跟随移动
 *
 */
class HeavyTabLayoutView : HorizontalScrollView, Observer {

    /**
     * 指示器背景view高度,默认为view的高度
     */
    private var mIndicatorViewHeight = 18.roundPx()

    /**
     * 指示器背景view宽度，默认为view的宽度
     */
    private var mIndicatorViewWidth = 50.roundPx()

    /**
     * 指示器动画时间
     */
    private var mIndicatorDuration = 500L

    /**
     * 指示器背景颜色
     */
    private var mIndicatorColor = Color.parseColor("#00000000")

    /**
     * 指示器左边的距离
     */
    private var mIndicatorLeft = 0

    /**
     * 指示器顶部的距离
     */
    private var mIndicatorTop = 0

    /**
     * 指示器底部的距离
     */
    private var mIndicatorBottom = mIndicatorTop + mIndicatorViewHeight

    /**
     * 指示器滚动背景圆角大小
     */
    private var mIndicatorRadius = 10.px()

    /**
     * item容器装载
     */
    private var mTabsContainer = LinearLayout(context)

    /**
     * 当前选中位置
     */
    private var mCurrentPosition = 0

    /**
     * 上一次选中的位置
     */
    private var mLastPosition = 0

    /**
     * 底部背景 矩形
     */
    private var mIndicatorDrawable = GradientDrawable()

    /**
     * 按钮选中事件
     */
    private var mOnChooseListener: OnChooseListener? = null

    /**
     * 初始化状态回调
     */
    private var mOnInitStateCallback: OnInitStateCallback? = null

    /**
     * 适配器
     */
    private var mHeavyTabView: Adapter? = null

    /**
     * 设置View MarginStart
     */
    private var mChildMarginStart = 0

    /**
     * 设置View MarginEnd
     */
    private var mChildMarginEnd = 0

    /**
     * true 主动点击
     * false 被动点击，来着setChooseItem
     */
    private var mIsPassivityClick = true

    /**
     * 按钮动画完成事件，主要用于手动设置选中item的回调
     */
    private var mOnAnimDoneCallback: OnAnimDoneCallback? = null

    /**
     * item的高度
     */
    private var mViewHeight = 0

    /**
     * 设置按钮点击后居中或者在第一个
     */
    private var mScrollType = ScrollType.ITEM_CENTER

    /**
     * 设置按钮默认顶部或者底部
     */
    private var mDirectionType = DirectionType.ITEM_TOP

    /**
     * 固定宽度，如果此值部位0 ，则指示器宽度固定
     */
    private var mIndicatorFixedWidth = 0

    /**
     * 设置指示器右边padding，仅针对宽度自适应
     */
    private var mIndicatorPaddingRight = 0

    /**
     * 设置指示器左边padding，仅针对宽度自适应
     */
    private var mIndicatorPaddingLeft = 0

    private var mLastX = 0f

    private var mCurrentX = 0f

    constructor(context: Context?) : super(context)

    constructor(context: Context?, attrs: AttributeSet?) : this(context, attrs, 0)

    constructor(context: Context?, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        /**
         * 默认开启硬件加速
         */
        setLayerType(View.LAYER_TYPE_HARDWARE, null)
        initData()
    }

    private fun initData() {
        //设置滚动视图是否可以伸缩其内容以填充视口
        isFillViewport = true
        //重写onDraw方法,需要调用这个方法来清除flag
        setWillNotDraw(false)
        clipChildren = false
        clipToPadding = false
        //绘制指示器背景
        mIndicatorDrawable.setColor(mIndicatorColor)
        mIndicatorDrawable.cornerRadius = mIndicatorRadius
        addView(mTabsContainer)
    }


    /**
     * 设置子类左边距
     */
    fun setChildMarginStart(marginStart: Int) {
        mIndicatorLeft = marginStart
        mChildMarginStart = marginStart
    }


    /**
     * 设置子类右边距
     */
    fun setChildMarginEnd(marginEnd: Int) {
        mChildMarginEnd = marginEnd
    }

    fun setIndicatorViewHeight(height: Int) {
        mIndicatorBottom = height
    }

    /**
     * 设置指示器动画时长
     */
    fun setIndicatorDuration(duration: Long) {
        mIndicatorDuration = duration
    }

    /**
     * 设置指示器固定宽度
     */
    fun setIndicatorFixedWidth(width: Int) {
        mIndicatorFixedWidth = width
    }


    /**
     * 设置指示器padding
     */
    fun setIndicatorPaddingLeftAndRight(paddingLeft: Int, paddingRight: Int) {
        mIndicatorPaddingLeft = paddingLeft
        mIndicatorPaddingRight = paddingRight
    }

    /**
     * 设置指示器颜色
     */
    fun setIndicatorColor(parseColor: Int) {
        mIndicatorColor = parseColor
        mIndicatorDrawable.setColor(parseColor)
    }


    /**
     * 设置指示器方向
     * ITEM_TOP ：默认在布局上方
     * ITEM_BOTTOM：默认在布局下方
     */
    fun setIndicatorDirection(directionType: DirectionType) {
        mDirectionType = directionType
    }


    enum class DirectionType {
        ITEM_TOP,
        ITEM_BOTTOM
    }

    /**
     * 设置指示器背景圆角大小
     */
    fun setIndicatorRadius(float: Float) {
        mIndicatorRadius = float
    }


    /**
     * 滚动到某个位置，并且显示在第一个item(不居中)
     */
    private fun scrollToCurrentTab(isShowAnim: Boolean = true, isShowScreenAnim: Boolean = true) {

        if (mTabsContainer.size == 0) {
            return
        }

        val view = mTabsContainer.getChildAt(mCurrentPosition) ?: return

        val viewLeft = view.left
        val newScrollX = if (mScrollType == ScrollType.ITEM_LEFT) {
            viewLeft
        } else {
            view.right - (view.width / 2) - width / 2
        }
        if (!isShowAnim) {
            scrollTo(newScrollX, 0)
            scrollIndicatorView(viewLeft.toFloat(), view, false)
            return
        }
        /**
         * 屏幕跟随滑动
         */
        if (isShowScreenAnim) {
            smoothScrollTo(newScrollX, 0)
        } else {
            scrollTo(newScrollX, 0)
        }

        /**
         * 指示器背景显示动画
         */
        scrollIndicatorView(viewLeft.toFloat(), view)
    }


    /**
     * 指示器开始移动
     * 主要有2个值
     * 1 移动的距离
     * 2 view宽度的变化
     */
    private fun scrollIndicatorView(scrollX: Float, view: View, isShowAnim: Boolean = true) {
        mIndicatorViewHeight = view.height
        val originIndicatorLeft = mIndicatorLeft.toFloat()
        val indicatorDifferenceValue = scrollX - originIndicatorLeft
        val originViewWidth = mIndicatorViewWidth
        val targetViewWidth = view.width
        val viewDifferenceValue = targetViewWidth - originViewWidth

        //不需要执行动画
        if (!isShowAnim) {
            mIndicatorLeft = scrollX.toInt()
            mIndicatorViewWidth = targetViewWidth
            invalidate()
            return
        }

        //设置动画效果
        val valueAnimator = ValueAnimator.ofFloat(0f, 1f)
        valueAnimator.interpolator = AccelerateDecelerateInterpolator()
        valueAnimator.addUpdateListener {
            val value = valueAnimator.animatedValue as Float
            mHeavyTabView?.animProgress(mLastPosition, mCurrentPosition, value)
            mIndicatorLeft = (originIndicatorLeft + (indicatorDifferenceValue * value)).toInt()
            mIndicatorViewWidth = (originViewWidth + (viewDifferenceValue * value)).toInt()
            invalidate()
        }

        //重置view动画
        valueAnimator.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                super.onAnimationEnd(animation)
                mHeavyTabView?.animEnd()
                mOnAnimDoneCallback?.done()
                mIndicatorLeft = scrollX.toInt()
                mIndicatorViewWidth = targetViewWidth
                invalidate()
            }
        })
        valueAnimator.duration = mIndicatorDuration
        mHeavyTabView?.animStart()
        valueAnimator.start()
    }


    /**
     * 主要用来绘制指示器背景
     */
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (mDirectionType == DirectionType.ITEM_TOP) {

            //指示器宽度跟随view
            if (mIndicatorFixedWidth == 0) {

                mIndicatorDrawable.setBounds(mIndicatorLeft + mIndicatorPaddingLeft, mIndicatorTop, mIndicatorLeft + mIndicatorViewWidth - mIndicatorPaddingRight, mIndicatorBottom)

            } else {
                //固定指示器宽度
                val distance = (mIndicatorViewWidth - mIndicatorFixedWidth) / 2
                mIndicatorDrawable.setBounds(mIndicatorLeft + distance, mIndicatorTop, mIndicatorLeft + mIndicatorViewWidth - distance, mIndicatorBottom)
            }

        } else {
            //mDirectionType == DirectionType.ITEM_BOTTOM

            //指示器宽度跟随view
            if (mIndicatorFixedWidth == 0) {
                val indicatorTop = mViewHeight - mIndicatorBottom
                mIndicatorDrawable.setBounds(mIndicatorLeft + mIndicatorPaddingLeft, indicatorTop, mIndicatorLeft + mIndicatorViewWidth - mIndicatorPaddingRight, mViewHeight)

            } else {
                //固定指示器宽度
                val distance = (mIndicatorViewWidth - mIndicatorFixedWidth) / 2
                val indicatorTop = mViewHeight - mIndicatorBottom
                mIndicatorDrawable.setBounds(mIndicatorLeft + distance, indicatorTop, mIndicatorLeft + mIndicatorViewWidth - distance, mViewHeight)
            }

        }
        mIndicatorDrawable.draw(canvas)
    }

    /**
     * 对外提供选择按钮
     */
    fun setChoosePosition(position: Int, onAnimDoneCallback: OnAnimDoneCallback? = null, isShowScreenAnim: Boolean = true) {
        mOnAnimDoneCallback = onAnimDoneCallback
        if (mTabsContainer.size < position) {
            return
        }
        mIsPassivityClick = false
        mOnChooseListener?.choosePositionStatus(mCurrentPosition, position)
        mLastPosition = mCurrentPosition
        mCurrentPosition = position
        scrollToCurrentTab(isShowScreenAnim = isShowScreenAnim)
        update()
    }

    /**
     * 对外提供没有动画的选择按钮
     */
    fun setChoosePositionNoAnim(position: Int, isShowScreenAnim: Boolean = true) {
        if (mTabsContainer.size < position) {
            return
        }
        mIsPassivityClick = false
        mOnChooseListener?.choosePositionStatus(mCurrentPosition, position)
        mLastPosition = mCurrentPosition
        mCurrentPosition = position
        scrollToCurrentTab(false, isShowScreenAnim)
        update()
    }

    /**
     * 对外提供选择按钮
     * fromPosition 开始位置
     * toPosition 目标位置
     */
    fun setChoosePosition(fromPosition: Int, toPosition: Int, onAnimDoneCallback: OnAnimDoneCallback? = null) {
        mOnAnimDoneCallback = onAnimDoneCallback
        scrollTo(fromPosition, 0)
        val view = mTabsContainer.getChildAt(fromPosition)
        val viewLeft = view.left
        mIndicatorLeft = viewLeft
        mIndicatorViewWidth = view.width
        mCurrentPosition = fromPosition
        invalidate()
        setChoosePosition(toPosition, onAnimDoneCallback, false)
    }


    @SuppressLint("ClickableViewAccessibility")
    fun setAdapter(heavyTabView: Adapter) {
        mHeavyTabView = heavyTabView
        mHeavyTabView?.addObserver(this)
        mTabsContainer.removeAllViews()
        val itemCount = heavyTabView.getItemCount()
        for (i in 0 until itemCount) {
            val view = LayoutInflater.from(context).inflate(heavyTabView.setViewHolder(), null)
            view.tag = i
            mTabsContainer.addView(view, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                setMargins(mChildMarginStart, 0, mChildMarginEnd, 0)
            })
            view.setOnTouchListener { v, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        mLastX = event.x
                        mCurrentX = event.x
                    }

                    MotionEvent.ACTION_MOVE -> {
                        mCurrentX = event.x
                    }

                    MotionEvent.ACTION_UP -> {
                        val value = mLastX - mCurrentX
                        //兼容三星
                        if (abs(value) < 4) {
                            val position = v.tag as Int
                            if (mCurrentPosition != position) {
                                mIsPassivityClick = true
                                mOnChooseListener?.choosePositionStatus(mCurrentPosition, position, true)
                                mLastPosition = mCurrentPosition
                                mCurrentPosition = position
                                scrollToCurrentTab()
                            }
                        }
                        mLastX = 0f
                        mCurrentX = 0f
                    }
                }
                false
            }
            view.isClickable = true
            heavyTabView.onBindViewHolder(view, i)
            if (i == heavyTabView.getItemCount() - 1) {
                viewTreeObserver.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
                    override fun onGlobalLayout() {
                        Handler(Looper.getMainLooper()).postDelayed({
                            if (invalidToClick()) {
                                // 在这里，你知道view已经渲染完成并且尺寸确定。
                                mOnInitStateCallback?.done()
                                viewTreeObserver.removeOnGlobalLayoutListener(this)
                                mViewHeight = measuredHeight
                            }
                        }, 300)
                    }
                })
            }
        }
    }

    /**
     * 处理重复点击，返回点击事件是否有效
     */
    private var mClickMillis = 0L
    private fun invalidToClick(): Boolean {
        val currentClickMillis = System.currentTimeMillis()
        if (currentClickMillis - mClickMillis < 300) {
            return false
        }
        mClickMillis = currentClickMillis
        return true
    }


    interface OnInitStateCallback {
        fun done()
    }

    interface OnAnimDoneCallback {
        fun done()
    }

    fun setOnInitStateListener(onInitStateCallback: OnInitStateCallback) {
        mOnInitStateCallback = onInitStateCallback
    }

    fun setOnChooseListener(onClickListener: OnChooseListener) {
        mOnChooseListener = onClickListener
    }


    /**
     * 设置滚动类型
     * ScrollType.ITEM_LEFT 点击后默认居左
     * ScrollType.ITEM_CENTER 点击后默认居中
     */
    fun setScrollType(type: ScrollType) {
        mScrollType = type
    }


    enum class ScrollType {
        ITEM_LEFT,
        ITEM_CENTER
    }

    /**
     * 采用适配器模式 实现数据适配
     * 用观察者模式来进行数据的通知更新
     */

    abstract class Adapter : Observable() {

        /**
         * 全部数据更新
         */
        fun notifyDataSetChanged() {
            notifyObservers()
        }

        /**
         * 单个数据更新
         */
        fun notifyDataSetChangedPosition(position: Int) {
            notifyObservers(position)
        }


        /**
         * 设置item数量
         */
        abstract fun getItemCount(): Int

        /**
         * view 实现
         */
        abstract fun onBindViewHolder(view: View, position: Int)

        /**
         * 设置布局
         */
        abstract fun setViewHolder(): Int


        /**
         * 进度回调
         */
        open fun animProgress(startPosition: Int, endPosition: Int, progress: Float) {
        }

        /**
         * 动画开始
         */
        open fun animStart() {
        }

        /**
         * 动画结束
         */
        open fun animEnd() {
        }


    }

    interface OnChooseListener {
        /**
         * lastPosition 点击之前位置
         * currentPosition 当前点击的位置
         * isUserClickTab 是否来自用户主动点击
         */
        fun choosePositionStatus(previousPosition: Int, currentPosition: Int, isUserClickTab: Boolean = false)
    }


    /***
     * notifyDataSetChangedPosition
     * 执行后的回调
     */
    override fun update(position: Int) {
        if (mTabsContainer.size <= position) {
            return
        }
        val view = mTabsContainer.getChildAt(position)
        mHeavyTabView?.onBindViewHolder(view, position)
        if (position == mCurrentPosition) {
            resetView(mCurrentPosition)
        }
    }

    /***
     * notifyDataSetChanged
     * 执行后的回调
     */
    override fun update() {
        mTabsContainer.forEachIndexed { index, view ->
            mHeavyTabView?.onBindViewHolder(view, index)
        }
        resetView(mCurrentPosition)
    }


    /**
     * 当用户修改完数据后可能对view宽度产生影响
     * 这样需要动态重新设置view宽高
     */
    private fun resetView(position: Int) {
        Handler(Looper.getMainLooper()).postDelayed({
            val view = mTabsContainer.getChildAt(position)
            if (view != null) {
                val viewLeft = view.left
                mIndicatorLeft = viewLeft
                mIndicatorViewWidth = view.width
                invalidate()
            }
        }, 100)
    }
}

