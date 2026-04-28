package com.sisyphe.market.activity.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.BookStackView
import com.sisyphe.gaea.pojo.topic.TopicListEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketAdapterSearchHistoryListBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

/**
 * 我的主题搜索热门主题
 */
class ThemeSearchBookSearchHistoryHotListAdapter @Inject constructor(@ActivityContext private val mContext: Context) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private val arrayList = mutableListOf<TopicListEntity>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return TopicHolder(LibMarketAdapterSearchHistoryListBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is TopicHolder) {
            if (arrayList.size > position) {
                val item = arrayList[position]
                item.appImgUrl?.let {
                    val imageList = arrayListOf<String?>()
                    it.forEach { imgUrl ->
                        imageList.add(imgUrl)
                    }

                    holder.binding.libMarketAdapterSearchHistoryListBookImage.render(imageList)
                }
                holder.binding.libMarketAdapterSearchHistoryListBookImage.setSpacing(12u)
                holder.binding.libMarketAdapterSearchHistoryListBookCount.text = String.format("共%s本", item.amount)
                holder.binding.libMarketAdapterSearchHistoryListTitle.text = item.tagName
                holder.binding.libMarketAdapterSearchHistoryListSubTitle.text = item.categoryPath
                holder.binding.libMarketAdapterSearchHistoryListBackgroundView.setRepeatClickListener {
                    ARouter.getInstance().build(Router.ActivityScope.ThemeSearchBookThemeListActivity)
                        .withString(CommonConstant.BundleKey.CATEGORY_CODE, item.tagCode)
                        .navigation()
                }
                holder.binding.libMarketAdapterSearchHistoryListBookImage.apply {
                    val imageList = arrayListOf<String?>()
                    item.appImgUrl?.forEach {
                        imageList.add(it)
                    }
                    render(imageList, BookStackView.BookStackType.BOTTOM_BASE_PERSPECTIVE)
                    setSpacing(12u)
                }
            }
            when (position % 6) {
                0 -> holder.binding.libMarketAdapterSearchHistoryListBackgroundView.setBackgroundColor(
                    ContextCompat.getColor(
                        mContext,
                        R.color.lib_framework_ic_color_recommend0
                    )
                )

                1 -> holder.binding.libMarketAdapterSearchHistoryListBackgroundView.setBackgroundColor(
                    ContextCompat.getColor(
                        mContext,
                        R.color.lib_framework_ic_color_recommend1
                    )
                )

                2 -> holder.binding.libMarketAdapterSearchHistoryListBackgroundView.setBackgroundColor(
                    ContextCompat.getColor(
                        mContext,
                        R.color.lib_framework_ic_color_recommend2
                    )
                )

                3 -> holder.binding.libMarketAdapterSearchHistoryListBackgroundView.setBackgroundColor(
                    ContextCompat.getColor(
                        mContext,
                        R.color.lib_framework_ic_color_recommend3
                    )
                )

                4 -> holder.binding.libMarketAdapterSearchHistoryListBackgroundView.setBackgroundColor(
                    ContextCompat.getColor(
                        mContext,
                        R.color.lib_framework_ic_color_recommend4
                    )
                )

                5 -> holder.binding.libMarketAdapterSearchHistoryListBackgroundView.setBackgroundColor(
                    ContextCompat.getColor(
                        mContext,
                        R.color.lib_framework_ic_color_recommend5
                    )
                )

                else -> holder.binding.libMarketAdapterSearchHistoryListBackgroundView.setBackgroundColor(
                    ContextCompat.getColor(
                        mContext,
                        R.color.lib_framework_ic_color_recommend0
                    )
                )
            }

            when (position) {
                0 -> {
                    holder.binding.libMarketAdapterSearchHistoryListRankTag.setImageResource(R.drawable.lib_market_adapter_topic_ranking_list_rank_tag_one)
                }

                1 -> {
                    holder.binding.libMarketAdapterSearchHistoryListRankTag.setImageResource(R.drawable.lib_market_adapter_topic_ranking_list_rank_tag_two)
                }

                2 -> {
                    holder.binding.libMarketAdapterSearchHistoryListRankTag.setImageResource(R.drawable.lib_market_adapter_topic_ranking_list_rank_tag_three)
                }

                else -> {
                    holder.binding.libMarketAdapterSearchHistoryListRankTag.setImageResource(R.drawable.lib_market_adapter_topic_ranking_list_rank_tag_other)
                }
            }
            val rank = position + 1
            holder.binding.libMarketAdapterSearchHistoryListRankTagNumber.text = rank.toString()

        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    @SuppressLint("NotifyDataSetChanged")
    fun insertData(arrayList: MutableList<TopicListEntity>) {
        this.arrayList.clear()
        this.arrayList.addAll(arrayList)
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun addData(arrayList: MutableList<TopicListEntity>) {
        this.arrayList.addAll(arrayList)
        notifyDataSetChanged()
    }

    private inner class TopicHolder(val binding: LibMarketAdapterSearchHistoryListBinding) : RecyclerView.ViewHolder(binding.root)
}