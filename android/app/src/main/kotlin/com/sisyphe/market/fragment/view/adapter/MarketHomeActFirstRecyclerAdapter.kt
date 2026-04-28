package com.sisyphe.market.fragment.view.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.image.loadSrcSupportGif

import com.sisyphe.gaea.pojo.market.entity.ActConfigContent
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketHomeActFirstRecyclerItemBinding
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.utils.jumpNewAction
import com.sisyphe.toolkit.px
import dagger.hilt.android.qualifiers.ActivityContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject


/**
 * 商城首页-活动楼层（模板一：横向RecyclerView）适配器
 */
class MarketHomeActFirstRecyclerAdapter @Inject constructor(@ActivityContext private val context: Context) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private val mItems = mutableListOf<ActConfigContent>()

    private var floorName: String = ""

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return ViewHolder(
            LibMarketHomeActFirstRecyclerItemBinding.inflate(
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

            if (item.isVisibility) {
                holder.binding.root.apply {
                    visibility = View.VISIBLE
                    isEnabled = true
                }
            } else {
                holder.binding.root.apply {
                    visibility = View.INVISIBLE
                    isEnabled = false
                }
            }

            holder.binding.libMarketHomeActFirstRecyclerItemImageView.loadSrcSupportGif(
                url = item.bannerUrl,
                placeResource = R.drawable.lib_market_index_banner_pld,
                errorResource = R.drawable.lib_market_index_banner_pld
            )
            holder.binding.libMarketHomeActFirstRecyclerItemImageView.setRadius(4.px())

            holder.binding.libMarketHomeActFirstRecyclerItemImageView.setRepeatClickListener {
                if ("FIXED_TYPE" == item.linkType) {
                    //埋点处理
                    trackLambda("OnlineStorePageCampaignAreaFloorCardClick") {
                        buildJsonObject {
                            put("FloorName", floorName)
                            put("Template", "1")
                            put("Style", "1")
                            put("JumpType", item.skipValue)
                            put("JumpCode", item.skipValue)
                            put("JumpName", item.skipName)
                            put("DisplaySortNo", "${position + 1}")
                        }
                    }
                } else {
                    //埋点处理
                    trackLambda("OnlineStorePageCampaignAreaFloorCardClick") {
                        buildJsonObject {
                            put("FloorName", floorName)
                            put("Template", "1")
                            put("Style", "1")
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

    /**
     * 初始数据（会清楚列表数据，重新加入新的数据）
     */
    fun setData(beans: MutableList<ActConfigContent>, floorName: String) {
        this.floorName = floorName
        mItems.clear()
        if (beans.isNotEmpty()) {
            mItems.addAll(beans)
            val remainder = mItems.size % 3
            if (remainder > 0) {
                for (i in 0 until (3 - remainder)) {
                    mItems.add(ActConfigContent(isVisibility = false))
                }
            }
            notifyDataSetChanged()
        }
    }

    inner class ViewHolder(val binding: LibMarketHomeActFirstRecyclerItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }
}