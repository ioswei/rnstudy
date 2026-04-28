package com.sisyphe.market.widget

import android.content.Context
import android.util.AttributeSet

import android.view.MotionEvent
import androidx.viewpager.widget.ViewPager
import java.lang.reflect.Field
import kotlin.math.abs


/**
 * 解決切換时，中间页面轮现（过渡效果）问题，该方式直接切换，去掉过渡效果
 *
 */
class CustomViewPager(context: Context, attrs: AttributeSet?) : ViewPager(context, attrs) {
    private var isCanScroll = true

    private var loopScroller: XScroller? = null

    init {
        loopScroller = XScroller(context)

        try {
            val field: Field = ViewPager::class.java.getDeclaredField("mScroller")
            field.isAccessible = true
            field.set(this, loopScroller) // 利用反射设置mScroller域为自己定义的xScroller
        } catch (e: Exception) {
        }
    }

    fun setCanScroll(isCanScroll: Boolean) {
        this.isCanScroll = isCanScroll
    }

    override fun onTouchEvent(event: MotionEvent?): Boolean {
        return if (isCanScroll) {
            super.onTouchEvent(event)
        } else {
            false
        }
    }

    override fun onInterceptTouchEvent(event: MotionEvent?): Boolean {
        return if (isCanScroll) {
            super.onInterceptTouchEvent(event)
        } else {
            false
        }
    }

    override fun setCurrentItem(item: Int, smoothScroll: Boolean) {
        //表示切换的时候，不需要切换时间。解决滑动和切换多页面闪烁的问题
        super.setCurrentItem(item, smoothScroll)
    }

    override fun setCurrentItem(item: Int) {
        val current = currentItem

        // 如果页面相隔大于1,就设置页面切换时完成滑动的时间为0

        // 如果页面相隔大于1,就设置页面切换时完成滑动的时间为0
        if (abs(current - item) > 1) {
            loopScroller?.setNoDuration(true) // 滑动前设置动画时间为0
            super.setCurrentItem(item, true)
            loopScroller?.setNoDuration(false) // 滑动结束后设置动画时间恢复
        } else {
            loopScroller?.setNoDuration(false)
            super.setCurrentItem(item, true)
        }
    }
}