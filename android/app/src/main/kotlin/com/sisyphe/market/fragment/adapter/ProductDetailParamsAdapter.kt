package com.sisyphe.market.fragment.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.databinding.LibMarketAdapterProductDetailParamsBinding

/**
 * 商品详情参数
 */
class ProductDetailParamsAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<GoodsEntity.GoodsParams>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibMarketAdapterProductDetailParamsBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if (holder is MyViewHolder) {
            holder.binding.libMarketAdapterProductDetailParamsKey.apply {
                text = item.propertyName
            }
            holder.binding.libMarketAdapterProductDetailParamsValue.apply {
                text = item.propertyValue
            }
            holder.binding.libMarketAdapterProductDetailParamsHorizontalLine.apply {
                visibility = if (position == (itemCount - 1)) {
                    View.GONE
                } else {
                    View.VISIBLE
                }
            }
        }
    }

    inner class MyViewHolder(val binding: LibMarketAdapterProductDetailParamsBinding): RecyclerView.ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: MutableList<GoodsEntity.GoodsParams>?) {
        items.apply {
            clear()
            data?.let { addAll(it) }
        }
        notifyDataSetChanged()
    }
}