package com.sisyphe.framework.view

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.sisyphe.framework.BaseDialog
import com.sisyphe.framework.databinding.LibFrameworkCallPhoneDialogBinding

/**
 * 拨打电话
 */
class CallPhoneDialog(val phoneNum: String, val title: String) : BaseDialog() {

    private var binding: LibFrameworkCallPhoneDialogBinding? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibFrameworkCallPhoneDialogBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        val dm = DisplayMetrics()
        activity?.windowManager?.defaultDisplay?.getMetrics(dm)
        dialog?.window?.attributes?.height?.let { dialog?.window?.setLayout(dm.widthPixels, it) }
        dialog?.window?.setGravity(Gravity.CENTER)
        dialog?.setCanceledOnTouchOutside(true)
        initView()
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    private fun initView() {
        binding?.libFrameworkCallPhoneDialogTitle?.text = String.format("%s", title)
        binding?.libFrameworkCallPhoneDialogPhone?.text = String.format("%s", phoneNum)
        binding?.libFrameworkCallPhoneDialogCancel?.setOnClickListener {
            this.dismiss()
        }
        binding?.libFrameworkCallPhoneDialogSure?.setOnClickListener {
            callPhone(phoneNum)
            dismiss()
        }
    }

    private fun callPhone(phoneNum: String) {
        val intent = Intent()
        intent.action = "android.intent.action.VIEW"
        intent.data = Uri.parse("tel:$phoneNum")
        context?.startActivity(intent)
    }

}