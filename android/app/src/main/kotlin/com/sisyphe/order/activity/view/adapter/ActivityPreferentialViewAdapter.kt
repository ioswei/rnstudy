package com.sisyphe.order.activity.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibOrderAdapterActivityPreferentialViewBinding

/**
 * 选择优惠活动-活动列表
 */
class ActivityPreferentialViewAdapter(val clickBlock: ((Int, GoodsActivityEntity) -> Unit)? = null) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<GoodsActivityEntity>()

    private var mActivityCode: String = ""

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibOrderAdapterActivityPreferentialViewBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if (holder is MyViewHolder) {
            holder.binding.libOrderAdapterActivityPreferentialType.text = item.activityCategoryName
            holder.binding.libOrderAdapterActivityPreferentialName.text = if (item.conditionActivityType == "EXCHANGE_PURCHASE") {
                "${item.visibleName}（可在购物车参与换购 活动）"
            } else {
                item.visibleName
            }
            val selectResources = when (item.localActivityStatus) {
                0 -> R.drawable.lib_order_shopping_cart_ic_check_selected_normal
                1 -> R.drawable.lib_order_shopping_cart_ic_check_green_selected
                else -> R.drawable.lib_order_shopping_cart_ic_check_selected_disable
            }

            holder.binding.libOrderAdapterActivityPreferentialSelect.setImageResource(selectResources)

            holder.binding.root.setRepeatClickListener {
                clickPosition(position)
            }
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    /**
     * 点击选中
     */
    private fun clickPosition(position: Int) {
        for (i in 0 until items.size) {
            items[i].localActivityStatus = if (position == i) {
                clickBlock?.invoke(position, items[position])
                1
            } else {
                0
            }
        }
        notifyDataSetChanged()
    }

    private fun setDefaultSelect() {
        for (i in 0 until items.size) {
            items[i].localActivityStatus = if (items[i].activityCode == mActivityCode) {
                1
            } else {
                0
            }
        }
        notifyDataSetChanged()
    }

    fun setActivityCode(activityCode: String) {
        mActivityCode = activityCode
    }

    fun setData(data: MutableList<GoodsActivityEntity>) {
        items.apply {
            clear()
            addAll(data)
        }
        // 设置默认第一个选中，过滤第一个时换购的情况
        setDefaultSelect()
    }

    /**
     * 获取选中活动角标
     */
    fun getSelActivityPosition(): Int? {
        var selectPosition: Int? = null
        items.filterIndexed { index, goodsActivityEntity ->
            if (goodsActivityEntity.activityCode == this.mActivityCode) {
                selectPosition = index
            }
            goodsActivityEntity.activityCode == this.mActivityCode
        }
        return selectPosition
    }

    inner class MyViewHolder(val binding: LibOrderAdapterActivityPreferentialViewBinding) : RecyclerView.ViewHolder(binding.root)
}