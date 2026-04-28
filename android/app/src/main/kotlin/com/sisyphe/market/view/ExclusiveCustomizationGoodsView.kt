package com.sisyphe.market.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.framework.view.FlowLayout
import com.sisyphe.gaea.pojo.response.ExclusiveGoodsEntity
import com.sisyphe.gaea.pojo.response.GoodsLabelInfo
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketViewExclusiveCustomizationGoodBinding
import com.sisyphe.toolkit.roundPx

class ExclusiveCustomizationGoodsView(context: Context, attributeSet: AttributeSet? = null) : ConstraintLayout(context, attributeSet) {

    private var binding = LibMarketViewExclusiveCustomizationGoodBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        // layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    fun setBindView(goods: ExclusiveGoodsEntity) {
        binding.libMarketViewExclusiveBookName.text = goods.showCopy
        binding.libMarketViewExclusiveBookCover.loadSrcImage(
            url = goods.cardImageUrl,
            errorResource = R.mipmap.lib_framework_pld_banner_square,
            placeResource = R.mipmap.lib_framework_pld_banner_square
        )

        val filterDatas = goods.goodsLabelInfos.filter { it.labelName.isNotEmpty() }
        if (filterDatas.isNotEmpty()) {
            binding.libMarketViewExclusiveBookFlow.apply {
                visibility = View.VISIBLE
                val layoutPadding = 4f.roundPx()
                setHorizontalSpacing(layoutPadding)
                setVerticalSpacing(layoutPadding)
                setAdapter(filterDatas,
                    R.layout.lib_market_view_exclusive_tag_list_style,
                    object : FlowLayout.ItemView<GoodsLabelInfo?>() {
                        override fun getCover(
                            item: GoodsLabelInfo?,
                            holder: FlowLayout.ViewHolder?,
                            inflate: View?,
                            position: Int
                        ) {
                            holder?.setText(R.id.lib_market_view_exclusive_tag_textview, item?.labelName ?: "")
                        }
                    })
            }
        } else {
            binding.libMarketViewExclusiveBookFlow.visibility = View.GONE
        }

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