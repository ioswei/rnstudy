@file:JvmName("OnClick")
@file:JvmMultifileClass

package com.sisyphe.framework.click

import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.view.View

/**
 * 重复点击（直接使用setRepeatClickListener）
 */
fun View.setRepeatClickListener(action: () -> Unit) {
    var lastClick = 0L
    setOnClickListener {
        val gap = System.currentTimeMillis() - lastClick
        if (recordDiff(this.context, this.id.toString()) || gap < 1000) {
            return@setOnClickListener
        }
        lastClick = System.currentTimeMillis()
        action.invoke()
    }
}

fun View.setRepeatClickListener(listener: View.OnClickListener) {
    var lastClick = 0L
    setOnClickListener {
        val gap = System.currentTimeMillis() - lastClick

        if (recordDiff(this.context, this.id.toString()) || gap < 1000) {
            return@setOnClickListener
        }
        lastClick = System.currentTimeMillis()
        listener.onClick(it)
    }
}

private var _viewClickFlag = false

private var _clickRunnable = Runnable { _viewClickFlag = false }

fun View.click(action: (view: View) -> Unit) {
    setOnClickListener {
        if (!_viewClickFlag) {
            _viewClickFlag = true
            action(it)
        }
        removeCallbacks(_clickRunnable)
        postDelayed(_clickRunnable, 1000)
    }
}

/**
 * 记录解决不同重复点击事件
 */
private fun recordDiff(context: Context, viewId: String): Boolean{
    val sp = context.getSharedPreferences("repeatClickRecord", MODE_PRIVATE)
    val oldViewId = sp.getString("viewId", "")
    val oldRecordTime = sp.getLong("recordTime", 0L)

    val diffTime = System.currentTimeMillis() - oldRecordTime

    val diffResult = if (oldViewId == viewId && diffTime < 1000L) {
        //点击和上次相同的控件 并且 两次时间短与1000ms的事件
        true
    }else{
        sp.edit().putString("viewId",viewId).apply()
        sp.edit().putLong("recordTime",System.currentTimeMillis()).apply()
        false
    }

    return diffResult
}