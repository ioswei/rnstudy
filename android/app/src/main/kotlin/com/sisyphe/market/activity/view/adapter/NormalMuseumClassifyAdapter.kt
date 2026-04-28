package com.sisyphe.market.activity.view.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.gaea.entity.GoodsCategoryEntity
import com.sisyphe.mobile.databinding.LibMarketAdapterNormalMuseumClassifyBinding

class NormalMuseumClassifyAdapter: RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<GoodsCategoryEntity>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibMarketAdapterNormalMuseumClassifyBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if (holder is MyViewHolder) {
            holder.binding.libMarketAdapterNormalMuseumClassifyTitle.apply {
                text = item.categoryName
            }
            holder.binding.libMarketAdapterNormalMuseumClassifyGoods.bindData(item.goodsList)
        }
    }

    inner class MyViewHolder(val binding: LibMarketAdapterNormalMuseumClassifyBinding): RecyclerView.ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: MutableList<GoodsCategoryEntity>) {
        items.apply {
            clear()
            addAll(data)
        }
        notifyDataSetChanged()
    }

}