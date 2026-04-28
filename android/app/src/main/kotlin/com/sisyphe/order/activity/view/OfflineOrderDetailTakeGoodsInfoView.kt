package com.sisyphe.order.activity.view

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.gaea.entity.OrderType
import com.sisyphe.gaea.pojo.order.response.OfflineOrderDetailResponse
import com.sisyphe.gaea.pojo.order.response.OrderStatus
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibOrderLayoutOfflineOrderDetailTakeGoodsInfoBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * 线下订单详情提货信息
 */
@AndroidEntryPoint
class OfflineOrderDetailTakeGoodsInfoView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibOrderLayoutOfflineOrderDetailTakeGoodsInfoBinding.inflate(LayoutInflater.from(context), this, true)

    fun setData(offlineOrderDetailEntity: OfflineOrderDetailResponse.OfflineOrderDetailEntity) {
        initView(offlineOrderDetailEntity)
        initData(offlineOrderDetailEntity)
    }

    private fun initView(entity: OfflineOrderDetailResponse.OfflineOrderDetailEntity) {
        visibility = if (entity.getOrderType() == OrderType.PRE_SALE_SELF_PICKUP &&
                entity.orderStatus != OrderStatus.TRADE_CANCELED &&
                entity.orderStatus != OrderStatus.REFUNDING
        ) {
            /* 预售自提&&非交易取消&&退款中 */
            View.VISIBLE
        } else {
            View.GONE
        }
    }

    @SuppressLint("SetTextI18n")
    private fun initData(entity: OfflineOrderDetailResponse.OfflineOrderDetailEntity) {
        if (entity.getOrderType() != OrderType.PRE_SALE_SELF_PICKUP)
            return
        // 提货方式
        binding.libOrderLayoutOfflineOrderDetailTakeGoodsInfoMode.apply {
            text = "到店自提"
        }
        // 店铺名称
        binding.libOrderLayoutOfflineOrderDetailTakeGoodsInfoStore.apply {
            text = entity.storeInfoEntity?.showName
        }
        // 营业时间
        binding.libOrderLayoutOfflineOrderDetailTakeGoodsInfoOpeningHours.apply {
            text = "${entity.storeInfoEntity?.businessStart} - ${entity.storeInfoEntity?.businessEnd}"
        }
        // 联系电话
        binding.libOrderLayoutOfflineOrderDetailTakeGoodsInfoPhone.apply {
            text = entity.storeInfoEntity?.showPhone
        }
        // 支付时间
        binding.libOrderLayoutOfflineOrderDetailTakeGoodsInfoPayTimeGroup.apply {
            visibility = if (entity.orderStatus == OrderStatus.WAIT_PAY_BALANCE ||
                entity.orderStatus == OrderStatus.WAIT_DELIVER ||
                entity.orderStatus == OrderStatus.TRADE_SUCCEED
            ) {
                /* 待付尾款||待收货||已完成 */
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        binding.libOrderLayoutOfflineOrderDetailTakeGoodsInfoPayTimeTitle.apply {
            text = when (entity.orderStatus) {
                OrderStatus.WAIT_PAY_BALANCE -> {
                    /* 待付尾款 */
                    "支付尾款并提货时间："
                }
                OrderStatus.WAIT_DELIVER -> {
                    /* 待收货 */
                    "可提货时间："
                }
                else -> {
                    "提货时间："
                }
            }
        }
        binding.libOrderLayoutOfflineOrderDetailTakeGoodsInfoPayTime.apply {
            text = when (entity.orderStatus) {
                OrderStatus.WAIT_PAY_BALANCE,
                OrderStatus.WAIT_DELIVER -> {
                    /* 待付尾款, 待收货 */
                    "${entity.pickupStartTime} 至 ${entity.pickupEndTime}"
                }
                else -> {
                    entity.finishTime
                }
            }
            if (entity.orderStatus == OrderStatus.TRADE_SUCCEED) {
                /* 已完成 */
                val mLayoutParams = layoutParams as LayoutParams
                mLayoutParams.startToStart = LayoutParams.UNSET
                mLayoutParams.topToBottom = LayoutParams.UNSET
                mLayoutParams.startToEnd = binding.libOrderLayoutOfflineOrderDetailTakeGoodsInfoPayTimeTitle.id
                mLayoutParams.topToTop = binding.libOrderLayoutOfflineOrderDetailTakeGoodsInfoPayTimeTitle.id
                mLayoutParams.endToEnd = LayoutParams.PARENT_ID
                layoutParams = mLayoutParams
            }
        }
    }
}