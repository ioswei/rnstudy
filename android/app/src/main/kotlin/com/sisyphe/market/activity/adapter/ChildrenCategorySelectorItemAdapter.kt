package com.sisyphe.market.activity.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.childrens.ThemeCategory2ChildrenCategoryEntity
import com.sisyphe.gaea.entity.childrens.ThemeSubTag2ChildrenCategoryEntity
import com.sisyphe.mobile.databinding.LibMarketAdapterChildrenCategorySelectorItemBinding

/**
 * 少儿馆分类-商品列表分类筛选
 */
class ChildrenCategorySelectorItemAdapter(private val isBigText: Boolean, private val isTopCategory: Boolean) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private val items = mutableListOf<Any>()
    var clickBlock: ((entity: Any, position: Int, subCategoryIndex: Int) -> Unit)? = null

    //上一次选中item下班
    private var currentSelectedIndex: Int = -1

    //上一级下标
    private var subCategoryIndex: Int = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(
            LibMarketAdapterChildrenCategorySelectorItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        @SuppressLint("RecyclerView") position: Int
    ) {
        if (holder is MyViewHolder) {
            val item = items[position]
            var name = ""
            var selected = false
            if (item is ThemeCategory2ChildrenCategoryEntity) {
                name = item.categoryName
                selected = item.isSelect
            } else if (item is ThemeSubTag2ChildrenCategoryEntity) {
                name = item.tagName
                selected = item.isSelect
            }
            if (selected) {
                currentSelectedIndex = position
            }
            // 是否显示选中点
            holder.binding.libMarketAdapterChildrenCategorySelectorItemDot.visibility =
                if (((!isTopCategory && item is ThemeCategory2ChildrenCategoryEntity && item.tags.size == 0) || (item is ThemeSubTag2ChildrenCategoryEntity)) && selected) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
            holder.binding.libMarketAdapterChildrenCategorySelectorItemView.apply {
                isSelected = selected
                setRepeatClickListener {
                    dealSelectItem(position)
                }
            }
            holder.binding.libMarketAdapterChildrenCategorySelectorItemContent.apply {
                text = name
                isSelected = selected
                if (isBigText) textSize = 14f
                else 12f
                setRepeatClickListener {
                    dealSelectItem(position)
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    fun insertData2Category(data: MutableList<ThemeCategory2ChildrenCategoryEntity>) {
        items.clear()
        if (!data.isNullOrEmpty()) {
            items.addAll(data)
        }
        notifyDataSetChanged()
    }

    fun insertData2Tag(data: MutableList<ThemeSubTag2ChildrenCategoryEntity>, subCategoryIndex: Int) {
        items.clear()
        if (!data.isNullOrEmpty()) {
            items.addAll(data)
        }
        this.subCategoryIndex = subCategoryIndex
        notifyDataSetChanged()
    }

    private fun dealSelectItem(position: Int) {
        //取消老的选中状态
        if (items.size > currentSelectedIndex && currentSelectedIndex >= 0) {
            val oldItem = items[currentSelectedIndex]
            if (oldItem is ThemeCategory2ChildrenCategoryEntity) {
                oldItem.isSelect = false
            } else if (oldItem is ThemeSubTag2ChildrenCategoryEntity) {
                oldItem.isSelect = false
            }
        }
        //添加新的选中状态
        if (items.size > position) {
            val newItem = items[position]
            if (newItem is ThemeCategory2ChildrenCategoryEntity) {
                newItem.isSelect = true
            } else if (newItem is ThemeSubTag2ChildrenCategoryEntity) {
                newItem.isSelect = true
            }
        }

        clickBlock?.invoke(items[position], position, subCategoryIndex)
        if (currentSelectedIndex < items.size && currentSelectedIndex >= 0) notifyItemChanged(currentSelectedIndex)
        if (position < items.size) notifyItemChanged(position)
    }

    /**
     * 重置指定位置以外所有标签的选中状态
     */
    fun resetAppointSubCategorySelected(index: Int) {
        items.forEachIndexed { _index, any ->
            if (index != _index) {
                if (any is ThemeCategory2ChildrenCategoryEntity) {
                    any.tags.forEach {
                        it.isSelect = false
                    }
                }
            }
        }
    }

    fun getShowPageTitleName(): String {
        items.forEach {
            if (it is ThemeCategory2ChildrenCategoryEntity && it.isSelect) {

                return it.categoryName
            }
        }
        return ""
    }

    private class MyViewHolder(val binding: LibMarketAdapterChildrenCategorySelectorItemBinding) :
        RecyclerView.ViewHolder(binding.root)
}