package com.sisyphe.market.view.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.pojo.market.entity.RankingEntity
import com.sisyphe.gaea.pojo.response.BookDetailBrandResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketViewBrandHomeHotConcernItemBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.qualifiers.ActivityContext
import java.util.Calendar
import javax.inject.Inject

/**
 * 热门关注榜-适配器
 */
class BrandHomeHotConcernAdapter @Inject constructor(@ActivityContext private val context: Context) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var mItems = arrayListOf<RankingEntity?>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return ViewHolder(LibMarketViewBrandHomeHotConcernItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (position >= mItems.size) {
            return
        }
        if (holder is ViewHolder) {
            val item = mItems[position]
            val color = item?.color
            var title = item?.title ?: ""
            if ((item?.title ?: "").contains("月榜")) {
                title = "${
                    (Calendar.getInstance().get(Calendar.MONTH)).let { preMonth ->
                        if (preMonth == 0) {
                            12
                        } else {
                            preMonth
                        }
                    }
                }月榜"
            }

            val productBeans = item?.productBeans
            holder.binding.libMarketViewBrandHomeHotConcernItemTitle.text = title
            holder.binding.libMarketViewBrandHomeHotConcernItemProductTop.visibility = View.GONE
            holder.binding.libMarketViewBrandHomeHotConcernItemProductCenter.visibility = View.GONE
            holder.binding.libMarketViewBrandHomeHotConcernItemProductBottom.visibility = View.GONE
            when (color) {
                //实时趋势
                "黑" -> {
                    holder.binding.libMarketViewBrandHomeHotConcernItemLayout.setBackgroundResource(R.drawable.lib_market_index_item_brand_black)
                    holder.binding.libMarketViewBrandHomeHotConcernItemProductTopRankVal.setImageResource(R.drawable.lib_market_ranking_b_1)
                    holder.binding.libMarketViewBrandHomeHotConcernItemProductCenterRankVal.setImageResource(R.drawable.lib_market_ranking_b_2)
                    holder.binding.libMarketViewBrandHomeHotConcernItemProductBottomRankVal.setImageResource(R.drawable.lib_market_ranking_b_3)
                }
                //一周趋势
                "红" -> {
                    holder.binding.libMarketViewBrandHomeHotConcernItemLayout.setBackgroundResource(R.drawable.lib_market_index_item_brand_red)
                    holder.binding.libMarketViewBrandHomeHotConcernItemProductTopRankVal.setImageResource(R.drawable.lib_market_ranking_r_1)
                    holder.binding.libMarketViewBrandHomeHotConcernItemProductCenterRankVal.setImageResource(R.drawable.lib_market_ranking_r_2)
                    holder.binding.libMarketViewBrandHomeHotConcernItemProductBottomRankVal.setImageResource(R.drawable.lib_market_ranking_r_3)
                }
            }

            if (position == 0) {
                val layoutParams = holder.binding.root.layoutParams as RecyclerView.LayoutParams
                layoutParams.leftMargin = 12.roundPx()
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
                var titleView: TextView? = null
                var coverImageView: ImageView? = null
                var authorView: TextView? = null

                when (i) {
                    0 -> {
                        holder.binding.libMarketViewBrandHomeHotConcernItemProductTop.visibility = View.VISIBLE
                        titleView = holder.binding.libMarketViewBrandHomeHotConcernItemProductTopTitle
                        coverImageView = holder.binding.libMarketViewBrandHomeHotConcernItemProductTopCover
                        authorView = holder.binding.libMarketViewBrandHomeHotConcernItemProductTopAuthor
                    }

                    1 -> {
                        holder.binding.libMarketViewBrandHomeHotConcernItemProductCenter.visibility = View.VISIBLE
                        titleView = holder.binding.libMarketViewBrandHomeHotConcernItemProductCenterTitle
                        coverImageView = holder.binding.libMarketViewBrandHomeHotConcernItemProductCenterCover
                        authorView = holder.binding.libMarketViewBrandHomeHotConcernItemProductCenterAuthor
                    }

                    2 -> {
                        holder.binding.libMarketViewBrandHomeHotConcernItemProductBottom.visibility = View.VISIBLE
                        titleView = holder.binding.libMarketViewBrandHomeHotConcernItemProductBottomTitle
                        coverImageView = holder.binding.libMarketViewBrandHomeHotConcernItemProductBottomCover
                        authorView = holder.binding.libMarketViewBrandHomeHotConcernItemProductBottomAuthor
                    }
                }

                titleView?.text = productName
                authorView?.text = productBean?.authorAdapter.appendAuthorName()

                coverImageView?.loadSrcImage(
                    url = coverImageUrl ?: "",
                    onResourceReady = { view, bitmap ->
                        val width = bitmap.width
                        val height = bitmap.height
                        if (width >= height) {
                            view.scaleType = ImageView.ScaleType.FIT_CENTER
                        } else {
                            view.scaleType = ImageView.ScaleType.CENTER_CROP
                        }
                        view.setImageBitmap(bitmap)
                    },
                    onLoadCleared = { view ->
                        view.setImageResource(R.mipmap.lib_framework_pld_book_corner)
                        view.scaleType = ImageView.ScaleType.FIT_XY
                    }
                )
            }

            item?.let { jumpPage(holder = holder, item.rankType) }
        }
    }

    override fun getItemCount(): Int {
        return mItems.size
    }

    private fun jumpPage(
        holder: ViewHolder,
        rankType: BookDetailBrandResponse.BookDetailBrandEntity.RankType
    ) {
        holder.itemView.setRepeatClickListener {
            // 西西弗榜单item页面跳转
            ARouter.getInstance()
                .build(Router.ActivityScope.hotBrandDetailActivity)
                .withSerializable(CommonConstant.BundleKey.RANK_TYPE, rankType)
                .navigation()
        }
    }


    fun setDatas(arrayList: MutableList<RankingEntity>?) {
        mItems.clear()
        if (null != arrayList) {
            mItems.addAll(arrayList)
        }
        notifyDataSetChanged()
    }

    private class ViewHolder(val binding: LibMarketViewBrandHomeHotConcernItemBinding) :
        RecyclerView.ViewHolder(binding.root)
}