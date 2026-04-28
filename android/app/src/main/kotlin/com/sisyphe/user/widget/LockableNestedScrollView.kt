package com.sisyphe.user.widget

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent

import androidx.core.widget.NestedScrollView


/**
 * 动态禁用或者启用滚动
 */
class LockableNestedScrollView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : NestedScrollView(context, attrs, defStyleAttr) {
    private var scrollable = true

    override fun onTouchEvent(ev: MotionEvent): Boolean {
        return if (scrollable) {
            super.onTouchEvent(ev)
        } else {
            false
        }
    }

    fun setScrollingEnabled(enabled: Boolean) {
        scrollable = enabled
    }
}