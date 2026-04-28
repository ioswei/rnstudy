package com.sisyphe.market.view

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.utils.widget.ImageFilterView
import androidx.constraintlayout.widget.ConstraintLayout
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.framework.view.FlowLayout
import com.sisyphe.gaea.pojo.market.entity.MarketHomeCommonEntity
import com.sisyphe.gaea.pojo.market.entity.MarketHomeConvertEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketIndexAdapterItemSearchBinding
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.AndroidEntryPoint

/**
 * 商城首页-大家都在搜控件
 */
@AndroidEntryPoint
class MarketIndexSearchHotView(context: Context) : ConstraintLayout(context) {
    private val searchHotEntitys = mutableListOf<MarketHomeCommonEntity?>()


    var binding: LibMarketIndexAdapterItemSearchBinding? = null

    init {
        binding = LibMarketIndexAdapterItemSearchBinding.inflate(LayoutInflater.from(context), this, true)
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
    }


    fun updateSearchHot(searchHotEntity: MarketHomeConvertEntity) {
        if (searchHotEntity.isDiv == true) {
            binding?.libMarketIndexAdapterItemSearchDiv?.visibility = VISIBLE
        } else {
            binding?.libMarketIndexAdapterItemSearchDiv?.visibility = GONE
        }
        searchHotEntitys.clear()
        searchHotEntitys.addAll(searchHotEntity.searchHots ?: mutableListOf())
        binding?.libMarketIndexAdapterItemSearchFlow?.apply {
            setMaxLinesCount(4)
            setHorizontalSpacing(4f.roundPx())
            setVerticalSpacing(4f.roundPx())
            setAdapter(searchHotEntitys,
                R.layout.lib_market_index_hot_view_tag_list_style,
                object : FlowLayout.ItemView<MarketHomeCommonEntity?>() {
                    override fun getCover(
                        item: MarketHomeCommonEntity?,
                        holder: FlowLayout.ViewHolder?,
                        inflate: View?,
                        position: Int
                    ) {
                        holder?.setText(R.id.lib_market_index_hot_view_tag_content, item?.hotWordsName ?: "")
                        if ((item?.isRed ?: 1) == 1) {
                            holder?.getView<ImageFilterView>(R.id.lib_market_index_hot_view_tag_hot_view)?.visibility = View.VISIBLE
                        } else {
                            holder?.getView<ImageFilterView>(R.id.lib_market_index_hot_view_tag_hot_view)?.visibility = View.GONE
                        }
                        holder?.getView<ConstraintLayout>(R.id.lib_market_index_hot_view_container)?.setRepeatClickListener {
                            item?.let {
                                jumpPage(it)
                            }
                        }
                    }
                })

            if (searchHotEntity.isDiv != true) {
                setPadding(0, 0, 0, 20.roundPx())
            } else {
                setPadding(0, 0, 0, 0)
            }
        }
    }

    private fun jumpPage(item: MarketHomeCommonEntity) {
        // 大家都在搜热词页面跳转
        //跳转类型 1应用内商品详情 2应用内书单详情 3应用内商品组 4应用内分类 5外部链接 6角落好书 7精品畅销
        jumpNewAction(
            linkType = item.linkType,
            skipValue = item.skipValue,
            subSkipValue = item.subSkipValue,
            subSkipType = item.subSkipType,
            skipName = item.skipName,
            sourceName = "商城页",
        )
    }
}