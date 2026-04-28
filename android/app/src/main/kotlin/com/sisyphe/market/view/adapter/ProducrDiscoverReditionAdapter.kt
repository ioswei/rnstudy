package com.sisyphe.market.view.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.databinding.LibMarketAdapterProductDiscoverReditionBinding

/**
 * 商品详情-发现-其他版本适配器
 */
class ProducrDiscoverReditionAdapter(context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val mDatas = mutableListOf<GoodsEntity>()


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return ViewHolder(LibMarketAdapterProductDiscoverReditionBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = mDatas[position]
        if (holder is ViewHolder) {
            item.run {
                holder.binding.libMarketAdapterProductDiscoverReditionCover.setImageUrl(url = appImgUrl, spuType = spuType)
                holder.binding.libMarketAdapterProductDiscoverReditionPress.text = pressName
                holder.binding.libMarketAdapterProductDiscoverReditionTime.text = pressPublishDate
                holder.binding.root.setRepeatClickListener {
                    //进入图书详情
                    jumpGoodsDetails(
                        spuCode = spuCode,
                        sourceFrom = "商品发现页",
                        isGift = 1 == openSearch
                    )
                    track(item, position)
                }
            }

        }
    }

    /**
     * 埋点
     */
    private fun track(entity: GoodsEntity, pos: Int) {
        var authorCode = ""
        var authorName = ""
        entity.authorAdapter.forEachIndexed { index, authorBean ->
            authorCode += authorBean.authorCode
            authorName += authorBean.authorName
            if (entity.authorAdapter.size > 1 && index < (entity.authorAdapter.size - 1)) {
                authorCode += "|"
                authorName += "|"
            }
        }
    }

    override fun getItemCount() = mDatas.size


    fun setData(datas: MutableList<GoodsEntity>) {
        mDatas.clear()
        mDatas.addAll(datas)
        notifyDataSetChanged()
    }


    inner class ViewHolder(val binding: LibMarketAdapterProductDiscoverReditionBinding) : RecyclerView.ViewHolder(binding.root)
}