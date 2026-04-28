package com.sisyphe.order.fragment.adapter

import android.content.Context
import android.graphics.Color
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.order.response.OfflineOrderListResponse
import com.sisyphe.gaea.pojo.order.response.OfflineOrderProductEntity
import com.sisyphe.gaea.pojo.order.response.OrderStatus
import com.sisyphe.gaea.pojo.order.response.OrderType
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibOrderAdapterOfflineOrderListBinding
import com.sisyphe.toolkit.roundPx
import com.troy.Trojan
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

/**
 * 线下订单列表
 *
 * 商品展示控件 @see [com.sisyphe.order.fragment.adapter.view.OfflineOrderListProductExhibitionView]
 */
class OfflineOrderListAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private val arrayList: ArrayList<OfflineOrderListResponse.OfflineOrderListEntity> = arrayListOf()

    private var onOrderCodeClick: (OfflineOrderListResponse.OfflineOrderListEntity, OfflineOrderProductEntity.ButtonType) -> Unit = { _, _ -> }

    fun setOnOrderCodeClick(onOrderCodeClick: (OfflineOrderListResponse.OfflineOrderListEntity, OfflineOrderProductEntity.ButtonType) -> Unit) {
        this.onOrderCodeClick = onOrderCodeClick
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(
            LibOrderAdapterOfflineOrderListBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int = arrayList.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val orderEntity = arrayList[position]
        if (holder is Holder) {
            holder.binding.libOrderAdapterOfflineOrderListOrderType.text =
                String.format("%s", orderEntity.orderTypeMark)
            holder.binding.libOrderAdapterOfflineOrderListOrderStation.text =
                String.format("%s", orderEntity.stationName)
            holder.binding.libOrderAdapterOfflineOrderListOrderCode.text =
                String.format("订单号：%s", orderEntity.orderCode)
            holder.binding.libOrderAdapterOfflineOrderListOrderStatus.text =
                String.format("%s", orderEntity.orderStatusMark)
            val payAmount = if (orderEntity.orderType == OrderType.PRE_SALE_SELF_PICKUP) {
                when (orderEntity.orderStatus) {
                    OrderStatus.WAIT_PAY -> {
                        orderEntity.depositAmount
                    }

                    OrderStatus.WAIT_PAY_BALANCE -> {
                        orderEntity.depositRealAmount
                    }

                    OrderStatus.TRADE_CANCELED -> {
                        orderEntity.depositAmount
                    }

                    else -> {
                        orderEntity.tradeAmount
                    }
                }
            } else {
                orderEntity.tradeAmount

            }
            holder.binding.libOrderAdapterOfflineOrderListOrderAmount.text =
                String.format("%.2f", payAmount)
            holder.binding.libOrderAdapterOfflineOrderListOrderNumber.text =
                String.format("共%d件", orderEntity.productTotalNum)

            holder.binding.libOrderAdapterOfflineOrderListOrderNumber.apply {
                val mLayoutParams = layoutParams as LayoutParams
                if (orderEntity.orderType == OrderType.PRE_SALE_SELF_PICKUP) {
                    // 自提订单，处理金额和显示件数
                    mLayoutParams.topToBottom = LayoutParams.UNSET
                    mLayoutParams.bottomToBottom =
                        R.id.lib_order_adapter_offline_order_list_order_product_container
                    mLayoutParams.setMargins(0, 0, 0, 8f.roundPx())

                } else if (orderEntity.goodsList.size > 1) {
                    mLayoutParams.topToBottom =
                        R.id.lib_order_adapter_offline_order_list_order_product_container
                    mLayoutParams.bottomToBottom = LayoutParams.UNSET
                    mLayoutParams.setMargins(0, 12f.roundPx(), 0, 0)
                } else {
                    mLayoutParams.topToBottom = LayoutParams.UNSET
                    mLayoutParams.bottomToBottom =
                        R.id.lib_order_adapter_offline_order_list_order_product_container
                    mLayoutParams.setMargins(0, 0, 0, 4f.roundPx())
                }
                layoutParams = mLayoutParams
            }

            holder.binding.libOrderAdapterOfflineOrderListDivide.apply {
                visibility = if (orderEntity.goodsList.size > 1) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }

            //UI(whw)要求去掉封面卡片灰色圆角背景和右侧白色蒙层
            with(holder.binding.libOrderAdapterOfflineOrderListOrderProductContainer) {
                val mLayoutParams = layoutParams as LayoutParams
                setBackgroundColor(Color.parseColor("#00000000"))
                if (orderEntity.orderType == OrderType.PRE_SALE_SELF_PICKUP) {
                    // 自提订单，背景处理
                    mLayoutParams.setMargins((-8f).roundPx(), 4f.roundPx(), 0, 0)
                } else if (orderEntity.productTotalNum > 1 && orderEntity.goodsList.size > 1) {
                    setBackgroundResource(R.drawable.lib_framework_shape_gray_corners_4_five)
                    mLayoutParams.setMargins(0, 4f.roundPx(), 0, 0)
                } else {
                    mLayoutParams.setMargins((-8f).roundPx(), 4f.roundPx(), 0, 0)
                }
                layoutParams = mLayoutParams
                setData(orderEntity.goodsList)
            }


//            var isMeasureCompletion = false
//            holder.binding.libOrderAdapterOfflineOrderListOrderNumber.viewTreeObserver.addOnGlobalLayoutListener {
//                if (!isMeasureCompletion) {
//                    isMeasureCompletion = true
//
//                    holder.binding.libOrderAdapterOfflineOrderListOrderProductContainer.setData(
//                        orderEntity.goodsList,
//                        screenWidth - max(holder.binding.libOrderAdapterOfflineOrderListOrderAmount.width, holder.binding.libOrderAdapterOfflineOrderListOrderNumber.width) - 36.roundPx()
//                    )
//                }
//            }
            //取餐码
            if (orderEntity.orderType != OrderType.PRE_SALE_SELF_PICKUP && orderEntity.coffeeFetchNumber.isNotEmpty()) {
                holder.binding.libOrderAdapterOfflineOrderListTakeCode.visibility = View.GONE
                holder.binding.libOrderAdapterOfflineOrderListMealCode.visibility = View.VISIBLE
                holder.binding.libOrderAdapterOfflineOrderListMealCode.text =
                    String.format("取餐码：%s", orderEntity.coffeeFetchNumber)
            } else {
                holder.binding.libOrderAdapterOfflineOrderListMealCode.visibility = View.GONE
            }

            if (orderEntity.orderType == OrderType.PRE_SALE_SELF_PICKUP) {
                //自提订单，显示提货码和支付订金
                holder.binding.libOrderAdapterOfflineOrderListTakeCode.apply {
                    visibility =
                        if (orderEntity.orderStatus == OrderStatus.TRADE_SUCCEED || orderEntity.orderStatus == OrderStatus.TRADE_CANCELED) {
                            View.GONE
                        } else {
                            View.VISIBLE
                        }

                    if (orderEntity.orderStatus == OrderStatus.WAIT_PAY) {
                        text = "立即支付"
                        setTextColor(Color.parseColor("#FFFFFF"))
                        setBackgroundResource(R.drawable.lib_order_shape_green_button_bg)
                    } else {
                        text = "提货码"
                        setTextColor(Color.parseColor("#000000"))
                        setBackgroundResource(R.drawable.lib_order_shape_gray_light)
                    }
                }
                holder.binding.libOrderAdapterOfflineOrderListBarCode.apply {
                    visibility = if (orderEntity.orderStatus == OrderStatus.WAIT_PAY) {
                        View.GONE
                    } else {
                        View.VISIBLE
                    }
                }

                trojan.warn("orderCode:${orderEntity.orderCode} orderStatus:${orderEntity.orderStatus} mark:${orderEntity.tailPaymentPayShowMark}")

                //用于解决item复用问题
                holder.itemView.tag = orderEntity.orderCode
                //自提订单，提示支付订金、尾款时间和指定门店提货
                holder.binding.libOrderAdapterOfflineOrderListOrderNotify.apply {
//                    tag = orderEntity.orderCode
                    //待付款、待付尾款、待发货、已完成
                    when (orderEntity.orderStatus) {
                        OrderStatus.WAIT_PAY -> {
                            //待付款
                            //text = "请于29分59秒内支付订金"// 倒计时处理
                            dealCountDownTimer(
                                orderCode = orderEntity.orderCode,
                                position = position,
                                totalTime = orderEntity.payRemainingTime,
                                holder = holder
                            )
                            visibility = View.VISIBLE
                        }

                        OrderStatus.WAIT_PAY_BALANCE -> {
                            //待付尾款（ 1.尾款未开始时：提货开始时间->2023-10-22 16:00 开始支付尾款  2.尾款开始且未结束时：提货结束时间->2023-10-27 16:00 前支付尾款）
                            visibility = if (orderEntity.tailPaymentPayShowMark.isNullOrEmpty()) {
                                View.GONE
                            } else {
                                View.VISIBLE
                            }
                            text = orderEntity.tailPaymentPayShowMark
                        }

                        OrderStatus.WAIT_DELIVER -> {
                            //"待提货"(固定文案)
                            text = "请前往指定门店进行提货"
                            visibility = View.VISIBLE
                        }

                        else -> {
                            visibility = View.GONE
                        }
                    }
                }

                holder.binding.libOrderAdapterOfflineOrderListAmountSymbol.setTextColor(
                    Color.parseColor(
                        "#000000"
                    )
                )
                holder.binding.libOrderAdapterOfflineOrderListOrderAmount.setTextColor(
                    Color.parseColor(
                        "#000000"
                    )
                )
                holder.binding.libOrderAdapterOfflineOrderListAmountPayDesc.apply {
                    visibility = View.VISIBLE
                    when (orderEntity.orderStatus) {
                        OrderStatus.WAIT_PAY -> {
                            //待付款
                            text = "订金待付款"
                            holder.binding.libOrderAdapterOfflineOrderListAmountSymbol.setTextColor(
                                Color.parseColor("#C50000")
                            )
                            holder.binding.libOrderAdapterOfflineOrderListOrderAmount.setTextColor(
                                Color.parseColor("#C50000")
                            )
                        }

                        OrderStatus.WAIT_PAY_BALANCE -> {
                            //待付尾款
                            text = "订金已付款"
                        }

                        else -> {
                            visibility = View.GONE
                        }
                    }
                }
            } else {
                holder.binding.libOrderAdapterOfflineOrderListTakeCode.visibility = View.GONE
                holder.binding.libOrderAdapterOfflineOrderListOrderNotify.visibility = View.GONE
                holder.binding.libOrderAdapterOfflineOrderListAmountPayDesc.visibility = View.GONE
            }

            holder.binding.libOrderAdapterOfflineOrderListTakeCode.setRepeatClickListener {
                if (orderEntity.orderStatus == OrderStatus.WAIT_PAY) {
                    //待付款
                    //跳转收银台，支付订金
                    onOrderCodeClick.invoke(orderEntity, OfflineOrderProductEntity.ButtonType.PAY)
                } else {
                    //显示提货码
                    onOrderCodeClick.invoke(
                        orderEntity,
                        OfflineOrderProductEntity.ButtonType.DELIVERY_CODE
                    )
                }
            }

            holder.binding.libOrderAdapterOfflineOrderListBarCode.setRepeatClickListener {
                onOrderCodeClick.invoke(
                    orderEntity,
                    OfflineOrderProductEntity.ButtonType.ORDER_CODE
                )
            }

            holder.binding.libOrderAdapterOfflineOrderListOrderProductContainer.setRepeatClickListener {
                onOrderCodeClick.invoke(
                    orderEntity,
                    OfflineOrderProductEntity.ButtonType.ORDER_DETAIL
                )
            }

            holder.binding.root.setRepeatClickListener {
                onOrderCodeClick.invoke(
                    orderEntity,
                    OfflineOrderProductEntity.ButtonType.ORDER_DETAIL
                )
            }
        }
    }

    fun insert(arrayList: ArrayList<OfflineOrderListResponse.OfflineOrderListEntity>) {
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        notifyItemRangeChanged(0, this.arrayList.size)
    }

    fun deleteByOrderCode(orderCode: String) {
        val index = this.arrayList.indexOfFirst { it.orderCode == orderCode }
        if (-1 != index) {
            this.arrayList.removeAt(index)
            notifyItemRemoved(index)
        }
    }

    fun append(arrayList: ArrayList<OfflineOrderListResponse.OfflineOrderListEntity>) {
        val endPoint = this.arrayList.size - 1
        this.arrayList.apply {
            addAll(arrayList)
        }

        notifyItemRangeChanged(endPoint, arrayList.size)
    }

    fun updateItemStatus(orderCode: String, status: OrderStatus, statusMark: String) {
        this.arrayList.forEachIndexed { index, entity ->
            if (entity.orderCode == orderCode) {
                entity.orderStatus = status
                entity.orderStatusMark = statusMark

                notifyItemChanged(index)
            }
        }
    }

    /**
     * 处理倒计时
     */
    private fun dealCountDownTimer(
        orderCode: String,
        position: Int,
        totalTime: Long,
        holder: Holder,
    ) {
        val downTime = if (totalTime < 0) {
            0
        } else {
            totalTime
        }
        if (holder.itemView.tag == orderCode && holder.binding.libOrderAdapterOfflineOrderListOrderNotify.tag == null) {
            val tickTimer = object : CountDownTimer(downTime, 1000) {
                //1000ms运行一次onTick里面的方法
                override fun onFinish() {
                    //状态：已取消，倒计时隐藏，金额显示：金额和件数， 立即支付换成订单编码
                    val orderEntity = arrayList[position]
                    orderEntity.orderStatus = OrderStatus.TRADE_CANCELED
                    orderEntity.orderStatusMark = "已取消"
                    orderEntity.payRemainingTime = 0L

                    if (orderEntity.orderType == OrderType.PRE_SALE_SELF_PICKUP) {
                        holder.binding.libOrderAdapterOfflineOrderListOrderStatus.text =
                            String.format("%s", "已取消")
                        holder.binding.libOrderAdapterOfflineOrderListTakeCode.visibility =
                            View.GONE
                        holder.binding.libOrderAdapterOfflineOrderListBarCode.visibility =
                            View.VISIBLE
                        holder.binding.libOrderAdapterOfflineOrderListOrderNotify.visibility =
                            View.GONE
                        holder.binding.libOrderAdapterOfflineOrderListAmountPayDesc.visibility =
                            View.GONE
                    }
                    cancel()
                }

                override fun onTick(millisUntilFinished: Long) {
                    if (holder.itemView.tag == orderCode) {
                        dealTick(
                            millisUntilFinished,
                            holder.binding.libOrderAdapterOfflineOrderListOrderNotify
                        )
                    }
                }
            }.start()
            //用于解决控件复用导致定时器重复创建的问题
            holder.binding.libOrderAdapterOfflineOrderListOrderNotify.tag = tickTimer
        }
    }

    private fun dealTick(millisUntilFinished: Long, tickTextView: TextView) {
        val hour = millisUntilFinished / 1000 / 60 / 60
        val minute = millisUntilFinished / 1000 / 60 % 60
        val second = millisUntilFinished / 1000 % 60

        if (hour > 0) {
            tickTextView.text =
                String.format(
                    "%s",
                    "请于${hour}小时${minute}分${second}秒内支付订金"
                )
        } else {
            tickTextView.text =
                String.format("%s", "请于${minute}分${second}秒内支付订金")
        }
    }


    inner class Holder(val binding: LibOrderAdapterOfflineOrderListBinding) :
        RecyclerView.ViewHolder(binding.root)

}