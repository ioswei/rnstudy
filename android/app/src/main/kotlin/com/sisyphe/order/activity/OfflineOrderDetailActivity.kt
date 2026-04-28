package com.sisyphe.order.activity

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.AfterSaleViewModel
import com.gaea.viewModel.MirrorViewModel
import com.gaea.viewModel.OrderViewModel

import com.sisyphe.framework.dismissLoading
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.showLoading
import com.sisyphe.framework.statusBarDarkModeFullScreen
import com.sisyphe.framework.view.NormalTitleView
import com.sisyphe.framework.widget.MirrorStoreBillBrandView
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.gaea.pojo.order.request.OrderNewCancelRequest
import com.sisyphe.gaea.pojo.order.request.OrderNewRequest
import com.sisyphe.gaea.pojo.order.response.OfflineOrderDetailResponse
import com.sisyphe.gaea.pojo.request.OrderRetainInfoRequest
import com.sisyphe.gaea.pojo.response.CancelOrderModel
import com.sisyphe.gaea.pojo.response.OrderRetainInfoResponse
import com.sisyphe.im.SisypheRobotUtil
import com.sisyphe.order.activity.event.RefreshOfflineOrderDetailEvent
import com.sisyphe.order.activity.event.RefreshOfflineOrderListEvent
import com.sisyphe.mobile.databinding.LibOrderLayoutOfflineOrderDetailBinding
import com.sisyphe.order.dialog.OrderLoadingDialog
import com.sisyphe.order.dialog.OrderLoadingDialogUtil
import com.sisyphe.order.widget.dialog.OrderDialogFragmentHelper
import com.sisyphe.order.widget.dialog.showActivityOrderRetain
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

/**
 * 线下订单详情
 */
@Route(path = Router.ActivityScope.offlineOrderDetailActivity, name = "线下订单详情")
@AndroidEntryPoint
class OfflineOrderDetailActivity : AppCompatActivity() {

    private lateinit var binding: LibOrderLayoutOfflineOrderDetailBinding

    @Autowired(name = CommonConstant.BundleKey.ORDERNO)
    lateinit var orderCode: String

    private val orderViewModel: OrderViewModel by viewModels()

    private val afterSaleViewModel: AfterSaleViewModel by viewModels()

    private val mirrorViewModel: MirrorViewModel by viewModels()

    private var orderDetailEntity: OfflineOrderDetailResponse.OfflineOrderDetailEntity? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibOrderLayoutOfflineOrderDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.transparent)
        statusBarDarkModeFullScreen()

        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)

        /*binding.libOrderLayoutOfflineOrderDetailNavBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }*/

        if (orderCode.isEmpty()) {
            toast("订单不存在")
            onBackPressedDispatcher.onBackPressed()
        }

        initActionBar()

        initScrollView()

        initView()
    }

    private fun initView() {
        binding.libOrderLayoutOfflineOrderDetailTitle.apply {
            setTitleContent("订单详情", Color.parseColor("#FFFFFF"))
            setTitleLeft(1)
            setStateBarVisible(View.VISIBLE)
            setClickBlock {
                if (NormalTitleView.CLICK_LEFT == it) {
                    finish()
                } else {
                    orderDetailEntity?.let { it1 ->
                        SisypheRobotUtil().setOfflineOrderDetail(this@OfflineOrderDetailActivity, it1)
                    }
                }
            }
            setBgColor(Color.parseColor("#055621"))
        }
    }

    // 是否第一次打开
    private var isFirstOpen = true

    override fun onResume() {
        super.onResume()
        if (!isFirstOpen) {
            requestOfflineOrderDetail()
        }
        isFirstOpen = false
    }

    private fun initActionBar() {
        /*with(binding.libOrderLayoutOfflineOrderDetailActionBar) {
            layoutParams = ConstraintLayout.LayoutParams(0, statusBarHeight() + 44.roundPx()).apply {
                leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID
                rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
                topToTop = ConstraintLayout.LayoutParams.PARENT_ID
            }
        }*/
    }

    private fun initScrollView() {
//        with(binding.libOrderLayoutOfflineOrderDetailScrollView) {
//            setOnScrollChangeListener { _, _, scrollY, _, _ ->
//                val offsetHeight = binding.libOrderLayoutOfflineOrderDetailHeader.getWidgetTopViewHeight() / 3
//                val alphaValue = BigDecimal(scrollY).divide(BigDecimal(offsetHeight), 2, RoundingMode.HALF_EVEN).toDouble()
//
//                binding.libOrderLayoutOfflineOrderDetailActionBar.setBackgroundColor(alphaColor(Color.WHITE, alphaValue))
//
//                if (1 <= alphaValue) {
//                    binding.libOrderLayoutOfflineOrderDetailNavBack.setColorFilter(Color.BLACK)
//                    binding.libOrderLayoutOfflineOrderDetailTitle.setTextColor(alphaColor(Color.BLACK, alphaValue))
//                    binding.libOrderLayoutOfflineOrderDetailCustomServicesButton.setColorFilter(Color.BLACK)
//
//                    StatusBarUtil.statusBarLightModeFullScreen(this@OfflineOrderDetailActivity)
//                    binding.libOrderLayoutOfflineOrderDetailActionBar.elevation = 4.px()
//                } else {
//                    binding.libOrderLayoutOfflineOrderDetailNavBack.setColorFilter(Color.WHITE)
//                    binding.libOrderLayoutOfflineOrderDetailTitle.setTextColor(alphaColor(Color.WHITE, alphaValue))
//                    binding.libOrderLayoutOfflineOrderDetailCustomServicesButton.setColorFilter(Color.WHITE)
//
//                    StatusBarUtil.statusBarModeFullScreen(this@OfflineOrderDetailActivity)
//                    binding.libOrderLayoutOfflineOrderDetailActionBar.elevation = 0f
//                }
//            }
//        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(any: Any) {
        if (any is RefreshOfflineOrderDetailEvent) {
            requestOfflineOrderDetail()
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        requestOfflineOrderDetail()
    }

    private fun requestOfflineOrderDetail() {
        orderViewModel.getOfflineOrderDetail(orderCode).observe(this) { response ->
            response?.response?.let {
                getStoreInfo(it.data)
            } ?: response.errorResponse?.let {
                toast(it.errorMessage)
            }
        }
    }

    /**
     * 获取店铺信息
     */
    private fun getStoreInfo(data: OfflineOrderDetailResponse.OfflineOrderDetailEntity) {
        mirrorViewModel.queryAllStationByCode(data.stationCode).observe(this) { wrap ->
            wrap.response?.let {
                data.storeInfoEntity = it.data
                bindViewData(data)
            } ?: wrap.errorResponse?.let {
                toast(it.errorMessage)
            }
        }
    }

    /**
     * 绑定界面数据
     */
    private fun bindViewData(data: OfflineOrderDetailResponse.OfflineOrderDetailEntity) {
        orderDetailEntity = data
        /* 标题 */
        binding.libOrderLayoutOfflineOrderDetailTitle.apply {
            setBgColor(
                Color.parseColor(
                    if (StoreInfoEntity.MirrorType.TRAVEL == data.storeInfoEntity?.mirrorType) {
                        /*旅行店*/
                        "#1A1919"
                    } else if (StoreInfoEntity.MirrorType.WINWILL == data.storeInfoEntity?.mirrorType) {
                        /*问闻店*/
                        "#000000"
                    } else {
                        if (StoreInfoEntity.StationType.RED == data.storeInfoEntity?.stationType) {
                            /* 红标店 */
                            "#710C00"
                        } else if (StoreInfoEntity.StationType.BLACK == data.storeInfoEntity?.stationType) {
                            /* 黑标的 */
                            "#000000"
                        } else {
                            /* 绿标店 */
                            "#055621"
                        }
                    }
                )
            )
//            if (OrderType.PRE_SALE_SELF_PICKUP != data.getOrderType()) {
//                setTitleRightImg(ResourcesCompat.getDrawable(resources, R.drawable.lib_order_ic_customer_service, null))
//            }
        }
        // 头部信息
        data.storeInfoEntity?.let {
            binding.libOrderLayoutOfflineOrderDetailHeader.updateDate(it, MirrorStoreBillBrandView.SceneType.ORDER_DETAIL)
        }
        // 取餐码
        binding.libOrderLayoutOfflineOrderDetailMealInfo.setData(data)
        // 商品列表
        binding.libOrderLayoutOfflineOrderDetailProductListExhibition.setData(data)
        // 提货信息
        binding.libOrderLayoutOfflineOrderDetailTakeGoodsInfo.setData(offlineOrderDetailEntity = data)
        // 订单状态信息
        binding.libOrderLayoutOfflineOrderDetailStateInfo.apply {
            setData(offlineOrderDetailEntity = data)
            setCancelBlock {
                requestCancelOrderRetainInfo()
            }
        }
        // 订单基本信息（订单号等）
        binding.libOrderLayoutOfflineOrderDetailBaseInfo.setData(offlineOrderDetailEntity = data, fm = supportFragmentManager)
        // 订单支付信息
        binding.libOrderLayoutOfflineOrderDetailPayInfo.setData(offlineOrderDetailEntity = data, fm = supportFragmentManager)
        // 订单发票信息
        binding.libOrderLayoutOfflineOrderDetailInvoiceInfo.setData(offlineOrderDetailEntity = data, fm = supportFragmentManager)
        // 订单积分信息
        binding.libOrderLayoutOfflineOrderDetailIntegralInfo.setData(offlineOrderDetailEntity = data)
//                binding.libOrderLayoutOfflineOrderDetailDailyAccount.setData(offlineOrderDetailEntity = it.data, fm = supportFragmentManager)
        // 订单底部按钮
        binding.libOrderLayoutOfflineOrderDetailActionButton.apply {
            setData(data, supportFragmentManager)
            setOnSureClick {
                orderViewModel.doDeleteOrder(OrderNewRequest(orderCode = orderCode)).observe(this@OfflineOrderDetailActivity) { response ->
                    response?.response?.let {
                        toast("删除成功")
                        EventBus.getDefault().post(RefreshOfflineOrderListEvent(orderCode))

                        onBackPressedDispatcher.onBackPressed()
                    }
                }
            }
            setCancelBlock {
                requestCancelOrderRetainInfo()
            }
            setPayBlock {
                ARouter.getInstance().build(Router.ActivityScope.orderPayCashierAct)
                    .withString(CommonConstant.BundleKey.PRE_PAY_CODE, orderDetailEntity?.orderCode)
                    .withLong(CommonConstant.BundleKey.PRE_PAY_TIME, orderDetailEntity?.payRemainingTime?.toLong() ?: 0)
                    .withString(CommonConstant.BundleKey.PRE_PAY_MONEY, orderDetailEntity?.depositAmount.toString())
                    .withString(CommonConstant.BundleKey.PRE_PAY_ORDER_TYPE, orderDetailEntity?.getOrderType().toString())
                    .withString(CommonConstant.BundleKey.ORDER_TRADE_MODEL, "RETAIL")
                    .navigation()
                finish()
            }
        }

//        binding.libOrderLayoutOfflineOrderDetailCustomServicesButton.setRepeatClickListener {
//
//        }
    }

    /**
     * 取消订单
     */
    private fun requestCancelOrderRetainInfo() {
        com.pocket.doraemon.screenHeight
        showLoading()
        if (orderCode.isNotEmpty()) {
            orderViewModel.doOrderRetainInfo(
                OrderRetainInfoRequest(
                    orderCode = orderCode,
                    type = "CANCEL_ORDER"
                )
            ).observe(this) { wrap ->
                wrap.response?.let {
                    //订单详情挽留文案
                    it.data?.let { retain ->
                        retain.showRestoreCart = false
                        dealCancelOrder(retain)
                    }
                } ?: wrap.errorResponse?.let {
                    toast(it.errorMessage)
                }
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
    private fun dealCancelOrder(retainInfo: OrderRetainInfoResponse.DataBean) {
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
     * 取消订单原因
     */
    private fun requestCancelOrderReason(retainInfo: OrderRetainInfoResponse.DataBean) {
        showLoading()
        if (orderCode.isNotEmpty()) {
            afterSaleViewModel.getRefundReasonList(
                "9"
            ).observe(this) { reasonBeans ->
                val reasonData = reasonBeans.response?.data ?: mutableListOf()

                // 订单详情挽留文案
                OrderDialogFragmentHelper.showCancelOrder2OnlineOrderDetailDialog(
                    this@OfflineOrderDetailActivity,
                    retainInfo,
                    reasonData,
                    supportFragmentManager
                ) { result ->
                    val request = OrderNewCancelRequest(
                        orderCode = orderCode,
                        reason = (result as CancelOrderModel).content,
                        restoreCart = result.isRestore
                    )

                    OrderLoadingDialogUtil.showLoadingDialog(
                        this,
                        OrderLoadingDialog.LoadingStatus.LOADING,
                        "已为您申请取消订单，请等待"
                    )
                    orderViewModel.doCancelOrder(request).observe(this) {
                        it.response?.let { response ->
                            OrderLoadingDialogUtil.showLoadingDialog(
                                this,
                                OrderLoadingDialog.LoadingStatus.SUCCESS,
                                response.message
                            )
                            requestOfflineOrderDetail()
                        } ?: it.errorResponse?.let { errorResponse ->
                            when (errorResponse.errorType) {
                                ErrorType.ORDER_WARN.code -> {
                                    OrderLoadingDialogUtil.showLoadingDialog(
                                        this,
                                        OrderLoadingDialog.LoadingStatus.WARN,
                                        errorResponse.errorMessage
                                    )
                                }

                                else -> {
                                    OrderLoadingDialogUtil.showLoadingDialog(
                                        this,
                                        OrderLoadingDialog.LoadingStatus.FAILED,
                                        errorResponse.errorMessage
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

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

}