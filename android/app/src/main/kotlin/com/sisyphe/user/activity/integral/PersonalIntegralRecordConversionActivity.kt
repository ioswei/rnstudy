package com.sisyphe.user.activity.integral

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.animation.Animation
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.OrderViewModel
import com.scwang.smart.refresh.layout.api.RefreshLayout
import com.scwang.smart.refresh.layout.listener.OnRefreshLoadMoreListener

import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.event.IntegralOrderDeleteEvent
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.NormalTitleView
import com.sisyphe.framework.view.SisypheFragmentDialog
import com.sisyphe.framework.view.showNormalDialog
import com.sisyphe.framework.viewModel.UserViewModel
import com.sisyphe.gaea.entity.DeliveryDetailsRunningWaterEntity
import com.sisyphe.gaea.entity.LogisticsEntity
import com.sisyphe.gaea.entity.OrderProductEntity
import com.sisyphe.gaea.pojo.order.request.OrderNewRequest
import com.sisyphe.gaea.pojo.order.response.OrderDetailV2lResponseX
import com.sisyphe.gaea.pojo.user.bean.UserIntegralRecordConversionBean
import com.sisyphe.gaea.pojo.user.request.UserIntegralRecordConversionRequest
import com.sisyphe.im.SisypheRobotUtil

import com.sisyphe.framework.networkAvailable
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.sisyphe.user.activity.integral.adapter.PersonalIntegralRecordConversionAdapter
import com.sisyphe.mobile.databinding.LibUserActivityPersonalIntegralRecordConversionBinding
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject

/**
 * 积分兑换记录
 */
@Route(path = Router.ActivityScope.vipIntegralRecordConversion, name = "兑换记录")
@AndroidEntryPoint
class PersonalIntegralRecordConversionActivity : AppCompatActivity() {

    private lateinit var mainBinding: LibUserActivityPersonalIntegralRecordConversionBinding

    @Inject
    lateinit var userViewModel: UserViewModel

    private val orderViewModel: OrderViewModel by viewModels()

    @Autowired(name = CommonConstant.BundleKey.INTEGRAL_MY_VAL)
    @JvmField
    var validAmount = 0.0

    /**
     * 当前请求数据请求页码
     */
    private var currentRequestPageNum = 1

    /**
     * 当前请求数据响应页码
     */
    private var currentResultPageNum = 1

    private val mAdapter by lazy {
        PersonalIntegralRecordConversionAdapter(object : PersonalIntegralRecordConversionAdapter.ClickListener {

            override fun onLogisticsDetail(orderCode: String) {
                requestOrderDetail(orderCode)
            }

            override fun onConfirmReceipt(orderCode: String) {
                showConfirmReceiptDialog(orderCode)
            }

            override fun onDel(orderCode: String) {
                dialogConfirm2Del(orderCode)
            }
        })
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainBinding = LibUserActivityPersonalIntegralRecordConversionBinding.inflate(layoutInflater)
        setContentView(mainBinding.root)
        EventBus.getDefault().register(this)
        setStatusBarColor(android.R.color.transparent)
        statusBarLightModeFullScreen()
        ARouter.getInstance().inject(this)

        initTitle()
        initRecyclerView()
        loading(true)
        requestRefresh()
        initFailed()
        onFailed(FailedView.FAILED_DEFAULT)
    }

    private fun initTitle() {
        mainBinding.libUserPersonalIntegralRecordConversionTitle.apply {
            setStateBarVisible(View.VISIBLE)
            setBgColor(Color.parseColor("#FFFFFF"))
            setTitleContent(
                contentStr = "兑换记录",
                contentColor = Color.parseColor("#000000"),
                fontSize = 18f
            )
            setTitleRightImg(
                ResourcesCompat.getDrawable(
                    resources,
                    R.drawable.lib_user_home_ic_tool_customer,
                    null
                )
            )
            setClickBlock {
                when (it) {
                    NormalTitleView.CLICK_LEFT -> finish()
                    NormalTitleView.CLICK_RIGHT -> jumpCustomer()
                }
            }
        }
    }

    private fun initRecyclerView() {
        mainBinding.libUserPersonalIntegralRecordConversionRecyclerView.apply {
            val layoutManager = LinearLayoutManager(context)
            layoutManager.orientation = LinearLayoutManager.VERTICAL
            this.layoutManager = layoutManager
            mAdapter.setMyIntegralNum(validAmount)
            adapter = mAdapter
        }

        mainBinding.libUserPersonalIntegralRecordConversionSmartRefresh.setOnRefreshLoadMoreListener(
            object : OnRefreshLoadMoreListener {
                override fun onRefresh(refreshLayout: RefreshLayout) {
                    requestRefresh()
                }


                override fun onLoadMore(refreshLayout: RefreshLayout) {
                    requestIntegralRecordConversion()
                }

            })
    }

    /**
     * 删除指定兑换记录
     */
    private fun dialogConfirm2Del(orderCode: String) {

        SisypheFragmentDialog(
            null,
            layoutRes = R.layout.lib_user_dialog_integral_conversion_notify,
            isCanceledOnTouchOutside = true
        ) { _, view, dialogFragment ->
            view.findViewById<TextView>(R.id.lib_user_dialog_integral_conversion_notify_notify_alert).text = String.format("%s", "确定删除")
            view.findViewById<TextView>(R.id.lib_user_dialog_integral_conversion_notify_notify).text = String.format("%s", "确定删除该兑换记录？删除后不可找回哦～")
            view.findViewById<TextView>(R.id.lib_user_dialog_integral_conversion_notify_btn_cancel)
                .setRepeatClickListener {
                    dialogFragment.dismiss()
                }
            view.findViewById<TextView>(R.id.lib_user_dialog_integral_conversion_notify_btn_commit)
                .setRepeatClickListener {
                    // 确定删除
                    requestIntegralOrder(orderCode)
                    dialogFragment.dismiss()
                }
        }.apply {
            open(supportFragmentManager)
        }
    }

    /**
     * 兑换记录
     */
    private fun requestIntegralRecordConversion() {
        userViewModel.requestIntegralRecordConversion(
            UserIntegralRecordConversionRequest(
                pageNum = currentRequestPageNum,
                pageSize = 10
            )
        ).observe(this) {
            loading(false)
            val response = it.response
            if (null != response) {
                val recordConversionBean = response.data
                currentResultPageNum = response.data?.current ?: currentRequestPageNum

                val integralOrderBeans = recordConversionBean?.records
                integralOrderBeans?.let { orderBeans ->
                    if (currentResultPageNum == 1) {
                        mAdapter.addAllData(orderBeans)
                    } else {
                        mAdapter.addItemData(orderBeans)
                    }
                }
            } else {
                //加载失败
                toast("加载失败...")
            }

            if (it.response != null && mAdapter.itemCount == 0) {
                onFailed(FailedView.V2_NO_DATA)
            } else if (it.errorResponse != null) {
                if (401 == it.errorResponse?.errorType) {
                    toast("登录失效")
                } else if (mAdapter.itemCount == 0) {
                    onFailed(FailedView.V2_FAILED_FAIL)
                }
            }
            //加载完成，结束加载动画
            mainBinding.libUserPersonalIntegralRecordConversionSmartRefresh.finishRefresh()
            mainBinding.libUserPersonalIntegralRecordConversionSmartRefresh.finishLoadMore()

            dealLoadPageNum(response?.data)
        }
    }

    /**
     * 查询订单详情，向物流详情提供数据
     */
    private fun requestOrderDetail(orderCode: String) {
        loading(true)
        orderViewModel.doGetOrderDetailListV2(orderCode).observe(this) {
            val orderDetailBean = it.response?.data
            orderDetailBean?.let { _orderDetailBean -> dealData(_orderDetailBean) }
            loading(false)
            if (orderDetailBean != null) {
                ARouter.getInstance()
                    .build(Router.ActivityScope.orderLogisticsDetailNew)
                    .withParcelable(CommonConstant.BundleKey.ORDER_DETAIL_ENTITY, orderDetailBean)
                    .withString(CommonConstant.BundleKey.DATA, "")
                    .withInt(CommonConstant.BundleKey.NUM, 0)
                    .navigation()
            } else {
                val notifyMessage = if (it.response != null) {
                    it.response?.message
                } else {
                    it.errorResponse?.errorMessage
                }
                if (!notifyMessage.isNullOrEmpty()) {
                    toast(notifyMessage)
                }
            }
        }
    }

    /**
     * 确认收货
     */
    private fun requestConfirmReceiptOrder(orderCode: String) {
        val request = OrderNewRequest()
        request.orderCode = orderCode
        orderViewModel.doConfirmOrder(request).observe(this) {
            val response = it.response
            if (null != response) {
                toast("确认收货成功")
                // 确认收货，刷新列表
                requestRefresh()
            }
        }
    }

    /**
     * 删除订单
     */
    private fun requestIntegralOrder(orderCode: String) {
        orderViewModel.doDeleteOrder(OrderNewRequest(orderCode = orderCode))
            .observe(this) { wrapResponse ->
                val successResponse = wrapResponse.response
                val errorResponse = wrapResponse.errorResponse
                if (null != successResponse) {
                    requestRefresh()
                } else if (errorResponse != null) {
                    val notifyMessage = errorResponse.errorMessage.ifEmpty {
                        "删除失败"
                    }
                    toast(notifyMessage)
                }
            }
    }

    /**
     * 确认收货
     */
    private fun showConfirmReceiptDialog(orderCode: String) {
        showNormalDialog(
            contentStr = "确认收货？",
            cancelStr = "取消",
            confirmStr = "确定",
            mFragmentManager = supportFragmentManager
        ) {
            if (it) {
                // 确定收货
                requestConfirmReceiptOrder(orderCode)
            }
        }
    }

    /**
     * 处理分页
     */
    private fun dealLoadPageNum(recordConversionBean: UserIntegralRecordConversionBean?) {
        val totalPages = recordConversionBean?.pages

        //判断是否最后一页
        currentRequestPageNum = if (currentResultPageNum == totalPages) {
            currentResultPageNum
        } else {
            currentResultPageNum + 1
        }
        if (currentResultPageNum == totalPages || totalPages == 0) {
            //最后一页
            mainBinding.libUserPersonalIntegralRecordConversionSmartRefresh.finishLoadMoreWithNoMoreData()
        } else {
            mainBinding.libUserPersonalIntegralRecordConversionSmartRefresh.setNoMoreData(false)
        }
    }

    /**
     * 跳转我的客服
     * */
    private fun jumpCustomer() {
        SisypheRobotUtil().initSisypheRobot(this, SisypheRobotUtil.ENTER_PERSONAL, "")
    }

    /**
     * App下单信息+出货详细信息流+物流包裹跟踪信息
     */
    private fun dealData(dataResponse: OrderDetailV2lResponseX.DataBean) {
        val orderDetailAllList: MutableMap<String, OrderProductEntity?> = mutableMapOf()
        val orderDetailAllLogistics: MutableMap<String, LogisticsEntity?> = mutableMapOf()
        dataResponse.orderDetailV2DTOList?.forEach { orderProduct ->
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
        dataResponse.orderLogisticsV2DTOS.forEach { logistics ->
            orderDetailAllLogistics[logistics.distributionCode] = logistics
        }
        dataResponse.appOrderDeliveryDetailsDTOS.forEach { appOrderDeliveryDetailsEntity ->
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
        val mLogisticsTrackingDetails: MutableMap<String, MutableList<DeliveryDetailsRunningWaterEntity>> =
            mutableMapOf()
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

    /**
     * @param isLoading：true 加载动画，false：取消动画
     */
    private fun loading(isLoading: Boolean) {
        if (isLoading) {
            mainBinding.libUserPersonalIntegralRecordConversionLoading.visibility = View.VISIBLE
            mainBinding.libUserPersonalIntegralRecordConversionLoading.setAnimation("book_flipping_green.json")
            mainBinding.libUserPersonalIntegralRecordConversionLoading.repeatCount =
                Animation.INFINITE
            mainBinding.libUserPersonalIntegralRecordConversionLoading.playAnimation()
        } else {
            mainBinding.libUserPersonalIntegralRecordConversionLoading.pauseAnimation()
            mainBinding.libUserPersonalIntegralRecordConversionLoading.visibility = View.GONE
        }
    }

    private fun initFailed() {
        val drawable =
            ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_v2_no_integral, null)
        mainBinding.libUserPersonalIntegralRecordConversionFaile.setFailedDataIco(drawable)
        mainBinding.libUserPersonalIntegralRecordConversionFaile.setFailedDataTips("暂无积分兑换记录")
        mainBinding.libUserPersonalIntegralRecordConversionFaile.setRefreshShow(true)
        mainBinding.libUserPersonalIntegralRecordConversionFaile.setOnRefreshClickListener(object :
            FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                mainBinding.libUserPersonalIntegralRecordConversionSmartRefresh.autoRefresh()
            }
        })
        onFailed(FailedView.FAILED_NORMAL)
    }

    private fun requestRefresh() {
        if (!this.networkAvailable()) {
            //没有网络
            mainBinding.libUserPersonalIntegralRecordConversionSmartRefresh.finishRefresh()
            onFailed(FailedView.FAILED_DEFAULT)
            toast("网络不可用，请稍后再试")
        } else {//有网
            currentRequestPageNum = 1
            currentResultPageNum = 1
            requestIntegralRecordConversion()
        }
    }

    private fun onFailed(failType: Int) {
        if (!this.networkAvailable()) {
            /*没有网络*/
            mainBinding.libUserPersonalIntegralRecordConversionFaile.setFailedType(FailedView.V2_NET_FAIL)
            loading(false)
            toast("网络不可用，请稍后再试")
        } else {
            /*有网络*/
            if (mAdapter.itemCount == 0) {
                mainBinding.libUserPersonalIntegralRecordConversionFaile.setFailedType(failType)
            } else {
                mainBinding.libUserPersonalIntegralRecordConversionFaile.setFailedType(FailedView.FAILED_NORMAL)
            }
        }
    }


    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        when (event) {
            is IntegralOrderDeleteEvent -> {
                var orderCode = event.orderCode
                mAdapter.removeItem(orderCode)

            }
        }
    }


    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }
}