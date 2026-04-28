package com.sisyphe.market.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.mobile.databinding.LibMarketViewProductDetailTopInfoBinding

/**
 * 商品详情-顶部信息
 */
class ProductDetailTopInfoView(context: Context, attributeSet: AttributeSet? = null) : ConstraintLayout(context, attributeSet) {
    private val binding = LibMarketViewProductDetailTopInfoBinding.inflate(LayoutInflater.from(context), this, true)
}