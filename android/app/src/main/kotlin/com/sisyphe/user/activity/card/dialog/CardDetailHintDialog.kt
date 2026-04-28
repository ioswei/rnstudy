package com.sisyphe.user.activity.card.dialog

import android.os.Bundle
import android.view.*
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserDialogCardHintBinding


/**
 * 储值卡详情-提示弹窗
 */
class CardDetailHintDialog(
    var clickBlock: ((Int) -> Unit)? = null
) : BaseDialogFragment() {

    private var binding: LibUserDialogCardHintBinding? = null
    private var contentStr: String? = null
    private var confirmStr: String? = null
    private var cancelStr: String? = null

    override fun onStart() {
        super.onStart()
        dialog?.window?.apply {
            setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN)
            val windowParams = attributes
            windowParams.gravity = Gravity.CENTER
            windowParams.width = WindowManager.LayoutParams.MATCH_PARENT
            windowParams.height = WindowManager.LayoutParams.WRAP_CONTENT
            attributes = windowParams
            setWindowAnimations(R.style.lib_framework_theme_dialog_scale_animation)
        }
        dialog?.setCanceledOnTouchOutside(false)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibUserDialogCardHintBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        initView()
    }

    private fun initView() {
        binding?.libUserDialogCardHintCancelButton?.setRepeatClickListener {
            clickBlock?.invoke(-1)
            dismiss()
        }
        binding?.libUserDialogCardHintSureButton?.setRepeatClickListener {
            clickBlock?.invoke(1)
        }
        if (!contentStr.isNullOrEmpty()) {
            binding?.libUserDialogCardHintLoss?.text = contentStr
        }
        if (!cancelStr.isNullOrEmpty()) {
            binding?.libUserDialogCardHintCancelButton?.text = cancelStr
        }
        if (!confirmStr.isNullOrEmpty()) {
            binding?.libUserDialogCardHintSureButton?.text = confirmStr
        }
    }

    /**
     * 设置提示内容
     */
    fun setContentStr(str: String) {
        contentStr = str
    }

    /**
     * 设置取消按钮内容
     */
    fun setCancelStr(str: String) {
        cancelStr = str
    }

    /**
     * 设置确认按钮内容
     */
    fun setConfirmStr(str: String) {
        confirmStr = str
    }

}