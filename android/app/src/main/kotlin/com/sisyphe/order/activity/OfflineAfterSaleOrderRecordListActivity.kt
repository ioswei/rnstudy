package com.sisyphe.order.activity

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.AfterSaleViewModel

import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.FailedView
import com.sisyphe.login.event.LoginResultEvent

import com.sisyphe.framework.networkAvailable
import com.sisyphe.order.activity.adapter.OfflineAfterSaleOrderRecordListAdapter
import com.sisyphe.mobile.databinding.LibOrderActivityAfterSaleOrderListBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject

/**
 * 线下订单售后记录
 */
@Route(path = Router.ActivityScope.offlineAfterSaleOrderRecordList, name = "线下订单售后记录")
@AndroidEntryPoint
class OfflineAfterSaleOrderRecordListActivity : AppCompatActivity() {

    private val afterSaleViewModel: AfterSaleViewModel by viewModels()

    @Inject
    lateinit var offlineAfterSaleOrderRecordListAdapter: OfflineAfterSaleOrderRecordListAdapter

    private var pageNum = 1

    @Autowired(name = CommonConstant.BundleKey.ORDERNO)
    lateinit var orderCode: String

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

        binding.libOrderActivityAfterSaleOrderDetailNavBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        binding.libOrderActivityAfterSaleOrderDetailLinkMm.visibility = View.GONE

        with(binding.libOrderFragmentAfterSaleOrderListRecyclerView) {
            layoutManager = LinearLayoutManager(context)
            adapter = offlineAfterSaleOrderRecordListAdapter
        }

        binding.libOrderFragmentAfterSaleOrderListRefreshView.setOnRefreshListener {
            pageNum = 1
            requestOfflineAfterSaleOrderRecordList()
        }

        binding.libOrderFragmentAfterSaleOrderListRefreshView.setOnLoadMoreListener {
            requestOfflineAfterSaleOrderRecordList()
        }

        initFailed()

        onFailed(FailedView.FAILED_DEFAULT)
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        requestOfflineAfterSaleOrderRecordList()
    }

    /**
     * 请求线下订单售后记录列表
     */
    private fun requestOfflineAfterSaleOrderRecordList() {
        afterSaleViewModel.getOfflineAfterSaleOrderRecordList(pageNum, 10, orderCode).observe(this) { response ->
            response?.response?.let {
                val afterSaleOrderRecordList = it.data.records

                if (1 == pageNum) {
                    offlineAfterSaleOrderRecordListAdapter.insert(afterSaleOrderRecordList)
                } else {
                    offlineAfterSaleOrderRecordListAdapter.append(afterSaleOrderRecordList)
                }

                binding.libOrderFragmentAfterSaleOrderListRefreshView.finishRefresh()
                binding.libOrderFragmentAfterSaleOrderListRefreshView.finishLoadMore()

                if (it.data.hasNextPage) {
                    pageNum++
                    binding.libOrderFragmentAfterSaleOrderListRefreshView.setEnableLoadMore(true)
                } else {
                    pageNum = 1
                    binding.libOrderFragmentAfterSaleOrderListRefreshView.setEnableLoadMore(false)
                }

                onFailed(FailedView.FAILED_DEFAULT)
            } ?: response?.errorResponse?.let {
                toast(it.errorMessage)

                binding.libOrderFragmentAfterSaleOrderListRefreshView.finishRefresh()
                binding.libOrderFragmentAfterSaleOrderListRefreshView.finishLoadMore()
                onFailed(FailedView.FAILED_FAIL)
            }
        }
    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: LoginResultEvent) {
        //是否登录成功，登录成功者取用户信息保存，并通知更新用户信息
        val resultCode = event.resultCode
        if (resultCode == 0) {
            requestOfflineAfterSaleOrderRecordList()
        }
    }

    private fun initFailed() {
        binding.libOrderFragmentAfterSaleOrderListFaile.setRefreshShow(true)
        binding.libOrderFragmentAfterSaleOrderListFaile.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                requestOfflineAfterSaleOrderRecordList()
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
            if (offlineAfterSaleOrderRecordListAdapter.itemCount == 0) {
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