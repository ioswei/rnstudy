package com.sisyphe.order.activity.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.view.CenterLayoutManager
import com.sisyphe.mobile.R
import com.sisyphe.order.activity.adapter.OrderListHorizontalIndicatorViewAdapter
import com.sisyphe.order.activity.adapter.OrderListPagerAdapter
import com.sisyphe.mobile.databinding.LibOrderFragmentOnlineAfterSaleOrderListBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@Route(path = Router.FragmentScope.onlineAfterSaleOrderListParentFragment, name = "线上售后订单列表（父页面）")
@AndroidEntryPoint
class OnlineAfterSaleOrderListParentFragment : Fragment() {

    private var binding: LibOrderFragmentOnlineAfterSaleOrderListBinding? = null

    @Inject
    lateinit var orderListHorizontalIndicatorViewAdapter: OrderListHorizontalIndicatorViewAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibOrderFragmentOnlineAfterSaleOrderListBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val indicatorList = arrayListOf(*resources.getStringArray(R.array.lib_order_online_after_sale_order_list_indicator_tab))
        initFragmentList()
        initIndicator(indicatorList)
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    private fun initFragmentList() {
        binding?.libOrderFragmentOnlineAfterSaleOrderListViewPager?.noScroll = true
        binding?.libOrderFragmentOnlineAfterSaleOrderListViewPager?.adapter = OrderListPagerAdapter(
            childFragmentManager,
            arrayListOf(
                ARouter.getInstance().build(Router.FragmentScope.onlineAfterSaleOrderListFragment)
                    .withInt(CommonConstant.BundleKey.NUM, OnlineAfterSaleOrderListFragment.PROCESSING)
                    .navigation() as Fragment,
                ARouter.getInstance().build(Router.FragmentScope.onlineAfterSaleOrderListFragment)
                    .withInt(CommonConstant.BundleKey.NUM, OnlineAfterSaleOrderListFragment.SOLVED)
                    .navigation() as Fragment
            )
        )
    }

    private fun initIndicator(titleList: ArrayList<String>) {
        binding?.libOrderFragmentOnlineAfterSaleOrderListTabLayout?.apply {
            val centerLayoutManger = CenterLayoutManager(context = context, LinearLayoutManager.HORIZONTAL, false)
            layoutManager = centerLayoutManger
            adapter = orderListHorizontalIndicatorViewAdapter.apply {
                setOnItemClickListener { i, _ ->
                    binding?.libOrderFragmentOnlineAfterSaleOrderListViewPager?.setCurrentItem(i, true)
                }
            }
        }

        val titleEntityList = arrayListOf<OrderListHorizontalIndicatorViewAdapter.OrderHorizontalIndicatorEntity>()
        titleList.forEachIndexed { index, s ->
            titleEntityList.add(
                OrderListHorizontalIndicatorViewAdapter.OrderHorizontalIndicatorEntity(
                    id = index,
                    name = s,
                    isSelect = 0 == index
                )
            )
        }

        orderListHorizontalIndicatorViewAdapter.setItemWidth(96.roundPx())
        orderListHorizontalIndicatorViewAdapter.insert(titleEntityList)
    }
}