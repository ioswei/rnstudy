package com.sisyphe.order.activity.shopping

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.OrderViewModel
import com.gyf.immersionbar.ImmersionBar
import com.pocket.doraemon.statusBarHeight
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.dismissLoading
import com.sisyphe.framework.event.CloseWishesEvent
import com.sisyphe.framework.event.FinishCashierEvent
import com.sisyphe.framework.showLoading
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.utils.setDrawableRes
import com.sisyphe.framework.view.showNormalDialog
import com.sisyphe.gaea.entity.OrderEntity
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.gaea.pojo.order.response.OrderDetailV2lResponseX
import com.sisyphe.gaea.pojo.request.OrderPayNewRequest
import com.sisyphe.gaea.pojo.request.OrderRetainInfoRequest
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibOrderActivityOrderCashierBinding
import com.sisyphe.order.widget.dialog.showOrderCashierRetain
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import org.json.JSONObject
import java.math.BigDecimal
import java.text.DecimalFormat
import java.util.Timer


@Route(path = Router.ActivityScope.orderPayCashierAct, name = "订单收银台")
@AndroidEntryPoint
class OrderCashierActivity : AppCompatActivity() {

    @JvmField
    @Autowired(name = CommonConstant.BundleKey.PRE_PAY_CODE)
    var prePayCode: String? = null

    @JvmField
    @Autowired(name = CommonConstant.BundleKey.PRE_PAY_MONEY)
    var prePayMoney: String? = null

    @JvmField
    @Autowired(name = CommonConstant.BundleKey.PRE_PAY_TIME)
    var prePayTime: Long = 0

    @JvmField
    @Autowired(name = CommonConstant.BundleKey.PRE_PAY_INTEGRAL)
    var prePayIntegral: String? = null

    @JvmField
    @Autowired(name = CommonConstant.BundleKey.PRE_PAY_ORDER_TYPE)
    var orderType: String? = null

    @JvmField
    @Autowired(name = CommonConstant.BundleKey.ORDER_TRADE_MODEL)
    var tradeModel: String? = null

    /**
     * 是否是积分兑换
     */
    @Autowired(name = CommonConstant.BundleKey.IS_INTEGRAL_EXCHANGE)
    @JvmField
    var isFromIntegral: Boolean? = false

    private val orderViewModel: OrderViewModel by viewModels()

    private var timer: Timer? = null

    /**
     * 是否重新支付
     */
    private var isAgainPay = false

    lateinit var binding: LibOrderActivityOrderCashierBinding

    private var orderEntity: OrderDetailV2lResponseX.DataBean? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibOrderActivityOrderCashierBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ImmersionBar.with(this)
            .statusBarView(binding.libOrderTitleStatusBar)
            .statusBarDarkFont(true)
            .autoNavigationBarDarkModeEnable(true)
            .init()

        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)

        initView()

        EventBus.getDefault().post(CloseWishesEvent())
    }

    override fun onDestroy() {
        super.onDestroy()
        EventBus.getDefault().unregister(this)
        if (timer != null) {
            timer?.cancel()
            timer = null
        }
    }

    private fun initView() {
        initTitle()

        val format = DecimalFormat("0.00")
        prePayMoney = format.format(BigDecimal(prePayMoney))

        binding.libOrderPayMoney.text = prePayMoney
        binding.libOrderPayTypeBar.visibility = if (prePayMoney == "0.00") {
            View.GONE
        } else {
            View.VISIBLE
        }
        startTimer()

        /* 秒杀订单 */
        if (tradeModel == OrderEntity.TradeModel.SECKILL.name) {
            binding.libOrderActivityOrderCashierAlipayLayout.apply {
                id = R.id.lib_order_activity_order_cashier_alipay_layout
                val mLayoutParams = ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.MATCH_PARENT, ConstraintLayout.LayoutParams.WRAP_CONTENT)
                mLayoutParams.startToStart = ConstraintLayout.LayoutParams.PARENT_ID
                mLayoutParams.topToTop = ConstraintLayout.LayoutParams.PARENT_ID
                mLayoutParams.setMargins(0, 24f.roundPx(), 0, 0)
                layoutParams = mLayoutParams
            }
            binding.libOrderActivityOrderCashierWxLayout.apply {
                val mLayoutParams = ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.MATCH_PARENT, ConstraintLayout.LayoutParams.WRAP_CONTENT)
                mLayoutParams.startToStart = ConstraintLayout.LayoutParams.PARENT_ID
                mLayoutParams.topToBottom = R.id.lib_order_activity_order_cashier_alipay_layout
                mLayoutParams.setMargins(0, 24f.roundPx(), 0, 0)
                layoutParams = mLayoutParams
            }

            switchTypePay(null)
        } else {
            switchTypePay(true)
        }

        binding.libOrderPayAlipay.setOnClickListener { switchTypePay(false) }
        binding.libOrderPayWx.setOnClickListener { switchTypePay(true) }

        binding.libOrderPayCommit.apply {
            setRepeatClickListener {
                if (isSelected) {
                    showLoading()
                    requestOrderInfoPay()
                    //进行点击确认付款按钮埋点
                    track()
                } else {
                    toast("请选择支付方式")
                }
            }
        }

        trackLambda("CashierPageView") {
            buildJsonObject {
                put("OrderNo", prePayCode)
                put("TotalToPayAmt", prePayMoney?.toDouble())
                put("PayMethod", if (binding.libOrderPayWx.tag == "1") "微信" else "支付宝")
            }
        }
    }

    /**
     * 收银台页确认付款按钮点击
     * 埋点时机：用户点击收银台页确认付款按钮时上报
     */
    private fun track() {
        val jsonObject = JSONObject()
        jsonObject.put("OrderNo_Evar", prePayCode)
        jsonObject.put("GoodsToPayAmt_Evar", prePayMoney?.toDouble())
        jsonObject.put("PayChannel_Evar", if (binding.libOrderPayWx.tag == "1") "微信" else "支付宝")
        jsonObject.put("LeftPayTime_Evar", formatTime(prePayTime))  //剩余支付时间

        trackLambda("CashierPagePayButtonClick") {
            buildJsonObject {
                put("OrderNo", prePayCode)
                put("TotalToPayAmt", prePayMoney?.toDouble())
                put("PayMethod", if (binding.libOrderPayWx.tag == "1") "微信" else "支付宝")
                put("LeftPayTime", formatTime(prePayTime))
            }
        }
    }

    /**
     * 时间转换成时分秒
     */
    private fun formatTime(time: Long): String {
        val min = time / (1000 * 60)
        val sec = time % (1000 * 60) / 1000
        return "${if (min < 10) "0$min" else min}:${if (sec < 10) "0$sec" else sec}"
    }

    /**
     * 启动定时器倒计时
     */
    @SuppressLint("SetTextI18n")
    private fun startTimer() {
        timer = kotlin.concurrent.timer(period = 1000L) {
            lifecycleScope.launch(Dispatchers.IO) {
                withContext(Dispatchers.Main) {
                    if (1000 >= prePayTime) {
                        binding.libOrderPayTimeHour.text = "00"
                        binding.libOrderPayTimeMin.text = "00"
                        binding.libOrderPayTimeSecond.text = "00"

                        jumpOrderDetail()
                        timer?.cancel()
                        timer?.purge()
                    } else {
                        val time = dealStamp(prePayTime)
                        val hours = time["hours"]
                        val minutes = time["minutes"]
                        val seconds = time["seconds"]
                        when {
                            hours == null -> {
                                binding.libOrderPayTimeHour.text = "00"
                            }

                            hours < 10 -> {
                                binding.libOrderPayTimeHour.text = String.format("0%s", hours.toString())
                            }

                            else -> {
                                binding.libOrderPayTimeHour.text = hours.toString()
                            }
                        }
                        when {
                            minutes == null -> {
                                binding.libOrderPayTimeMin.text = "00"
                            }

                            minutes < 10 -> {
                                binding.libOrderPayTimeMin.text = String.format("0%s", minutes.toString())
                            }

                            else -> {
                                binding.libOrderPayTimeMin.text = minutes.toString()
                            }
                        }

                        when {
                            seconds == null -> {
                                binding.libOrderPayTimeSecond.text = "00"
                            }

                            seconds < 10 -> {
                                binding.libOrderPayTimeSecond.text = String.format("0%s", seconds.toString())
                            }

                            else -> {
                                binding.libOrderPayTimeSecond.text = seconds.toString()
                            }
                        }

                        prePayTime -= 1000
                    }
                }
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any) {
        if (event is FinishCashierEvent) {
            finish()
        }
    }

    private fun jumpOrderDetail() {
        if (true == isFromIntegral) {
            ARouter.getInstance()
                .build(Router.ActivityScope.integralOrderDetailActivity)
                .withString(CommonConstant.BundleKey.ORDERNO, prePayCode)
                .navigation()
        } else {
            if (orderType == "PRE_SALE_SELF_PICKUP") {
                ARouter.getInstance()
                    .build(Router.ActivityScope.offlineOrderDetailActivity)
                    .withString(CommonConstant.BundleKey.ORDERNO, prePayCode)
                    .navigation()
            } else {
                ARouter.getInstance()
                    .build(Router.ActivityScope.onlineOrderDetailActivity)
                    .withString(CommonConstant.BundleKey.ORDERNO, prePayCode)
                    .navigation()
            }
        }
        finish()
    }

    private fun dealStamp(stamp: Long): Map<String, Long> {
        val timeMap = mutableMapOf<String, Long>()
        val hours: Long = stamp / (1000 * 60 * 60)
        val minutes: Long = (stamp - hours * (1000 * 60 * 60)) / (1000 * 60)
        val seconds: Long = (stamp - hours * (1000 * 60 * 60) - minutes * (1000 * 60)) / 1000

        timeMap["hours"] = hours
        timeMap["minutes"] = minutes
        timeMap["seconds"] = seconds
        return timeMap
    }


    /**
     * 切换支付类型
     */
    private fun switchTypePay(isWx: Boolean?) {
        //TAG = 1：选中，0：未选中
        val wxPayTag = binding.libOrderPayWx.tag
        val aliPayTag = binding.libOrderPayAlipay.tag
        if (isWx == true && "1" == wxPayTag) {
            return
        } else if (isWx == false && "1" == aliPayTag) {
            return
        }

        when (isWx) {
            false -> {
                binding.libOrderPayWx.tag = "0"
                binding.libOrderPayAlipay.tag = "1"
                binding.libOrderPayWx.setDrawableRes(rightDrawableRes = R.drawable.lib_order_shopping_cart_ic_selected_normal)
                binding.libOrderPayAlipay.setDrawableRes(rightDrawableRes = R.drawable.lib_order_ic_selected)
                binding.libOrderPayCommit.isSelected = true
            }

            true -> {
                binding.libOrderPayWx.tag = "1"
                binding.libOrderPayAlipay.tag = "0"
                binding.libOrderPayWx.setDrawableRes(rightDrawableRes = R.drawable.lib_order_ic_selected)
                binding.libOrderPayAlipay.setDrawableRes(rightDrawableRes = R.drawable.lib_order_shopping_cart_ic_selected_normal)
                binding.libOrderPayCommit.isSelected = true
            }

            else -> {
                binding.libOrderPayWx.tag = "0"
                binding.libOrderPayAlipay.tag = "0"
                binding.libOrderPayWx.setDrawableRes(rightDrawableRes = R.drawable.lib_order_shopping_cart_ic_selected_normal)
                binding.libOrderPayAlipay.setDrawableRes(rightDrawableRes = R.drawable.lib_order_shopping_cart_ic_selected_normal)
                binding.libOrderPayCommit.isSelected = false
            }
        }
    }

    private fun payType(): String {
        val wxPayTag = binding.libOrderPayWx.tag
        return if ("1" == wxPayTag) { // 微信
            CommonConstant.Args.PAY_TYPE_WECHAT
        } else { // 支付宝
            CommonConstant.Args.PAY_TYPE_ALIPAY
        }
    }

    private fun initTitle() {
        binding.libOrderTitleStatusBar.layoutParams.height = statusBarHeight()

        binding.ivNavBack.setOnClickListener {
            requestCancelOrderRetainInfo()
        }

        binding.tvNavTitle.text = "收银台"
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        super.onBackPressed()
        requestCancelOrderRetainInfo()
    }

    private fun jumpPayResult(prePayData: String, needPay: Boolean, spuCode: String, channelCode: String) {
        ARouter.getInstance().build(Router.ActivityScope.orderPayResultAct)
            .withString(CommonConstant.BundleKey.PRE_PAY_CODE, prePayCode)
            .withString(CommonConstant.BundleKey.PRE_PAY_MONEY, prePayMoney)
            .withString(CommonConstant.BundleKey.PRE_PAY_DATA, prePayData)
            .withBoolean(CommonConstant.BundleKey.PRE_PAY_NEED_PAY, needPay)
            .withString(CommonConstant.BundleKey.PRE_PAY_TYPE, channelCode)
            .withLong(CommonConstant.BundleKey.PRE_PAY_TIME, prePayTime)
            .withLong(CommonConstant.BundleKey.SYSTEM_CANCEL_DURATION, orderEntity?.orderMainInfoDTO?.systemCancelDuration?.toLong() ?: 0)
            .withString(CommonConstant.BundleKey.PRE_PAY_INTEGRAL, prePayIntegral)
            .withString(CommonConstant.BundleKey.SPU_CODE, spuCode)
            .withString(CommonConstant.BundleKey.PRE_PAY_ORDER_TYPE, orderType)
            .withString(CommonConstant.BundleKey.ORDER_TRADE_MODEL, tradeModel)
            .withBoolean(CommonConstant.BundleKey.IS_INTEGRAL_EXCHANGE, isFromIntegral ?: false)
            .navigation()
        finish()
    }

    private fun requestOrderPay(spuCode: String) {
        val mPrePayCode = prePayCode
        if (null != mPrePayCode) {
            val orderRequest = OrderPayNewRequest(
                orderCodeList = arrayListOf(mPrePayCode),
                payMethodCode = payType(),
                paymentMethodCode = if (CommonConstant.Args.PAY_TYPE_WECHAT == payType()) { // 微信
                    "M007"
                } else { // 支付宝
                    "M005"
                }
            )
            orderViewModel.doOrderPay(orderRequest).observe(this) {
                it.response?.let { response ->
                    response.data?.let { bean ->
                        jumpPayResult(bean.prePayData, bean.needPay, spuCode, bean.channelCode ?: payType())
                    }
                } ?: it.errorResponse?.let { errorResponse ->
                    toast(errorResponse.errorMessage)
                }
                dismissLoading()
            }
        } else {
            dismissLoading()
            toast("支付环境出现异常，请稍后重试！")
            finish()
        }
    }

    /**
     * 支付订单信息查询-(收银台)
     */
    private fun requestOrderInfoPay() {
        prePayCode?.let { prePayCode ->
            orderViewModel.orderDetailForPay(prePayCode).observe(this) {
                it.response?.let { response ->
                    getOrderDetailSuccess(response)
                } ?: it.errorResponse?.let { errorResponse ->
                    dismissLoading()
                    when (errorResponse.errorType) {
                        ErrorType.APPLY_CURRENT_LIMITING.code,
                        ErrorType.OPERATION_FAILED.code -> {
                            toast(errorResponse.errorMessage)
                        }

                        else -> {
                            toast(errorResponse.errorMessage)
                        }
                    }
                }
            }
        }
    }

    private fun getOrderDetailSuccess(response: OrderDetailV2lResponseX?) {
        orderEntity = response?.data
        val dataEntity = response?.data
        //判断支付金额是否改变
        if (null != dataEntity?.orderMainInfoDTO) {
            val tradeModel = dataEntity.orderMainInfoDTO.tradeModel
            val preSaleType = dataEntity.orderMainInfoDTO.preSaleType
            prePayTime = dataEntity.orderMainInfoDTO.payRemainingTime.toLong()
            //订单状态1:待付款;2:待发货;3:已部分发货;4:待收货;5:交易成功;6:交易取消;7:退款中
            val orderStatus = dataEntity.orderMainInfoDTO.orderStatus
            val tradeAmount = dataEntity.orderMainInfoDTO.tradeAmount
            if (orderType.isNullOrEmpty()) {
                orderType = dataEntity.orderMainInfoDTO.orderType
            }
            val payTime: Long = dataEntity.orderMainInfoDTO.payRemainingTime.toLong()
            if (orderStatus != 1) {
                Toast.makeText(this, "订单支付状态错误...", Toast.LENGTH_SHORT).show()
                return
            }

            val newAmount = if (orderType == "PRE_SALE_SELF_PICKUP"
                && tradeModel == OrderEntity.TradeModel.RETAIL.name
                && preSaleType == "DEPOSIT"
            ) {
                //订金应付
                BigDecimal(orderEntity?.orderMainInfoDTO?.depositTotalAmount ?: 0.0)
            } else {
                //应付金额
                BigDecimal(tradeAmount)
            }
            val oldAmount = BigDecimal(prePayMoney)
            val oldAmountVal = oldAmount.setScale(2, BigDecimal.ROUND_HALF_UP).toDouble()

            val newAmountVal = newAmount.setScale(2, BigDecimal.ROUND_HALF_UP).toDouble()

            showLoading()
            when {
                isAgainPay -> {
                    //重新支付（重置页面计时器）
                    isAgainPay = !isAgainPay
                    refreshTimer(newAmountVal, payTime)
                    dismissLoading()
                }

                oldAmountVal == newAmountVal -> {
                    //去支付，调起支付SDK
                    val spuCode = if (dataEntity.orderDetailV2DTOList.isNotEmpty()) {
                        dataEntity.orderDetailV2DTOList.get(0).spuCode
                    } else {
                        ""
                    }
                    requestOrderPay(spuCode)
                }

                else -> {
                    //需要弹窗金额变化提示框，并刷新金额和支付剩余时间
                    dismissLoading()
                    showNormalDialog(
                        "金额变更提示", "您的订单应付金额有更新，请刷新当前页面并重新支付",
                        confirmStr = "刷新", cancelAble = false, mFragmentManager = supportFragmentManager
                    ) {
                        if (it) {
                            refreshTimer(newAmountVal, payTime)
                        }
                    }
                }
            }
        } else {
            dismissLoading()
        }
    }

    private fun refreshTimer(newAmountVal: Double, payTime: Long) {
        prePayMoney = newAmountVal.toString()
        prePayTime = payTime
        binding.libOrderPayMoney.text = prePayMoney
        binding.libOrderPayTypeBar.visibility = if (prePayMoney == "0.00") {
            View.GONE
        } else {
            View.VISIBLE
        }
        timer?.cancel()
        timer?.purge()
        startTimer()
    }

    /**
     * 退出收银台文案请求
     */
    private fun requestCancelOrderRetainInfo() {
        showLoading()
        if (prePayCode?.isNotEmpty() == true) {
            orderViewModel.doOrderRetainInfo(OrderRetainInfoRequest(orderCode = prePayCode ?: "", type = "EXIT_CHECKSTAND")).observe(this) {
                it.response?.let { response ->
                    //收银台挽留文案
                    response.data?.let { retain ->
                        showOrderCashierRetain(
                            mFragmentManager = supportFragmentManager,
                            retainInfo = retain,
                            block = { isCancel ->
                                if (isCancel) {
                                    jumpOrderDetail()
                                }
                            })
                    }
                } ?: it.errorResponse?.let {
                    showBackHint()
                }
                dismissLoading()
            }
        } else {
            showBackHint()
            dismissLoading()
        }
    }

    private fun showBackHint() {
        showOrderCashierRetain(
            mFragmentManager = supportFragmentManager,
            retainInfo = null,
            block = { isCancel ->
                jumpOrderDetail()
            })
    }

}