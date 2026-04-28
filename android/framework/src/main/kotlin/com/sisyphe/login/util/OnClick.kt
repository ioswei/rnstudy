package com.sisyphe.login.util

import android.view.View

/**
 * 重复点击（直接使用setRepeatClickListener）
 */
inline fun View.setRepeatClickListener(crossinline action: () -> Unit) {
    var lastClick = 0L
    setOnClickListener {
        val gap = System.currentTimeMillis() - lastClick
        lastClick = System.currentTimeMillis()
        if (gap < 1000) return@setOnClickListener
        action.invoke()
    }
}

inline fun View.setRepeatClickListener(listener: View.OnClickListener) {
    var lastClick = 0L
    setOnClickListener {
        val gap = System.currentTimeMillis() - lastClick
        lastClick = System.currentTimeMillis()
        if (gap < 1000) return@setOnClickListener
        listener.onClick(it)
    }
}


var _viewClickFlag = false
var _clickRunnable = Runnable { _viewClickFlag = false }
internal fun View.click(action: (view: View) -> Unit) {
    setOnClickListener {
        if (!_viewClickFlag) {
            _viewClickFlag = true
            action(it)
        }
        removeCallbacks(_clickRunnable)
        postDelayed(_clickRunnable, 1000)
    }
}