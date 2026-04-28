package com.sisyphe.order.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.gaea.entity.GoodsSkuEntity
import com.sisyphe.gaea.entity.OrderEntity
import com.sisyphe.mobile.databinding.LibOrderLayoutAfterSaleOrderListGiftBinding
import com.sisyphe.toolkit.roundPx
import java.util.*

/**
 * 售后单列表赠品View
 */
class AfterSaleOrderListGiftView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr) {

    private val binding = LibOrderLayoutAfterSaleOrderListGiftBinding.inflate(LayoutInflater.from(context), this)

    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
            setMargins(0, 0, 0, 12.roundPx())
        }
    }

    fun setData(goodsEntity: GoodsSkuEntity, orderEntity: OrderEntity) {
        val type = goodsEntity.skuType
        binding.libOrderLayoutAfterSaleOrderListGiftCover.apply {
                setImageUrl(
                    url = goodsEntity.skuImageUrl,
                    localDrawableRes = null,
                    spuType = type,
                )
                setShowStyleTwo(type)
        }

        binding.libOrderLayoutAfterSaleOrderListGiftTitle.apply {
            text = String.format(Locale.CHINA, "%s", goodsEntity.appShowName)
            maxLines = if (goodsEntity.skuType == 3) 1 else 2
        }

        binding.libOrderDetailGoodsViewSkuAttribute.visibility = View.GONE
        if (goodsEntity.skuAttribute.isNotEmpty()) {
            binding.libOrderDetailGoodsViewSkuAttribute.visibility = View.VISIBLE
            binding.libOrderDetailGoodsViewSkuAttribute.text = goodsEntity.skuAttribute
        }

        binding.libOrderLayoutAfterSaleOrderListGiftCount.text = String.format("申请数量：%d", goodsEntity.afterSaleAmount)
    }

}