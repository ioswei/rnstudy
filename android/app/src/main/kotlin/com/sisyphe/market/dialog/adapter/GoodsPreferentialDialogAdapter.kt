package com.sisyphe.market.dialog.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.CouponView
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.mobile.databinding.LibMarketAdapterGoodsPreferentialConditionBinding
import com.sisyphe.mobile.databinding.LibMarketAdapterGoodsPreferentialCouponBinding
import com.sisyphe.mobile.databinding.LibMarketAdapterGoodsPreferentialTitleBinding

/**
 * 商品活动列表dialog
 */
class GoodsPreferentialDialogAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<Any>()
    private var clickBlock: ((ClickType, GoodsActivityEntity) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            ItemType.TYPE_COUPON.value -> {
                CouponViewHolder(LibMarketAdapterGoodsPreferentialCouponBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }
            ItemType.TYPE_CONDITION.value -> {
                ConditionViewHolder(LibMarketAdapterGoodsPreferentialConditionBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }
            else -> {
                TitleViewHolder(LibMarketAdapterGoodsPreferentialTitleBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        when (holder) {
            is TitleViewHolder -> {
                if (item is String) {
                    holder.binding.libMarketAdapterGoodsPreferentialTitleContent.apply {
                        text = item
                    }
                }
            }
            is CouponViewHolder -> {
                if (item is GoodsActivityEntity) {
                    holder.binding.libMarketAdapterGoodsPreferentialCouponCard.apply {
                        setData(item)
                        setBlock { clickType, entity ->
                            if (entity is GoodsActivityEntity) {
                                when (clickType) {
                                    CouponView.ClickType.TYPE_DETAIL -> {
                                        clickBlock?.invoke(ClickType.TYPE_DETAIL, entity)
                                    }
                                    CouponView.ClickType.TYPE_RECEIVE -> {
                                        clickBlock?.invoke(ClickType.TYPE_RECEIVE, entity)
                                    }
                                    else -> {}
                                }
                            }
                        }
                    }
                }
            }
            is ConditionViewHolder -> {
                if (item is GoodsActivityEntity) {
                    holder.binding.libMarketAdapterGoodsPreferentialConditionName.apply {
                        text = item.visibleName
                    }
                    holder.binding.libMarketAdapterGoodsPreferentialConditionType.apply {
                        text = item.activityCategoryName
                    }
                    holder.binding.root.setRepeatClickListener {
                        clickBlock?.invoke(ClickType.TYPE_DETAIL, item)
                    }
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun getItemViewType(position: Int): Int {
        val item = items[position]
        return if (item is GoodsActivityEntity) {
            if (item.activityType == "COUPON") {
                ItemType.TYPE_COUPON.value
            } else {
                ItemType.TYPE_CONDITION.value
            }
        } else {
            ItemType.TYPE_TITLE.value
        }
    }

    inner class TitleViewHolder(val binding: LibMarketAdapterGoodsPreferentialTitleBinding) : RecyclerView.ViewHolder(binding.root)

    inner class CouponViewHolder(val binding: LibMarketAdapterGoodsPreferentialCouponBinding) : RecyclerView.ViewHolder(binding.root)

    inner class ConditionViewHolder(val binding: LibMarketAdapterGoodsPreferentialConditionBinding) : RecyclerView.ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: MutableList<Any>) {
        items.clear()
        if (data.size > 0) {
            items.addAll(data)
        }
        notifyDataSetChanged()
    }

    fun seiBlock(block: ((ClickType, GoodsActivityEntity) -> Unit)? = null) {
        clickBlock = block
    }

    /**
     * 设置领取状态
     */
    @SuppressLint("NotifyDataSetChanged")
    fun setReceiveState(goodsActivityEntity: GoodsActivityEntity) {
        items.find { entity -> entity is GoodsActivityEntity && entity.activityCode == goodsActivityEntity.activityCode }.let {
            if (it is GoodsActivityEntity) {
                it.receive = true
                it.timeText = goodsActivityEntity.timeText
                it.couponInfoCode = goodsActivityEntity.couponInfoCode
            }
        }
        notifyDataSetChanged()
    }

    enum class ItemType(val value: Int, val describe: String) {
        TYPE_TITLE(0, "标题"),
        TYPE_COUPON(1, "券活动"),
        TYPE_CONDITION(2, "条件活动"),
    }

    enum class ClickType(val value: Int, val describe: String) {
        TYPE_RECEIVE(0, "领取优惠券"),
        TYPE_DETAIL(1, "进入详情"),
    }
}