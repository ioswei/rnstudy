package com.sisyphe.order.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.gaea.entity.GoodsSkuEntity
import com.sisyphe.gaea.entity.OrderEntity
import com.sisyphe.mobile.databinding.LibOrderLayoutAfterSaleOrderListBinding
import com.sisyphe.toolkit.roundPx
import java.util.*

/**
 * 售后单列表主商品View
 */
class AfterSaleOrderListView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr) {

    private val binding = LibOrderLayoutAfterSaleOrderListBinding.inflate(LayoutInflater.from(context), this)

    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
            setMargins(0, 0, 0, 0.roundPx())
        }
    }

    fun setData(goodsEntity: GoodsSkuEntity, orderEntity: OrderEntity) {
        val type = goodsEntity.skuType
        binding.libOrderNewAfterSaleOrderCover.apply {
            setImageUrl(
                url = goodsEntity.skuImageUrl,
                localDrawableRes = null,
                spuType = type,
            )
            setShowStyleTwo(type)
        }

        if (1 == type || 4 == type) {
            val sb = goodsEntity.authorAdapter.appendAuthorName()
            if (sb.isNotEmpty()) {
                binding.libOrderNewAfterSaleOrderAuthor.text = String.format("%s", sb)
            } else {
                binding.libOrderNewAfterSaleOrderAuthor.text = ""
            }
        } else {
            binding.libOrderNewAfterSaleOrderAuthor.text = ""
        }

        if (1 == type || 4 == type) {
            binding.libOrderNewAfterSaleOrderAuthor.visibility = VISIBLE
            binding.libOrderNewAfterSaleOrderPress.visibility = VISIBLE
            binding.libOrderNewAfterSaleOrderPress.text = goodsEntity.publisher
        } else if (3 == type && goodsEntity.skuAttribute.isNotEmpty()) {
            binding.libOrderNewAfterSaleOrderAuthor.visibility = GONE
            binding.libOrderNewAfterSaleOrderPress.visibility = GONE
        }
        binding.libOrderNewAfterSaleOrderSkuAttribute.visibility = GONE
        if (goodsEntity.skuAttribute.isNotEmpty()) {
            binding.libOrderNewAfterSaleOrderSkuAttribute.visibility = VISIBLE
            binding.libOrderNewAfterSaleOrderSkuAttribute.text = goodsEntity.skuAttribute
        }

        binding.libOrderNewAfterSaleOrderTitle.apply {
            text = String.format(Locale.CHINA, "%s", goodsEntity.appShowName)
            maxLines = if (goodsEntity.skuType == 3) 1 else {
                if (binding.libOrderNewAfterSaleOrderSkuAttribute.visibility == View.VISIBLE && (type == 1 || type == 4)) 1 else 2
            }
        }

        binding.libOrderNewAfterSaleOrderProductCount.text = String.format("申请数量：%d", goodsEntity.afterSaleAmount)

        binding.libOrderNewAfterSaleOrderPrice.text = String.format(Locale.CHINA, "%.2f", goodsEntity.originalPrice.toDouble())
        /*
        when (orderEntity.orderStatus) {
            1, 2, 7, 8 -> {
                binding.libOrderNewAfterSaleOrderPrice.text = String.format(Locale.CHINA, "%.2f", orderEntity.applyFreightRefundAmount + orderEntity.applyProductRefundAmount)
            }
            3, 4, 5, 12 -> {
                binding.libOrderNewAfterSaleOrderPrice.text = String.format(Locale.CHINA, "%.2f", orderEntity.actualProductRefundAmount + orderEntity.actualFreightRefundAmount)
            }
            6 -> {
                binding.libOrderNewAfterSaleOrderPrice.text = String.format(Locale.CHINA, "%.2f", orderEntity.actualTotalRefundAmount)
            }
        }
         */
    }

}