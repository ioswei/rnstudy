@file:JvmName("FormUtil")
@file:JvmMultifileClass

package com.sisyphe.toolkit

import java.util.regex.Pattern

/**
 * 判断email格式是否正确
 */
fun String.isEmail(): Boolean {
    val str = "^([a-zA-Z0-9_\\-\\.]+)@((\\[[0-9]{1,3}\\.[0-9]{1,3}\\.[0-9]{1,3}\\.)|(([a-zA-Z0-9\\-]+\\.)+))([a-zA-Z]{2,4}|[0-9]{1,3})(\\]?)$"
    val p = Pattern.compile(str)
    val m = p.matcher(this)
    return m.matches()
}

/**
 * 判断手机格式是否正确
 */
fun String.isMobile(): Boolean {
    val p = Pattern.compile("^(13[0-9]|15[0-9]|17[0135678]|18[0-9]|14[579])[0-9]{8}$")
    val m = p.matcher(this)
    return m.matches()
}