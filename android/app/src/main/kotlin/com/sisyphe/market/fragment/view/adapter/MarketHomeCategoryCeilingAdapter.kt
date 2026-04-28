package com.sisyphe.market.fragment.view.adapter

import android.graphics.Color
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.gaea.pojo.market.entity.MarketHomeCategoryFloorEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketHomeCategoryCeilingItemBinding

/**
 * 商城首页-精选分类控件-适配器
 */
class MarketHomeCategoryCeilingAdapter(
    val block: (Int, MarketHomeCategoryFloorEntity) -> Unit
) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var mItems: MutableList<MarketHomeCategoryFloorEntity> =
        mutableListOf()

    private var isCeiling = false

    private var currentCategory: MarketHomeCategoryFloorEntity? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LibMarketHomeCategoryCeilingItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int = mItems.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (mItems.size <= position) {
            return
        }
        if (holder is Holder) {
            val item = mItems[position]
            holder.binding.libMarketHomeCategoryCeilingItemIndicatorName.apply {
                text = item.categoryFloorStyleConfig?.name

                if (isCeiling) {
                    typeface = if (item.isSelect) {
                        Typeface.DEFAULT_BOLD
                    } else {
                        Typeface.DEFAULT
                    }
                    if (item.isSelect) {
                        setTextColor(Color.parseColor("#FFFFFF"))
                    } else {
                        setTextColor(Color.parseColor("#8FFFFFFF"))
                    }
                } else if (item.isSelect) {
                    typeface = Typeface.DEFAULT_BOLD
                    setTextColor(Color.parseColor("#046626"))
                } else {
                    typeface = Typeface.DEFAULT
                    setTextColor(Color.parseColor("#4C4C4C"))
                }

            }

            holder.binding.libMarketHomeCategoryCeilingItemIndicator.apply {
                visibility = View.VISIBLE

                if (isCeiling) {
                    if (item.isSelect) {
                        setImageResource(R.drawable.lib_market_shape_indicator_ceiling_line)
                    } else {
                        setImageResource(R.drawable.lib_market_shape_indicator_unselected_line)
                    }
                } else if (item.isSelect) {
                    setImageResource(R.drawable.lib_market_shape_indicator_selected_line)
                } else {
                    setImageResource(R.drawable.lib_market_shape_indicator_unselected_line)
                }
            }

            holder.binding.libMarketHomeCategoryCeilingItemIndicatorName.setOnClickListener {
                block.invoke(position, item)

                setCurrentSelect(item)
            }
        }

    }

    fun getItem(position: Int): MarketHomeCategoryFloorEntity {
        return mItems[position]
    }

    fun setAllData(beans: MutableList<MarketHomeCategoryFloorEntity>) {
        mItems.clear()
        if (beans.size > 0) {
            mItems.addAll(beans)
            notifyDataSetChanged()
        }
    }


    /**
     * 设置当前需要选中的数据
     */
    fun setCurrentSelect(categoryBean: MarketHomeCategoryFloorEntity) {
        mItems.forEach {
            it.isSelect = it.id == categoryBean.id
        }
        this.currentCategory = categoryBean
        notifyDataSetChanged()
    }

    fun dealCurrentSelect(position: Int) {
        mItems.forEachIndexed { index, bean ->
            bean.isSelect = position == index
        }
        notifyDataSetChanged()
    }

    fun setDealCeiling(ceiling: Boolean) {
        isCeiling = ceiling
        notifyDataSetChanged()
    }

    fun getCeilingStatus(): Boolean {
        return isCeiling
    }


    class Holder(val binding: LibMarketHomeCategoryCeilingItemBinding) :
        RecyclerView.ViewHolder(binding.root)

}