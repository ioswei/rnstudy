package com.sisyphe.market.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.gaea.pojo.response.ExclusiveGoodsEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketViewExclusiveCustomizationImageBinding

class ExclusiveCustomizationImageView(context: Context, attributeSet: AttributeSet? = null) : ConstraintLayout(context, attributeSet) {

    private val binding = LibMarketViewExclusiveCustomizationImageBinding.inflate(LayoutInflater.from(context), this, true)

    fun setBindView(goods: ExclusiveGoodsEntity) {
        binding.libMarketAdapterExclusiveLargeCover.loadSrcImage(
            url = goods.cardImageUrl,
            errorResource = R.mipmap.lib_framework_pld_banner_square,
            placeResource = R.mipmap.lib_framework_pld_banner_square
        )

        binding.root.setRepeatClickListener {
            jumpNewAction(
                linkType = goods.linkType,
                skipValue = goods.skipValue,
                subSkipValue = goods.subSkipValue,
                subSkipType = goods.subSkipType,
                skipName = goods.skipName,
                sourceName = "独家定制商品"
            )
        }
    }
}