package com.sisyphe.framework

import android.os.Bundle
import androidx.annotation.Nullable
import androidx.fragment.app.DialogFragment

open class BaseDialog : DialogFragment() {

    var backOff: BackOff? = null

    override fun onCreate(@Nullable savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.lib_framework_theme_dialog_bottom)
    }

    interface BackOff {
        fun callback(data: Bundle?)
    }

}