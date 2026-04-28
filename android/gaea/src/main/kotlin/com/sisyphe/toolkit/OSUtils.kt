@file:JvmName("OSUtil")
@file:JvmMultifileClass

package com.sisyphe.toolkit

import android.os.Build

/**
 * 获取设备品牌
 */
fun getModel(): String {
    return Build.MODEL.trim { it <= ' ' }.replace("\\s*".toRegex(), "")
}

/**
 * 获取当前手机系统版本号
 */
fun systemVersion(): String {
    return Build.VERSION.RELEASE
}