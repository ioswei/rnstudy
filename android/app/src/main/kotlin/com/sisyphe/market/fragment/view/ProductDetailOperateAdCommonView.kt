package com.sisyphe.market.fragment.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.databinding.LibMarketLayoutProductDetailOperateAdCommonBinding

/**
 * 商品详情页运营广告位
 */
class ProductDetailOperateAdCommonView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibMarketLayoutProductDetailOperateAdCommonBinding.inflate(
        LayoutInflater.from(context),
        this,
        true
    )

    fun setData(goodsEntity: GoodsEntity) {
        if (goodsEntity.operationSettings.size == 0) {
            visibility = GONE
            return
        }
        val operations = goodsEntity.operationSettings.filter { it.type == "APP" }
        if (operations.isEmpty()) {
            visibility = GONE
            return
        } else {
            visibility = VISIBLE
        }
        val operationAd = operations[0]
        val coverImageUrl = operationAd.imgUrl
        ResourcesCompat.getDrawable(context.resources, com.sisyphe.framework.R.drawable.lib_framework_banner_pld_rectangle, null)?.let {
            binding.libMarketActivityProductDetailWithBookOperateAdConver.loadSrcImage(
                url = coverImageUrl,
                placeDrawable = it,
                errorDrawable = it,
            )
        }

        binding.libMarketActivityProductDetailWithBookOperateAdConver.setRepeatClickListener {
            // 运营位广告跳转
            operationAd.let {
                jumpNewAction(
                    linkType = operationAd.linkType,
                    skipValue = operationAd.skipValue,
                    subSkipValue = operationAd.subSkipValue,
                    subSkipType = operationAd.subSkipType,
                    skipName = operationAd.skipName,
                    sourceName = "商品详情"
                )
            }
        }
    }
}