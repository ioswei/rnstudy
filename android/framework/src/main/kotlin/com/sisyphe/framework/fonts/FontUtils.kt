@file:JvmName("SongFont")
@file:JvmMultifileClass

package com.sisyphe.framework.fonts

import android.content.Context
import android.graphics.Typeface
import com.poseidon.Poseidon
import com.sisyphe.toolkit.CommonConstant
import java.io.File

var regularTypeface: Typeface? = null
    private set
    get() = field ?: Typeface.DEFAULT

var boldTypeface: Typeface? = null
    private set
    get() = field ?: Typeface.DEFAULT_BOLD


var semiBoldTypeface: Typeface? = null
    private set
    get() = field ?: Typeface.DEFAULT_BOLD

var stheitiTypeface: Typeface? = null
    private set
    get() = field ?: Typeface.DEFAULT

var barlowBoldTypeface: Typeface? = null
    private set
    get() = field ?: Typeface.DEFAULT

var barlowBoldItalicTypeface: Typeface? = null
    private set
    get() = field ?: Typeface.DEFAULT

var barlowMediumItalicTypeface: Typeface? = null
    private set
    get() = field ?: Typeface.DEFAULT

var jiangChengItalicBlack700W: Typeface? = null
    private set
    get() = field ?: Typeface.DEFAULT

var iconFont: Typeface? = null
    private set

fun initTypeface(context: Context) {

    try {
        val regularFontPath = Poseidon.getString(CommonConstant.SpKey.NotoSerifSC_Regular, "")
        regularTypeface = if (regularFontPath.isNotEmpty() && File(regularFontPath).exists() && File(regularFontPath).isFile && 0L < File(regularFontPath).length()) {
            Typeface.createFromFile(regularFontPath)
        } else {
            Typeface.DEFAULT
        }

        val boldFontPath = Poseidon.getString(CommonConstant.SpKey.NotoSerifSC_Bold, "")
        boldTypeface = if (boldFontPath.isNotEmpty() && File(boldFontPath).exists() && File(boldFontPath).isFile && 0L < File(boldFontPath).length()) {
            Typeface.createFromFile(boldFontPath)
        } else {
            Typeface.DEFAULT
        }

        semiBoldTypeface = Typeface.createFromAsset(context.assets, "font/Manrope-SemiBold.ttf")
        stheitiTypeface = Typeface.createFromAsset(context.assets, "font/fonteditor.ttf")
        barlowBoldTypeface = Typeface.createFromAsset(context.assets, "font/Barlow-Bold.ttf")
        barlowMediumItalicTypeface = Typeface.createFromAsset(context.assets, "font/Barlow-MediumItalic.ttf")
        barlowBoldItalicTypeface = Typeface.createFromAsset(context.assets, "font/Barlow-BoldItalic.ttf")
        jiangChengItalicBlack700W = Typeface.createFromAsset(context.assets, "font/JiangChengItalicBlack700W.ttf")
        iconFont = Typeface.createFromAsset(context.assets, "icon/sisyphe.ttf")

    } catch (e: RuntimeException) {
        e.printStackTrace()
    }
}