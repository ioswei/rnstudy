package com.sisyphe.market.activity.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.view.GoodsListHorizontalItemView
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.databinding.LibMarketActivityProductHorizontalItemBinding
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.toast
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

/**
 * 新书速递适配器
 */
class ProductGridCategoryListAdapter @Inject constructor(@ActivityContext private val context: Context) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var sourceName: String = "商城页"

    private val mItems = mutableListOf<GoodsEntity>()

    private var mItemClickListener: ProductCategoryListAdapter.ItemClickListener? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {

        return ViewHolder(
            LibMarketActivityProductHorizontalItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return mItems.size
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (position >= mItems.size) {
            return
        }

        if (holder is ViewHolder) {
            val item = mItems[position]
            holder.binding.libMarketActivityProductGridItem.apply {
                isShowSpecialTag(true)
                isShowPresace(true)
                isShowNewTime(false)
                isShowAddCart(true)
                setShadowModel(0)

                val width = (screenWidth - (9 * 3 + 16).px()) / 3
                val ratio = 120f / 80f
                setWidthWeight(
                    width, if (item.spuType != 3) {
                        (width * ratio - 9.px())
                    } else {
                        width
                    }
                )

                //设置圆角（需要放在setData之前）
                setRadius(
                    if (item.spuType == 3) {
                        6.px()
                    } else {
                        0f
                    }
                )
                if (item.spuType == 3) {
                    setShadow(isLeft = true, isTop = true, isRight = true, isBottom = true)
                } else {
                    setShadow(isLeft = false, isTop = false, isRight = true, isBottom = true)
                }


                setData(item)

                setClickBlock { type, entity ->
                    when (type) {
                        GoodsListHorizontalItemView.ClickType.TYPE_GO_DETAIL -> {
                            jumpGoodsDetails(
                                spuCode = entity.spuCode,
                                sourceFrom = sourceName,
                                isGift = 1 == entity.openSearch
                            )
                        }

                        GoodsListHorizontalItemView.ClickType.TYPE_ADD_CART -> {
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

    override fun getItemViewType(position: Int): Int {
        return position
    }

    /**
     * 初始数据（会清楚列表数据，重新加入新的数据）
     */
    @SuppressLint("NotifyDataSetChanged")
    fun setData(list: MutableList<GoodsEntity>? = null) {
        mItems.clear()
        list?.let {
            mItems.addAll(it)
        }
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun addData(list: MutableList<GoodsEntity>) {
        mItems.addAll(list)
        notifyDataSetChanged()
    }

    fun setOnAddCartClickListener(listener: ProductCategoryListAdapter.ItemClickListener) {
        mItemClickListener = listener
    }

    inner class ViewHolder(val binding: LibMarketActivityProductHorizontalItemBinding) :
        RecyclerView.ViewHolder(binding.root)
}