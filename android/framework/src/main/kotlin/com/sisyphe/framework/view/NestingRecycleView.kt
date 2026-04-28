package com.sisyphe.framework.view

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import androidx.recyclerview.widget.RecyclerView
import kotlin.math.abs


/**
 * 子RecyclerView-横向（解决RecyclerView嵌套后子列表无法滑动）
 */
class NestingRecycleView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : RecyclerView(context, attrs) {

    // 是否滚动
    var isScroll = true

    private var startX = 0
    private var startY = 0
    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
//                    //通知父层ViewGroup不要拦截点击事件
//                    parent.requestDisallowInterceptTouchEvent(true)
        if (isScroll) {
            when (ev?.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = ev.x.toInt()
                    startY = ev.y.toInt()
                    parent.requestDisallowInterceptTouchEvent(true)
                }

                MotionEvent.ACTION_MOVE -> {
                    val endX = ev.x.toInt()
                    val endY = ev.y.toInt()
                    val disX = abs(endX - startX)
                    val disY = abs(endY - startY)
                    if (disX > disY) {
                        parent.requestDisallowInterceptTouchEvent(canScrollHorizontally(startX - endX))
                    } else {
                        parent.requestDisallowInterceptTouchEvent(canScrollVertically(startY - endY))
                    }
                }

                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> parent.requestDisallowInterceptTouchEvent(false)
            }
        } else {
            // 通知父层ViewGroup拦截点击事件
            parent.requestDisallowInterceptTouchEvent(false)
        }
        return super.dispatchTouchEvent(ev)
    }

}