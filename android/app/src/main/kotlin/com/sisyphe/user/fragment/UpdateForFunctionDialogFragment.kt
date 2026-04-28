package com.sisyphe.user.fragment

import android.os.Bundle
import android.view.View
import com.pocket.doraemon.screenHeight
import com.sisyphe.framework.utils.DownloadUtils
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel

/**
 * 单功能更新弹窗
 */
class UpdateForFunctionDialogFragment(private val downloadUrl: String, version: String, title: String, description: String, updateType: Int) :
    UpdateDialogFragment(version, title, description, updateType) {

    private var isDowning = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding?.libUserFragmentDialogUpdateCloseButton?.setOnClickListener {
            if (!isDowning) {
                dismiss()
                onDialogListener?.cancel()
            } else {
                requireContext().toast("版本正在升级中，暂时无法关闭哦")
            }
        }
        binding?.libUserFragmentDialogUpdateSureButton?.setOnClickListener {
            when (onDialogListener?.onSure(false)) {
                OnDialogListener.OpenType.EXTERNAL -> {
                }

                OnDialogListener.OpenType.INTERNAL -> {
                    binding?.libUserFragmentDialogUpdateProgressBar?.visibility = View.VISIBLE
                    it.visibility = View.GONE
                }

                else -> {}
            }
        }
    }

    override fun getHeight(): Int {
        return (screenHeight * 0.5f).toInt()
    }

    override fun getAnimationRes(): Int {
        return R.style.lib_framework_theme_dialog_scale_animation
    }

    override fun getCanceledOnTouchOutside(): Boolean {
        return false
    }

    override fun getCancelable(): Boolean {
        return false
    }

    override fun onDestroy() {
        super.onDestroy()
    }
}