package com.sisyphe.order.activity.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager.SpanSizeLookup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.SimpleItemAnimator
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.CacheWrapResponse
import com.gaea.viewModel.OrderViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.sisyphe.framework.event.OrderListFragmentEvent
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.widget.CustomGridLayoutManager
import com.sisyphe.framework.widget.GridSpacingItemDecoration
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.gaea.pojo.order.request.OrderNewListRequest
import com.sisyphe.gaea.pojo.order.request.OrderNewRequest
import com.sisyphe.gaea.pojo.order.response.OrderDetailV2lResponseX
import com.sisyphe.gaea.pojo.order.response.OrderNewListResponseX
import com.sisyphe.gaea.pojo.order.response.RecommendProductResponse
import com.sisyphe.gaea.pojo.request.RecommendProductPagingRequest
import com.sisyphe.login.event.LoginResultEvent

import com.sisyphe.framework.networkAvailable
import com.sisyphe.mobile.databinding.LibOrderFragmentOrderListBinding
import com.sisyphe.order.fragment.adapter.OnlineOrderListAdapter
import com.sisyphe.order.fragment.shopping.adapter.RecommendXAdapter
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject
import kotlin.math.roundToInt

/**
 * 线上订单列表（子页面）
 * @see [com.sisyphe.order.fragment.adapter.OnlineOrderListAdapter]
 */
@Route(path = Router.FragmentScope.onlineOrderListFragment, name = "线上订单列表（子页面）")
@AndroidEntryPoint
class OnlineOrderListFragment : Fragment() {

    @Autowired(name = CommonConstant.BundleKey.WINDOW_HEIGHT)
    @JvmField
    var windowHeight: Int = 0

    private var pageNum = 1

    private val recommendRequest by lazy { RecommendProductPagingRequest(ranPageNum(), 12) }

    companion object {

        private const val SPAN_COUNT = 3

        private val ITEM_SPACE_HORIZONTAL = 10f.roundPx()

        private val ITEM_SPACE_VERTICAL = 10f.roundPx()
    }

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    private val orderViewModel: OrderViewModel by viewModels()

    /**
     * 是否允许请求推荐数据
     * */
    private var isAllowRecommend = false

    private var binding: LibOrderFragmentOrderListBinding? = null

    @Inject
    lateinit var onlineOrderListAdapter: OnlineOrderListAdapter

    @Inject
    lateinit var recommendAdapter: RecommendXAdapter

    @Autowired(name = CommonConstant.BundleKey.POSITION)
    @JvmField
    var fragmentPage: Int = 0

    private var countPageNum = 1

    private fun ranPageNum(): Int {
        val max = 30
        val min = 1
        return (Math.random() * (max - min) + min).roundToInt()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibOrderFragmentOrderListBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding?.libOrderActivityBookSelectionListRecyclerView?.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = onlineOrderListAdapter.apply {
                setWindowHeight(windowHeight)

                setOnConfirmOrderClickListener { orderCode ->
                    orderViewModel.doConfirmOrder(OrderNewRequest(orderCode)).observe(viewLifecycleOwner) { response ->
                        response.response?.let {
                            context?.toast("确认收货成功")
                            requestRefresh()
                        }
                    }
                }

                setOnExtendReceiptTimeOrderClickListener { orderCode ->
                    orderViewModel.doExtendReceiptTimeOrder(OrderNewRequest(orderCode)).observe(viewLifecycleOwner) { response ->
                        response.response?.let {
                            context?.toast("延长收货成功")
                            requestRefresh()
                        }
                    }
                }

                setOnDeleteOrderClickListener { orderCode ->
                    orderViewModel.doDeleteOrder(OrderNewRequest(orderCode)).observe(viewLifecycleOwner) { response ->
                        response.response?.let {
                            context?.toast("删除订单成功")
                            requestRefresh()
                        }
                    }
                }

                setOnPayClickListener { orderCode ->
                    orderViewModel.doGetOrderDetailListV2(orderCode).observe(viewLifecycleOwner) { response ->
                        response.response?.let {
                            getOrderDetailSuccess(it)
                        }
                    }
                }
            }
        }

        binding?.smartRefresh?.setEnableRefresh(true)
        binding?.smartRefresh?.setOnRefreshListener {
            refreshRequestRecommend()
        }
        binding?.smartRefresh?.setOnLoadMoreListener {
            if (isAllowRecommend) {
                shoppingCartViewModel.getRecommendProductList(recommendRequest).observe(viewLifecycleOwner) {
                    val response = it.response
                    if (null != response) {
                        doRecommendPagingProductSuccess(response)
                    } else {
                        doRecommendPagingProductFailure(it.errorResponse?.errorMessage ?: ErrorType.OTHER.errorMessage)
                    }
                }
            } else {
                pageNum++
                loadDataNew()
            }
        }

        initFailed()

        loadDataNew()
        initRecommendData()
    }

    private fun loadDataNew() {
        val request = OrderNewListRequest()
        request.pageNum = pageNum
        request.pageSize = 10
        if (fragmentPage > 0) {
            request.orderStatus = fragmentPage - 1
        }
        orderViewModel.doGetOrderList(request).observe(viewLifecycleOwner) { response ->
            when (response) {
                is CacheWrapResponse.Cache -> {
                    val cacheResponse = response.cacheResponse
                    if (null != cacheResponse) {
                        getOrderListSuccess(cacheResponse)
                    }
                }

                is CacheWrapResponse.Error -> {
                    val errorResponse = response.errorResponse
                    if (null != errorResponse) {
                        getOrderListFailed(errorResponse.errorType, errorResponse.errorMessage)
                    }
                }
            }
        }
    }

    private fun refreshRequestRecommend() {
        recommendRequest.pageNum = ranPageNum()
        binding?.smartRefresh?.setNoMoreData(false)
        binding?.smartRefresh?.setEnableLoadMore(true)
        requestRefresh()
    }

    private fun initRecommendData() {
        binding?.libOrderFragmentOrderListRecRecyclerView?.apply {
            layoutManager = CustomGridLayoutManager(context, SPAN_COUNT).apply {
                spanSizeLookup = object : SpanSizeLookup() {
                    override fun getSpanSize(position: Int): Int {
                        return if (0 == position) {
                            3
                        } else {
                            1
                        }
                    }
                }
            }
            adapter = recommendAdapter
            addItemDecoration(GridSpacingItemDecoration(SPAN_COUNT, ITEM_SPACE_HORIZONTAL, ITEM_SPACE_VERTICAL, false, 1))
            (itemAnimator as SimpleItemAnimator).supportsChangeAnimations = false
        }
    }

    private fun getOrderListSuccess(response: OrderNewListResponseX) {
        if (null != binding?.smartRefresh) {
            binding?.smartRefresh?.finishRefresh()
            binding?.smartRefresh?.finishLoadMore()
        }
        val dataEntity = response.data
        if (pageNum == 1) {
            if (dataEntity.records.isNotEmpty()) {
                onlineOrderListAdapter.insert(dataEntity.records)
            } else {
                onlineOrderListAdapter.clearOldData()
            }
        } else {
            if (dataEntity.records.size > 0) {
                onlineOrderListAdapter.append(dataEntity.records)
            }
        }
        isAllowRecommend = onlineOrderListAdapter.itemCount == 0
        if (!isAllowRecommend && !dataEntity.hasNextPage) {
            binding?.smartRefresh?.setEnableLoadMore(false)
        }
        dealRecommendEmpty()
        onFailed(FailedView.FAILED_NORMAL)
    }

    private fun getOrderListFailed(errorCode: Int, errorMsg: String) {
        if (binding?.smartRefresh != null) {
            binding?.smartRefresh?.finishRefresh()
            binding?.smartRefresh?.finishLoadMore()
            if (errorCode != ErrorType.AUTHORIZATION_INVALID.code) {
                context?.toast(errorMsg)
            }
        }
        onFailed(FailedView.FAILED_NORMAL)
    }

    private fun getOrderDetailSuccess(response: OrderDetailV2lResponseX) {
        if (response.data?.orderMainInfoDTO == null) {
            return
        } else {
            var tradeAmount = "0"
            if (response.data?.orderMainInfoDTO?.tradeAmount != null) {
                tradeAmount = response.data?.orderMainInfoDTO?.tradeAmount ?: "0"
            }
            var predictIntegral = "0"
            if (response.data?.orderMainInfoDTO?.predictIntegral != null) {
                predictIntegral = response.data?.orderMainInfoDTO?.predictIntegral ?: ""
            }
            var payRemainingTime = "0"
            if (response.data?.orderMainInfoDTO?.payRemainingTime != null) {
                payRemainingTime = response.data?.orderMainInfoDTO?.payRemainingTime ?: "0"
            }
            jumpPay(
                response.data?.orderMainInfoDTO?.orderCode ?: "",
                tradeAmount,
                payRemainingTime,
                predictIntegral,
                response.data?.orderMainInfoDTO?.orderType ?: "",
                response.data?.orderMainInfoDTO?.tradeModel ?: ""
            )
        }
    }

    private fun jumpPay(payOrderCode: String, payMoney: String, payTime: String, predictIntegral: String, orderType: String, tradeModel: String) {
        ARouter.getInstance().build(Router.ActivityScope.orderPayCashierAct)
            .withString(CommonConstant.BundleKey.PRE_PAY_CODE, payOrderCode)
            .withLong(CommonConstant.BundleKey.PRE_PAY_TIME, payTime.toLong())
            .withString(CommonConstant.BundleKey.PRE_PAY_MONEY, payMoney)
            .withString(CommonConstant.BundleKey.PRE_PAY_INTEGRAL, predictIntegral)
            .withString(CommonConstant.BundleKey.PRE_PAY_ORDER_TYPE, orderType)
            .withString(CommonConstant.BundleKey.ORDER_TRADE_MODEL, tradeModel)
            .navigation()
        activity?.finish()
    }

    private fun doRecommendFixedProductSuccess(recommendProductResponse: RecommendProductResponse) {
        recommendAdapter.insert(recommendProductResponse.data.records)
    }

    private fun doRecommendPagingProductSuccess(response: RecommendProductResponse) {
        binding?.smartRefresh?.finishRefresh()
        binding?.smartRefresh?.finishLoadMore()
        recommendAdapter.append(response.data.records)
        if (response.data.pages > countPageNum) {
            //用于请求数据分页
            recommendRequest.pageNum = ++recommendRequest.pageNum
            //真实的数据分页，用于判断是否到最后一页，同时记录真实请求数据的页码
            countPageNum = ++countPageNum
        } else {
            binding?.smartRefresh?.setNoMoreData(true)
            binding?.smartRefresh?.setEnableLoadMore(false)
        }
        dealRecommendEmpty()
    }

    private fun doRecommendPagingProductFailure(errorMsg: String) {
        binding?.smartRefresh?.finishRefresh()
        binding?.smartRefresh?.finishLoadMore()
        dealRecommendEmpty()
        context?.toast(errorMsg)
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any) {
        if (event is LoginResultEvent) {
            //是否登录成功，登录成功者取用户信息保存，并通知更新用户信息
            val resultCode = event.resultCode
            if (resultCode == 0) {
                //登录成功
                requestRefresh()
            }
        } else if (event is OrderListFragmentEvent) {
            requestRefresh()
        }
    }


    //处理推荐位是否为空
    private fun dealRecommendEmpty() {
        if ((recommendAdapter?.itemCount ?: 0) > 0 && isAllowRecommend) {
            binding?.libOrderFragmentOrderListRecRecyclerView?.visibility = View.VISIBLE
        } else {
            binding?.libOrderFragmentOrderListRecRecyclerView?.visibility = View.GONE
        }
    }

    override fun onDestroy() {
        binding = null
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    private fun requestRefresh() {
        if (!context.networkAvailable()) {
            //没有网络
            binding?.smartRefresh?.finishRefresh()
            onFailed(FailedView.V2_NET_FAIL)
            context?.toast("网络不可用，请稍后再试")
        } else {
            //有网
            binding?.smartRefresh?.setEnableLoadMore(true)
            pageNum = 1
            loadDataNew()
        }
    }

    private fun initFailed() {
        binding?.libOrderActivityBookSelectionListFaile?.setRefreshShow(true)
        binding?.libOrderActivityBookSelectionListFaile?.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                requestRefresh()
            }
        })
    }

    private fun onFailed(failType: Int) {
        if (!context.networkAvailable()) {
            //没有网络
            binding?.libOrderActivityBookSelectionListFaile?.setFailedType(FailedView.V2_NET_FAIL)
            context?.toast("网络不可用，请稍后再试")
        } else {
            //有网络
            if (onlineOrderListAdapter.itemCount == 0) {
                binding?.libOrderActivityBookSelectionListFaile?.setFailedType(failType)
                //显示无数据，并且显示推荐位(只有在订单无数据是才显示推荐位)
                binding?.libOrderActivityBookSelectionListRecyclerView?.visibility = View.GONE
                shoppingCartViewModel.getFixedRecommendProductList("2").observe(viewLifecycleOwner) { response ->
                    response.response?.let {
                        doRecommendFixedProductSuccess(it)
                    }

                    shoppingCartViewModel.getRecommendProductList(recommendRequest).observe(viewLifecycleOwner) { response ->
                        response?.response?.let {
                            doRecommendPagingProductSuccess(it)
                        } ?: response?.errorResponse?.let {
                            doRecommendPagingProductFailure(it.errorMessage)
                        }
                    }
                }
            } else {
                binding?.libOrderActivityBookSelectionListRecyclerView?.visibility = View.VISIBLE
                binding?.libOrderFragmentOrderListRecRecyclerView?.visibility = View.GONE
                binding?.libOrderActivityBookSelectionListFaile?.setFailedType(FailedView.FAILED_NORMAL)
            }
        }
    }
}