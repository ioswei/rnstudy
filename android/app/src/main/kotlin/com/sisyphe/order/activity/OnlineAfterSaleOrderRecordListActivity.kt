package com.sisyphe.order.activity

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.AfterSaleViewModel

import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.gaea.pojo.order.request.AfterSaleOrderListRequest
import com.sisyphe.gaea.pojo.order.response.AfterSaleOrderListResponseX
import com.sisyphe.login.event.LoginResultEvent

import com.sisyphe.framework.networkAvailable
import com.sisyphe.mobile.databinding.LibOrderActivityAfterSaleOrderListBinding
import com.sisyphe.order.fragment.adapter.OnlineAfterSaleOrderRecordListAdapter
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject

/**
 * 线上订单售后记录
 */
@Route(path = Router.ActivityScope.onlineAfterSaleOrderRecordList, name = "线上订单售后记录")
@AndroidEntryPoint
class OnlineAfterSaleOrderRecordListActivity : AppCompatActivity() {

    private val afterSaleViewModel: AfterSaleViewModel by viewModels()

    @Inject
    lateinit var onlineAfterSaleOrderRecordListAdapter: OnlineAfterSaleOrderRecordListAdapter

    private var pageNum = 1

    @Autowired(name = CommonConstant.BundleKey.ORDERNO)
    @JvmField
    var orderNo: String? = null

    private var isRefresh = false

    lateinit var binding: LibOrderActivityAfterSaleOrderListBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibOrderActivityAfterSaleOrderListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()

        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)

        binding.libOrderActivityAfterSaleOrderDetailNavBack.setOnClickListener { onBackPressed() }
        binding.libOrderActivityAfterSaleOrderDetailLinkMm.visibility = View.GONE

        with(binding.libOrderFragmentAfterSaleOrderListRecyclerView) {
            layoutManager = androidx.recyclerview.widget.LinearLayoutManager(context)
            adapter = onlineAfterSaleOrderRecordListAdapter
        }

        binding.libOrderFragmentAfterSaleOrderListRefreshView.setOnRefreshListener {
            pageNum = 1
            orderNo?.let { orderNo ->
                afterSaleViewModel.doGetAfterSaleOrderList(AfterSaleOrderListRequest(pageNum = pageNum, sourceOrderCode = orderNo)).observe(this) {
                    val response = it.response
                    if (null != response) {
                        getAfterSaleOrderListSuccess(response)
                    } else {
                        getAfterSaleOrderListFailure(it.errorResponse?.errorMessage ?: ErrorType.OTHER.errorMessage)
                    }

                    binding.libOrderFragmentAfterSaleOrderListRefreshView.finishRefresh()
                }
            }

            binding.libOrderFragmentAfterSaleOrderListRefreshView.setEnableLoadMore(true)
        }

        binding.libOrderFragmentAfterSaleOrderListRefreshView.setOnLoadMoreListener {
            orderNo?.let { orderNo ->
                afterSaleViewModel.doGetAfterSaleOrderList(AfterSaleOrderListRequest(pageNum = pageNum, sourceOrderCode = orderNo)).observe(this) {
                    val response = it.response
                    if (null != response) {
                        getAfterSaleOrderListSuccess(response)
                    } else {
                        getAfterSaleOrderListFailure(it.errorResponse?.errorMessage ?: ErrorType.OTHER.errorMessage)
                    }

                    binding.libOrderFragmentAfterSaleOrderListRefreshView.finishLoadMore()
                }
            }
        }

        initFailed()
        onFailed(FailedView.FAILED_DEFAULT)
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        isRefresh = true
        pageNum = 1
        orderNo?.let { orderNo ->
            afterSaleViewModel.doGetAfterSaleOrderList(AfterSaleOrderListRequest(pageNum = pageNum, sourceOrderCode = orderNo)).observe(this) {
                val response = it.response
                if (null != response) {
                    getAfterSaleOrderListSuccess(response)
                } else {
                    getAfterSaleOrderListFailure(it.errorResponse?.errorMessage ?: ErrorType.OTHER.errorMessage)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        EventBus.getDefault().unregister(this)
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: LoginResultEvent) {
        //是否登录成功，登录成功者取用户信息保存，并通知更新用户信息
        val resultCode = event.resultCode
        if (resultCode == 0) {
            loadData()
        }
    }

    private fun getAfterSaleOrderListSuccess(response: AfterSaleOrderListResponseX) {
        val dataList = response.data.records
        if (dataList.isNotEmpty()) {
            if (pageNum == 1) {
                onlineAfterSaleOrderRecordListAdapter.insertData(dataList)
            } else {
                onlineAfterSaleOrderRecordListAdapter.insertDataMore(dataList)
            }
        }

        if (response.data.hasNextPage) {
            pageNum++
            binding.libOrderFragmentAfterSaleOrderListRefreshView.setEnableLoadMore(true)
        } else {
            binding.libOrderFragmentAfterSaleOrderListRefreshView.setEnableLoadMore(false)
        }
        onFailed(FailedView.FAILED_DEFAULT)
    }

    private fun getAfterSaleOrderListFailure(errorMsg: String) {
        toast(errorMsg)
        binding.libOrderFragmentAfterSaleOrderListRefreshView.finishRefresh()
        binding.libOrderFragmentAfterSaleOrderListRefreshView.finishLoadMore()
        onFailed(FailedView.FAILED_FAIL)
    }

    private fun initFailed() {
        binding.libOrderFragmentAfterSaleOrderListFaile.setRefreshShow(true)
        binding.libOrderFragmentAfterSaleOrderListFaile.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                loadData()
            }
        })
    }

    private fun onFailed(failType: Int) {
        if (!this.networkAvailable()) {
            //没有网络
            binding.libOrderFragmentAfterSaleOrderListFaile.setFailedType(FailedView.FAILED_NET)
            binding.libOrderFragmentAfterSaleOrderListRecyclerView.visibility = View.GONE
            toast("网络不可用，请稍后再试")
        } else {
            //有网络
            if (onlineAfterSaleOrderRecordListAdapter.itemCount == 0) {
                if (failType == FailedView.FAILED_FAIL) {
                    binding.libOrderFragmentAfterSaleOrderListFaile.setFailedType(FailedView.FAILED_FAIL)
                } else {
                    binding.libOrderFragmentAfterSaleOrderListFaile.setFailedType(FailedView.FAILED_DATA)
                }
                binding.libOrderFragmentAfterSaleOrderListRecyclerView.visibility = View.GONE
            } else {
                binding.libOrderFragmentAfterSaleOrderListFaile.setFailedType(FailedView.FAILED_NORMAL)

                binding.libOrderFragmentAfterSaleOrderListRecyclerView.visibility = View.VISIBLE
            }
        }
    }
}