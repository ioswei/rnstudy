package com.sisyphe.share.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.sisyphe.framework.databinding.LibFrameworkShareDialogAdapterSingleBookDigestItemBinding
import javax.inject.Inject

/**
 * 单书书摘合集文案
 */
class SingleBookDigestAdapter @Inject constructor() : RecyclerView.Adapter<ViewHolder>() {

    var items = mutableListOf<String>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ItemViewHolder(LibFrameworkShareDialogAdapterSingleBookDigestItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        if (holder is ItemViewHolder) {
            // 书摘内容
            holder.binding.libFrameworkShareDialogAdapterSingleBookDigestItemContent.text = items[position]
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    fun addAll(datas: MutableList<String>) {
        items.clear()
        items.addAll(datas)
        notifyDataSetChanged()
    }

    class ItemViewHolder(val binding: LibFrameworkShareDialogAdapterSingleBookDigestItemBinding) : ViewHolder(binding.root)
}