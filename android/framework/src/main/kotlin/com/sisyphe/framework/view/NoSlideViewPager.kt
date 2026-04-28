package com.sisyphe.framework.view

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import androidx.viewpager.widget.ViewPager

/**
 * 是否允许滑动切换
 */
class NoSlideViewPager(context: Context, attrs: AttributeSet?) : ViewPager(context, attrs) {
    private var isNoAllowSilde = false

    fun isAllowSlide(isNoAllow: Boolean) {
        this.isNoAllowSilde = isNoAllow
    }

    override fun onTouchEvent(event: MotionEvent?): Boolean {
        return isNoAllowSilde && super.onTouchEvent(event)
    }

    override fun onInterceptTouchEvent(event: MotionEvent?): Boolean {
        return isNoAllowSilde && super.onInterceptTouchEvent(event)
    }
}