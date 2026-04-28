package com.sisyphe.market.fragment.view.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketAdapterHomeCategoryFloorAdBinding
import com.sisyphe.mobile.databinding.LibMarketAdapterHomeCategoryFloorGoodsBinding
import com.sisyphe.market.fragment.view.MarketHomeCategoryFloorViewBackup

/**
 * 商城首页-精选分类-商品分类
 */
class MarketHomeCategoryFloorAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<MarketHomeCategoryFloorViewBackup.HomeFloorBean>()
    private var mRecyclerView: RecyclerView? = null

    override fun getItemViewType(position: Int): Int {
        return if (items.getOrNull(position)?.data is MarketHomeCategoryFloorViewBackup.HomeFloorBean.AdBean) {
            ITEM_TYPE_AD
        } else {
            ITEM_TYPE_GOODS
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        mRecyclerView = (parent as RecyclerView)
        return when (viewType) {
            ITEM_TYPE_AD -> {
                AdViewHolder(LibMarketAdapterHomeCategoryFloorAdBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            else -> {
                GoodsViewHolder(LibMarketAdapterHomeCategoryFloorGoodsBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        when (holder) {
            is AdViewHolder -> {
                val adBean = item.data as MarketHomeCategoryFloorViewBackup.HomeFloorBean.AdBean
                holder.binding.libMarketAdapterHomeCategoryFloorAdTitle.apply {
                    text = item.categoryEntity?.categoryName ?: ""
                }
                holder.binding.libMarketAdapterHomeCategoryFloorAdContent.apply {
                    this.loadSrcImage(
                        url = adBean.url,
                        placeResource = R.drawable.lib_market_index_banner_pld,
                        errorResource = R.drawable.lib_market_index_banner_pld,
                    )
                }
            }

            is GoodsViewHolder -> {
                holder.binding.libMarketAdapterHomeCategoryFloorGoodsTitle.apply {
                    text = item.categoryEntity?.categoryName ?: ""
                }
                val mAdapter = MarketHomeCategoryFloorGoodsAdapter()
                holder.binding.libMarketAdapterHomeCategoryFloorGoodsContent.apply {
                    layoutManager = GridLayoutManager(context, 2, RecyclerView.HORIZONTAL, false).apply {
                        spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                            override fun getSpanSize(position: Int): Int {
                                return if (position == 0) {
                                    2
                                } else {
                                    1
                                }
                            }
                        }
                    }
                    adapter = mAdapter
                }
                mAdapter.setData(item.data as MutableList<GoodsEntity>, item)
                // 由于item复用问题，这里处理显示时内容的位置
                if (mAdapter.itemCount > 0) {
                    mRecyclerView?.layoutManager?.let {
                        val lastPosition = (it as LinearLayoutManager).findFirstVisibleItemPosition()
                        if (position > lastPosition) {
                            // 当前显示控件的右边
                            holder.binding.libMarketAdapterHomeCategoryFloorGoodsContent.scrollToPosition(0)
                        } else if (position < lastPosition) {
                            // 当前显示控件的左边
                            holder.binding.libMarketAdapterHomeCategoryFloorGoodsContent.scrollToPosition(mAdapter.itemCount - 1)
                        }
                    }
                }
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, @SuppressLint("RecyclerView") position: Int, payloads: MutableList<Any>) {
        if (payloads.isEmpty()) {
            super.onBindViewHolder(holder, position, payloads)
        } else {
            when (holder) {
                is GoodsViewHolder -> {
                    holder.binding.libMarketAdapterHomeCategoryFloorGoodsContent.isScroll = payloads.getOrNull(0).toString() == "mask-hide"
                }
            }
        }

    }

    override fun getItemCount(): Int {
        return items.size
    }

    inner class AdViewHolder(val binding: LibMarketAdapterHomeCategoryFloorAdBinding) : RecyclerView.ViewHolder(binding.root)
    inner class GoodsViewHolder(val binding: LibMarketAdapterHomeCategoryFloorGoodsBinding) : RecyclerView.ViewHolder(binding.root)

    companion object {
        const val ITEM_TYPE_GOODS = 0
        const val ITEM_TYPE_AD = 1
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: MutableList<MarketHomeCategoryFloorViewBackup.HomeFloorBean>) {
        items.apply {
            clear()
            addAll(data)
        }
        notifyDataSetChanged()
    }
}