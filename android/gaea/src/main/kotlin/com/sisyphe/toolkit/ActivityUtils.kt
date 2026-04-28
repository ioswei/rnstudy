@file:JvmName("ActivityUtil")
@file:JvmMultifileClass

package com.sisyphe.toolkit

import android.content.Context
import android.view.View
import android.view.inputmethod.InputMethodManager

fun Context.hideIME(view: View) {
    (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).apply {
        hideSoftInputFromWindow(view.windowToken, 0)
    }
}

fun Context.showIME(view: View) {
    (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).apply {
        showSoftInput(view, 0)
    }
}