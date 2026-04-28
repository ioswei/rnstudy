package com.sisyphe.market.dialog

import android.content.DialogInterface
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.market.fragment.GiftsListFragment
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketDialogGoodsPreferentialDetailGoodsBinding
import com.sisyphe.toolkit.CommonConstant
import dagger.hilt.android.AndroidEntryPoint

/**
 * 活动详情-选择满赠、换购商品
 */
@AndroidEntryPoint
class GoodsPreferentialDetailGoodsDialog(
    val block: (Map<String, Any>?, selectedGoodsSkuIds: List<String>?) -> Unit = { _, _ -> }
) : BaseDialogFragment() {

    private lateinit var binding: LibMarketDialogGoodsPreferentialDetailGoodsBinding

    private var goodsActivityEntity: GoodsActivityEntity? = null
    private var isOnlyLook: Boolean = false
    private var quantity: Int = 0
    private var skuCode: String? = null

    private var comeFrom: String? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = LibMarketDialogGoodsPreferentialDetailGoodsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)

        goodsActivityEntity = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arguments?.getParcelable("entity", GoodsActivityEntity::class.java)
        } else {
            arguments?.getParcelable("entity")
        }

        isOnlyLook = arguments?.getBoolean("onlyLook", false) ?: false
        comeFrom = arguments?.getString(CommonConstant.BundleKey.SOURCE_FROM)
        quantity = arguments?.getInt("quantity", 0) ?: 0
        skuCode = arguments?.getString("skuCode")

        initView()
    }

    private fun initView() {
        childFragmentManager.beginTransaction()
            .add(
                R.id.lib_market_dialog_goods_preferential_detail_goods_content,
                GiftsListFragment { type, selectedGoodsSkuIds, _ ->
                    block.invoke(type, selectedGoodsSkuIds)
                    dismiss()
                }.apply {
                    arguments = Bundle().apply {
                        putParcelable("entity", goodsActivityEntity)
                        putBoolean("onlyLook", isOnlyLook)
                        putInt("quantity", quantity)
                        putString("skuCode", skuCode)
                        putString(CommonConstant.BundleKey.SOURCE_FROM, comeFrom)
                    }
                }
            )
            .commit()
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        block.invoke(null, null)
    }
}