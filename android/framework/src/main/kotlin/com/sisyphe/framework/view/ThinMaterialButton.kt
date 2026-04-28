package com.sisyphe.framework.view

import android.content.Context
import android.util.AttributeSet
import com.google.android.material.button.MaterialButton

class ThinMaterialButton @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : MaterialButton(context, attrs, defStyleAttr) {

    override fun setText(text: CharSequence?, type: BufferType?) {
        super.setText(text, type)
        //letterSpacing = 0.05f//-0.1f
    }

}