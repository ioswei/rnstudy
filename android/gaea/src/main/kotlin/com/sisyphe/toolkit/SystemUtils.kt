@file:JvmName("SystemUtil")
@file:JvmMultifileClass

package com.sisyphe.toolkit

import android.app.Activity
import android.content.res.Configuration
import android.content.res.Resources
import android.graphics.Rect
import android.view.View
import android.view.ViewGroup
import com.pocket.doraemon.screenSize
import java.net.URLDecoder

private const val NAVIGATION = "navigationBarBackground"

/**
 * 判断导航栏是否存在
 */
fun isNavigationBarExist(activity: Activity?): Boolean {
    val vp = activity?.window?.decorView as ViewGroup?
    if (vp != null) {
        for (i in 0 until vp.childCount) {
            vp.getChildAt(i).context.packageName
            if (View.NO_ID != vp.getChildAt(i).id && activity?.resources?.getResourceEntryName(vp.getChildAt(i).id) == NAVIGATION) {
                return true
            }
        }
    }
    return false
}

fun isPortrait(): Boolean = Resources.getSystem().configuration.orientation == Configuration.ORIENTATION_PORTRAIT

/**
 * 通过宽高计算notch的Rect
 *
 * @param notchWidth  刘海的宽
 * @param notchHeight 刘海的高
 */
fun calculateNotchRect(notchWidth: Int, notchHeight: Int): Rect {
    val screenSize = screenSize
    val screenWidth = screenSize[0]
    val screenHeight = screenSize[1]
    val left: Int
    val top: Int
    val right: Int
    val bottom: Int
    if (isPortrait()) {
        left = (screenWidth - notchWidth) / 2
        top = 0
        right = left + notchWidth
        bottom = notchHeight
    } else {
        left = 0
        top = (screenHeight - notchWidth) / 2
        right = notchHeight
        bottom = top + notchWidth
    }
    return Rect(left, top, right, bottom)
}

fun String?.urlDecode(charset: String = "utf-8"): String {
    return if (true == this?.isNotEmpty()) {
        try {
            return URLDecoder.decode(this, charset)
        } catch (e: Exception) {
            this
        }
    } else {
        ""
    }
}