package com.sisyphe.market.fragment.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.sisyphe.framework.image.loadSrcSupportGif

import com.sisyphe.gaea.pojo.market.entity.MarketHomeHotPlanEntity
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketHomeHotPlanItemBinding
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.utils.jumpNewAction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject

/**
 * 商城首页-热门策划控件-适配器
 */
class MarketHomeHotPlanAdapter @Inject constructor() :
    RecyclerView.Adapter<ViewHolder>(), CoroutineScope by MainScope() {
    private val mItems = mutableListOf<MarketHomeHotPlanEntity>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            LibMarketHomeHotPlanItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }


    override fun getItemCount(): Int {
        return mItems.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is ViewHolder) {
            val item = mItems[position]

            holder.binding.libMarketHomeHotPlanItemImageView.loadSrcSupportGif(
                url = item.bannerUrl,
                placeResource = R.drawable.lib_market_index_banner_pld,
                errorResource = R.drawable.lib_market_index_banner_pld
            )

            holder.binding.libMarketHomeHotPlanItemImageView.setRepeatClickListener {
                if ("FIXED_TYPE" == item.linkType) {
                    trackLambda("OnlineStorePagePlanningAreaCardClick") {
                        buildJsonObject {
                            put("JumpType", item.skipValue)
                            put("JumpCode", item.skipValue)
                            put("JumpName", item.skipName)
                            put("DisplaySortNo", "${position + 1}")
                        }
                    }
                } else {
                    trackLambda("OnlineStorePagePlanningAreaCardClick") {
                        buildJsonObject {
                            put("JumpType", item.linkType)
                            put("JumpCode", item.skipValue)
                            put("JumpName", item.skipName)
                            put("DisplaySortNo", "${position + 1}")
                        }
                    }
                }
                jumpPage(item)
            }

        }
    }

    private fun jumpPage(item: MarketHomeHotPlanEntity) {
        // 页面跳转
        jumpNewAction(
            linkType = item.linkType,
            skipValue = item.skipValue,
            subSkipValue = item.subSkipValue,
            subSkipType = item.subSkipType,
            skipName = item.skipName,
            sourceName = "商城页",
        )
    }

    /**
     * 初始数据（会清楚列表数据，重新加入新的数据）
     */
    fun setData(items: MutableList<MarketHomeHotPlanEntity>) {
        mItems.clear()
        if (items != null) {
            mItems.addAll(items)
            notifyDataSetChanged()
        }
    }

    inner class ViewHolder(val binding: LibMarketHomeHotPlanItemBinding) : RecyclerView.ViewHolder(binding.root)
}