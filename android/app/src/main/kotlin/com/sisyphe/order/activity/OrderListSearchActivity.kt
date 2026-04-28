package com.sisyphe.order.activity

import android.os.Bundle
import android.text.TextUtils
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.OrderViewModel
import com.poseidon.Poseidon

import com.sisyphe.framework.dismissLoading
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.showLoading
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.*
import com.sisyphe.framework.view.adapter.NewTagAdapter
import com.sisyphe.gaea.pojo.order.request.OrderNewListRequest
import com.sisyphe.gaea.pojo.order.request.OrderNewRequest
import com.sisyphe.gaea.pojo.order.response.OfflineOrderProductEntity

import com.sisyphe.framework.networkAvailable
import com.sisyphe.order.activity.dialog.OfflineOrderCodeDialog
import com.sisyphe.order.activity.dialog.OfflineOrderDeliveryCodeDialog
import com.sisyphe.mobile.databinding.LibOrderActivityOrderSearchBinding
import com.sisyphe.order.fragment.adapter.OfflineOrderListAdapter
import com.sisyphe.order.fragment.adapter.OnlineOrderListAdapter
import com.sisyphe.order.widget.dialog.PayDialogFragmentHelper
import com.sisyphe.toolkit.*
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 订单搜索
 */
@Route(path = Router.ActivityScope.orderListSearchActivity, name = "订单列表搜索")
@AndroidEntryPoint
class OrderListSearchActivity : AppCompatActivity() {

    private lateinit var binding: LibOrderActivityOrderSearchBinding

    /**
     * 搜索历史
     */
    private var searchHistories = arrayListOf<String>()

    private lateinit var historyAdapter: NewTagAdapter

    /**
     * 线下订单翻页页码
     */
    private var offlinePageNum = 1

    /**
     * 线上订单翻页页码
     */
    private var onlinePageNum = 1

    /**
     * 搜索内容
     */
    private var searchContent = ""

    private val orderViewModel: OrderViewModel by viewModels()

    /**
     * 默认图标收缩向下
     */
    private var isDown = true

    private val titleList by lazy { mutableListOf("线上订单", "线下订单") }

    /**
     * 线上订单列表
     */
    @Inject
    lateinit var onlineOrderListAdapter: OnlineOrderListAdapter

    /**
     * 线下订单列表
     */
    @Inject
    lateinit var offlineOrderListAdapter: OfflineOrderListAdapter

    @Autowired(name = CommonConstant.BundleKey.POSITION)
    @JvmField
    var currentOrderPosition: OrderListActivity.OrderPosition = OrderListActivity.OrderPosition.ONLINE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibOrderActivityOrderSearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()

        ARouter.getInstance().inject(this)

        initHistory()

        binding.libOrderIvClearHistory.setOnClickListener {
            clearHistory()
        }

        with(binding.libOrderActivityOrderSearchTitle) {
            setClickBlock { type, content ->
                when (type) {
                    SearchTitleXView.CLICK_BACK -> {
                        finish()
                    }

                    SearchTitleXView.CLICK_SEARCH -> {
                        setSearchStr(content)
                        if (currentOrderPosition == OrderListActivity.OrderPosition.ONLINE) {
                            searchOnlineOrderList()
                        } else {
                            searchOfflineOrderList()
                        }
                    }

                    SearchTitleXView.INPUT_CONTENT -> {
                        if (content.isEmpty()) {
                            setHistoryView(false)
                            getSearchHistory()
                        }
                    }
                }
            }
            setHintStr("商品名/订单号")
            setContentTextSize()
            setContentStr("", true)
        }

        initTabLayout()

        initRecyclerView()

        offlineOrderListAdapter.setOnOrderCodeClick { orderEntity, type ->
            when (type) {
                OfflineOrderProductEntity.ButtonType.PAY -> {
                    //线下订单 跳转收银台
                    ARouter.getInstance().build(Router.ActivityScope.orderPayCashierAct)
                        .withString(CommonConstant.BundleKey.PRE_PAY_CODE, orderEntity.orderCode)
                        .withLong(CommonConstant.BundleKey.PRE_PAY_TIME, orderEntity.payRemainingTime)
                        .withString(CommonConstant.BundleKey.PRE_PAY_MONEY, orderEntity.depositAmount.toString())
                        .withString(CommonConstant.BundleKey.PRE_PAY_ORDER_TYPE, "PRE_SALE_SELF_PICKUP")
                        .withString(CommonConstant.BundleKey.ORDER_TRADE_MODEL, "RETAIL")
                        .navigation()
                }

                OfflineOrderProductEntity.ButtonType.DELIVERY_CODE -> {
                    //弹提货码弹窗
                    OfflineOrderDeliveryCodeDialog(deliveryCode = orderEntity.selfPickupFetchNumber, orderCodeExplain = orderEntity.selfPickupFetchNumberShowMark).open(supportFragmentManager)
                }

                OfflineOrderProductEntity.ButtonType.ORDER_CODE -> {
                    OfflineOrderCodeDialog(orderCode = orderEntity.orderCode, orderCodeExplain = orderEntity.orderCodeShowMark).open(supportFragmentManager)
                }

                else -> {}
            }
        }

        binding.libOrderActivityOrderSearchRefreshView.setEnableRefresh(false)

//        onFailed(FailedView.V2_DEFAULT_LOADING)
    }

    /**
     * 搜索线上订单列表
     */
    private fun searchOnlineOrderList() {
        setHistoryView(true)
        orderViewModel.doGetOrderList(OrderNewListRequest(pageNum = onlinePageNum, keyWord = searchContent)).observe(this) { response ->
            response?.cacheResponse?.let {
                val orderList = it.data.records
                if (1 == onlinePageNum) {
                    onlineOrderListAdapter.insert(orderList)
                } else {
                    onlineOrderListAdapter.append(orderList)
                }
                binding.libOrderActivityOrderSearchRecyclerView.adapter = onlineOrderListAdapter

                binding.libOrderActivityOrderSearchRefreshView.finishRefresh()
                binding.libOrderActivityOrderSearchRefreshView.finishLoadMore()

                if (it.data.hasNextPage) {
                    onlinePageNum++
                    binding.libOrderActivityOrderSearchRefreshView.setEnableLoadMore(true)
                } else {
                    onlinePageNum = 1
                    binding.libOrderActivityOrderSearchRefreshView.setEnableLoadMore(false)
                }
            } ?: response.errorResponse?.let {
//                onFailed(FailedView.V2_FAILED_FAIL)
            }
        }
    }

    /**
     * 搜索线下订单列表
     */
    private fun searchOfflineOrderList() {
        setHistoryView(true)
        orderViewModel.searchOfflineOrderList(offlinePageNum, 10, searchContent).observe(this) { response ->
            response.response?.let {
                val orderList = it.data.records
                if (1 == offlinePageNum) {
                    offlineOrderListAdapter.insert(orderList)
                } else {
                    offlineOrderListAdapter.append(orderList)
                }
                binding.libOrderActivityOrderSearchRecyclerView.adapter = offlineOrderListAdapter

                binding.libOrderActivityOrderSearchRefreshView.finishRefresh()
                binding.libOrderActivityOrderSearchRefreshView.finishLoadMore()

                if (it.data.hasNextPage) {
                    offlinePageNum++
                    binding.libOrderActivityOrderSearchRefreshView.setEnableLoadMore(true)
                } else {
                    offlinePageNum = 1
                    binding.libOrderActivityOrderSearchRefreshView.setEnableLoadMore(false)
                }
            } ?: response.errorResponse?.let {
//                onFailed(FailedView.V2_FAILED_FAIL)
            }
        }
    }

    private fun initTabLayout() {
        binding.libOrderActivityOrderSearchTabLayout.visibility = View.GONE
        initMagicIndicator(
            this,
            binding.libOrderActivityOrderSearchTabLayout,
            titleList,
            null,
            indicatorStyle = CommonTabAdapter.INDICATOR_STYLE_TEN,
            selectTextSize = 16f,
            unSelectTextSize = 16f
        ) {
            when (it) {
                0 -> {
                    searchOnlineOrderList()
                    currentOrderPosition = OrderListActivity.OrderPosition.ONLINE
                }

                1 -> {
                    searchOfflineOrderList()
                    currentOrderPosition = OrderListActivity.OrderPosition.OFFLINE
                }
            }
        }

        if (currentOrderPosition == OrderListActivity.OrderPosition.ONLINE) {
            binding.libOrderActivityOrderSearchTabLayout.onPageSelected(0)
            binding.libOrderActivityOrderSearchTabLayout.onPageScrolled(0, 0f, 0)
        } else {
            binding.libOrderActivityOrderSearchTabLayout.onPageSelected(1)
            binding.libOrderActivityOrderSearchTabLayout.onPageScrolled(1, 0f, 0)
        }
    }

    private fun onFailed(failType: Int) {
        if (!this.networkAvailable()) {
            binding.libOrderActivityOrderSearchFailureView.setFailedType(FailedView.V2_NET_FAIL)
            binding.libOrderActivityOrderSearchRefreshView.visibility = View.GONE
            binding.libOrderActivityOrderSearchTabLayout.visibility = View.GONE
            toast("网络不可用，请稍后再试")
        } else {
            //有网络
            if (binding.libOrderActivityOrderSearchRecyclerView.adapter?.itemCount == 0) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    binding.libOrderActivityOrderSearchFailureView.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    binding.libOrderActivityOrderSearchFailureView.setFailedType(FailedView.V2_BUY_CAR)
                    binding.libOrderActivityOrderSearchFailureView.setFailedDataTips("您还没有相关订单")
                }

                binding.libOrderActivityOrderSearchRefreshView.visibility = View.GONE
                binding.libOrderActivityOrderSearchTabLayout.visibility = View.GONE
            } else {
                binding.libOrderActivityOrderSearchFailureView.setFailedType(FailedView.FAILED_NORMAL)

                binding.libOrderActivityOrderSearchRefreshView.visibility = View.VISIBLE
                binding.libOrderActivityOrderSearchTabLayout.visibility = View.VISIBLE
            }
        }
    }

    private fun initRecyclerView() {
        binding.libOrderActivityOrderSearchRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
        }

        onlineOrderListAdapter.apply {
            setWindowHeight(binding.root.measuredHeight)

            setOnConfirmOrderClickListener { orderCode ->
                orderViewModel.doConfirmOrder(OrderNewRequest(orderCode)).observe(this@OrderListSearchActivity) { response ->
                    response.response?.let {
                        searchOnlineOrderList()
                        toast("确认收货成功")
                    } ?: response.errorResponse?.let {
                        toast(it.errorMessage)
                    }
                }
            }

            setOnExtendReceiptTimeOrderClickListener { orderCode ->
                orderViewModel.doExtendReceiptTimeOrder(OrderNewRequest(orderCode)).observe(this@OrderListSearchActivity) { response ->
                    response.response?.let {
                        searchOnlineOrderList()
                        toast("延长收货成功")
                    } ?: response.errorResponse?.let {
                        toast(it.errorMessage)
                    }
                }
            }

            setOnDeleteOrderClickListener { orderCode ->
                orderViewModel.doDeleteOrder(OrderNewRequest(orderCode)).observe(this@OrderListSearchActivity) { response ->
                    response.response?.let {
                        searchOnlineOrderList()
                        toast("删除订单成功")
                    } ?: response.errorResponse?.let {
                        toast(it.errorMessage)
                    }
                }
            }

            setOnPayClickListener { orderCode ->
                showLoading()
                orderViewModel.doGetOrderDetailListV2(orderCode).observe(this@OrderListSearchActivity) { response ->
                    response.response?.let {
                        showPayDialog(
                            it.data?.orderMainInfoDTO?.orderCode ?: "",
                            BigDecimalUtils.formatPrice(it.data?.orderMainInfoDTO?.tradeAmount.toString()),
                            it.data?.orderMainInfoDTO?.predictIntegral.toString(),
                            it.data?.orderMainInfoDTO?.payRemainingTime?.toLong() ?: 0,
                            it.data?.orderMainInfoDTO?.systemCancelDuration?.toLong() ?: 0
                        )
                    } ?: response.errorResponse?.let {
                        toast(it.errorMessage)
                    }
                    dismissLoading()
                }
            }
        }
    }

    /**
     * 初始化历史记录
     */
    private fun initHistory() {
        setHistoryView(false)

        historyAdapter = NewTagAdapter(
            context = this,
            arrayListOf(),
            layout = binding.libOrderTflHistory
        )
        with(binding.libOrderTflHistory) {
            setAdapter(historyAdapter)
            setOnTagClickListener(object : NewTagFlowLayout.OnTagClickListener {
                override fun onTagClick(
                    view: View?,
                    position: Int,
                    parent: NewTagFlowLayout
                ): Boolean {
                    if (position == historyAdapter.arrayList.size) {
                        isDown = !isDown
                        //设置值
                        setDown(isDown)
                    } else {
                        val keyWord = historyAdapter.arrayList[position]
                        if (keyWord.isNotEmpty()) {
                            clickSearchHistory(position)
                        }
                    }
                    historyAdapter.notifyDataChanged()
                    return true
                }
            })
        }

        getSearchHistory()

        setNoHistoryView()
    }

    /**
     * 获取搜索历史
     */
    private fun getSearchHistory() {
        val searchHistoryStr = Poseidon.getString(CommonConstant.SpKey.ORDER_SEARCH_HISTORY)
        if (searchHistoryStr.isNotEmpty()) {
            searchHistories.clear()
            searchHistories.addAll(searchHistoryStr.split(",").toMutableList())
        }
        historyAdapter.arrayList.clear()
        searchHistories.forEach { searchHistoryEntity ->
            historyAdapter.arrayList.add(searchHistoryEntity)
        }
        historyAdapter.notifyDataChanged()
    }

    private fun clickSearchHistory(position: Int) {
        setSearchStr(searchHistories[position])
        binding.libOrderActivityOrderSearchTitle.setContentStr(searchContent, false)
        if (currentOrderPosition == OrderListActivity.OrderPosition.ONLINE) {
            searchOnlineOrderList()
        } else {
            searchOfflineOrderList()
        }
    }

    private fun showPayDialog(orderCode: String, price: String, integral: String, prePayTime: Long, systemCancelDuration: Long) {
        PayDialogFragmentHelper.showPay(
            supportFragmentManager,
            orderCode,
            price,
            integral,
            prePayTime,
            systemCancelDuration,
            true,
            null
        )
    }

    private fun setSearchStr(content: String) {
        searchContent = content
        addHistory(searchContent)
    }

    /**
     * 添加搜索历史
     */
    private fun addHistory(str: String) {
        searchHistories.add(0, str)
        val history = searchHistories.distinct()
        searchHistories.clear()
        searchHistories.addAll(history)
        if (searchHistories.size > 10) {
            searchHistories.removeAt(searchHistories.size - 1)
            addHistory(str)
        }
        var searchStr = ""
        searchHistories.forEach {
            searchStr += "$it,"
        }
        if (!TextUtils.isEmpty(searchStr)) {
            Poseidon.putString(
                CommonConstant.SpKey.ORDER_SEARCH_HISTORY,
                searchStr.substring(0, searchStr.length - 1)
            )
        }
        historyAdapter.notifyDataChanged()
        setNoHistoryView()
    }

    private fun clearHistory() {
        Poseidon.putString(CommonConstant.SpKey.ORDER_SEARCH_HISTORY, "")
        searchHistories.clear()
        historyAdapter.notifyDataChanged()
        setNoHistoryView()
    }

    private fun setHistoryView(isStartSearch: Boolean) {
        if (isStartSearch) {
            binding.libOrderActivityOrderSearchTitle.setBackState(false)
            binding.libOrderActivityOrderSearchHistoryView.visibility = View.GONE
            binding.libOrderActivityOrderSearchTabLayout.visibility = View.VISIBLE
            binding.libOrderActivityOrderSearchRefreshView.visibility = View.VISIBLE
        } else {
            binding.libOrderActivityOrderSearchTitle.setBackState(false)
            binding.libOrderActivityOrderSearchHistoryView.visibility = View.VISIBLE
            binding.libOrderActivityOrderSearchTabLayout.visibility = View.GONE
            binding.libOrderActivityOrderSearchRefreshView.visibility = View.GONE
        }
    }

    private fun setNoHistoryView() {
        binding.libOrderClHistoryTitle.visibility = if (searchHistories.size > 0) View.VISIBLE else View.GONE
        binding.libOrderTflHistory.visibility = if (searchHistories.size > 0) View.VISIBLE else View.GONE
    }
}