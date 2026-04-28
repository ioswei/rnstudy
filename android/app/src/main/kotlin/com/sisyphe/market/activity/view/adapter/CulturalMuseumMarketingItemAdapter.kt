package com.sisyphe.market.activity.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.jumpNewAction
import com.sisyphe.gaea.pojo.response.CulturalMuseumMarketingResponse

import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketActivityCulturalMuseumModelMarketingItemRecommendBinding

/**
 * 营销楼层4个及以上推荐位Adapter
 */
class CulturalMuseumMarketingItemAdapter(var arrayList: MutableList<CulturalMuseumMarketingResponse.MarketingItemEntity> = mutableListOf()) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return ViewHolder(
            LibMarketActivityCulturalMuseumModelMarketingItemRecommendBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int = arrayList.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (arrayList.size <= position) {
            return
        }
        if (holder is ViewHolder) {
            val itemBean = arrayList[position]
            holder.binding.libMarketActivityCulturalMuseumModelMarketingItemRecommendCoverImage.loadSrcImage(
                url = itemBean.imgUrl,
                placeResource = R.mipmap.lib_framework_card_pld,
                errorResource = R.mipmap.lib_framework_card_pld
            )

            holder.itemView.setRepeatClickListener {
                jumpNewAction(
                    linkType = itemBean.linkType,
                    skipValue = itemBean.skipValue,
                    subSkipType = itemBean.subSkipType,
                    subSkipValue = itemBean.subSkipValue,
                    skipName = itemBean.skipName,
                    sourceName = "文创馆营销楼层,Item"
                )
            }
        }
    }

    class ViewHolder(val binding: LibMarketActivityCulturalMuseumModelMarketingItemRecommendBinding) :
        RecyclerView.ViewHolder(binding.root)

}