package com.sisyphe.framework.widget

import android.content.Context
import android.graphics.Typeface
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView
import com.sisyphe.framework.R
import com.sisyphe.framework.widget.fonts.enumetation.ConstantEnum
import com.sisyphe.framework.widget.fonts.utils.BarlowTextTypeFaceUtil

class BarlowFontTextView : AppCompatTextView {

//    constructor(context: Context) : super(context) {
//        setFont()
//    }
//
//    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
//        setFont()
//    }
//
//    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
//        setFont()
//    }
//
//    private fun setFont() {
//        setTypeface(barlowTypeface, Typeface.BOLD_ITALIC)
//    }

    constructor(context: Context) : super(context) {
        setFonts(ConstantEnum.TextTypeFaceEnum.REGULAR)
    }

    constructor(context: Context, style: Int) : super(context) {
        when (style) {
            Typeface.NORMAL -> {
                setFonts(ConstantEnum.TextTypeFaceEnum.REGULAR)
            }
            Typeface.BOLD -> {
                setFonts(ConstantEnum.TextTypeFaceEnum.BOLD)
            }
            Typeface.BOLD_ITALIC -> {
                setFonts(ConstantEnum.TextTypeFaceEnum.BOLD_ITALIC)
            }
            Typeface.ITALIC -> {
                setFonts(ConstantEnum.TextTypeFaceEnum.MEDIUM_ITALIC)
            }
        }
    }

    constructor(context: Context, attrs: AttributeSet) : super(context, attrs) {
        val typedArray = context.obtainStyledAttributes(attrs, R.styleable.BarlowFontTextView)
        val typeFaceInt = typedArray.getInt(R.styleable.BarlowFontTextView_typeFont, 0)
        val textFaceValue = BarlowTextTypeFaceUtil.getTextFaceValue(typeFaceInt)
        setFonts(textFaceValue)
        typedArray.recycle()
    }

    constructor(context: Context, attrs: AttributeSet, defStyle: Int) : super(context, attrs, defStyle) {
        val typedArray = context.obtainStyledAttributes(attrs, R.styleable.BarlowFontTextView)
        val typeFaceInt = typedArray.getInt(R.styleable.BarlowFontTextView_typeFont, 0)
        val textFaceValue = BarlowTextTypeFaceUtil.getTextFaceValue(typeFaceInt)
        setFonts(textFaceValue)
        typedArray.recycle()
    }

    private fun setFonts(textTypeFaceEnum: ConstantEnum.TextTypeFaceEnum) {
        val typeFace = BarlowTextTypeFaceUtil.getTypeFace(textTypeFaceEnum)
        includeFontPadding = false
        /* 常规、粗体两种字重使用字体库，中等字重使用常规加粗实现 */
        when (textTypeFaceEnum) {
            ConstantEnum.TextTypeFaceEnum.MEDIUM -> setTypeface(
                BarlowTextTypeFaceUtil.getTypeFace(ConstantEnum.TextTypeFaceEnum.BOLD),
                Typeface.BOLD_ITALIC
            )
            ConstantEnum.TextTypeFaceEnum.MEDIUM_ITALIC -> setTypeface(
                BarlowTextTypeFaceUtil.getTypeFace(
                    ConstantEnum.TextTypeFaceEnum.MEDIUM_ITALIC))
            else -> typeface = typeFace
        }
    }

    /**
     * 设置字体样式
     *
     * @param textTypeFaceEnum
     */
    fun setTypeFace(textTypeFaceEnum: ConstantEnum.TextTypeFaceEnum) {
        val mTypeFace = BarlowTextTypeFaceUtil.getTypeFace(textTypeFaceEnum)
        /* 常规、粗体两种字重使用字体库，中等字重使用常规加粗实现 */
        if (ConstantEnum.TextTypeFaceEnum.MEDIUM == textTypeFaceEnum) {
            setTypeface(
                BarlowTextTypeFaceUtil.getTypeFace(ConstantEnum.TextTypeFaceEnum.BOLD),
                Typeface.BOLD_ITALIC
            )
        } else {
            typeface = mTypeFace
        }
    }

}
