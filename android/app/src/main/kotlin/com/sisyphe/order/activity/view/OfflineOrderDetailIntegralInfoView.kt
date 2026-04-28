package com.sisyphe.order.activity.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.gaea.entity.OrderType
import com.sisyphe.gaea.pojo.order.response.OfflineOrderDetailResponse
import com.sisyphe.gaea.pojo.order.response.OrderStatus
import com.sisyphe.mobile.databinding.LibOrderLayoutOfflineOrderDetailIntegralInfoBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * 线下订单详情积分信息控件
 */
@AndroidEntryPoint
class OfflineOrderDetailIntegralInfoView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibOrderLayoutOfflineOrderDetailIntegralInfoBinding.inflate(LayoutInflater.from(context), this, true)

    fun setData(offlineOrderDetailEntity: OfflineOrderDetailResponse.OfflineOrderDetailEntity) {
        initView(offlineOrderDetailEntity)
        initData(offlineOrderDetailEntity)
    }

    private fun initView(entity: OfflineOrderDetailResponse.OfflineOrderDetailEntity) {
        visibility = if (entity.getOrderType() == OrderType.PRE_SALE_SELF_PICKUP) {
            if (entity.orderStatus == OrderStatus.WAIT_PAY ||
                (entity.orderStatus == OrderStatus.TRADE_CANCELED && entity.depositRealAmount <= 0)
            ) {
                /* 待付款||(已取消&&未付订金) */
                View.GONE
            } else {
                View.VISIBLE
            }
        } else {
            View.VISIBLE
        }
    }

    private fun initData(entity: OfflineOrderDetailResponse.OfflineOrderDetailEntity) {
        /* 积分 */
        binding.libOrderLayoutOfflineOrderDetailIntegralExplain.text = String.format("%s", entity.integralShowMark)
        binding.libOrderLayoutOfflineOrderDetailIntegral.text = String.format("+ %.2f", entity.predictIntegral)
    }
}