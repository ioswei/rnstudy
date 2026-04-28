package com.sisyphe.order.activity.dialog

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.utils.QRCodeCreate
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.mobile.databinding.LibOrderDialogOfflineOrderCodeBinding
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast

/**
 * 线下订单-订单编码弹窗
 *
 * 订单列表 @see [com.sisyphe.order.activity.fragment.OfflineOrderListFragment]
 */
class OfflineOrderCodeDialog(private val orderCode: String, private val orderCodeExplain: String) : BaseDialogFragment() {

    private var binding: LibOrderDialogOfflineOrderCodeBinding? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibOrderDialogOfflineOrderCodeBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (orderCode.isNotEmpty()) {
            binding?.libOrderDialogOfflineOrderCodeCodeBar?.setImageBitmap(QRCodeCreate.createBarCode(orderCode))
        }

        binding?.libOrderDialogOfflineOrderCodeCode?.text = String.format("%s", orderCode)
        binding?.libOrderDialogOfflineOrderExplain?.text = String.format("%s", orderCodeExplain)
        binding?.libOrderDialogOfflineOrderCodeCopy?.setRepeatClickListener {
            val clipboardManager = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboardManager.setPrimaryClip(ClipData.newPlainText("OrderCode", orderCode))
            context?.toast("复制成功")
        }
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    override fun getHeight(): Int {
        return 400.roundPx()
    }

    override fun getGravity(): Int {
        return Gravity.BOTTOM
    }

    fun open(fm: FragmentManager) {
        show(fm, OfflineOrderCodeDialog::class.simpleName)
    }

}