package com.sisyphe.market.fragment.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener

import com.sisyphe.gaea.pojo.market.entity.HotWord
import com.sisyphe.mobile.databinding.LibMarketHomeHotWordsItemBinding
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.utils.jumpNewAction
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * 商城首页-大家都在看（搜索热词）
 */
class MarketHomeHotWordsAdapter() :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var items = mutableListOf<HotWord?>()
    private var tableName: String? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return ViewHolder(
            LibMarketHomeHotWordsItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is ViewHolder -> {
                val item = items[position]

                holder.binding.libMarketHomeHotWordsItemTitle.text = "${item?.hotSearchWordsName}"
                holder.binding.libMarketHomeHotWordsItemIcon.apply {
                    visibility = if (item?.hasRed == true) {
                        View.VISIBLE
                    } else {
                        View.INVISIBLE
                    }
                }

                holder.binding.root.setRepeatClickListener {
                    if ("FIXED_TYPE" == item?.linkType) {
                        trackLambda("OnlineStorePageHotSearchAreaCardClick") {
                            buildJsonObject {
                                put("CurrentTab", tableName)
                                put("ButtonName", item.hotSearchWordsName)
                                put("JumpType", item.skipValue)
                                put("JumpCode", item.skipValue)
                                put("JumpName", item.skipName)
                                put("DisplaySortNo", "${position + 1}")
                            }
                        }
                    } else {
                        trackLambda("OnlineStorePageHotSearchAreaCardClick") {
                            buildJsonObject {
                                put("ButtonName", item?.linkType)
                                put("JumpType", item?.linkType)
                                put("JumpCode", item?.skipValue)
                                put("JumpName", item?.skipName)
                                put("DisplaySortNo", "${position + 1}")
                            }
                        }
                    }
                    item?.let { jumpPage(it) }
                }
            }
        }
    }

    private inner class ViewHolder(val binding: LibMarketHomeHotWordsItemBinding) :
        RecyclerView.ViewHolder(binding.root)


    fun setData(data: MutableList<HotWord>, tableName: String) {
        this.tableName = tableName
        items.apply {
            clear()
            addAll(data)
        }
        notifyDataSetChanged()
    }

    private fun jumpPage(item: HotWord) {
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

}