@file:JvmName("ViewUtil")
@file:JvmMultifileClass

package com.sisyphe.framework.utils

import android.app.ActivityManager
import android.content.Context
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity


///**
// * Activity页面是否处于前台
// */
//fun AppCompatActivity.isForeground(className: String): Boolean {
//    if (className.isEmpty()) return false
//    val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
//    val list = am.getRunningTasks(1)
//    if (list != null && list.size > 0) {
//        val cpn = list[0].topActivity
//        if (className == cpn?.className) return true
//    }
//    return false
//}


/**
 * Activity页面返回监听
 */
fun AppCompatActivity.onBackPressed(isEnabled: Boolean = true, callback: () -> Unit) {
    onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(isEnabled) {
        override fun handleOnBackPressed() {
            callback()
        }
    })
}