package com.sisyphe.market.fragment.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.utils.jumpToBrandDetail
import com.sisyphe.framework.view.SisypheBookShadowCover
import com.sisyphe.gaea.pojo.market.entity.RankingEntity
import com.sisyphe.gaea.pojo.request.BrandDetailFilterType
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketIndexAdapterItemRankingItemBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.qualifiers.ActivityContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject

/**
 * 西西弗榜单
 */
class MarketRankingAdapter @Inject constructor(@ActivityContext private val context: Context) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var mItems = arrayListOf<RankingEntity?>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return ViewHolder(
            LibMarketIndexAdapterItemRankingItemBinding.inflate(
                LayoutInflater.from(
                    parent.context
                ), parent, false
            )
        )
    }

    @SuppressLint("UseCompatLoadingForDrawables", "SetTextI18n")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (position >= mItems.size) {
            return
        }
        if (holder is ViewHolder) {
            val item = mItems[position]
            val color = item?.color
            val title = item?.title ?: ""
            val subTitle = item?.describe ?: ""

            val productBeans = item?.productBeans
            holder.binding.libMarketFragmentMarketMainPickRankItemTitle.text = title
            holder.binding.libMarketFragmentMarketMainPickRankItemSubTitle.text = subTitle
            //"西西弗${subTitleVal}销售数据Top100"
            holder.binding.libMarketFragmentMarketMainPickRankItemProductTop.visibility = View.GONE
            holder.binding.libMarketFragmentMarketMainPickRankItemProductCenter.visibility =
                View.GONE
            holder.binding.libMarketFragmentMarketMainPickRankItemProductBottom.visibility =
                View.GONE
            when (color) {
                "黑" -> {
                    holder.binding.libMarketIndexAdapterItemRankingItemLayout.setBackgroundResource(
                        R.drawable.lib_market_index_item_ranking_black
                    )

                    holder.binding.libMarketFragmentMarketMainPickRankItemProductTopRankVal.setImageResource(
                        R.drawable.lib_market_ranking_b_1
                    )
                    holder.binding.libMarketFragmentMarketMainPickRankItemProductCenterRankVal.setImageResource(
                        R.drawable.lib_market_ranking_b_2
                    )
                    holder.binding.libMarketFragmentMarketMainPickRankItemProductBottomRankVal.setImageResource(
                        R.drawable.lib_market_ranking_b_3
                    )
                }

                "红" -> {
                    holder.binding.libMarketIndexAdapterItemRankingItemLayout.setBackgroundResource(
                        R.drawable.lib_market_index_item_ranking_red
                    )

                    holder.binding.libMarketFragmentMarketMainPickRankItemProductTopRankVal.setImageResource(
                        R.drawable.lib_market_ranking_r_1
                    )
                    holder.binding.libMarketFragmentMarketMainPickRankItemProductCenterRankVal.setImageResource(
                        R.drawable.lib_market_ranking_r_2
                    )
                    holder.binding.libMarketFragmentMarketMainPickRankItemProductBottomRankVal.setImageResource(
                        R.drawable.lib_market_ranking_r_3
                    )
                }

                "绿" -> {
                    holder.binding.libMarketIndexAdapterItemRankingItemLayout.setBackgroundResource(
                        R.drawable.lib_market_index_item_ranking_green
                    )

                    holder.binding.libMarketFragmentMarketMainPickRankItemProductTopRankVal.setImageResource(
                        R.drawable.lib_market_ranking_g_1
                    )
                    holder.binding.libMarketFragmentMarketMainPickRankItemProductCenterRankVal.setImageResource(
                        R.drawable.lib_market_ranking_g_2
                    )
                    holder.binding.libMarketFragmentMarketMainPickRankItemProductBottomRankVal.setImageResource(
                        R.drawable.lib_market_ranking_g_3
                    )
                }

                "黄" -> {
                    holder.binding.libMarketIndexAdapterItemRankingItemLayout.setBackgroundResource(
                        R.drawable.lib_market_index_item_ranking_orange
                    )

                    holder.binding.libMarketFragmentMarketMainPickRankItemProductTopRankVal.setImageResource(
                        R.drawable.lib_market_ranking_o_1
                    )
                    holder.binding.libMarketFragmentMarketMainPickRankItemProductCenterRankVal.setImageResource(
                        R.drawable.lib_market_ranking_o_2
                    )
                    holder.binding.libMarketFragmentMarketMainPickRankItemProductBottomRankVal.setImageResource(
                        R.drawable.lib_market_ranking_o_3
                    )
                }
            }

            if (position == 0) {
                val layoutParams = holder.binding.root.layoutParams as RecyclerView.LayoutParams
                layoutParams.leftMargin = 12.roundPx()
            } else {
                val layoutParams = holder.binding.root.layoutParams as RecyclerView.LayoutParams
                layoutParams.leftMargin = 0.roundPx()
            }

            val count = if ((productBeans?.size ?: 0) > 3) {
                3
            } else {
                productBeans?.size ?: 0
            }
            for (i in 0 until count) {
                val productBean = productBeans?.get(i)
                val coverImageUrl = productBean?.appImgUrl
                val productName = if (productBean?.appShowName.isNullOrEmpty()) {
                    productBean?.spuName
                } else {
                    productBean?.appShowName
                }
                val spuType = productBean?.spuType
                var titleView: TextView? = null
                var coverImageView: SisypheBookShadowCover? = null
                var authorView: TextView? = null

                when (i) {
                    0 -> {
                        holder.binding.libMarketFragmentMarketMainPickRankItemProductTop.visibility =
                            View.VISIBLE
                        titleView =
                            holder.binding.libMarketFragmentMarketMainPickRankItemProductTopTitle
                        coverImageView =
                            holder.binding.libMarketFragmentMarketMainPickRankItemProductTopCover
                        authorView =
                            holder.binding.libMarketFragmentMarketMainPickRankItemProductTopAuthor
                    }

                    1 -> {
                        holder.binding.libMarketFragmentMarketMainPickRankItemProductCenter.visibility =
                            View.VISIBLE
                        titleView =
                            holder.binding.libMarketFragmentMarketMainPickRankItemProductCenterTitle
                        coverImageView =
                            holder.binding.libMarketFragmentMarketMainPickRankItemProductCenterCover
                        authorView =
                            holder.binding.libMarketFragmentMarketMainPickRankItemProductCenterAuthor
                    }

                    2 -> {
                        holder.binding.libMarketFragmentMarketMainPickRankItemProductBottom.visibility =
                            View.VISIBLE
                        titleView =
                            holder.binding.libMarketFragmentMarketMainPickRankItemProductBottomTitle
                        coverImageView =
                            holder.binding.libMarketFragmentMarketMainPickRankItemProductBottomCover
                        authorView =
                            holder.binding.libMarketFragmentMarketMainPickRankItemProductBottomAuthor
                    }
                }
                coverImageView?.apply {
                    if (item?.isBr == true) {
                        setWidth2Model(51.px())
                        setImageUrl(url = coverImageUrl, from = 3, spuType = spuType)
                    } else {
                        setWidth2Model(34.px())
                        setImageUrl(url = coverImageUrl, from = 0, spuType = spuType)
                    }
                }

                titleView?.text = productName
                authorView?.text = productBean?.authorAdapter.appendAuthorName()

            }

            item?.let { jumpPage(holder = holder, item = it, pos = position) }
        }
    }

    override fun getItemCount(): Int {
        return mItems.size
    }

    private fun jumpPage(holder: ViewHolder, item: RankingEntity, pos: Int) {
        holder.itemView.setRepeatClickListener {
            //埋点处理
            trackLambda("OnlineStorePageRankAreaCardClick") {
                buildJsonObject {
                    put("RankCode", item.categoryCode)
                    put("RankName", item.title)
                    put("DisplaySortNo", pos + 1)
                }
            }

            if (item.isBr) {
                ARouter.getInstance()
                    .build(Router.ActivityScope.culturalMuseumBrandDetailActivity)
                    .withSerializable(CommonConstant.BundleKey.CATEGORY_CURRENT_FILTER, BrandDetailFilterType.DAY)
                    .navigation()
            } else {
                jumpToBrandDetail(
                    rankType = item.rankType,
                    parentId = item.categoryCode
                )
            }
        }
    }

    fun setDatas(arrayList: MutableList<RankingEntity>?) {
        mItems.clear()
        if (null != arrayList) {
            mItems.addAll(arrayList)
        }
        notifyDataSetChanged()
    }

    private class ViewHolder(val binding: LibMarketIndexAdapterItemRankingItemBinding) :
        RecyclerView.ViewHolder(binding.root)
}