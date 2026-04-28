package com.sisyphe.order.activity

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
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
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.PopupWindow
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.core.view.get
import androidx.core.widget.NestedScrollView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.OrderViewModel
import com.gyf.immersionbar.ImmersionBar
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.dialog.IDiscountDetailDialog
import com.sisyphe.framework.dismissLoading
import com.sisyphe.framework.event.OrderListFragmentEvent
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.showLoading
import com.sisyphe.framework.utils.NumericalCovertUtil
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.showNormalDialog
import com.sisyphe.gaea.entity.DeliveryDetailsRunningWaterEntity
import com.sisyphe.gaea.entity.InvoiceEntity
import com.sisyphe.gaea.entity.LogisticsEntity
import com.sisyphe.gaea.entity.OrderDiscountInfoDTOEntity
import com.sisyphe.gaea.entity.OrderProductEntity
import com.sisyphe.gaea.entity.OrderType
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.gaea.pojo.order.request.ApplyAfterSalePackageRequest
import com.sisyphe.gaea.pojo.order.request.OrderNewCancelRequest
import com.sisyphe.gaea.pojo.order.request.OrderNewRequest
import com.sisyphe.gaea.pojo.order.response.OrderDetailV2lResponseX
import com.sisyphe.gaea.pojo.request.OrderRetainInfoRequest
import com.sisyphe.gaea.pojo.response.CancelOrderModel
import com.sisyphe.gaea.pojo.response.ConfirmOrderMoneyResponseX
import com.sisyphe.gaea.pojo.response.OrderRetainInfoResponse.DataBean
import com.sisyphe.im.SisypheRobotUtil
import com.sisyphe.login.event.LoginResultEvent

import com.sisyphe.framework.networkAvailable
import com.sisyphe.mobile.R
import com.sisyphe.order.activity.dialog.OrderDetailModifyAddressDialog
import com.sisyphe.order.activity.view.OrderDetailXView
import com.sisyphe.order.bean.AfterSaleRefundBean
import com.sisyphe.mobile.databinding.LibOrderActivityDetailBinding
import com.sisyphe.order.dialog.OrderDialogHelper
import com.sisyphe.order.dialog.OrderLoadingDialog
import com.sisyphe.order.dialog.OrderLoadingDialogUtil
import com.sisyphe.order.event.PaySuccessEvent
import com.sisyphe.order.widget.dialog.OrderDialogFragmentHelper
import com.sisyphe.order.widget.dialog.showActivityOrderRetain
import com.sisyphe.toolkit.BigDecimalUtils
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.computeTextLen
import com.sisyphe.toolkit.onFilterShakeClick
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.util.Timer
import java.util.TimerTask
import javax.inject.Inject
import kotlin.math.abs


/**
 * @description
 * @author Kevin.He
 * @date 2020/7/8
 */
@Route(path = Router.ActivityScope.onlineOrderDetailActivity, name = "线上订单详情")
@AndroidEntryPoint
class OnlineOrderDetailActivity : AppCompatActivity(), View.OnClickListener {

    private lateinit var binding: LibOrderActivityDetailBinding

    @Autowired(name = CommonConstant.BundleKey.ORDERNO)
    @JvmField
    var orderCode: String? = null

    var dataResponse: OrderDetailV2lResponseX.DataBean? = null

    private val orderViewModel: OrderViewModel by viewModels()

    private val afterSaleViewModel: com.gaea.viewModel.AfterSaleViewModel by viewModels()

    @Inject
    lateinit var discountDetailDialog: IDiscountDetailDialog

    private var discountAmount: Double? = 0.0
    private var productPeculiarDiscount: Double? = 0.0
    private var freightPeculiarDiscount: Double? = 0.0
    private var isPayGetTradeAmount = false
    private var leftTime = 0L
    private var timer: Timer? = null

    private var popupWindow: PopupWindow? = null

    private var orderInfo: OrderDetailV2lResponseX.DataBean? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibOrderActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ImmersionBar.with(this)
            .statusBarView(binding.statusBar)
            .init()

        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)

        binding.libOrderActivityOrderDetailFailed.setRefreshShow(true)
        binding.libOrderActivityOrderDetailFailed.setOnRefreshClickListener(object :
            FailedView.OnRefreshClickListener {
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
        // 获取订单详情
        if (!TextUtils.isEmpty(orderCode)) {
            orderCode?.let { orderCode ->
                orderViewModel.doGetOrderDetailListV2(orderCode).observe(this) {
                    val successResponse = it.response
                    if (null != successResponse) {
                        initFailedView(type = FailedView.FAILED_NORMAL)
                        getOrderDetailSuccess(successResponse)
                    } else {
                        initFailedView(type = FailedView.V2_FAILED_FAIL)

                        binding.libOrderActivityOrderDetailNavBack.loadSrcImage(
                            resourceId = R.drawable.lib_framework_ic_back_dark
                        )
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

    /**
     * 申请退款
     */
    private fun requestApplyRefund(request: ApplyAfterSalePackageRequest) {
        afterSaleViewModel.doCancelAfterSalePackage(request)
            .observe(this@OnlineOrderDetailActivity) {
                val response = it.response
                if (null != response) {
                    Toast.makeText(
                        this@OnlineOrderDetailActivity,
                        response.message,
                        Toast.LENGTH_SHORT
                    )
                        .show()
                    EventBus.getDefault().post(PaySuccessEvent())
                    loadData()
                } else {
                    Toast.makeText(
                        this@OnlineOrderDetailActivity,
                        it.errorResponse?.errorMessage ?: ErrorType.OTHER.errorMessage,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }

    private fun initView() {

        binding.libOrderDetailPackageGoods.sourceName = "订单详情页"
        binding.libOrderDetailPackageGoods.setFragmentManager(supportFragmentManager)
        binding.libOrderDetailPackageGoods.setCancelOrderListener(object :
            OrderDetailXView.ApplyRefund2CancelOrderListener {

            override fun onApplyRefundCause(request: ApplyAfterSalePackageRequest) {
                requestApplyRefund(request)
            }

        })
        binding.libOrderActivityDetailVBg.alpha = 0.0f
        with(binding.scroll001) {
            setOnScrollChangeListener { _: NestedScrollView?, _: Int, scrollY: Int, _: Int, _: Int ->
                val height = binding.libOrderCl001.measuredHeight / 2f
                when {
                    scrollY >= height -> {
                        binding.libOrderActivityDetailVBg.alpha = 1F
                        ImmersionBar.with(this@OnlineOrderDetailActivity)
                            .statusBarDarkFont(true)
                            .init()

                        binding.libOrderActivityOrderDetailNavBack.loadSrcImage(
                            resourceId = R.drawable.lib_framework_ic_back_dark
                        )

                        binding.libOrderActivityOrderListCall.setTextColor(
                            ContextCompat.getColor(
                                this@OnlineOrderDetailActivity,
                                android.R.color.black
                            )
                        )
                        binding.libOrderActivityOrderListTvTitle.setTextColor(
                            ContextCompat.getColor(
                                this@OnlineOrderDetailActivity,
                                android.R.color.black
                            )
                        )
                        binding.libOrderActivityOrderListTvTitle.visibility = View.VISIBLE
                    }

                    scrollY < height && scrollY > 10 -> {
                        ImmersionBar.with(this@OnlineOrderDetailActivity)
                            .statusBarDarkFont(false)
                            .init()

                        binding.libOrderActivityOrderDetailNavBack.loadSrcImage(
                            resourceId = R.drawable.lib_framework_ic_back_light
                        )

                        binding.libOrderActivityOrderListCall.setTextColor(
                            ContextCompat.getColor(
                                this@OnlineOrderDetailActivity,
                                android.R.color.white
                            )
                        )
                        binding.libOrderActivityOrderListTvTitle.setTextColor(
                            ContextCompat.getColor(
                                this@OnlineOrderDetailActivity,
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
            onBackPressed()
        }

        binding.libOrderActivityOrderListCall.setRepeatClickListener {
            if (dataResponse != null) {
                SisypheRobotUtil().setOnlineOrderDetail(this, dataResponse)
            } else {
                toast("没有订单数据")
            }
        }

        binding.btOrderAfterSaleMore.setRepeatClickListener {
            // 批量退款，跳转至申请售后商品选择页
            val afterSaleMoreProducts =
                dataResponse?.orderDetailV2DTOList?.filter {
                    (it.skuActivityType == "NORMAL_GOODS"
                            || it.skuActivityType == "REDEMPTION_GOODS"
                            || it.replaceGood)
                            /* 普通商品||换购商品||新换购商品 */
                            && it.deliverAvailableAfterSaleAmount > 0
                }
            val saleMoreProductBean =
                AfterSaleRefundBean(afterSaleMoreProducts?.toMutableList())
            ARouter.getInstance().build(Router.ActivityScope.applyAfterSaleMoreProduct)
                .withString(CommonConstant.BundleKey.ORDERNO, orderCode)
                .withParcelable(CommonConstant.BundleKey.PARCELABLE_OBJECT, saleMoreProductBean)
                .navigation()
        }
        binding.libOrderActivityOrderListBtnMore.setRepeatClickListener {
            //更多按钮批量退款
            showBatchRefundBubble()
        }
    }

    // 是否第一次打开
    private var isFirstOpen = true

    override fun onResume() {
        super.onResume()
        if (!isFirstOpen) {
            loadData()
        }
        isFirstOpen = false
    }

    private fun jumpPay(
        payOrderCode: String?,
        payMoney: String,
        payTime: String,
        predictIntegral: String,
        orderType: String,
        tradeModel: String
    ) {
        ARouter.getInstance().build(Router.ActivityScope.orderPayCashierAct)
            .withString(CommonConstant.BundleKey.PRE_PAY_CODE, payOrderCode)
            .withLong(CommonConstant.BundleKey.PRE_PAY_TIME, payTime.toLong())
            .withString(CommonConstant.BundleKey.PRE_PAY_MONEY, payMoney)
            .withString(CommonConstant.BundleKey.PRE_PAY_INTEGRAL, predictIntegral)
            .withString(CommonConstant.BundleKey.PRE_PAY_ORDER_TYPE, orderType)
            .withString(CommonConstant.BundleKey.ORDER_TRADE_MODEL, tradeModel)
            .navigation()
        finish()
    }

    private fun getOrderDetailSuccess(response: OrderDetailV2lResponseX) {
        orderInfo = response.data
        val dataBean = response.data
        if ((dataBean?.orderMainInfoDTO?.orderStatus ?: 0) == 2) {
            getCancelOrder()
        }
        if (null != dataBean) {
            binding.tvValue0092Tips.setRepeatClickListener {
                discountDetailDialog.openDialogInOrderDetail(this, dataBean)
            }
            binding.libOrderActivityDetailFreightDiscountTips.setRepeatClickListener {
                /* 运费优惠 */
                val freightDiscountList = mutableListOf<ConfirmOrderMoneyResponseX.DiscountGoodsEntity>()
                dataBean.orderFreightInfoDTO?.forEach { freightDiscount ->
                    freightDiscountList.add(
                        ConfirmOrderMoneyResponseX.DiscountGoodsEntity(
                            freightDiscount.discountDesc,
                            freightDiscount.discountAmount
                        )
                    )
                }
                setFreeShippingDialog(freightDiscountList)
            }
        }
        this.dataResponse = dataBean
        if (this.dataResponse != null) {
            when {
                // 订单已删除
                dataResponse?.orderMainInfoDTO?.isDeletedClient == 1 -> {
                    initFailedView("该订单已被删除", FailedView.V2_DELETE)
                    binding.libOrderActivityOrderDetailNavBack.loadSrcImage(
                        resourceId = R.drawable.lib_framework_ic_back_dark
                    )
                    binding.libOrderActivityOrderListCall.isEnabled = false
                }

                isPayGetTradeAmount -> {
                    //是否点击支付按钮，获取最新的支付信息
                    isPayGetTradeAmount = false
                    jumpPay(
                        dataResponse?.orderMainInfoDTO?.orderCode,
                        dataResponse?.orderMainInfoDTO?.tradeAmount.toString(),
                        dataResponse?.orderMainInfoDTO?.payRemainingTime.toString(),
                        dataResponse?.orderMainInfoDTO?.predictIntegral.toString(),
                        dataResponse?.orderMainInfoDTO?.orderType ?: "",
                        dataResponse?.orderMainInfoDTO?.tradeModel ?: ""
                    )
                }

                else -> {
                    // 订单发货信息->第一个发货信息->最新状态(App下单信息+出货详细信息流+物流包裹跟踪信息)
                    when (dataResponse?.orderMainInfoDTO?.orderStatus) {
                        1, 6, 7 -> {//待付款,交易取消,退款中 不显示配送信息
                            binding.libOrderDetailLogistics.visibility = View.GONE
                        }

                        else -> {
                            dealData()
                            dataResponse?.let {
                                if (it.orderMainInfoDTO?.orderType == OrderType.PAY_DIFFERENCE.name) {
                                    binding.libOrderDetailLogistics.visibility = View.GONE
                                } else {
                                    if (it.appOrderDeliveryDetailsDTOS.size > 0 && it.appOrderDeliveryDetailsDTOS[0].detailsRunningWaterDTOS.size > 0) {
                                        var lastRunningWater: DeliveryDetailsRunningWaterEntity? =
                                            null
                                        for (i in 0 until it.appOrderDeliveryDetailsDTOS.size) {
                                            val runningWater = it.appOrderDeliveryDetailsDTOS[i]
                                            if (runningWater.detailsRunningWaterDTOS[0].deliveryType == "TRANSPORTING") {
                                                lastRunningWater =
                                                    runningWater.detailsRunningWaterDTOS[0]
                                                break
                                            }
                                        }
                                        if (lastRunningWater == null) {
                                            lastRunningWater =
                                                it.appOrderDeliveryDetailsDTOS[0].detailsRunningWaterDTOS[0]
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
                                                binding.libOrderDetailLogisticsImage.setImageResource(
                                                    R.mipmap.lib_order_ic_detail_logistics_sure
                                                )
                                            }

                                            "INVALID_FAIL" -> {
                                                binding.libOrderDetailLogisticsImage.setImageResource(
                                                    R.mipmap.lib_order_ic_detail_logistics_cancel
                                                )
                                            }

                                            else -> {
                                                binding.libOrderDetailLogisticsImage.setImageResource(
                                                    R.mipmap.lib_order_ic_detail_logistics_transport
                                                )
                                            }
                                        }
                                        binding.libOrderDetailLogisticsTitle.text =
                                            lastRunningWater.content

                                        binding.libOrderDetailLogisticsTime.text =
                                            lastRunningWater.time
                                    } else {
                                        // 没有配货信息
                                        binding.libOrderDetailLogistics.visibility = View.GONE
                                    }
                                }
                            }
                            binding.libOrderDetailLogistics.setRepeatClickListener {
                                dataResponse?.appOrderDeliveryDetailsDTOS?.let { appOrderDeliveryDetails ->
                                    if (appOrderDeliveryDetails.size > 1) {
                                        ARouter.getInstance()
                                            .build(Router.ActivityScope.orderLogisticsList)
                                            .withParcelable(
                                                CommonConstant.BundleKey.ORDER_DETAIL_ENTITY,
                                                dataResponse
                                            )
                                            .navigation()
                                    } else if (appOrderDeliveryDetails.size == 1) {
                                        ARouter.getInstance()
                                            .build(Router.ActivityScope.orderLogisticsDetailNew)
                                            .withParcelable(
                                                CommonConstant.BundleKey.ORDER_DETAIL_ENTITY,
                                                dataResponse
                                            )
                                            .withString(CommonConstant.BundleKey.DATA, "")
                                            .withInt(CommonConstant.BundleKey.NUM, 0)
                                            .navigation()
                                    }
                                }
                            }
                        }
                    }
                    //包裹和商品，物流
                    binding.libOrderDetailPackageGoods.setGoodsData(dataResponse)
                    //显示订单其他信息（订单编号，下单时间，支付方式，商品原价，运费，优惠金额，实际支付，积分）
                    binding.tvValue005.text = dataResponse?.orderMainInfoDTO?.orderCode?.trimStart()
                    binding.tvValue006.text = dataResponse?.orderMainInfoDTO?.createTime

                    /* 支付时间 */
                    binding.libOrderActivityDetailPayTimeContent.apply {
                        text = dataResponse?.orderMainInfoDTO?.payTime
                    }
                    binding.libOrderActivityDetailPayTimeCl.apply {
                        visibility = if (dataResponse?.orderMainInfoDTO?.payTime.isNullOrEmpty()) {
                            View.GONE
                        } else {
                            View.VISIBLE
                        }
                    }
                    this.dataResponse?.comboDiscountInfos?.forEach { comboDiscount ->
                        this.dataResponse?.orderDiscountInfoDTO?.add(
                            OrderDiscountInfoDTOEntity(
                                discountDesc = comboDiscount.comboName,
                                discountAmount = comboDiscount.totalDiscountAmount,
                                afterDiscountOrderAmount = 0.0,
                                discountType = 1,
                                indexNum = 0,
                                joinTimes = 0,
                                discountId = "",
                                discountInstanceId = "",
                                id = "",
                                memo = ""
                            )
                        )
                    }
                    if (TextUtils.isEmpty(dataResponse?.orderPayInfoV2DTO?.payMethodName) &&
                        TextUtils.isEmpty(dataResponse?.orderPayInfoV2DTO?.payMethodCode)
                    ) {
                        binding.libOrderCl007.visibility = View.VISIBLE
                        binding.libOrderCl008.visibility = View.GONE
                        binding.libOrderCl009.visibility = View.VISIBLE
                        binding.libOrderCl0091.visibility = View.VISIBLE
                        binding.libOrderCl0092.visibility = View.VISIBLE
                        binding.libOrderActivityDetailCoupon.visibility = View.VISIBLE
                        binding.libOrderCl0093.visibility = View.INVISIBLE
                        binding.libOrderCl0094.visibility = View.GONE
                        binding.libOrderCl0095.visibility = View.GONE

                        //所有商品的金额（计划支付）
                        binding.tvValue009.text = String.format(
                            "%s",
                            BigDecimalUtils.formatPrice(dataResponse?.orderMainInfoDTO?.totalAmount)
                        )

                        //运费（计划支付）
                        binding.tvValue0091.text = String.format(
                            "%.2f",
                            dataResponse?.orderMainInfoDTO?.freightAmount
                        )

                        //运费优惠金额
                        binding.libOrderActivityDetailFreightDiscount.apply {
                            visibility = if (
                                !dataResponse?.orderFreightInfoDTO.isNullOrEmpty() &&
                                (dataResponse?.orderMainInfoDTO?.freightDiscountAmount ?: 0.0) > 0.0
                            ) {
                                View.VISIBLE
                            } else {
                                View.GONE
                            }
                        }
                        binding.libOrderActivityDetailFreightDiscountValue.text = String.format(
                            "%.2f",
                            dataResponse?.orderMainInfoDTO?.freightDiscountAmount
                        )

                        //优惠金额
                        var discountAmount = 0.00
                        this.dataResponse?.orderDiscountInfoDTO?.forEach {
                            discountAmount += it.discountAmount
                        }
                        discountAmount += this.dataResponse?.orderMainInfoDTO?.productPeculiarDiscount ?: 0.00
                        discountAmount += this.dataResponse?.orderMainInfoDTO?.freightPeculiarDiscount ?: 0.00
                        binding.tvValue0092.text = String.format("%.2f", discountAmount)
                        // 券优惠金额
                        var discountAmountCoupon = 0.00
                        this.dataResponse?.orderCouponInfoDTO?.forEach {
                            discountAmountCoupon += it.discountAmount
                        }
                        binding.libOrderActivityDetailCouponMoney.text =
                            String.format("%.2f", discountAmountCoupon)
                    } else {
                        binding.libOrderCl007.visibility = View.VISIBLE
                        binding.libOrderCl008.visibility = View.VISIBLE
                        binding.libOrderCl009.visibility = View.VISIBLE
                        binding.libOrderCl0091.visibility = View.VISIBLE
                        binding.libOrderCl0092.visibility = View.VISIBLE
                        binding.libOrderActivityDetailCoupon.visibility = View.VISIBLE
                        binding.libOrderCl0093.visibility = View.VISIBLE
                        binding.libOrderCl0094.visibility = View.VISIBLE
                        if (dataResponse?.orderMainInfoDTO?.orderType == OrderType.PAY_DIFFERENCE.name) {
                            binding.libOrderCl0095.visibility = View.GONE
                        } else {
                            binding.libOrderCl0095.visibility = View.VISIBLE
                        }
                        binding.tvValue008.text = dataResponse?.orderPayInfoV2DTO?.payMethodName
                        if (TextUtils.isEmpty(dataResponse?.orderPayInfoV2DTO?.payMethodName)) {
                            if ("C030" == dataResponse?.orderPayInfoV2DTO?.payMethodCode) {
                                binding.tvValue008.text = "支付宝"
                            } else if ("C031" == dataResponse?.orderPayInfoV2DTO?.payMethodCode) {
                                binding.tvValue008.text = "微信"
                            }
                        }
                        val integral: String? =
                            if (dataResponse?.orderMainInfoDTO?.actualIntegral == null) {
                                //预计积分
                                dataResponse?.orderMainInfoDTO?.predictIntegral
                            } else {
                                //实际积分
                                dataResponse?.orderMainInfoDTO?.actualIntegral
                            }
                        integral?.apply {
                            val intDouble = this.toDouble()
                            val intFormat = NumericalCovertUtil.dealDecimalAndIntegerString2Double(
                                abs(intDouble),
                                2
                            )
                            when {
                                intDouble < 0 -> {
                                    // -
                                    binding.tvValue0095.text = "-$intFormat"
                                }

                                else -> {
                                    // +
                                    binding.tvValue0095.text = "+$intFormat"
                                }
                            }
                        }

                        //所有商品的金额（计划支付）
                        binding.tvValue009.text = String.format(
                            "%s",
                            BigDecimalUtils.formatPrice(dataResponse?.orderMainInfoDTO?.totalAmount)
                        )

                        //运费（计划支付）
                        binding.tvValue0091.text = String.format(
                            "%.2f",
                            dataResponse?.orderMainInfoDTO?.freightAmount
                        )

                        //运费优惠金额
                        binding.libOrderActivityDetailFreightDiscount.apply {
                            visibility = if (
                                !dataResponse?.orderFreightInfoDTO.isNullOrEmpty() &&
                                (dataResponse?.orderMainInfoDTO?.freightDiscountAmount ?: 0.0) > 0.0
                            ) {
                                View.VISIBLE
                            } else {
                                View.GONE
                            }
                        }
                        binding.libOrderActivityDetailFreightDiscountValue.text = String.format(
                            "%.2f",
                            dataResponse?.orderMainInfoDTO?.freightDiscountAmount
                        )

                        //实际支付金额（包含运费）
                        binding.tvValue0094.text = String.format(
                            "%s",
                            BigDecimalUtils.formatPrice(dataResponse?.orderMainInfoDTO?.tradeAmount)
                        )

                        //优惠金额
                        var discountAmount = 0.00
                        this.dataResponse?.orderDiscountInfoDTO?.forEach {
                            discountAmount += it.discountAmount
                        }
                        discountAmount += this.dataResponse?.orderMainInfoDTO?.productPeculiarDiscount
                            ?: 0.00
                        discountAmount += this.dataResponse?.orderMainInfoDTO?.freightPeculiarDiscount
                            ?: 0.00
                        binding.tvValue0092.text = String.format("%.2f", discountAmount)
                        // 券优惠金额
                        var discountAmountCoupon = 0.00
                        this.dataResponse?.orderCouponInfoDTO?.forEach {
                            discountAmountCoupon += it.discountAmount
                        }
                        binding.libOrderActivityDetailCouponMoney.text =
                            String.format("%.2f", discountAmountCoupon)
                    }
                    if ("0.00" == binding.tvValue0092.text.toString()) {
                        //假设优惠金额是0，隐藏这一栏
                        binding.libOrderCl0092.visibility = View.GONE
                    }
                    if ("0.00" == binding.libOrderActivityDetailCouponMoney.text.toString()) {
                        binding.libOrderActivityDetailCoupon.visibility = View.GONE
                    }
                    discountAmount = this.dataResponse?.orderMainInfoDTO?.discountAmount
                    productPeculiarDiscount =
                        this.dataResponse?.orderMainInfoDTO?.productPeculiarDiscount
                    freightPeculiarDiscount =
                        this.dataResponse?.orderMainInfoDTO?.freightPeculiarDiscount


                    //判断是否为部差价订单，补差价订单不展示收获地址
                    if (dataResponse?.orderMainInfoDTO?.orderType != OrderType.PAY_DIFFERENCE.name) {
                        binding.libOrderCl002.visibility = View.VISIBLE
                        binding.lineDivider.visibility = View.VISIBLE
                        //收货信息显示
                        binding.tvAddressUserName.text =
                            dataResponse?.orderConsigneeInfoV2DTO?.consignee

                        binding.tvAddressUserPhone.text =
                            String.format(
                                "%s %s",
                                dataResponse?.orderConsigneeInfoV2DTO?.consigneePhoneAreaCode,
                                dataResponse?.orderConsigneeInfoV2DTO?.consigneePhone
                            )

                        val addressStr = StringBuffer()
                        addressStr.append(dataResponse?.orderConsigneeInfoV2DTO?.provinceName)
                        addressStr.append(dataResponse?.orderConsigneeInfoV2DTO?.cityName)
                        addressStr.append(dataResponse?.orderConsigneeInfoV2DTO?.districtName)
                        addressStr.append(" ")
                        addressStr.append(dataResponse?.orderConsigneeInfoV2DTO?.addressDetail)
                        binding.tvAddressName.text = addressStr.toString()

                        /* 修改地址按钮 */
                        binding.libOrderActivityDetailModifyAddress.apply {
                            visibility = if (
                                dataResponse?.orderMainInfoDTO?.orderStatus == 1
                                || dataResponse?.orderMainInfoDTO?.orderStatus == 2
                            ) {
                                View.VISIBLE
                            } else {
                                View.GONE
                            }
                            setRepeatClickListener {
                                showAddressDialog()
                            }
                        }
                    } else {
                        binding.libOrderCl002.visibility = View.GONE
                        binding.lineDivider.visibility = View.GONE
                    }
                    /* 发票布局 */
                    if (dataResponse?.invoiceCompatibleHandleResultDTO?.isOldOrder == true) {
                        /*老订单*/
                        if (dataResponse?.invoiceCompatibleHandleResultDTO?.isMakeInvoice == true) {
                            /*老订单已开票*/
                            binding.tvFapiaoStatus.text = "已开票"
                            binding.btOrderEditInvoice.visibility = View.GONE
                        } else {
                            binding.tvFapiaoStatus.text = "未申请开票"
                            binding.btOrderEditInvoice.visibility = View.VISIBLE
                            binding.btOrderEditInvoice.text = "申请开票"
                            binding.btOrderEditInvoice.setRepeatClickListener(this)
                        }
                    } else {
                        /*新订单*/
                        when (dataResponse?.orderInvoiceDetailV2DTO?.appInvoiceStatusEnum) {
                            InvoiceEntity.InvoiceStatus.NOT_INVOICE.name -> {
                                binding.tvFapiaoStatus.text = "未申请开票"
                                binding.btOrderEditInvoice.visibility = View.VISIBLE
                                binding.btOrderEditInvoice.text = "申请开票"
                                binding.btOrderEditInvoice.setRepeatClickListener(this)
                            }

                            InvoiceEntity.InvoiceStatus.APPLY_INVOICE.name -> {
                                binding.tvFapiaoStatus.text = "已申请开票"
                                binding.btOrderEditInvoice.visibility = View.VISIBLE
                                binding.btOrderEditInvoice.text = "修改发票"
                                binding.btOrderEditInvoice.setRepeatClickListener(this)
                            }

                            InvoiceEntity.InvoiceStatus.PROCESSING_INVOICE.name -> {
                                binding.tvFapiaoStatus.text = "开票中"
                                binding.btOrderEditInvoice.visibility = View.VISIBLE
                                binding.btOrderEditInvoice.text = "发票详情"
                                binding.btOrderEditInvoice.setRepeatClickListener(this)
                            }

                            InvoiceEntity.InvoiceStatus.PROCESSED_INVOICE.name -> {
                                binding.tvFapiaoStatus.text = "已开票"
                                binding.btOrderEditInvoice.visibility = View.VISIBLE
                                binding.btOrderEditInvoice.text = "发票详情"
                                binding.btOrderEditInvoice.setRepeatClickListener(this)
                            }

                            InvoiceEntity.InvoiceStatus.NO_OPEN_INVOICE.name -> {
                                binding.tvFapiaoStatus.text = "不可开票"
                                binding.btOrderEditInvoice.visibility = View.GONE
                            }

                            InvoiceEntity.InvoiceStatus.ZERO_AMOUNT_NO_OPEN_INVOICE.name -> {
                                binding.tvFapiaoStatus.text = "可开票金额为0，不可开具发票"
                                binding.btOrderEditInvoice.visibility = View.GONE
                            }

                            InvoiceEntity.InvoiceStatus.CANCEL_INVOICE.name -> {
                                binding.tvFapiaoStatus.text = "取消开票"
                                binding.btOrderEditInvoice.visibility = View.GONE
                            }
                        }
                        // 发票已红冲
                        if (dataResponse?.orderInvoiceDetailV2DTO?.invoiceStatus == "RED_INVOICE") {
                            binding.tvFapiaoStatus.text = "未申请开票"
                            binding.btOrderEditInvoice.visibility = View.VISIBLE
                            binding.btOrderEditInvoice.text = "申请开票"
                            binding.btOrderEditInvoice.setRepeatClickListener(this)
                        }
                    }


                    //补差价订单不需要展示用户备注信息
                    if (dataResponse?.orderMainInfoDTO?.orderType == OrderType.PAY_DIFFERENCE.name) {
                        binding.libOrderDetailMemoContainer.visibility = View.GONE
                    } else {
                        // 订单备注不为空,显示备注信息
                        if (dataResponse?.orderMainInfoDTO?.memo?.isNotEmpty() == true) {
                            // 备注不为空
                            binding.libOrderDetailMemoContainer.visibility = View.VISIBLE
                            setViewLocation(
                                binding.libOrderDetailMemoContainer,
                                binding.libOrderDetailMemoLabel,
                                binding.libOrderDetailMemoContent,
                                dataResponse?.orderMainInfoDTO?.memo ?: ""
                            )
                        } else {
                            binding.libOrderDetailMemoContainer.visibility = View.GONE
                        }
                    }

                    // 如果订单已取消，开票状态设置为取消开票
                    if (dataResponse?.orderMainInfoDTO?.orderStatus == 6) {
                        binding.tvFapiaoStatus.text = "取消开票"
                        binding.btOrderEditInvoice.visibility = View.GONE
                    }

//                    if (dataResponse?.orderMainInfoDTO?.tradeAmount?.toDouble() ?: 1.0 <= dataResponse?.orderMainInfoDTO?.afterSaleRefundAmount?.toDouble() ?: 0.0) {
//                        //退款金额>=原订单金额，不显示修改发票按钮
//                        binding.btOrderEditInvoice.visibility = View.GONE
//                    }

                    binding.llToPay.visibility = View.GONE
                    binding.btOrderAfterSaleDelay.visibility = View.GONE
                    binding.libOrderActivityDetailPayMoneyBg.visibility = View.GONE

                    //初始化批量退款按钮状态
                    binding.btOrderAfterSaleMore.visibility = View.GONE
                    binding.libOrderActivityOrderListBtnMore.visibility = View.GONE

                    //顶部状态显示，按钮显示
                    when (dataResponse?.orderMainInfoDTO?.orderStatus) {
                        //订单状态1:待付款;2:待发货;3:部分发货;4:待收货;5:已完成;6:已取消;7:退款中 ,
                        1 -> {
                            /* 待付款 */
                            binding.topBg.setImageResource(R.mipmap.lib_order_ic_detail_top_red)
                            binding.tvStatusName.text = dataResponse?.orderMainInfoDTO?.orderStatusMark ?: "待付款"

                            binding.tvStatusTime.visibility = View.GONE
                            binding.btOrderCancel.visibility = View.VISIBLE
                            binding.btOrderConfirmPay.visibility = View.VISIBLE
                            binding.btOrderConfirmPay2.visibility = View.VISIBLE
                            binding.btOrderComfirmReceipt.visibility = View.GONE
                            binding.btOrderDelete.visibility = View.GONE
                            binding.libOrderActivityDetailPayMoneyBg.visibility = View.VISIBLE

                            //已退款标签显示问题
                            binding.tvValue0094Tips.visibility = View.GONE
                            val remainingTime = dataResponse?.orderMainInfoDTO?.payRemainingTime
                            if (remainingTime != null) {
                                if (remainingTime.startsWith("-")) {
                                    binding.tvStatusRemark.text = ""
                                } else {
                                    binding.llToPay.visibility = View.VISIBLE
                                    binding.tvStatusRemark.text =
                                        getStrTimeFen(dataResponse?.orderMainInfoDTO?.payRemainingTime)
                                    binding.tvPriceToPay.text =
                                        BigDecimalUtils.formatPrice(dataResponse?.orderMainInfoDTO?.tradeAmount.toString())
                                    if (timer != null) {
                                        timer?.cancel()
                                    }
                                    countDown(dataResponse?.orderMainInfoDTO?.payRemainingTime)
                                }
                            }
                            binding.libOrderActivityDetailPayMoneyNum.text =
                                BigDecimalUtils.formatPrice(dataResponse?.orderMainInfoDTO?.tradeAmount.toString())
                        }

                        2 -> {
                            /* 待发货 */
                            binding.topBg.setImageResource(R.mipmap.lib_order_ic_detail_top_yellow)
                            binding.tvStatusName.text = dataResponse?.orderMainInfoDTO?.orderStatusMark ?: "待发货"
                            binding.tvStatusRemark.text = dataResponse?.orderMainInfoDTO?.orderStatusShowMark ?: "请耐心等待我们正在为您加速备货"
                            binding.tvStatusTime.visibility = View.GONE
                            binding.btOrderCancel.visibility = View.VISIBLE
                            binding.btOrderConfirmPay.visibility = View.GONE
                            binding.btOrderConfirmPay2.visibility = View.GONE
                            binding.btOrderComfirmReceipt.visibility = View.GONE
                            binding.btOrderDelete.visibility = View.GONE

                            //已退款标签显示问题
                            binding.tvValue0094Tips.visibility = View.GONE
                        }

                        3 -> {
                            binding.topBg.setImageResource(R.mipmap.lib_order_ic_detail_top_yellow)
                            binding.tvStatusName.text = dataResponse?.orderMainInfoDTO?.orderStatusMark ?: "部分发货"
                            binding.tvStatusRemark.text =
                                dataResponse?.orderMainInfoDTO?.orderStatusShowMark ?: "您的订单将分成多个包裹进行发货，请关注订单详情中各个包裹的物流追踪。抱歉给您带来不便，如有疑问请咨询客服。"
                            binding.tvStatusTime.visibility = View.GONE
                            binding.btOrderCancel.visibility = View.GONE
                            binding.btOrderConfirmPay.visibility = View.GONE
                            binding.btOrderConfirmPay2.visibility = View.GONE
                            binding.btOrderComfirmReceipt.visibility = View.GONE
                            binding.btOrderDelete.visibility = View.GONE

                            //已退款标签显示问题
                            binding.tvValue0094Tips.visibility = View.GONE
                            //批量退款
                            if (isShowSaleMore(dataResponse)) {
                                binding.btOrderAfterSaleMore.visibility = View.VISIBLE
                            }
                        }

                        4 -> {
                            binding.topBg.setImageResource(R.mipmap.lib_order_ic_detail_top_yellow)
                            binding.tvStatusName.text = dataResponse?.orderMainInfoDTO?.orderStatusMark ?: "待收货"
                            binding.tvStatusRemark.text = dataResponse?.orderMainInfoDTO?.orderStatusShowMark ?: "订单已发货，等待签收，如需延长收货请联系客服。"
                            binding.tvStatusTime.visibility = View.VISIBLE

                            val countDownStr =
                                getStrTimeDay(dataResponse?.orderMainInfoDTO?.receiptRemainingTime)
                            if ("还剩0天0小时0分 自动确认" == countDownStr.toString()) {
                                binding.tvStatusTime.visibility = View.GONE
                            } else {
                                binding.tvStatusTime.text = countDownStr
                                binding.tvStatusTime.visibility = View.VISIBLE
                            }

                            binding.btOrderCancel.visibility = View.GONE
                            binding.btOrderConfirmPay.visibility = View.GONE
                            binding.btOrderConfirmPay2.visibility = View.GONE
                            if (dataResponse?.orderMainInfoDTO?.userCanExtendReceiptTime == 1) {//用户能否延长收货时间 0不能 1能
                                binding.btOrderAfterSaleDelay.visibility = View.VISIBLE
                            } else {
                                binding.btOrderAfterSaleDelay.visibility = View.GONE
                            }
                            binding.btOrderComfirmReceipt.visibility = View.VISIBLE
                            binding.btOrderDelete.visibility = View.GONE

                            //已退款标签显示问题
                            binding.tvValue0094Tips.visibility = View.GONE
                            //显示更多按钮（点击提示批量退款）
//                            if (isShowSaleMore(dataResponse)) {
//                                binding.libOrderActivityOrderListBtnMore.visibility = View.VISIBLE
//                            }
                            //批量退款
                            if (isShowSaleMore(dataResponse)) {
                                binding.btOrderAfterSaleMore.visibility = View.VISIBLE
                            }
                        }

                        5 -> {
                            binding.topBg.setImageResource(R.mipmap.lib_order_ic_detail_top_green)
                            binding.tvStatusName.text = dataResponse?.orderMainInfoDTO?.orderStatusMark ?: "已完成"

                            //补差价订单提示改变
                            binding.tvStatusRemark.text = dataResponse?.orderMainInfoDTO?.orderStatusShowMark ?: run {
                                if (dataResponse?.orderMainInfoDTO?.orderType == OrderType.PAY_DIFFERENCE.name) {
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

                            //显示删除订单按钮v1.1.3
                            binding.btOrderDelete.visibility = View.VISIBLE

                            //已退款标签显示问题
                            binding.tvValue0094Tips.visibility = View.GONE

                            //批量退款
                            if (isShowSaleMore(dataResponse)) {
                                binding.btOrderAfterSaleMore.visibility = View.VISIBLE
                            }
                        }

                        6 -> {
                            binding.topBg.setImageResource(R.mipmap.lib_order_ic_detail_top_gray)
                            binding.tvStatusName.text = dataResponse?.orderMainInfoDTO?.orderStatusMark ?: "已取消"
                            binding.tvStatusRemark.text =
                                dataResponse?.orderMainInfoDTO?.orderStatusShowMark ?: "原因：" + dataResponse?.orderMainInfoDTO?.cancelReason
                            binding.tvStatusTime.visibility = View.GONE
                            binding.btOrderCancel.visibility = View.GONE
                            binding.btOrderConfirmPay.visibility = View.GONE
                            binding.btOrderConfirmPay2.visibility = View.GONE
                            binding.btOrderComfirmReceipt.visibility = View.GONE

                            //显示删除订单按钮v1.1.3
                            binding.btOrderDelete.visibility = View.VISIBLE

                            //已退款标签显示问题
                            binding.tvValue0094Tips.visibility = View.GONE

                            // 设置发票状态
                            binding.tvFapiaoStatus.text = "取消开票"
                            //发票按钮不显示
                            binding.btOrderEditInvoice.visibility = View.GONE
                        }

                        7 -> {
                            binding.topBg.setImageResource(R.mipmap.lib_order_ic_detail_top_yellow)
                            binding.tvStatusName.text = dataResponse?.orderMainInfoDTO?.orderStatusMark ?: "退款中"
                            binding.tvStatusRemark.text = dataResponse?.orderMainInfoDTO?.orderStatusShowMark ?: "您的订单已取消，系统正在为您进行退款，请耐心等待，如有疑问请咨询客服。谢谢。"
                            binding.tvStatusTime.visibility = View.GONE
                            binding.btOrderCancel.visibility = View.GONE
                            binding.btOrderConfirmPay.visibility = View.GONE
                            binding.btOrderConfirmPay2.visibility = View.GONE
                            binding.btOrderComfirmReceipt.visibility = View.GONE

                            //发票按钮不显示
//                            binding.btOrderEditInvoice.visibility = View.GONE
                            binding.btOrderDelete.visibility = View.GONE

                            //已退款标签显示问题
                            binding.tvValue0094Tips.visibility = View.GONE
                        }
                    }

                    Handler(mainLooper).postDelayed({
                        binding.llButtonsScrollLayout.apply {
                            scrollTo(get(0).measuredWidth, 0)
                        }
                    }, 300)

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
                                OrderNewRequest(
                                    dataResponse?.orderMainInfoDTO?.orderCode ?: ""
                                )
                            )
                                .observe(this) { wrapResponse ->
                                    val successResponse = wrapResponse.response
                                    if (null != successResponse) {
                                        deleteOrderSuccess()
                                    }
                                }
                        }
                    }
                    if (dataResponse?.orderMainInfoDTO?.isAfterSales == 1) {
                        binding.btOrderAfterSaleRecord.visibility = View.VISIBLE
                    } else {
                        binding.btOrderAfterSaleRecord.visibility = View.GONE
                    }
                    binding.btOrderAfterSaleDelay.setRepeatClickListener(this)
                    binding.btOrderAfterSaleRecord.setRepeatClickListener(this)
                    binding.btOrderComfirmReceipt.setRepeatClickListener(this)

                }
            }
        }
    }

    /**
     * 设置运费优惠dialog
     */
    private fun setFreeShippingDialog(discountGoodsDetailList: MutableList<ConfirmOrderMoneyResponseX.DiscountGoodsEntity>) {
        discountDetailDialog.openDialogInOrderConfirm(
            this,
            discountGoodsDetailList,
            IDiscountDetailDialog.SignType.SIGN_ORDER_CONFIRM_FREE_SHIPPING
        )
    }

    /**
     * 判断是否显示批量售后
     */
    private fun isShowSaleMore(dataResponse: OrderDetailV2lResponseX.DataBean?): Boolean {
        return if (dataResponse == null) {
            false
        } else {
            val isAfterSaleTimeLimit = dataResponse.orderMainInfoDTO?.isAfterSaleTimeLimit
            val count = dataResponse.orderDetailV2DTOList?.filter {
                (it.skuActivityType == "NORMAL_GOODS" && it.deliverAvailableAfterSaleAmount > 0)
                        || (it.skuActivityType == "REDEMPTION_GOODS" && it.deliverAvailableAfterSaleAmount > 0)
                        || (it.replaceGood && it.deliverAvailableAfterSaleAmount > 0)
            }?.size ?: 0

            count > 1 && isAfterSaleTimeLimit == false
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

                builder.append(clickString1).append("天").append(clickString2).append("小时")
                    .append(clickString3).append("分")
            } catch (e: Exception) {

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

    private var mHandler: Handler = object : Handler(Looper.getMainLooper()) {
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

    private fun delayOrderSuccess() {
        toast("延长收货成功")
        loadData()
        needRefreshOrderList()
    }

    override fun onClick(v: View) {
        when (v.id) {
            R.id.bt_order_edit_invoice -> {
                /*发票*/
                if (dataResponse?.invoiceCompatibleHandleResultDTO?.isOldOrder == true) {
                    /*老订单*/
                    if (dataResponse?.invoiceCompatibleHandleResultDTO?.isMakeInvoice != true) {
                        showNormalDialog(
                            contentStr = "当前订单暂无法自主开票，若需开具发票请联系客服，请谅解",
                            mFragmentManager = supportFragmentManager,
                            confirmStr = "确定"
                        )
                    }
                } else {
                    /*新订单*/
                    when (dataResponse?.orderInvoiceDetailV2DTO?.appInvoiceStatusEnum) {
                        InvoiceEntity.InvoiceStatus.NOT_INVOICE.name -> {
                            /*申请开票*/
                            orderCode?.let {
                                OrderDialogHelper.showSelectInvoice(
                                    supportFragmentManager,
                                    it,
                                    windowHeight = binding.root.measuredHeight
                                ) {
                                    loadData()
                                }
                            }
                        }

                        InvoiceEntity.InvoiceStatus.APPLY_INVOICE.name -> {
                            /*修改发票*/
                            orderCode?.let {
                                OrderDialogHelper.showSelectInvoice(
                                    supportFragmentManager,
                                    it,
                                    isModify = true,
                                    windowHeight = binding.root.measuredHeight
                                )
                            }
                        }

                        InvoiceEntity.InvoiceStatus.PROCESSING_INVOICE.name,
                        InvoiceEntity.InvoiceStatus.PROCESSED_INVOICE.name -> {
                            /*发票详情*/
                            ARouter.getInstance().build(Router.ActivityScope.invoiceList)
                                .withString(CommonConstant.BundleKey.ORDERNO, orderCode)
                                .navigation()
                        }
                    }
                }
            }

            R.id.bt_order_cancel -> {
                //取消订单
                requestCancelOrderRetainInfo()
            }

            R.id.bt_order_after_sale_delay -> {
                // 延长售后
                OrderDialogFragmentHelper.showQuitDialog(this, "确认延长收货？") {
                    orderViewModel.doExtendReceiptTimeOrder(
                        OrderNewRequest(
                            dataResponse?.orderMainInfoDTO?.orderCode ?: ""
                        )
                    )
                        .observe(this) {
                            val response = it.response
                            if (null != response) {
                                delayOrderSuccess()
                            }
                        }
                }
            }

            R.id.bt_order_after_sale_record -> {
                // 售后记录
                ARouter.getInstance().build(Router.ActivityScope.onlineAfterSaleOrderRecordList)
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
    private fun dealData() {
        val orderDetailAllList = mutableMapOf<String, OrderProductEntity?>()
        val orderDetailAllLogistics = mutableMapOf<String, LogisticsEntity?>()
        dataResponse?.orderDetailV2DTOList?.forEach { orderProduct ->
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
        dataResponse?.orderLogisticsV2DTOS?.forEach { logistics ->
            orderDetailAllLogistics[logistics.distributionCode] = logistics
        }
        dataResponse?.appOrderDeliveryDetailsDTOS?.forEach { appOrderDeliveryDetailsEntity ->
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
        val mLogisticsTrackingDetails =
            mutableMapOf<String, MutableList<DeliveryDetailsRunningWaterEntity>>()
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
        if (!this@OnlineOrderDetailActivity.networkAvailable()) {
            binding.libOrderActivityOrderDetailFailed.setFailedType(FailedView.V2_NET_FAIL)
        } else {
            binding.libOrderActivityOrderDetailFailed.setFailedType(type)
        }
    }

    /**
     * 设置内容控件宽度超过一行，换到第二行展示
     */
    private fun setViewLocation(
        bgView: ConstraintLayout,
        labelView: TextView,
        contentView: TextView,
        contentStr: String
    ) {
        val width0 = bgView.measuredWidth - labelView.measuredWidth
        val width1 = contentView.computeTextLen(contentStr)
        if (width0 < width1) {
            val mLayoutParams =
                ConstraintLayout.LayoutParams(0, ConstraintLayout.LayoutParams.WRAP_CONTENT).apply {
                    leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID
                    topToBottom = labelView.id
                    rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
                    setMargins(0, 4f.roundPx(), 0, 0)
                }
            contentView.apply {
                gravity = Gravity.LEFT
                layoutParams = mLayoutParams
            }
        }
    }

    /**
     * 显示批量退款
     */
    private fun showBatchRefundBubble() {
        if (popupWindow?.isShowing == true) {
            popupWindow?.dismiss()
        } else {
            backgroundAlpha(true)
            if (popupWindow == null) {
                popupWindow = PopupWindow(this)
                popupWindow?.setBackgroundDrawable(ColorDrawable())
                popupWindow?.isOutsideTouchable = true
                popupWindow?.isTouchable = true
                popupWindow?.isFocusable = true
                val popupView =
                    View.inflate(
                        this,
                        R.layout.lib_order_activity_apply_after_sale_bubble_refund,
                        null
                    )
                popupWindow?.contentView = popupView

                popupView.findViewById<View>(R.id.lib_order_activity_apply_after_sale_bubble_refund)
                    .setRepeatClickListener {
                        // 批量退款，跳转至申请售后商品选择页
                        val afterSaleMoreProducts =
                            dataResponse?.orderDetailV2DTOList?.filter { it.skuActivityType == "NORMAL_GOODS" && it.deliverAvailableAfterSaleAmount > 0 }
                        val saleMoreProductBean =
                            AfterSaleRefundBean(afterSaleMoreProducts?.toMutableList())
                        ARouter.getInstance().build(Router.ActivityScope.applyAfterSaleMoreProduct)
                            .withString(CommonConstant.BundleKey.ORDERNO, orderCode)
                            .withParcelable(
                                CommonConstant.BundleKey.PARCELABLE_OBJECT,
                                saleMoreProductBean
                            )
                            .navigation()
                        popupWindow?.dismiss()
                    }
            }

            popupWindow?.setOnDismissListener {
                popupWindow?.dismiss()
                backgroundAlpha(false)
            }
//            popupWindow?.showAtLocation(
//                binding.libOrderActivityOrderListBtnMore,
//                Gravity.LEFT or Gravity.TOP,
//                0,
//                120
//            )

            //解决showAtLocation在部分手机上显示位置不对问题
            popupWindow?.showAsDropDown(
                binding.libOrderActivityOrderListBtnMore,
                0,
                -(90.roundPx())
            )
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
     * 取消订单原因
     */
    private fun requestCancelOrderReason(retainInfo: DataBean) {
        showLoading()
        if (orderCode?.isNotEmpty() == true) {
            afterSaleViewModel.getRefundReasonList(
                "9"
            ).observe(this) { reasonBeans ->
                val reasonDatas = reasonBeans.response?.data ?: mutableListOf()

                // 订单详情挽留文案
                OrderDialogFragmentHelper.showCancelOrder2OnlineOrderDetailDialog(
                    this@OnlineOrderDetailActivity,
                    retainInfo,
                    reasonDatas,
                    supportFragmentManager
                ) { result ->
                    val request = OrderNewCancelRequest(
                        orderCode = orderCode,
                        reason = (result as CancelOrderModel).content,
                        restoreCart = result.isRestore
                    )

                    if (timer != null) {
                        timer?.cancel()
                    }

                    OrderLoadingDialogUtil.showLoadingDialog(this, OrderLoadingDialog.LoadingStatus.LOADING, "已为您申请取消订单，请等待")

                    orderViewModel.doCancelOrder(request).observe(this) { cancelBean ->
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
                                    OrderLoadingDialogUtil.showLoadingDialog(
                                        this, OrderLoadingDialog.LoadingStatus.WARN,
                                        cancelBean.errorResponse?.errorMessage
                                            ?: ErrorType.ORDER_WARN.errorMessage
                                    )
                                }

                                else -> {
                                    OrderLoadingDialogUtil.showLoadingDialog(
                                        this, OrderLoadingDialog.LoadingStatus.FAILED,
                                        cancelBean.errorResponse?.errorMessage
                                            ?: ErrorType.OTHER.errorMessage
                                    )
                                }
                            }
                        }
                        Handler(Looper.getMainLooper()).postDelayed({
                            OrderLoadingDialogUtil.dismissLoadingDialog()
                        }, 1500)
                    }
                }


                dismissLoading()
            }
        } else {
            toast("无效订单")
            dismissLoading()
        }
    }

    /**
     * 取消订单
     */
    private fun requestCancelOrderRetainInfo() {

        com.pocket.doraemon.screenHeight
        showLoading()
        if (orderCode?.isNotEmpty() == true) {
            orderViewModel.doOrderRetainInfo(
                OrderRetainInfoRequest(
                    orderCode = orderCode ?: "",
                    type = "CANCEL_ORDER"
                )
            ).observe(this) {
                val retainInfo = it.response?.data
                //订单详情挽留文案
                retainInfo?.let { retain -> dealCancelOrder(retain) }
                dismissLoading()
            }
        } else {
            toast("无效订单")
            dismissLoading()
        }
    }

    /**
     * 处理取消订单逻辑
     */
    private fun dealCancelOrder(retainInfo: DataBean) {
        showActivityOrderRetain(
            mFragmentManager = supportFragmentManager,
            retainInfo = retainInfo,
            block = { isCancel ->
                if (isCancel) {
                    requestCancelOrderReason(retainInfo)
                }
            })
    }

    /**
     * 显示选择地址Dialog
     */
    private fun showAddressDialog() {
        val addressDialog = OrderDetailModifyAddressDialog(
            orderEntity = orderInfo?.orderMainInfoDTO
        ) {
            loadData()
        }
        addressDialog.show(supportFragmentManager, "OrderDetailModifyAddressDialog")
    }

}
