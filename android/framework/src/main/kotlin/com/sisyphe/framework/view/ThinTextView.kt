package com.sisyphe.framework.view

import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView

class ThinTextView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : AppCompatTextView(context, attrs, defStyleAttr) {

    var spacing = -0.08f

    override fun setText(text: CharSequence?, type: BufferType?) {
        letterSpacing = spacing
        super.setText(text, type)
    }

}