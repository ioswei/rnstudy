package com.sisyphe.market.activity.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.view.GoodsListVerticalItemView
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.databinding.LibMarketAdapterOtherVersionBookListBinding
import com.sisyphe.toolkit.toast

/**
 * 图书其它版本信息
 */
class OtherVersionBookListAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var items = mutableListOf<GoodsEntity>()

    private var clickBlock: ((GoodsEntity) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibMarketAdapterOtherVersionBookListBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if (holder is MyViewHolder) {
            holder.binding.libMarketAdapterOtherVersionBookListContent.apply {
                setIsShowVersion(true)
                setData(item)
                setClickBlock { clickType, goodsEntity ->
                    when (clickType) {
                        GoodsListVerticalItemView.ClickType.TYPE_GO_DETAIL -> {
                            jumpGoodsDetails(
                                spuCode = goodsEntity.spuCode,
                                sourceFrom = sourceName,
                                isGift = 1 == goodsEntity.openSearch
                            )
                        }

                        GoodsListVerticalItemView.ClickType.TYPE_ADD_CART -> {
                            if (LoginJumpUtils.isLoginJump(context, true)) {
                                if (goodsEntity.ifExpired == true) {
                                    context.toast("商品已下架")
                                } else {
                                    clickBlock?.invoke(goodsEntity)
                                }
                            }
                        }
                    }
                    false
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: MutableList<GoodsEntity>) {
        items.apply {
            clear()
            addAll(data)
        }
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateData(data: MutableList<GoodsEntity>) {
        items.apply {
            addAll(data)
        }
        notifyDataSetChanged()
    }

    fun setClickBlock(clickBlock: ((GoodsEntity) -> Unit)) {
        this.clickBlock = clickBlock
    }

    inner class MyViewHolder(val binding: LibMarketAdapterOtherVersionBookListBinding) : RecyclerView.ViewHolder(binding.root)
}