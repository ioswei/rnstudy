package com.sisyphe.framework.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkAdapterSizerBinding
import com.sisyphe.gaea.entity.read.ArticleBooksCategoryInfo

class SizerAdapter(private val isBigText: Boolean) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private val items = mutableListOf<ArticleBooksCategoryInfo>()
    var clickBlock: ((entity: ArticleBooksCategoryInfo, position: Int) -> Unit)? = null

    private var selectIndex = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibFrameworkAdapterSizerBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is MyViewHolder) {
            val item = items[position]
            val isSelect = position == selectIndex
            // 是否显示选中点
            holder.binding.libFrameworkSizerDot.visibility = if (isSelect && item.childNodes.size <= 0) {
                View.VISIBLE
            } else {
                View.GONE
            }
            holder.binding.libFrameworkSizerView.apply {
                isSelected = isSelect
                setRepeatClickListener {
                    if (selectIndex != position) setSelectIndex(position)
                }
            }
            holder.binding.libFrameworkSizerContent.apply {
                text = item.categoryName
                isSelected = isSelect
                if (isBigText) textSize = 14f
                else 12f
                setRepeatClickListener {
                    if (selectIndex != position) setSelectIndex(position)
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    @SuppressLint("NotifyDataSetChanged")
    fun insertData(data: MutableList<ArticleBooksCategoryInfo>?, index: Int = -1) {
        items.clear()
        if (!data.isNullOrEmpty()) {
            items.addAll(data)
        }
        selectIndex = index
        if (selectIndex != -1)
            clickBlock?.invoke(items[selectIndex], selectIndex)
        notifyDataSetChanged()
    }

    private fun setSelectIndex(index: Int) {
        val lastIndex = selectIndex
        selectIndex = index
        clickBlock?.invoke(items[selectIndex], selectIndex)
        if (lastIndex >= 0) notifyItemChanged(lastIndex)
        if (selectIndex >= 0) notifyItemChanged(selectIndex)
    }

    fun getSelectData(): ArticleBooksCategoryInfo {
        return items[selectIndex]
    }

    private class MyViewHolder(val binding: LibFrameworkAdapterSizerBinding) : RecyclerView.ViewHolder(binding.root)
}