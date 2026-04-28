package com.sisyphe.framework.widget

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.WindowManager
import androidx.fragment.app.DialogFragment
import com.sisyphe.framework.R


/**
 * DialogFragment框架
 */
open class BaseCenterDialogFragment : DialogFragment() {

    override fun onStart() {
        super.onStart()
        dialog?.window?.let {
            it.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            val windowParams = it.attributes
            windowParams.gravity = Gravity.CENTER
            windowParams.width = WindowManager.LayoutParams.MATCH_PARENT
            windowParams.height = WindowManager.LayoutParams.WRAP_CONTENT
            it.attributes = windowParams
            it.setWindowAnimations(R.style.lib_framework_theme_dialog_up_animation)
        }
    }

}