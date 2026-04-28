package com.sisyphe.order.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.AddressViewModel
import com.gaea.viewModel.OrderViewModel

import com.sisyphe.framework.UserBehaviorUtil
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.dismissLoading
import com.sisyphe.framework.event.AddressSelectedEvent
import com.sisyphe.framework.event.AlipayMiniEvent
import com.sisyphe.framework.event.WXPayMiniEvent
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.showLoading
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.SisypheFragmentDialog
import com.sisyphe.gaea.entity.InvoiceEntity
import com.sisyphe.gaea.pojo.order.request.AddInvoiceBuyerInfoRequest
import com.sisyphe.gaea.pojo.order.request.CreateIntegralOrderRequest
import com.sisyphe.gaea.pojo.order.request.CreateIntegralOrderRequest.IntegralInfo
import com.sisyphe.gaea.pojo.order.request.CreateIntegralOrderRequest.OrderConsigneeInfo
import com.sisyphe.gaea.pojo.order.request.CreateIntegralOrderRequest.OrderInvoiceApplyDTO
import com.sisyphe.gaea.pojo.order.request.IntegralOrderCalculateResponse.IntegralOrderCalculateEntity
import com.sisyphe.gaea.pojo.order.request.OrderLimitRequest
import com.sisyphe.gaea.pojo.response.UserAddressListResponseX
import com.sisyphe.gaea.pojo.user.response.UserIntegralShoppingBagListResponse.ShoppingBagListInfo
import com.sisyphe.login.event.FinishOrderConfirmEvent
import com.sisyphe.mobile.databinding.ActivityIntegralOrderConfirmBinding
import com.sisyphe.mobile.tool.PhoneNumUtils
import com.sisyphe.order.dialog.OrderDialogHelper
import com.sisyphe.order.widget.dialog.OrderDialogFragmentHelper
import com.sisyphe.order.widget.pay.event.PayEvent
import com.sisyphe.order.widget.pay.event.WXPayEvent
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.automaticallyOmitDecimalPlaces
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.troy.Trojan
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

@Route(path = Router.ActivityScope.integralOrderConfirm, name = "积分订单确认页")
@AndroidEntryPoint
class IntegralOrderConfirmActivity : AppCompatActivity() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private lateinit var binding: ActivityIntegralOrderConfirmBinding

    private val addressViewModel: AddressViewModel by viewModels()

    private val orderViewModel: OrderViewModel by viewModels()

    private val createIntegralOrderRequest by lazy { CreateIntegralOrderRequest() }

    private var orderCode: String? = null

    /**
     * 支付渠道 1 微信 2 支付宝
     */
    private var payChannel = "1"

    /**
     * 交易金额，用于下单时判断是否提交发票信息
     */
    private var tradeAmount = 0.0

    /**
     * 支付的积分
     */
    private var payIntegral = 0.0

    @Autowired(name = CommonConstant.BundleKey.PARCELABLE_JSON)
    @JvmField
    var productList: ArrayList<ShoppingBagListInfo>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIntegralOrderConfirmBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()

        EventBus.getDefault().register(this)
        ARouter.getInstance().inject(this)

        binding.activityIntegralOrderConfirmNavBack.setOnClickListener { finish() }

        binding.activityIntegralOrderConfirmBottomBarPayButton.setRepeatClickListener {
            if (UserBehaviorUtil.getForbiddenBehavior(UserBehaviorUtil.BEHAVIOR_ORDER)) {
                UserBehaviorUtil.showCenterBlackToast("当前帐号已被禁止下单", this)
                return@setRepeatClickListener
            }

            wrapRequestData {
                confirmAddressDialog(addressBean = it) {
                    showLoading()
                    orderViewModel.createIntegralOrder(createIntegralOrderRequest).observe(this) { response ->
                        when (response) {
                            is RemoteWrapResponse.Error -> {
                                toast(response.errorResponse?.errorMessage)
                            }

                            is RemoteWrapResponse.Success -> {
                                response.response?.data.apply {
                                    if (null != this) {
                                        requestPay(this.orderCode)
                                    }
                                }
                            }
                        }

                        dismissLoading()
                    }
                }
            }
        }

        binding.activityIntegralOrderConfirmAddressModule.setOnAddressClick {
            if (null != it) {
                ARouter.getInstance().build(Router.ActivityScope.addressManagerAct)
                    .withBoolean(CommonConstant.BundleKey.SOURCE_FROM, true)
                    .withBoolean(CommonConstant.BundleKey.SIMPLE_SELECT, true)
                    .withString(CommonConstant.BundleKey.ADDRESSID, it.addressId)
                    .withBoolean(CommonConstant.BundleKey.IS_INTEGRAL_EXCHANGE, true)
                    .navigation(this, CommonConstant.BundleKey.ADDRESS_REQUEST_CODE)
            } else {
                ARouter
                    .getInstance()
                    .build(Router.ActivityScope.addressNewAct)
                    .withInt(CommonConstant.BundleKey.NEWAADDRESS, 0)
                    .withBoolean(CommonConstant.BundleKey.HAVE_ADDRESS, false)
                    .navigation(this, CommonConstant.BundleKey.ADDRESS_REQUEST_CODE)
            }
        }

        productList?.let {
            binding.activityIntegralOrderConfirmProductModule.insert(it)
        }

        /* 备注模块 */
        binding.activityIntegralOrderConfirmRemarkModule.setRepeatClickListener {
            val note = if (binding.activityIntegralOrderConfirmRemarkModuleDetail.text.toString() == "无备注") {
                ""
            } else {
                binding.activityIntegralOrderConfirmRemarkModuleDetail.text.toString()
            }
            OrderDialogFragmentHelper.showNoteDialog(this, note, supportFragmentManager) { result ->
                if (result.isNotEmpty()) {
                    binding.activityIntegralOrderConfirmRemarkModuleDetail.text = result
                    createIntegralOrderRequest.memo = result
                } else {
                    binding.activityIntegralOrderConfirmRemarkModuleDetail.text = ""
                    createIntegralOrderRequest.memo = null
                }
            }
        }

        binding.libOrderActivityConfirmPayWx.apply {
            isSelected = true
            setOnClickListener {
                isSelected = true
                binding.libOrderActivityConfirmPayZfb.isSelected = false
                payChannel = "1"
            }
        }

        binding.libOrderActivityConfirmPayZfb.apply {
            isSelected = false
            setOnClickListener {
                isSelected = true
                binding.libOrderActivityConfirmPayWx.isSelected = false
                payChannel = "2"
            }
        }

        productList.apply {
            if (true == this?.isNotEmpty()) {
                createIntegralOrderRequest.integralInfoList.clear()
                this.forEach {
                    val integralInfo = IntegralInfo(
//                        needValue = it.stateInfoDTO?.needValue,
                        number = it.number,
                        productCode = it.productCode,
                        productType = it.productType,
                        ruleId = it.stateInfoDTO?.ruleId,
                    )
//                    if (it.productImgList.isNotEmpty()) {
//                        integralInfo.productImg = it.productImgList[0]
//                    }
                    createIntegralOrderRequest.integralInfoList.add(integralInfo)
                }
            } else {
                toast("商品信息不能为空")
                finish()
            }
        }
    }

    /**
     * 支付订单
     */
    private fun requestPay(orderCode: String) {
        this.orderCode = orderCode

        commitInvoiceInfo(orderCode)

        navigateToPayResult(orderCode)
    }

    /**
     * 提交发票信息
     */
    private fun commitInvoiceInfo(orderCode: String) {
        createIntegralOrderRequest.invoiceEntity?.let {
            val request = AddInvoiceBuyerInfoRequest(
                buyerName = it.buyerName,
                buyerProperty = it.buyerProperty,
                buyerRecipientMail = it.buyerRecipientMail,
                buyerRecipientPhone = it.buyerRecipientPhone,
                buyerAccount = if (it.buyerProperty == "0") {
                    it.buyerAccount
                } else {
                    ""
                },
                buyerAddress = if (it.buyerProperty == "0") {
                    it.buyerAddress
                } else {
                    ""
                },
                buyerBank = if (it.buyerProperty == "0") {
                    it.buyerBank
                } else {
                    ""
                },
                buyerTaxpayerId = if (it.buyerProperty == "0") {
                    it.buyerTaxpayerId
                } else {
                    ""
                },
                buyerTel = if (it.buyerProperty == "0") {
                    it.buyerTel
                } else {
                    ""
                },
                orderCode = orderCode,
                appInvoiceTypeCode = it.appInvoiceTypeCode,
            )
            orderViewModel.addInvoiceBuyerInfo(request)
            orderViewModel.saveOrUpdateUserInvoiceInfo(request)
        }
    }

    /**
     * 跳转到订单支付结果页
     */
    private fun navigateToPayResult(orderCode: String) {
        ARouter.getInstance().build(Router.ActivityScope.emptyOrderPayCashierAct)
            .withString(CommonConstant.BundleKey.PRE_PAY_CODE, orderCode)
            .withLong(CommonConstant.BundleKey.PRE_PAY_TIME, System.currentTimeMillis())
            .withString(CommonConstant.BundleKey.PRE_PAY_MONEY, tradeAmount.toString())
            .withString(CommonConstant.BundleKey.PRE_PAY_TYPE, payChannel)
            .withString(CommonConstant.BundleKey.PRE_PAY_INTEGRAL, payIntegral.toString())
            .withBoolean(CommonConstant.BundleKey.IS_INTEGRAL_EXCHANGE, true)
            .navigation()
    }

    /**
     * 下单前地址确认弹窗
     */
    private fun confirmAddressDialog(addressBean: UserAddressListResponseX.DataBean, block: () -> Unit) {
        SisypheFragmentDialog(
            addressBean,
            R.layout.dialog_integral_order_confirm_address,
            isCanceledOnTouchOutside = false
        ) { item, view, dialog ->
            view.findViewById<TextView>(R.id.lib_user_dialog_integral_conversion_address_notify_content_addressee).text = item?.addressee
            view.findViewById<TextView>(R.id.lib_user_dialog_integral_conversion_address_notify_content_phone).text =
                String.format("%s\u0020%s****%s", PhoneNumUtils.switchAreaCode(item?.areaCode), item?.telephone?.substring(0, 3), item?.telephone?.substring(7, item.telephone.length))
            view.findViewById<TextView>(R.id.lib_user_dialog_integral_conversion_address_notify_content_address).text = String.format("%s%s%s", item?.provinceName, item?.cityName, item?.areaName)
            view.findViewById<TextView>(R.id.lib_user_dialog_integral_conversion_address_notify_content_address_detail).text = String.format("%s", item?.address)

            //按钮点击事件处理
            view.findViewById<TextView>(R.id.lib_user_dialog_integral_conversion_notify_btn_update).setRepeatClickListener {
                dialog.dismiss()
            }
            view.findViewById<TextView>(R.id.lib_user_dialog_integral_conversion_notify_btn_commit).setRepeatClickListener {
                block()
                dialog.dismiss()
            }
        }.apply {
            open(supportFragmentManager)
        }
    }

    /**
     * 拼装下单数据
     */
    private fun wrapRequestData(block: (addressBean: UserAddressListResponseX.DataBean) -> Unit) {
        val addressBean = binding.activityIntegralOrderConfirmAddressModule.getAddressBean()
        if (null != addressBean) {
            createIntegralOrderRequest.orderConsigneeInfo = OrderConsigneeInfo(
                addressDetail = addressBean.address,
                cityCode = addressBean.cityId,
                cityName = addressBean.cityName,
                consignee = addressBean.addressee,
                consigneePhone = addressBean.telephone,
                consigneePhoneAreaCode = addressBean.areaCode,
                districtCode = addressBean.areaId,
                districtName = addressBean.areaName,
                lat = addressBean.lat.toString(),
                lng = addressBean.lng.toString(),
                provinceCode = addressBean.provinceId,
                provinceName = addressBean.provinceName,
            )
        } else {
            toast("请选择收货地址")
            return
        }

        if (tradeAmount > 0.0) {
            /* 当交易金额大于0时才去检测是否有发票的信息 */
            createIntegralOrderRequest.invoiceEntity?.apply {
                createIntegralOrderRequest.orderInvoiceApplyDTO = OrderInvoiceApplyDTO(
                    dutyParagraph = this.buyerTaxpayerId,
                    invoiceContent = "商品明细",
                    invoiceTitleName = this.buyerName,
                    invoiceTitleType = if ("1" == this.buyerProperty) "PERSONAL" else "ENTERPRISE",
                    userEmail = this.buyerRecipientMail,
                )
            }
        }

        block(addressBean!!)
    }

    /**
     * 获取收货地址
     */
    private fun requestAddressList() {
        showLoading()
        addressViewModel.userAddress().observe(this) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {
                    toast(response.errorResponse?.errorMessage)
                }

                is RemoteWrapResponse.Success -> {
                    response.response?.data.apply {
                        if (null != this) {
                            binding.activityIntegralOrderConfirmAddressModule.insert(addressBean = this)

                            calculatePrice(this)
                            requestOrderLimit(provinceId = this.provinceId, cityId = this.cityId, districtId = this.areaId)
                        } else {
                            calculatePrice()
                        }
                    }
                }
            }

            dismissLoading()
        }
    }

    /**
     * 根据地区获取是否限制发货
     */
    private fun requestOrderLimit(provinceId: Int, cityId: Int, districtId: Int) {
        orderViewModel.getOrderLimit(OrderLimitRequest(provinceCode = provinceId, cityCode = cityId, districtCode = districtId)).observe(this) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {
                    hideTips()
                }

                is RemoteWrapResponse.Success -> {
                    response.response?.data?.content.let {
                        if (true == it?.isNotEmpty()) {
                            showTips(it)
                        } else {
                            hideTips()
                        }
                    }
                }
            }
        }
    }

    /**
     * 下单计价
     */
    private fun calculatePrice(addressBean: UserAddressListResponseX.DataBean? = null) {
        showLoading()
        val orderConsigneeInfo = if (null != addressBean) {
            OrderConsigneeInfo(
                addressDetail = addressBean.address,
                cityCode = addressBean.cityId,
                cityName = addressBean.cityName,
                consignee = addressBean.addressee,
                consigneePhone = addressBean.telephone,
                consigneePhoneAreaCode = addressBean.areaCode,
                districtCode = addressBean.areaId,
                districtName = addressBean.areaName,
                lat = addressBean.lat.toString(),
                lng = addressBean.lng.toString(),
                provinceCode = addressBean.provinceId,
                provinceName = addressBean.provinceName,
            )
        } else {
            null
        }

        orderViewModel.integralOrderPriceCalculation(
            CreateIntegralOrderRequest(orderConsigneeInfo = orderConsigneeInfo, integralInfoList = createIntegralOrderRequest.integralInfoList)
        ).observe(this) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {
                    toast(response.errorResponse?.errorMessage)
                    if (400710 == response.errorResponse?.errorType || 400720 == response.errorResponse?.errorType) {
                        finish()
                    }
                }

                is RemoteWrapResponse.Success -> {
                    response.response?.data.let {
                        if (null != it) {
                            renderData(it)
                        }
                    }
                }
            }

            dismissLoading()
        }
    }

    /**
     * 渲染页面数据
     */
    private fun renderData(integralOrderCalculateEntity: IntegralOrderCalculateEntity) {
        /* 总金额为0时不显示支付渠道和发票模块 */
        this.tradeAmount = integralOrderCalculateEntity.tradeAmount
        this.payIntegral = integralOrderCalculateEntity.consumeIntegralAmount

        binding.libOrderActivityConfirmPayType.visibility = if (integralOrderCalculateEntity.tradeAmount > 0.0) View.VISIBLE else View.GONE
        binding.activityIntegralOrderConfirmInvoiceModule.apply {
            visibility = if (integralOrderCalculateEntity.tradeAmount > 0.0) View.VISIBLE else View.GONE
            setRepeatClickListener {
                OrderDialogHelper.showSelectInvoice(
                    fragmentManager = supportFragmentManager,
                    isModify = false,
                    isCommit = false,
                    invoiceEntity = createIntegralOrderRequest.invoiceEntity,
                    windowHeight = binding.root.measuredHeight
                ) {
                    createIntegralOrderRequest.invoiceEntity = it?.let { it["entity"]?.let { it1 -> it1 as InvoiceEntity } }
                    if (null == createIntegralOrderRequest.invoiceEntity) {
                        binding.activityIntegralOrderConfirmInvoiceModuleDetail.text = "不需要"
                    } else {
                        binding.activityIntegralOrderConfirmInvoiceModuleDetail.text = createIntegralOrderRequest.invoiceEntity?.buyerName
                    }
                }
            }
        }

        binding.activityIntegralOrderConfirmIntegralModuleDetail.text = String.format("%s积分", integralOrderCalculateEntity.consumeIntegralAmount.automaticallyOmitDecimalPlaces())
        binding.activityIntegralOrderConfirmExpressPriceModuleDetail.text = String.format("%.2f", integralOrderCalculateEntity.freightAmount)
        binding.activityIntegralOrderConfirmTotalPriceModuleDetail.text = String.format("%.2f", integralOrderCalculateEntity.tradeAmount)

        var totalNumber = 0
        integralOrderCalculateEntity.integralProductInfos.map { totalNumber += it.number }
        binding.activityIntegralOrderConfirmBottomBarCount.text = String.format("共%d件", totalNumber)
        binding.libOrderActivityConfirmOrderPriceDiscountLabel.text = String.format("%s积分", integralOrderCalculateEntity.consumeIntegralAmount.automaticallyOmitDecimalPlaces())
        if (integralOrderCalculateEntity.tradeAmount == 0.0) {
            binding.activityIntegralOrderConfirmExpressPriceTotal.visibility = View.GONE
        } else {
            binding.activityIntegralOrderConfirmExpressPriceTotal.visibility = View.VISIBLE
        }
        binding.libOrderActivityConfirmOrderPriceDiscountPrice.text = String.format("%.2f", integralOrderCalculateEntity.tradeAmount)
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        requestAddressList()
    }

    override fun onStart() {
        super.onStart()
        startPlayMarquee()
    }

    private fun startPlayMarquee() {
        lifecycleScope.launch(Dispatchers.IO) {
            delay(1500)
            withContext(Dispatchers.Main) {
                binding.libOrderActivityConfirmOrderTips.requestFocus()
                binding.libOrderActivityConfirmOrderTipsContent.requestFocus()
            }
        }
    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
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
                orderCode?.let {
                    ARouter.getInstance()
                        .build(Router.ActivityScope.integralOrderResultActivity)
                        .withString(CommonConstant.BundleKey.ORDERNO, it)
                        .navigation()

                    finish()
                }
            }

            is PayEvent -> {
                orderCode?.let {
                    ARouter.getInstance()
                        .build(Router.ActivityScope.integralOrderResultActivity)
                        .withString(CommonConstant.BundleKey.ORDERNO, it)
                        .navigation()

                    finish()
                }
            }

            is WXPayMiniEvent -> {
                orderCode?.let {
                    ARouter.getInstance()
                        .build(Router.ActivityScope.integralOrderResultActivity)
                        .withString(CommonConstant.BundleKey.ORDERNO, it)
                        .navigation()

                    finish()
                }
            }

            is AlipayMiniEvent -> {
                orderCode?.let {
                    ARouter.getInstance()
                        .build(Router.ActivityScope.integralOrderResultActivity)
                        .withString(CommonConstant.BundleKey.ORDERNO, it)
                        .navigation()

                    finish()
                }
            }

            is FinishOrderConfirmEvent -> {
                finish()
            }

            is AddressSelectedEvent -> {
                event.addressBean.apply {
                    if (null != this) {
                        binding.activityIntegralOrderConfirmAddressModule.insert(addressBean = this)
                        calculatePrice(this)
                        requestOrderLimit(provinceId = this.provinceId, cityId = this.cityId, districtId = this.areaId)
                    }
                }
            }
        }
    }

    private fun showTips(content: String) {
        binding.libOrderActivityConfirmOrderTipsContent.text = content
        if (content.isNotEmpty()) {
            startPlayMarquee()
            binding.libOrderActivityConfirmOrderTips.visibility = View.VISIBLE
            binding.activityIntegralOrderConfirmContainerSpace.visibility = View.GONE
        } else {
            binding.libOrderActivityConfirmOrderTips.visibility = View.GONE
            binding.activityIntegralOrderConfirmContainerSpace.visibility = View.VISIBLE
        }
    }

    private fun hideTips() {
        binding.libOrderActivityConfirmOrderTips.visibility = View.GONE

        binding.libOrderActivityConfirmOrderTips.clearFocus()
        binding.libOrderActivityConfirmOrderTipsContent.clearFocus()
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (resultCode) {
            CommonConstant.BundleKey.ADDRESS_REQUEST_CODE -> {
                val userAddressBean = data?.getParcelableExtra(CommonConstant.BundleKey.ADDRESSMODEL) as UserAddressListResponseX.DataBean?
                userAddressBean.apply {
                    if (null != this) {
                        binding.activityIntegralOrderConfirmAddressModule.insert(addressBean = this)
                        calculatePrice(this)
                        requestOrderLimit(provinceId = this.provinceId, cityId = this.cityId, districtId = this.areaId)
                    }
                }
            }

            CommonConstant.BundleKey.ADDRESS_BACK_EMPTY -> {
            }

            CommonConstant.BundleKey.ADDRESS_BACK_NORMAL -> {
                val userAddressBean = data?.getParcelableExtra(CommonConstant.BundleKey.ADDRESSMODEL) as UserAddressListResponseX.DataBean?
                userAddressBean.apply {
                    if (null != this) {
                        binding.activityIntegralOrderConfirmAddressModule.insert(addressBean = this)
                        calculatePrice(this)
                        requestOrderLimit(provinceId = this.provinceId, cityId = this.cityId, districtId = this.areaId)
                    }
                }
            }
        }
    }
}