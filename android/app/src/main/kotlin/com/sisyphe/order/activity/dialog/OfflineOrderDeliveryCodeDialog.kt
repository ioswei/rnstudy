package com.sisyphe.order.activity.dialog

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import com.sisyphe.framework.utils.QRCodeCreate
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.mobile.databinding.LibOrderDialogOfflineOrderDeliveryCodeBinding
import com.sisyphe.toolkit.roundPx

/**
 * 线下订单-订单提货码弹窗
 *
 * 订单列表 @see [com.sisyphe.order.activity.fragment.OfflineOrderListFragment]
 */
class OfflineOrderDeliveryCodeDialog(private val deliveryCode: String, private val orderCodeExplain: String) : BaseDialogFragment() {

    private var binding: LibOrderDialogOfflineOrderDeliveryCodeBinding? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibOrderDialogOfflineOrderDeliveryCodeBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (deliveryCode.isNotEmpty()) {
            binding?.libOrderDialogOfflineOrderCodeDeliveryCodeQr?.setImageBitmap(
                QRCodeCreate.createQRCode(deliveryCode, 160, 160, 0, "#000000", false)
            )
            binding?.libOrderDialogOfflineOrderCodeDeliveryCodeBar?.setImageBitmap(QRCodeCreate.createBarCode(deliveryCode))
        }

        binding?.libOrderDialogOfflineOrderCodeDeliveryCode?.text = String.format("%s", deliveryCode)
        binding?.libOrderDialogOfflineOrderExplain?.text = String.format("%s", orderCodeExplain)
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
        show(fm, OfflineOrderDeliveryCodeDialog::class.simpleName)
    }

}