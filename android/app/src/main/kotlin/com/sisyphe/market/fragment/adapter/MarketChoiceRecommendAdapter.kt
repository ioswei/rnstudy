package com.sisyphe.market.fragment.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.gaea.pojo.market.entity.MarketHomeCommonEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketChoiceRecommendAdapterItemBinding
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

/**
 * 精选推荐适配器
 */
class MarketChoiceRecommendAdapter @Inject constructor(@ActivityContext private val context: Context) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private val mItems = mutableListOf<MarketHomeCommonEntity?>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {

        return ViewHolder(
            LibMarketChoiceRecommendAdapterItemBinding.inflate(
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
        val title = item?.title
        val subtitle = item?.subtitle
        val imageType = item?.imgType
        val imageUrl = item?.imgUrl
        if (holder is ViewHolder) {
            holder.binding.libMarketChoiceRecommendAdapterItemTitle.text = title
            holder.binding.libMarketChoiceRecommendAdapterItemSubTitle.text = subtitle
            if (position % 3 == 0) {
                holder.binding.libMarketChoiceRecommendAdapterItemBgImageView.setImageResource(R.drawable.lib_market_index_item_choice_recommend_green)
            } else if (position % 3 == 1) {
                holder.binding.libMarketChoiceRecommendAdapterItemBgImageView.setImageResource(R.drawable.lib_market_index_item_choice_recommend_yellow)
            } else if (position % 3 == 2) {
                holder.binding.libMarketChoiceRecommendAdapterItemBgImageView.setImageResource(R.drawable.lib_market_index_item_choice_recommend_red)
            }
            // 系统与自定义(需要接口提供辨别)
            holder.binding.libMarketChoiceRecommendAdapterItemImageBook.visibility = View.GONE
            holder.binding.libMarketChoiceRecommendAdapterItemImageOther.visibility = View.GONE
            if (imageType != 1) {
                holder.binding.libMarketChoiceRecommendAdapterItemImageBook.visibility = View.VISIBLE

                holder.binding.libMarketChoiceRecommendAdapterItemBookImageView.loadSrcImage(
                    url = imageUrl ?: "",
                    placeResource = R.mipmap.lib_framework_new_book_pld,
                    errorResource = R.mipmap.lib_framework_new_book_pld,
                )
            } else {
                holder.binding.libMarketChoiceRecommendAdapterItemImageOther.visibility = View.VISIBLE
                holder.binding.libMarketChoiceRecommendAdapterItemOtherImageView.loadSrcImage(
                    url = imageUrl ?: "",
                    placeResource = R.drawable.lib_market_font_sisyphe_pld,
                    errorResource = R.drawable.lib_market_font_sisyphe_pld,
                )
            }

            item?.let { jumpPage(holder = holder, item = it, position) }
        }
    }

    //跳转对应页面
    private fun jumpPage(holder: ViewHolder, item: MarketHomeCommonEntity, pos: Int) {

        holder.itemView.setRepeatClickListener {
            jumpNewAction(
                linkType = item.linkType,
                skipValue = item.skipValue,
                subSkipValue = item.subSkipValue,
                subSkipType = item.subSkipType,
                skipName = item.skipName,
                sourceName = "商城页"
            )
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

    inner class ViewHolder(val binding: LibMarketChoiceRecommendAdapterItemBinding) :
        RecyclerView.ViewHolder(binding.root)

}