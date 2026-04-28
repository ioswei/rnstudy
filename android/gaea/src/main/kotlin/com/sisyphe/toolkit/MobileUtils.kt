@file:JvmName("MobileUtil")
@file:JvmMultifileClass

package com.sisyphe.toolkit

import android.content.Context
import android.provider.Settings

/**
 * 获取设备唯一码
 */
fun getMacAddress(context: Context): String {
    return Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID) ?: ""
}