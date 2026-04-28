package com.sisyphe.culture.activity

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import com.pocket.doraemon.screenWidth
import com.sisyphe.mobile.databinding.LibCultureDialogPermissionSettingBinding
import com.sisyphe.toolkit.roundPx

internal class PermissionSettingDialog : DialogFragment() {

    private var binding: LibCultureDialogPermissionSettingBinding? = null

    override fun onStart() {
        super.onStart()
        dialog?.apply {
            setCanceledOnTouchOutside(false)
            setCancelable(false)
        }?.window?.let {
            it.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            val windowParams = it.attributes
            windowParams.gravity = Gravity.TOP
            windowParams.width = screenWidth - 32f.roundPx()
            windowParams.height = WindowManager.LayoutParams.WRAP_CONTENT
            windowParams.dimAmount = 0f
            it.attributes = windowParams
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibCultureDialogPermissionSettingBinding.inflate(inflater, container, false)
        return binding?.root
    }

    fun open(fm: FragmentManager) {
        show(fm, PermissionSettingDialog::class.java.canonicalName)
    }

    fun close() {
        dismiss()
    }

}