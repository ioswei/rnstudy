package com.sisyphe.order.activity.view

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.CountDownTimer
import android.text.Spannable
import android.text.style.StyleSpan
import android.text.style.TextAppearanceSpan
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.text.buildSpannedString
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.OrderType
import com.sisyphe.gaea.pojo.order.response.OfflineOrderDetailResponse
import com.sisyphe.gaea.pojo.order.response.OrderStatus
import com.sisyphe.mobile.R
import com.sisyphe.order.activity.event.RefreshOfflineOrderDetailEvent
import com.sisyphe.mobile.databinding.LibOrderLayoutOfflineOrderDetailStateInfoBinding
import com.sisyphe.toolkit.CodeUtils
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import kotlin.math.abs

/**
 * 线下订单详情状态信息控件
 */
@AndroidEntryPoint
class OfflineOrderDetailStateInfoView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibOrderLayoutOfflineOrderDetailStateInfoBinding.inflate(LayoutInflater.from(context), this, true)

    private var cancelOrderBlock: (() -> Unit)? = null

    private var countDownTimer: CountDownTimer? = null

    fun setData(offlineOrderDetailEntity: OfflineOrderDetailResponse.OfflineOrderDetailEntity) {
        countDownTimer?.cancel()
        initView(offlineOrderDetailEntity)
        initData(offlineOrderDetailEntity)
    }

    /**
     * 初始化布局
     */
    private fun initView(entity: OfflineOrderDetailResponse.OfflineOrderDetailEntity) {

        binding.libOrderLayoutOfflineOrderDetailStateInfoProgressCl.visibility = View.GONE
        binding.libOrderLayoutOfflineOrderDetailStateInfoCancelOrder.visibility = View.GONE
        binding.libOrderLayoutOfflineOrderDetailStateInfoCodeCl.visibility = View.GONE
        binding.libOrderLayoutOfflineOrderDetailStateInfoDivide.visibility = View.GONE
        binding.libOrderLayoutOfflineOrderDetailStateInfoDescribeCl.visibility = View.GONE

        if (entity.getOrderType() == OrderType.PRE_SALE_SELF_PICKUP) {
            /* 自提订单 */
            binding.libOrderLayoutOfflineOrderDetailStateInfoDescribeCl.visibility = View.VISIBLE
            if (entity.orderStatus != OrderStatus.TRADE_CANCELED && entity.orderStatus != OrderStatus.REFUNDING) {
                /* 订单未取消 */
                // 订单状态
                binding.libOrderLayoutOfflineOrderDetailStateInfoProgressCl.apply {
                    visibility = View.VISIBLE
                }
                // 取消订单
                binding.libOrderLayoutOfflineOrderDetailStateInfoCancelOrder.apply {
                    visibility = if (entity.orderStatus == OrderStatus.WAIT_PAY_BALANCE) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
                    setRepeatClickListener {
                        cancelOrder()
                    }
                }
                // 提货码
                binding.libOrderLayoutOfflineOrderDetailStateInfoCodeCl.apply {
                    visibility = View.VISIBLE
                }
            }
        } else {
            binding.libOrderLayoutOfflineOrderDetailStateInfoDescribeCl.visibility = View.VISIBLE
        }
    }

    /**
     * 初始化数据
     */
    private fun initData(entity: OfflineOrderDetailResponse.OfflineOrderDetailEntity) {
        if (entity.getOrderType() == OrderType.PRE_SALE_SELF_PICKUP) {
            setStateData(entity)
            setProgressData(entity)
            setCodeData(entity)
            binding.libOrderLayoutOfflineOrderDetailStateInfoDivide.apply {
                visibility = if (
                    binding.libOrderLayoutOfflineOrderDetailStateInfoProgressCl.visibility == View.GONE &&
                    binding.libOrderLayoutOfflineOrderDetailStateInfoCancelOrder.visibility == View.GONE &&
                    binding.libOrderLayoutOfflineOrderDetailStateInfoCodeCl.visibility == View.GONE
                ) {
                    View.GONE
                } else {
                    View.VISIBLE
                }
            }
        } else {
            // 状态背景
            binding.libOrderLayoutOfflineOrderDetailStateInfoDescribeCl.apply {
                setBackgroundColor(
                    when (entity.orderStatus) {
                        OrderStatus.TRADE_CANCELED -> Color.parseColor("#999999")
                        OrderStatus.TRADE_SUCCEED -> Color.parseColor("#046626")
                        else -> Color.parseColor("#CE974F")
                    }
                )
            }
            // 状态标题
            binding.libOrderLayoutOfflineOrderDetailStateInfoDescribeTitle.apply {
                text = String.format("%s", entity.orderStatusMark)
            }
            // 状态描述
            val explain = entity.orderStatusFinishedShowMark
            binding.libOrderLayoutOfflineOrderDetailStateInfoDescribeContent.apply {
                text = String.format("%s", explain)
                visibility = if (explain.isNotEmpty()) {
                    VISIBLE
                } else {
                    GONE
                }
            }
        }
    }

    /**
     * 设置状态数据
     */
    private fun setStateData(entity: OfflineOrderDetailResponse.OfflineOrderDetailEntity) {
        binding.libOrderLayoutOfflineOrderDetailStateInfoDescribeCl.apply {
            setBackgroundColor(
                Color.parseColor(
                    when (entity.orderStatus) {
                        OrderStatus.WAIT_PAY -> "#C50000"
                        OrderStatus.REFUNDING,
                        OrderStatus.WAIT_PAY_BALANCE,
                        OrderStatus.WAIT_DELIVER -> "#CE974F"
                        OrderStatus.TRADE_SUCCEED -> "#046626"
                        OrderStatus.TRADE_CANCELED -> "#999999"
                        else -> "#046626"
                    }
                )
            )
        }
        binding.root.apply {
            setBackgroundColor(
                Color.parseColor(
                    when (entity.orderStatus) {
                        OrderStatus.WAIT_PAY -> "#FAF2F2"
                        OrderStatus.WAIT_PAY_BALANCE,
                        OrderStatus.WAIT_DELIVER -> "#FBF5EF"
                        OrderStatus.TRADE_SUCCEED -> "#0D046626"
                        else -> "#FFFFFF"
                    }
                )
            )
        }
        /* 描述标题 */
        binding.libOrderLayoutOfflineOrderDetailStateInfoDescribeTitle.apply {
            text = when (entity.orderStatus) {
                OrderStatus.WAIT_PAY -> {
                    if (entity.payRemainingTime.toLong() > 0) {
                        countDown(entity.payRemainingTime)
                    }
                    "待付款"
                }
                OrderStatus.WAIT_PAY_BALANCE -> {
                    buildSpannedString {
                        append("待付尾款，请在 ")
                        append(entity.pickupEndTime, StyleSpan(Typeface.BOLD), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                        append(" 前至指定门店支付尾款并提货")
                    }
                }
                OrderStatus.WAIT_DELIVER -> {
                    buildSpannedString {
                        append("待取货，请在")
                        append(entity.pickupEndTime, StyleSpan(Typeface.BOLD), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                        append("前至指定门店提货")
                    }
                }
                OrderStatus.TRADE_SUCCEED -> "您已完成取货，欢迎再次下单"
                OrderStatus.TRADE_CANCELED -> "订单已取消"
                OrderStatus.REFUNDING -> "退款中，您的订单已取消，系统正在为您进行退款，请耐心等待"
                else -> "已完成"
            }
        }
        /* 描述内容 */
        binding.libOrderLayoutOfflineOrderDetailStateInfoDescribeContent.apply {
            visibility = if (
                entity.orderStatus == OrderStatus.TRADE_CANCELED &&
                entity.orderCancelReason.isNotEmpty()
            ) {
                View.VISIBLE
            } else {
                View.GONE
            }
            text = entity.orderCancelReason
        }
    }

    /**
     * 设置进度数据
     */
    private fun setProgressData(entity: OfflineOrderDetailResponse.OfflineOrderDetailEntity) {
        // 代付尾款
        binding.libOrderLayoutOfflineOrderDetailStateInfoProgressTwo.apply {
            setImageResource(
                if (entity.orderStatus == OrderStatus.WAIT_PAY_BALANCE ||
                    entity.orderStatus == OrderStatus.WAIT_DELIVER ||
                    entity.orderStatus == OrderStatus.TRADE_SUCCEED
                ) {
                    R.drawable.lib_order_ic_state_two_select
                } else {
                    R.drawable.lib_order_ic_state_two_unselect
                }
            )
        }
        binding.libOrderLayoutOfflineOrderDetailStateInfoProgressTwoTitle.apply {
            setTextColor(
                Color.parseColor(
                    if (entity.orderStatus == OrderStatus.WAIT_PAY_BALANCE ||
                        entity.orderStatus == OrderStatus.WAIT_DELIVER ||
                        entity.orderStatus == OrderStatus.TRADE_SUCCEED
                    ) {
                        "#046626"
                    } else {
                        "#7A7A7A"
                    }
                )
            )
        }
        // 待提货
        binding.libOrderLayoutOfflineOrderDetailStateInfoProgressThree.apply {
            setImageResource(
                if (entity.orderStatus == OrderStatus.WAIT_DELIVER ||
                    entity.orderStatus == OrderStatus.TRADE_SUCCEED
                ) {
                    R.drawable.lib_order_ic_state_three_select
                } else {
                    R.drawable.lib_order_ic_state_three_unselect
                }
            )
        }
        binding.libOrderLayoutOfflineOrderDetailStateInfoProgressThreeTitle.apply {
            setTextColor(
                Color.parseColor(
                    if (entity.orderStatus == OrderStatus.WAIT_DELIVER ||
                        entity.orderStatus == OrderStatus.TRADE_SUCCEED
                    ) {
                        "#046626"
                    } else {
                        "#7A7A7A"
                    }
                )
            )
        }
        // 已完成
        binding.libOrderLayoutOfflineOrderDetailStateInfoProgressFour.apply {
            setImageResource(
                if (entity.orderStatus == OrderStatus.TRADE_SUCCEED) {
                    R.drawable.lib_order_ic_state_four_select
                } else {
                    R.drawable.lib_order_ic_state_four_unselect
                }
            )
        }
        binding.libOrderLayoutOfflineOrderDetailStateInfoProgressFourTitle.apply {
            setTextColor(
                Color.parseColor(
                    if (entity.orderStatus == OrderStatus.TRADE_SUCCEED) {
                        "#046626"
                    } else {
                        "#7A7A7A"
                    }
                )
            )
        }
    }

    /**
     * 设置code数据
     */
    @SuppressLint("SetTextI18n")
    private fun setCodeData(entity: OfflineOrderDetailResponse.OfflineOrderDetailEntity) {
        if (entity.orderStatus == OrderStatus.WAIT_PAY_BALANCE ||
            entity.orderStatus == OrderStatus.WAIT_DELIVER ||
            entity.orderStatus == OrderStatus.TRADE_SUCCEED
        ) {
            binding.libOrderLayoutOfflineOrderDetailStateInfoCodeCl.visibility = View.VISIBLE
            binding.libOrderLayoutOfflineOrderDetailStateInfoCodeQr.apply {
                val imgBitmap = CodeUtils.createQrcode(entity.selfPickupFetchNumber)
                setImageBitmap(imgBitmap)
            }
            binding.libOrderLayoutOfflineOrderDetailStateInfoCodeBar.apply {
                val imgBitmap = CodeUtils.createBarcode(entity.selfPickupFetchNumber)
                setImageBitmap(imgBitmap)
            }
            binding.libOrderLayoutOfflineOrderDetailStateInfoCode.apply {
                text = "${entity.selfPickupFetchNumber}\n提货码"
            }
            binding.libOrderLayoutOfflineOrderDetailStateInfoCodeState.apply {
                visibility = if (entity.orderStatus == OrderStatus.TRADE_SUCCEED) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }
            binding.libOrderLayoutOfflineOrderDetailStateInfoCodeStateTwo.apply {
                visibility = if (entity.orderStatus == OrderStatus.TRADE_SUCCEED) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }
            /* 提货码底部提示内容 */
            binding.libOrderLayoutOfflineOrderDetailStateInfoCodeDescribe.apply {
                text = entity.selfPickupFetchNumberShowMark
                visibility = if (entity.orderStatus == OrderStatus.WAIT_PAY_BALANCE ||
                    entity.orderStatus == OrderStatus.WAIT_DELIVER &&
                    entity.selfPickupFetchNumberShowMark.isNotEmpty()
                ) { /* 待支付尾款||待提货&&提示不为空 */
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }
        } else {
            binding.libOrderLayoutOfflineOrderDetailStateInfoCodeCl.visibility = View.GONE
        }
    }

    /**
     * 设置倒计时内容
     */
    private fun setPayRemainingTime(h: String, m: String, s: String) {
        binding.libOrderLayoutOfflineOrderDetailStateInfoDescribeTitle.apply {
            text = buildSpannedString {
                append("待付款，请在 ")
                if (h.isNotEmpty()) {
                    append(h,
                        TextAppearanceSpan(null, Typeface.NORMAL, 18.roundPx(), null, null),
                        Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                    append(" 时 ",
                        TextAppearanceSpan(null, Typeface.NORMAL, 12.roundPx(), null, null),
                        Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                }
                append(m,
                    TextAppearanceSpan(null, Typeface.NORMAL, 18.roundPx(), null, null),
                    Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                append(" 分 ",
                    TextAppearanceSpan(null, Typeface.NORMAL, 12.roundPx(), null, null),
                    Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                append(s,
                    TextAppearanceSpan(null, Typeface.NORMAL, 18.roundPx(), null, null),
                    Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                append(" 秒",
                    TextAppearanceSpan(null, Typeface.NORMAL, 12.roundPx(), null, null),
                    Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                append(" 内支付订金")
            }
        }
    }

    private fun countDown(payRemainingTime: String?) {
        if (!payRemainingTime.isNullOrEmpty()) {
            countDownTimer = object : CountDownTimer(payRemainingTime.toLong(), 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    val timeData = getStrTimeFen(millisUntilFinished.toString())
                    setPayRemainingTime(timeData[0], timeData[1], timeData[2])
                }

                override fun onFinish() {
                    EventBus.getDefault().post(RefreshOfflineOrderDetailEvent())
                    countDownTimer?.cancel()
                }
            }
            countDownTimer?.start()
        }
    }

    private fun getStrTimeFen(payRemainingTime: String?): MutableList<String> {
        val times = mutableListOf<String>()
        val interval = abs((payRemainingTime ?: "0").toLong())
        val timeH = interval / (1000 * 60 * 60)
        val clickString0 = timeH.toString()
        val clickString1 = ((interval % (1000 * 60 * 60)) / (1000 * 60)).toString()
        val clickString2 = (((interval % (1000 * 60 * 60)) % (1000 * 60)) / 1000).toString()
        if (timeH > 0) {
            times.add(clickString0)
        } else {
            times.add("")
        }
        times.add(clickString1)
        times.add(clickString2)
        return times
    }

    /**
     * 取消订单
     */
    private fun cancelOrder() {
        cancelOrderBlock?.invoke()
    }

    /**
     * 取消订单
     */
    fun setCancelBlock(cancelOrderBlock: (() -> Unit)) {
        this.cancelOrderBlock = cancelOrderBlock
    }

    override fun onDetachedFromWindow() {
        countDownTimer?.cancel()
        countDownTimer = null
        super.onDetachedFromWindow()
    }
}