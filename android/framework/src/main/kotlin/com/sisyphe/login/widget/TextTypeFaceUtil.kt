package com.sisyphe.login.widget

import android.graphics.Typeface
import android.widget.TextView

/**
 * 字体处理
 */
internal object TextTypeFaceUtil {
    fun setTextTypeFace(textView: TextView, textTypeFaceEnum: TextTypeFaceEnum) {
        val regularTypeface = regularTypeface!!
        val boldTypeface = boldTypeface!!
        if (textTypeFaceEnum === TextTypeFaceEnum.BOLD) {
            textView.typeface = boldTypeface
        } else {
            textView.typeface = regularTypeface
        }
    }

    @JvmStatic
    fun getTypeFace(textTypeFaceEnum: TextTypeFaceEnum): Typeface {
        val regularTypeface = regularTypeface!!
        val boldTypeface = boldTypeface!!
        val typeface: Typeface
        typeface = if (textTypeFaceEnum === TextTypeFaceEnum.BOLD) {
            boldTypeface
        } else {
            regularTypeface
        }
        return typeface
    }

    @JvmStatic
    fun getTextFaceValue(type: Int): TextTypeFaceEnum {
        return when (type) {
            1 -> TextTypeFaceEnum.MEDIUM
            2 -> TextTypeFaceEnum.BOLD
            else -> TextTypeFaceEnum.REGULAR
        }
    }
}