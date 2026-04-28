package com.sisyphe.framework.view

import android.content.Context
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.util.AttributeSet
import android.view.ViewTreeObserver
import androidx.appcompat.widget.AppCompatTextView
import com.pocket.doraemon.screenWidth
import com.sisyphe.toolkit.dp
import net.lucode.hackware.magicindicator.buildins.UIUtil

class AdaptionSizeTextView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0) :
    AppCompatTextView(context, attrs, defStyleAttr), ViewTreeObserver.OnGlobalLayoutListener {


    fun setAdaptText(text: CharSequence) {
        textSize = if (getAdaptLineCount(text) > 3) {
            // 行数大于3行,显示小字体
            setPadding(UIUtil.dip2px(context, 24.0), 0, UIUtil.dip2px(context, 24.0), 0)
            14f.dp()
        } else {
            setPadding(UIUtil.dip2px(context, 41.0), 0, UIUtil.dip2px(context, 41.0), 0)
            18f.dp()
        }
        setText(text)
    }

    private fun getAdaptLineCount(text: CharSequence): Int {
        val textP = TextPaint()
        textP.typeface = typeface
        textP.textSize = UIUtil.dip2px(context, 18.0).toFloat()
        val staticLayout = StaticLayout(text, textP, (screenWidth * 0.672f).toInt(), Layout.Alignment.ALIGN_CENTER, 1f, 0f, false)
        return staticLayout.lineCount
    }

    override fun onGlobalLayout() {
    }

}