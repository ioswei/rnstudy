package com.sisyphe.user.view


import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet

import android.view.MotionEvent
import android.widget.FrameLayout


class UserHomeGestureLayout @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) :
    FrameLayout(context, attrs) {

    private var valueHeight: Float = 0f
    private var mWidth = 0
    private var mHeight = 0
    private var mLastY = 0f
    private lateinit var mRightSlideListener: AnimSlideListener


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
                mLastY = event.y
            }

            MotionEvent.ACTION_MOVE -> {
                val space = event.y - mLastY
                if (space > 0) {
                    valueHeight = space
                    if (valueHeight >= 100) {
                        valueHeight = 100f
                    }
                    mRightSlideListener.value(valueHeight)
                }
            }

            MotionEvent.ACTION_UP -> {
                mRightSlideListener.isDone(valueHeight)
                mLastY = 0f
                valueHeight = 0f
            }
        }
        return super.onTouchEvent(event)
    }


    override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                mLastY = event.y
            }

            MotionEvent.ACTION_MOVE -> {
                val space = event.y - mLastY
                if (space > 30) {
                    return true
                }
            }

            MotionEvent.ACTION_UP -> {
                mLastY = 0f
            }
        }
        return false
    }


    fun setAnimSlideListener(rightSlideListener: AnimSlideListener) {
        mRightSlideListener = rightSlideListener
    }


    interface AnimSlideListener {
        fun value(float: Float)
        fun isDone(float: Float)
    }


}