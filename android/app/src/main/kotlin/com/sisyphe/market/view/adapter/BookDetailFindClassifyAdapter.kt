package com.sisyphe.market.view.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.databinding.LibMarketAdapterBookDetailFindClassifyBinding
import com.sisyphe.toolkit.roundPx

class BookDetailFindClassifyAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<GoodsEntity>()
    private var frontCategoryTree: GoodsEntity.FrontCategoryTree? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibMarketAdapterBookDetailFindClassifyBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        when (holder) {
            is MyViewHolder -> {
                if (position == 0) {
                    holder.binding.root.setPadding(10f.roundPx(), 0, 0, 0)
                } else {
                    holder.binding.root.setPadding(0, 0, 0, 0)
                }
                holder.binding.libMarketAdapterBookDetailFindClassifyCover.apply {
                    setImageUrl(
                        url = item.appImgUrl,
                        spuType = item.spuType
                    )
                }
                holder.binding.libMarketAdapterBookDetailFindClassifyName.apply {
                    text = item.spuName
                }
                holder.binding.root.setRepeatClickListener {
                    jumpGoodsDetails(
                        spuCode = item.spuCode,
                        sourceFrom = "",
                        isGift = 1 == item.openSearch
                    )
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    inner class MyViewHolder(val binding: LibMarketAdapterBookDetailFindClassifyBinding) : RecyclerView.ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: MutableList<GoodsEntity>) {
        items.apply {
            clear()
            addAll(data)
        }
        notifyDataSetChanged()
    }

    fun setFrontCategory(frontCategoryTree: GoodsEntity.FrontCategoryTree) {
        this.frontCategoryTree = frontCategoryTree
    }

}