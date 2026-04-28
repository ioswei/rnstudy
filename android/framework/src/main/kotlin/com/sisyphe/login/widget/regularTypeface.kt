@file:JvmName("SongFont")
@file:JvmMultifileClass

package com.sisyphe.login.widget

import android.content.Context
import android.graphics.Typeface
import com.poseidon.Poseidon
import com.sisyphe.toolkit.CommonConstant
import java.io.File

internal var regularTypeface: Typeface? = null
    private set
    get() = field ?: Typeface.DEFAULT

internal var boldTypeface: Typeface? = null
    private set
    get() = field ?: Typeface.DEFAULT_BOLD

internal fun initTypeface(context: Context) {
    val regularPath = Poseidon.getString(CommonConstant.SpKey.NotoSerifSC_Regular, "")
    regularTypeface = if (regularPath.isNotEmpty() && File(regularPath).exists() && File(regularPath).isFile) {
        Typeface.createFromFile(regularPath)
    } else {
        Typeface.SERIF
    }

    val boldPath = Poseidon.getString(CommonConstant.SpKey.NotoSerifSC_Bold, "")
    boldTypeface = if (boldPath.isNotEmpty() && File(regularPath).exists() && File(regularPath).isFile) {
        Typeface.createFromFile(boldPath)
    } else {
        Typeface.SERIF
    }
}