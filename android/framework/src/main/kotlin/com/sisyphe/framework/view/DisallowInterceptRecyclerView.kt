package com.sisyphe.framework.view

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.ViewConfiguration
import androidx.recyclerview.widget.RecyclerView
import kotlin.math.abs

class DisallowInterceptRecyclerView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : RecyclerView(context, attrs) {

    private var mTouchSlop = 0
    private var move_x = 0
    private var move_y = 0

    init {
        val vc = ViewConfiguration.get(context)
        mTouchSlop = vc.scaledTouchSlop
    }

    /**
     * 事件分发, 请求父控件及祖宗控件不要拦截事件
     */
    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        //通知父布局不拦截触摸事件
        parent.requestDisallowInterceptTouchEvent(true)
        return super.dispatchTouchEvent(ev)
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.action) {
            MotionEvent.ACTION_DOWN -> {
                move_x = e.x.toInt()
                move_y = e.y.toInt()
                parent.requestDisallowInterceptTouchEvent(true)
            }

            MotionEvent.ACTION_MOVE -> {
                val y = e.y.toInt()
                val x = e.x.toInt()
                parent.requestDisallowInterceptTouchEvent(abs(y - move_y) <= mTouchSlop || abs(x - move_x) >= mTouchSlop * 2)
            }
        }
        return super.onTouchEvent(e)
    }
}