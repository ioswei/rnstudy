package com.sisyphe.order.activity.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.OrderProductEntity
import com.sisyphe.mobile.databinding.LibOrderAdapterApplyAfterSaleGoodsBinding

class ApplyAfterSaleGoodsAdapter: RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<OrderProductEntity>()

    private var clickBlock: (()-> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibOrderAdapterApplyAfterSaleGoodsBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if (holder is MyViewHolder) {
            holder.binding.libOrderAdapterApplyAfterSaleGoodsPrice.text =
                String.format("%.2f", item.originalPrice.toFloat())

            holder.binding.libOrderAdapterApplyAfterSaleGoodsCover.apply {
                setImageUrl(
                    item.skuImageUrl,
                    com.sisyphe.framework.R.mipmap.lib_framework_pld_product,
                    item.skuType
                )
                setShowStyleOne(item.skuType)
            }
            holder.binding.root.setRepeatClickListener {
                clickBlock?.invoke()
            }
        }
    }

    inner class MyViewHolder(val binding: LibOrderAdapterApplyAfterSaleGoodsBinding): RecyclerView.ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: MutableList<OrderProductEntity>?) {
        items.apply {
            clear()
            data?.let { addAll(it) }
        }
        notifyDataSetChanged()
    }

    fun setClickBlock(clickBlock: (()-> Unit)) {
        this.clickBlock = clickBlock
    }
}