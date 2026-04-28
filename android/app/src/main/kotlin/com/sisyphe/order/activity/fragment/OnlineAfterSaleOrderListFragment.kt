package com.sisyphe.order.activity.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.AfterSaleViewModel
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.pojo.order.request.AfterSaleOrderListRequest
import com.sisyphe.gaea.pojo.order.response.AfterSaleOrderListResponseX
import com.sisyphe.login.event.LoginResultEvent
import com.sisyphe.framework.networkAvailable
import com.sisyphe.mobile.databinding.LibOrderFragmentAfterSaleOrderListBinding
import com.sisyphe.order.fragment.adapter.OnlineAfterSaleOrderRecordListAdapter
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject

@Route(path = Router.FragmentScope.onlineAfterSaleOrderListFragment, name = "售后订单列表")
@AndroidEntryPoint
class OnlineAfterSaleOrderListFragment : Fragment() {

    @Autowired(name = CommonConstant.BundleKey.NUM)
    @JvmField
    var orderType: Int = 0

    companion object {

        /**
         * 售后中
         */
        const val PROCESSING = 2

        /**
         * 售后完成
         */
        const val SOLVED = 3

    }

    private val afterSaleViewModel: AfterSaleViewModel by viewModels()

    private var pageNum = 1

    private var binding: LibOrderFragmentAfterSaleOrderListBinding? = null

    @Inject
    lateinit var onlineAfterSaleOrderRecordListAdapter: OnlineAfterSaleOrderRecordListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibOrderFragmentAfterSaleOrderListBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initSmartRefresh()
        initFailed()

        refreshData()
    }

    private fun initSmartRefresh() {
        binding?.libOrderFragmentAfterSaleOrderListRefreshView?.setOnRefreshListener {
            refreshData()
        }

        binding?.libOrderFragmentAfterSaleOrderListRefreshView?.setOnLoadMoreListener {
            pageNum++
            loadData()
        }

        binding?.libOrderFragmentAfterSaleOrderListRecyclerView?.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = onlineAfterSaleOrderRecordListAdapter.apply {
                setType(orderType)
            }
        }
    }

    private fun getAfterSaleOrderListSuccess(response: AfterSaleOrderListResponseX) {
        val dataList = response.data.records
        if (pageNum == 1) {
            onlineAfterSaleOrderRecordListAdapter.insertData(dataList)
        } else {
            onlineAfterSaleOrderRecordListAdapter.insertDataMore(dataList)
        }

        if (response.data.hasNextPage) {
            binding?.libOrderFragmentAfterSaleOrderListRefreshView?.setEnableLoadMore(true)
        } else {
            binding?.libOrderFragmentAfterSaleOrderListRefreshView?.setEnableLoadMore(false)
        }
        onFailed(FailedView.FAILED_DEFAULT)
    }

    private fun getAfterSaleOrderListFailure() {
        onFailed(FailedView.V2_FAILED_FAIL)
        binding?.libOrderFragmentAfterSaleOrderListRefreshView?.finishRefresh()
        binding?.libOrderFragmentAfterSaleOrderListRefreshView?.finishLoadMore()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any) {
        if (event is LoginResultEvent) {
            //是否登录成功，登录成功者取用户信息保存，并通知更新用户信息
            val resultCode = event.resultCode
            if (resultCode == 0) {
                //登录成功
                refreshData()
            }
        }
    }

    override fun onDestroy() {
        binding = null
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    fun refreshData() {
        pageNum = 1
        loadData()
    }

    fun loadData() {
        binding?.libOrderNewAfterSaleNetFailed?.setFailedDataTips("您还没有相关订单")

        if (!context.networkAvailable()) {
            //没有网络
            onFailed(FailedView.FAILED_DEFAULT)
            binding?.libOrderFragmentAfterSaleOrderListRefreshView?.finishRefresh()
            binding?.libOrderFragmentAfterSaleOrderListRefreshView?.finishLoadMore()
            context?.toast("网络不可用，请稍后再试")
        } else {
            //有网
            afterSaleViewModel.doGetAfterSaleOrderList(AfterSaleOrderListRequest(afterOderStatus = orderType, pageNum = pageNum)).observe(viewLifecycleOwner) {
                val response = it.response
                if (null != response) {
                    getAfterSaleOrderListSuccess(response)
                } else {
                    getAfterSaleOrderListFailure()
                }
            }
        }

        binding?.libOrderFragmentAfterSaleOrderListRefreshView?.finishRefresh()
        binding?.libOrderFragmentAfterSaleOrderListRefreshView?.finishLoadMore()
    }

    private fun initFailed() {
        binding?.libOrderNewAfterSaleNetFailed?.setRefreshShow(false)
        binding?.libOrderNewAfterSaleNetFailed?.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                if (pageNum == 1) {
                    refreshData()
                } else {
                    loadData()
                }
            }
        })
    }

    private fun onFailed(failType: Int) {
        if (context.networkAvailable()) {
            if (onlineAfterSaleOrderRecordListAdapter.itemCount == 0) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    binding?.libOrderNewAfterSaleNetFailed?.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    binding?.libOrderNewAfterSaleNetFailed?.setFailedType(FailedView.V2_BUY_CAR)
                }
            } else {
                binding?.libOrderNewAfterSaleNetFailed?.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            context?.toast("网络不可用，请稍后再试")
            if (onlineAfterSaleOrderRecordListAdapter.itemCount == 0) {
                binding?.libOrderNewAfterSaleNetFailed?.setFailedType(FailedView.V2_NET_FAIL)
            }
        }
    }
}