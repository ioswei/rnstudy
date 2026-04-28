package com.sisyphe.market.activity.view.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.GoodsShowUtils
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.databinding.LibMarketAdapterNormalMuseumClassifyCoverBinding

class NormalMuseumClassifyCoverAdapter: RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<GoodsEntity>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibMarketAdapterNormalMuseumClassifyCoverBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if (holder is MyViewHolder) {
            holder.binding.libMarketAdapterNormalMuseumClassifyCoverContent.apply {
                setImageUrl(
                    url = GoodsShowUtils.getCoverUrl(item),
                    localDrawableRes = null,
                    spuType = item.spuType,
                    placeDrawableRes = GoodsShowUtils.getCoverDrawable(),
                    errorDrawableRes = GoodsShowUtils.getCoverDrawable()
                )
                setShowPresale(GoodsShowUtils.getPreSaleVisible(item) == View.VISIBLE)
            }
        }
    }

    inner class MyViewHolder(val binding: LibMarketAdapterNormalMuseumClassifyCoverBinding): RecyclerView.ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: MutableList<GoodsEntity>) {
        items.apply {
            clear()
            addAll(data)
        }
        notifyDataSetChanged()
    }

}