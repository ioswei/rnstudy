package com.sisyphe.im.fragment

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
import com.gaea.viewModel.OrderViewModel
import com.sisyphe.framework.databinding.LibImDialogOrderChildLayoutBinding
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.gaea.pojo.order.request.OrderNewListRequest
import com.sisyphe.gaea.pojo.order.response.OrderNewListResponseX
import com.sisyphe.im.adapter.OrderDialogChildAdapter

import com.sisyphe.framework.networkAvailable
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint

@Route(path = Router.FragmentScope.imOrderOnlineDialogFragment, name = "客服订单列表线上订单容器碎片")
@AndroidEntryPoint
class OrderDialogChildOnlineFragment : Fragment() {
    private var binding: LibImDialogOrderChildLayoutBinding? = null

    private var mDialogCallBack: (position: Int, data: Any) -> Unit = { _, _ -> }

    @Autowired(name = CommonConstant.BundleKey.TAB_KEY)
    @JvmField
    var tabType: String = "线上订单"

    private val orderViewModel: OrderViewModel by viewModels()

    private val orderListAdapter by lazy {
        context?.let {
            OrderDialogChildAdapter(it, tabType, block = { position, data ->
                mDialogCallBack.invoke(position, data)
            })
        }
    }

    /**
     * 默认加载页
     */
    var pageNum = 1

    /**
     * 用于懒加载
     */
    @Volatile
    private var onVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        if (binding == null) {
            binding = LibImDialogOrderChildLayoutBinding.inflate(
                inflater, container, false
            )
        }
        //用于懒加载
        onVisible = true
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initFailed()
    }

    override fun onResume() {
        super.onResume()
        //用于懒加载
        if (onVisible) {
            //处理线上订单请求
            requestLoading(true)
            refreshData()

            onVisible = false
        }
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    private fun initView() {
        binding?.libImOrderSmartRefresh?.setEnableRefresh(false)
        binding?.libImOrderSmartRefresh?.setOnLoadMoreListener {
            pageNum++
            loadData()
        }

        binding?.libImDialogOrderChildLayoutRecyclerView?.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = orderListAdapter
        }
    }

    fun setOnDialogCallback(mDialogCallBack: (position: Int, data: Any) -> Unit) {
        this.mDialogCallBack = mDialogCallBack
    }

    private fun refreshData() {
        pageNum = 1
        loadData()
    }

    private fun loadData() {
        if (!context.networkAvailable()) {
            onFailed()
            binding?.libImOrderSmartRefresh?.finishRefresh()
            binding?.libImOrderSmartRefresh?.finishLoadMore()
            requestLoading(false)
        } else {
            val request = OrderNewListRequest()
            request.pageNum = pageNum
            request.pageSize = 10
            orderViewModel.doGetOrderList(request).observe(viewLifecycleOwner) {
                val response = it.cacheResponse
                if (null != response) {
                    getOrderListSuccess(response)
                } else {
                    failure(it.errorResponse?.errorMessage ?: ErrorType.OTHER.errorMessage)
                }
                requestLoading(false)
            }
        }
    }

    private fun getOrderListSuccess(response: OrderNewListResponseX) {
        val dataEntity = response.data
        if (dataEntity.hasNextPage) {
            binding?.libImOrderSmartRefresh?.setEnableLoadMore(true)
        } else {
            binding?.libImOrderSmartRefresh?.setEnableLoadMore(false)
        }

        if (pageNum == 1) {
            binding?.libImOrderSmartRefresh?.finishRefresh()
            orderListAdapter?.addOnlineData(dataEntity.records)
        } else {
            binding?.libImOrderSmartRefresh?.finishLoadMore()
            orderListAdapter?.addMoreOnlineData(dataEntity.records)
        }

        onFailed()
    }

    /**
     * 请求加载动画
     */
    private fun requestLoading(isLoading: Boolean) {
        if (isLoading) {
            if (binding?.libImDialogOrderChildLayoutLoading?.isAnimating == true) {
                binding?.libImDialogOrderChildLayoutLoading?.playAnimation()
                binding?.libImDialogOrderChildLayoutLoading?.visibility = View.VISIBLE
            }
        } else {
            binding?.libImDialogOrderChildLayoutLoading?.cancelAnimation()
            binding?.libImDialogOrderChildLayoutLoading?.visibility = View.GONE
        }
    }

    private fun failure(errorMsg: String) {
        binding?.libImOrderSmartRefresh?.finishRefresh()
        binding?.libImOrderSmartRefresh?.finishLoadMore()
        context?.toast(errorMsg)
    }

    private fun initFailed() {
        binding?.libImDialogOrderChildLayoutNetFailed?.setRefreshShow(true)
        binding?.libImDialogOrderChildLayoutNetFailed?.setFailedDataTips("您还没有相关订单")
        binding?.libImDialogOrderChildLayoutNetFailed?.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                loadData()
            }
        })
    }

    private fun onFailed(failType: Int = FailedView.FAILED_DEFAULT) {
        if (context.networkAvailable()) {
            if (orderListAdapter?.itemCount == 0) {
                if (failType == FailedView.FAILED_FAIL) {
                    binding?.libImDialogOrderChildLayoutNetFailed?.setFailedType(FailedView.FAILED_FAIL)
                } else {
                    binding?.libImDialogOrderChildLayoutNetFailed?.setFailedType(FailedView.V2_BUY_CAR)
                }

            } else {
                binding?.libImDialogOrderChildLayoutNetFailed?.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            if (orderListAdapter?.itemCount == 0) {
                binding?.libImDialogOrderChildLayoutNetFailed?.setFailedType(FailedView.FAILED_NET)
                binding?.libImDialogOrderChildLayoutNetFailed?.visibility = View.GONE
            }
            context?.toast("网络不可用，请稍后再试")
        }
    }

}