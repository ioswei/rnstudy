package com.sisyphe.order.activity.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.gaea.entity.OrderEntity
import com.sisyphe.order.activity.adapter.AfterSaleProcessAdapter
import com.sisyphe.mobile.databinding.LibOrderLayoutAfterSaleProcessBinding
import com.sisyphe.order.fragment.adapter.orderStatusNote

class AfterSaleProcessView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : RelativeLayout(context, attrs, defStyleAttr) {

    private val binding = LibOrderLayoutAfterSaleProcessBinding.inflate(LayoutInflater.from(context), this, true)

    /**
     * 设置订单状态
     *
     * @param orderEntity 订单
     * @param descriptionView
     * @param orderTimeView
     */
    fun setOrderStatus(orderEntity: OrderEntity, descriptionView: TextView, orderTimeView: TextView) {
        if (orderEntity.orderStatus == 3 ||
            orderEntity.orderStatus == 16 ||
            orderEntity.orderStatus == 19 ) {
            orderTimeView.visibility = View.VISIBLE
        }
        descriptionView.text = orderEntity.orderStatusShowMark ?: run {
            orderStatusNote(orderEntity)
        }
        val afterSaleProcessAdapter: AfterSaleProcessAdapter?
        val mLayoutManager: RecyclerView.LayoutManager?
        if (binding.libOrderLayoutAfterSaleProcess.adapter == null) {
            afterSaleProcessAdapter = AfterSaleProcessAdapter()
            mLayoutManager = LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)
            binding.libOrderLayoutAfterSaleProcess.apply {
                adapter = afterSaleProcessAdapter
                layoutManager = mLayoutManager
            }
        } else {
            afterSaleProcessAdapter = binding.libOrderLayoutAfterSaleProcess.adapter as AfterSaleProcessAdapter?
        }
        afterSaleProcessAdapter?.insertData(orderEntity.orderNodes)
    }
}