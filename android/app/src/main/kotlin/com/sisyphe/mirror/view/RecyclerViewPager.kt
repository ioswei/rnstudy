package com.sisyphe.mirror.view

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import androidx.annotation.Nullable
import androidx.recyclerview.widget.RecyclerView
import kotlin.math.abs

/**
 * 解决viewpager嵌套recyclerview横向滑动冲突
 * (横向滑动时候不触发viewpager左右滑动)
 */
class RecyclerViewPager : RecyclerView {

    constructor(context: Context) : super(context)
    constructor(context: Context, @Nullable attrs: AttributeSet?) : super(context, attrs)
    constructor(context: Context, @Nullable attrs: AttributeSet?, defStyle: Int) : super(context, attrs, defStyle)

    private var x1 = 0f
    private var y1 = 0f

    override fun dispatchTouchEvent(event: MotionEvent?): Boolean {
        when (event?.action) {
            MotionEvent.ACTION_DOWN -> {
                //当手指按下的时候
                x1 = event.x
                y1 = event.y
            }
            MotionEvent.ACTION_MOVE -> {
                //当手指移动的时候
                val x2 = event.x
                val y2 = event.y
                val offsetX = abs(x2 - x1)
                val offsetY = abs(y2 - y1)
                if (offsetX >= offsetY) {
                    //手指左右移动
                    parent.requestDisallowInterceptTouchEvent(true)
                } else {
                    parent.requestDisallowInterceptTouchEvent(false)
                }
            }
            MotionEvent.ACTION_UP -> {
                x1 = 0f
                y1 = 0f
            }
        }
        return super.dispatchTouchEvent(event)
    }
}