package com.sisyphe.order.activity.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.OrderViewModel
import com.sisyphe.framework.dismissLoading
import com.sisyphe.framework.showLoading
import com.sisyphe.gaea.pojo.order.response.OfflineOrderProductEntity
import com.sisyphe.order.activity.dialog.OfflineOrderCodeDialog
import com.sisyphe.order.activity.dialog.OfflineOrderDeliveryCodeDialog
import com.sisyphe.order.activity.event.RefreshOfflineOrderListEvent
import com.sisyphe.mobile.databinding.LibOrderFragmentOfflineOrderListBinding
import com.sisyphe.order.fragment.adapter.OfflineOrderListAdapter
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject

/**
 * 线下订单列表（子页面）
 *
 * 父页面 @see []
 *
 * @see [com.sisyphe.order.fragment.adapter.OfflineOrderListAdapter]
 *
 * 订单编码弹窗 @see [com.sisyphe.order.activity.dialog.OfflineOrderCodeDialog]
 */
@Route(path = Router.FragmentScope.offlineOrderListFragment, name = "线下订单列表（子页面）")
@AndroidEntryPoint
class OfflineOrderListFragment : Fragment() {

    private var binding: LibOrderFragmentOfflineOrderListBinding? = null

    @Inject
    lateinit var offlineOrderListAdapter: OfflineOrderListAdapter

    private val orderViewModel: OrderViewModel by viewModels()

    private var pageNum = 1

    private var jumpOrderDetailOrderCode: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        EventBus.getDefault().register(this)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = LibOrderFragmentOfflineOrderListBinding.inflate(layoutInflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding?.libOrderFragmentOfflineOrderListRefreshView?.apply {
            setOnRefreshListener {
                pageNum = 1
                requestOrderList()
            }
            setOnLoadMoreListener {
                requestOrderList()
            }
        }

        binding?.libOrderFragmentOfflineOrderListRecyclerView?.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = offlineOrderListAdapter.apply {
                setOnOrderCodeClick { orderEntity, type ->
                    jumpOrderDetailOrderCode = null
                    when (type) {
                        OfflineOrderProductEntity.ButtonType.PAY -> {
                            // 跳转收银台
                            ARouter.getInstance().build(Router.ActivityScope.orderPayCashierAct)
                                .withString(
                                    CommonConstant.BundleKey.PRE_PAY_CODE,
                                    orderEntity.orderCode
                                )
                                .withLong(
                                    CommonConstant.BundleKey.PRE_PAY_TIME,
                                    orderEntity.payRemainingTime
                                )
                                .withString(
                                    CommonConstant.BundleKey.PRE_PAY_MONEY,
                                    orderEntity.depositAmount.toString()
                                )
                                .withString(
                                    CommonConstant.BundleKey.PRE_PAY_ORDER_TYPE,
                                    orderEntity.orderType.name
                                )
                                .withString(CommonConstant.BundleKey.ORDER_TRADE_MODEL, "RETAIL")
                                .navigation()
                        }

                        OfflineOrderProductEntity.ButtonType.DELIVERY_CODE -> {
                            //弹提货码弹窗
                            OfflineOrderDeliveryCodeDialog(
                                deliveryCode = orderEntity.selfPickupFetchNumber,
                                orderCodeExplain = orderEntity.selfPickupFetchNumberShowMark
                            ).open(childFragmentManager)
                        }

                        OfflineOrderProductEntity.ButtonType.ORDER_CODE -> {
                            OfflineOrderCodeDialog(
                                orderCode = orderEntity.orderCode,
                                orderCodeExplain = orderEntity.orderCodeShowMark
                            ).open(childFragmentManager)
                        }

                        OfflineOrderProductEntity.ButtonType.ORDER_DETAIL -> {
                            jumpOrderDetailOrderCode = orderEntity.orderCode
                            ARouter.getInstance()
                                .build(Router.ActivityScope.offlineOrderDetailActivity)
                                .withString(CommonConstant.BundleKey.ORDERNO, orderEntity.orderCode)
                                .navigation()
                        }
                    }
                }
            }
        }

        //线下订单列表数据
        requestOrderList()
    }

    override fun onResume() {
        super.onResume()
        if (jumpOrderDetailOrderCode?.isNotEmpty() == true) {
            requestOfflineOrderDetail(jumpOrderDetailOrderCode ?: "")
        }
    }

    private fun requestOrderList() {
        orderViewModel.getOfflineOrderList(pageNum, 10).observe(viewLifecycleOwner) { response ->
            response?.response?.let {
                binding?.libOrderFragmentOfflineOrderListRefreshView?.finishRefresh()
                binding?.libOrderFragmentOfflineOrderListRefreshView?.setEnableLoadMore(it.data.hasNextPage)

                val offlineOrderList = it.data.records

                if (1 == pageNum) {
                    if (offlineOrderList.isNotEmpty()) {
                        offlineOrderListAdapter.insert(offlineOrderList)
                        binding?.libOrderFragmentOfflineOrderListEmptyView?.visibility = View.GONE
                    } else {
                        binding?.libOrderFragmentOfflineOrderListEmptyView?.visibility =
                            View.VISIBLE
                    }
                } else {
                    offlineOrderListAdapter.append(offlineOrderList)
                }

                if (it.data.hasNextPage) {
                    pageNum++
                    binding?.libOrderFragmentOfflineOrderListRefreshView?.finishLoadMore()
                } else {
                    binding?.libOrderFragmentOfflineOrderListRefreshView?.finishLoadMore()
                }
            } ?: response?.errorResponse?.let {
            }
        }
    }

    private fun requestOfflineOrderDetail(orderCode: String) {
        activity?.showLoading()
        orderViewModel.getOfflineOrderDetail(orderCode).observe(this) { response ->
            activity?.dismissLoading()
            response?.response?.let {
                offlineOrderListAdapter.updateItemStatus(
                    orderCode = orderCode,
                    status = it.data.orderStatus,
                    statusMark = it.data.orderStatusMark
                )
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any) {
        if (event is RefreshOfflineOrderListEvent) {
            offlineOrderListAdapter.deleteByOrderCode(event.orderCode)
        }
    }

    override fun onDestroy() {
        binding = null
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

}