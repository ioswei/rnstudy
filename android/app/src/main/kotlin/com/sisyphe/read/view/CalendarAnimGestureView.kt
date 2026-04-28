package com.sisyphe.read.view

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.widget.FrameLayout
import dagger.hilt.android.AndroidEntryPoint
import kotlin.math.abs


/**
 * 动画页面
 * 外层为动画
 * 里面包含了真实的view及其他
 */
@AndroidEntryPoint
class CalendarAnimGestureView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) :
    FrameLayout(context, attrs) {

    private var mValueWidth: Float = 0f
    private var mWidth = 0
    private var mHeight = 0
    private var mLastY = 0f
    private var mLastX = 0f
    private var mScrollDirectionListener: ScrollDirectionListener? = null
    private var mIsEnabled = true
    private var mIsRefresh = true

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        val width = measuredWidth
        val height = measuredHeight
        val childLeft = paddingLeft
        val childTop = paddingTop
        getChildAt(0)?.layout(childLeft, childTop, width - paddingRight, height - paddingBottom)
        super.onLayout(changed, left, top, right, bottom)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val widthSize = MeasureSpec.getSize(widthMeasureSpec)
        val widthMode = MeasureSpec.getMode(widthMeasureSpec)
        val heightSize = MeasureSpec.getSize(heightMeasureSpec)
        val heightMode = MeasureSpec.getMode(heightMeasureSpec)
        if (widthMode == MeasureSpec.EXACTLY) {
            mWidth = widthSize
        }
        if (heightMode == MeasureSpec.EXACTLY) {
            mHeight = heightSize
        }
        setMeasuredDimension(mWidth, mHeight)
        measureChildren(widthMeasureSpec, heightMeasureSpec)
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!mIsEnabled) {
            return super.onTouchEvent(event)
        }

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                mIsRefresh = true
                mLastY = event.y
                mLastX = event.x
            }

            MotionEvent.ACTION_MOVE -> {
                if (mIsRefresh) {
                    val space = event.y - mLastY
                    if (space < -15 && abs(event.y - mLastY) > abs(event.x - mLastX)) {
                        mValueWidth = space
                        mScrollDirectionListener?.showPreviewPager()
                        mIsRefresh = false
                    } else if (space > 15 && abs(event.y - mLastY) > abs(event.x - mLastX)) {
                        mValueWidth = space
                        mScrollDirectionListener?.showNextPager()
                        mIsRefresh = false
                    }
                }
            }

            MotionEvent.ACTION_UP -> {
                mIsRefresh = true
                mLastY = 0f
                mValueWidth = 0f
            }
        }
        return super.onTouchEvent(event)
    }


    /**
     * 事件拦截，需要考虑到父类滑动冲突等情况
     */
    override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
        if (!mIsEnabled) {
            parent.requestDisallowInterceptTouchEvent(false)
            return false
        }

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                mLastY = event.y
            }

            MotionEvent.ACTION_MOVE -> {
                val space = event.y - mLastY

                if (space < -15) {
                    parent.requestDisallowInterceptTouchEvent(true)
                    return true
                } else if (space > 15) {
                    parent.requestDisallowInterceptTouchEvent(true)
                    return true
                }
            }

            MotionEvent.ACTION_UP -> {
                mLastY = 0f
            }
        }
        parent.requestDisallowInterceptTouchEvent(false)
        return false
    }

    fun setScrollDirection(slideListener: ScrollDirectionListener) {
        mScrollDirectionListener = slideListener
    }

    interface ScrollDirectionListener {
        fun showNextPager()
        fun showPreviewPager()
    }


}