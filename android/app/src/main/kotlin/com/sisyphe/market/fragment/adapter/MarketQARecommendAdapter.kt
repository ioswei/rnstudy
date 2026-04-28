package com.sisyphe.market.fragment.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.databinding.LibMarketIndexAdapterItemNewBookProductBinding
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

/**
 * 品管推荐适配器
 */
class MarketQARecommendAdapter @Inject constructor(@ActivityContext private val context: Context) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var sourceName: String = "商城页"

    private val mItems = mutableListOf<GoodsEntity>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {

        return ViewHolder(
            LibMarketIndexAdapterItemNewBookProductBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return mItems.size
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (position >= mItems.size) {
            return
        }

        if (holder is ViewHolder) {
            val ivProductCover = holder.binding.libMarketFragmentMainPickProductCover
            val tvProductLabelModel = holder.binding.libMarketFragmentMainPickProductLabelModel
            val tvProductLabel = holder.binding.libMarketFragmentMainPickProductLabel

            val item = mItems[position]
            holder.binding.libMarketFragmentMainPickProductContentSmall.apply {
                update(item) { _, _ ->
                    //立即购买，需要时添加逻辑
                }
            }

            // 活动标签
//            ProductActivityUtil.setProductActivities(
//                holder.binding.libMarketProductActivity,
//                item.goodsActivityDTOS
//            )

            val imageUrl = item.appImgUrl
            val spuType = item.spuType //0书1非书
            val advName = item.operatorAdvertise //运营广告
            val preSale = item.spuAdvanceSale

            val tag = if (ivProductCover.tag == null) null else (ivProductCover.tag as String)
            if (tag != imageUrl) {
                ivProductCover.tag = imageUrl
                //设置图片
                ivProductCover.setImageUrl(
                    url = imageUrl,
                    local = null,
                    spuType = spuType
                )
            }
            ivProductCover.setShowPresale(preSale != 0)

            // 商城首页-筛选分类-显示商品标签
            if (advName == null || "" == advName) {
                tvProductLabelModel.visibility = View.GONE
            } else {
                tvProductLabelModel.visibility = View.VISIBLE
                tvProductLabel.text = advName
            }

            jumpPage(holder = holder, item = item)
        }
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }

    private fun jumpPage(holder: ViewHolder, item: GoodsEntity) {
        val spuCode = item.spuCode
        holder.itemView.setRepeatClickListener {
            jumpGoodsDetails(
                spuCode = spuCode,
                sourceFrom = sourceName,
                isGift = 1 == item.openSearch
            )
        }
    }

    /**
     * 初始数据（会清楚列表数据，重新加入新的数据）
     */
    fun setData(items: MutableList<GoodsEntity>?) {
        if (items != null) {
            mItems.clear()
            mItems.addAll(items)
            notifyItemRangeChanged(0, mItems.size)
        }
    }

    inner class ViewHolder(val binding: LibMarketIndexAdapterItemNewBookProductBinding) :
        RecyclerView.ViewHolder(binding.root)
}