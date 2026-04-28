package com.sisyphe.framework.view.dialog

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.databinding.LibFrameworkViewGlobalWaiting2Binding
import com.sisyphe.framework.databinding.LibFrameworkViewGlobalWaitingBinding

/**
 * android 仿探探效果
 */
class WaitingDialogAndroidView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : ConstraintLayout(context, attrs, defStyleAttr) {

    private var mainBinding: LibFrameworkViewGlobalWaiting2Binding =
        LibFrameworkViewGlobalWaiting2Binding.inflate(LayoutInflater.from(context), this, true)


}