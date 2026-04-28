package com.sisyphe.im.widget

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibMessageDialogLayoutBinding

/**
 *Created by chm
 *on 2020/12/31
 */
class MessageDialog(context: Context, private val showTitle: String = "", private val rightText: String = "") :
    Dialog(context, R.style.lib_message_custom_dialog), View.OnClickListener {
    private lateinit var dialogBinding: LibMessageDialogLayoutBinding
    var listener: OnDialogClickListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dialogBinding = LibMessageDialogLayoutBinding.inflate(layoutInflater)
        setContentView(dialogBinding.root)
        initListener()
        val window = window
        if (window != null) {
            val layoutParams = window.attributes
            layoutParams.gravity = Gravity.CENTER
            window.attributes = layoutParams
        }

        if (!TextUtils.isEmpty(showTitle)) {
            dialogBinding.libMessageDialogTitleTv.text = showTitle
        }
        if (!TextUtils.isEmpty(rightText)) {
            dialogBinding.libMessageDialogSureBtn.text = rightText
        }
    }

    private fun initListener() {
        dialogBinding.libMessageDialogCancelBtn.setOnClickListener(this)
        dialogBinding.libMessageDialogSureBtn.setOnClickListener(this)
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.lib_message_dialog_cancel_btn -> dismiss()
            R.id.lib_message_dialog_sure_btn -> {
                listener?.onClick()
                dismiss()
            }
        }
    }

    interface OnDialogClickListener {
        fun onClick()
    }
}