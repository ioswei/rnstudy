package com.sisyphe.order.activity.view

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.order.event.CancelDelDialogEvent
import org.greenrobot.eventbus.EventBus

/**
 * 触摸事件拦截器
 */
class CustomConstraintLayout(context: Context, attrs: AttributeSet?) :
    ConstraintLayout(context, attrs) {
    //拦截
    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        val x = ev.rawX.toInt()
        val y = ev.rawY.toInt()
        if (ev.action == MotionEvent.ACTION_DOWN) {
            EventBus.getDefault().post(CancelDelDialogEvent(x, y))
        }
        return super.onInterceptTouchEvent(ev)
    }
}