package com.sisyphe.read.view


import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.widget.FrameLayout

/**
 * 画题右滑返回首页
 * 手势拦截
 */
class GalleryBackToHomeLayout @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) :
    FrameLayout(context, attrs) {

    private var valueWidth: Float = 0f
    private var mWidth = 0
    private var mHeight = 0
    private var mLastX = 0f
    private var mLastY = 0f
    private var mNowChoseIndex = 0
    private lateinit var mRightSlideListener: RightSlideListener


    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        val width = measuredWidth
        val height = measuredHeight
        val childLeft = paddingLeft
        val childTop = paddingTop
        val child = this.getChildAt(0)
        child.layout(childLeft, childTop, width - paddingRight, height - paddingBottom)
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
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                mLastX = event.x
                mLastY = event.y

            }

            MotionEvent.ACTION_MOVE -> {
                val space = event.x - mLastX
                if (space > 0) {
                    valueWidth = space
                    mRightSlideListener.value(valueWidth)
                }
            }

            MotionEvent.ACTION_UP -> {
                mRightSlideListener.isDone(valueWidth)
                mLastX = 0f
                mLastY = 0f
                valueWidth = 0f
            }
        }
        return super.onTouchEvent(event)
    }


    override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                mLastX = event.x
                mLastY = event.y
            }

            MotionEvent.ACTION_MOVE -> {
                val space = event.x - mLastX
                if (space > 0 && mNowChoseIndex == 0) {
                    return true
                }
            }

            MotionEvent.ACTION_UP -> {
                mLastX = 0f
                mLastY = 0f
            }
        }
        return false
    }


    fun setRightSlideListener(rightSlideListener: RightSlideListener) {
        mRightSlideListener = rightSlideListener
    }


    interface RightSlideListener {
        fun value(float: Float)
        fun isDone(float: Float)
    }


    fun setNowSelectIndex(nowChoseIndex: Int) {
        mNowChoseIndex = nowChoseIndex
    }


}