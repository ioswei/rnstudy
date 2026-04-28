package com.sisyphe.market.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.framework.widget.RvBanner
import com.sisyphe.gaea.pojo.response.BannerResponseX
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketExclusiveCustomizationBannerViewBinding

class ExclusiveCustomizationBannerView(context: Context, attributeSet: AttributeSet? = null) : ConstraintLayout(context, attributeSet) {

    private val binding = LibMarketExclusiveCustomizationBannerViewBinding.inflate(LayoutInflater.from(context), this, true)


    private var bannerDatas: MutableList<BannerResponseX.DataBean>? = null

    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        binding.libMarketViewExclusiveCustomizationBanner.setOnRvBannerClickListener(object : RvBanner.OnRvBannerClickListener {
            override fun onClick(position: Int) {
                bannerDatas?.let {
                    val entity = it[position]
                    jumpNewAction(
                        linkType = entity.linkType,
                        skipValue = entity.skipValue,
                        subSkipValue = entity.subSkipValue,
                        subSkipType = entity.subSkipType,
                        skipName = entity.skipName,
                        sourceName = "独家定制banner"
                    )
                }
            }
        })
    }


    fun setBindView(datas: MutableList<BannerResponseX.DataBean>? = null) {
        bannerDatas = datas
        datas?.let {
            binding.libMarketViewExclusiveCustomizationBanner.setImageLoader(object : RvBanner.BannerLoader {
                override fun displayBanner(itemView: View, data: Any, position: Int) {
                    if (data is BannerResponseX.DataBean) {
                        itemView.findViewById<ImageView>(R.id.lib_market_exclusive_customization_banner_item_card).loadSrcImage(
                            url = data.bannerImageUrl,
                            errorResource = R.mipmap.lib_framework_pld_banner_square,
                            placeResource = R.mipmap.lib_framework_pld_banner_square
                        )
                    }
                }
            })
            binding.libMarketViewExclusiveCustomizationBanner.setRvBannerData(it.toMutableList(), R.layout.lib_market_exclusive_customization_banner_item)
        }
    }
}