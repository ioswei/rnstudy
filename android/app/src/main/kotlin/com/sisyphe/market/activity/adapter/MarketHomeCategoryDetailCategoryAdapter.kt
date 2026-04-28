package com.sisyphe.market.activity.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.market.entity.MarketHomeCategoryDetailCategoryEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketHomeCategoryDetailCategoryItemBinding

/**
 * 商城首页-分类详情适配器
 */
class MarketHomeCategoryDetailCategoryAdapter(
    val block: (Int, MarketHomeCategoryDetailCategoryEntity) -> Unit
) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var mItems: MutableList<MarketHomeCategoryDetailCategoryEntity> =
        mutableListOf()

    private var isCeiling = false

    private var currentCategory: MarketHomeCategoryDetailCategoryEntity? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(
            LibMarketHomeCategoryDetailCategoryItemBinding.inflate(
                LayoutInflater.from(
                    parent.context
                ), parent, false
            )
        )
    }

    override fun getItemCount(): Int = mItems.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (mItems.size <= position) {
            return
        }
        if (holder is Holder) {
            val item = mItems[position]
            holder.binding.libMarketHomeCategoryDetailCategoryItemName.apply {
                text = item.categoryContentName
                if (item.isSelect) {
                    setTextColor(Color.parseColor("#046626"))
                    setBackgroundResource(R.drawable.lib_market_shape_blue_bg_frame_radius_16)
                } else {
                    setTextColor(Color.parseColor("#333333"))
                    setBackgroundResource(R.drawable.lib_market_shape_gray_bg_radius_16)
                }
            }


            holder.itemView.setRepeatClickListener {
                mItems.forEach { it.isSelect = false }
                item.isSelect = !item.isSelect
                currentCategory = item
                block.invoke(position, item)

                notifyDataSetChanged()
            }
        }

    }

    fun setAllData(beans: MutableList<MarketHomeCategoryDetailCategoryEntity>) {
        mItems.clear()
        if (beans.size > 0) {
            mItems.addAll(beans)
            notifyDataSetChanged()
        }
    }

    /**
     * 设置当前需要选中的数据
     */
    fun setCurrentSelect(categoryBean: MarketHomeCategoryDetailCategoryEntity) {
        this.currentCategory = categoryBean
        notifyDataSetChanged()
    }

    fun setDealCeiling(ceiling: Boolean) {
        isCeiling = ceiling
        notifyDataSetChanged()
    }


    class Holder(val binding: LibMarketHomeCategoryDetailCategoryItemBinding) :
        RecyclerView.ViewHolder(binding.root)

}