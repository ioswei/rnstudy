package com.sisyphe.order.activity.shopping

import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextUtils
import android.text.style.AbsoluteSizeSpan
import android.text.style.ForegroundColorSpan
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.alipay.sdk.app.EnvUtils
import com.alipay.sdk.app.PayTask
import com.chinaums.pppay.unify.UnifyPayPlugin
import com.chinaums.pppay.unify.UnifyPayRequest
import com.gaea.viewModel.MirrorViewModel
import com.gaea.viewModel.OrderViewModel
import com.gyf.immersionbar.ImmersionBar
import com.poseidon.Poseidon
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.dismissLoading
import com.sisyphe.framework.event.AlipayMiniEvent
import com.sisyphe.framework.event.FinishCashierEvent
import com.sisyphe.framework.event.PayFinishEvent
import com.sisyphe.framework.event.ReturnStoreEvent
import com.sisyphe.framework.event.WXPayMiniEvent
import com.sisyphe.framework.iWXApi
import com.sisyphe.framework.showLoading
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.utils.NumericalCovertUtil
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.OrderEntity
import com.sisyphe.gaea.entity.OrderType
import com.sisyphe.gaea.pojo.order.response.OfflineOrderDetailResponse
import com.sisyphe.gaea.pojo.order.response.OrderDetailV2lResponseX
import com.sisyphe.gaea.pojo.request.OrderPayNewRequest
import com.sisyphe.gaea.pojo.response.OrderPayNewResponseX
import com.sisyphe.mobile.R
import com.sisyphe.mobile.alipay.AuthResult
import com.sisyphe.mobile.alipay.PayResult
import com.sisyphe.mobile.databinding.LibOrderActivityOrderPayResultBinding
import com.sisyphe.order.event.PaySuccessEvent
import com.sisyphe.order.widget.pay.event.PayEvent
import com.sisyphe.order.widget.pay.event.WXPayEvent
import com.sisyphe.order.widget.pojo.PaySDKEntity
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.jsonInit
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import com.sisyphe.toolkit.urlDecode
import com.tencent.mm.opensdk.modelbiz.WXLaunchMiniProgram
import com.tencent.mm.opensdk.modelpay.PayReq
import com.tencent.mm.opensdk.openapi.WXAPIFactory
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.util.Locale
import kotlin.math.abs


@Route(path = Router.ActivityScope.orderPayResultAct, name = "订单支付结果")
@AndroidEntryPoint
class OrderPayResultActivity : AppCompatActivity() {

    private lateinit var binding: LibOrderActivityOrderPayResultBinding

    companion object {
        private const val PAY_STATUS_TYPE_WAIT = 1
        private const val PAY_STATUS_TYPE_SUCCESS = 2
        private const val PAY_STATUS_TYPE_FAIL = 3
        private const val PAY_STATUS_TYPE_CANCEL = 4
        private var currentOrderStatus = PAY_STATUS_TYPE_WAIT
        private const val MSG_WHAT_SDK_AUTH_FLAG = 1
        private const val MSG_WHAT_SDK_PAY_FLAG = 2
    }

    private val orderViewModel: OrderViewModel by viewModels()

    private val mirrorViewModel: MirrorViewModel by viewModels()

    /**
     * 是否检查回调结果
     */
    private var isCheckResult = false

    /**
     * 是否允许初始化页面时支付
     */
    private var allowPayToInit = false

    @JvmField
    @Autowired(name = CommonConstant.BundleKey.PRE_PAY_DATA)
    var prePayData: String? = null

    @JvmField
    @Autowired(name = CommonConstant.BundleKey.PRE_PAY_ORDER_TYPE)
    var orderType: String? = null

    /**
     * 零元订单是否已支付完成
     */
    @JvmField
    @Autowired(name = CommonConstant.BundleKey.PRE_PAY_NEED_PAY)
    var needPay: Boolean = true

    @JvmField
    @Autowired(name = CommonConstant.BundleKey.PRE_PAY_CODE)
    var prePayCode: String? = null

    @JvmField
    @Autowired(name = CommonConstant.BundleKey.PRE_PAY_TYPE)
    var prePayType: String? = null

    @JvmField
    @Autowired(name = CommonConstant.BundleKey.PRE_PAY_TIME)
    var prePayTime: Long = 0

    @JvmField
    @Autowired(name = CommonConstant.BundleKey.SYSTEM_CANCEL_DURATION)
    var systemCancelDuration: Long = 0

    @JvmField
    @Autowired(name = CommonConstant.BundleKey.PRE_PAY_INTEGRAL)
    var prePayIntegral: String? = null

    @JvmField
    @Autowired(name = CommonConstant.BundleKey.PRE_PAY_MONEY)
    var prePayMoney: String? = null

    @Autowired(name = CommonConstant.BundleKey.SPU_CODE)
    lateinit var spuCode: String

    @Autowired(name = CommonConstant.BundleKey.ORDER_TRADE_MODEL)
    @JvmField
    var tradeModel: String? = null

    /**
     * 是否是积分兑换
     */
    @Autowired(name = CommonConstant.BundleKey.IS_INTEGRAL_EXCHANGE)
    @JvmField
    var isFromIntegral: Boolean? = false

    /**
     * 是否重新支付
     */
    private var isAgainPay = false

    private var countDownTimer: CountDownTimer? = null

    private val aliPayCallbackHandler = Handler(Looper.getMainLooper()) { msg ->
        when (msg.what) {
            MSG_WHAT_SDK_AUTH_FLAG -> {
                val authResult = AuthResult(msg.obj as Map<String?, String?>, true)
                val resultStatus: String = authResult.resultStatus
                if (TextUtils.equals(
                        resultStatus,
                        "9000"
                    ) && TextUtils.equals(authResult.resultCode, "200")
                ) {
                    toast("授权成功\n" + String.format("authCode:%s", authResult.authCode))
                } else {
                    toast("授权失败" + String.format("authCode:%s", authResult.authCode))
                    payFail()
                }
            }

            MSG_WHAT_SDK_PAY_FLAG -> {
                val payResult = PayResult(msg.obj as Map<String?, String?>)
                val resultStatus1: String = payResult.resultStatus
                when {
                    TextUtils.equals(resultStatus1, "9000") -> {// 判断resultStatus 为9000则代表支付成功
                        //支付成功
                        currentOrderStatus = PAY_STATUS_TYPE_SUCCESS
                        //支付结果埋点
                        track("成功")
                    }

                    TextUtils.equals(resultStatus1, "6001") -> { // 该笔订单真实的支付结果，需要依赖服务端的异步通知。
                        //取消支付
                        currentOrderStatus = PAY_STATUS_TYPE_CANCEL
                    }

                    else -> { // 该笔订单真实的支付结果，需要依赖服务端的异步通知。
                        //支付失败
                        currentOrderStatus = PAY_STATUS_TYPE_FAIL
                        //支付结果埋点
                        track("失败")
                    }
                }
                dealAliPayStatus()
            }
        }
        false
    }

    /**
     * 支付结果埋点
     */
    private fun track(result: String) {
        trackLambda("PayResultPageView") {
            buildJsonObject {
                put("OrderNo", prePayCode)
                put("PayResult", result)
            }
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        if (Poseidon.getBoolean(CommonConstant.SpKey.SAND_BOX, false)) {
            EnvUtils.setEnv(EnvUtils.EnvEnum.SANDBOX)
        } else {
            EnvUtils.setEnv(EnvUtils.EnvEnum.ONLINE)
        }
        super.onCreate(savedInstanceState)
        binding = LibOrderActivityOrderPayResultBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ImmersionBar.with(this)
            .statusBarView(binding.libOrderTitleStatusBar)
            .statusBarDarkFont(true)
            .autoNavigationBarDarkModeEnable(true)
            .init()

        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)
        allowPayToInit = true

        initView()

        EventBus.getDefault().post(PayFinishEvent())
    }

    override fun onRestart() {
        super.onRestart()
        /* 银联支付宝微信支付 */
        if (CommonConstant.Args.PAY_TYPE_UNIFY_ALIPAY == prePayType || CommonConstant.Args.PAY_TYPE_UNIFY_WECHAT == prePayType && isCheckResult) {
            Handler(Looper.getMainLooper()).postDelayed({
                prePayCode?.let { prePayCode ->
                    orderViewModel.doGetOrderDetailListV2(prePayCode)
                        .observe(this@OrderPayResultActivity) {
                            if (isCheckResult) {
                                val response = it.response
                                if (null != response) {
                                    getOrderDetailSuccess(response)
                                } else {
                                    payFail()
                                }
                            }
                        }
                }
            }, 3000)
        }
    }

    private fun initView() {
        initTitle()

        currentOrderStatus = PAY_STATUS_TYPE_WAIT
        dealOrderStatusUI()
        if (!needPay) {
            /*零元订单支付完成*/
            currentOrderStatus = PAY_STATUS_TYPE_SUCCESS
            dealOrderStatusUI()
        } else {
            if (prePayData == null && allowPayToInit) {
                requestOrderPay()
            } else if (allowPayToInit) {
                prePayData?.let { jumPaySDK(it) }
            }
        }
        allowPayToInit = false

        binding.libOrderPayToOrderAgain.setRepeatClickListener {
            //需要重新请求接口获取支付金额，有可能后台修改数据导致，显示支付数据不同步
            jumpPay(
                prePayCode ?: "",
                prePayMoney ?: "0",
                prePayTime,
                prePayIntegral ?: "0"
            )
        }
    }

    private fun assembleShareObject(goodsEntity: GoodsEntity): ShareObject {
        //处理分享链接
        val title = goodsEntity.appShowName
        var description = goodsEntity.operatorRecommend
        if (description == null || "" == description) {
            description = goodsEntity.editorRecommend
        }
        if (description == null || "" == description) {
            description = goodsEntity.editorRecommend
        }
        if (description == null || "" == description) {
            description = "我在西西弗发现了一件好物，快来看看吧！"
        }
        val coverUrl = goodsEntity.giftPictureShareUrl
        var shareUrl = goodsEntity.h5ShareSkuCodeUrl
        shareUrl = shareUrl.urlDecode()
        val linkObject = ShareObject.LinkObject(
            title,
            title,
            title,
            description,
            shareUrl,
            coverUrl
        )
        //处理分享海报
        val normalObject = ShareObject.NormalObject(
            title = goodsEntity.appShowName,
            coverUrl = coverUrl,
            bitmaps = null,
            imageUrls = null,
            authorPress = null,
            posterType = ShareEnum.PosterType.GIFT
        )

        val salePrice =
            if (goodsEntity.minSalePrice >= goodsEntity.maxSalePrice) {
                goodsEntity.minSalePrice
            } else {
                "${goodsEntity.minSalePrice}-${goodsEntity.maxSalePrice}"
            }

        val authorName = goodsEntity.authorAdapter.appendAuthorName()

        val goodObject = ShareObject.GoodObject(
            spuCode = goodsEntity.spuCode,
            spuType = goodsEntity.spuType,
            coverImageUrl = coverUrl,
            title = goodsEntity.appShowName ?: "",
            desc = description,
            price = "¥ $salePrice",
            author = authorName,
            publish = goodsEntity.pressInfo.pressName
        )

        val personalLetterObject = ShareObject.PersonalLetterObject(
            type = ShareObject.MessageType.Product,
            goodObject = goodObject
        )

        return ShareObject(
            stype = ShareEnum.SourceType.PRODUCT,
            qrUrl = goodsEntity.h5ShareSkuCodeUrl,
            null,
            normalObject = normalObject,
            null,
            null,
            linkObject = linkObject,
            personalLetterObject = personalLetterObject
        )
    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        if (countDownTimer != null) {
            countDownTimer?.cancel()
            countDownTimer = null
        }
        super.onDestroy()
    }

    private fun initTitle() {
        binding.libOrderTitleStatusBar.layoutParams.height = com.pocket.doraemon.statusBarHeight()

        binding.ivNavBack.setOnClickListener {
            //注意：与产品沟通，初音未来支付成功后，返回按钮直接关闭（活动页不关，这样关闭成功页直接就是活动页）
            finish()
        }

        binding.tvNavTitle.text = "等待支付结果"
    }

    private fun requestOrderPay() {
        val mPrePayCode = prePayCode
        val mPrePayType = prePayType
        if (null != mPrePayCode && null != mPrePayType) {
            val orderRequest = OrderPayNewRequest(
                orderCodeList = arrayListOf(mPrePayCode),
                payMethodCode = mPrePayType,
                paymentMethodCode = if (mPrePayType == CommonConstant.Args.PAY_TYPE_WECHAT) { // 微信
                    "M007"
                } else { // 支付宝
                    "M005"
                }
            )
            showLoading()
            orderViewModel.doOrderPay(orderRequest).observe(this) {
                it.response?.let { response ->
                    getOrderPaySuccess(response)
                } ?: it.errorResponse?.let { errorResponse ->
                    toast(errorResponse.errorMessage)
                    payFail()
                }
                dismissLoading()
            }
        } else {
            toast("支付环境出现异常，请稍后重试！")
            finish()
        }
    }

    private fun jumPaySDK(prePay: String?) {
        isCheckResult = true
        if (prePay == null) {
            toast("支付参数错误，请稍后重试！")
            payFail()
            return
        }
        //支付调用成功，获取支付凭证信息（微信或者支付宝），调起sdk
        if (CommonConstant.Args.PAY_TYPE_ALIPAY == prePayType) {
            // 支付宝
            payAli(prePay)
        } else if (CommonConstant.Args.PAY_TYPE_WECHAT == prePayType) {
            // 微信
            payWechat(prePay)
        } else if (CommonConstant.Args.PAY_TYPE_UNIFY_ALIPAY == prePayType) {
            // 银联阿里
            payUnifyAli(prePay)
        } else if (CommonConstant.Args.PAY_TYPE_UNIFY_WECHAT == prePayType) {
            // 银联微信
            payUnifyWechat(prePay)
        } else if (CommonConstant.Args.PAY_TYPE_YIBAO_ALIPAY == prePayType) {
            ybAli(prePay)
        } else if (CommonConstant.Args.PAY_TYPE_YIBAO_WECHAT == prePayType) {
            ybWechat(prePay)
        }
    }

    /**
     * 支付宝支付
     */
    private fun payAli(prePay: String) {
        try {
            val alipayBean = jsonInit().decodeFromString<PaySDKEntity>(prePay)

            val payRunnable = Runnable {
                val alipay = PayTask(this)
                val result = alipay.payV2(alipayBean.signStr, true)
                val msg = Message()
                msg.what = MSG_WHAT_SDK_PAY_FLAG
                msg.obj = result
                aliPayCallbackHandler.sendMessage(msg)
            }
            val payThread = Thread(payRunnable)
            payThread.start()
        } catch (e: Exception) {
            return
        }
    }

    /**
     * 微信支付
     */
    private fun payWechat(prePay: String) {
        try {
            val wxBean = jsonInit().decodeFromString<PaySDKEntity>(prePay)
            if (iWXApi == null) {
                payFail()
                return
            }
            if (!iWXApi!!.isWXAppInstalled) {//判断微信是否安装
                toast("未安装微信")
                payFail()
                return
            }
            val payReq = PayReq()
            payReq.appId = CommonConstant.WX_APP_ID
            payReq.partnerId = wxBean.partnerid
            payReq.prepayId = wxBean.prepayid
            payReq.packageValue = "Sign=WXPay"
            payReq.nonceStr = wxBean.noncestr
            payReq.timeStamp = wxBean.timestamp
            payReq.sign = wxBean.sign
            iWXApi!!.sendReq(payReq)
        } catch (e: Exception) {
            return
        }
    }

    /**
     * 银联支付宝支付
     */
    private fun payUnifyAli(prePay: String) {
        try {
            if (isInstallClient("com.eg.android.AlipayGphone")) {
                val msg = UnifyPayRequest()
                msg.payChannel = UnifyPayRequest.CHANNEL_ALIPAY_MINI_PROGRAM
                msg.payData = prePay
                UnifyPayPlugin.getInstance(this).sendPayRequest(msg)
            } else {
                toast("未安装支付宝客户端")
                unifyPayStatus(AlipayMiniEvent.PayResultState.RESULT_OTHER_ERROR)
            }
        } catch (e: Exception) {
            return
        }
    }

    /**
     * 银联微信支付
     */
    private fun payUnifyWechat(prePay: String) {
        try {
            if (isInstallClient("com.tencent.mm")) {
                val msg = UnifyPayRequest()
                msg.payChannel = UnifyPayRequest.CHANNEL_WEIXIN
                msg.payData = prePay
                UnifyPayPlugin.getInstance(this).sendPayRequest(msg)
            } else {
                toast("未安装微信客户端")
                unifyPayStatus(AlipayMiniEvent.PayResultState.RESULT_OTHER_ERROR)
            }
        } catch (e: Exception) {
            return
        }
    }

    /**
     * 易宝支付宝支付
     */
    private fun ybAli(prePay: String) {
        try {
            val prePayBean = jsonInit().decodeFromString<PaySDKEntity>(prePay)
            if (isInstallClient("com.eg.android.AlipayGphone")) {
                // 跳转路径示例：alipays://platformapi/startapp?appId=20170713077xxxxx&page=x/yz&query=xx%3dxx
//                val uriStr = "alipays://platformapi/startapp?appId=${appId}&page=${path}&thirdPartScheme=sisyphe.qmfpppay"
//                uriStr = "${uriStr}sisyphe.qmfpppay://"
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(prePayBean.prePayTn))
                startActivity(intent)
            } else {
                toast("未安装支付宝客户端")
                unifyPayStatus(AlipayMiniEvent.PayResultState.RESULT_OTHER_ERROR)
            }
        } catch (e: Exception) {
            return
        }
    }

    /**
     * 易宝微信支付
     */
    private fun ybWechat(prePay: String) {
        try {
            val prePayBean = jsonInit().decodeFromString<PaySDKEntity>(prePay)
            val appId: String = prePayBean.appId
            val miniId: String = prePayBean.miniProgramOrgId
            val path: String = prePayBean.prePayTn
            if (isInstallClient("com.tencent.mm")) {
                // 填移动应用(App)的 AppId，非小程序的 AppID
                val api = WXAPIFactory.createWXAPI(this, appId)
                val req = WXLaunchMiniProgram.Req()
                req.userName = miniId // 填小程序原始id
                req.path = path //拉起小程序页面的可带参路径，不填默认拉起小程序首页，对于小游戏，可以只传入 query 部分，来实现传参效果，如：传入 "?foo=bar"。
                req.miniprogramType = WXLaunchMiniProgram.Req.MINIPTOGRAM_TYPE_RELEASE // 可选打开 开发版，体验版和正式版
                api.sendReq(req)
            } else {
                toast("未安装微信客户端")
                unifyPayStatus(AlipayMiniEvent.PayResultState.RESULT_OTHER_ERROR)
            }
        } catch (e: Exception) {
            return
        }
    }

    /**
     * 判断对应客户端是否安装
     * 支付宝客户端的包名："com.eg.android.AlipayGphone"
     * 微信客户端的包名："com.tencent.mm"
     * 云闪付客户端的包名："com.unionpay"
     */
    private fun isInstallClient(clientPackageName: String): Boolean {
        val pm: PackageManager = packageManager
        return try {
            val info = pm.getPackageInfo(clientPackageName, 0)
            info != null
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
            false
        }
    }

    private fun dealOrderStatusUI() {
        binding.libOrderPayToOrderAgain.visibility = View.GONE
        binding.libOrderPayToMarket.visibility = View.GONE
        binding.libOrderPayToOrderDetail.apply {
            visibility = View.VISIBLE
            setTextColor_(Color.parseColor("#7A7A7A"))
            setStrokeColor(Color.parseColor("#7A7A7A"))
        }

        when (currentOrderStatus) {
            PAY_STATUS_TYPE_WAIT -> {
                payWaiting()
            }

            PAY_STATUS_TYPE_SUCCESS -> {
                if (orderType == "PRE_SALE_SELF_PICKUP") {
                    prepaySuccess()
                } else {
                    paySuccess()
                }
            }

            PAY_STATUS_TYPE_CANCEL -> {
                payFail()
            }

            PAY_STATUS_TYPE_FAIL -> {
                // 支付失败，请求显示数据
                payFailed()
            }
        }
    }

    /**
     * 等待支付
     */
    private fun payWaiting() {
        binding.tvNavTitle.text = String.format("%s", "等待支付结果")
        binding.libOrderPayResultStatusImage.setImageResource(R.drawable.lib_order_pay_result_ic_wait)
        binding.libOrderPayResultStatus.text = String.format("%s", "支付中")
        if (true == isFromIntegral) {
            binding.libOrderPayReslutDesc.apply {
                text = String.format(
                    "%s",
                    "正在等待支付结果返回，如果您已付款成功可以在“我的积分-兑换记录”页面查看订单进度"
                )
                visibility = View.VISIBLE
            }
            binding.libOrderPayToOrderDetail.apply {
                setRepeatClickListener {
                    jumpIntegralOrderDetail()
                }
            }
        } else {
            binding.libOrderPayReslutDesc.apply {
                text = String.format(
                    "%s",
                    "正在等待支付结果返回，如果您已付款成功可以在 “我的-我的订单”页面查看订单进度"
                )
                visibility = View.VISIBLE
            }
            binding.libOrderPayToOrderDetail.apply {
                setRepeatClickListener {
                    jumpOrderDetail()
                }
            }
        }
    }

    /**
     * 支付成功
     */
    private fun paySuccess() {
        if (true == isFromIntegral) {
            binding.tvNavTitle.text = String.format("%s", "兑换成功")
            binding.libOrderPayResultStatusImage.setImageResource(R.drawable.check_circle_filled)
            binding.libOrderPayResultStatusImage.imageTintList = ColorStateList.valueOf(Color.parseColor("#FF289551"))
            binding.libOrderPayResultStatusImage.apply {
                layoutParams = ConstraintLayout.LayoutParams(72.roundPx(), 72.roundPx()).apply {
                    startToStart = ConstraintLayout.LayoutParams.PARENT_ID
                    topToTop = ConstraintLayout.LayoutParams.PARENT_ID
                    endToEnd = ConstraintLayout.LayoutParams.PARENT_ID
                    setMargins(0, 40.roundPx(), 0, 0)
                }
            }
            binding.libOrderPayResultStatus.text = String.format("%s", "兑换成功")
            binding.libOrderPayToMarket.apply {
                text = String.format("%s", "返回积分商城")
                setRepeatClickListener {
                    EventBus.getDefault().post(FinishCashierEvent())
                    finish()
                }
            }
            binding.libOrderPayToOrderDetail.apply {
                text = String.format("%s", "查看订单")
                setRepeatClickListener {
                    jumpIntegralOrderDetail()
                }
            }
        } else {
            binding.tvNavTitle.text = String.format("%s", "支付结果")
            binding.libOrderPayResultStatusImage.setImageResource(R.drawable.lib_order_pay_result_ic_success)
            binding.libOrderPayResultStatusImage.imageTintList = null
            binding.libOrderPayResultStatusImage.apply {
                layoutParams = ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.WRAP_CONTENT, ConstraintLayout.LayoutParams.WRAP_CONTENT).apply {
                    startToStart = ConstraintLayout.LayoutParams.PARENT_ID
                    topToTop = ConstraintLayout.LayoutParams.PARENT_ID
                    endToEnd = ConstraintLayout.LayoutParams.PARENT_ID
                    setMargins(0, 40.roundPx(), 0, 0)
                }
            }
            binding.libOrderPayResultStatus.text = String.format("%s", "支付成功")

            binding.libOrderPayToMarket.apply {
                text = String.format("%s", "返回商城")
                setRepeatClickListener {
                    //支付成功后点击返回商城页面
                    ARouter.getInstance().build(Router.ActivityScope.MAIN_ACTIVITY).navigation()
//                    EventBus.getDefault().post(MainSwitchTabEvent(2))
                    EventBus.getDefault().post(ReturnStoreEvent())
                    EventBus.getDefault().post(FinishCashierEvent())
                    finish()
                }
            }
            binding.libOrderPayToOrderDetail.apply {
                text = String.format("%s", "查看订单")
                setRepeatClickListener {
                    jumpOrderDetail()
                }
            }
        }

        // 秒杀
        if (tradeModel == OrderEntity.TradeModel.SECKILL.name) {
            binding.libOrderActivityOrderPayResultActionView.visibility = View.GONE
            startTimer()
        } else {
            //判断订单是否为补差价订单，补差价订单补展示积分情况
            if (orderType == null || orderType != OrderType.PAY_DIFFERENCE.name) {
                binding.libOrderPayReslutDescContainer.visibility = View.VISIBLE

                if (true == isFromIntegral) {
                    binding.libOrderPayReslutDesc.text = String.format("%s", "兑换成功，可前往兑换记录查看~")
                } else {
                    if (!prePayIntegral.isNullOrEmpty()) {
                        val intDouble = (prePayIntegral ?: "0").toDouble()
                        val intFormat = NumericalCovertUtil.dealDecimalAndIntegerString2Double(abs(intDouble), 2)
                        binding.libOrderPayReslutDesc.apply {
                            text = String.format("确认收货7天后，将获得%s积分", intFormat)
                            visibility = View.VISIBLE
                        }
                    }
                }
            } else {
                binding.libOrderPayReslutDescContainer.visibility = View.GONE
            }
        }
        binding.libOrderPayToMarket.visibility = View.VISIBLE
        binding.libOrderPayToOrderDetail.setTextColor_(Color.parseColor("#046626"))
        binding.libOrderPayToOrderDetail.setStrokeColor(Color.parseColor("#046626"))
        EventBus.getDefault().post(PaySuccessEvent())
        isCheckResult = false
    }

    /**
     * 预定支付成功
     */
    private fun prepaySuccess() {
        binding.tvNavTitle.text = "预定成功"
        requestOfflineOrderDetail()
    }

    /**
     * 预定成功View处理
     */
    private fun dealPreSuccess(entity: OfflineOrderDetailResponse.OfflineOrderDetailEntity) {
        if (entity.goodsList.size > 0) {
            val title = entity.goodsList[0].name
            val imgUrl = entity.goodsList[0].imgUrl
            val count = entity.goodsList[0].num
            val price = String.format(
                Locale.CHINA,
                "%.2f",
                entity.goodsList[0].originalPrice
            )
            val orderCode = entity.orderCode
            val storeName = entity.storeInfoEntity?.showName ?: ""

            val contentLength = storeName.length
            val spannableBuilder =
                SpannableStringBuilder("您已在 ${storeName} 成功预订以下商品:").apply {
                    setSpan(
                        ForegroundColorSpan(Color.parseColor("#053C26")),
                        4,
                        4 + contentLength,
                        Spanned.SPAN_INCLUSIVE_EXCLUSIVE
                    )
                    setSpan(
                        AbsoluteSizeSpan(18, true),
                        4,
                        4 + contentLength,
                        Spanned.SPAN_INCLUSIVE_EXCLUSIVE
                    )
                }
            binding.libOrderActivityPredetermineResultStore.text = spannableBuilder
            binding.libOrderActivityPredetermineResultProductCover.apply {
                setBookWidth(96.px())
                setShowStyleTwo(3)
                setImageUrl(
                    url = imgUrl,
                    localDrawableRes = R.mipmap.lib_framework_pld_food_corner,
                    spuType = 3,
                    placeDrawableRes = R.mipmap.lib_framework_pld_food_corner,
                    errorDrawableRes = R.mipmap.lib_framework_pld_food_corner,
                    isChildrenHall = false
                )
            }
            binding.libOrderActivityPredetermineResultProductName.text = title
            binding.libOrderActivityPredetermineResultProductMoney.text = price
            binding.libOrderActivityPredetermineResultProductCount.text =
                String.format("x%s", count)

            binding.libOrderActivityPredetermineResultJumpBtn.setRepeatClickListener {
                ARouter.getInstance()
                    .build(Router.ActivityScope.offlineOrderDetailActivity)
                    .withString(CommonConstant.BundleKey.ORDERNO, orderCode)
                    .navigation()
                finish()
            }
        }
    }

    /**
     * 支付失败
     */
    private fun payFailed() {
        binding.tvNavTitle.text = "支付结果"
        binding.libOrderPayResultStatusImage.setImageResource(R.drawable.lib_order_pay_result_ic_fail)
        binding.libOrderPayResultStatus.text = "支付失败"
        binding.libOrderPayReslutDesc.apply {
            text = if (tradeModel == OrderEntity.TradeModel.SECKILL.name) {
                visibility = if (systemCancelDuration == 0L) {
                    View.GONE
                } else {
                    View.VISIBLE
                }
                val hour = systemCancelDuration / (1000 * 60 * 60)
                val minute = systemCancelDuration % (1000 * 60 * 60) / (1000 * 60)
                val timeStr = if (hour > 0) {
                    "${hour}小时${minute}分钟"
                } else {
                    "${minute}分钟"
                }
                String.format("%s", "请尽快完成付款，否则订单会在${timeStr}内取消")
            } else {
                String.format("%s", "请尽快完成付款，否则订单会在30分钟内取消")
            }
        }
        binding.libOrderPayToOrderAgain.visibility = View.VISIBLE
        isCheckResult = false
    }

    /**
     * 启动定时器倒计时
     */
    @SuppressLint("SetTextI18n")
    private fun startTimer() {
        countDownTimer?.let {
            it.cancel()
            countDownTimer = null
        }
        countDownTimer = object : CountDownTimer(5000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                binding.libOrderPayReslutDesc.apply {
                    setTextColor(Color.parseColor("#333333"))
                    text = "正在为您处理订单信息，请稍等 (${millisUntilFinished / 1000}s)"
                }
            }

            override fun onFinish() {
                binding.libOrderPayReslutDescContainer.visibility = View.GONE
                binding.libOrderActivityOrderPayResultActionView.visibility = View.VISIBLE
            }

        }
        countDownTimer?.start()
    }

    /**
     * 微信支付结果通知
     *
     * @param event
     */
    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any) {
        when (event) {
            is WXPayEvent -> {
                dealWXPayStatus(event)
            }

            is PayEvent -> {
                prePayType = event.type
                requestOrderPay()
            }

            is WXPayMiniEvent -> {
                unifyPayStatus(event.payResult)
            }

            is AlipayMiniEvent -> {
                unifyPayStatus(event.payResult)
            }
        }
    }

    private fun unifyPayStatus(payResult: AlipayMiniEvent.PayResultState) {
        isCheckResult = false
        currentOrderStatus = when (payResult) {
            AlipayMiniEvent.PayResultState.RESULT_SUCCESS -> { //支付成功
                track("成功")
                PAY_STATUS_TYPE_SUCCESS
            }

            AlipayMiniEvent.PayResultState.RESULT_CANCEL -> { //支付取消
                PAY_STATUS_TYPE_CANCEL
            }

            else -> { //请求失败
                track("失败")
                PAY_STATUS_TYPE_FAIL
            }
        }
        dealOrderStatusUI()
    }

    /**
     * 微信处理支付成功失败
     */
    private fun dealWXPayStatus(event: WXPayEvent) {
        when (event.type) {
            "1" -> {
                //支付成功
                track("成功")
                currentOrderStatus = PAY_STATUS_TYPE_SUCCESS
            }

            "2" -> {
                //支付取消
                currentOrderStatus = PAY_STATUS_TYPE_CANCEL
            }

            "3" -> {
                //请求失败
                track("失败")
                currentOrderStatus = PAY_STATUS_TYPE_FAIL
            }
        }
        dealOrderStatusUI()
    }

    /**
     * 支付宝处理支付成功失败
     */
    private fun dealAliPayStatus() {
        dealOrderStatusUI()
    }

    private fun payWait() {
        currentOrderStatus = PAY_STATUS_TYPE_WAIT
        dealOrderStatusUI()
    }

    private fun payFail() {
        currentOrderStatus = PAY_STATUS_TYPE_FAIL
        dealOrderStatusUI()
    }

    private fun jumpPay(payOrderCode: String, payMoney: String, payTime: Long, integral: String) {
        ARouter.getInstance().build(Router.ActivityScope.orderPayCashierAct)
            .withString(CommonConstant.BundleKey.PRE_PAY_CODE, payOrderCode)
            .withLong(CommonConstant.BundleKey.PRE_PAY_TIME, payTime)
            .withString(CommonConstant.BundleKey.PRE_PAY_MONEY, payMoney)
            .withString(CommonConstant.BundleKey.PRE_PAY_INTEGRAL, integral)
            .withString(CommonConstant.BundleKey.ORDER_TRADE_MODEL, tradeModel)
            .withString(CommonConstant.BundleKey.PRE_PAY_ORDER_TYPE, orderType)
            .withBoolean(CommonConstant.BundleKey.IS_INTEGRAL_EXCHANGE, isFromIntegral ?: false)
            .navigation()
        finish()
    }

    private fun getOrderPaySuccess(response: OrderPayNewResponseX) {
        if (response.data == null) {
            return
        }
        prePayData = response.data?.prePayData
        prePayType = response.data?.channelCode

        payWait()
        prePayData?.let { jumPaySDK(it) }
    }

    /**
     * 查询订单信息
     */
    private fun requestOfflineOrderDetail() {
        prePayCode?.let {
            orderViewModel.getStorePresalePayResult(it).observe(this) { response ->
                response?.response?.let { rp ->
                    binding.libOrderPayResultNormalContainer.visibility = View.GONE
                    binding.libOrderPayResultPreContainer.visibility = View.VISIBLE
                    getStoreInfo(rp.data)
                }
            }
        }
    }

    /**
     * 获取店铺信息
     */
    private fun getStoreInfo(entity: OfflineOrderDetailResponse.OfflineOrderDetailEntity) {
        mirrorViewModel.queryStationByCode(entity.stationCode).observe(this) { wrap ->
            entity.storeInfoEntity = wrap.response?.data
            dealPreSuccess(entity)
        }
    }

    private fun getOrderDetailSuccess(response: OrderDetailV2lResponseX) {
        if (response.data == null || response.data?.orderMainInfoDTO == null) {
            return
        }
        if (isAgainPay) {
            isAgainPay = false
            var tradeAmount = "0"
            var payRemainingTime: Long = 0
            if (response.data?.orderMainInfoDTO?.tradeAmount != null) {
                tradeAmount = response.data?.orderMainInfoDTO?.tradeAmount ?: ""
            }
            if (response.data?.orderMainInfoDTO?.payRemainingTime != null) {
                payRemainingTime = response.data?.orderMainInfoDTO?.payRemainingTime?.toLong() ?: 0
            }
            val predictIntegral = response.data?.orderMainInfoDTO?.predictIntegral ?: ""
            jumpPay(
                response.data?.orderMainInfoDTO?.orderCode ?: "",
                tradeAmount,
                payRemainingTime,
                predictIntegral
            )
            return
        }
        //订单状态1:待付款;2:待发货;3:已部分发货;4:待收货;5:交易成功;6:交易取消;7:退款中 ,
        when (response.data?.orderMainInfoDTO?.orderStatus) {
//            1 -> {
//                payWait()
//            }

            1, 6 -> {
                payFail()
            }

            else -> {
                currentOrderStatus = PAY_STATUS_TYPE_SUCCESS
                dealOrderStatusUI()
            }
        }
    }

    /**
     * 跳转订单详情
     */
    private fun jumpOrderDetail() {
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
        EventBus.getDefault().post(FinishCashierEvent())
        finish()
    }

    /**
     * 跳转积分订单详情
     */
    private fun jumpIntegralOrderDetail() {
        ARouter.getInstance()
            .build(Router.ActivityScope.integralOrderDetailActivity)
            .withString(CommonConstant.BundleKey.ORDERNO, prePayCode)
            .navigation()
        EventBus.getDefault().post(FinishCashierEvent())
        finish()
    }

}