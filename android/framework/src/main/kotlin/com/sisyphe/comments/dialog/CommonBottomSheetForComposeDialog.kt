package com.sisyphe.comments.dialog

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.fragment.app.FragmentManager
import com.sisyphe.framework.databinding.LibCommonBottomSheetViewBinding
import com.sisyphe.framework.widget.BaseDialogFragment


/**
 * 通用底部弹出栏
 */
open class CommonBottomSheetForComposeDialog : BaseDialogFragment() {

    private var binding: LibCommonBottomSheetViewBinding? = null
    private var composeContent: (@Composable () -> Unit)? = null // 保存传入的content

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibCommonBottomSheetViewBinding.inflate(inflater, container, false)
        binding?.libCommonBottomSheetViewCompose?.setContent {
            ContentCompose()
        }
        binding?.libCommonBottomSheetViewParents?.setOnClickListener {
            dismiss()
        }
        return binding?.root
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //设置背景透明，才能显示出layout中诸如圆角的布局，否则会有白色底（框）
        setStyle(STYLE_NORMAL, com.sisyphe.framework.R.style.lib_framework_theme_dialog)
        dialog?.window?.requestFeature(Window.FEATURE_NO_TITLE)
    }


    @Composable
    open fun ContentCompose() {
        composeContent?.invoke()
    }

    override fun getGravity(): Int {
        return setGravity()
    }

    override fun getHeight(): Int {
        return WindowManager.LayoutParams.MATCH_PARENT
    }

    protected open fun setGravity(): Int = Gravity.BOTTOM


    open fun open(fragmentManager: FragmentManager, content: @Composable () -> Unit) {
        this.composeContent = content
        show(fragmentManager, CommonBottomSheetForComposeDialog::class.simpleName)
    }


}