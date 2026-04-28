package com.sisyphe.market.fragment.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.image.loadSrcImage

import com.sisyphe.gaea.pojo.market.entity.FloorAdvert
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketHomeCategoryBannerBinding
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.utils.jumpNewAction
import com.stx.xhb.androidx.XBanner
import com.stx.xhb.androidx.entity.SimpleBannerInfo
import com.stx.xhb.androidx.transformers.Transformer
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * 商城首页-分类Banner控件
 */
@AndroidEntryPoint
class MarketHomeCategoryBannerView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs),
    ViewModelAccessor by ViewModelInjector(context) {

    var binding =
        LibMarketHomeCategoryBannerBinding.inflate(LayoutInflater.from(context), this, true)


    init {
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
        initView()
    }

    private fun initView() {
        val bannerView = binding.libMarketHomeCategoryBanner
        //设置banner页面切换动画
        bannerView.setPageTransformer(Transformer.Default)
        bannerView.viewPager?.currentItem = 0
    }

    fun setData(list: MutableList<FloorAdvert>) {
        binding.libMarketHomeCategoryBanner.apply {
            val bannerList = convertInternalData(list)
            bindingView(bannerView = this, bannerList)
            if (bannerList.size > 1) {
                setAutoPlayAble(true)
                setAllowUserScrollable(true)
            } else {
                setAutoPlayAble(false)
                setAllowUserScrollable(false)
            }
        }
    }

    private fun bindingView(bannerView: XBanner, bannerInfos: List<BannerInfo>) {
        bannerView.setBannerData(R.layout.lib_market_home_category_banner_item, bannerInfos)
        //加载广告图片
        bannerView.loadImage { _, _, view, position ->
            //1、此处使用的Glide加载图片，可自行替换自己项目中的图片加载框架
            //2、返回的图片路径为Object类型，你只需要强转成你传输的类型就行，切记不要胡乱强转！
            val bannerInfo = bannerInfos[position]
            val imageUrl = bannerInfo.xBannerUrl

            val imageView =
                view.findViewById<ImageView>(R.id.lib_market_home_category_banner_item_image_view)
            imageView.loadSrcImage(
                url = imageUrl,
                placeResource = R.drawable.lib_framework_banner_pld_rectangle,
                errorResource = R.drawable.lib_framework_banner_pld_rectangle,
                isCache = true
            )

            imageView.setRepeatClickListener {
                //埋点处理
                trackLambda("OnlineStorePageAdsAreaCardClick") {
                    buildJsonObject {
                        put("Style", "2")
                        put("JumpType", bannerInfo.advert?.linkType)
                        put("JumpCode", bannerInfo.advert?.skipValue)
                        put("JumpName", bannerInfo.advert?.skipName)
                        put("DisplaySortNo", position + 1)
                    }
                }
                bannerInfo.advert?.let { jumpPage(it) }
            }
        }

    }

    private fun jumpPage(item: FloorAdvert) {
        // 页面跳转
        jumpNewAction(
            linkType = item.linkType,
            skipValue = item.skipValue,
            subSkipValue = item.subSkipValue,
            subSkipType = "${item.subSkipType}",
            skipName = item.skipName,
            sourceName = "商城页",
        )
    }


    /**
     * 内部数据转换（XBanner只接受SimpleBannerInfo类型实体）
     */
    private fun convertInternalData(list: MutableList<FloorAdvert>): MutableList<BannerInfo> {
        val bannerList = ArrayList<BannerInfo>()
        list.forEach { bean ->
            bannerList.add(
                BannerInfo(
                    bean,
                )
            )
        }
        return bannerList
    }

    data class BannerInfo(
        /**
         * 背景颜色图片
         */
        val advert: FloorAdvert? = null,
    ) :
        SimpleBannerInfo() {
        override fun getXBannerUrl(): String {
            return advert?.contentAdvertImg ?: ""
        }
    }
}