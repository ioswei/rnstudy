@file:JvmName("SystemBarUtil")
@file:JvmMultifileClass

package com.sisyphe.framework

import android.view.View
import androidx.activity.ComponentActivity
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat

/**
 * 设置状态栏背景色
 */
fun ComponentActivity.setStatusBarColor(@ColorRes colorId: Int) {
    window.statusBarColor = ContextCompat.getColor(this, colorId)
}

/**
 * 设置导航栏背景色
 */
fun ComponentActivity.setNavigatorBarColor(@ColorRes colorId: Int) {
    window.navigationBarColor = ContextCompat.getColor(this, colorId)
}

/**
 * 设置状态栏图标为黑色
 */
fun ComponentActivity.statusBarLightMode() {
    window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
}

/**
 * 设置状态栏为沉浸式，图标为黑色
 */
fun ComponentActivity.statusBarLightModeFullScreen() {
    window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
}

/**
 * 设置状态栏为沉浸式，图标为白色
 */
fun ComponentActivity.statusBarDarkModeFullScreen() {
    window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
}