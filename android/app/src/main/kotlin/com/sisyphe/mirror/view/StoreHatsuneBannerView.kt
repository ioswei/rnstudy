package com.sisyphe.mirror.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.gaea.pojo.mirror.response.MirrorHatsuneAdResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorLayoutStoreHatsuneBannerBinding
import com.stx.xhb.androidx.entity.SimpleBannerInfo

/**
 * 初音未来
 * 活动引导页
 */
class StoreHatsuneBannerView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val mBinding = LibMirrorLayoutStoreHatsuneBannerBinding.inflate(LayoutInflater.from(context), this, true)


    fun setData(arrayList: ArrayList<MirrorHatsuneAdResponse.banners>) {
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

        with(mBinding.libMirrorLayoutStoreHatsuneBannerBanner) {
            setBannerData(R.layout.lib_mirror_layout_store_detail_hatsune_banner_item, dataList)
            loadImage { _, model, view, _ ->
                val bannerItem = model as BannerItem
                val imageView = view.findViewById<ImageView>(R.id.lib_mirror_layout_store_detail_hatsune_banner_item_bg)
                imageView.loadSrcImage(
                    url = bannerItem.imgUrl
                )

                view.setRepeatClickListener {
                    jumpNewAction(
                        linkType = bannerItem.linkType,
                        skipValue = bannerItem.skipValue,
                        subSkipValue = bannerItem.subSkipValue,
                        subSkipType = bannerItem.subSkipType,
                        skipName = bannerItem.title,
                        sourceName = "初音未来-活动引导页"
                    )
                }
            }
        }
    }


    data class BannerItem(var imgUrl: String, var linkType: String, var skipValue: String, var subSkipValue: String, var subSkipType: String, var title: String) : SimpleBannerInfo() {
        override fun getXBannerUrl(): Any {
            return ""
        }
    }


}