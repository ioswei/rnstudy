package com.sisyphe.order.activity.shopping.adapter

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.response.ConfirmOrderMoneyResponseX
import com.sisyphe.mobile.databinding.LibOrderAdapterDiscountBuyBinding
import com.sisyphe.toolkit.BigDecimalUtils
import javax.inject.Inject

/**
 * 订单确认-优惠购
 */
class ConfirmOrderDiscountBuyAdapter @Inject constructor() : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<ConfirmOrderMoneyResponseX.ReplacementGoodsEntity>()

    private var clickBlock: ((ClickType, ConfirmOrderMoneyResponseX.ReplacementGoodsEntity?, MutableList<ConfirmOrderMoneyResponseX.ReplacementGoodsEntity>?) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibOrderAdapterDiscountBuyBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if (holder is MyViewHolder) {
            holder.bindData(item)
        }
    }

    inner class MyViewHolder(val binding: LibOrderAdapterDiscountBuyBinding) : RecyclerView.ViewHolder(binding.root) {
        private var data: ConfirmOrderMoneyResponseX.ReplacementGoodsEntity? = null
        fun bindData(item: ConfirmOrderMoneyResponseX.ReplacementGoodsEntity) {
            reductionData()
            data = item
            binding.libOrderAdapterDiscountBuyCover.apply {
                setImageUrl(
                    url = item.imgUrl,
                    localDrawableRes = null,
                    spuType = item.spuType ?: 1
                )
                setShowStyleOne(item.spuType ?: 1)
            }
            binding.libOrderAdapterDiscountBuyName.apply {
                text = item.skuName
            }
            binding.libOrderAdapterDiscountBuyPriceOne.apply {
                text = BigDecimalUtils.round(item.discount.toString(), 2)
            }
            binding.libOrderAdapterDiscountBuyBg.apply {
                isSelected = (item.quantity > 0u)
            }
            binding.libOrderAdapterDiscountBuyPriceTwo.apply {
                text = "￥${BigDecimalUtils.round(item.price.toString(), 2)}"
                visibility = if (item.discount >= item.price) {
                    View.INVISIBLE
                } else {
                    View.VISIBLE
                }
                paint.flags = Paint.STRIKE_THRU_TEXT_FLAG or Paint.ANTI_ALIAS_FLAG
            }
            binding.libOrderAdapterDiscountBuyCountReduce.apply {
                visibility = if (item.quantity > 0u) View.VISIBLE else View.GONE
                setRepeatClickListener {
                    reductionData()
                    item.newQuantity = item.quantity.toInt() - 1
                    clickBlock?.invoke(ClickType.CLICK_REDUCE, item, items)
                }
            }
            binding.libOrderAdapterDiscountBuyCount.apply {
                text = item.quantity.toString()
                visibility = if (item.quantity > 0u) View.VISIBLE else View.GONE
            }
            binding.libOrderAdapterDiscountBuyCountAdd.apply {
                isSelected = if (item.quantity.toInt() >= item.stock) {
                    false
                } else {
                    item.addCommand
                }
                setRepeatClickListener {
                    reductionData()
                    item.newQuantity = item.quantity.toInt() + 1
                    clickBlock?.invoke(ClickType.CLICK_ADD, item, items)
                }
            }

            binding.root.setRepeatClickListener {
                clickBlock?.invoke(ClickType.CLICK_ROOT, item, null)
            }
        }
    }

    fun setData(data: MutableList<ConfirmOrderMoneyResponseX.ReplacementGoodsEntity>) {
        items.apply {
            clear()
            addAll(data)
        }
        notifyDataSetChanged()
    }

    /**
     * 还原数据
     */
    fun reductionData() {
        items.forEach { data ->
            data.newQuantity = -1
        }
    }

    fun setClickBlock(clickBlock: ((ClickType, ConfirmOrderMoneyResponseX.ReplacementGoodsEntity?, MutableList<ConfirmOrderMoneyResponseX.ReplacementGoodsEntity>?) -> Unit)) {
        this.clickBlock = clickBlock
    }

    enum class ClickType {
        /**
         * 加数量
         */
        CLICK_ADD,

        /**
         * 减数量
         */
        CLICK_REDUCE,

        /**
         * 点击商品
         */
        CLICK_ROOT,
    }
}