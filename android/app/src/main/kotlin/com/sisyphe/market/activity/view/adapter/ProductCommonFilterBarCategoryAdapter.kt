package com.sisyphe.market.activity.view.adapter

import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.workmanager.storage.MarketCategoryBean
import com.sisyphe.mobile.databinding.LibMarketLayoutProductCommonFilterBarCategoryPopwindowItemBinding

/**
 * 筛选器排序
 */
class ProductCommonFilterBarCategoryAdapter(
    val block: (MarketCategoryBean) -> Unit
) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var categoryBeans: MutableList<MarketCategoryBean> = mutableListOf()
    private var currentCategory: MarketCategoryBean? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(
            LibMarketLayoutProductCommonFilterBarCategoryPopwindowItemBinding.inflate(
                LayoutInflater.from(
                    parent.context
                ), parent, false
            )
        )
    }

    override fun getItemCount(): Int = categoryBeans.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (categoryBeans.size <= position) {
            return
        }
        if (holder is Holder) {
            val item = categoryBeans[position]
            holder.binding.libMarketLayoutProductCommonFilterBarCategoryPopwindowRecyclerViewItemName.apply {
                text = if (item.categoryName.length > 6) {
                    StringBuffer(item.categoryName).insert(6, "\n")
                } else {
                    item.categoryName
                }
                if (item.categoryCode == "-1" && item.isSelect) {
                    setTextColor(Color.parseColor("#000000"))
                    setTypeface(null, Typeface.BOLD)
                } else if (currentCategory?.categoryCode == item.categoryCode && item.isSelect) {
                    setTextColor(Color.parseColor("#000000"))
                    setTypeface(null, Typeface.BOLD)
                } else {
                    setTextColor(Color.parseColor("#666666"))
                    setTypeface(null, Typeface.NORMAL)
                }
            }
            holder.binding.libMarketLayoutProductCommonFilterBarCategoryPopwindowRecyclerViewItemTick.apply {
                visibility = if (item.categoryCode == "-1" && item.isSelect) {
                    View.VISIBLE
                } else if (currentCategory?.categoryCode == item.categoryCode && item.isSelect) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }

            holder.itemView.setRepeatClickListener {
                dealSelect(item)
            }
        }

    }

    @SuppressLint("NotifyDataSetChanged")
    fun setAllData(beans: MutableList<MarketCategoryBean>) {
        categoryBeans.clear()
        if (beans.size > 0) {
            categoryBeans.addAll(beans)
            notifyDataSetChanged()
        }
    }

    /**
     * 设置当前需要选中的数据
     */
    @SuppressLint("NotifyDataSetChanged")
    fun setCurrentSelect(categoryBean: MarketCategoryBean?) {
        this.currentCategory = categoryBean
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun dealSelect(selectItem: MarketCategoryBean) {
        categoryBeans.forEach { it.isSelect = false }
        selectItem.isSelect = true
        currentCategory = selectItem
        block(selectItem)

        notifyDataSetChanged()
    }

    class Holder(val binding: LibMarketLayoutProductCommonFilterBarCategoryPopwindowItemBinding) :
        RecyclerView.ViewHolder(binding.root)

}