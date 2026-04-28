package com.sisyphe.market.fragment.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.drawable.BitmapDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.gaea.pojo.market.entity.MarketHomeCommonEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketIndexAdapterItemWriterItemBinding
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

/**
 * 西西弗名家作品
 */
class MarketWriterAdapter @Inject constructor(@ActivityContext private val context: Context) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val mItems = mutableListOf<MarketHomeCommonEntity?>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return ViewHolder(
            LibMarketIndexAdapterItemWriterItemBinding.inflate(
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
        val imageUrl = item?.colorImg
        val avatarUrl = item?.authorImg
        val authorName = item?.authorName ?: ""
        val authorDesc = item?.authorDescribe ?: ""

        if (holder is ViewHolder) {
            holder.binding.libMarketIndexAdapterItemWriterItemImageViewLayout.loadSrcImage(
                url = imageUrl ?: "",
                radius = 4,
                onResourceReady = { view, bitmap ->
                    view.background = BitmapDrawable(bitmap)
                },
            )

            holder.binding.libMarketIndexAdapterItemWriterItemAvatar.loadSrcImage(
                url = avatarUrl ?: "",
                placeResource = R.mipmap.lib_framework_pld_banner_square,
                errorResource = R.mipmap.lib_framework_pld_banner_square,
            )

            holder.binding.libMarketIndexAdapterItemAuthorNameTextView.text = authorName
            holder.binding.libMarketIndexAdapterItemAuthorDescTextView.text = authorDesc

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
        // 特色专区页面跳转
        //跳转类型 1应用内商品详情 2应用内书单详情 3应用内商品组 4应用内分类 5外部链接 6角落好书 7精品畅销
        jumpNewAction(
            linkType = item.linkType,
            skipValue = item.skipValue,
            subSkipValue = item.subSkipValue,
            subSkipType = item.subSkipType,
            skipName = item.skipName,
            sourceName = "商城页",
        )
    }

    fun setDatas(arrayList: MutableList<MarketHomeCommonEntity?>) {
        mItems.clear()
        mItems.also { it.clear() }.addAll(arrayList)
        notifyItemRangeChanged(0, mItems.size)
    }


    private class ViewHolder(val binding: LibMarketIndexAdapterItemWriterItemBinding) :
        RecyclerView.ViewHolder(binding.root)

}