package com.sisyphe.search.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.databinding.LibFrameworkSearchActivityPressProductItemBinding
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.view.GoodsListVerticalItemView
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.toolkit.toast
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

class SearchResultProductAdapter @Inject constructor(@ActivityContext val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var sourceName: String = ""

    var categoryCode: String = ""
    private var arrayList: MutableList<GoodsEntity?> = mutableListOf()
    private var mItemClickListener: ItemClickListener? = null

    // 2角落好书页 3新书上架页 4限时特惠页
    var productCode: Int = 0

    /**
     * 是否显示营销活动
     */
    private var isShowGoodsActivity = true

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LibFrameworkSearchActivityPressProductItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int = arrayList.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (arrayList.size <= position) {
            return
        }
        val productInfoBean = arrayList[position] as GoodsEntity
        if (holder is Holder) {

            holder.binding.libFrameworkSearchActivityPressProductItem.apply {
                setIsShowActivity(isShowGoodsActivity)
                setIsShowAdv(true)
                setIsShowOperateTag(true)
                setIsShowSpecialTag(true)
                setData(productInfoBean)
                sourceName = this@SearchResultProductAdapter.sourceName
                setClickBlock { type, entity ->
                    when (type) {
                        GoodsListVerticalItemView.ClickType.TYPE_GO_DETAIL -> {
                            jumpGoodsDetails(
                                spuCode = entity.spuCode,
                                sourceFrom = sourceName
                            )
                        }

                        GoodsListVerticalItemView.ClickType.TYPE_ADD_CART -> {
                            if (LoginJumpUtils.isLoginJump(context, true)) {
                                if (entity.ifExpired == true) {
                                    context.toast("商品已下架")
                                } else {
                                    mItemClickListener?.onAddCart(entity.spuType, entity.spuCode)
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

    interface ItemClickListener {
        fun onAddCart(spuType: Int, spuCode: String)
    }

    inner class Holder(val binding: LibFrameworkSearchActivityPressProductItemBinding) : RecyclerView.ViewHolder(binding.root)
}