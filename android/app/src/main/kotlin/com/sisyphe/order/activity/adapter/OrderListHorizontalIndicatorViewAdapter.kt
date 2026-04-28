package com.sisyphe.order.activity.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibOrderAdapterBookDetailHorizontalIndicatorBinding
import com.sisyphe.toolkit.roundPx
import javax.inject.Inject

/**
 * 订单指示器
 */
class OrderListHorizontalIndicatorViewAdapter @Inject constructor() : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val arrayList = arrayListOf<OrderHorizontalIndicatorEntity>()

    private var onItemClick: (Int, OrderHorizontalIndicatorEntity) -> Unit = { _, _ -> }

    private var onRenderListener: (Int, OrderHorizontalIndicatorEntity) -> Unit = { _, _ -> }

    private var itemWidth = 72.roundPx()

    fun setOnItemClickListener(onItemClick: (Int, OrderHorizontalIndicatorEntity) -> Unit) {
        this.onItemClick = onItemClick
    }

    fun setOnRenderListener(onRenderListener: (Int, OrderHorizontalIndicatorEntity) -> Unit) {
        this.onRenderListener = onRenderListener
    }

    fun setItemWidth(itemWidth: Int) {
        this.itemWidth = itemWidth
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LibOrderAdapterBookDetailHorizontalIndicatorBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is Holder) {
            val bean = arrayList[position]
            holder.binding.libOrderAdapterBookDetailHorizontalIndicatorTitle.text = String.format("%s", bean.name)

            if (bean.isSelect) {
                holder.binding.libOrderAdapterBookDetailHorizontalIndicatorTitle.apply {
                    setBackgroundResource(R.drawable.lib_order_adapter_book_detail_horizontal_indicator_ic_bg_select)
                    setTextColor(Color.parseColor("#046626"))
                }
            } else {
                holder.binding.libOrderAdapterBookDetailHorizontalIndicatorTitle.apply {
                    setBackgroundResource(R.drawable.lib_order_adapter_book_detail_horizontal_indicator_ic_bg_unselect)
                    setTextColor(Color.parseColor("#7a7a7a"))
                }
            }

            holder.binding.root.layoutParams = ConstraintLayout.LayoutParams(itemWidth, 28.roundPx()).apply {
                leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID
                rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
                topToTop = ConstraintLayout.LayoutParams.PARENT_ID

                setMargins(0, 12.roundPx(), 0, 0)
            }

            holder.binding.root.setRepeatClickListener {
                if (!bean.isSelect) {
                    selectItem(position)
                    onItemClick(position, bean)
                }
            }
        }
    }

    inner class Holder(val binding: LibOrderAdapterBookDetailHorizontalIndicatorBinding) : RecyclerView.ViewHolder(binding.root)

    fun insert(arrayList: ArrayList<OrderHorizontalIndicatorEntity>) {
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        notifyItemRangeChanged(0, this.arrayList.size)

        this.arrayList.forEachIndexed { index, bookDetailHorizontalIndicatorEntity ->
            if (bookDetailHorizontalIndicatorEntity.isSelect) {
                selectItem(index)
                onRenderListener(index, bookDetailHorizontalIndicatorEntity)
            }
        }
    }

    private fun selectItem(position: Int) {
        this.arrayList.filter { it.isSelect }.forEach { it.isSelect = false }

        if (position <= this.arrayList.size - 1) {
            /* 防止数组越界 */
            this.arrayList[position].isSelect = true
        }

        notifyItemRangeChanged(0, this.arrayList.size)
    }

    data class OrderHorizontalIndicatorEntity(
        var id: Int = 0,
        val name: String = "",
        @Transient
        var isSelect: Boolean = false
    )
}