package com.sisyphe.user.fragment

import android.graphics.Rect
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.CouponViewModel
import com.sisyphe.framework.Cache
import com.sisyphe.framework.event.CouponRefreshEvent
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.widget.dialog.DialogFragmentHelper
import com.sisyphe.gaea.pojo.request.CouponListsRequest
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.user.activity.adapter.CouponListAdapter
import com.sisyphe.mobile.databinding.LibUserFragmentCouponListBinding
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject

@Route(path = Router.FragmentScope.couponListFragment, name = "优惠券列表")
@AndroidEntryPoint
class CouponListFragment : Fragment() {

    private var binding: LibUserFragmentCouponListBinding? = null

    @Inject
    lateinit var couponAdapter: CouponListAdapter

    private val couponViewModel: CouponViewModel by viewModels()

    @Autowired(name = CommonConstant.BundleKey.POSITION)
    @JvmField
    var position: Int = 0

    private var pageNum = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibUserFragmentCouponListBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initRecyclerView()
        initRefreshView()
        initEmptyView()

        requestCouponList()
    }

    private fun initRecyclerView() {
        binding?.libUserFragmentCouponListRecyclerView?.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = couponAdapter.apply {
                couponType = when (position) {
                    0 -> CouponType.COUPON_NORMAL
                    1 -> CouponType.COUPON_USED
                    2 -> CouponType.COUPON_OVERTIME
                    else -> CouponType.COUPON_NORMAL
                }

                setBlock {
                    DialogFragmentHelper.showCouponInfo(childFragmentManager, it.couponCode, "使用说明：\n" + it.couponMemo, true)
                }
            }

            addItemDecoration(object : RecyclerView.ItemDecoration() {
                override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                    outRect.top = if (parent.getChildAdapterPosition(view) == 0) {
                        0
                    } else {
                        6f.roundPx()
                    }
                }
            })
        }
    }

    private fun initRefreshView() {
        binding?.libUserFragmentCouponListRefreshView?.apply {
            setOnRefreshListener {
                binding?.libUserFragmentCouponListRefreshView?.setEnableLoadMore(true)
                pageNum = 1
                requestCouponList()
            }
            setOnLoadMoreListener {
                requestCouponList(++pageNum)
            }
        }
    }

    private fun initEmptyView() {
        binding?.libUserFragmentCouponListEmptyView?.setRefreshShow(true)
        binding?.libUserFragmentCouponListEmptyView?.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                requestCouponList()
            }
        })
        binding?.libUserFragmentCouponListEmptyView?.setFailedDataTips("暂无优惠券，先看看别的吧")
    }

    private fun requestCouponList(pageNum: Int = 1) {
        val couponState = when (position) {
            CouponType.COUPON_NORMAL.type -> {
                1
            }

            CouponType.COUPON_USED.type -> {
                0
            }

            CouponType.COUPON_OVERTIME.type -> {
                2
            }

            else -> 1
        }
        couponViewModel.couponList(CouponListsRequest(couponStatus = couponState, memberCode = Cache.userInfo?.userCode ?: "", pageNum = pageNum)).observe(viewLifecycleOwner) {
            val response = it.response
            if (null != response) {
                val couponList = response.data.records
                if (couponList.isNotEmpty()) {
                    if (1 == pageNum) {
                        couponAdapter.insertData(couponList)
                    } else {
                        couponAdapter.addData(couponList)
                    }
                    binding?.libUserFragmentCouponListEmptyView?.visibility = View.GONE
                } else {
                    binding?.libUserFragmentCouponListRefreshView?.setEnableLoadMore(false)
                }
                if (couponAdapter.itemCount == 0) {
                    binding?.libUserFragmentCouponListEmptyView?.visibility = View.VISIBLE
                    binding?.libUserFragmentCouponListEmptyView?.setFailedType(FailedView.V2_NO_COUPONS)
                }
            } else {
                binding?.libUserFragmentCouponListRefreshView?.setEnableLoadMore(false)
                binding?.libUserFragmentCouponListEmptyView?.visibility = View.VISIBLE
                binding?.libUserFragmentCouponListEmptyView?.setFailedType(FailedView.FAILED_NORMAL)
            }

            binding?.libUserFragmentCouponListRefreshView?.finishRefresh()
            binding?.libUserFragmentCouponListRefreshView?.finishLoadMore()
        }
    }


    @Suppress("unused")
    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: CouponRefreshEvent) {
        if (position == CouponType.COUPON_NORMAL.type) {
            requestCouponList()
        }
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
    }

    enum class CouponType(val type: Int, val description: String) {
        COUPON_NORMAL(0, "正常"),
        COUPON_USED(1, "已使用"),
        COUPON_OVERTIME(2, "过期"),
    }
}