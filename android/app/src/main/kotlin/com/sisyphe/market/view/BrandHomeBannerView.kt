package com.sisyphe.market.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.makeramen.roundedimageview.RoundedImageView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketViewBrandHomeBannerBinding
import com.stx.xhb.androidx.entity.SimpleBannerInfo

/**
 * 榜单（列表）首页-banner
 *
 * 1、没有展示中的时候隐藏此区域
 *
 * 2、跳转页面类型：榜单详情页、自定义页面、商品详情页
 */
class BrandHomeBannerView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context) {

    private val binding = LibMarketViewBrandHomeBannerBinding.inflate(LayoutInflater.from(context), this, true)

    fun requestBanner() {
        marketViewmodel.getBrandHomeBanner().observe(activity) {
            val bannerEntity = it.response?.data
            if (bannerEntity != null) {
                if (this.visibility == View.GONE) {
                    this.visibility = View.VISIBLE
                }
                val dataList = mutableListOf<BannerItem>()
                dataList.add(
                    BannerItem(
                        imgUrl = bannerEntity.imgUrl,
                        linkType = bannerEntity.linkType,
                        title = bannerEntity.skipName,
                        skipName = bannerEntity.skipName,
                        skipValue = bannerEntity.skipValue,
                        subSkipType = bannerEntity.subSkipType,
                        subSkipValue = bannerEntity.subSkipValue
                    )
                )
                bindData(dataList)
            } else {
                this.visibility = View.GONE
            }
        }
    }

    private fun bindData(dataList: MutableList<BannerItem>) {
        with(binding.libMarketActivityBrandHomeBanner) {
            setBannerData(R.layout.lib_market_view_brand_home_banner_item, dataList)
            loadImage { _, model, view, _ ->
                val bannerInfo = model as BannerItem

                val imageView = view.findViewById<RoundedImageView>(R.id.lib_market_activity_brand_home_banner_item)

                imageView.loadSrcImage(
                    url = bannerInfo.imgUrl,
                    placeDrawable = imageView.drawable,
                    errorDrawable = imageView.drawable,
                    radius = 4
                )

                view.setRepeatClickListener {
                    //榜单banner跳转:榜单详情页、自定义页面、商品详情页
                    jumpNewAction(
                        linkType = bannerInfo.linkType,
                        skipValue = bannerInfo.skipValue,
                        subSkipValue = bannerInfo.subSkipValue,
                        subSkipType = bannerInfo.subSkipType,
                        skipName = bannerInfo.skipName,
                        sourceName = "榜单首页"
                    )
                }
            }
        }
    }

    data class BannerItem(
        val imgUrl: String,
        val linkType: String,
        val title: String,
        val skipName: String,
        val skipValue: String,
        val subSkipType: String,
        val subSkipValue: String
    ) : SimpleBannerInfo() {
        override fun getXBannerUrl(): Any {
            return imgUrl
        }
    }

}