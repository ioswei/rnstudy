package com.sisyphe.market.fragment.view.adapter

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.gaea.pojo.market.entity.MarketHomeCategoryFloorEntity
import com.sisyphe.market.fragment.view.MarketHomeCategoryBannerView
import com.sisyphe.market.fragment.view.MarketHomeCategoryFloorView
import com.sisyphe.market.fragment.view.MarketHomeThemeBookView
import javax.inject.Inject


/**
 * 商城首页-吸顶后的楼层列表适配器
 */
class MarketHomeCeilingAdapter @Inject constructor() : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val mItems = mutableListOf<MarketHomeCategoryFloorEntity>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            ViewType.Advert.index -> {
                BannerHolder(MarketHomeCategoryBannerView(parent.context))
            }

            ViewType.StyleOne.index,
            ViewType.StyleTwo.index,
            ViewType.StyleThree.index,
            ViewType.StyleFour.index -> {
                FloorHolder(MarketHomeCategoryFloorView(parent.context))
            }

            ViewType.ThemeBook.index -> {
                ThemeBookHolder(MarketHomeThemeBookView(parent.context))
            }

            else -> {
                ViewHolder(View(parent.context))
            }
        }
    }

    override fun getItemCount(): Int {
        return mItems.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = mItems[position]
        if (holder is BannerHolder) {
            (holder.itemView as MarketHomeCategoryBannerView).setData(item.categoryFloorAdvertList)
        } else if (holder is FloorHolder) {
            (holder.itemView as MarketHomeCategoryFloorView).setData(bean = item, floorId = item.id)
            item.categoryFloorStyleConfig?.let {
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        return when (mItems[position].type) {
            ViewType.Advert.type -> {
                ViewType.Advert.index
            }

            ViewType.StyleOne.type -> {
                ViewType.StyleOne.index
            }

            ViewType.StyleTwo.type -> {
                ViewType.StyleTwo.index
            }

            ViewType.StyleThree.type -> {
                ViewType.StyleThree.index
            }

            ViewType.StyleFour.type -> {
                ViewType.StyleFour.index
            }

            ViewType.ThemeBook.type -> {
                ViewType.ThemeBook.index
            }

            else -> {
                ViewType.Default.index
            }
        }
    }

    fun getItem(position: Int): MarketHomeCategoryFloorEntity {
        return mItems[position]
    }

    fun getItemPosition(bean: MarketHomeCategoryFloorEntity): Int {
        var position = -1
        mItems.forEachIndexed { index, entity ->
            if (bean.id == entity.id) {
                position = index
            }
        }
        return position
    }

    /**
     * 初始数据（会清楚列表数据，重新加入新的数据）
     */
    fun setData(items: MutableList<MarketHomeCategoryFloorEntity>?) {
        mItems.clear()
        if(items?.isNotEmpty() == true) {
            mItems.addAll(items)
        }
        mItems.add(MarketHomeCategoryFloorEntity(type = ViewType.ThemeBook.type))

        notifyDataSetChanged()
    }

    /**
     * 营销楼层商品ViewHolder
     */
    inner class FloorHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

    /**
     * Banner ViewHolder
     */
    inner class BannerHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

    /**
     * ThemeBook ViewHolder
     */
    inner class ThemeBookHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

    //空卡片
    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

    enum class ViewType(val index: Int, val type: String, val nick: String) {
        Default(-1, "DEFAULT", "缺省值"),
        Advert(0, "ADVERT", "广告"),
        StyleOne(1, "STYLE_ONE", "样式一"),
        ThemeBook(2, "THEME_BOOK", "主题找书"),
        StyleTwo(3, "STYLE_TWO", "样式二"),
        StyleThree(4, "STYLE_THREE", "样式三"),
        StyleFour(5, "STYLE_FOUR", "样式四"),
    }
}