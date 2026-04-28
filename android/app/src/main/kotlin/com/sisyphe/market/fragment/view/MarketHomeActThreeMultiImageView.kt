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

import com.sisyphe.framework.widget.RoundImageView
import com.sisyphe.gaea.pojo.market.entity.ActConfigContent
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketHomeActThreeTwoImageBinding
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.utils.jumpNewAction
import com.sisyphe.toolkit.px
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * 商城首页-活动楼层（模板三：横向2-4张图等分）控件
 */
@AndroidEntryPoint
class MarketHomeActThreeMultiImageView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs),
    ViewModelAccessor by ViewModelInjector(context) {

    var binding =
        LibMarketHomeActThreeTwoImageBinding.inflate(LayoutInflater.from(context), this, true)


    init {
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)

        initView()
    }

    private fun initView() {

    }

    fun setData(style: Int, beans: MutableList<ActConfigContent>) {
        binding.libMarketHomeActThreeTwoImage1.visibility = View.INVISIBLE
        binding.libMarketHomeActThreeTwoImage2.visibility = View.INVISIBLE
        binding.libMarketHomeActThreeTwoImage3.visibility = View.GONE
        binding.libMarketHomeActThreeTwoImage4.visibility = View.GONE

        val item1Images = beans.filter { it.bannerType == 1 }
        val item2Images = beans.filter { it.bannerType == 2 }
        val item3Images = beans.filter { it.bannerType == 3 }
        val item4Images = beans.filter { it.bannerType == 4 }

        when (style) {
            1 -> {
                //模板三-样式一（2张图片）
                binding.libMarketHomeActThreeTwoImage1.visibility = View.VISIBLE
                binding.libMarketHomeActThreeTwoImage2.visibility = View.VISIBLE
                loadImage(
                    imageView = binding.libMarketHomeActThreeTwoImage1,
                    item = item1Images[0],
                    style = "$style"
                )
                loadImage(
                    imageView = binding.libMarketHomeActThreeTwoImage2,
                    item = item2Images[0],
                    style = "$style"
                )
            }

            2 -> {
                //模板三-样式二（3张图片）
                binding.libMarketHomeActThreeTwoImage1.visibility = View.VISIBLE
                binding.libMarketHomeActThreeTwoImage2.visibility = View.VISIBLE
                binding.libMarketHomeActThreeTwoImage3.visibility = View.VISIBLE
                loadImage(
                    imageView = binding.libMarketHomeActThreeTwoImage1,
                    item = item1Images[0],
                    style = "$style"
                )
                loadImage(
                    imageView = binding.libMarketHomeActThreeTwoImage2,
                    item = item2Images[0],
                    style = "$style"
                )
                loadImage(
                    imageView = binding.libMarketHomeActThreeTwoImage3,
                    item = item3Images[0],
                    style = "$style"
                )
            }

            3 -> {
                //模板三-样式三（4张图片）
                binding.libMarketHomeActThreeTwoImage1.visibility = View.VISIBLE
                binding.libMarketHomeActThreeTwoImage2.visibility = View.VISIBLE
                binding.libMarketHomeActThreeTwoImage3.visibility = View.VISIBLE
                binding.libMarketHomeActThreeTwoImage4.visibility = View.VISIBLE
                loadImage(
                    imageView = binding.libMarketHomeActThreeTwoImage1,
                    item = item1Images[0],
                    style = "$style"
                )
                loadImage(
                    imageView = binding.libMarketHomeActThreeTwoImage2,
                    item = item2Images[0],
                    style = "$style"
                )
                loadImage(
                    imageView = binding.libMarketHomeActThreeTwoImage3,
                    item = item3Images[0],
                    style = "$style"
                )
                loadImage(
                    imageView = binding.libMarketHomeActThreeTwoImage4,
                    item = item4Images[0],
                    style = "$style"
                )
            }

            else -> {
                binding.libMarketHomeActThreeTwoImage1.visibility = View.INVISIBLE
                binding.libMarketHomeActThreeTwoImage2.visibility = View.INVISIBLE
            }
        }
    }

    private fun loadImage(imageView: RoundImageView, item: ActConfigContent, style: String) {
        imageView.apply {
            loadSrcImage(
                url = item.bannerUrl,
                placeResource = R.drawable.lib_market_index_banner_pld,
                errorResource = R.drawable.lib_market_index_banner_pld
            )
            setRadius(4.px())
        }

        imageView.setRepeatClickListener {
            track(item = item, template = "3", style = "$style")
            jumpPage(item)
        }
    }

    private fun track(item: ActConfigContent, template: String, style: String) {
        //埋点处理
        if ("FIXED_TYPE" == item.linkType) {
            //埋点处理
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
            //埋点处理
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

}