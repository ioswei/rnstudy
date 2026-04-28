package com.sisyphe.market.activity.view.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.databinding.LibMarketActivityCulturalMuseumModelMarketingItemProductBinding
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

/**
 * 文创馆营销楼层商品适配器
 */
class CulturalMuseumMarketingProductAdapter @Inject constructor(@ActivityContext private val context: Context) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private val sourceName = "营销楼层"

    private val mItems = mutableListOf<GoodsEntity>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {

        return ViewHolder(
            LibMarketActivityCulturalMuseumModelMarketingItemProductBinding.inflate(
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
            val ivProductCover =
                holder.binding.libMarketActivityCulturalMuseumModelMarketingItemProductCover

            val item = mItems[position]
            val imageUrl = item.appImgUrl
            val spuType = item.spuType //0书1非书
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
            //文创-营销楼层 运营标签：人气、新品(1、标签已处理)
            item.spuSubjectTag?.let { ivProductCover.setShowOperateTag(isShow = true, tagBean = it) }
            holder.binding.libMarketActivityCulturalMuseumModelMarketingItemContentSmall.apply {
                update(item) { _, _ ->
                    //无立即购买，需要时添加逻辑
                }
            }
            jumpPage(holder = holder, item = item)
        }
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }

    private fun jumpPage(holder: ViewHolder, item: GoodsEntity) {
        val spuCode = item.spuCode
        holder.binding.root.setOnClickListener {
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

    inner class ViewHolder(val binding: LibMarketActivityCulturalMuseumModelMarketingItemProductBinding) :
        RecyclerView.ViewHolder(binding.root)
}