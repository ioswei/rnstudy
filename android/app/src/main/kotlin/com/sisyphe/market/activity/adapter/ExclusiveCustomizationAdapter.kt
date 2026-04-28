package com.sisyphe.market.activity.adapter

import android.content.Context
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.sisyphe.gaea.pojo.response.BannerResponseX
import com.sisyphe.gaea.pojo.response.ExclusiveGoodsEntity
import com.sisyphe.market.pojo.ExclusiveCardType
import com.sisyphe.market.pojo.ExclusiveCustomizationEntity
import com.sisyphe.market.view.ExclusiveCustomizationBannerView
import com.sisyphe.market.view.ExclusiveCustomizationGoodsView
import com.sisyphe.market.view.ExclusiveCustomizationImageView
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

/**
 * 独家定制-adapter
 */
class ExclusiveCustomizationAdapter @Inject constructor(@ActivityContext context: Context) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private val mDatas = arrayListOf<Any>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            ItemType.TYPE_ITEM_BANNER.type -> BannerViewHolder(
                ExclusiveCustomizationBannerView(
                    parent.context
                )
            )
            ItemType.TYPE_ITEM_GOODS.type -> BookViewHolder(ExclusiveCustomizationGoodsView(parent.context))
            ItemType.TYPE_ITEM_MARKET_IMAGE.type -> MarketImageViewHolder(
                ExclusiveCustomizationImageView(
                    parent.context
                )
            )
            else -> BookViewHolder(ExclusiveCustomizationGoodsView(parent.context))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is BannerViewHolder -> {
                val bannerDatas = (mDatas[position] as ExclusiveCustomizationEntity).value as MutableList<BannerResponseX.DataBean>
                val clp = StaggeredGridLayoutManager.LayoutParams(
                    StaggeredGridLayoutManager.LayoutParams.MATCH_PARENT,
                    StaggeredGridLayoutManager.LayoutParams.WRAP_CONTENT
                )
                clp.isFullSpan = true
                holder.itemView.layoutParams = clp
                (holder.itemView as ExclusiveCustomizationBannerView).setBindView(bannerDatas)
            }
            is MarketImageViewHolder->{
                val clp = StaggeredGridLayoutManager.LayoutParams(
                    StaggeredGridLayoutManager.LayoutParams.MATCH_PARENT,
                    StaggeredGridLayoutManager.LayoutParams.WRAP_CONTENT
                )
                clp.isFullSpan = true
                holder.itemView.layoutParams = clp
                (holder.itemView as ExclusiveCustomizationImageView).setBindView(mDatas[position] as ExclusiveGoodsEntity)
            }
            is BookViewHolder->   (holder.itemView as ExclusiveCustomizationGoodsView).setBindView(mDatas[position] as ExclusiveGoodsEntity)

        }
    }

    override fun getItemCount() = mDatas.size



    override fun getItemViewType(position: Int): Int {
        return when (val itemData = mDatas[position]) {
            is ExclusiveCustomizationEntity -> itemData.type
            is ExclusiveGoodsEntity -> if (itemData.cardType == ExclusiveCardType.LARGE_CARDS.name)
                ItemType.TYPE_ITEM_MARKET_IMAGE.type else ItemType.TYPE_ITEM_GOODS.type
            else -> ItemType.TYPE_ITEM_GOODS.type
        }
    }


    fun setData(datas: ArrayList<Any>) {
        mDatas.clear()
        mDatas.addAll(datas)
        notifyDataSetChanged()
    }


    fun addData(datas: ArrayList<Any>) {
        var startPos = 0
        if (mDatas.size >= 1){
            startPos  = mDatas.size-1
        }
        mDatas.addAll(datas)
        notifyItemRangeChanged(startPos,datas.size)
    }


    /**
     * banner
     */
    inner class BannerViewHolder(bannerView: ExclusiveCustomizationBannerView) :
        RecyclerView.ViewHolder(bannerView)


    /**
     * 商品
     */
    inner class BookViewHolder(goodsView: ExclusiveCustomizationGoodsView) :
        RecyclerView.ViewHolder(goodsView)

    /**
     * 营销图
     */
    inner class MarketImageViewHolder(imageView: ExclusiveCustomizationImageView) :
        RecyclerView.ViewHolder(imageView)


    enum class ItemType(val type: Int, val value: String) {
        TYPE_ITEM_BANNER(2, "banner"),
        TYPE_ITEM_GOODS(3, "商品"),
        TYPE_ITEM_MARKET_IMAGE(4, "营销图")
    }


}