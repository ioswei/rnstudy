package com.sisyphe.market.activity.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.jumpNewAction
import com.sisyphe.gaea.pojo.response.CulturalMuseumKingDistrictResponse

import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketActivityCulturalMuseumModelKingDistrictContainerItemBinding
import com.sisyphe.toolkit.roundPx

/**
 * 文创馆金刚区Adapter
 */
class CulturalMuseumKingDistrictAdapter :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var arrayList: MutableList<CulturalMuseumKingDistrictResponse.KingDistrictEntity> =
        mutableListOf()


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return ViewHolder(
            LibMarketActivityCulturalMuseumModelKingDistrictContainerItemBinding.inflate(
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
            val title = itemBean.showName
            val imgUrl = itemBean.iconUrl

            holder.binding.libMarketActivityCulturalMuseumModelKingDistrictContainerItemRoot.apply {
                if (position < 5) {
                    setPadding(7.roundPx(), 10.roundPx(), 7.roundPx(), 0)
                }else{
                    setPadding(7.roundPx(), 16.roundPx(), 7.roundPx(), 0)
                }
            }

            holder.binding.libMarketActivityCulturalMuseumModelKingDistrictContainerItemName.text =
                title

            holder.binding.libMarketActivityCulturalMuseumModelKingDistrictContainerItemImage.loadSrcImage(
                url = imgUrl,
                placeResource = R.mipmap.lib_framework_pld_book_corner,
                errorResource = R.mipmap.lib_framework_pld_book_corner
            )

            holder.itemView.setRepeatClickListener {
                // 金刚区跳转对应页面
                jumpNewAction(
                    linkType = itemBean.linkType,
                    skipValue = itemBean.skipValue,
                    subSkipValue = itemBean.subSkipValue,
                    subSkipType = itemBean.subSkipType,
                    skipName = itemBean.skipName,
                    sourceName = "金刚区"
                )
            }
        }
    }


    fun setData(list: MutableList<CulturalMuseumKingDistrictResponse.KingDistrictEntity>) {
        this.arrayList = list
        notifyDataSetChanged()
    }

    class ViewHolder(val binding: LibMarketActivityCulturalMuseumModelKingDistrictContainerItemBinding) :
        RecyclerView.ViewHolder(binding.root)
}