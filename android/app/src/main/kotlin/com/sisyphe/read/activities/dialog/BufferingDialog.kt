package com.sisyphe.read.activities.dialog

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.fragment.app.FragmentManager
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.mobile.databinding.LibReadDialogBufferingBinding

object BufferingDialog : BaseDialogFragment() {

    private var binding: LibReadDialogBufferingBinding? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibReadDialogBufferingBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    override fun getWidth(): Int {
        return WindowManager.LayoutParams.WRAP_CONTENT
    }

    override fun getHeight(): Int {
        return WindowManager.LayoutParams.WRAP_CONTENT
    }

    override fun getCanceledOnTouchOutside(): Boolean {
        return false
    }

    override fun getCancelable(): Boolean {
        return true
    }

    override fun getGravity(): Int {
        return Gravity.CENTER
    }

    override fun getAnimationRes(): Int {
        return 0
    }

    fun open(fragmentManager: FragmentManager) {
        show(fragmentManager, BufferingDialog::class.simpleName)
    }

    fun close() {
        dismiss()
    }

    override fun getDimAmount(): Float {
        return 0f
    }

}