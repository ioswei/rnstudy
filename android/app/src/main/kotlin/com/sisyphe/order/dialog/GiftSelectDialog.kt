package com.sisyphe.order.dialog

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.ViewModelProvider
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.pojo.response.CommodityBasicEntity
import com.sisyphe.mobile.commodity.CommodityMaterialViewModel
import com.sisyphe.mobile.commodity.dialog.GiftSelectDialogComponent

class GiftSelectDialog : BaseDialogFragment() {

    private val commodityMaterialViewModel: CommodityMaterialViewModel by lazy { ViewModelProvider(this)[CommodityMaterialViewModel::class.java] }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val skuCode = arguments?.getString("skuCode", "") ?: ""
        val goodsType = arguments?.getString("goodsType", "") ?: "SKU"
        val giftProductInfo = if (Build.VERSION_CODES.TIRAMISU <= Build.VERSION.SDK_INT) {
            arguments?.getParcelable("giftProductInfo", CommodityBasicEntity.GiftProductInfo::class.java)
        } else {
            arguments?.getParcelable("giftProductInfo")
        }

        return ComposeView(requireContext()).apply {
            setContent {
                commodityMaterialViewModel.syncSkuCode(skuCode)
                commodityMaterialViewModel.syncGiftEntity(giftProductInfo)
                commodityMaterialViewModel.syncGoodsType(goodsType)
                val isGiftDialogVisible by remember { commodityMaterialViewModel.isGiftDialogVisible }
                if (isGiftDialogVisible) {
                    GiftSelectDialogComponent(commodityMaterialViewModel = commodityMaterialViewModel)
                }
            }
        }
    }

    override fun getDimAmount(): Float {
        return 0f
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        commodityMaterialViewModel.showGiftDialog()
    }

    fun open(fm: FragmentManager) {
        show(fm, GiftSelectDialog::class.simpleName)
    }
}