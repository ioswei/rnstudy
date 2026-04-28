package com.sisyphe.market.fragment.view.adapter

import android.content.Context
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.gaea.pojo.market.entity.MarketHomeActConfigFloorEntity
import com.sisyphe.market.fragment.view.MarketHomeActFirstRecyclerView
import com.sisyphe.market.fragment.view.MarketHomeActThreeMultiImageView
import com.sisyphe.market.fragment.view.MarketHomeActTwoBannerView
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject


/**
 * 商城首页-活动配置楼层适配器
 */
class MarketHomeActConfigAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val mItems = mutableListOf<MarketHomeActConfigFloorEntity>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            ViewType.ModeOne.type -> {
                ModelOneHolder(MarketHomeActFirstRecyclerView(parent.context))
            }

            ViewType.ModeTwo.type -> {
                ModelTwoHolder(MarketHomeActTwoBannerView(parent.context))
            }

            ViewType.ModeThree.type -> {
                ModelThreeHolder(MarketHomeActThreeMultiImageView(parent.context))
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
        when (getItemViewType(position)) {
            ViewType.ModeOne.type -> {
                (holder.itemView as MarketHomeActFirstRecyclerView).setData(item)
            }

            ViewType.ModeTwo.type -> {
                (holder.itemView as MarketHomeActTwoBannerView).setData(style = item.floorStyle, beans = item.styleList)
            }

            ViewType.ModeThree.type -> {
                (holder.itemView as MarketHomeActThreeMultiImageView).setData(style = item.floorStyle, beans = item.styleList)
            }

            else -> {
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        return mItems[position].floorTemplate
    }


    /**
     * 初始数据（会清楚列表数据，重新加入新的数据）
     */
    fun setData(items: MutableList<MarketHomeActConfigFloorEntity>) {
        if (items.isNotEmpty()) {
            mItems.clear()
            mItems.addAll(items)
            notifyDataSetChanged()
        }
    }

    inner class ModelOneHolder(itemView: View) : RecyclerView.ViewHolder(itemView)
    inner class ModelTwoHolder(itemView: View) : RecyclerView.ViewHolder(itemView)
    inner class ModelThreeHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

    //空卡片
    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)
}

enum class ViewType(val type: Int, val value: String) {
    ModeOne(type = 1, "模板一"), ModeTwo(type = 2, "模板二"), ModeThree(type = 3, "模板三"), Default(type = 0, "缺省")
}
