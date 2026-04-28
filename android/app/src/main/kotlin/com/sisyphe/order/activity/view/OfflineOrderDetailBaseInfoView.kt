package com.sisyphe.order.activity.view

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.FragmentManager
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.OrderType
import com.sisyphe.gaea.pojo.order.response.OfflineOrderDetailResponse
import com.sisyphe.gaea.pojo.order.response.OrderStatus
import com.sisyphe.order.activity.dialog.OfflineOrderCodeDialog
import com.sisyphe.mobile.databinding.LibOrderLayoutOfflineOrderDetailBaseInfoBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * 线下订单详情基本信息
 */
@AndroidEntryPoint
class OfflineOrderDetailBaseInfoView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibOrderLayoutOfflineOrderDetailBaseInfoBinding.inflate(LayoutInflater.from(context), this, true)

    fun setData(offlineOrderDetailEntity: OfflineOrderDetailResponse.OfflineOrderDetailEntity, fm: FragmentManager) {
        initView(offlineOrderDetailEntity, fm)
        initData(offlineOrderDetailEntity)
    }

    private fun initView(entity: OfflineOrderDetailResponse.OfflineOrderDetailEntity, fm: FragmentManager) {
        /* 卡类型 */
        binding.libOrderLayoutOfflineOrderDetailBaseInfoCardTypeGroup.apply {
            visibility = if (
                entity.getOrderType() == OrderType.VIRTUAL_GOODS_TRADING
                && entity.askCardList.isNotEmpty()
            ) {
                VISIBLE
            } else {
                GONE
            }
        }
        /* 订单编码 */
        if (entity.orderStatus == OrderStatus.WAIT_PAY_BALANCE ||
            entity.orderStatus == OrderStatus.WAIT_DELIVER ||
            entity.orderStatus == OrderStatus.TRADE_SUCCEED
        ) {
            /* 待付尾款||待收货||已完成 */
            binding.libOrderLayoutOfflineOrderDetailBaseInfoCheckOutOrderCode.apply {
                setRepeatClickListener {
                    OfflineOrderCodeDialog(
                        orderCode = entity.orderCode,
                        orderCodeExplain = entity.orderCodeShowMark
                    ).open(fm)
                }
                setTextColor(Color.parseColor("#046626"))
            }
            binding.libOrderLayoutOfflineOrderDetailBaseInfoCheckOutOrderCodeIndicator.visibility = View.VISIBLE
        } else {
            binding.libOrderLayoutOfflineOrderDetailBaseInfoCheckOutOrderCode.apply {
                setRepeatClickListener {}
                setTextColor(Color.parseColor("#7A7A7A"))
            }
            binding.libOrderLayoutOfflineOrderDetailBaseInfoCheckOutOrderCodeIndicator.visibility = View.GONE
        }
        /* 支付时间 */
        binding.libOrderLayoutOfflineOrderDetailBaseInfoPayTimeGroup.apply {
            visibility = if (entity.getOrderType() == OrderType.PRE_SALE_SELF_PICKUP) {
                /* 预售自提 */
                if (entity.orderStatus == OrderStatus.WAIT_PAY_BALANCE ||
                    entity.orderStatus == OrderStatus.WAIT_DELIVER ||
                    entity.orderStatus == OrderStatus.REFUNDING ||
                    entity.orderStatus == OrderStatus.TRADE_SUCCEED ||
                    (entity.orderStatus == OrderStatus.TRADE_CANCELED && entity.depositRealAmount > 0)
                ) {
                    /* 待付尾款||待收货||已完成 */
                    View.VISIBLE
                } else {
                    View.GONE
                }
            } else {
                if (entity.payTime.isEmpty()) {
                    View.GONE
                } else {
                    View.VISIBLE
                }
            }
        }

    }

    private fun initData(entity: OfflineOrderDetailResponse.OfflineOrderDetailEntity) {
        /* 卡类型 */
        binding.libOrderLayoutOfflineOrderDetailBaseInfoCardType.apply {
            text = if (entity.askCardList.isNotEmpty()) {
                entity.askCardList[0].askCardTypeName
            } else {
                ""
            }
        }
        /* 订单编码 */
        binding.libOrderLayoutOfflineOrderDetailBaseInfoCheckOutOrderCode.apply {
            text = if (entity.orderStatus == OrderStatus.WAIT_PAY_BALANCE ||
                entity.orderStatus == OrderStatus.WAIT_DELIVER ||
                entity.orderStatus == OrderStatus.TRADE_SUCCEED
            ) {
                /* 待付尾款||待收货||已完成 */
                "查看订单编码"
            } else {
                entity.orderCode
            }
        }

        /* 下单时间 */
        binding.libOrderLayoutOfflineOrderDetailBaseInfoOrderTime.text = String.format("%s", entity.createTime)
        /* 支付时间 */
        binding.libOrderLayoutOfflineOrderDetailBaseInfoPayTime.text = String.format("%s", entity.payTime)
        binding.libOrderLayoutOfflineOrderDetailBaseInfoPayTimeTitle.apply {
            text = if (entity.getOrderType() == OrderType.PRE_SALE_SELF_PICKUP) {
                /* 预售自提 */
                when (entity.orderStatus) {
                    OrderStatus.WAIT_PAY_BALANCE,
                    OrderStatus.REFUNDING,
                    OrderStatus.TRADE_CANCELED -> {
                        /* 待付尾款,退款中,已取消 */
                        "订金支付时间"
                    }
                    OrderStatus.WAIT_DELIVER -> {
                        /* 待收货 */
                        "尾款支付时间"
                    }
                    else -> {
                        "支付时间"
                    }
                }
            } else {
                "支付时间"
            }
        }
    }
}