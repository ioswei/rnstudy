package com.sisyphe.market.activity.view.cultural

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.makeramen.roundedimageview.RoundedImageView
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.utils.ProductActivityUtil
import com.sisyphe.framework.view.FlowLayout
import com.sisyphe.framework.view.player.PlayerView
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.MediaEntity
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketActivityCulturalMuseumModelImportantBinding
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.stx.xhb.androidx.XBanner
import com.stx.xhb.androidx.entity.SimpleBannerInfo
import com.stx.xhb.androidx.transformers.ScalePageTransformer
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import java.util.Locale
import kotlin.math.abs

/**
 * 文创馆重点推荐控件
 */
@AndroidEntryPoint
class CulturalMuseumImportantView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context),
    CoroutineScope by MainScope() {

    private val binding = LibMarketActivityCulturalMuseumModelImportantBinding.inflate(
        LayoutInflater.from(context),
        this,
        true
    )

    fun refresh(block: ((isSuccess: Boolean) -> Unit)? = null) {
        requestImportant(block)
    }

    /**
     * 请求营销楼层数据
     */
    private fun requestImportant(block: ((isSuccess: Boolean) -> Unit)? = null) {
        // 重点推荐数据请求
        marketViewmodel.getCulturalMuseumImportant().observe(activity) {
            val goodsBeans = it.response?.data ?: mutableListOf()
            visibility = if (goodsBeans.size > 0) {
                convertData(goodsBeans)
                VISIBLE
            } else {
                GONE
            }
            block?.invoke(it.response != null)
        }
    }

    private fun convertData(importantBeas: MutableList<GoodsEntity>) {
        val dataList = mutableListOf<BannerItem>()
        importantBeas.forEach { bean ->
            dataList.add(BannerItem(goodsEntity = bean))
        }
        dealBanner(dataList)
    }

    private fun convertData2Cover(goodsEntity: GoodsEntity): MutableList<BannerItem2Cover> {
        val mediaBeans = mutableListOf<BannerItem2Cover>()
        goodsEntity.videos?.forEach {
            it.mediaType = 1
            mediaBeans.add(BannerItem2Cover(it))
        }
        goodsEntity.bannerImage?.forEach {
            it.mediaType = 2
            mediaBeans.add(BannerItem2Cover(it))
        }

        return mediaBeans
    }

    private fun dealBanner(dataList: MutableList<BannerItem>) {
        if (dataList.size < 3) {
            binding.libMarketActivityCulturalMuseumModelImportantBanner.setHandLoop(false)
        } else {
            binding.libMarketActivityCulturalMuseumModelImportantBanner.setHandLoop(true)
        }
        with(binding.libMarketActivityCulturalMuseumModelImportantBanner) {
            setIsClipChildrenMode(true)
            setBannerData(
                R.layout.lib_market_activity_cultural_museum_model_important_banner_item,
                dataList
            )
            loadImage { _, model, view, _ ->
                val bannerInfo = model as BannerItem
                val goodsEntity = bannerInfo.goodsEntity

                val imageView =
                    view.findViewById<XBanner>(R.id.lib_market_activity_cultural_museum_model_important_banner_cover)
                val activityFlowView =
                    view.findViewById<FlowLayout>(R.id.lib_market_activity_cultural_museum_model_important_banner_activity)
                val priceView =
                    view.findViewById<TextView>(R.id.lib_market_activity_cultural_museum_model_important_banner_price)
                val nameView =
                    view.findViewById<TextView>(R.id.lib_market_activity_cultural_museum_model_important_product_name)
                val preSaleView =
                    view.findViewById<TextView>(R.id.lib_market_activity_cultural_museum_model_important_banner_mark_pre)
                val coverImageView =
                    view.findViewById<RoundedImageView>(R.id.lib_market_activity_cultural_museum_model_important_cover)

                val coverImageUrl = if ((goodsEntity?.bannerImage?.size ?: 0) > 0) {
                    goodsEntity?.bannerImage?.get(0)?.mediaUrl
                } else {
                    ""
                }

                coverImageView.loadSrcImage(
                    url = coverImageUrl ?: "",
                    placeResource = R.mipmap.lib_framework_ic_book_default_two,
                    errorResource = R.mipmap.lib_framework_ic_book_default_two,
                    radius = 8.roundPx()
                )


                goodsEntity?.let { dealBanner2Cover(bannerView = imageView, goodsEntity = it) }

                //处理预售,预售态0非预售1部分预售2全部预售
                if ((goodsEntity?.spuAdvanceSale ?: 0) != 0) {
                    //预售
                    preSaleView.visibility = VISIBLE
                } else {
                    //非预售
                    preSaleView.visibility = GONE
                }

                /* 活动标签 */
                activityFlowView.apply {
                    goodsEntity?.goodsActivityDTOS?.let { goodsActivityDTOS ->
                        ProductActivityUtil.setProductActivities(
                            this,
                            goodsActivityDTOS
                        )
                    }
                    (layoutParams as LayoutParams).leftMargin = if ((goodsEntity?.spuAdvanceSale ?: 0) != 0) {
                        3.roundPx()
                    } else {
                        0
                    }

                }
                goodsEntity?.goodsActivityDTOS?.let { goodsActivityDTOS ->
                    ProductActivityUtil.setProductActivities(
                        activityFlowView,
                        goodsActivityDTOS
                    )
                }
                //售价
                val minSalePrice = goodsEntity?.minSalePrice ?: 0.0
                val maxSalePrice = goodsEntity?.maxSalePrice ?: 0.0
                if (minSalePrice >= maxSalePrice) {
                    priceView.apply {
                        text = String.format(Locale.CHINA, "%.2f", goodsEntity?.minSalePrice ?: 0.0)
                    }
                } else {
                    priceView.apply {
                        text = String.format(Locale.CHINA, "%.2f-%.2f", goodsEntity?.minSalePrice ?: 0.0, goodsEntity?.maxSalePrice ?: 0.0)
                    }
                }
                //商品名称
                nameView.text = goodsEntity?.appShowName

                view.setRepeatClickListener {
                    jumpGoodsDetails(
                        spuCode = goodsEntity?.spuCode ?: "",
                        sourceFrom = "重点推荐",
                        isGift = 1 == goodsEntity?.openSearch
                    )
                }
            }

            setCustomPageTransformer(CustomScalePageTransformer())
            setViewPagerMargin((-6f).roundPx())
        }

        binding.libMarketActivityCulturalMuseumModelImportantMore.setRepeatClickListener {
            ARouter.getInstance()
                .build(Router.ActivityScope.culturalMuseumImportantActivity)
                .navigation()
        }
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    private fun dealBanner2Cover(bannerView: XBanner, goodsEntity: GoodsEntity) {
        val bannerCoverBeans = convertData2Cover(goodsEntity)
        with(bannerView) {
            setBannerData(
                R.layout.lib_market_activity_cultural_museum_important_banner_item,
                bannerCoverBeans
            )
            loadImage { _, model, view, _ ->
                val bannerInfo = model as BannerItem2Cover
                val mediaEntity = bannerInfo.mediaEntity
                val imageView =
                    view.findViewById<RoundedImageView>(R.id.lib_market_activity_cultural_museum_important_banner_item)
                val imageIco =
                    view.findViewById<ImageView>(R.id.lib_market_activity_cultural_museum_important_banner_item_play_button)
                val playerView =
                    view.findViewById<PlayerView>(R.id.lib_market_activity_cultural_museum_important_banner_item_video_player)
                imageView.visibility = View.GONE
                playerView.visibility = View.GONE

                //加载封面图片
                imageView.visibility = View.VISIBLE

                val coverImageUrl = if (mediaEntity.mediaType == 1) {
                    //视频
                    imageIco.visibility = View.VISIBLE
                    if ((goodsEntity.bannerImage?.size ?: 0) > 0) {
                        goodsEntity.bannerImage?.get(0)?.mediaUrl
                    } else {
                        ""
                    }
                } else {
                    imageIco.visibility = View.GONE
                    mediaEntity.mediaUrl
                }


                imageView.loadSrcImage(
                    url = coverImageUrl ?: "",
                    placeResource = R.mipmap.lib_framework_ic_book_default_two,
                    errorResource = R.mipmap.lib_framework_ic_book_default_two,
                    radius = 8.roundPx()
                )
                view.setRepeatClickListener {
                    jumpGoodsDetails(
                        spuCode = goodsEntity.spuCode,
                        sourceFrom = "重点推荐",
                        isGift = 1 == goodsEntity.openSearch
                    )
                }

            }
        }
    }

    /**
     * xbanner相关数据模型
     */
    data class BannerItem(
        var goodsEntity: GoodsEntity?
    ) : SimpleBannerInfo() {
        override fun getXBannerUrl(): Any {
            return ""
        }
    }

    /**
     * xbanner相关数据模型
     */
    data class BannerItem2Cover(
        var mediaEntity: MediaEntity
    ) : SimpleBannerInfo() {
        override fun getXBannerUrl(): Any {
            return ""
        }
    }

    class CustomScalePageTransformer : ScalePageTransformer() {

        private val MIN_SCALE = 0.9f

        override fun handleInvisiblePage(view: View?, position: Float) {
            view?.scaleX = MIN_SCALE
            view?.scaleY = MIN_SCALE
        }

        override fun handleLeftPage(view: View?, position: Float) {
            val scale = MIN_SCALE.coerceAtLeast(1 - abs(position))
            view?.scaleX = scale
            view?.scaleY = scale
        }

        override fun handleRightPage(view: View?, position: Float) {
            val scale = MIN_SCALE.coerceAtLeast(1 - abs(position))
            view?.scaleX = scale
            view?.scaleY = scale
        }
    }
}