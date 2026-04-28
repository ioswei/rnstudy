package com.sisyphe.framework.view

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import androidx.viewpager.widget.ViewPager


/**
 * 解決切換时，中间页面轮现（过渡效果）问题，该方式直接切换，去掉过渡效果
 *
 */
class NoScrollViewPagerNew : ViewPager {

    // 是否禁止 viewpager 左右滑动
    var noScroll = false

    constructor(context: Context) : this(context, null)

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)

    override fun onTouchEvent(ev: MotionEvent?): Boolean {
        return (!noScroll) && super.onTouchEvent(ev)
    }

    override fun onInterceptTouchEvent(ev: MotionEvent?): Boolean {
        return (!noScroll) && super.onInterceptTouchEvent(ev)
    }

    override fun canScrollHorizontally(direction: Int): Boolean {
        return if (noScroll) {
            false
        } else {
            super.canScrollHorizontally(direction)
        }
    }
}