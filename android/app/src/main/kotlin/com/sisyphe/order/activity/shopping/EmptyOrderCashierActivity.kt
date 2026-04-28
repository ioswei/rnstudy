package com.sisyphe.order.activity.shopping

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.OrderViewModel
import com.sisyphe.framework.dismissLoading
import com.sisyphe.framework.event.CloseWishesEvent
import com.sisyphe.framework.event.FinishCashierEvent
import com.sisyphe.framework.showLoading
import com.sisyphe.framework.view.showNormalDialog
import com.sisyphe.gaea.pojo.order.response.OrderDetailV2lResponseX
import com.sisyphe.gaea.pojo.request.OrderPayNewRequest
import com.sisyphe.login.event.FinishOrderConfirmEvent
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.math.BigDecimal
import java.text.DecimalFormat


@Route(path = Router.ActivityScope.emptyOrderPayCashierAct, name = "空白订单收银台")
@AndroidEntryPoint
class EmptyOrderCashierActivity : AppCompatActivity() {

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

    /**
     * 支付方式 1：微信 2：支付宝
     */
    @JvmField
    @Autowired(name = CommonConstant.BundleKey.PRE_PAY_TYPE)
    var payType: String? = null

    /**
     * 是否是积分兑换
     */
    @Autowired(name = CommonConstant.BundleKey.IS_INTEGRAL_EXCHANGE)
    @JvmField
    var isFromIntegral: Boolean? = false

    private val orderViewModel: OrderViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)

        initView()

        EventBus.getDefault().post(CloseWishesEvent())
    }

    override fun onDestroy() {
        super.onDestroy()
        EventBus.getDefault().unregister(this)
    }

    private fun initView() {
        val format = DecimalFormat("0.00")
        prePayMoney = format.format(BigDecimal(prePayMoney))

        requestOrderDetail()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any) {
        if (event is FinishCashierEvent) {
            finishActivity()
        }
    }

    private fun payType(): String {
        return if ("1" == payType) {
            // 微信
            CommonConstant.Args.PAY_TYPE_WECHAT
        } else {
            // 支付宝
            CommonConstant.Args.PAY_TYPE_ALIPAY
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        super.onBackPressed()
        finishActivity()
    }

    private fun jumpPayResult(prePayData: String, needPay: Boolean, spuCode: String, channelCode: String) {
        ARouter.getInstance().build(Router.ActivityScope.orderPayResultAct)
            .withString(CommonConstant.BundleKey.PRE_PAY_CODE, prePayCode)
            .withString(CommonConstant.BundleKey.PRE_PAY_MONEY, prePayMoney)
            .withString(CommonConstant.BundleKey.PRE_PAY_DATA, prePayData)
            .withBoolean(CommonConstant.BundleKey.PRE_PAY_NEED_PAY, needPay)
            .withString(CommonConstant.BundleKey.PRE_PAY_TYPE, channelCode)
            .withLong(CommonConstant.BundleKey.PRE_PAY_TIME, prePayTime)
            .withString(CommonConstant.BundleKey.PRE_PAY_INTEGRAL, prePayIntegral)
            .withString(CommonConstant.BundleKey.SPU_CODE, spuCode)
            .withString(CommonConstant.BundleKey.PRE_PAY_ORDER_TYPE, orderType)
            .withBoolean(CommonConstant.BundleKey.IS_INTEGRAL_EXCHANGE, isFromIntegral ?: false)
            .navigation()
        finishActivity()
    }

    private fun requestOrderPay(spuCode: String) {
        val mPrePayCode = prePayCode
        if (null != mPrePayCode) {
            val orderRequest = OrderPayNewRequest(
                orderCodeList = arrayListOf(mPrePayCode),
                payMethodCode = payType(),
                paymentMethodCode = if (CommonConstant.Args.PAY_TYPE_WECHAT == payType()) {
                    // 微信
                    "M007"
                } else {
                    // 支付宝
                    "M005"
                }
            )
            orderViewModel.doOrderPay(orderRequest).observe(this) { response ->
                when (response) {
                    is RemoteWrapResponse.Error -> {
                        toast(response.errorResponse?.errorMessage)
                        finishActivity()
                    }

                    is RemoteWrapResponse.Success -> {
                        response.response?.data?.let {
                            jumpPayResult(it.prePayData, it.needPay, spuCode, it.channelCode ?: payType())
                        }
                    }
                }
            }
        } else {
            toast("支付环境出现异常，请稍后重试！")
            finishActivity()
        }

        dismissLoading()
    }

    private fun requestOrderDetail() {
        showLoading()
        prePayCode?.let { prePayCode ->
            orderViewModel.orderDetailForPay(prePayCode).observe(this) {
                val response = it.response
                if (null != it.response) {
                    getOrderDetailSuccess(response)
                }
            }
        }
    }

    private fun getOrderDetailSuccess(response: OrderDetailV2lResponseX?) {
        val dataEntity = response?.data
        //判断支付金额是否改变
        if (null != dataEntity?.orderMainInfoDTO) {
            //订单状态1:待付款;2:待发货;3:已部分发货;4:待收货;5:交易成功;6:交易取消;7:退款中
            val orderStatus = dataEntity.orderMainInfoDTO.orderStatus
            val tradeAmount = dataEntity.orderMainInfoDTO.tradeAmount
            val payTime: Long = dataEntity.orderMainInfoDTO.payRemainingTime.toLong()
            if (orderStatus != 1) {
                toast("订单支付状态错误...")
                return
            }

            val oldAmount = BigDecimal(prePayMoney)
            val oldAmountVal = oldAmount.setScale(2, BigDecimal.ROUND_HALF_UP).toDouble()
            val newAmount = BigDecimal(tradeAmount)
            val newAmountVal = newAmount.setScale(2, BigDecimal.ROUND_HALF_UP).toDouble()
            when (oldAmountVal) {
                newAmountVal -> {
                    //去支付，调起支付SDK
                    val spuCode = if (dataEntity.orderDetailV2DTOList.isNotEmpty()) {
                        dataEntity.orderDetailV2DTOList[0].spuCode
                    } else {
                        ""
                    }
                    requestOrderPay(spuCode)
                }

                else -> {
                    //需要弹窗金额变化提示框，并刷新金额和支付剩余时间
                    dismissLoading()
                    showNormalDialog(
                        titleStr = "金额变更提示", "您的订单应付金额有更新，请刷新当前页面并重新支付",
                        confirmStr = "刷新",
                        cancelAble = false,
                        mFragmentManager = supportFragmentManager
                    ) {
                        if (it) {
                            refreshTimer(newAmountVal, payTime)
                        }
                    }
                }
            }
        }
    }

    private fun refreshTimer(newAmountVal: Double, payTime: Long) {
        prePayMoney = newAmountVal.toString()
        prePayTime = payTime
    }

    private fun finishActivity() {
        finish()
        EventBus.getDefault().post(FinishOrderConfirmEvent())
    }

}