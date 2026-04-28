package com.sisyphe.framework.widget

import android.content.Context
import android.graphics.Typeface
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView
import com.sisyphe.framework.fonts.jiangChengItalicBlack700W

/**
 * 江城斜黑体
 */
class JcItalicFontTextView : AppCompatTextView {

    constructor(context: Context) : super(context) {
        setFont()
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        setFont()
    }

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        setFont()
    }

    private fun setFont() {
        setTypeface(jiangChengItalicBlack700W, Typeface.ITALIC)
    }

}
