package com.sisyphe.framework.view

import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView
import com.sisyphe.framework.fonts.iconFont

/**
 * 字体图标控件
 */
class IconFontView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : AppCompatTextView(context, attrs, defStyleAttr) {

    init {
        if (null != iconFont) {
            typeface = iconFont
        }
    }

}