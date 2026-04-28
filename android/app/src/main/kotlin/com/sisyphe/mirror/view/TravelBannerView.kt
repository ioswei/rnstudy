package com.sisyphe.mirror.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.gaea.pojo.response.BannerResponseX
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorLayoutTravelBannerBinding
import com.stx.xhb.androidx.entity.SimpleBannerInfo

class TravelBannerView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibMirrorLayoutTravelBannerBinding.inflate(LayoutInflater.from(context), this)

    fun setData(arrayList: MutableList<BannerResponseX.DataBean>) {
        val dataList = mutableListOf<BannerItem>()
        arrayList.forEach {
            dataList.add(
                BannerItem(
                    imgUrl = it.imgUrl,
                    linkType = it.linkType,
                    skipValue = it.skipValue,
                    subSkipValue = it.subSkipValue,
                    subSkipType = it.subSkipType,
                    title = it.skipName
                )
            )
        }

        with(binding.libMirrorLayoutStoreBannerBanner) {
            setBannerData(R.layout.lib_mirror_travel_banner_item, dataList)
            loadImage { _, model, view, _ ->
                val bannerItem = model as BannerItem

                val imageView = view.findViewById<ImageView>(R.id.lib_mirror_layout_store_detail_banner_item_cover)

                imageView.loadSrcImage(url = bannerItem.imgUrl)

                view.setRepeatClickListener {
                    jumpNewAction(
                        linkType = bannerItem.linkType,
                        skipValue = bannerItem.skipValue,
                        subSkipValue = bannerItem.subSkipValue,
                        subSkipType = bannerItem.subSkipType,
                        skipName = bannerItem.title,
                        sourceName = "镜像店旅行店店铺页"
                    )
                }
            }
        }
    }

    data class BannerItem(val imgUrl: String, val linkType: String, val skipValue: String, val subSkipValue: String, val subSkipType: String, val title: String) : SimpleBannerInfo() {
        override fun getXBannerUrl(): Any {
            return imgUrl
        }
    }

}