package com.sisyphe.market.fragment.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.pojo.market.entity.MarketHomeCommonEntity
import com.sisyphe.gaea.pojo.market.entity.MarketHomeMarketingFloorEntity
import com.sisyphe.mobile.databinding.LibMarketIndexAdapterItemMarketingFloorCoverImageBinding
import com.sisyphe.mobile.databinding.LibMarketIndexAdapterItemMarketingFloorProductBinding
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

/**
 * 运营楼层适配器
 */
class MarketingFloorAdapter @Inject constructor(@ActivityContext private val context: Context) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var sourceName: String = "商城页"

    private var marketingFloor: MarketHomeMarketingFloorEntity? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == 1) {
            ViewHolder(
                LibMarketIndexAdapterItemMarketingFloorProductBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )
        } else {
            CoverViewHolder(
                LibMarketIndexAdapterItemMarketingFloorCoverImageBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )
        }
    }

    override fun getItemCount(): Int {
        return when (marketingFloor?.layout) {
            1 -> {
                marketingFloor?.goods?.size ?: 0
            }

            2 -> {
                marketingFloor?.recommends?.size ?: 0
            }

            else -> {
                0
            }
        }
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (marketingFloor == null) {
            return
        }
        if ((marketingFloor?.layout == 1) && (marketingFloor?.goods?.size ?: 0) <= position) {
            return
        }
        if ((marketingFloor?.layout == 2) && (marketingFloor?.recommends?.size ?: 0) <= position) {
            return
        }

        if (holder is ViewHolder) {
            val ivProductCover = holder.binding.libMarketFragmentMainPickProductCover
            val tvProductLabelModel = holder.binding.libMarketFragmentMainPickProductLabelModel
            val tvProductLabel = holder.binding.libMarketFragmentMainPickProductLabel

            val item = marketingFloor?.goods?.get(position)

            val imageUrl = item?.appImgUrl
            val spuType = if (item?.spuType == null) -1 else item.spuType //0书1非书
            val advName = item?.operatorAdvertise //运营广告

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
            //运营标签：人气、新品 商城：营销楼层（标签已处理）
            item?.spuSubjectTag?.let { ivProductCover.setShowOperateTag(isShow = true, tagBean = it) }

            // 商城首页-筛选分类-显示商品标签
            if (advName == null || "" == advName) {
                tvProductLabelModel.visibility = View.GONE
            } else {
                tvProductLabelModel.visibility = View.VISIBLE
                tvProductLabel.text = advName
            }

            holder.binding.libMarketIndexItemMarketingFloorProductContentSmall.apply {
                item?.let {
                    update(it) { _, _ ->
                        //立即购买，需要时添加逻辑
                    }
                }
            }

            item?.let { jumpPage(holder = holder, item = it) }
        } else if (holder is CoverViewHolder) {
            val item = marketingFloor?.recommends?.get(position)

            holder.binding.libMarketIndexAdapterItemMarketingFloorCoverImage.loadSrcImage(
                url = item?.recommendImage ?: "",
                placeResource = R.mipmap.lib_framework_card_pld,
                errorResource = R.mipmap.lib_framework_card_pld,
            )
            holder.binding.libMarketIndexAdapterItemMarketingFloorCoverImage.setRepeatClickListener {
                item?.let { jumpCommonPage(it) }
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        return marketingFloor?.layout ?: 0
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

    private fun jumpCommonPage(commonEntity: MarketHomeCommonEntity) {
        jumpNewAction(
            linkType = commonEntity.linkType,
            skipValue = commonEntity.skipValue,
            skipName = commonEntity.skipName,
            sourceName = "营销楼层"
        )
    }

    /**
     * 初始数据（会清楚列表数据，重新加入新的数据）
     */
    fun setData(item: MarketHomeMarketingFloorEntity) {
        marketingFloor = item
        val mItems = when (item.layout) {
            1 -> {
                item.goods
            }

            2 -> {
                item.recommends
            }

            else -> {
                mutableListOf()
            }
        }
        notifyItemRangeChanged(0, mItems.size)
    }

    inner class ViewHolder(val binding: LibMarketIndexAdapterItemMarketingFloorProductBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class CoverViewHolder(val binding: LibMarketIndexAdapterItemMarketingFloorCoverImageBinding) :
        RecyclerView.ViewHolder(binding.root)
}