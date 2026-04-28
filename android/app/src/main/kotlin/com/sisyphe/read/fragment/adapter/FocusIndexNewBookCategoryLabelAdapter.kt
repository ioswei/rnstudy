package com.sisyphe.read.fragment.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.mobile.databinding.LibReadAdapterNewBookCategoryLabelBinding

class FocusIndexNewBookCategoryLabelAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<GoodsLabel>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibReadAdapterNewBookCategoryLabelBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if (holder is MyViewHolder) {
            holder.binding.libReadAdapterNewBookLabelContent.apply {
                text = item.labelContent
                setBackgroundColor_(
                    if (item.labelType == 4) {
                        Color.parseColor("#D9000000")
                    } else {
                        Color.parseColor("#F4F4F4")
                    }
                )
                setTextColor_(
                    if (item.labelType == 4) {
                        Color.parseColor("#FBE5B9")
                    } else {
                        Color.parseColor("#333333")
                    }
                )
            }
        }
    }

    inner class MyViewHolder(val binding: LibReadAdapterNewBookCategoryLabelBinding) : RecyclerView.ViewHolder(binding.root)

    fun setData(data: MutableList<GoodsLabel>) {
        items.apply {
            clear()
            addAll(data)
        }
        notifyDataSetChanged()
    }

    data class GoodsLabel(
        /**
         * 标签类型
         * 1：前台类目 > 2：主题标签 > 3：奖项 > 4：出版品牌
         */
        var labelType: Int,
        var labelContent: String,
    )
}