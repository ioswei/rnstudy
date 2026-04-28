package com.sisyphe.framework.view

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.FrameLayout
import androidx.annotation.LayoutRes
import androidx.fragment.app.FragmentManager
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.sisyphe.framework.R
import com.sisyphe.toolkit.roundDp

/**
 * 通用 BottomSheetDialog
 */
class SisypheBottomSheetDialog<T>(
    private val t: T? = null,
    private val mHeight: Int = 650f.roundDp(),
    @LayoutRes private val layoutRes: Int,
    private val onViewCreated: (T?, View, BottomSheetDialogFragment) -> Unit
) : BottomSheetDialogFragment() {

    private var behavior: BottomSheetBehavior<FrameLayout>? = null

    override fun getTheme(): Int {
        return R.style.lib_framework_custom_dialog_new
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        dialog?.window?.apply {
            requestFeature(Window.FEATURE_NO_TITLE)
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        }
        return inflater.inflate(layoutRes, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        onViewCreated.invoke(t, view, this)
    }

    fun open(fragmentManager: FragmentManager) {
        show(fragmentManager, SisypheBottomSheetDialog::class.java.simpleName)
    }

}