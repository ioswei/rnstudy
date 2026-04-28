package com.sisyphe.market.fragment.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.gaea.pojo.market.entity.MarketHomeCommonEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketIndexAdapterItemFeatureAreaItemBinding
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

/**
 * 西西弗特色专区
 */
class MarketFeatureAreaAdapter @Inject constructor(@ActivityContext private val context: Context) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val mItems = mutableListOf<MarketHomeCommonEntity?>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return ViewHolder(
            LibMarketIndexAdapterItemFeatureAreaItemBinding.inflate(
                LayoutInflater.from(
                    parent.context
                ), parent, false
            )
        )
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (position >= mItems.size) {
            return
        }
        val item = mItems[position]
        val imageUrl = item?.featuresAreaImg
        val title = item?.title ?: ""
        if (holder is ViewHolder) {
            holder.binding.libMarketIndexAdapterItemFeatureAreaItemTitle.text = title
            holder.binding.libMarketIndexAdapterItemFeatureAreaItemImageView.loadSrcImage(
                url = imageUrl ?: "",
                placeResource = R.mipmap.lib_framework_pld_banner_square,
                errorResource = R.mipmap.lib_framework_pld_banner_square,
            )
            holder.itemView.setRepeatClickListener {
                item?.let {
                    jumpPage(item = it)
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return mItems.size
    }

    private fun jumpPage(item: MarketHomeCommonEntity) {
        jumpNewAction(
            linkType = item.linkType,
            skipValue = item.skipValue,
            subSkipValue = item.subSkipValue,
            subSkipType = item.subSkipType,
            skipName = item.skipName,
            sourceName = "商城页"
        )
    }

    fun setDatas(arrayList: MutableList<MarketHomeCommonEntity?>) {
        mItems.apply {
            clear()
            addAll(arrayList)
        }
        notifyDataSetChanged()
    }


    private class ViewHolder(val binding: LibMarketIndexAdapterItemFeatureAreaItemBinding) :
        RecyclerView.ViewHolder(binding.root)

}