package com.sisyphe.framework.view

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.ViewConfiguration
import androidx.core.widget.NestedScrollView

class MyNestedScrollView : NestedScrollView {
    private var downX = 0
    private var downY = 0
    private var moveX = 0
    private var moveY = 0
    private var mTouchSlop: Int

    constructor(context: Context?) : super(context!!) {
        mTouchSlop = ViewConfiguration.get(context).scaledTouchSlop
    }

    constructor(context: Context?, attrs: AttributeSet?) : super(context!!, attrs) {
        mTouchSlop = ViewConfiguration.get(context).scaledTouchSlop
    }

    constructor(context: Context?, attrs: AttributeSet?, defStyleAttr: Int) : super(context!!, attrs, defStyleAttr) {
        mTouchSlop = ViewConfiguration.get(context).scaledTouchSlop
    }

    override fun onInterceptTouchEvent(e: MotionEvent): Boolean {
        when (e.action) {
            MotionEvent.ACTION_DOWN -> {
                downX = e.rawX.toInt()
                downY = e.rawY.toInt()
            }
            MotionEvent.ACTION_MOVE -> {
                moveY = e.rawY.toInt()
                moveX = e.rawX.toInt()
                if (Math.abs(moveX - downX) > mTouchSlop) {
                    return false
                }
            }
        }
        return super.onInterceptTouchEvent(e)
    }
}