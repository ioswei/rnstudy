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
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.toast
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

class ProductCategoryListAdapter @Inject constructor(
    @ActivityContext val context: Context,
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var isCultural: Boolean? = false
    var sourceName: String = ""

    var categoryCode: String = ""

    /**
     * 是否显示去兑换
     */
    private var isShowToExchange: Boolean = false
    private var arrayList: MutableList<GoodsEntity?> = mutableListOf()
    private var mItemClickListener: ItemClickListener? = null

    // 2角落好书页 3新书上架页 4限时特惠页
    var productCode: Int = 0

    /**
     * 是否显示营销活动
     */
    var isShowGoodsActivity = true

    /**
     * 列表展示样式
     * 1：商城分类-分类详情；0：其他
     */
    var showStyle = 0

    fun setCulturalStyle(isCultural: Boolean) {
        this.isCultural = isCultural
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(
            LibMarketActivityProductItemBinding.inflate(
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
        val productInfoBean = arrayList[position] as GoodsEntity
        if (holder is Holder) {
            holder.binding.libMarketActivityProductItem.apply {
                setIsShowActivity(isShowGoodsActivity)
                setIsShowAdv(true)
                setIsShowToExchange(isShowToExchange)
                // 商品分类列表商品列表 1、运营标签处理（标签已处理）2、特色标签处理（特色标签已处理）
                setIsShowOperateTag(true)
                setIsShowSpecialTag(true)
                setIsShowPresale(false)

                if (showStyle == 1) {
                    if (productInfoBean.spuType != 3) {
                        setCustom(true, 88.px(), 2.px())
                    } else {
                        setCulturalStyle(true)
                        setCustom(true, 128.px(), 8.px())
                    }
                }

                setData(productInfoBean)
                sourceName = this@ProductCategoryListAdapter.sourceName
                setClickBlock { type, entity ->
                    when (type) {
                        GoodsListVerticalItemView.ClickType.TYPE_GO_DETAIL -> {
                            if (!entity.isCombo) {
                                jumpGoodsDetails(
                                    spuCode = entity.spuCode,
                                    sourceFrom = sourceName,
                                    isGift = 1 == entity.openSearch
                                )
                            }
                        }

                        GoodsListVerticalItemView.ClickType.TYPE_ADD_CART -> {
                            if (LoginJumpUtils.isLoginJump(context, true)) {
                                if (entity.ifExpired == true) {
                                    context.toast("商品已下架")
                                } else {
                                    mItemClickListener?.onAddCart(entity.spuType, entity.spuCode, entity)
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

    @SuppressLint("NotifyDataSetChanged")
    fun addData(list: MutableList<GoodsEntity>) {
        arrayList.addAll(list)
        notifyDataSetChanged()
    }

    fun setOnAddCartClickListener(listener: ItemClickListener) {
        mItemClickListener = listener
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setIsShowToExchange(isShowToExchange: Boolean) {
        this.isShowToExchange = isShowToExchange
        notifyDataSetChanged()
    }

    interface ItemClickListener {
        fun onAddCart(spuType: Int, spuCode: String, goodsEntity: GoodsEntity? = null)
    }

    inner class Holder(val binding: LibMarketActivityProductItemBinding) :
        RecyclerView.ViewHolder(binding.root)
}