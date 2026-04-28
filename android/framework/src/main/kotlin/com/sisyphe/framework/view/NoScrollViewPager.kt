package com.sisyphe.framework.view

import android.content.Context
import android.util.AttributeSet
import androidx.viewpager.widget.ViewPager

/**
 * 可禁止滚动ViewPager
 */
class NoScrollViewPager : ViewPager {

    // 是否禁止 viewpager 左右滑动
    var noScroll = false

    constructor(context: Context) : this(context, null)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)

    //    override fun onTouchEvent(ev: MotionEvent?): Boolean {
//        return if (noScroll) {
//            false
//        } else {
//            super.onTouchEvent(ev)
//        }
//    }
//
//    override fun onInterceptTouchEvent(ev: MotionEvent?): Boolean {
//        return if (noScroll) {
//            false
//        } else {
//            super.onInterceptTouchEvent(ev)
//        }
//    }
    override fun canScrollHorizontally(direction: Int): Boolean {
        return if (noScroll) {
            false
        } else {
            super.canScrollHorizontally(direction)
        }
    }
}