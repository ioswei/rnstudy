package com.sisyphe.order.activity.shopping

import android.content.Intent
import android.graphics.Color
import android.graphics.Rect
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ItemDecoration
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.ErrorResponse
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.AddressViewModel
import com.gaea.viewModel.OrderViewModel
import com.gaea.viewModel.ReportViewModel
import com.sisyphe.framework.BitmapUtil
import com.sisyphe.framework.UserBehaviorUtil
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.dialog.IDiscountDetailDialog
import com.sisyphe.framework.dismissLoading
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.showLoading
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.view.showNormalDialog
import com.sisyphe.framework.widget.CenterAlignImageSpan
import com.sisyphe.gaea.entity.ActivityGiftGoodsEntity
import com.sisyphe.gaea.entity.GiftType
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.gaea.entity.InvoiceEntity
import com.sisyphe.gaea.entity.OptimalPriceCalculatorResponse
import com.sisyphe.gaea.entity.shoppingcart.GroupEntity
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.gaea.pojo.order.request.AddInvoiceBuyerInfoRequest
import com.sisyphe.gaea.pojo.order.request.OrderLimitRequest
import com.sisyphe.gaea.pojo.request.CommitOrderExchangeRequest
import com.sisyphe.gaea.pojo.request.CommitOrderRequest
import com.sisyphe.gaea.pojo.request.ConfirmOrderMoneyRequest
import com.sisyphe.gaea.pojo.request.TopActivityReportRequest
import com.sisyphe.gaea.pojo.response.CommitOrderResponseX
import com.sisyphe.gaea.pojo.response.ConfirmOrderMoneyResponseX
import com.sisyphe.gaea.pojo.response.UserAddressListResponseX
import com.sisyphe.login.event.FinishOrderConfirmEvent
import com.sisyphe.login.event.LoginResultEvent
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibOrderActivityConfirmOrderNewBinding
import com.sisyphe.mobile.tool.PhoneNumUtils
import com.sisyphe.order.activity.shopping.adapter.ConfirmOrderActivityAdapter
import com.sisyphe.order.activity.shopping.adapter.ConfirmOrderDiscountBuyAdapter
import com.sisyphe.order.activity.shopping.adapter.ConfirmOrderProductAdapter
import com.sisyphe.order.activity.shopping.dialog.ConfirmOrderProductPreviewDialog
import com.sisyphe.order.dialog.OrderDialogHelper
import com.sisyphe.order.dialog.ShoppingCart2StockDialog
import com.sisyphe.order.event.PayResultEvent
import com.sisyphe.order.widget.dialog.OrderDialogFragmentHelper
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.automaticallyOmitDecimalPlaces
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.util.Locale
import javax.inject.Inject

@Route(path = Router.ActivityScope.confirmOrderNewAct, name = "确认订单")
@AndroidEntryPoint
class ConfirmOrderActivity : AppCompatActivity() {

    private lateinit var binding: LibOrderActivityConfirmOrderNewBinding

    private var invoiceBean: CommitOrderRequest.OrderInvoice? = null

    private var addressBean: UserAddressListResponseX.DataBean? = null

    private var isCalculationMoney = false

    private var productsCount: Int = 0

    private var giftsCount: Int = 0

    private var discountAmountD: Double = 0.0

    private var freightDiscountAmount: Double = 0.0

    /**
     * 普通商品+换购商品
     */
    private val dataNormals: ArrayList<ProductBean> = arrayListOf()

    private var orderInfo: ConfirmOrderMoneyResponseX.DataBean? = null

    /**
     * 普通商品
     */
    private val productAdapter by lazy {
        ConfirmOrderProductAdapter { binding.libOrderProductMoreCount.performClick() }
    }

    /**
     * 赠品
     */
    @Inject
    lateinit var goodsAdapter: ConfirmOrderActivityAdapter

    /**
     * 换购
     */
    @Inject
    lateinit var confirmOrderDiscountBuyAdapter: ConfirmOrderDiscountBuyAdapter

    private val addressViewModel: AddressViewModel by viewModels()

    private val reportViewModel: ReportViewModel by viewModels()

    private val orderViewModel: OrderViewModel by viewModels()

    @Inject
    lateinit var discountDetailDialog: IDiscountDetailDialog

    @Autowired(name = CommonConstant.BundleKey.PARCELABLE_JSON)
    @JvmField
    var productList: ArrayList<ProductBean> = arrayListOf()

    /**
     * 少儿馆创建订单信息
     */
    @Autowired(name = CommonConstant.BundleKey.CHILD_CREATE_ORDER_INFO)
    @JvmField
    var childCreateOrderInfo: OptimalPriceCalculatorResponse.DataEntity? = null

    /**
     * 少儿馆阅读计划code
     */
    @Autowired(name = CommonConstant.BundleKey.CHILD_READING_PLAN_CODE)
    @JvmField
    var childReadingPlanCode: String? = null

    @Autowired(name = CommonConstant.BundleKey.ADDRESS_ID)
    @JvmField
    var addressId: String? = null

    @Autowired(name = CommonConstant.BundleKey.PRESALE_ID)
    @JvmField
    var presaleId: String? = null

    @Autowired(name = CommonConstant.BundleKey.GOODS_ACTIVITY)
    @JvmField
    var goodsActivityEntity: GoodsActivityEntity? = null

    /**
     * 0-商品详情 1-购物车 2-少儿馆 3-去兑换 4-新人专区
     */
    @Autowired(name = CommonConstant.BundleKey.CONFIRM_FROM)
    @JvmField
    var confirmFrom = 0

    /**
     * 发票信息
     */
    private var invoiceEntity: InvoiceEntity? = null

    /**
     * 选中优惠券列表
     */
    private var selCouponList = mutableListOf<GoodsActivityEntity>()

    /**
     * 优惠券列表
     */
    private var couponList = mutableListOf<GoodsActivityEntity>()

    /**
     * 新已选择的换购商品
     */
    private var replacementGoodsEntities: MutableList<ConfirmOrderMoneyResponseX.ReplacementGoodsEntity>? =
        null

    private var isFirstRequestData = true

    private var statisticsSkuNames = mutableListOf<String?>()

    private var statisticsSkuCodes = mutableListOf<String?>()

    //兼容新版购物车
    private val hashMap = HashMap<String, String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibOrderActivityConfirmOrderNewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        statusBarLightMode()
        setStatusBarColor(android.R.color.white)

        EventBus.getDefault().register(this)
        ARouter.getInstance().inject(this)

        goodsActivityEntity?.let {
            selCouponList.add(it)
        }

        productList.map {
            if (false == it.singleReachGiftProductInfo?.activityCode?.isNotEmpty()) {
                it.singleReachGiftProductInfo = null
            }
        }

        if (confirmFrom == 2 && productList.isEmpty()) {
            val skuCodes = arrayListOf<String>()
            childCreateOrderInfo?.productInfos?.forEach {
                skuCodes.add(it.skuCode)
            }
            getMainGoodsList(skuCodes, 0)
        } else {
            if (productList.isNotEmpty()) {
                val skuCodes = arrayListOf<String>()
                val productBean = productList[0]
                //满赠数据
                if (productBean.singleReachGiftProductInfo != null) {
                    productBean.singleReachGiftProductInfo?.giftProductList?.let {
                        it.forEach { activityGiftGoodsEntity ->
                            skuCodes.add(activityGiftGoodsEntity.skuCode)
                            hashMap[activityGiftGoodsEntity.skuCode] = "满赠"
                        }
                    }
                }

//                //活动数据
//                val activityList = productBean.giftsSkuCodes
//                if (activityList != null && activityList.size > 0) {
//                    activityList.forEach {
//                        skuCodes.add(it)
//                        hashMap[it] = "活动"
//                    }
//                }

                if (productBean.goodsTypeEnum == "COMBO") {
                    val comboDetails = productBean.comboDetail
                    comboDetails.forEach {
                        skuCodes.add(it.skuCode)
                        hashMap[it.skuCode] = "组合商品"
                    }
                }
                if (skuCodes.size > 0) {
                    getMainGoodsList(skuCodes, 1)
                } else {
                    initView()
                }

            } else {
                initView()
            }

        }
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

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (resultCode) {
            CommonConstant.BundleKey.ADDRESS_REQUEST_CODE -> {
                val userAddressBean =
                    data?.getParcelableExtra(CommonConstant.BundleKey.ADDRESSMODEL) as UserAddressListResponseX.DataBean?
                addressBean = userAddressBean
            }

            CommonConstant.BundleKey.ADDRESS_BACK_EMPTY -> {
                addressBean = null
            }

            CommonConstant.BundleKey.ADDRESS_BACK_NORMAL -> {
                val userAddressBean =
                    data?.getParcelableExtra(CommonConstant.BundleKey.ADDRESSMODEL) as UserAddressListResponseX.DataBean?
                addressBean = userAddressBean
            }
        }

        showAddress(addressBean)

        //修改地址重新计算价格
        calculatePrice()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        when (event) {
            is LoginResultEvent -> {
                //是否登录成功，登录成功者取用户信息保存，并通知更新用户信息
                val resultCode = event.resultCode
                if (resultCode == 0) {
                    getAddress()
                }
            }

            is FinishOrderConfirmEvent -> {
                finish()
            }
        }
    }

    private fun initView() {
        if (confirmFrom != 2) {
            getAddress()
        }
        initTitle()

        binding.libOrderActivityConfirmPayWx.apply {
            isSelected = true
            setOnClickListener {
                isSelected = true
                binding.libOrderActivityConfirmPayZfb.isSelected = false
            }
        }

        binding.libOrderActivityConfirmPayZfb.apply {
            isSelected = false
            setOnClickListener {
                isSelected = true
                binding.libOrderActivityConfirmPayWx.isSelected = false
            }
        }

        confirmOrderDiscountBuyAdapter.setClickBlock { clickType, entity, entities ->
            when (clickType) {
                ConfirmOrderDiscountBuyAdapter.ClickType.CLICK_ROOT -> {
                    ConfirmOrderProductPreviewDialog(
                        skuCode = entity?.skuCode,
                        spuCode = entity?.spuCode
                    ).open(supportFragmentManager)
                }

                ConfirmOrderDiscountBuyAdapter.ClickType.CLICK_ADD,
                ConfirmOrderDiscountBuyAdapter.ClickType.CLICK_REDUCE -> {
                    replacementGoodsEntities = entities
                    /* 调用计价 */
                    calculatePrice()
                }
            }
        }

        binding.libOrderActivityConfirmOrderDiscountBuyGoods.apply {
            layoutManager =
                LinearLayoutManager(this@ConfirmOrderActivity, RecyclerView.HORIZONTAL, false)
            adapter = confirmOrderDiscountBuyAdapter
            if (itemDecorationCount == 0) {
                addItemDecoration(object : ItemDecoration() {
                    override fun getItemOffsets(
                        outRect: Rect,
                        view: View,
                        parent: RecyclerView,
                        state: RecyclerView.State
                    ) {
                        super.getItemOffsets(outRect, view, parent, state)
                        outRect.left = if (parent.indexOfChild(view) == 0) {
                            16f.roundPx()
                        } else {
                            8f.roundPx()
                        }
                    }
                })
            }
        }

        binding.libOrderAddAddress.setOnClickListener {
            ARouter.getInstance().build(Router.ActivityScope.addressNewAct)
                .withInt(CommonConstant.BundleKey.NEWAADDRESS, 0)
                .withBoolean(CommonConstant.BundleKey.HAVE_ADDRESS, false)
                .navigation(this, CommonConstant.BundleKey.ADDRESS_REQUEST_CODE)
        }

        binding.libOrderAddress.setOnClickListener {
            if (binding.libOrderContact.visibility == View.GONE) {
                ARouter.getInstance().build(Router.ActivityScope.addressNewAct)
                    .withInt(CommonConstant.BundleKey.NEWAADDRESS, 0)
                    .withBoolean(CommonConstant.BundleKey.HAVE_ADDRESS, false)
                    .navigation(this, CommonConstant.BundleKey.ADDRESS_REQUEST_CODE)
            } else {
                var tagVar: String? = null
                if (binding.libOrderAddress.tag != null) {
                    tagVar = binding.libOrderAddress.tag.toString()
                }

                ARouter.getInstance().build(Router.ActivityScope.addressManagerAct)
                    .withBoolean(CommonConstant.BundleKey.SOURCE_FROM, true)
                    .withBoolean(CommonConstant.BundleKey.SIMPLE_SELECT, true)
                    .withString(CommonConstant.BundleKey.ADDRESSID, tagVar)
                    .navigation(this, CommonConstant.BundleKey.ADDRESS_REQUEST_CODE)
            }
        }

        binding.libOrderInvoiceBar.setOnClickListener {
            OrderDialogHelper.showSelectInvoice(
                fragmentManager = supportFragmentManager,
                isModify = false,
                isCommit = false,
                invoiceEntity = invoiceEntity,
                windowHeight = binding.root.measuredHeight
            ) {
                invoiceEntity = it?.let { it["entity"]?.let { it1 -> it1 as InvoiceEntity } }
                if (invoiceEntity == null) {
                    binding.libOrderInvoiceIsNeed.text = "不需要"
                } else {
                    binding.libOrderInvoiceIsNeed.text = invoiceEntity?.buyerName
                    if ("1" == invoiceEntity?.buyerProperty) {
                        String.format("%s", "个人或非盈利机构")
                    } else {
                        String.format("%s", "企业")
                    }
                }
            }
        }

        binding.libOrderNoteBar.setRepeatClickListener {
            val note = if (binding.libOrderNoteIsNeed.text.toString() == "无备注") {
                ""
            } else {
                binding.libOrderNoteIsNeed.text.toString()
            }
            OrderDialogFragmentHelper.showNoteDialog(
                this@ConfirmOrderActivity,
                note,
                supportFragmentManager
            ) { result ->
                val text = result as String
                if (text.isNotEmpty()) {
                    binding.libOrderNoteIsNeed.setTextColor(Color.parseColor("#000000"))
                    binding.libOrderNoteIsNeed.text = text
                } else {
                    binding.libOrderNoteIsNeed.setTextColor(Color.parseColor("#CCCCCC"))
                    binding.libOrderNoteIsNeed.text = String.format("%s", "无备注")
                }
            }
        }

        /**
         * 付款-按钮点击事件
         */
        binding.libOrderCommitBtn.setRepeatClickListener {
            /* 表单校验 */
            if (UserBehaviorUtil.getForbiddenBehavior(UserBehaviorUtil.BEHAVIOR_ORDER)) {
                UserBehaviorUtil.showCenterBlackToast("当前帐号已被禁止下单", this)
                return@setRepeatClickListener
            }

            if (addressBean == null) {
                toast("请完善收货地址")
                return@setRepeatClickListener
            }

            if (productList.isEmpty() || !isCalculationMoney) {
                toast("商品数据不完整，无法创建订单")
                return@setRepeatClickListener
            }

            binding.libOrderCommitBtn.isEnabled = false

            showLoading()

            /* 开始创建订单 */
            if (confirmFrom == 3) {
                /* 去兑换 */
                val request = dealOrderMoneyCommitRequest(addressBean, CommitOrderExchangeRequest())
                orderViewModel.exchangeCreateOrder(request).observe(this) { commitOrderOk(it) }
            } else {
                val request = dealOrderMoneyCommitRequest(addressBean, CommitOrderRequest())
                request.orderInvoiceApplyDTO = invoiceBean
                request.predictIntegral = orderInfo?.integral ?: 0.0
                request.memo = if (binding.libOrderNoteIsNeed.text.toString() == "无备注") {
                    ""
                } else {
                    binding.libOrderNoteIsNeed.text.toString()
                }
                when (confirmFrom) {
                    0 -> {
                        /* 商品详情 */
//                        request.advanceId = presaleId
                        orderViewModel.doCommitOrderV2(request).observe(this) { commitOrderOk(it) }
                    }

                    1 -> {
                        /* 购物车 */
                        orderViewModel.doCartCommitOrderV2(request)
                            .observe(this) { commitOrderOk(it) }
                    }

                    2 -> {
                        /* 少儿馆 */
                        orderViewModel.doChildCommitOrderV2(request)
                            .observe(this) { commitOrderOk(it) }
                    }

                    4 -> {
                        /* 新人专区 */
                        orderViewModel.newUserZoneBuyNowCreateOrder(request)
                            .observe(this) { commitOrderOk(it) }
                    }

                    else -> {}
                }
            }

            trackStr()
        }

        showProductView()
    }

    /**
     * 确认订单埋点
     */
    private fun trackStr() {
        orderInfo?.let { order ->
            trackLambda("OrderConfirmPagePlaceOrderButtonClick") {
                buildJsonObject {
                    put(
                        "GoodsSkuCode", buildJsonArray {
                            statisticsSkuCodes.toTypedArray().forEach {
                                add(JsonPrimitive(it))
                            }
                        }
                    )
                    put("GoodsSkuName", buildJsonArray {
                        statisticsSkuNames.toTypedArray().forEach {
                            add(JsonPrimitive(it))
                        }
                    })
                    put("GoodsSkuQty", productsCount) // 商品SKU数
                    put("GoodsTotalAmt", order.totalAmount) // 商品总价
                    put("GoodsDiscountedAmt", order.productDiscountAmount) // 商品优惠金额
                    put(
                        "GoodsToPayAmt",
                        order.totalAmount - order.totalDiscountAmount + order.freightDiscountAmount
                    ) // 商品应付金额
                    put("FreightTotalAmt", order.freightAmount) // 运费原价
                    put("FreightDiscountedAmt", order.freightDiscountAmount) // 运费优惠金额
                    put("FreightToPayAmt", order.tradeFreightAmount) // 运费应付金额
                    put("TotalToPayAmt", order.tradeAmount) // 总应付金额
                    put(
                        "PayMethod", if (binding.libOrderActivityConfirmPayWx.isSelected) {
                            "微信支付"
                        } else {
                            "支付宝支付"
                        }
                    )
                }
            }
        }
    }

    /**
     * 提交订单成功
     */
    private fun commitOrderOk(wrapResponse: RemoteWrapResponse<CommitOrderResponseX>) {
        binding.libOrderCommitBtn.isEnabled = true
        wrapResponse.response?.let { response ->
            if ("200004" == response.code) {
                toast(response.message)
                dismissLoading()
            } else {
                if (response.data?.quantityOutOfLimitList.isNullOrEmpty()) {
                    if (invoiceEntity != null) {
                        commitInvoiceInfo(response)
                    } else {
                        getCommitOrderSuccess(response)
                    }
                } else {
                    /* 超限购 */
                    commitStockVerification(response.data?.quantityOutOfLimitList)
                    dismissLoading()
                }
            }
        } ?: wrapResponse.errorResponse?.let { response ->
            dismissLoading()
            toast(response.errorMessage)
            if (response.errorType == 60004) {
                finish()
            }
        }
    }

    /**
     * 提交校验商品库存提示
     *
     * @param quantityOutOfLimitList 购买数量超限商品列表
     */
    private fun commitStockVerification(
        quantityOutOfLimitList: MutableList<ProductBean>?
    ) {
        //用于弹窗，可以参考ProtocolDialogFragment
        val dialog = ShoppingCart2StockDialog.instance()
        dialog.updateData(mutableListOf(), quantityOutOfLimitList)
        dialog.show(supportFragmentManager, object : ShoppingCart2StockDialog.OnDialogListener {
            override fun onSure() {
            }
        })
    }

    /**
     * 提交发票信息
     */
    private fun commitInvoiceInfo(commitOrderResponseX: CommitOrderResponseX) {
        val request = AddInvoiceBuyerInfoRequest(
            buyerName = invoiceEntity?.buyerName,
            buyerProperty = invoiceEntity?.buyerProperty ?: "0",
            buyerRecipientMail = invoiceEntity?.buyerRecipientMail,
            buyerRecipientPhone = invoiceEntity?.buyerRecipientPhone,
            buyerAccount = if (invoiceEntity?.buyerProperty == "0") {
                invoiceEntity?.buyerAccount
            } else {
                ""
            },
            buyerAddress = if (invoiceEntity?.buyerProperty == "0") {
                invoiceEntity?.buyerAddress
            } else {
                ""
            },
            buyerBank = if (invoiceEntity?.buyerProperty == "0") {
                invoiceEntity?.buyerBank
            } else {
                ""
            },
            buyerTaxpayerId = if (invoiceEntity?.buyerProperty == "0") {
                invoiceEntity?.buyerTaxpayerId
            } else {
                ""
            },
            buyerTel = if (invoiceEntity?.buyerProperty == "0") {
                invoiceEntity?.buyerTel
            } else {
                ""
            },
            orderCode = commitOrderResponseX.data?.orderResult?.orderCode,
            appInvoiceTypeCode = invoiceEntity?.appInvoiceTypeCode,
        )

        orderViewModel.addInvoiceBuyerInfo(request).observeForever {
            commitOrderInvoiceOk = true
        }
        orderViewModel.saveOrUpdateUserInvoiceInfo(request).observeForever {
            commitUserInvoiceOk = true
        }

        getCommitOrderSuccess(commitOrderResponseX)
    }

    private var commitOrderInvoiceOk = false
    private var commitUserInvoiceOk = false

    private fun showTips(content: String) {
        binding.libOrderActivityConfirmOrderTipsContent.text = content
        if (content.isNotEmpty()) {
            startPlayMarquee()
            binding.libOrderActivityConfirmOrderTips.visibility = View.VISIBLE
        } else {
            binding.libOrderActivityConfirmOrderTips.visibility = View.GONE
        }
    }

    private fun hideTips() {
        binding.libOrderActivityConfirmOrderTips.visibility = View.GONE

        binding.libOrderActivityConfirmOrderTips.clearFocus()
        binding.libOrderActivityConfirmOrderTipsContent.clearFocus()
    }

    /**
     * 获取收货地址
     */
    private fun getAddress() {
        if (addressId.isNullOrEmpty()) {
            addressViewModel.userAddress().observe(this) {
                val response = it.response
                if (null != response) {
                    addressBean = response.data
                    showAddress(addressBean)
                    calculatePrice()
                } else {
                    dismissLoading()
                    toast(it.errorResponse?.errorMessage ?: ErrorType.OTHER.errorMessage)
                }
            }
        } else {
            addressViewModel.userAddressList().observe(this) {
                val response = it.response
                if (null != response) {
                    addressBean = response.data.find { entity ->
                        entity.addressId == addressId
                    } ?: response.data.find { entity ->
                        entity.isDefault == 1
                    } ?: response.data.firstOrNull()
                    showAddress(addressBean)
                    calculatePrice()
                } else {
                    dismissLoading()
                    toast(it.errorResponse?.errorMessage ?: ErrorType.OTHER.errorMessage)
                }
            }
        }
    }

    private fun initTitle() {
        binding.ivNavBack.setOnClickListener {
            finish()
        }
    }

    /**
     * 请求计价参数组装
     */
    private fun <T> dealOrderMoneyCommitRequest(
        addressInfo: UserAddressListResponseX.DataBean?,
        request: T
    ): T {
        var detailReceipt: ConfirmOrderMoneyRequest.OrderConsigneeInfo? = null
        if (addressInfo != null) {
            detailReceipt = ConfirmOrderMoneyRequest.OrderConsigneeInfo()
            //省
            detailReceipt.provinceName = addressInfo.provinceName
            detailReceipt.provinceCode = addressInfo.provinceId.toString()
            //市
            detailReceipt.cityName = addressInfo.cityName
            detailReceipt.cityCode = addressInfo.cityId.toString()
            //区
            detailReceipt.districtName = addressInfo.areaName
            detailReceipt.districtCode = addressInfo.areaId.toString()
            //详细地址
            detailReceipt.addressDetail = addressInfo.address
            //收货人姓名
            detailReceipt.consignee = addressInfo.addressee
            //收货人联系电话
            detailReceipt.consigneePhone = addressInfo.telephone
            //区号
            detailReceipt.consigneePhoneAreaCode = addressInfo.areaCode
            detailReceipt.lng = addressInfo.lng
            detailReceipt.lat = addressInfo.lat
        }

        //主商品List--未选择换购或者满赠商品时不传activityInfoCode
        val orderGoodsDetailList: ArrayList<ConfirmOrderMoneyRequest.OrderDetail> = arrayListOf()
        //满赠商品List
        val giftGoodsList: ArrayList<ConfirmOrderMoneyRequest.OrderDetail> = arrayListOf()
        //换购商品List
        val redeemGoodsList: ArrayList<ConfirmOrderMoneyRequest.OrderDetail> = arrayListOf()
        //换购商品List
        val replacementGoodsList: ArrayList<ConfirmOrderMoneyRequest.ReplacementChoiceGoodsDTO> =
            arrayListOf()

        if (confirmFrom != 3) {
            val cartMap = HashMap<String, GroupEntity>()
            productList.forEach { productBean ->
                val sku = ConfirmOrderMoneyRequest.OrderDetail()
                sku.spuCode = productBean.spuCode
                if (cartMap[productBean.activityCode] == null) {
                    cartMap[productBean.activityCode] = GroupEntity()
                }
                when (productBean.goodsType) {
                    // 商品类型 1正常商品 2换购商品 3满赠商品
                    1 -> {
                        cartMap[productBean.activityCode]?.cartSkuDTOS?.add(productBean)
                    }

                    2 -> {
                        sku.skuCode = productBean.skuId
                        sku.skuName = productBean.skuName
                        sku.quantity = productBean.quantity.coerceAtMost(productBean.stockAmount)
                        sku.activityInfoCode = productBean.activityCode
                        sku.cartId = productBean.id
                        sku.redeemPrice = productBean.redeemPrice
                        sku.standardPrice = productBean.showStandardPrice
                        redeemGoodsList.add(sku)
                        cartMap[productBean.activityCode]?.redeemCartSkuDTOS?.add(productBean)
                    }

                    3 -> {
                        sku.skuCode = productBean.skuCode
                        sku.skuName = productBean.skuName
                        sku.quantity = productBean.recommendAmount
                        sku.activityInfoCode = productBean.activityCode
                        sku.cartId = productBean.id
                        sku.redeemPrice = productBean.redeemPrice
                        sku.standardPrice = productBean.showStandardPrice
                        if ("REAL_GIFT" == productBean.giftTypeEnum) {
                            sku.giftTypeEnum = productBean.giftTypeEnum
                            giftGoodsList.add(sku)
                        }
                        cartMap[productBean.activityCode]?.giftGoods?.add(productBean)
                    }

                    else -> {
                        cartMap[productBean.activityCode]?.cartSkuDTOS?.add(productBean)
                    }
                }
            }

            if (confirmFrom == 2) {
                /* 少儿馆 */
                if (childCreateOrderInfo?.giftGoodsList?.isEmpty() == false) {
                    giftGoodsList.apply {
                        clear()
                        childCreateOrderInfo?.giftGoodsList?.let { addAll(it) }
                    }
                }
            }

            cartMap.forEach { (key, value) ->
                value.cartSkuDTOS.forEach { productBean ->
                    val sku = ConfirmOrderMoneyRequest.OrderDetail()
                    sku.spuCode = productBean.spuCode
                    sku.skuCode = productBean.skuId
                    sku.quantity = productBean.quantity.coerceAtMost(productBean.stockAmount)

                    if (1 == confirmFrom) {
                        if ("USABLE" == productBean.activityStatus) {
                            if ("COUPON" == productBean.currentGoodsActivityDTO?.activityType) {
                                // 满足活动条件
                                if ((productBean.currentGoodsActivityDTO?.conditionActivityType == "EXCHANGE_PURCHASE"
                                                    || productBean.currentGoodsActivityDTO?.conditionActivityType == "REACH_GIFT"
                                                    || productBean.currentGoodsActivityDTO?.conditionActivityType == "EACH_REACH_GIFT")
                                    && value.giftGoods.size == 0 && value.redeemCartSkuDTOS.size == 0
                                ) {
                                    // (换购或者满赠活动)且(无换购)且(无满赠)
                                    sku.activityInfoCode = null
                                    sku.couponActivityInfoCode = null
                                } else {
                                    sku.couponActivityInfoCode = productBean.activityCode
                                }
                            } else {
                                sku.activityInfoCode = productBean.activityCode
                            }
                        } else {
                            sku.couponActivityInfoCode = null
                            sku.activityInfoCode = null
                        }

                        sku.cartId = productBean.id
                    } else {
                        if ("COUPON" == productBean.activityType) {
                            sku.couponActivityInfoCode = productBean.couponActivityInfoCode
                        } else {
                            sku.activityInfoCode = productBean.activityInfoCode
                        }
                    }

                    sku.comboName = productBean.comboName
                    sku.comboPrice = productBean.comboPrice
                    sku.goodsTypeEnum =
                        if (productBean.goodsType == 5) "COMBO" else productBean.goodsTypeEnum
                    sku.quantity = productBean.quantity
                    sku.skuCode = productBean.skuId
                    sku.comboDetail = productBean.comboDetail
                    sku.skuName = productBean.skuName
                    sku.singleReachGiftProductInfo = productBean.singleReachGiftProductInfo

                    orderGoodsDetailList.add(sku)
                }
            }

            // 新换购商品
            replacementGoodsEntities?.forEachIndexed { _, replacementGoodsEntity ->
                if (replacementGoodsEntity.useQuantity > 0) {
                    replacementGoodsList.add(
                        ConfirmOrderMoneyRequest.ReplacementChoiceGoodsDTO(
                            activityCode = replacementGoodsEntity.activityCode,
                            quantity = if (request is CommitOrderRequest) {
                                replacementGoodsEntity.quantity
                            } else {
                                replacementGoodsEntity.useQuantity.toUInt()
                            },
                            skuCode = replacementGoodsEntity.skuCode,
                            skuName = replacementGoodsEntity.skuName,
                        )
                    )
                }
            }
        }

        statisticsSkuCodes.clear()
        statisticsSkuNames.clear()

        when (request) {
            is CommitOrderExchangeRequest -> {
                val goodsActivity = selCouponList.firstOrNull()
                val productBean = productList.firstOrNull()
                request.orderConsigneeInfo = detailReceipt
                /* 计价接口会在请求的时候删除该值 */
                request.couponActivityInfoCode = goodsActivity?.activityCode
                request.couponActivityInstanceCode = goodsActivity?.couponInfoCode
                request.quantity = productBean?.quantity
                request.skuCode = productBean?.skuId
                statisticsSkuCodes.add("${request.skuCode}")
                statisticsSkuNames.add(productBean?.skuName ?: "")
            }

            is CommitOrderRequest -> {
                request.orderConsigneeInfo = detailReceipt
                //订单商品明细
                request.orderGoodsDetailList = orderGoodsDetailList
                //满赠商品明细
                request.giftGoodsList = giftGoodsList
                //换购商品明细
                request.redeemGoodsList = redeemGoodsList
                // 新换购商品
                request.replacementChoiceGood = replacementGoodsList

                request.readingPlanCode = childReadingPlanCode

                statisticsSkuCodes.addAll(orderGoodsDetailList.map { it.skuCode })
                giftGoodsList.map { it.skuCode }.let { statisticsSkuCodes.addAll(it) }
                redeemGoodsList.map { it.skuCode }.let { statisticsSkuCodes.addAll(it) }
                statisticsSkuCodes.addAll(replacementGoodsList.map { it.skuCode })
                statisticsSkuNames.addAll(orderGoodsDetailList.map { it.skuName })
                giftGoodsList.map { it.skuName }.let { statisticsSkuNames.addAll(it) }
                redeemGoodsList.map { it.skuName }.let { statisticsSkuNames.addAll(it) }
                statisticsSkuNames.addAll(replacementGoodsList.map { it.skuName })
            }

            is ConfirmOrderMoneyRequest -> {
                request.orderConsigneeInfo = detailReceipt
                //订单商品明细
                request.orderGoodsDetailList = orderGoodsDetailList
                //满赠商品明细
                request.giftGoodsList = giftGoodsList
                //换购商品明细
                request.redeemGoodsList = redeemGoodsList
                // 新换购商品
                request.replacementChoiceGood = replacementGoodsList

                statisticsSkuCodes.addAll(orderGoodsDetailList.map { it.skuCode })
                giftGoodsList.map { it.skuCode }.let { statisticsSkuCodes.addAll(it) }
                redeemGoodsList.map { it.skuCode }.let { statisticsSkuCodes.addAll(it) }
                statisticsSkuCodes.addAll(replacementGoodsList.map { it.skuCode })
                statisticsSkuNames.addAll(orderGoodsDetailList.map { it.skuName })
                giftGoodsList.map { it.skuName }.let { statisticsSkuNames.addAll(it) }
                redeemGoodsList.map { it.skuName }.let { statisticsSkuNames.addAll(it) }
                statisticsSkuNames.addAll(replacementGoodsList.map { it.skuName })
            }
        }
        return request
    }

    /**
     * 展示普通商品
     */
    private fun showProductView() {
        binding.libOrderProductMoreCount.setRepeatClickListener {
            //跳转商品预览列表
            ARouter.getInstance()
                .build(Router.ActivityScope.productPreviewAct)
                .withInt(CommonConstant.BundleKey.CONFIRM_FROM, 1)
                .withParcelableArrayList(CommonConstant.BundleKey.PARCELABLE_JSON, dataNormals)
                .navigation()
        }

        with(binding.recyclerViewProducts) {
            layoutManager = LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)
            adapter = productAdapter
            if (itemDecorationCount == 0) {
                addItemDecoration(object : ItemDecoration() {
                    override fun getItemOffsets(
                        outRect: Rect,
                        view: View,
                        parent: RecyclerView,
                        state: RecyclerView.State
                    ) {
                        super.getItemOffsets(outRect, view, parent, state)
                        outRect.left = if (parent.getChildAdapterPosition(view) == 0) {
                            4f.roundPx()
                        } else {
                            0
                        }
                        outRect.right =
                            if (parent.getChildAdapterPosition(view) == ((parent.adapter?.itemCount
                                    ?: 0) - 1)
                            ) {
                                4f.roundPx()
                            } else {
                                0
                            }
                    }
                })
            }
        }

        productsCount = 0
        val newList = mutableListOf<ProductBean>()
        productList.forEach { productBean ->
            if (productBean.goodsType != 3) {
                dataNormals.add(productBean)
                if (productBean.comboDetail.isNotEmpty()) {
                    // 组合商品,拆分出来单独放
                    productBean.comboDetail.forEach {
                        productsCount += it.optionalNum * productBean.quantity
                    }
                    newList.addAll(productBean.comboDetail)
                } else {
                    productsCount += productBean.quantity.coerceAtMost(productBean.stockAmount)
                    newList.add(productBean)
                }
            }
        }
        /* 换购商品数量 */
        var replaceQuantity = 0
        replacementGoodsEntities?.forEach {
            replaceQuantity += it.quantity.toInt()
        }
        /* 购买商品 共x件 */
        binding.libOrderProductMoreCount.text =
            String.format("共%d件", productsCount + replaceQuantity)
        /* 共x件 */
        binding.libOrderActivityConfirmOrderDiscountGoodsCount.text =
            String.format("共%d件", productsCount + replaceQuantity)
        /* 底部 共x件 */
        binding.libOrderCommitCount.text = String.format("共%d件", productsCount + replaceQuantity)

        productAdapter.setData(newList, false)
        if (newList.size > 3) {
            binding.recyclerViewProducts.setBackgroundResource(R.drawable.lib_order_shopping_cart_shape_gray_sku)
        } else {
            binding.recyclerViewProducts.setBackgroundColor(Color.WHITE)
        }
    }

    /**
     * 展示满赠商品
     */
    private fun showGiftView(
        gifts: ArrayList<ProductBean>,
        giftCodesList: List<ActivityGiftGoodsEntity>
    ) {
        val couponList = arrayListOf<ProductBean>()
        giftCodesList.forEach { codeBean ->
            if ("COUPON" == codeBean.giftTypeEnum) {
                couponList.add(
                    ProductBean(
                        spuType = 3,
                        giftTypeEnum = codeBean.giftTypeEnum,
                        quantity = codeBean.quantity,
                        comboName = codeBean.comboName,
                    )
                )
            } else {
                gifts.forEach { productBean ->
                    if (productBean.skus?.get(0)?.skuCode == codeBean.skuCode) {
                        productBean.quantity = codeBean.quantity
                    }
                }
            }
        }

        // 添加激励赠品信息
        gifts.addAll(couponList)

        binding.libOrderActivityMoreCount.setRepeatClickListener {
            //跳转换购商品预览列表
            ARouter.getInstance()
                .build(Router.ActivityScope.productPreviewAct)
                .withInt(CommonConstant.BundleKey.CONFIRM_FROM, 2)
                .withParcelableArrayList(CommonConstant.BundleKey.PARCELABLE_JSON, gifts)
                .navigation()
        }

        with(binding.recyclerViewActivity) {
            layoutManager = LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)
            adapter = goodsAdapter
            if (itemDecorationCount == 0) {
                addItemDecoration(object : ItemDecoration() {
                    override fun getItemOffsets(
                        outRect: Rect,
                        view: View,
                        parent: RecyclerView,
                        state: RecyclerView.State
                    ) {
                        super.getItemOffsets(outRect, view, parent, state)
                        outRect.left = if (parent.getChildAdapterPosition(view) == 0) {
                            4f.roundPx()
                        } else {
                            0
                        }
                        outRect.right =
                            if (parent.getChildAdapterPosition(view) == ((parent.adapter?.itemCount
                                    ?: 0) - 1)
                            ) {
                                4f.roundPx()
                            } else {
                                0
                            }
                    }
                })
            }

            gifts.let {
                goodsAdapter.setData(it)
            }

            if (gifts.size > 3) {
                setBackgroundResource(R.drawable.lib_order_shopping_cart_shape_gray_sku)
            } else {
                setBackgroundColor(Color.WHITE)
            }
        }
    }

    private fun showAddress(addressBean: UserAddressListResponseX.DataBean?) {
        if (null == addressBean) {
            binding.libOrderAddAddress.visibility = View.VISIBLE
            binding.libOrderAddress.visibility = View.INVISIBLE

            binding.libOrderAddress.tag = null
            return
        }
        binding.libOrderAddAddress.visibility = View.GONE
        binding.libOrderAddress.visibility = View.VISIBLE
        //0 非默认，1 默认
        val default = addressBean.isDefault
        val provinceName = addressBean.provinceName//省
        val cityName = addressBean.cityName//市
        val areaName = addressBean.areaName//区
        val address = addressBean.address//具体地址
        val addressee = addressBean.addressee//收货人姓名
        val phone = addressBean.telephone//收货人电话
        val length: Int = phone.length
        if (length > 10) {
            // 地址管理列表区号
            val areaCodeVal = PhoneNumUtils.switchAreaCode(addressBean.areaCode)
            binding.libOrderContact.text = String.format(
                "%s  %s %s****%s",
                addressee,
                areaCodeVal,
                phone.substring(0, 3),
                phone.substring(7, length)
            )
            binding.libOrderContact.visibility = View.VISIBLE
        }
        if (1 == default) {
            binding.libOrderStreet.text = ""
            val defaultAddress =
                String.format("%s%s%s%s", provinceName, cityName, areaName, address)
            val spanText = SpannableString("# $defaultAddress").apply {
                ResourcesCompat.getDrawable(resources, R.drawable.lib_framework_default_green, null)
                    ?.apply {
                        setBounds(0, 0, intrinsicWidth, intrinsicHeight)
                    }?.let { drawable ->
                        val defaultDrawable = BitmapUtil.drawable2Bitmap(drawable)
                        setSpan(
                            CenterAlignImageSpan(this@ConfirmOrderActivity, defaultDrawable),
                            0,
                            1,
                            Spannable.SPAN_EXCLUSIVE_INCLUSIVE
                        )
                    }
            }
            binding.libOrderStreet.append(spanText)
        } else {
            val addressVal = String.format("%s%s%s%s", provinceName, cityName, areaName, address)
            binding.libOrderStreet.text = addressVal
        }

        binding.libOrderAddress.tag = addressBean.addressId

        requestOrderLimit(addressBean.provinceId, addressBean.cityId, addressBean.areaId)
    }

    private fun showOrderMoney(orderBean: ConfirmOrderMoneyResponseX.DataBean) {
        orderInfo = orderBean
        isCalculationMoney = true//用于创建订单使用

        // 原价
//        val originalPrice = orderBean.totalAmount
        // 实际支付金额
        val actualPrice = orderBean.tradeAmount
        // 积分
        val integral = orderBean.integral

        binding.libOrderOriginalPriceMoney.text =
            String.format(Locale.CHINA, "%.2f", orderBean.totalAmount)

        /* 支付类型 */
        binding.libOrderActivityConfirmPayType.apply {
            visibility = if (actualPrice > 0.0) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        /* 组合优惠 */
        binding.libOrderActivityConfirmOrderMakeUpCl.apply {
            visibility = if (orderBean.comboTotalDiscountAmount > 0.0) {
                binding.libOrderActivityConfirmOrderMakeUpMoney.apply {
                    text = String.format(Locale.CHINA, "%.2f", orderBean.comboTotalDiscountAmount)
                }
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        /* 活动优惠 */
        binding.libOrderActivityConfirmOrderDiscountCl.apply {
            visibility = if (orderBean.activityTotalDiscountAmount > 0.0) {
                binding.libOrderDiscountMoney.apply {
                    text =
                        String.format(Locale.CHINA, "%.2f", orderBean.activityTotalDiscountAmount)
                }
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        /* 运费 */
        binding.libOrderFreightMoney.text =
            String.format(Locale.CHINA, "%.2f", orderBean.freightAmount)

        /* 运费优惠 */
        binding.libOrderActivityConfirmOrderFreeShippingCl.apply {
            visibility = if (orderBean.freightDiscountDetailList.isNotEmpty()) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        binding.libOrderActivityConfirmOrderFreeShippingMoney.apply {
            text = String.format(Locale.CHINA, "%.2f", orderBean.freightDiscountAmount)
        }
        /* 合计 */
        binding.libOrderActualPriceMoney.text = String.format(Locale.CHINA, "%.2f", actualPrice)

        /* 发票 */
        if (0 < actualPrice) {
            binding.libOrderInvoiceBar.visibility = View.VISIBLE
            binding.confirmOrderInvoiceCutLine.visibility = View.VISIBLE
        } else {
            binding.libOrderInvoiceBar.visibility = View.GONE
            binding.confirmOrderInvoiceCutLine.visibility = View.GONE
        }

        /* 积分 */
        binding.libOrderIntegralMoney.apply {
            text = String.format(
                Locale.CHINA,
                "可获得积分%s",
                integral.automaticallyOmitDecimalPlaces()
            )
            visibility = if (integral > 0.0) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }

        /* 底部 合计 */
        binding.libOrderCommitMoney.text = String.format(Locale.CHINA, "%.2f", actualPrice)

        /* 底部 共优惠 */
        binding.libOrderActivityConfirmOrderPriceDiscountCl.apply {
            visibility = if (orderBean.totalDiscountAmount > 0) {
                binding.libOrderActivityConfirmOrderPriceDiscountPrice.apply {
                    text = String.format(Locale.CHINA, "%.2f", (orderBean.totalDiscountAmount))
                }
                View.VISIBLE
            } else {
                View.GONE
            }
        }

        discountAmountD = orderBean.productDiscountAmount
        freightDiscountAmount = orderBean.freightDiscountAmount

        if ("0.00" == binding.libOrderDiscountMoney.text) {
            binding.libOrderDiscountTitle.visibility = View.GONE
            binding.libOrderDiscountMoneySymbol.visibility = View.GONE
            binding.libOrderDiscountMoney.visibility = View.GONE
        }

        try {
            /* 换购商品数量 */
            var replaceQuantity = 0
            replacementGoodsEntities?.forEach {
                replaceQuantity += it.quantity.toInt()
            }
            if (isFirstRequestData) {
                isFirstRequestData = false

                trackLambda("OrderConfirmPageView") {
                    buildJsonObject {
                        put(
                            "GoodsSkuCode",
                            buildJsonArray {
                                statisticsSkuCodes.toTypedArray().forEach {
                                    add(JsonPrimitive(it))
                                }
                            }
                        )
                        put(
                            "GoodsSkuName",
                            buildJsonArray {
                                statisticsSkuNames.toTypedArray().forEach {
                                    add(JsonPrimitive(it))
                                }
                            }
                        )
                        put("GoodsSkuQty", productsCount + giftsCount + replaceQuantity)
                        put("GoodsTotalAmt", orderBean.totalAmount)
                        put("GoodsDiscountedAmt", orderBean.totalDiscountAmount)
                        put(
                            "GoodsToPayAmt",
                            orderBean.totalAmount - orderBean.totalDiscountAmount + orderBean.freightDiscountAmount
                        )
                        put("FreightTotalAmt", orderBean.freightAmount)
                        put("FreightDiscountedAmt", orderBean.freightDiscountAmount) // 运费优惠金额
                        put("FreightToPayAmt", orderBean.tradeFreightAmount) // 运费应付金额
                        put("TotalToPayAmt", actualPrice) // 总应付金额
                        put(
                            "PayMethod", if (binding.libOrderActivityConfirmPayWx.isSelected) {
                                "微信支付"
                            } else {
                                "支付宝支付"
                            }
                        )
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    private fun jumpPay(payOrderCode: String?, payMoney: String?, payTime: Long?) {
        if (null != payOrderCode && null != payMoney && null != payTime) {
            ARouter.getInstance().build(Router.ActivityScope.emptyOrderPayCashierAct)
                .withString(CommonConstant.BundleKey.PRE_PAY_CODE, payOrderCode)
                .withLong(CommonConstant.BundleKey.PRE_PAY_TIME, payTime)
                .withString(CommonConstant.BundleKey.PRE_PAY_MONEY, payMoney)
                .withString(
                    CommonConstant.BundleKey.PRE_PAY_TYPE,
                    if (binding.libOrderActivityConfirmPayWx.isSelected) {
                        "1"
                    } else {
                        "2"
                    }
                )
                .withString(
                    CommonConstant.BundleKey.PRE_PAY_INTEGRAL,
                    (orderInfo?.integral ?: 0.0).toString()
                )
                .navigation()
        }
    }

    /**
     * 回调删除购物车数据
     */
    private fun dealDelBackCart() {
        if (productList.isEmpty()) {
            return
        }
        // 从购物车进入该界面
        if (confirmFrom == 1) {
            EventBus.getDefault().post(PayResultEvent(productList))
        }
    }

    private fun requestOrderLimit(provinceId: Int, cityId: Int, districtId: Int) {
        orderViewModel.getOrderLimit(
            OrderLimitRequest(
                provinceCode = provinceId,
                cityCode = cityId,
                districtCode = districtId
            )
        ).observe(this) { response ->
            response?.response?.let {
                if (it.data.content.isNotEmpty()) {
                    showTips(it.data.content)
                } else {
                    hideTips()
                }
                binding.libOrderCommitBtn.isEnabled = !it.data.isExist
            }
        }
    }

    /**
     * 获取主商品信息
     * origin 0  少儿馆  1除了少儿馆的组合商品
     */
    private fun getMainGoodsList(params: ArrayList<String>, origin: Int) {

        showLoading()
        orderViewModel.doConfirmOrderSKUDetail(params).observe(this) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {
                    toast(response.errorResponse?.errorMessage)
                    finish()
                }

                is RemoteWrapResponse.Success -> {
                    if (origin == 0) {
                        productList = response.response?.data ?: arrayListOf()
                        productList.forEach { productBean ->
                            productBean.skus?.forEach { skuEntity ->
                                val infoData =
                                    childCreateOrderInfo?.productInfos?.find { info -> info.skuCode == skuEntity.skuCode }
                                if (infoData?.skuCode == skuEntity.skuCode) {
                                    productBean.isAdvanceSale = skuEntity.advanceSale != 0
                                    productBean.skuId = infoData.skuCode
                                    productBean.imgUrl = skuEntity.imgUrl
                                    productBean.spuType = skuEntity.spuType
                                    productBean.skuProperty = skuEntity.primaryProperty
                                    productBean.quantity = infoData.quantity
                                    productBean.stockAmount = skuEntity.stockAmount
                                    productBean.activityCode = infoData.activityInfoCode ?: ""
                                    productBean.goodsType = 1
                                    productBean.quantity = infoData.quantity
                                    productBean.goodsTypeEnum = infoData.goodsTypeEnum
                                    productBean.price = skuEntity.salePrice.toString()
                                    productBean.skuCode = skuEntity.skuCode
                                    productBean.skuName = skuEntity.skuName
                                }
                            }
                        }
                        initView()
                        getAddress()
                    } else {
                        //兼容满赠数据和组合数据
                        val productBean = productList[0]
                        val data = response.response?.data
                        data?.forEachIndexed { _, bean ->
                            bean.skus?.get(0)?.skuCode?.let { skuCode ->
                                val type = hashMap[skuCode]
                                if (type == "满赠") {
                                    val sku = bean.skus?.get(0)
                                    sku?.let {
                                        val singleReachGiftProductInfo =
                                            productBean.singleReachGiftProductInfo
                                        singleReachGiftProductInfo?.giftProductList?.find { it.skuCode == skuCode }
                                            .apply {
                                                this?.appShowName = bean.appShowName
                                                this?.pressName = bean.pressInfo?.pressName
                                                this?.skuCode = sku.skuCode
                                                this?.skuName = sku.skuName
                                                this?.spuCode = bean.spuCode
                                                this?.spuName = bean.spuName
                                                this?.stockAmount = bean.stockAmount
                                                this?.giftTypeEnum = bean.giftTypeEnum
                                                this?.imgUrl = bean.imgUrl
                                            }
                                    }
                                } else if (type == "组合商品") {
                                    bean.skus?.let {
                                        val comboDetail =
                                            productBean.comboDetail.findLast { it.skuCode == skuCode }
                                        comboDetail?.authorAdapter = bean.authorAdapter
                                        comboDetail?.pressInfo = bean.pressInfo
                                        comboDetail?.skus = bean.skus
                                        comboDetail?.skuProperty = it[0].primaryProperty
                                        comboDetail?.isAdvanceSale = bean.isAdvanceSale
                                        comboDetail?.appShowName = bean.appShowName
                                        comboDetail?.imgUrl =  it[0].imgUrl
                                        comboDetail?.spuType = bean.spuType
                                        comboDetail?.spuCode = bean.spuCode
                                    }
                                }
                            }
                        }
                        initView()
                    }

                }
            }
        }
    }

    private fun calculatePrice() {
        showLoading()
        when (confirmFrom) {
            0 -> {
                /* 计价(商品详情) */
                orderViewModel.doConfirmOrderMoneyV2(
                    dealOrderMoneyCommitRequest(
                        addressBean,
                        ConfirmOrderMoneyRequest()
                    ).apply {
//                        advanceId = presaleId
                    }
                ).observe(this) {
                    it.response?.let { response ->
                        getConfirmOrderMoneySuccess(response)
                    } ?: it.errorResponse?.let { errorResponse ->
                        getConfirmOrderMoneyFail(errorResponse)
                        dismissLoading()
                    }
                }
            }

            1 -> {
                /* 计价(购物车) */
                orderViewModel.doConfirmOrderMoneyCart(
                    dealOrderMoneyCommitRequest(addressBean, ConfirmOrderMoneyRequest()).apply {
//                        advanceId = presaleId
                    }
                ).observe(this) { response ->
                    when (response) {
                        is RemoteWrapResponse.Error -> {
                            response.errorResponse?.apply {
                                getConfirmOrderMoneyFail(this)
                            }
                            dismissLoading()
                        }

                        is RemoteWrapResponse.Success -> {
                            response.response?.apply {
                                getConfirmOrderMoneySuccess(this)
                            }
                        }
                    }
                }
            }

            2 -> {
                /* 少儿馆 */
                orderViewModel.doConfirmOrderMoneyChild(
                    dealOrderMoneyCommitRequest(
                        addressBean,
                        ConfirmOrderMoneyRequest()
                    ).apply {
//                        advanceId = presaleId
                    }).observeForever {
                    it.response?.let { response ->
                        getConfirmOrderMoneySuccess(response)
                    } ?: it.errorResponse?.let { errorResponse ->
                        getConfirmOrderMoneyFail(errorResponse)
                        dismissLoading()
                    }
                }
            }

            3 -> {
                /* 去兑换 */
                val request = dealOrderMoneyCommitRequest(addressBean, CommitOrderExchangeRequest())
                request.couponActivityInfoCode = null
//                request.advanceId = presaleId
                orderViewModel.doConfirmOrderMoneyExchange(request).observeForever {
                    it.response?.let { response ->
                        getConfirmOrderMoneySuccess(response)
                    } ?: it.errorResponse?.let { errorResponse ->
                        getConfirmOrderMoneyFail(errorResponse)
                        dismissLoading()
                    }
                }
            }

            4 -> {
                /* 新人专区 */
                orderViewModel.newUserZoneBuyNowPrice(
                    dealOrderMoneyCommitRequest(
                        addressBean,
                        ConfirmOrderMoneyRequest()
                    ).apply {
//                        advanceId = presaleId
                    }).observe(this) {
                    it.response?.let { response ->
                        getConfirmOrderMoneySuccess(response)
                    } ?: it.errorResponse?.let { errorResponse ->
                        getConfirmOrderMoneyFail(errorResponse)
                        dismissLoading()
                    }
                }
            }

            else -> {}
        }
    }

    /**
     * 计价失败
     */
    private fun getConfirmOrderMoneyFail(errorResponse: ErrorResponse) {
        when (errorResponse.errorType) {
            ErrorType.ACTIVITY_INVALID.code -> {
                showErrorNotify(errorResponse.errorMessage)
            }

            ErrorType.MORE_THAN_REPLACEMENT_COUNT.code,
            ErrorType.REPLACEMENT_NOT_USE.code,
            ErrorType.REPLACEMENT_CANT_USE.code,
            ErrorType.REPLACEMENT_GOOD_MORE_COUNT.code -> {
                confirmOrderDiscountBuyAdapter.notifyDataSetChanged()
                toast(errorResponse.errorMessage)
            }

            else -> {
                toast(errorResponse.errorMessage)
                finish()
            }
        }
    }

    private fun getConfirmOrderMoneySuccess(response: ConfirmOrderMoneyResponseX) {
        val successResponse = response.data
        if (null != successResponse) {
            if (successResponse.replaceMessage.isNotEmpty()) {
                toast(successResponse.replaceMessage)
            }
            if (successResponse.activityIsInvalid) {
                toast(response.message)
            }
            // 暂存优惠券列表
            couponList.apply {
                clear()
                successResponse.couponDetail?.let { addAll(it) }
            }

            showOrderMoney(successResponse)

            getConfirmOrderSKUDetail(successResponse)

            /* 聚合优惠列表信息 */
            val comboDiscountList = mutableListOf<ConfirmOrderMoneyResponseX.DiscountGoodsEntity>()
            successResponse.comboDiscountInfos.forEach { comboDiscount ->
                comboDiscountList.add(
                    ConfirmOrderMoneyResponseX.DiscountGoodsEntity(
                        comboDiscount.comboName,
                        comboDiscount.totalDiscountAmount
                    )
                )
            }
            setComboDiscountDialog(comboDiscountList)
            /* 活动优惠列表信息 */
            setDiscountDialog(successResponse.discountGoodsDetailList)
            /* 运费优惠 */
            val freightDiscountList =
                mutableListOf<ConfirmOrderMoneyResponseX.DiscountGoodsEntity>()
            successResponse.freightDiscountDetailList.forEach { freightDiscount ->
                freightDiscountList.add(
                    ConfirmOrderMoneyResponseX.DiscountGoodsEntity(
                        freightDiscount.activityName,
                        freightDiscount.discountPrice
                    )
                )
            }
            setFreeShippingDialog(freightDiscountList)
        } else {
            dismissLoading()
            showErrorNotify(response.message)
        }
    }

    private fun showErrorNotify(message: String?) {
        showNormalDialog(
            contentStr = message ?: "订单创建失败，请稍后再试。",
            confirmStr = "关闭",
            cancelAble = false,
            mFragmentManager = supportFragmentManager
        ) {
            if (it) {
                finish()
            }
        }
    }

    private fun getConfirmOrderSKUDetail(data: ConfirmOrderMoneyResponseX.DataBean) {
        data.replacementGoods.let {
            replacementGoodsEntities = it
            confirmOrderDiscountBuyAdapter.setData(it)
            binding.libOrderActivityConfirmOrderDiscountBuy.apply {
                visibility = if (it.size > 0) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }
        }

        data.normalGoodsList.map {
            it.singleReachGiftProductInfo?.giftProductList?.forEach { singleSkuGiftEntity ->
                singleSkuGiftEntity.giftType = GiftType.GIFT_SINGLE_SKU
                data.giftGoodsList.add(singleSkuGiftEntity)
            }
        }

        if (data.giftGoodsList.isNotEmpty()) {
            // 显示优惠商品
            binding.libOrderConfirmActivityContainer.visibility = View.VISIBLE
            // 构建查询信息
            val skuCodes = arrayListOf<String>()
            giftsCount = 0
            data.giftGoodsList.forEach { gift ->
                giftsCount += gift.quantity
                val skuCode = gift.skuCode
                if (skuCodes.contains(skuCode)) {
                    gift.quantity += 1
                } else {
                    skuCodes.add(skuCode)
                }
            }

            showLoading()

            orderViewModel.doConfirmOrderSKUDetail(skuCodes).observe(this) {
                val successResponse = it.response
                if (null != successResponse) {
                    showGiftView(successResponse.data, data.giftGoodsList)
                }
                dismissLoading()
            }
        } else {
            dismissLoading()
        }

        /* 换购商品数量 */
        var replaceQuantity = 0
        replacementGoodsEntities?.forEach {
            replaceQuantity += it.quantity.toInt()
        }
        /* 赠品 共x件 */
        binding.libOrderActivityMoreCount.text = String.format(Locale.CHINA, "共%d件", giftsCount)
        /* 共x件 */
        binding.libOrderActivityConfirmOrderDiscountGoodsCount.text =
            String.format(Locale.CHINA, "共%d件", productsCount + replaceQuantity)
        /* 底部 共x件 */
        binding.libOrderCommitCount.text =
            String.format(Locale.CHINA, "共%d件", productsCount + giftsCount + replaceQuantity)
    }

    /**
     * 设置聚合优惠dialog
     */
    private fun setComboDiscountDialog(discountGoodsDetailList: MutableList<ConfirmOrderMoneyResponseX.DiscountGoodsEntity>) {
        binding.libOrderActivityConfirmOrderMakeUpCl.setRepeatClickListener {
            discountDetailDialog.openDialogInOrderConfirm(
                this,
                discountGoodsDetailList,
                IDiscountDetailDialog.SignType.SIGN_ORDER_CONFIRM_COMBO
            )
        }
    }

    /**
     * 设置运费优惠dialog
     */
    private fun setFreeShippingDialog(discountGoodsDetailList: MutableList<ConfirmOrderMoneyResponseX.DiscountGoodsEntity>) {
        binding.libOrderActivityConfirmOrderFreeShippingCl.setRepeatClickListener {
            discountDetailDialog.openDialogInOrderConfirm(
                this,
                discountGoodsDetailList,
                IDiscountDetailDialog.SignType.SIGN_ORDER_CONFIRM_FREE_SHIPPING
            )
        }
    }

    /**
     * 设置活动优惠dialog
     */
    private fun setDiscountDialog(discountGoodsDetailList: MutableList<ConfirmOrderMoneyResponseX.DiscountGoodsEntity>) {
        binding.libOrderActivityConfirmOrderDiscountCl.setOnClickListener {
            discountDetailDialog.openDialogInOrderConfirm(
                this,
                discountGoodsDetailList,
                IDiscountDetailDialog.SignType.SIGN_ORDER_CONFIRM_ACTIVITY
            )
        }
    }

    private fun getCommitOrderSuccess(response: CommitOrderResponseX) {
        dealDelBackCart()
        val successResponse = response.data
        if (null != successResponse) {
            jumpPay(
                successResponse.orderResult?.orderCode,
                successResponse.orderResult?.tradeAmount,
                successResponse.orderResult?.payRemainingTime
            )

            reportViewModel.topActivityReport(
                TopActivityReportRequest(
                    orderCode = successResponse.orderResult?.orderCode,
                    type = 3
                )
            )
        }
    }
}