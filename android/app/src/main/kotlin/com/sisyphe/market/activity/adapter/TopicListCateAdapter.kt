package com.sisyphe.market.activity.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.topic.TopicMainEntity
import com.sisyphe.mobile.databinding.LibMarketAdapterTopicListCateBinding

class TopicListCateAdapter(private val isBigText: Boolean) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private val items = mutableListOf<TopicMainEntity>()
    var clickBlock: ((entity: TopicMainEntity, position: Int) -> Unit)? = null

    private var selectIndex = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibMarketAdapterTopicListCateBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is MyViewHolder) {
            val item = items[position]
            val isSelect = position == selectIndex
            // 是否显示选中点
            holder.binding.libMarketItemMarketCategoryDot.visibility = if (isSelect && item.children.size <= 0) {
                View.VISIBLE
            } else {
                View.GONE
            }
            holder.binding.libMarketItemMarketCategoryView.apply {
                isSelected = isSelect
                setRepeatClickListener {
                    if (selectIndex != position) setSelectIndex(position)
                }
            }
            holder.binding.libMarketItemMarketCategoryContent.apply {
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
    fun insertData(data: MutableList<TopicMainEntity>?, index: Int = -1) {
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

    fun getSelectData(): TopicMainEntity {
        return items[selectIndex]
    }

    private class MyViewHolder(val binding: LibMarketAdapterTopicListCateBinding) : RecyclerView.ViewHolder(binding.root)
}