@file:JvmName("ToastUtil")
@file:JvmMultifileClass

package com.sisyphe.toolkit

import android.content.Context
import android.widget.Toast

var toast: Toast? = null
var mContext: Context? = null
var mMsg: String? = null
var mTime: Long = 0

private fun showToast(context: Context, msg: String?) {
    if (System.currentTimeMillis() - mTime > 1000) {
        mMsg = ""
        mTime = System.currentTimeMillis()
    }
    if (msg == mMsg) {
        return
    }
    if (mContext != context) {
        mMsg = ""
        toast?.cancel()
        toast = null
    }
    mContext = context
    if (toast == null) {
        mMsg = ""
        toast = Toast.makeText(context.applicationContext, String.format("%s", msg), Toast.LENGTH_SHORT)
    }
    if (mMsg != msg) {
        toast?.apply {
            mMsg = msg
            setText(String.format("%s", msg))
            show()
        }
    }
}

fun Context.toast(msg: String?) {
    if ("unauthorized" != msg?.lowercase()) {
        showToast(this, msg)
    }
}

/**
 * 该方法在高版本中不会居中显示，所有直接调用toast()展示默认toast
 */
fun Context.centerToast(message: String?, duration: Int = Toast.LENGTH_SHORT) {
    toast(message)
}