package com.sisyphe.market.activity.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.view.GoodsListVerticalItemView
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.databinding.LibMarketActivityProductItemBinding
import com.sisyphe.toolkit.toast
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

/**
 * 商品分组适配器
 */
class ProductGroupListAdapter @Inject constructor(@ActivityContext val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var sourceName: String = ""

    var categoryCode: String = ""
    private var arrayList: MutableList<GoodsEntity?> = mutableListOf()
    private var mItemClickListener: ItemClickListener? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LibMarketActivityProductItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int = arrayList.size

    @SuppressLint("SetTextI18n", "UseCompatLoadingForDrawables")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (arrayList.size <= position) {
            return
        }
        val productInfoBean = arrayList[position] as GoodsEntity
        if (holder is Holder) {
            holder.binding.libMarketActivityProductItem.apply {
                setIsShowAdv(true)
                setIsShowOperateTag(true)
                setIsShowSpecialTag(true)
                setShowCulturalStyle(productInfoBean.styleType == 2)
                setData(productInfoBean)
                sourceName = this@ProductGroupListAdapter.sourceName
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
                                    mItemClickListener?.onAddCart(goodsEntity.spuType, goodsEntity.spuCode)
                                }
                            }
                        }
                    }
                    false
                }
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setData(list: MutableList<GoodsEntity>? = null) {
        arrayList.clear()
        list?.let {
            arrayList.addAll(it)
        }
        notifyDataSetChanged()
    }

    fun addData(list: MutableList<GoodsEntity>) {
        val positionStart = arrayList.size
        arrayList.addAll(list)
        notifyItemRangeChanged(positionStart, list.size)
    }

    fun setOnAddCartClickListener(listener: ItemClickListener) {
        mItemClickListener = listener
    }

    interface ItemClickListener {
        fun onAddCart(spuType: Int, spuCode: String)
    }

    inner class Holder(val binding: LibMarketActivityProductItemBinding) : RecyclerView.ViewHolder(binding.root)
}