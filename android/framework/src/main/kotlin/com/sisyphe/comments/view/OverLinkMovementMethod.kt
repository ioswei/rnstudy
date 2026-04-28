package com.sisyphe.comments.view

import android.text.Spannable
import android.text.method.LinkMovementMethod
import android.text.method.MovementMethod
import android.view.MotionEvent
import android.widget.TextView

class OverLinkMovementMethod : LinkMovementMethod() {
    override fun onTouchEvent(widget: TextView, buffer: Spannable, event: MotionEvent): Boolean {
        val action = event.action
        if (action == MotionEvent.ACTION_MOVE) {
            if (!canScroll) {
                return true
            }
        }
        return super.onTouchEvent(widget, buffer, event)
    }

    companion object {
        var canScroll = false
        val instance: MovementMethod?
            get() {
                if (sInstance == null) sInstance = OverLinkMovementMethod()
                return sInstance
            }
        private var sInstance: OverLinkMovementMethod? = null
    }
}