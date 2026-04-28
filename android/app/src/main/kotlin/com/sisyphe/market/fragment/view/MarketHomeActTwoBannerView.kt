package com.sisyphe.market.fragment.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.image.loadSrcSupportGif

import com.sisyphe.framework.widget.RoundImageView
import com.sisyphe.gaea.pojo.market.entity.ActConfigContent
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketHomeActTwoBannerBinding
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.utils.jumpNewAction
import com.sisyphe.toolkit.px
import com.stx.xhb.androidx.XBanner
import com.stx.xhb.androidx.entity.SimpleBannerInfo
import com.stx.xhb.androidx.transformers.Transformer
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * 商城首页-活动楼层（模板二：banner+2张图）控件
 */
@AndroidEntryPoint
class MarketHomeActTwoBannerView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context) {
    var binding = LibMarketHomeActTwoBannerBinding.inflate(LayoutInflater.from(context), this, true)


    init {
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
        initView()
    }

    private fun initView() {
        val bannerView = binding.libMarketHomeActTwoBanner
        //设置banner页面切换动画
        bannerView.setPageTransformer(Transformer.Default)
        bannerView.viewPager?.currentItem = 0
    }

    fun setData(style: Int, beans: MutableList<ActConfigContent>) {
        binding.libMarketHomeActTwoBannerContainerImage1.visibility = View.VISIBLE
        binding.libMarketHomeActTwoBannerContainerImage2.visibility = View.VISIBLE

        //模板二-样式一（包含：item1Banners、item2Images、item3Images）
        val item1Banners = beans.filter { it.bannerType == 1 }
        val item2Images = beans.filter { it.bannerType == 2 }
        val item3Images = beans.filter { it.bannerType == 3 }
        // 模板二-样式二（包含：item1Banners、item2Images、item3Images、item3Images、item4Images）
        val item4Images = beans.filter { it.bannerType == 4 }
        // 模板二-样式三（包含：item1Banners、item2Images、item3Images、item3Images、item4Images、item5Images）
        val item5Images = beans.filter { it.bannerType == 5 }

        when (style) {
            1 -> {
                binding.libMarketHomeActTwoBannerImage10.visibility = View.GONE
                binding.libMarketHomeActTwoBannerImage20.visibility = View.GONE

                loadImage(imageView = binding.libMarketHomeActTwoBannerImage1, item = item2Images[0], style = style)
                loadImage(imageView = binding.libMarketHomeActTwoBannerImage2, item = item3Images[0], style = style)
            }

            2 -> {
                binding.libMarketHomeActTwoBannerImage10.visibility = View.GONE
                binding.libMarketHomeActTwoBannerImage20.visibility = View.VISIBLE

                loadImage(imageView = binding.libMarketHomeActTwoBannerImage1, item = item2Images[0], style = style)
                loadImage(imageView = binding.libMarketHomeActTwoBannerImage2, item = item3Images[0], style = style)
                loadImage(imageView = binding.libMarketHomeActTwoBannerImage20, item = item4Images[0], style = style)
            }

            3 -> {
                binding.libMarketHomeActTwoBannerImage10.visibility = View.VISIBLE
                binding.libMarketHomeActTwoBannerImage20.visibility = View.VISIBLE

                loadImage(imageView = binding.libMarketHomeActTwoBannerImage1, item = item2Images[0], style = style)
                loadImage(imageView = binding.libMarketHomeActTwoBannerImage10, item = item3Images[0], style = style)
                loadImage(imageView = binding.libMarketHomeActTwoBannerImage2, item = item4Images[0], style = style)
                loadImage(imageView = binding.libMarketHomeActTwoBannerImage20, item = item5Images[0], style = style)
            }

            else -> {
                binding.libMarketHomeActTwoBannerContainerImage1.visibility = View.INVISIBLE
                binding.libMarketHomeActTwoBannerContainerImage2.visibility = View.INVISIBLE
            }
        }


        //处理banner
        val bannerList = convertInternalData(item1Banners.toMutableList())
        binding.libMarketHomeActTwoBanner.apply {
            bindingBanner(bannerView = this, bannerList = bannerList)
            if (bannerList.size > 1) {
                setAutoPlayAble(true)
                setAllowUserScrollable(true)
            } else {
                setAutoPlayAble(false)
                setAllowUserScrollable(false)
            }
        }

    }

    private fun loadImage(imageView: RoundImageView, item: ActConfigContent, style: Int) {
        imageView.apply {
            loadSrcImage(
                url = item.bannerUrl,
                placeResource = R.drawable.lib_market_index_banner_pld,
                errorResource = R.drawable.lib_market_index_banner_pld
            )
            setRadius(4.px())
            setRepeatClickListener {
                click(item = item, template = "2", style = "$style")
                jumpPage(item)
            }
        }
    }

    private fun click(item: ActConfigContent, template: String, style: String) {
        //埋点处理
        if ("FIXED_TYPE" == item.linkType) {
            trackLambda("OnlineStorePageCampaignAreaFloorCardClick") {
                buildJsonObject {
                    put("Template", template)
                    put("Style", style)
                    put("JumpType", item.skipValue)
                    put("JumpCode", item.skipValue)
                    put("JumpName", item.skipName)
                    put("DisplaySortNo", "1")
                }
            }
        } else {
            trackLambda("OnlineStorePageCampaignAreaFloorCardClick") {
                buildJsonObject {
                    put("Template", template)
                    put("Style", style)
                    put("JumpType", item.linkType)
                    put("JumpCode", item.skipValue)
                    put("JumpName", item.skipName)
                    put("DisplaySortNo", "1")
                }
            }
        }
    }

    private fun jumpPage(item: ActConfigContent) {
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

    /******************************************** 以下是处理多图Banner ********************************************/

    private fun bindingBanner(bannerView: XBanner, bannerList: List<BannerInfo>) {
        bannerView.setBannerData(R.layout.lib_market_home_act_two_banner_item, bannerList)
        //加载广告图片
        bannerView.loadImage { _, _, view, position ->
            //1、此处使用的Glide加载图片，可自行替换自己项目中的图片加载框架
            //2、返回的图片路径为Object类型，你只需要强转成你传输的类型就行，切记不要胡乱强转！
            val bannerInfo = bannerList[position]
            val imageUrl = bannerInfo.xBannerUrl

            val imageView = view.findViewById<RoundImageView>(R.id.lib_market_home_act_two_banner_item_image_view)
            imageView.apply {
                loadSrcSupportGif(
                    url = imageUrl,
                    placeResource = R.drawable.lib_framework_banner_pld_rectangle,
                    errorResource = R.drawable.lib_framework_banner_pld_rectangle
                )
                setRadius(4.px())
                setRepeatClickListener {
                    if ("FIXED_TYPE" == bannerInfo.content?.linkType) {
                        //埋点处理
                        trackLambda("OnlineStorePageCampaignAreaFloorBannerCardClick") {
                            buildJsonObject {
                                put("FloorName", "")
                                put("Template", "2")
                                put("Style", "1")
                                put("JumpType", bannerInfo.content.skipValue)
                                put("JumpCode", bannerInfo.content.skipValue)
                                put("JumpName", bannerInfo.content.skipName)
                                put("DisplaySortNo", position + 1)
                            }
                        }
                    } else {
                        //埋点处理
                        trackLambda("OnlineStorePageCampaignAreaFloorBannerCardClick") {
                            buildJsonObject {
                                put("FloorName", "")
                                put("Template", "2")
                                put("Style", "1")
                                put("JumpType", bannerInfo.content?.linkType)
                                put("JumpCode", bannerInfo.content?.skipValue)
                                put("JumpName", bannerInfo.content?.skipName)
                                put("DisplaySortNo", position + 1)
                            }
                        }
                    }
                    bannerInfo.content?.let { jumpPage(it) }
                }
            }
        }

    }


    /**
     * 内部数据转换（XBanner只接受SimpleBannerInfo类型实体）
     */
    private fun convertInternalData(banners: MutableList<ActConfigContent>): MutableList<BannerInfo> {
        val bannerList = ArrayList<BannerInfo>()
        banners.forEach { bean ->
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
        val content: ActConfigContent? = null,
    ) : SimpleBannerInfo() {
        override fun getXBannerUrl(): String {
            return content?.bannerUrl ?: ""
        }
    }

}