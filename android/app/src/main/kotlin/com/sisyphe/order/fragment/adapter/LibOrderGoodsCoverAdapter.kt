package com.sisyphe.order.fragment.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.OrderProductEntity
import com.sisyphe.mobile.databinding.LibOrderAdapterGoodsCoverBinding

class LibOrderGoodsCoverAdapter: RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<OrderProductEntity>()

    private var clickBlock: (()-> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibOrderAdapterGoodsCoverBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if (holder is MyViewHolder) {
            holder.binding.libOrderAdapterGoodsCoverContent.apply {
                setShowPresale(item.isPresell != 0 && item.gifts == 0)
                setImageUrl(
                    url = item.skuImageUrl,
                    spuType = item.skuType
                )
                setShowStyleOne(item.skuType)
            }
            holder.itemView.setRepeatClickListener {
                clickBlock?.invoke()
            }
        }
    }

    inner class MyViewHolder(val binding: LibOrderAdapterGoodsCoverBinding): RecyclerView.ViewHolder(binding.root)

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