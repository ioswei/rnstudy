package com.sisyphe.market.activity.view.adapter

import android.graphics.Color
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.market.activity.view.ProductCommonFilterBarView
import com.sisyphe.mobile.databinding.LibMarketLayoutProductCommonFilterBarSortPopwindowItemBinding

/**
 * 筛选器排序
 */
class ProductCommonFilterBarSortAdapter(
    val block: (ProductCommonFilterBarView.ProductCommonFilterBarSort) -> Unit
) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var sortBeans: MutableList<ProductCommonFilterBarView.ProductCommonFilterBarSort> =
        mutableListOf()
    private var currentSort: ProductCommonFilterBarView.ProductCommonFilterBarSort =
        ProductCommonFilterBarView.ProductCommonFilterBarSort.SORT_DEFAULT

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(
            LibMarketLayoutProductCommonFilterBarSortPopwindowItemBinding.inflate(
                LayoutInflater.from(
                    parent.context
                ), parent, false
            )
        )
    }

    override fun getItemCount(): Int = sortBeans.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (sortBeans.size <= position) {
            return
        }
        if (holder is Holder) {
            val item = sortBeans[position]
            holder.binding.libMarketLayoutProductCommonFilterBarSortPopwindowRecyclerViewItemName.apply {
                text = item.alias
                if (currentSort == item) {
                    setTextColor(Color.parseColor("#000000"))
                    setTypeface(null, Typeface.BOLD)
                } else {
                    setTextColor(Color.parseColor("#666666"))
                    setTypeface(null, Typeface.NORMAL)
                }
            }
            holder.binding.libMarketLayoutProductCommonFilterBarSortPopwindowRecyclerViewItemTick.apply {
                visibility = if (currentSort == item) {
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

    fun initSortBeans() {
        sortBeans.clear()

        sortBeans.add(ProductCommonFilterBarView.ProductCommonFilterBarSort.SORT_DEFAULT)
        sortBeans.add(ProductCommonFilterBarView.ProductCommonFilterBarSort.SORT_ORDER_ASC)
        sortBeans.add(ProductCommonFilterBarView.ProductCommonFilterBarSort.SORT_ORDER_REVERSE)
        sortBeans.add(ProductCommonFilterBarView.ProductCommonFilterBarSort.SORT_SALE_REVERSE)
    }

    /**
     * 设置当前需要选中的数据
     */
    fun setCurrentSelect(sort: ProductCommonFilterBarView.ProductCommonFilterBarSort) {
        this.currentSort = sort
        notifyDataSetChanged()
    }

    private fun dealSelect(selectItem: ProductCommonFilterBarView.ProductCommonFilterBarSort) {
        sortBeans.forEach { it.isSelect = false }
        selectItem.isSelect = true
        currentSort = selectItem
        block(selectItem)

        notifyDataSetChanged()
    }

    class Holder(val binding: LibMarketLayoutProductCommonFilterBarSortPopwindowItemBinding) :
        RecyclerView.ViewHolder(binding.root)

}