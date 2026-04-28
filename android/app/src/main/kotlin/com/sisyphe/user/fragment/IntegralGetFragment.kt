package com.sisyphe.user.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.viewModel.UserViewModel
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.gaea.pojo.request.IntegralListRequest
import com.sisyphe.gaea.pojo.response.IntegralListResponse

import com.sisyphe.framework.networkAvailable
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.user.activity.adapter.IntegralListAdapter
import com.sisyphe.mobile.databinding.LibUserFragmentIntegralGetBinding
import com.sisyphe.user.event.IntegralListTimeEvent
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import javax.inject.Inject

/**
 * 已获取
 */
@Route(path = Router.FragmentScope.vipIntegralGet)
@AndroidEntryPoint
class IntegralGetFragment : BaseLazyFragment() {
    lateinit var binding: LibUserFragmentIntegralGetBinding

    @Inject
    lateinit var userViewModel: UserViewModel

    private val mAdapter by lazy { IntegralListAdapter(null) }

    private var filterTime: String = ""

    /**
     * 当前加载页
     */
    var pageNum = 1

    private var isUsable = true
    private var isLoading = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }
    }

    override fun initView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        filterTime = arguments?.getString(CommonConstant.BundleKey.FILTER_TIME) ?: ""
        binding = LibUserFragmentIntegralGetBinding.inflate(inflater, container, false)
        ARouter.getInstance().inject(this)
        with(binding.recyclerView) {
            adapter = mAdapter
            val manager = LinearLayoutManager(activity, LinearLayoutManager.VERTICAL, false)
            layoutManager = manager
        }
        initFailed()
        binding.libUserIntegralListFragmentTvUsable.setRepeatClickListener {
            if (!isLoading) {
                binding.libUserIntegralListFragmentTvUsable.isSelected = true
                binding.libUserIntegralListFragmentTvUseless.isSelected = false
                pageNum = 1
                isUsable = true
                binding.libUserIntegralFragmentSmartRefresh.autoRefresh()
            }
        }
        binding.libUserIntegralListFragmentTvUseless.setRepeatClickListener {
            if (!isLoading) {
                binding.libUserIntegralListFragmentTvUseless.isSelected = true
                binding.libUserIntegralListFragmentTvUsable.isSelected = false
                pageNum = 1
                isUsable = false
                binding.libUserIntegralFragmentSmartRefresh.autoRefresh()
            }
        }
        binding.libUserIntegralListFragmentTvUsable.isSelected = true
        binding.libUserIntegralListFragmentTvUseless.isSelected = false
        binding.libUserIntegralFragmentSmartRefresh.setEnableOverScrollBounce(false)
        binding.libUserIntegralFragmentSmartRefresh.isNestedScrollingEnabled = false
        binding.libUserIntegralFragmentSmartRefresh.setOnRefreshListener {
            pageNum = 1
            loadGet()
        }
        binding.libUserIntegralFragmentSmartRefresh.setOnLoadMoreListener {
            loadGet()
        }
        return binding.root
    }

    override fun onVisibleChange(isVisible: Boolean) {
        if (isVisible) {
            if (filterTime != arguments?.getString(CommonConstant.BundleKey.FILTER_TIME) ?: "") {
                filterTime = arguments?.getString(CommonConstant.BundleKey.FILTER_TIME) ?: ""
                pageNum = 1
                loadGet()
            }
        }
    }

    override fun loadDataLazy() {
        binding.libUserIntegralFragmentSmartRefresh.autoRefresh()
    }

    private fun loadGet() {
        isLoading = true
        val request = IntegralListRequest(
            pageNum, 15, 1,
            startTime = "${filterTime}-01-01 00:00:00",
            endTime = "${filterTime}-12-31 23:59:59",
        )
        if (isUsable) {
            request.integralDetailStatus = 1
        } else {
            request.integralDetailStatus = 0
        }
        userViewModel.getUserIntegralList(request).observe(this) {
            isLoading = false
            val response = it.response
            if (null != response) {
                loadSuccess(response)
            } else {
                requireContext().toast(it.errorResponse?.errorMessage ?: ErrorType.OTHER.errorMessage)
                onFailed(FailedView.V2_FAILED_FAIL)
            }
        }
    }

    private fun loadSuccess(result: IntegralListResponse) {
        if (activity == null) return
        if (pageNum == 1) {
            //刷新
            mAdapter.setNewData(result.data?.records)
        } else {
            //加载
            result.data?.records?.let { mAdapter.addData(it) }
        }
        if (result.data?.pages == pageNum) {
            binding.libUserIntegralFragmentSmartRefresh.setEnableLoadMore(false)
        } else {
            binding.libUserIntegralFragmentSmartRefresh.setEnableLoadMore(true)
        }
        onFailed(FailedView.FAILED_NORMAL)
        pageNum++
    }

    @Subscribe
    fun eventBusSubscribe(anySubscribe: Any) {
        when (anySubscribe) {
            is IntegralListTimeEvent -> {
                filterTime = anySubscribe.year
                pageNum = 1
                loadGet()
            }
        }
    }

    private fun initFailed() {
        binding.libUserIntegralListFragmentFailed.setFailedDataTips("暂无积分明细记录")
        binding.libUserIntegralListFragmentFailed.setRefreshShow(true)

        binding.libUserIntegralListFragmentFailed.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                binding.libUserIntegralFragmentSmartRefresh.autoRefresh()
            }
        })
    }

    private fun onFailed(failType: Int) {
        binding.libUserIntegralFragmentSmartRefresh.apply {
            finishLoadMore()
            finishRefresh()
        }
        if (!activity.networkAvailable()) {
            //没有网络
            binding.libUserIntegralListFragmentFailed.setFailedType(FailedView.V2_NET_FAIL)

            binding.recyclerView.visibility = View.GONE
            requireContext().toast("网络不可用，请稍后再试")
        } else {
            //有网络
            if (mAdapter.itemCount == 0) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    binding.libUserIntegralListFragmentFailed.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    binding.libUserIntegralListFragmentFailed.setFailedType(FailedView.V2_NO_INTEGRAL)
                }

                binding.recyclerView.visibility = View.GONE
            } else {
                binding.libUserIntegralListFragmentFailed.setFailedType(FailedView.FAILED_NORMAL)

                binding.recyclerView.visibility = View.VISIBLE
            }
        }
    }

    override fun onDestroy() {
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
        super.onDestroy()
    }
}