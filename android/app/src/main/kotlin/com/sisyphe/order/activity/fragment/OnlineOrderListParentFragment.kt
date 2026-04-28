package com.sisyphe.order.activity.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.view.CenterLayoutManager
import com.sisyphe.order.activity.adapter.OrderListHorizontalIndicatorViewAdapter
import com.sisyphe.order.activity.adapter.OrderListPagerAdapter
import com.sisyphe.mobile.databinding.LibOrderFragmentOnlineOrderListParentBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 线上订单列表（父页面）
 */
@Route(path = Router.FragmentScope.onlineOrderListParentFragment, name = "线上订单列表（父页面）")
@AndroidEntryPoint
class OnlineOrderListParentFragment : Fragment() {

    private var binding: LibOrderFragmentOnlineOrderListParentBinding? = null

    /**
     * 0：全部，1：待付款，2：待发货，3：待签收；保证与个人中心顺序和内容一致
     */
    private val titleList by lazy { arrayListOf("全部", "待付款", "待发货", "待收货") }

    @Autowired(name = CommonConstant.BundleKey.POSITION)
    @JvmField
    var currentPosition: Int = -1

    @Inject
    lateinit var orderListHorizontalIndicatorViewAdapter: OrderListHorizontalIndicatorViewAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibOrderFragmentOnlineOrderListParentBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initFragments()

        initIndicatorLayout()
    }

    private fun initFragments() {
        binding?.libOrderFragmentOnlineOrderListParentViewPager?.noScroll = true
        binding?.libOrderFragmentOnlineOrderListParentViewPager?.adapter = OrderListPagerAdapter(
            childFragmentManager,
            mutableListOf(
                ARouter.getInstance()
                    .build(Router.FragmentScope.onlineOrderListFragment)
                    .withInt(CommonConstant.BundleKey.POSITION, 0)
                    .withInt(CommonConstant.BundleKey.WINDOW_HEIGHT, binding?.root?.measuredHeight ?: 0)
                    .navigation() as Fragment,

                ARouter.getInstance()
                    .build(Router.FragmentScope.onlineOrderListFragment)
                    .withInt(CommonConstant.BundleKey.POSITION, 1)
                    .withInt(CommonConstant.BundleKey.WINDOW_HEIGHT, binding?.root?.measuredHeight ?: 0)
                    .navigation() as Fragment,

                ARouter.getInstance()
                    .build(Router.FragmentScope.onlineOrderListFragment)
                    .withInt(CommonConstant.BundleKey.POSITION, 2)
                    .withInt(CommonConstant.BundleKey.WINDOW_HEIGHT, binding?.root?.measuredHeight ?: 0)
                    .navigation() as Fragment,

                ARouter.getInstance()
                    .build(Router.FragmentScope.onlineOrderListFragment)
                    .withInt(CommonConstant.BundleKey.POSITION, 3)
                    .withInt(CommonConstant.BundleKey.WINDOW_HEIGHT, binding?.root?.measuredHeight ?: 0)
                    .navigation() as Fragment,
            )
        )
//        binding?.libOrderFragmentOnlineOrderListParentViewPager?.offscreenPageLimit = (binding?.libOrderFragmentOnlineOrderListParentViewPager?.adapter?.count ?: 0) - 1
        binding?.libOrderFragmentOnlineOrderListParentViewPager?.offscreenPageLimit = 1
    }

    private fun initIndicatorLayout() {
        binding?.libOrderFragmentOnlineOrderListParentIndicator?.apply {
            val centerLayoutManger = CenterLayoutManager(context = context, LinearLayoutManager.HORIZONTAL, false)
            layoutManager = centerLayoutManger
            adapter = orderListHorizontalIndicatorViewAdapter.apply {
                setOnItemClickListener { i, _ ->
                    binding?.libOrderFragmentOnlineOrderListParentViewPager?.setCurrentItem(i, true)
                }
            }
        }

        val titleEntityList = arrayListOf<OrderListHorizontalIndicatorViewAdapter.OrderHorizontalIndicatorEntity>()
        titleList.forEachIndexed { index, s ->
            titleEntityList.add(
                OrderListHorizontalIndicatorViewAdapter.OrderHorizontalIndicatorEntity(
                    id = index,
                    name = s,
                    isSelect = if (-1 != currentPosition) (currentPosition == index) else (0 == index)
                )
            )
        }

        orderListHorizontalIndicatorViewAdapter.setItemWidth((screenWidth - 70) / (titleEntityList.size))
        orderListHorizontalIndicatorViewAdapter.insert(titleEntityList)
        if (currentPosition >= 0) {
            binding?.libOrderFragmentOnlineOrderListParentViewPager?.currentItem = currentPosition
        }
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }
}