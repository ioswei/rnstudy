package com.sisyphe.market.fragment.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.gaea.entity.LinkEnums
import com.sisyphe.gaea.pojo.market.entity.MarketHomeCommonEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketKingCategoryAdapterItemBinding
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject


/**
 * 金刚区分类适配器
 */
class MarketKingCategoryAdapter @Inject constructor(@ActivityContext private val context: Context) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val mItems = mutableListOf<MarketHomeCommonEntity?>()

    var setOnTodayRecommendClickListener: () -> Unit = {}

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {

        return ViewHolder(
            LibMarketKingCategoryAdapterItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return mItems.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (position >= mItems.size) {
            return
        }

        val item = mItems[position]
        val imgUrl = item?.imgUrl
        val name = item?.name
        if (holder is ViewHolder) {
            holder.binding.libMarketKingCategoryAdapterItemTitle.text = name

            holder.binding.libMarketKingCategoryAdapterItemImageView.loadSrcImage(
                url = imgUrl ?: "",
                placeResource = R.mipmap.lib_framework_pld_banner_square,
                errorResource = R.mipmap.lib_framework_pld_banner_square,
            )

            holder.itemView.setRepeatClickListener {
                item?.let { jumpPageCovert(position, it) }
            }
        }
    }

    private fun jumpPageCovert(position: Int, item: MarketHomeCommonEntity) {
        when (item.linkType) {
            "CATEGORY" -> {
                //类目
                jumpNewAction(
                    linkType = LinkEnums.APP_INNER_GOOD_CATEGORY.name,
                    skipValue = item.skipPageCode,
                    skipName = item.skipPageName,
                    sourceName = "金刚区"
                )
            }

            "FIXED_TYPE" -> {
                //固定类型:重磅新品（IMPORTANT）、新品速递（APP_BOOK_DASH）、排行详情（RANK）、全部分类（CATEGORY）
                jumpNewAction(
                    linkType = item.skipPageCode,
                    skipName = item.skipPageName,
                    sourceName = "金刚区"
                )
            }

            "CHANNEL" -> {
                //频道馆：少儿馆（APP_CHILD）、文创馆（APP_CULTURAL_CREATIVITY）、通用频道馆（APP_GENERAL_PAVILION）
                jumpNewAction(
                    linkType = item.skipPageCode,
                    skipName = item.skipPageName,
                    sourceName = "金刚区"
                )
            }
        }
    }

    /**
     * 初始数据（会清楚列表数据，重新加入新的数据）
     */
    fun setData(items: MutableList<MarketHomeCommonEntity?>) {
        mItems.clear()
        mItems.addAll(items)
        notifyItemRangeChanged(0, mItems.size)
    }

    inner class ViewHolder(val binding: LibMarketKingCategoryAdapterItemBinding) :
        RecyclerView.ViewHolder(binding.root)
}