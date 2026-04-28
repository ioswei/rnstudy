package com.sisyphe.market.fragment.view.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.databinding.LibMarketAdapterHomeCategoryFloorGoodsBigBinding
import com.sisyphe.mobile.databinding.LibMarketAdapterHomeCategoryFloorGoodsNormalBinding
import com.sisyphe.market.fragment.view.MarketHomeCategoryFloorViewBackup

/**
 * 商城首页-精选分类-商品分类-商品
 */
class MarketHomeCategoryFloorGoodsAdapter: RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<GoodsEntity>()
    private var homeFloorBean: MarketHomeCategoryFloorViewBackup.HomeFloorBean? = null
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when(viewType) {
            ITEM_TYPE_NORMAL -> {
                NormalViewHolder(LibMarketAdapterHomeCategoryFloorGoodsNormalBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }
            else -> {
                BigViewHolder(LibMarketAdapterHomeCategoryFloorGoodsBigBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        when(holder) {
            is NormalViewHolder -> {
                holder.binding.libMarketAdapterHomeCategoryFloorGoodsNormalCover.apply {
//                    setImageUrl(
//                        url = item.appImgUrl,
//                        spuType = item.spuType,
//                    )
                }
                holder.binding.libMarketAdapterHomeCategoryFloorGoodsNormalPrice.apply {
                    text = String.format("%.2f", item.salePrice)
                }
            }
            is BigViewHolder -> {
                holder.binding.libMarketAdapterHomeCategoryFloorGoodsBigCover.apply {
//                    setImageUrl(
//                        url = item.appImgUrl,
//                        spuType = item.spuType,
//                    )
                }
                holder.binding.libMarketAdapterHomeCategoryFloorGoodsBigPrice.apply {
                    text = String.format("%.2f", item.salePrice)
                }
                holder.binding.libMarketAdapterHomeCategoryFloorGoodsBigDescribe.apply {
                    text = homeFloorBean?.categoryEntity?.categoryDescription ?: ""
                }
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        return if (position == 0) {
            ITEM_TYPE_BIG
        } else {
            ITEM_TYPE_NORMAL
        }
    }

    inner class NormalViewHolder(val binding: LibMarketAdapterHomeCategoryFloorGoodsNormalBinding): RecyclerView.ViewHolder(binding.root)
    inner class BigViewHolder(val binding: LibMarketAdapterHomeCategoryFloorGoodsBigBinding): RecyclerView.ViewHolder(binding.root)

    companion object {
        const val ITEM_TYPE_BIG = 0
        const val ITEM_TYPE_NORMAL = 1
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: MutableList<GoodsEntity>, homeFloorBean: MarketHomeCategoryFloorViewBackup.HomeFloorBean) {
        items.apply {
            clear()
            addAll(data)
        }
        this.homeFloorBean = homeFloorBean
        notifyDataSetChanged()
    }
}