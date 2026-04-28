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
import com.sisyphe.framework.image.loadSrcSupportGif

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
 * 商城首页-活动楼层（模板三：横向2张图等分）控件
 */
@AndroidEntryPoint
class MarketHomeActThreeTwoImageView @JvmOverloads constructor(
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

    fun setData(beans: MutableList<ActConfigContent>) {
        val item1Images = beans.filter { it.bannerType == 1 }
        val item2Images = beans.filter { it.bannerType == 2 }

        //处理图片1
        if (item1Images.isNotEmpty()) {
            val item = item1Images[0]

            binding.libMarketHomeActThreeTwoImage1.visibility = View.VISIBLE

            binding.libMarketHomeActThreeTwoImage1.loadSrcSupportGif(
                url = item.bannerUrl,
                placeResource = R.drawable.lib_market_index_banner_pld,
                errorResource = R.drawable.lib_market_index_banner_pld,
            )

            binding.libMarketHomeActThreeTwoImage1.setRadius(4.px())

            binding.libMarketHomeActThreeTwoImage1.setRepeatClickListener {
                clickStatistics(item = item, position = "1")
                jumpPage(item)
            }
        } else {
            binding.libMarketHomeActThreeTwoImage1.visibility = View.INVISIBLE
        }
        //处理图片2
        if (item2Images.isNotEmpty()) {
            val item = item2Images[0]

            binding.libMarketHomeActThreeTwoImage2.visibility = View.VISIBLE

            binding.libMarketHomeActThreeTwoImage2.loadSrcSupportGif(
                url = item.bannerUrl,
                placeResource = R.drawable.lib_market_index_banner_pld,
                errorResource = R.drawable.lib_market_index_banner_pld,
            )

            binding.libMarketHomeActThreeTwoImage2.setRadius(4.px())

            binding.libMarketHomeActThreeTwoImage2.setRepeatClickListener {
                clickStatistics(item = item, position = "2")
                jumpPage(item)
            }
        } else {
            binding.libMarketHomeActThreeTwoImage2.visibility = View.INVISIBLE
        }
    }

    /**
     * 点击统计
     */
    private fun clickStatistics(item: ActConfigContent, position: String) {
        if ("FIXED_TYPE" == item.linkType) {
            //埋点处理
            trackLambda("OnlineStorePageCampaignAreaFloorCardClick") {
                buildJsonObject {
                    put("Template", "3")
                    put("Style", "1")
                    put("JumpType", item.skipValue)
                    put("JumpCode", item.skipValue)
                    put("JumpName", item.skipName)
                    put("DisplaySortNo", position)
                }
            }
        } else {
            //埋点处理
            trackLambda("OnlineStorePageCampaignAreaFloorCardClick") {
                buildJsonObject {
                    put("Template", "3")
                    put("Style", "1")
                    put("JumpType", item.linkType)
                    put("JumpCode", item.skipValue)
                    put("JumpName", item.skipName)
                    put("DisplaySortNo", position)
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