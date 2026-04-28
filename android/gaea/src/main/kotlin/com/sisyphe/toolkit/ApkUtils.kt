@file:JvmName("ApkUtil")
@file:JvmMultifileClass

package com.sisyphe.toolkit

import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Resources

fun Context.versionCode(): Int {
    try {
        val packageInfo = packageManager.getPackageInfo(packageName, 0)
        return packageInfo.versionCode
    } catch (e: PackageManager.NameNotFoundException) {
        e.printStackTrace()
    }
    return 0
}

/**
 * @param inBuildVersion 是否返回内建版本号
 *
 * @param splitSymbol 连接符
 */
fun Context.versionName(inBuildVersion: Boolean = false, splitSymbol: String = "_"): String {
    val versionName = packageManager.getPackageInfo(packageName, 0).versionName ?: "2.5.1"
    return if (!inBuildVersion) {
        val array = versionName.split("-")
        if (array.isNotEmpty()) {
            array[0].replace(".", splitSymbol)
        } else {
            versionName
        }
    } else {
        versionName
    }
}

/**
 * 获取App的名称
 */
fun Context.appName(): String {
    try {
        val packageInfo = packageManager.getPackageInfo(packageName, 0)
        val applicationInfo = packageInfo.applicationInfo
        val labelRes = applicationInfo?.labelRes ?: 0
        return Resources.getSystem().getString(labelRes)
    } catch (e: PackageManager.NameNotFoundException) {
        e.printStackTrace()
    }
    return ""
}
