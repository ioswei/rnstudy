package com.sisyphe.market.fragment.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.topic.TopicRecommendEntity
import com.sisyphe.mobile.databinding.LibMarketIndexAdapterItemMoreBookItemBinding
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

/**
 * 更多好书适配器
 */
class MarketMoreBookAdapter @Inject constructor(@ActivityContext private val context: Context) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val mItems = mutableListOf<TopicRecommendEntity?>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val binding = LibMarketIndexAdapterItemMoreBookItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is ViewHolder) {
            val bean: TopicRecommendEntity? = mItems[position]
            holder.binding.libMarketIndexAdapterItemMoreBookItemTitle.text = bean?.name
            holder.itemView.setRepeatClickListener {
                // 由以前的跳转到主题详情页修改到跳转到主题首页，即动画首页
                ARouter.getInstance().build(Router.ActivityScope.themeBookSearchAnimActivity)
                    .navigation()
            }
            if (position > 0 && (position + 1) % 3 == 0) {
                holder.binding.libMarketIndexAdapterItemMoreBookItemRoot.apply {
                    layoutParams.width = LayoutParams.MATCH_PARENT
                }
                holder.binding.libMarketIndexAdapterItemMoreBookItemTitleArrow.apply {
                    (layoutParams as LayoutParams).rightMargin = 0
                }
            } else if ((position + 1) % 3 == 1) {
                holder.binding.libMarketIndexAdapterItemMoreBookItemRoot.apply {
                    layoutParams.width = LayoutParams.WRAP_CONTENT
                }
                holder.binding.libMarketIndexAdapterItemMoreBookItemTitleArrow.apply {
                    (layoutParams as LayoutParams).rightMargin = 0
                }
            } else {
                holder.binding.libMarketIndexAdapterItemMoreBookItemRoot.apply {
                    layoutParams.width = LayoutParams.MATCH_PARENT
                }
                holder.binding.libMarketIndexAdapterItemMoreBookItemTitleArrow.apply {
                    (layoutParams as LayoutParams).rightMargin = 10.roundPx()
                }
            }
        }

    }

    override fun getItemCount(): Int {
        //强制固定显示6条数据
        val count = if (mItems.size > 6) {
            6
        } else {
            mItems.size
        }
        return count
    }

    fun setDatas(arrayList: MutableList<TopicRecommendEntity>) {
        mItems.clear()
        mItems.also { it.clear() }.addAll(arrayList)
        val count = if (mItems.size > 6) {
            6
        } else {
            mItems.size
        }
        notifyItemRangeChanged(0, count)
    }

    inner class ViewHolder(val binding: LibMarketIndexAdapterItemMoreBookItemBinding) :
        RecyclerView.ViewHolder(binding.root)


}