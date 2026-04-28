package com.sisyphe.login.widget

import android.content.Context
import android.graphics.Typeface
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView
import com.sisyphe.framework.R
import com.sisyphe.login.widget.TextTypeFaceUtil.getTextFaceValue
import com.sisyphe.login.widget.TextTypeFaceUtil.getTypeFace

/**
 * 宋体文本字体控件
 */
internal class SongTypefaceTextView : AppCompatTextView {

    constructor(context: Context) : super(context) {
        setFonts(context, TextTypeFaceEnum.REGULAR)
    }

    constructor(context: Context, style: Int) : super(context) {
        if (style == Typeface.NORMAL) {
            setFonts(context, TextTypeFaceEnum.REGULAR)
        } else if (style == Typeface.BOLD) {
            setFonts(context, TextTypeFaceEnum.BOLD)
        }
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        val typedArray = context.obtainStyledAttributes(attrs, R.styleable.lib_login_SongTypeFaceTextView)
        val typeFaceInt = typedArray.getInt(R.styleable.lib_login_SongTypeFaceTextView_typeStyle, 0)
        val textFaceValue = getTextFaceValue(typeFaceInt)
        setFonts(context, textFaceValue)
        typedArray.recycle()
    }

    constructor(context: Context, attrs: AttributeSet?, defStyle: Int) : super(context, attrs, defStyle) {
        val typedArray = context.obtainStyledAttributes(attrs, R.styleable.lib_login_SongTypeFaceTextView)
        val typeFaceInt = typedArray.getInt(R.styleable.lib_login_SongTypeFaceTextView_typeStyle, 0)
        val textFaceValue = getTextFaceValue(typeFaceInt)
        setFonts(context, textFaceValue)
        typedArray.recycle()
    }

    private fun setFonts(context: Context, textTypeFaceEnum: TextTypeFaceEnum) {
        val typeFace = getTypeFace(textTypeFaceEnum)
        includeFontPadding = false

        /* 常规、粗体两种字重使用字体库，中等字重使用常规加粗实现 */if (TextTypeFaceEnum.MEDIUM === textTypeFaceEnum) {
            setTypeface(getTypeFace(TextTypeFaceEnum.REGULAR), Typeface.BOLD)
        } else {
            typeface = typeFace
        }
    }
}