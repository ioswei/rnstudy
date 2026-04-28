package com.sisyphe.market.activity.view.cultural

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.makeramen.roundedimageview.RoundedImageView
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.pojo.request.BrandDetailFilterType
import com.sisyphe.gaea.pojo.request.CulturalMuseumBrandProdcutListRequest
import com.sisyphe.gaea.pojo.response.CulturalMuseumAdResponse
import com.sisyphe.gaea.pojo.response.CulturalMuseumBannerResponse
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.market.util.RotateFlipTransformer
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketActivityCulturalMuseumModelBannerAdvBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.stx.xhb.androidx.entity.SimpleBannerInfo
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 文创馆banner模块控件
 */
@AndroidEntryPoint
class CulturalMuseumBannerAdvView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context),
    CoroutineScope by MainScope() {

    private val binding = LibMarketActivityCulturalMuseumModelBannerAdvBinding.inflate(
        LayoutInflater.from(context),
        this,
        true
    )

    fun refresh(block: ((isSuccess: Boolean) -> Unit)? = null) {
        //用于判断是否请求完成
        var resultCount = 0
        requestAd {
            ++resultCount
            if (resultCount == 3) {
                block?.invoke(true)
            }
        }
        requestBanner {
            ++resultCount
            if (resultCount == 3) {
                block?.invoke(true)
            }
        }
        requestBrand2Sync {
            ++resultCount
            if (resultCount == 3) {
                block?.invoke(true)
            }
        }
    }

    /**
     * Banner和广告数据
     */
    private fun requestBanner(block: ((isSuccess: Boolean) -> Unit)? = null) {
        //用于判断是否请求完成
        var resultCount = 0
        marketViewmodel.getCulturalMuseumBanner("A").observe(activity) {
            if ((it.response != null) && (it.response?.data?.size ?: 0) > 0) {
                dealNormalBanner(bannerData2Convert(it.response?.data ?: mutableListOf()))
            } else {
                //数据为空处理
            }
            ++resultCount
            if (resultCount == 2) {
                block?.invoke(true)
            }
        }
        marketViewmodel.getCulturalMuseumBanner("B").observe(activity) {
            if ((it.response != null) && (it.response?.data?.size ?: 0) > 0) {
                dealCubeBanner(bannerData2Convert(it.response?.data ?: mutableListOf()))
            } else {
                //数据为空处理
            }
            ++resultCount
            if (resultCount == 2) {
                block?.invoke(true)
            }
        }
    }

    /**
     * 文创畅销榜
     */
    private fun requestBrand2Sync(block: ((isSuccess: Boolean) -> Unit)? = null) {
        val coverSync = async {
            with(marketViewmodel.getCulturalMuseumBrandCoverInfoWithoutSchedule()) {
                when (response) {
                    null -> {
                        null
                    }

                    else -> {
                        response?.data
                    }
                }
            }
        }

        val productSync = async {
            with(
                marketViewmodel.doCulturalMuseumBrandProductListWithoutSchedule(
                    CulturalMuseumBrandProdcutListRequest(pageSize = 3)
                )
            ) {
                when {
                    response == null -> {
                        null
                    }

                    response?.data?.records == null -> {
                        null
                    }

                    else -> {
                        response?.data?.records
                    }
                }
            }
        }
        launch {
            val coverEntity = coverSync.await()
            val productEntity = productSync.await()
            withContext(Dispatchers.Main) {
                //处理同步
                dealSellWellBrand(
                    imgUrl = coverEntity?.imgUrl,
                    goodsBeans = productEntity
                )

                block?.invoke(true)
            }
        }
    }

    /***
     * 请求广告数据
     */
    private fun requestAd(block: ((isSuccess: Boolean) -> Unit)? = null) {
        marketViewmodel.getCulturalMuseumAd().observe(activity) {
            if ((it.response != null) && (it.response?.data?.size ?: 0) > 0) {
                dealAdv(it.response?.data ?: mutableListOf())
            } else {
                //数据为空处理
                binding.libMarketActivityCulturalMuseumModelBannerAdvAdvContainer.visibility = GONE
            }
            block?.invoke(it.response != null)
        }
    }

    /**
     * 转换banner数据
     */
    private fun bannerData2Convert(responseBeans: MutableList<CulturalMuseumBannerResponse.BannerEntity>): MutableList<BannerItem> {
        val bannerBeans = mutableListOf<BannerItem>()
        responseBeans.forEach {
            bannerBeans.add(BannerItem(it))
        }
        return bannerBeans
    }

    /**
     * 默认动画（第一个banner模块，取后端整图展示）
     */
    private fun dealNormalBanner(dataList: MutableList<BannerItem>) {
        with(binding.libMarketActivityCulturalMuseumModelBannerAdvNormalBanner) {
            setBannerData(
                R.layout.lib_market_activity_cultural_museum_model_banner_adv_banner_normal_item,
                dataList
            )
            loadImage { _, model, view, _ ->
                val bannerInfo = (model as BannerItem).bannerBean

                val imageView =
                    view.findViewById<RoundedImageView>(R.id.lib_market_activity_cultural_museum_model_banner_adv_banner_normal_item)

                imageView.loadSrcImage(
                    url = bannerInfo.imgUrl,
                    placeResource = R.drawable.lib_framework_card_pld,
                    errorResource = R.drawable.lib_framework_card_pld,
                    radius = 8.roundPx()
                )

                imageView.setRepeatClickListener {
                    jumpNewAction(
                        linkType = bannerInfo.linkType,
                        skipValue = bannerInfo.skipValue,
                        subSkipValue = bannerInfo.subSkipValue,
                        subSkipType = bannerInfo.subSkipType,
                        skipName = bannerInfo.skipName,
                        sourceName = "文创馆Banner,A区"
                    )
                }

            }
        }
    }

    /**
     * 绕Y轴翻转动画（第二个banner模块，取后端整图展示）
     */
    private fun dealCubeBanner(dataList: MutableList<BannerItem>) {
        with(binding.libMarketActivityCulturalMuseumModelBannerAdvRollBanner) {
            setBannerData(
                R.layout.lib_market_activity_cultural_museum_model_banner_adv_banner_roll_item,
                dataList
            )
            loadImage { _, model, view, _ ->
                val bannerInfo = (model as BannerItem).bannerBean

                val imageView =
                    view.findViewById<RoundedImageView>(R.id.lib_market_activity_cultural_museum_model_banner_adv_banner_roll_item)

                imageView.loadSrcImage(
                    url = bannerInfo.imgUrl,
                    placeResource = R.drawable.lib_framework_card_pld,
                    errorResource = R.drawable.lib_framework_card_pld,
                    radius = 8.roundPx()
                )

                imageView.setRepeatClickListener {
                    jumpNewAction(
                        linkType = bannerInfo.linkType,
                        skipValue = bannerInfo.skipValue,
                        subSkipValue = bannerInfo.subSkipValue,
                        subSkipType = bannerInfo.subSkipType,
                        skipName = bannerInfo.skipName,
                        sourceName = "文创馆Banner,B区"
                    )
                }

            }
            if (dataList.size > 1) {
                setHandLoop(true)
                setAutoPlayAble(true)
            } else {
                setHandLoop(false)
                setAutoPlayAble(false)
            }
        }

        binding.libMarketActivityCulturalMuseumModelBannerAdvRollBanner.setCustomPageTransformer(RotateFlipTransformer(true))
    }

    /**
     * 文创畅销榜数据显示处理
     */
    private fun dealSellWellBrand(imgUrl: String?, goodsBeans: MutableList<GoodsEntity>?) {
        val filterList = if ((goodsBeans?.size ?: 0) >= 3) {
            goodsBeans?.subList(0, 3)
        } else {
            goodsBeans
        }

        binding.libMarketActivityCulturalMuseumModelBannerAdvBrandBgImage.loadSrcImage(
            url = imgUrl ?: ""
        )

        filterList?.forEachIndexed { index, bean ->
            val coverImageView = when (index) {
                0 -> {
                    binding.libMarketActivityCulturalMuseumModelBannerAdvBrandCoverImage1.visibility =
                        VISIBLE
                    binding.libMarketActivityCulturalMuseumModelBannerAdvBrandCoverImage1
                }

                1 -> {
                    binding.libMarketActivityCulturalMuseumModelBannerAdvBrandCoverImage2.visibility =
                        VISIBLE
                    binding.libMarketActivityCulturalMuseumModelBannerAdvBrandCoverImage2
                }

                2 -> {
                    binding.libMarketActivityCulturalMuseumModelBannerAdvBrandCoverImage3.visibility =
                        VISIBLE
                    binding.libMarketActivityCulturalMuseumModelBannerAdvBrandCoverImage3
                }

                else -> {
                    null
                }
            }

            coverImageView?.loadSrcImage(
                url = bean.appImgUrl,
                placeResource = R.mipmap.lib_framework_new_book_pld,
                errorResource = R.mipmap.lib_framework_new_book_pld
            )
        }

        binding.libMarketActivityCulturalMuseumModelBannerAdvBrandRectangle.setRepeatClickListener {
            ARouter.getInstance()
                .build(Router.ActivityScope.culturalMuseumBrandDetailActivity)
                .withSerializable(CommonConstant.BundleKey.CATEGORY_CURRENT_FILTER, BrandDetailFilterType.DAY)
                .navigation()
        }
    }

    /**
     * 广告模块数据显示处理
     */
    private fun dealAdv(dataList: MutableList<CulturalMuseumAdResponse.BannerAdEntity>) {
        binding.libMarketActivityCulturalMuseumModelBannerAdvAdvContainer.visibility = VISIBLE
        val filterList = if (dataList.size >= 4) {
            dataList.subList(0, 4)
        } else {
            dataList
        }

        filterList.forEachIndexed { index, itemBean ->
            val coverImageView = when (index) {
                0 -> {
                    binding.libMarketActivityCulturalMuseumModelBannerAdvAdvCover1.visibility =
                        VISIBLE
                    binding.libMarketActivityCulturalMuseumModelBannerAdvAdvCover1
                }

                1 -> {
                    binding.libMarketActivityCulturalMuseumModelBannerAdvAdvCover2.visibility =
                        VISIBLE
                    binding.libMarketActivityCulturalMuseumModelBannerAdvAdvCover2
                }

                2 -> {
                    binding.libMarketActivityCulturalMuseumModelBannerAdvAdvCover3.visibility =
                        VISIBLE
                    binding.libMarketActivityCulturalMuseumModelBannerAdvAdvCover3
                }

                3 -> {
                    binding.libMarketActivityCulturalMuseumModelBannerAdvAdvCover4.visibility =
                        VISIBLE
                    binding.libMarketActivityCulturalMuseumModelBannerAdvAdvCover4
                }

                else -> {
                    binding.libMarketActivityCulturalMuseumModelBannerAdvAdvContainer.visibility =
                        GONE
                    null
                }
            }

            coverImageView?.loadSrcImage(
                url = itemBean.imageUrl,
                placeResource = R.mipmap.lib_framework_card_pld,
                errorResource = R.mipmap.lib_framework_card_pld
            )

            coverImageView?.setRepeatClickListener {
                jumpNewAction(
                    linkType = itemBean.linkType,
                    skipValue = itemBean.skipValue,
                    subSkipValue = itemBean.subSkipValue,
                    subSkipType = itemBean.subSkipType,
                    skipName = itemBean.skipName,
                    sourceName = "广告区"
                )
            }
        }
    }


    /**
     * xbanner相关数据模型
     */
    data class BannerItem(
        /**
         * banner实体
         */
        var bannerBean: CulturalMuseumBannerResponse.BannerEntity,
    ) : SimpleBannerInfo() {
        override fun getXBannerUrl(): Any {
            return ""
        }
    }

}