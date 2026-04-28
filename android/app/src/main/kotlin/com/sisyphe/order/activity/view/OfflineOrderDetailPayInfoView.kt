package com.sisyphe.order.activity.view

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.OrderType
import com.sisyphe.gaea.pojo.order.response.OfflineOrderDetailResponse
import com.sisyphe.gaea.pojo.order.response.OrderStatus
import com.sisyphe.order.activity.view.adapter.OfflineOrderDetailPaymentAdapter
import com.sisyphe.order.activity.view.dialog.OfflineOrderDiscountDetailDialog
import com.sisyphe.mobile.databinding.LibOrderLayoutOfflineOrderDetailPayInfoBinding
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 线下订单详情支付信息控件
 */
@AndroidEntryPoint
class OfflineOrderDetailPayInfoView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibOrderLayoutOfflineOrderDetailPayInfoBinding.inflate(LayoutInflater.from(context), this, true)

    @Inject
    lateinit var offlineOrderDetailPaymentAdapter: OfflineOrderDetailPaymentAdapter

    init {
        with(binding.libOrderLayoutOfflineOrderDetailPayInfoPaymentList) {
            layoutManager = LinearLayoutManager(context)
            adapter = offlineOrderDetailPaymentAdapter
        }
    }

    fun setData(offlineOrderDetailEntity: OfflineOrderDetailResponse.OfflineOrderDetailEntity, fm: FragmentManager) {
        initView(offlineOrderDetailEntity, fm)
        initData(offlineOrderDetailEntity)
    }

    private fun initView(entity: OfflineOrderDetailResponse.OfflineOrderDetailEntity, fm: FragmentManager) {
        // 订金
        binding.libOrderLayoutOfflineOrderDetailPayInfoDepositGroup.visibility = View.GONE
        // 尾款
        binding.libOrderLayoutOfflineOrderDetailPayInfoBalancePaymentGroup.visibility = View.GONE
        // 商品原价
        binding.libOrderLayoutOfflineOrderDetailPayInfoOriginalGroup.visibility = View.GONE
        // 应付金额
        binding.libOrderLayoutOfflineOrderDetailPayInfoPayableGroup.visibility = View.GONE
        // 实付金额
        binding.libOrderLayoutOfflineOrderDetailPayInfoActualGroup.visibility = View.GONE
        binding.libOrderLayoutOfflineOrderDetailPayInfoActualState.visibility = View.GONE
        // 抹零
        binding.libOrderLayoutOfflineOrderDetailPayInfoEraseGroup.visibility = View.GONE
        // 找零
        binding.libOrderLayoutOfflineOrderDetailPayInfoChangeGroup.visibility = View.GONE
        // 商品优惠
        binding.libOrderLayoutOfflineOrderDetailPayInfoDiscountContainer.visibility = View.GONE
        // 优惠券
        binding.libOrderLayoutOfflineOrderDetailPayInfoCouponContainer.visibility = View.GONE
        // 支付方式
        binding.libOrderLayoutOfflineOrderDetailPayInfoPaymentGroup.visibility = View.GONE
        if (entity.getOrderType() == OrderType.PRE_SALE_SELF_PICKUP) {
            // 订金
            binding.libOrderLayoutOfflineOrderDetailPayInfoDepositGroup.apply {
                visibility = if (entity.depositRealAmount <= 0 &&
                    entity.orderStatus == OrderStatus.TRADE_CANCELED
                ) { /* 未付订金||已取消 */
                    View.GONE
                } else {
                    View.VISIBLE
                }
            }
            binding.libOrderLayoutOfflineOrderDetailPayInfoDepositState.apply {
                visibility = if (entity.orderStatus == OrderStatus.WAIT_PAY ||
                    entity.orderStatus == OrderStatus.WAIT_PAY_BALANCE
                ) {
                    /* 待付款||待付尾款 */
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }
            // 尾款
            binding.libOrderLayoutOfflineOrderDetailPayInfoBalancePaymentGroup.apply {
                visibility = if (entity.orderStatus == OrderStatus.TRADE_CANCELED ||
                    entity.orderStatus == OrderStatus.REFUNDING
                ) { /* 已取消||退款中 */
                    View.GONE
                } else {
                    View.VISIBLE
                }
            }
            binding.libOrderLayoutOfflineOrderDetailPayInfoBalancePaymentState.apply {
                visibility = if (entity.orderStatus == OrderStatus.WAIT_PAY ||
                    entity.orderStatus == OrderStatus.WAIT_PAY_BALANCE
                ) {
                    /* 待付定金||待付尾款 */
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }
            // 商品原价
            binding.libOrderLayoutOfflineOrderDetailPayInfoOriginalGroup.apply {
                visibility = if (
                    entity.orderStatus == OrderStatus.WAIT_PAY ||
                    entity.orderStatus == OrderStatus.TRADE_CANCELED ||
                    entity.orderStatus == OrderStatus.REFUNDING
                ) { /* 待支付||已取消||退款中 */
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }
            // 实付金额
            binding.libOrderLayoutOfflineOrderDetailPayInfoActualGroup.apply {
                visibility = if (entity.depositRealAmount <= 0 &&
                    entity.orderStatus == OrderStatus.TRADE_CANCELED
                ) { /* 未付订金&&已取消 */
                    View.GONE
                } else {
                    View.VISIBLE
                }
            }
            binding.libOrderLayoutOfflineOrderDetailPayInfoActualState.apply {
                visibility = if (entity.depositRealAmount > 0 &&
                    entity.orderStatus == OrderStatus.TRADE_CANCELED
                ) { /* 已付订金&&已取消 */
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }
            // 支付方式
            binding.libOrderLayoutOfflineOrderDetailPayInfoPaymentGroup.apply {
                visibility = if (entity.orderStatus == OrderStatus.WAIT_PAY ||
                    (entity.depositRealAmount <= 0 && entity.orderStatus == OrderStatus.TRADE_CANCELED)
                ) { /* 未付款||(未付订金&&已取消) */
                    View.GONE
                } else {
                    View.VISIBLE
                }
            }
        } else {
            // 应付金额
            binding.libOrderLayoutOfflineOrderDetailPayInfoPayableGroup.visibility = View.VISIBLE
            // 商品优惠
            binding.libOrderLayoutOfflineOrderDetailPayInfoDiscountContainer.visibility = View.VISIBLE
            // 优惠券
            binding.libOrderLayoutOfflineOrderDetailPayInfoCouponContainer.visibility = View.VISIBLE
            if (entity.orderStatus != OrderStatus.WAIT_PAY &&
                entity.orderStatus != OrderStatus.TRADE_CANCELED
            ) {
                /* 非待付款&&非已取消 */

                // 实付金额
                binding.libOrderLayoutOfflineOrderDetailPayInfoActualGroup.visibility = View.VISIBLE
                // 支付方式
                binding.libOrderLayoutOfflineOrderDetailPayInfoPaymentGroup.visibility = View.VISIBLE
            }
        }
        /* 优惠金额 */
        binding.libOrderLayoutOfflineOrderDetailPayInfoDiscountAmountDetailButton.setRepeatClickListener {
            OfflineOrderDiscountDetailDialog(entity).open(fm)
        }
    }

    private fun initData(entity: OfflineOrderDetailResponse.OfflineOrderDetailEntity) {
        /* 抹零 */
        val eraseAmount = entity.smallChangeAmount
        binding.libOrderLayoutOfflineOrderDetailPayInfoEraseGroup.apply {
            visibility = if (eraseAmount > 0) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        binding.libOrderLayoutOfflineOrderDetailPayInfoEraseAmount.text = String.format("%.2f", eraseAmount)

        /* 找零 */
        val changeAmount = entity.changeAmount
        binding.libOrderLayoutOfflineOrderDetailPayInfoChangeGroup.apply {
            visibility = if (changeAmount > 0) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        binding.libOrderLayoutOfflineOrderDetailPayInfoChangeAmount.text = String.format("%.2f", changeAmount)

        /* 实付金额 */
        binding.libOrderLayoutOfflineOrderDetailPayInfoActualAmountTitle.apply {
            text = if (entity.getOrderType() == OrderType.PRE_SALE_SELF_PICKUP) {
                /* 门店自提订单 */
                when (entity.orderStatus) {
                    OrderStatus.WAIT_PAY -> { /* 待付款 */
                        "订金需支付"
                    }

                    OrderStatus.WAIT_PAY_BALANCE -> { /* 待付尾款 */
                        "订金实付金额"
                    }

                    OrderStatus.WAIT_DELIVER,
                    OrderStatus.TRADE_SUCCEED -> { /* 待发货,已完成 */
                        "实收金额"
                    }

                    OrderStatus.REFUNDING,
                    OrderStatus.TRADE_CANCELED -> { /* 退款中,已取消 */
                        "实付金额"
                    }

                    else -> {
                        "实收金额"
                    }
                }
            } else {
                "实收金额"
            }
        }
        binding.libOrderLayoutOfflineOrderDetailPayInfoActualAmount.apply {
            text = if (entity.getOrderType() == OrderType.PRE_SALE_SELF_PICKUP) {
                /* 门店自提订单 */
                when (entity.orderStatus) {
                    OrderStatus.WAIT_PAY -> { /* 待付款 */
                        String.format("%.2f", entity.depositAmount)
                    }

                    OrderStatus.WAIT_PAY_BALANCE,
                    OrderStatus.REFUNDING,
                    OrderStatus.TRADE_CANCELED -> { /* 待付尾款,退款中,已取消 */
                        String.format("%.2f", entity.depositRealAmount)
                    }

                    else -> {
                        String.format("%.2f", entity.tradeAmount)
                    }
                }
            } else {
                String.format("%.2f", entity.tradeAmount)
            }
        }

        /* 支付方式列表 */
        val paymentList = entity.payInfoList
        if (paymentList.isNotEmpty()) {
            offlineOrderDetailPaymentAdapter.insert(paymentList)
        }

        if (entity.getOrderType() == OrderType.PRE_SALE_SELF_PICKUP) {
            // 订金
            binding.libOrderLayoutOfflineOrderDetailPayInfoDepositState.apply {
                setTextColor(
                    Color.parseColor(
                        if (entity.orderStatus == OrderStatus.WAIT_PAY
                        ) {
                            "#D7A462"
                        } else {
                            "#7A7A7A"
                        }
                    )
                )
                text = when (entity.orderStatus) {
                    OrderStatus.WAIT_PAY -> {
                        "待付款"
                    }

                    else -> {
                        "已付款"
                    }
                }
            }
            binding.libOrderLayoutOfflineOrderDetailPayInfoDepositAmount.apply {
                text = if (entity.orderStatus == OrderStatus.WAIT_PAY) {
                    String.format("%.2f", entity.depositAmount)
                } else {
                    String.format("%.2f", entity.depositRealAmount)
                }
            }

            // 尾款
            binding.libOrderLayoutOfflineOrderDetailPayInfoBalancePaymentState.apply {
                setTextColor(
                    Color.parseColor(
                        if (entity.orderStatus == OrderStatus.WAIT_PAY ||
                            entity.orderStatus == OrderStatus.WAIT_PAY_BALANCE
                        ) {
                            "#D7A462"
                        } else {
                            "#7A7A7A"
                        }
                    )
                )
                text = when (entity.orderStatus) {
                    OrderStatus.WAIT_PAY,
                    OrderStatus.WAIT_PAY_BALANCE -> {
                        entity.tailPaymentPayShowMark
                    }

                    else -> {
                        ""
                    }
                }
            }
            binding.libOrderLayoutOfflineOrderDetailPayInfoBalancePaymentAmount.apply {
                text = if (entity.orderStatus == OrderStatus.WAIT_PAY ||
                    entity.orderStatus == OrderStatus.WAIT_PAY_BALANCE ||
                    entity.orderStatus == OrderStatus.REFUNDING ||
                    entity.orderStatus == OrderStatus.TRADE_CANCELED
                ) {
                    /* 待付款||待付尾款||退款中||已取消 */
                    String.format("%.2f", entity.tailAmount)
                } else {
                    String.format("%.2f", entity.tailRealAmount)
                }
            }
            /* 商品原价 */
            binding.libOrderLayoutOfflineOrderDetailPayInfoOriginalAmount.apply {
                text = String.format("%.2f", entity.originalPriceTotal)
            }
        } else {
            /* 应付金额 */
            binding.libOrderLayoutOfflineOrderDetailPayInfoPayableAmount.apply {
                text = String.format("%.2f", entity.totalAmount)
            }

            /* 商品优惠 */
            val discountAmount = entity.preferentialAmount
            if (0.0 == discountAmount) {
                binding.libOrderLayoutOfflineOrderDetailPayInfoDiscountContainer.visibility = View.GONE
            } else {
                binding.libOrderLayoutOfflineOrderDetailPayInfoDiscountAmount.text = String.format("%.2f", discountAmount)
                binding.libOrderLayoutOfflineOrderDetailPayInfoDiscountContainer.visibility = View.VISIBLE
            }

            /* 优惠券 */
            val couponAmount = entity.preferentialCouponAmount
            if (0.0 == couponAmount) {
                binding.libOrderLayoutOfflineOrderDetailPayInfoCouponContainer.visibility = View.GONE
            } else {
                binding.libOrderLayoutOfflineOrderDetailPayInfoCouponAmount.text = String.format("%.2f", couponAmount)
                binding.libOrderLayoutOfflineOrderDetailPayInfoCouponContainer.visibility = View.VISIBLE
            }
        }

    }
}