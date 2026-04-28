package com.sisyphe.market.fragment.view.adapter

import android.graphics.Color
import android.graphics.Typeface
import android.view.View
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.view.heavyTabView.HeavyTabLayoutView
import com.sisyphe.gaea.pojo.market.entity.MarketHomeCategoryFloorEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketHomeCategoryCeilingItemBinding

/**
 * 商城首页-精选分类控件-适配器
 */
class MarketHomeCategoryCeilingTableAdapter(
    val block: (Int, MarketHomeCategoryFloorEntity) -> Unit
) :
    HeavyTabLayoutView.Adapter() {
    private var mItems: MutableList<MarketHomeCategoryFloorEntity> =
        mutableListOf()

    private var isCeiling = false

    private var currentCategory: MarketHomeCategoryFloorEntity? = null


    override fun getItemCount(): Int = mItems.size
    override fun onBindViewHolder(view: View, position: Int) {
        if (position >= mItems.size) {
            return
        }
        val titleName = view.findViewById<TextView>(R.id.lib_market_home_category_ceiling_item_indicator_name)

        val item = mItems[position]
        titleName.apply {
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
        view.setOnClickListener {
            block.invoke(position, item)

            setCurrentSelect(item)
        }
    }

    override fun setViewHolder(): Int {
        return R.layout.lib_market_home_category_ceiling_item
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

    fun getData(): MutableList<MarketHomeCategoryFloorEntity> {
        return mItems
    }

    fun dealCurrentSelect(position: Int): Int {
        mItems.forEach { bean ->
            bean.isSelect = false
        }
        return position
    }

    fun dealCurrentSelect(floorId: String): Int {
        var currentPosition = -1
        mItems.forEachIndexed { index, bean ->
            bean.isSelect = false
            if (bean.id == floorId) {
                currentPosition = index
            }
        }
        return currentPosition
    }

    fun setCurrentSelect(position: Int) {
        mItems[position].isSelect = true
        notifyDataSetChanged()
    }

    /**
     * 设置当前需要选中的数据
     */
    fun setCurrentSelect(categoryBean: MarketHomeCategoryFloorEntity) {
        mItems.forEach {
            it.isSelect = it.id == categoryBean.id
        }
        this.currentCategory = categoryBean
    }

    fun setDealCeiling(ceiling: Boolean) {
        isCeiling = ceiling
    }

    fun getCeilingStatus(): Boolean {
        return isCeiling
    }


    class Holder(val binding: LibMarketHomeCategoryCeilingItemBinding) :
        RecyclerView.ViewHolder(binding.root)

}