package com.sisyphe.order.activity.view

import android.content.Context
import android.graphics.Color
import android.text.TextUtils
import android.util.AttributeSet
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.FragmentManager
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.widget.supertext.SuperTextView
import com.sisyphe.gaea.entity.OrderEntity
import com.sisyphe.gaea.entity.OrderProductEntity
import com.sisyphe.gaea.entity.OrderType
import com.sisyphe.gaea.pojo.order.request.ApplyAfterSalePackageRequest
import com.sisyphe.gaea.pojo.order.response.OrderDetailV2lResponseX
import com.sisyphe.gaea.pojo.response.CancelOrderModel
import com.sisyphe.gaea.pojo.response.RefundReasonListResponseX
import com.sisyphe.mobile.R
import com.sisyphe.order.widget.dialog.OrderDialogFragmentHelper
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast

class OrderDetailXView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr), ViewModelAccessor by ViewModelInjector(context) {

    private var dataResponse: OrderDetailV2lResponseX.DataBean? = null

    private var supportFragmentManager: FragmentManager? = null

    private var applyRefund2CancelOrderListener: ApplyRefund2CancelOrderListener? = null

    /**
     * 用于埋点统计来源页面
     */
    var sourceName: String = ""

    /**
     * 是否来自积分
     */
    private var isFromIntegral = false

    fun setFragmentManager(fragmentManager: FragmentManager) {
        supportFragmentManager = fragmentManager
    }

    fun setCancelOrderListener(cancelOrderListener: ApplyRefund2CancelOrderListener) {
        applyRefund2CancelOrderListener = cancelOrderListener
    }

    init {
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
        orientation = VERTICAL
    }

    fun setGoodsData(detailDataList: OrderDetailV2lResponseX.DataBean?, isFromIntegral: Boolean = false) {
        this.isFromIntegral = isFromIntegral
        removeAllViews()
        detailDataList?.let { dataBean ->
            dataResponse = dataBean
            // 开始处理包裹
            val giftGoods: MutableList<OrderProductEntity> = mutableListOf()
            //激励
            val excitationBeans: MutableList<OrderProductEntity> = mutableListOf()
            //换购
            val discountBeans: MutableList<OrderProductEntity> = mutableListOf()
            dataBean.orderDetailV2DTOList.forEachIndexed { index, orderProductBean ->
                orderProductBean.isPresell = if (orderProductBean.preSalesActivityId.isNotEmpty()) {
                    1
                } else {
                    0
                }
                when (orderProductBean.skuActivityType) {
                    "EXCITATION_GIFT" -> {
                        // 激励商品
                        //orderProductBean.giftTypeEnum 可用此判断激励商品类型
                        excitationBeans.add(orderProductBean)
                    }

                    "GIFT_GOODS" -> {
                        // 满赠商品
                        giftGoods.add(orderProductBean)
                    }

                    "REDEMPTION_GOODS" -> {
                        /* 换购 */
                        discountBeans.add(orderProductBean)
                    }

                    else -> {
                        // 商品
                        addView(getOrderView(productEntity = orderProductBean, orderMainInfo = dataBean.orderMainInfoDTO, isLast = index == dataBean.orderDetailV2DTOList.lastIndex))
                        if (!orderProductBean.estimatedDeliveryTimeDesc.isNullOrEmpty()) {
                            // 商品预售ID去重之后添加发货时间，显示到最后
                            addView(
                                getPresaleTips(orderProductBean.estimatedDeliveryTimeDesc ?: "")
                            )
                        }
                    }
                }
            }

            if (giftGoods.size > 0 || excitationBeans.size > 0) {
                val linearLayout = LinearLayout(context)
                linearLayout.orientation = HORIZONTAL

                val line = View(context)
                val layoutParams = LayoutParams(0, 0.5f.roundPx())
                layoutParams.apply {
                    weight = 1f
                    gravity = Gravity.BOTTOM
                    leftMargin = 12f.roundPx()
                    rightMargin = 15f.roundPx()
                    bottomMargin = 8f.roundPx()
                }
                line.layoutParams = layoutParams
                line.setBackgroundColor(Color.parseColor("#F0F0F0"))
                linearLayout.addView(getTitle("赠品"))
                linearLayout.addView(line)
                addView(
                    linearLayout,
                    LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
                )

                giftGoods.forEachIndexed { index, orderProductBean ->
                    addView(getOrderView(orderProductBean, dataBean.orderMainInfoDTO, true, giftGoods.lastIndex == index))
                }
                // 订单详情虚拟激励需要对接接口的激励数据
                excitationBeans.forEach { orderProductBean ->
                    addView(getOrderExcitationView(productEntity = orderProductBean))
                }
            }

            if (discountBeans.size > 0) {
                val linearLayout = LinearLayout(context)
                linearLayout.orientation = HORIZONTAL

                linearLayout.addView(getTitle("顺手买"))
                linearLayout.addView(getLine())
                addView(
                    linearLayout,
                    LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
                )
                discountBeans.forEachIndexed { index, orderProductBean ->
                    addView(getOrderView(orderProductBean, dataBean.orderMainInfoDTO, false, discountBeans.lastIndex == index))
                }
            }
        }

    }

    /**
     * @param productEntity 商品数据
     */
    private fun getOrderView(
        productEntity: OrderProductEntity,
        orderMainInfo: OrderEntity?,
        isActivity: Boolean = false,
        isLast: Boolean
    ): View {
        if (isFromIntegral) {
            val orderView = OrderDetailGoodsViewForIntegral(context)
            if (dataResponse?.orderMainInfoDTO?.orderType == OrderType.PAY_DIFFERENCE.name && (dataResponse?.orderMainInfoDTO?.orderStatus ?: 0) == 5) {
                productEntity.dynamicUnDeliverAmount = 0
            }

            when {
                (dataResponse?.orderMainInfoDTO?.orderStatus ?: 0) == 1 -> {
                    // 订单-待付款
                    orderView.setGoodsData(
                        productEntity,
                        productEntity.amount,
                        OrderDetailGoodsView.OrderType.UN_PAY,
                        isActivity,
                        isLast
                    )
                }

                (dataResponse?.orderMainInfoDTO?.orderStatus ?: 0) == 2 -> {
                    // 订单-待发货
                    orderView.setGoodsData(
                        productEntity,
                        productEntity.amount,
                        OrderDetailGoodsView.OrderType.UN_DELIVER,
                        isActivity,
                        isLast
                    )
                }

                (dataResponse?.orderMainInfoDTO?.orderStatus ?: 0) == 6 -> {
                    // 订单-已取消
                    if (TextUtils.isEmpty(dataResponse?.orderPayInfoV2DTO?.payMethodName)) {
                        // 未支付
                        orderView.setGoodsData(
                            productEntity,
                            productEntity.amount,
                            OrderDetailGoodsView.OrderType.CANCEL,
                            isActivity,
                            isLast
                        )
                    } else {
                        // 已支付
                        orderView.setGoodsData(
                            productEntity,
                            productEntity.amount,
                            OrderDetailGoodsView.OrderType.REFUND,
                            isActivity,
                            isLast
                        )
                    }
                }

                (dataResponse?.orderMainInfoDTO?.orderStatus ?: 0) == 7 -> {
                    // 订单-退款中
                    orderView.setGoodsData(
                        productEntity,
                        productEntity.amount,
                        OrderDetailGoodsView.OrderType.AFTER_SALE,
                        isActivity,
                        isLast
                    )
                }

                productEntity.availableAfterSaleAmount == 0 -> {
                    // 商品已全部售后||已全部取消||全部售后中==>不显示状态
                    when (productEntity.afterState) {
                        1 -> {
                            // ==>售后中
                            orderView.setGoodsData(
                                productEntity,
                                productEntity.amount,
                                OrderDetailGoodsView.OrderType.AFTER_SALE,
                                isActivity,
                                isLast
                            )
                        }

                        2 -> {
                            // sku全部售后完成==>已退款
                            orderView.setGoodsData(
                                productEntity,
                                productEntity.amount,
                                OrderDetailGoodsView.OrderType.REFUND,
                                isActivity,
                                isLast
                            )
                        }
                    }
                }

                productEntity.dynamicUnDeliverAmount == 0 -> {
                    // 该sku已全部发货（没有待发货的数量）
                    if ((dataResponse?.orderMainInfoDTO?.orderStatus ?: 0) == 5) {
                        // ==>已完成
                        orderView.setGoodsData(
                            productEntity,
                            productEntity.amount,
                            OrderDetailGoodsView.OrderType.COMPLETE,
                            isActivity,
                            isLast
                        )
                    } else {
                        // ==>已发货
                        orderView.setGoodsData(
                            productEntity,
                            productEntity.amount,
                            OrderDetailGoodsView.OrderType.DELIVER,
                            isActivity,
                            isLast
                        )
                    }
                }

                productEntity.deliverAmount != 0 -> {
                    // 该sku有已发货的数量&有待发货的数量==>部分发货
                    orderView.setGoodsData(
                        productEntity,
                        productEntity.amount,
                        OrderDetailGoodsView.OrderType.PART_DELIVER,
                        isActivity,
                        isLast
                    )
                }

                else -> {
                    // 还未发货的商品==>待发货
                    orderView.setGoodsData(
                        productEntity,
                        productEntity.amount,
                        OrderDetailGoodsView.OrderType.UN_DELIVER,
                        isActivity,
                        isLast
                    )
                }
            }

            return orderView
        } else {
            val orderView = OrderDetailGoodsView(context)
            if (dataResponse?.orderMainInfoDTO?.orderType == OrderType.PAY_DIFFERENCE.name && (dataResponse?.orderMainInfoDTO?.orderStatus ?: 0) == 5) {
                productEntity.dynamicUnDeliverAmount = 0
            }

            when {
                (dataResponse?.orderMainInfoDTO?.orderStatus ?: 0) == 1 -> {
                    // 订单-待付款
                    orderView.setGoodsData(
                        productEntity,
                        productEntity.amount,
                        OrderDetailGoodsView.OrderType.UN_PAY,
                        isActivity
                    )
                }

                (dataResponse?.orderMainInfoDTO?.orderStatus ?: 0) == 2 -> {
                    // 订单-待发货
                    orderView.setGoodsData(
                        productEntity,
                        productEntity.amount,
                        OrderDetailGoodsView.OrderType.UN_DELIVER,
                        isActivity
                    )
                }

                (dataResponse?.orderMainInfoDTO?.orderStatus ?: 0) == 6 -> {
                    // 订单-已取消
                    if (TextUtils.isEmpty(dataResponse?.orderPayInfoV2DTO?.payMethodName)) {
                        // 未支付
                        orderView.setGoodsData(
                            productEntity,
                            productEntity.amount,
                            OrderDetailGoodsView.OrderType.CANCEL,
                            isActivity
                        )
                    } else {
                        // 已支付
                        orderView.setGoodsData(
                            productEntity,
                            productEntity.amount,
                            OrderDetailGoodsView.OrderType.REFUND,
                            isActivity
                        )
                    }
                }

                (dataResponse?.orderMainInfoDTO?.orderStatus ?: 0) == 7 -> {
                    // 订单-退款中
                    orderView.setGoodsData(
                        productEntity,
                        productEntity.amount,
                        OrderDetailGoodsView.OrderType.AFTER_SALE,
                        isActivity
                    )
                }

                productEntity.availableAfterSaleAmount == 0 -> {
                    // 商品已全部售后||已全部取消||全部售后中==>不显示状态
                    when (productEntity.afterState) {
                        1 -> {
                            // ==>售后中
                            orderView.setGoodsData(
                                productEntity,
                                productEntity.amount,
                                OrderDetailGoodsView.OrderType.AFTER_SALE,
                                isActivity
                            )
                        }

                        2 -> {
                            // sku全部售后完成==>已退款
                            orderView.setGoodsData(
                                productEntity,
                                productEntity.amount,
                                OrderDetailGoodsView.OrderType.REFUND,
                                isActivity
                            )
                        }
                    }
                }

                productEntity.dynamicUnDeliverAmount == 0 -> {
                    // 该sku已全部发货（没有待发货的数量）
                    if ((dataResponse?.orderMainInfoDTO?.orderStatus ?: 0) == 5) {
                        // ==>已完成
                        orderView.setGoodsData(
                            productEntity,
                            productEntity.amount,
                            OrderDetailGoodsView.OrderType.COMPLETE,
                            isActivity
                        ) {
                            if (orderMainInfo?.isAfterSaleTimeLimit == true) {
                                context.toast("您的订单已经超过可售后期。如有任何疑问，请咨询客服。谢谢。")
                            } else {
                                // 跳转至售后申请页
                                dataResponse?.orderMainInfoDTO?.orderCode?.let {
                                    ARouter.getInstance().build(Router.ActivityScope.applyAfterSale)
                                        .withString(CommonConstant.BundleKey.ORDERNO, it)
                                        .withParcelable(
                                            CommonConstant.BundleKey.PARCELABLE_OBJECT,
                                            productEntity
                                        )
                                        .withString(
                                            CommonConstant.BundleKey.PRE_PAY_ORDER_TYPE,
                                            orderMainInfo?.orderType
                                        )
                                        .navigation()
                                }
                            }
                        }
                    } else {
                        // ==>已发货
                        orderView.setGoodsData(
                            productEntity,
                            productEntity.amount,
                            OrderDetailGoodsView.OrderType.DELIVER,
                            isActivity
                        ) {
                            if (orderMainInfo?.isAfterSaleTimeLimit == true) {
                                context.toast("您的订单已经超过可售后期。如有任何疑问，请咨询客服。谢谢。")
                            } else {
                                // 跳转至售后申请页
                                dataResponse?.orderMainInfoDTO?.orderCode?.let {
                                    ARouter.getInstance().build(Router.ActivityScope.applyAfterSale)
                                        .withString(CommonConstant.BundleKey.ORDERNO, it)
                                        .withParcelable(
                                            CommonConstant.BundleKey.PARCELABLE_OBJECT,
                                            productEntity
                                        )
                                        .withString(
                                            CommonConstant.BundleKey.PRE_PAY_ORDER_TYPE,
                                            orderMainInfo?.orderType
                                        )
                                        .navigation()
                                }
                            }
                        }
                    }
                }

                productEntity.deliverAmount != 0 -> {
                    // 该sku有已发货的数量&有待发货的数量==>部分发货
                    orderView.setGoodsData(
                        productEntity,
                        productEntity.amount,
                        OrderDetailGoodsView.OrderType.PART_DELIVER,
                        isActivity
                    ) {
                        if (orderMainInfo?.isAfterSaleTimeLimit == true) {
                            context.toast("您的订单已经超过可售后期。如有任何疑问，请咨询客服。谢谢。")
                        } else {
                            // 跳转至申请售后商品选择页
                            dataResponse?.orderMainInfoDTO?.orderCode?.let {
                                ARouter.getInstance().build(Router.ActivityScope.applyAfterSaleList)
                                    .withString(CommonConstant.BundleKey.ORDERNO, it)
                                    .withParcelable(CommonConstant.BundleKey.PARCELABLE_OBJECT, productEntity)
                                    .navigation()
                            }
                        }
                    }
                }

                else -> {
                    // 还未发货的商品==>待发货
                    orderView.setGoodsData(
                        productEntity,
                        productEntity.amount,
                        OrderDetailGoodsView.OrderType.UN_DELIVER,
                        isActivity
                    ) {
                        // 跳转至申请售后商品选择页
                        dataResponse?.orderMainInfoDTO?.orderCode?.let {
                            showCancelOrderCause(
                                orderId = it,
                                productEntity = productEntity
                            )
                        }
                    }
                }
            }

            orderView.setRepeatClickListener {
                //补差价订单点击商品不需要进入商品详情
                if (orderMainInfo?.orderType != OrderType.PAY_DIFFERENCE.name) {
                    jumpGoodsDetails(
                        spuCode = productEntity.spuCode,
                        skuCode = productEntity.skuCode,
                        sourceFrom = this@OrderDetailXView.sourceName,
                        isGift = 1 == productEntity.openSearch
                    )
                }
            }

            return orderView
        }
    }

    /**
     * 虚拟激励
     */
    private fun getOrderExcitationView(productEntity: OrderProductEntity): View {
        val orderExcitationView = OrderDetailExcitationCouponView(context)
        orderExcitationView.setExcitationData(
            productEntity = productEntity,
            number = productEntity.amount
        )

        return orderExcitationView
    }

    /**
     * 取消订单原因（未发货-填写退款信息-仅退款）
     */
    private fun showCancelOrderCause(orderId: String, productEntity: OrderProductEntity) {
        afterSaleViewModel.getRefundReasonList(
            "9"
        ).observeForever {
            val arrayList = mutableListOf<RefundReasonListResponseX.DataBean>()
            it.response?.let { response ->
                response.data?.let { it1 -> arrayList.addAll(it1) }
            }
            supportFragmentManager?.let {
                OrderDialogFragmentHelper.showCancelOrderDialog(
                    context,
                    it,
                    helperType = OrderDialogFragmentHelper.HelperType.CANCEL_DELIVERY,
                    arrayList = arrayList
                ) { result ->
                    val resultNew = result as CancelOrderModel
                    val request = ApplyAfterSalePackageRequest(
                        orderCode = orderId,
                        reason = resultNew.content,
                        details = mutableListOf()
                    )
                    request.details.add(
                        ApplyAfterSalePackageRequest.AfterSaleProductBean(
                            orderDetailId = productEntity.id,
                            quantity = productEntity.unDeliverAmount,
                            refundAmount = productEntity.price,
                            skuCode = productEntity.skuCode
                        )
                    )

                    applyRefund2CancelOrderListener?.onApplyRefundCause(request = request)
                }
            }
        }
    }

    private fun getTitle(title: String): View {
        val textView = TextView(context)
        textView.setTextColor(Color.BLACK)
        textView.textSize = 14f
        textView.text = title
        val layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
        layoutParams.leftMargin = 16f.roundPx()
        layoutParams.topMargin = 5f.roundPx()
        textView.layoutParams = layoutParams
        return textView
    }

    private fun getLine(): View {
        val line = View(context)
        val layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, 0.5f.roundPx())
        layoutParams.leftMargin = 8f.roundPx()
        layoutParams.rightMargin = 15f.roundPx()
        layoutParams.topMargin = 14f.roundPx()
        line.layoutParams = layoutParams
        line.setBackgroundColor(Color.parseColor("#F0F0F0"))
        return line
    }

    private fun getPresaleTips(date: String): View {
        val textView = SuperTextView(context)
        textView.setLeftDrawable(R.mipmap.lib_order_ic_clock)
        textView.compoundDrawablePadding = 4f.roundPx()
        textView.setPadding(8f.roundPx(), 8f.roundPx(), 8f.roundPx(), 8f.roundPx())
        textView.textSize = 12f
        textView.setTextColor_(Color.parseColor("#D7A462"))
        textView.setRadius(4f.roundPx().toFloat())
        textView.setStrokeColor(Color.parseColor("#D7A462"))
        textView.setStrokeWidth(0.5f.roundPx())
        textView.setBackgroundColor_(Color.parseColor("#FBF6EF"))
        textView.text = date
        textView.isClickable = false

        val layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        layoutParams.leftMargin = 16f.roundPx()
        layoutParams.rightMargin = 16f.roundPx()
        textView.layoutParams = layoutParams
        return textView
    }

    interface ApplyRefund2CancelOrderListener {
        /**
         * 申请退款原因回调，执行申请退款请求
         */
        fun onApplyRefundCause(request: ApplyAfterSalePackageRequest)
    }
}