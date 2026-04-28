package com.sisyphe.order.activity

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextPaint
import android.text.TextUtils
import android.text.style.ClickableSpan
import android.view.View
import android.view.WindowManager
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.core.widget.NestedScrollView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.OrderViewModel
import com.gyf.immersionbar.ImmersionBar
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.dismissLoading
import com.sisyphe.framework.event.IntegralOrderDeleteEvent
import com.sisyphe.framework.event.OrderListFragmentEvent
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.showLoading
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.entity.DeliveryDetailsRunningWaterEntity
import com.sisyphe.gaea.entity.LogisticsEntity
import com.sisyphe.gaea.entity.OrderProductEntity
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.gaea.pojo.order.request.OrderNewCancelRequest
import com.sisyphe.gaea.pojo.order.request.OrderNewRequest
import com.sisyphe.gaea.pojo.order.response.OrderDetailV2lResponseX
import com.sisyphe.gaea.pojo.order.response.OrderType
import com.sisyphe.login.event.LoginResultEvent
import com.sisyphe.mobile.databinding.ActivityIntegralOrderDetailBinding

import com.sisyphe.framework.networkAvailable
import com.sisyphe.mobile.R
import com.sisyphe.order.dialog.OrderDialogHelper
import com.sisyphe.order.dialog.OrderLoadingDialog
import com.sisyphe.order.dialog.OrderLoadingDialogUtil
import com.sisyphe.order.event.PaySuccessEvent
import com.sisyphe.order.widget.dialog.OrderDialogFragmentHelper
import com.sisyphe.order.widget.dialog.showIntegralOrderRetain
import com.sisyphe.toolkit.BigDecimalUtils
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.onFilterShakeClick
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.util.Timer
import java.util.TimerTask
import kotlin.collections.set
import kotlin.math.abs


@Route(path = Router.ActivityScope.integralOrderDetailActivity, name = "积分订单详情")
@AndroidEntryPoint
class IntegralOrderDetailActivity : AppCompatActivity(), View.OnClickListener {

    private lateinit var binding: ActivityIntegralOrderDetailBinding

    @Autowired(name = CommonConstant.BundleKey.ORDERNO)
    @JvmField
    var orderCode: String? = null

    private val orderViewModel: OrderViewModel by viewModels()

    private var isPayGetTradeAmount = false

    private var leftTime = 0L

    private var timer: Timer? = null

    /**
     * 是否第一次打开
     */
    private var isFirstOpen = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIntegralOrderDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ImmersionBar.with(this)
            .statusBarView(binding.statusBar)
            .init()

        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)

        binding.libOrderActivityOrderDetailFailed.setRefreshShow(true)
        binding.libOrderActivityOrderDetailFailed.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                loadData()
            }
        })
        initView()
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        loadData()
    }

    private fun loadData() {
        // 获取积分订单详情
        if (!TextUtils.isEmpty(orderCode)) {
            orderCode?.let { orderCode ->
                orderViewModel.doGetIntegralOrderDetail(orderCode).observe(this) { response ->
                    when (response) {
                        is RemoteWrapResponse.Error -> {
                            if (401 == response.errorResponse?.errorType) {
                                toast("登录失效")
                            } else {
                                initFailedView(type = FailedView.V2_FAILED_FAIL)
                                binding.libOrderActivityOrderDetailNavBack.loadSrcImage(R.drawable.lib_framework_ic_back_dark)
                            }
                        }

                        is RemoteWrapResponse.Success -> {
                            initFailedView(type = FailedView.FAILED_NORMAL)
                            response.response?.data.apply {
                                if (null != this) {
                                    renderData(this)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun getCancelOrder() {
        if (!TextUtils.isEmpty(orderCode)) {
            orderCode?.let { orderCode ->
                orderViewModel.doGetOrderCancelStatus(orderCode).observe(this) {
                    val response = it.response
                    if (null != response) {
                        // 订单取消状态 1=取消中、2=取消成功、3=取消失败
                        when (response.data?.orderCancelStatus) {
                            "1" -> {
                                binding.btOrderCancel.isClickable = false
                                binding.btOrderCancel.alpha = 0.5f
                                binding.libOrderDetailTips.visibility = View.VISIBLE
                            }

                            "2" -> {
                                binding.btOrderCancel.isClickable = true
                                binding.btOrderCancel.alpha = 1f
                                binding.libOrderDetailTips.visibility = View.GONE
                            }

                            "3" -> {
                                binding.btOrderCancel.isClickable = true
                                binding.btOrderCancel.alpha = 1f
                                binding.libOrderDetailTips.visibility = View.GONE
                            }
                        }
                    }
                }
            }
        }
    }

    private fun initView() {
        binding.libOrderActivityDetailVBg.alpha = 0.0f

        with(binding.scroll001) {
            setOnScrollChangeListener { _: NestedScrollView?, _: Int, scrollY: Int, _: Int, _: Int ->
                val height = binding.libOrderCl001.measuredHeight / 2f
                when {
                    scrollY >= height -> {
                        binding.libOrderActivityDetailVBg.alpha = 1F
                        ImmersionBar.with(this@IntegralOrderDetailActivity)
                            .statusBarDarkFont(true)
                            .init()

                        binding.libOrderActivityOrderDetailNavBack.loadSrcImage(R.drawable.lib_framework_ic_back_dark)

                        binding.libOrderActivityOrderListTvTitle.setTextColor(
                            ContextCompat.getColor(
                                this@IntegralOrderDetailActivity,
                                android.R.color.black
                            )
                        )
                        binding.libOrderActivityOrderListTvTitle.visibility = View.VISIBLE
                    }

                    scrollY < height && scrollY > 10 -> {
                        ImmersionBar.with(this@IntegralOrderDetailActivity)
                            .statusBarDarkFont(false)
                            .init()

                        binding.libOrderActivityOrderDetailNavBack.loadSrcImage(R.drawable.lib_framework_ic_back_light)

                        binding.libOrderActivityOrderListTvTitle.setTextColor(
                            ContextCompat.getColor(
                                this@IntegralOrderDetailActivity,
                                android.R.color.white
                            )
                        )
                        binding.libOrderActivityOrderListTvTitle.visibility = View.VISIBLE
                        binding.libOrderActivityDetailVBg.alpha = scrollY * 1f / height
                    }

                    scrollY <= 10 -> {
                        binding.libOrderActivityDetailVBg.alpha = 0F
                        binding.libOrderActivityOrderListTvTitle.visibility = View.GONE
                    }
                }
            }
        }

        binding.libOrderActivityOrderDetailNavBack.setRepeatClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        if (!isFirstOpen) {
            loadData()
        }
        isFirstOpen = false
    }

    private fun jumpPay(payOrderCode: String?, payMoney: String, payTime: String, predictIntegral: String, orderType: String, tradeModel: String) {
        ARouter.getInstance().build(Router.ActivityScope.orderPayCashierAct)
            .withString(CommonConstant.BundleKey.PRE_PAY_CODE, payOrderCode)
            .withLong(CommonConstant.BundleKey.PRE_PAY_TIME, payTime.toLong())
            .withString(CommonConstant.BundleKey.PRE_PAY_MONEY, payMoney)
            .withString(CommonConstant.BundleKey.PRE_PAY_INTEGRAL, predictIntegral)
            .withString(CommonConstant.BundleKey.PRE_PAY_ORDER_TYPE, orderType)
            .withString(CommonConstant.BundleKey.ORDER_TRADE_MODEL, tradeModel)
            .withBoolean(CommonConstant.BundleKey.IS_INTEGRAL_EXCHANGE, true)
            .navigation()

        finish()
    }

    /**
     * 清楚地址模块顶部的间距（当物流信息模块隐藏时使用）
     */
    private fun clearTopPaddingForAddressModule() {
        binding.libOrderCl002.apply {
            layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                setMargins(0, 0, 0, 0)
            }
        }
    }

    /**
     * 渲染订单详情页面
     */
    private fun renderData(dataBean: OrderDetailV2lResponseX.DataBean) {
        if (2 == dataBean.orderMainInfoDTO.orderStatus) {
            getCancelOrder()
        }

        renderAddress(dataBean)

        binding.activityIntegralOrderDetailPropertiesModule.insert(dataBean)
        binding.activityIntegralOrderDetailPropertiesModule.setOnInvoiceClick {
            when (it) {
                1 -> {
                    /* 申请开票 */
                    orderCode?.apply {
                        OrderDialogHelper.showSelectInvoice(supportFragmentManager, this, windowHeight = binding.root.measuredHeight) {
                            loadData()
                        }
                    }
                }

                2 -> {
                    /* 修改发票 */
                    orderCode?.apply {
                        OrderDialogHelper.showSelectInvoice(supportFragmentManager, this, isModify = true, windowHeight = binding.root.measuredHeight)
                    }
                }

                3 -> {
                    /* 发票详情 */
                    ARouter.getInstance().build(Router.ActivityScope.invoiceList)
                        .withString(CommonConstant.BundleKey.ORDERNO, orderCode)
                        .navigation()
                }
            }
        }

        when {
            1 == dataBean.orderMainInfoDTO.isDeletedClient -> {
                // 订单已删除
                initFailedView("该订单已被删除", FailedView.V2_DELETE)
                binding.libOrderActivityOrderDetailNavBack.loadSrcImage(R.drawable.lib_framework_ic_back_dark)
            }

            isPayGetTradeAmount -> {
                //是否点击支付按钮，获取最新的支付信息
                isPayGetTradeAmount = false
                jumpPay(
                    dataBean.orderMainInfoDTO.orderCode,
                    dataBean.orderMainInfoDTO.tradeAmount.toString(),
                    dataBean.orderMainInfoDTO.payRemainingTime,
                    dataBean.orderMainInfoDTO.predictIntegral.toString(),
                    dataBean.orderMainInfoDTO.orderType ?: "",
                    dataBean.orderMainInfoDTO.tradeModel ?: ""
                )
            }

            else -> {
                // 订单发货信息->第一个发货信息->最新状态(App下单信息+出货详细信息流+物流包裹跟踪信息)
                when (dataBean.orderMainInfoDTO.orderStatus) {
                    1, 6, 7 -> {
                        //待付款,交易取消,退款中 不显示配送信息
                        binding.libOrderDetailLogistics.visibility = View.GONE
                        clearTopPaddingForAddressModule()
                    }

                    else -> {
                        dealData(dataBean)

                        if (dataBean.appOrderDeliveryDetailsDTOS.size > 0 && dataBean.appOrderDeliveryDetailsDTOS[0].detailsRunningWaterDTOS.size > 0) {
                            var lastRunningWater: DeliveryDetailsRunningWaterEntity? = null
                            for (i in 0 until dataBean.appOrderDeliveryDetailsDTOS.size) {
                                val runningWater = dataBean.appOrderDeliveryDetailsDTOS[i]
                                if (runningWater.detailsRunningWaterDTOS[0].deliveryType == "TRANSPORTING") {
                                    lastRunningWater = runningWater.detailsRunningWaterDTOS[0]
                                    break
                                }
                            }

                            if (lastRunningWater == null) {
                                lastRunningWater = dataBean.appOrderDeliveryDetailsDTOS[0].detailsRunningWaterDTOS[0]
                            }

                            when (lastRunningWater.deliveryType) {
                                "CREATE_ORDER" -> {
                                    binding.libOrderDetailLogisticsImage.setImageResource(
                                        R.mipmap.lib_order_ic_detail_logistics_make
                                    )
                                }

                                "TASK_CREATE_SUCCESS" -> {
                                    binding.libOrderDetailLogisticsImage.setImageResource(
                                        R.mipmap.lib_order_ic_detail_logistics_package
                                    )
                                }

                                "INVALID_ING" -> {
                                    binding.libOrderDetailLogisticsImage.setImageResource(
                                        R.mipmap.lib_order_ic_detail_logistics_make
                                    )
                                }

                                "INVALID_SUCCESS_SYSTEM", "INVALID_SUCCESS_USER" -> {
                                    binding.libOrderDetailLogisticsImage.setImageResource(R.mipmap.lib_order_ic_detail_logistics_sure)
                                }

                                "INVALID_FAIL" -> {
                                    binding.libOrderDetailLogisticsImage.setImageResource(R.mipmap.lib_order_ic_detail_logistics_cancel)
                                }

                                else -> {
                                    binding.libOrderDetailLogisticsImage.setImageResource(R.mipmap.lib_order_ic_detail_logistics_transport)
                                }
                            }

                            binding.libOrderDetailLogisticsTitle.text = lastRunningWater.content

                            binding.libOrderDetailLogisticsTime.text = lastRunningWater.time

                            binding.libOrderDetailLogistics.visibility = View.VISIBLE

                        } else {
                            // 没有配货信息
                            binding.libOrderDetailLogistics.visibility = View.GONE
                            clearTopPaddingForAddressModule()
                        }

                        binding.libOrderDetailLogistics.setRepeatClickListener {
                            dataBean.appOrderDeliveryDetailsDTOS.let { appOrderDeliveryDetails ->
                                if (appOrderDeliveryDetails.size > 1) {
                                    ARouter.getInstance()
                                        .build(Router.ActivityScope.orderLogisticsList)
                                        .withParcelable(CommonConstant.BundleKey.ORDER_DETAIL_ENTITY, dataBean)
                                        .navigation()
                                } else if (appOrderDeliveryDetails.size == 1) {
                                    ARouter.getInstance()
                                        .build(Router.ActivityScope.orderLogisticsDetailNew)
                                        .withParcelable(CommonConstant.BundleKey.ORDER_DETAIL_ENTITY, dataBean)
                                        .withString(CommonConstant.BundleKey.DATA, "")
                                        .withInt(CommonConstant.BundleKey.NUM, 0)
                                        .navigation()
                                }
                            }
                        }
                    }
                }

                binding.libOrderDetailPackageGoods.setGoodsData(dataBean, true)

                binding.llToPay.visibility = View.GONE

                //顶部状态显示，按钮显示
                when (dataBean.orderMainInfoDTO.orderStatus) {
                    //订单状态1:待付款;2:待发货;3:部分发货;4:待收货;5:已完成;6:已取消;7:退款中 ,
                    1 -> {
                        /* 待付款 */
                        binding.topBg.setImageResource(R.mipmap.lib_order_ic_detail_top_red)
                        binding.tvStatusName.text = dataBean.orderMainInfoDTO.orderStatusMark ?: "待付款"

                        binding.tvStatusTime.visibility = View.GONE
                        binding.btOrderCancel.visibility = View.VISIBLE
                        binding.btOrderConfirmPay.visibility = View.VISIBLE
                        binding.btOrderConfirmPay2.visibility = View.VISIBLE
                        binding.btOrderComfirmReceipt.visibility = View.GONE
                        binding.btOrderDelete.visibility = View.GONE

                        val remainingTime = dataBean.orderMainInfoDTO.payRemainingTime
                        if (remainingTime.startsWith("-")) {
                            binding.tvStatusRemark.text = ""
                        } else {
                            binding.llToPay.visibility = View.VISIBLE
                            binding.tvStatusRemark.text = getStrTimeFen(dataBean.orderMainInfoDTO.payRemainingTime)
                            binding.tvPriceToPay.text =
                                BigDecimalUtils.formatPrice(dataBean.orderMainInfoDTO.tradeAmount.toString())
                            if (timer != null) {
                                timer?.cancel()
                            }
                            countDown(dataBean.orderMainInfoDTO.payRemainingTime)
                        }
                    }

                    2 -> {
                        /* 待发货 */
                        binding.topBg.setImageResource(R.mipmap.lib_order_ic_detail_top_yellow)
                        binding.tvStatusName.text = dataBean.orderMainInfoDTO.orderStatusMark ?: "待发货"
                        binding.tvStatusRemark.text = dataBean.orderMainInfoDTO.orderStatusShowMark ?: "请耐心等待我们正在为您加速备货"
                        binding.tvStatusTime.visibility = View.GONE
                        binding.btOrderCancel.visibility = View.GONE
                        binding.btOrderConfirmPay.visibility = View.GONE
                        binding.btOrderConfirmPay2.visibility = View.GONE
                        binding.btOrderComfirmReceipt.visibility = View.GONE
                        binding.btOrderDelete.visibility = View.GONE
                    }

                    3 -> {
                        binding.topBg.setImageResource(R.mipmap.lib_order_ic_detail_top_yellow)
                        binding.tvStatusName.text = dataBean.orderMainInfoDTO.orderStatusMark ?: "部分发货"
                        binding.tvStatusRemark.text =
                            dataBean.orderMainInfoDTO.orderStatusShowMark ?: "您的订单将分成多个包裹进行发货，请关注订单详情中各个包裹的物流追踪。抱歉给您带来不便，如有疑问请咨询客服。"
                        binding.tvStatusTime.visibility = View.GONE
                        binding.btOrderCancel.visibility = View.GONE
                        binding.btOrderConfirmPay.visibility = View.GONE
                        binding.btOrderConfirmPay2.visibility = View.GONE
                        binding.btOrderComfirmReceipt.visibility = View.GONE
                        binding.btOrderDelete.visibility = View.GONE
                    }

                    4 -> {
                        binding.topBg.setImageResource(R.mipmap.lib_order_ic_detail_top_yellow)
                        binding.tvStatusName.text = dataBean.orderMainInfoDTO.orderStatusMark ?: "待收货"
                        binding.tvStatusRemark.text = dataBean.orderMainInfoDTO.orderStatusShowMark ?: "订单已发货，等待签收，如有疑问请联系客服。"
                        binding.tvStatusTime.visibility = View.VISIBLE

                        val countDownStr = getStrTimeDay(dataBean.orderMainInfoDTO.receiptRemainingTime)
                        if ("还剩0天0小时0分 自动确认" == countDownStr.toString()) {
                            binding.tvStatusTime.visibility = View.GONE
                        } else {
                            binding.tvStatusTime.text = countDownStr
                            binding.tvStatusTime.visibility = View.VISIBLE
                        }

                        binding.btOrderCancel.visibility = View.GONE
                        binding.btOrderConfirmPay.visibility = View.GONE
                        binding.btOrderConfirmPay2.visibility = View.GONE
                        binding.btOrderComfirmReceipt.visibility = View.VISIBLE
                        binding.btOrderDelete.visibility = View.GONE
                    }

                    5 -> {
                        binding.topBg.setImageResource(R.mipmap.lib_order_ic_detail_top_green)
                        binding.tvStatusName.text = dataBean.orderMainInfoDTO.orderStatusMark ?: "已完成"

                        //补差价订单提示改变
                        binding.tvStatusRemark.text = dataBean.orderMainInfoDTO.orderStatusShowMark ?: run {
                            if (dataBean.orderMainInfoDTO.orderType == OrderType.PAY_DIFFERENCE.name) {
                                "订单已完成，15日内可申请售后"
                            } else {
                                "订单已完成，全部包裹确认收货后15日内可申请售后。"
                            }
                        }

                        binding.tvStatusTime.visibility = View.GONE
                        binding.btOrderCancel.visibility = View.GONE
                        binding.btOrderConfirmPay.visibility = View.GONE
                        binding.btOrderConfirmPay2.visibility = View.GONE
                        binding.btOrderComfirmReceipt.visibility = View.GONE

                        binding.btOrderDelete.visibility = View.VISIBLE
                    }

                    6 -> {
                        binding.topBg.setImageResource(R.mipmap.lib_order_ic_detail_top_gray)
                        binding.tvStatusName.text = dataBean.orderMainInfoDTO.orderStatusMark ?: "已取消"
                        binding.tvStatusRemark.text = dataBean.orderMainInfoDTO.orderStatusShowMark ?: ("原因：" + dataBean.orderMainInfoDTO.cancelReason)
                        binding.tvStatusTime.visibility = View.GONE
                        binding.btOrderCancel.visibility = View.GONE
                        binding.btOrderConfirmPay.visibility = View.GONE
                        binding.btOrderConfirmPay2.visibility = View.GONE
                        binding.btOrderComfirmReceipt.visibility = View.GONE

                        binding.btOrderDelete.visibility = View.VISIBLE
                    }

                    7 -> {
                        binding.topBg.setImageResource(R.mipmap.lib_order_ic_detail_top_yellow)
                        binding.tvStatusName.text = dataBean.orderMainInfoDTO.orderStatusMark ?: "退款中"
                        binding.tvStatusRemark.text = dataBean.orderMainInfoDTO.orderStatusShowMark ?: "您的订单已取消，系统正在为您进行退款，请耐心等待，如有疑问请咨询客服。谢谢。"
                        binding.tvStatusTime.visibility = View.GONE
                        binding.btOrderCancel.visibility = View.GONE
                        binding.btOrderConfirmPay.visibility = View.GONE
                        binding.btOrderConfirmPay2.visibility = View.GONE
                        binding.btOrderComfirmReceipt.visibility = View.GONE

                        binding.btOrderDelete.visibility = View.GONE
                    }
                }

                binding.btOrderCancel.setRepeatClickListener(this)

                binding.btOrderConfirmPay.onFilterShakeClick(500) {
                    isPayGetTradeAmount = true
                    loadData()
                }
                binding.btOrderConfirmPay2.onFilterShakeClick(500) {
                    isPayGetTradeAmount = true
                    loadData()
                }
                binding.btOrderDelete.onFilterShakeClick(500) {
                    OrderDialogFragmentHelper.showQuitDialog(this, "确认删除该订单？") {
                        orderViewModel.doDeleteOrder(
                            OrderNewRequest(dataBean.orderMainInfoDTO.orderCode)
                        ).observe(this) { wrapResponse ->
                            val successResponse = wrapResponse.response
                            if (null != successResponse) {
                                EventBus.getDefault().post(IntegralOrderDeleteEvent(dataBean.orderMainInfoDTO.orderCode))
                                deleteOrderSuccess()
                            }
                        }
                    }
                }
                if (dataBean.orderMainInfoDTO.isAfterSales == 1) {
                    binding.btOrderAfterSaleRecord.visibility = View.VISIBLE
                } else {
                    binding.btOrderAfterSaleRecord.visibility = View.GONE
                }
                binding.btOrderAfterSaleRecord.setRepeatClickListener(this)
                binding.btOrderComfirmReceipt.setRepeatClickListener(this)


            }
        }

        //底部没有按钮显示则隐藏底部阴影
        if (binding.btOrderDelete.visibility != View.VISIBLE &&
            binding.btOrderAfterSaleRecord.visibility != View.VISIBLE &&
            binding.btOrderCancel.visibility != View.VISIBLE &&
            binding.btOrderComfirmReceipt.visibility != View.VISIBLE &&
            binding.btOrderConfirmPay2.visibility != View.VISIBLE
        ) {
            binding.activityIntegralOrderDetailBottomShadow.visibility = View.GONE
        } else {
            binding.activityIntegralOrderDetailBottomShadow.visibility = View.VISIBLE
        }
    }

    /**
     * 渲染收货地址模块
     */
    private fun renderAddress(dataBean: OrderDetailV2lResponseX.DataBean) {
        //判断是否为部差价订单，补差价订单不展示收获地址
        if (null != dataBean.orderConsigneeInfoV2DTO) {
            if (dataBean.orderMainInfoDTO.orderType != OrderType.PAY_DIFFERENCE.name) {
                binding.libOrderCl002.visibility = View.VISIBLE
                //收货信息显示
                binding.tvAddressUserName.text = dataBean.orderConsigneeInfoV2DTO?.consignee

                binding.tvAddressUserPhone.text = String.format(
                    "%s %s",
                    dataBean.orderConsigneeInfoV2DTO?.consigneePhoneAreaCode,
                    dataBean.orderConsigneeInfoV2DTO?.consigneePhone
                )

                val addressStr = StringBuffer()
                addressStr.append(dataBean.orderConsigneeInfoV2DTO?.provinceName)
                addressStr.append(dataBean.orderConsigneeInfoV2DTO?.cityName)
                addressStr.append(dataBean.orderConsigneeInfoV2DTO?.districtName)
                addressStr.append(" ")
                addressStr.append(dataBean.orderConsigneeInfoV2DTO?.addressDetail)
                binding.tvAddressName.text = addressStr.toString()
            }
        } else {
            binding.libOrderDetailLogistics.visibility = View.GONE
            binding.libOrderCl002.visibility = View.GONE
        }
    }

    private fun getStrTimeFen(payRemainingTime: String?): SpannableStringBuilder {
        val interval = abs((payRemainingTime ?: "0").toLong())
        val timeH = interval / (1000 * 60 * 60)
        val clickString0 = SpannableString(timeH.toString())
        setClickSpan(clickString0) {}
        val clickString1 = SpannableString(((interval % (1000 * 60 * 60)) / (1000 * 60)).toString())
        setClickSpan(clickString1) {}
        val clickString2 = SpannableString((((interval % (1000 * 60 * 60)) % (1000 * 60)) / 1000).toString())
        setClickSpan(clickString2) {}
        return SpannableStringBuilder().apply {
            append("剩余：")
            if (timeH > 0) {
                append(clickString0).append("时")
            }
            append(clickString1).append("分")
            append(clickString2).append("秒")
        }
    }

    private fun getStrTimeDay(payRemainingTime: String?): SpannableStringBuilder {
        val builder = SpannableStringBuilder().append("还剩")

        if (payRemainingTime != null) {
            try {
                val interval = payRemainingTime.toLong() / 60000
                val intervalH = interval / 60

                val clickString1 = SpannableString((intervalH / 24).toString())
                setClickSpan(clickString1) {}

                val clickString2 = SpannableString((intervalH % 24).toString())
                setClickSpan(clickString2) {}

                val clickString3 = SpannableString((interval % 60).toString())
                setClickSpan(clickString3) {}

                builder.append(clickString1)
                    .append("天")
                    .append(clickString2)
                    .append("小时")
                    .append(clickString3)
                    .append("分")
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        builder.append(" 自动确认")
        return builder
    }

    /**
     * 设置点击span
     */
    private fun setClickSpan(spannableString: SpannableString, clickBlock: ((widget: View) -> Unit)) {
        spannableString.setSpan(object : ClickableSpan() {
            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.isUnderlineText = false
                ds.color = Color.WHITE
                ds.clearShadowLayer()
                ds.typeface = Typeface.DEFAULT_BOLD
                ds.textSize = 16f.roundPx().toFloat()
            }

            override fun onClick(widget: View) {
                clickBlock.invoke(widget)
            }
        }, 0, spannableString.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    }

    private var mHandler = object : Handler(Looper.getMainLooper()) {
        override fun handleMessage(msg: Message) {
            super.handleMessage(msg)
            binding.tvStatusRemark.text = getStrTimeFen(leftTime.toString())
        }
    }

    private fun countDown(payRemainingTime: String?) {
        if (payRemainingTime != null) {
            val end = payRemainingTime.toLong()
            leftTime = abs(end)
            //延迟0毫秒（即立即执行）开始，每隔1000毫秒执行一次
            timer = Timer()
            timer?.schedule(object : TimerTask() {
                override fun run() {
                    if (leftTime >= 1000) {
                        leftTime -= 1000
                        mHandler.sendEmptyMessage(0)
                    } else {
                        if (timer != null) {
                            timer?.cancel()
                        }
                        runOnUiThread {
                            loadData()
                        }
                    }
                }
            }, 1000, 1000)
        }
    }

    private fun confirmOrderSuccess() {
        toast("确认收货成功")
        loadData()
        needRefreshOrderList()
    }

    private fun deleteOrderSuccess() {
        needRefreshOrderList()
        finish()
    }

    override fun onClick(v: View) {
        when (v.id) {
            R.id.bt_order_cancel -> {
                //取消订单
                requestCancelOrderRetainInfo()
            }

            R.id.bt_order_after_sale_record -> {
                // 积分售后记录
                ARouter.getInstance().build(Router.ActivityScope.integralAfterSaleListActivity)
                    .withString(CommonConstant.BundleKey.ORDERNO, orderCode)
                    .navigation()
            }

            R.id.bt_order_comfirm_receipt -> {
                //确认收货
                OrderDialogFragmentHelper.showQuitDialog(this, "确认收货？") {
                    orderViewModel.doConfirmOrder(OrderNewRequest(orderCode ?: "")).observe(this) {
                        val response = it.response
                        if (null != response) {
                            confirmOrderSuccess()
                        }
                    }
                }
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        if (event is PaySuccessEvent) {
            if (timer != null) {
                timer?.cancel()
            }
            loadData()
        } else if (event is LoginResultEvent) {
            //是否登录成功，登录成功者取用户信息保存，并通知更新用户信息
            val resultCode = event.resultCode
            if (resultCode == 0) {
                //登录成功
                loadData()
            }
        }
    }

    /**
     * App下单信息+出货详细信息流+物流包裹跟踪信息
     */
    private fun dealData(dataBean: OrderDetailV2lResponseX.DataBean) {
        val orderDetailAllList = mutableMapOf<String, OrderProductEntity?>()
        val orderDetailAllLogistics = mutableMapOf<String, LogisticsEntity?>()
        dataBean.orderDetailV2DTOList.forEach { orderProduct ->
            orderProduct.isPresell =
                if (orderProduct.preSalesActivityId.isNotEmpty()) {
                    1
                } else {
                    0
                }
            orderProduct.mergedIds.forEach { id ->
                orderDetailAllList[id] = orderProduct
            }
        }
        dataBean.orderLogisticsV2DTOS.forEach { logistics ->
            orderDetailAllLogistics[logistics.distributionCode] = logistics
        }
        dataBean.appOrderDeliveryDetailsDTOS.forEach { appOrderDeliveryDetailsEntity ->
            dealLogistics(appOrderDeliveryDetailsEntity.detailsRunningWaterDTOS)
            // 出货订单商品明细
            appOrderDeliveryDetailsEntity.orderDetailV2DTOList.clear()
            appOrderDeliveryDetailsEntity.deliverTotalAmount = 0
            appOrderDeliveryDetailsEntity.orderLogisticsDetailDTOS.forEach { productId ->
                appOrderDeliveryDetailsEntity.deliverTotalAmount += productId.deliverAmount
                orderDetailAllList[productId.businessDetailId]?.let {
                    appOrderDeliveryDetailsEntity.orderDetailV2DTOList.add(it)
                }
            }
            // 快递公司
            orderDetailAllLogistics[appOrderDeliveryDetailsEntity.distributionCode]?.let {
                appOrderDeliveryDetailsEntity.orderLogisticsEntity = it
            }
        }
        orderDetailAllList.clear()
        orderDetailAllLogistics.clear()
    }

    /**
     * 物流包裹跟踪信息
     */
    private fun dealLogistics(traceList: MutableList<DeliveryDetailsRunningWaterEntity>) {
        // list转Map
        val mLogisticsTrackingDetails = mutableMapOf<String, MutableList<DeliveryDetailsRunningWaterEntity>>()
        traceList.forEach {
            when (it.deliveryType) {
                "CREATE_ORDER" -> {
                    if (mLogisticsTrackingDetails["1"] == null) {
                        mLogisticsTrackingDetails["1"] = mutableListOf()
                    }
                    mLogisticsTrackingDetails["1"]?.add(it)
                }

                "TASK_CREATE_SUCCESS" -> {
                    if (mLogisticsTrackingDetails["2"] == null) {
                        mLogisticsTrackingDetails["2"] = mutableListOf()
                    }
                    mLogisticsTrackingDetails["2"]?.add(it)
                }

                "INVALID_ING" -> {
                    if (mLogisticsTrackingDetails["3"] == null) {
                        mLogisticsTrackingDetails["3"] = mutableListOf()
                    }
                    mLogisticsTrackingDetails["3"]?.add(it)
                }

                "INVALID_SUCCESS_SYSTEM", "INVALID_SUCCESS_USER" -> {
                    if (mLogisticsTrackingDetails["4"] == null) {
                        mLogisticsTrackingDetails["4"] = mutableListOf()
                    }
                    mLogisticsTrackingDetails["4"]?.add(it)
                }

                "INVALID_FAIL" -> {
                    if (mLogisticsTrackingDetails["5"] == null) {
                        mLogisticsTrackingDetails["5"] = mutableListOf()
                    }
                    mLogisticsTrackingDetails["5"]?.add(it)
                }

                "STORED" -> {
                    if (mLogisticsTrackingDetails["7"] == null) {
                        mLogisticsTrackingDetails["7"] = mutableListOf()
                    }
                    mLogisticsTrackingDetails["7"]?.add(it)
                }

                "DELIVERED" -> {
                    if (mLogisticsTrackingDetails["7"] == null) {
                        mLogisticsTrackingDetails["7"] = mutableListOf()
                    }
                    mLogisticsTrackingDetails["7"]?.add(it)
                }

                "TRANSPORTING" -> {
                    if (mLogisticsTrackingDetails["8"] == null) {
                        mLogisticsTrackingDetails["8"] = mutableListOf()
                    }
                    mLogisticsTrackingDetails["8"]?.add(it)
                }

                "SIGNED" -> {
                    if (mLogisticsTrackingDetails["9"] == null) {
                        mLogisticsTrackingDetails["9"] = mutableListOf()
                    }
                    mLogisticsTrackingDetails["9"]?.add(it)
                }

                "RETURN" -> {
                    if (mLogisticsTrackingDetails["10"] == null) {
                        mLogisticsTrackingDetails["10"] = mutableListOf()
                    }
                    mLogisticsTrackingDetails["10"]?.add(it)
                }

                "RETURN_SIGNED" -> {
                    if (mLogisticsTrackingDetails["11"] == null) {
                        mLogisticsTrackingDetails["11"] = mutableListOf()
                    }
                    mLogisticsTrackingDetails["11"]?.add(it)
                }

                else -> {
                    if (mLogisticsTrackingDetails["12"] == null) {
                        mLogisticsTrackingDetails["12"] = mutableListOf()
                    }
                    mLogisticsTrackingDetails["12"]?.add(it)
                }
            }
        }
        traceList.clear()
        mLogisticsTrackingDetails.forEach {
            val stateStr = when (it.key) {
                "7" -> "已发货"
                "8" -> "运输中"
                "9" -> "已签收"
                "10" -> "退件中"
                "11" -> "已退件签收"
                "12" -> "异常"
                else -> ""
            }
            it.value.forEach { it1 ->
                if (it.value.indexOf(it1) == 0) {
                    it1.stateStr = stateStr
                }
                traceList.add(it1)
            }
        }
    }

    override fun onDestroy() {
        OrderLoadingDialogUtil.dismissLoadingDialog()
        super.onDestroy()
        if (timer != null) {
            timer?.cancel()
        }
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
    }

    private fun needRefreshOrderList() {
        EventBus.getDefault().post(OrderListFragmentEvent())
    }

    /**
     * 设置订单删除提示
     */
    private fun initFailedView(tips: String? = null, type: Int) {
        binding.libOrderActivityOrderDetailFailed.setFailedDataTips(tips)
        if (!this@IntegralOrderDetailActivity.networkAvailable()) {
            binding.libOrderActivityOrderDetailFailed.setFailedType(FailedView.V2_NET_FAIL)
        } else {
            binding.libOrderActivityOrderDetailFailed.setFailedType(type)
        }
    }

    /**
     * 设置添加屏幕的背景透明度 1,：全透明；0.5：半透明 0~1，取自己想到的透明度
     */
    private fun backgroundAlpha(isShow: Boolean) {
        val lp = window.attributes
        if (isShow) {
            lp.alpha = 0.6f
        } else {
            lp.alpha = 1f
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        window.attributes = lp
    }

    /**
     * 取消订单开启取消订单确认弹窗
     */
    private fun requestCancelOrderRetainInfo() {
        showLoading()

        showIntegralOrderRetain(
            mFragmentManager = supportFragmentManager,
            block = { isCancel ->
                dismissLoading()
                if (isCancel) {
                    doRequestCancelOrder()
                }
            }
        )
    }

    /**
     * 取消订单
     */
    private fun doRequestCancelOrder() {
        if (timer != null) {
            timer?.cancel()
        }

        OrderLoadingDialogUtil.showLoadingDialog(this, OrderLoadingDialog.LoadingStatus.LOADING, "已为您申请取消订单，请等待")

        orderViewModel.doCancelOrder(
            OrderNewCancelRequest(
                orderCode = orderCode,
                reason = "其他",
                restoreCart = false
            )
        ).observe(this) { cancelBean ->
            val response = cancelBean.response
            if (null != response) {
                loadData()
                OrderLoadingDialogUtil.showLoadingDialog(
                    this,
                    OrderLoadingDialog.LoadingStatus.SUCCESS,
                    response.message
                )
                needRefreshOrderList()
            } else {
                when (cancelBean?.errorResponse?.errorType) {
                    ErrorType.ORDER_WARN.code -> {
                        binding.btOrderCancel.isClickable = false
                        binding.btOrderCancel.alpha = 0.5f
                        binding.libOrderDetailTips.visibility = View.VISIBLE
                        OrderLoadingDialogUtil.showLoadingDialog(this, OrderLoadingDialog.LoadingStatus.WARN, cancelBean.errorResponse?.errorMessage ?: ErrorType.ORDER_WARN.errorMessage)
                    }

                    else -> {
                        OrderLoadingDialogUtil.showLoadingDialog(this, OrderLoadingDialog.LoadingStatus.FAILED, cancelBean.errorResponse?.errorMessage ?: ErrorType.OTHER.errorMessage)
                    }
                }
            }
            Handler(Looper.getMainLooper()).postDelayed({
                OrderLoadingDialogUtil.dismissLoadingDialog()
            }, 1500)
        }
    }
}
