package com.sisyphe.order.activity.shopping.holder

import android.view.View
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.utils.ProductActivityUtil
import com.sisyphe.mobile.databinding.LibOrderFragmentRecommendItemBinding
import com.sisyphe.order.activity.shopping.bean.ShopBean
import com.sisyphe.order.activity.shopping.communal.holder.CartViewHolder

class GridItemViewHolder(val binding: LibOrderFragmentRecommendItemBinding) : CartViewHolder(binding.root) {
    /**
     * 用于埋点统计来源页面
     */
    var sourceName: String = "购物车页"

    fun refreshData(shopBean: ShopBean) {
        val productBean = shopBean.goodsEntity
        val imageUrl = productBean?.appImgUrl
        val productName = productBean?.appShowName
        val spuAdvanceSale = productBean?.spuAdvanceSale
        val minSalePrice = productBean?.minSalePrice
        val spuType = productBean?.spuType
        val spuCode = productBean?.spuCode
        val salePrice = productBean?.salePrice
        val advName = productBean?.operatorAdvertise //运营广告
        val goodsActivityDTOS = productBean?.goodsActivityDTOS

        // 活动标签
        ProductActivityUtil.setProductActivities(
            binding.libOrderProductActivity,
            goodsActivityDTOS ?: mutableListOf()
        )

        binding.libOrderRecommendCover.apply {
            setImageUrl(
                url = imageUrl,
                localDrawableRes = null,
                spuType = spuType ?: 1
            )
            setShowPresale((spuAdvanceSale ?: 0) > 0)
        }
        binding.libOrderRecommendTitle.text = productName
        binding.libOrderRecommendRmbPrice.text = "$minSalePrice"

        // 商城首页-筛选分类-显示商品标签
        if (advName == null || "" == advName) {
            binding.libOrderProductLabel.visibility = View.GONE
        } else {
            binding.libOrderProductLabel.visibility = View.VISIBLE
            binding.libOrderProductLabel.text = advName
        }

        binding.libOrderRecommendRmbPriceStartTag.visibility = View.GONE
        when (spuType) {
            1 -> {
                binding.libOrderRecommendRmbPrice.text = "$salePrice"
            }

            3 -> {
                binding.libOrderRecommendRmbPrice.text = "$minSalePrice"
            }
        }
        itemView.setRepeatClickListener {
            jumpGoodsDetails(
                spuCode = spuCode ?: "",
                sourceFrom = sourceName,
                isGift = 1 == productBean?.openSearch
            )
        }
    }
}
