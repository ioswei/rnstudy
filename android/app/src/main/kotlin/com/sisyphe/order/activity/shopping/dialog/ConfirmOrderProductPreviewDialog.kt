package com.sisyphe.order.activity.shopping.dialog

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.mobile.databinding.LibOrderDialogConfirmOrderProductPreviewBinding
import com.sisyphe.toolkit.roundPx
import com.sisyphe.ui.util.getProductPreview
import kotlin.math.roundToInt

/**
 * 确认订单页换购商品预览弹窗
 */
class ConfirmOrderProductPreviewDialog(private val skuCode: String?, private val spuCode: String?) : BaseDialogFragment() {

    private var binding: LibOrderDialogConfirmOrderProductPreviewBinding? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibOrderDialogConfirmOrderProductPreviewBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding?.libOrderDialogConfirmOrderProductPreviewWebView?.apply {
            loadUrl(requireContext().getProductPreview(skuCode = skuCode ?: "", spuCode = spuCode ?: ""))
        }

        binding?.libOrderDialogConfirmOrderProductPreviewCloseButton?.setOnClickListener { dismiss() }
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    fun open(fm: FragmentManager) {
        show(fm, ConfirmOrderProductPreviewDialog::class.simpleName)
    }

    override fun getWidth(): Int {
        return screenWidth - 48.roundPx()
    }

    override fun getHeight(): Int {
        return (screenWidth * 1.72f).roundToInt()
    }

    override fun getGravity(): Int {
        return Gravity.CENTER
    }

    override fun getCanceledOnTouchOutside(): Boolean {
        return false
    }
}