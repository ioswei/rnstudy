package com.sisyphe.user.activity

import android.graphics.Rect
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ItemDecoration
import com.alibaba.android.arouter.facade.annotation.Route
import com.gaea.viewModel.CouponViewModel
import com.sisyphe.framework.Cache

import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.dismissLoading
import com.sisyphe.framework.event.CouponRefreshEvent
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.showLoading
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.showNormalDialog
import com.sisyphe.gaea.pojo.request.CouponListsRequest
import com.sisyphe.gaea.pojo.request.GenerateShareLinkRequest
import com.sisyphe.gaea.pojo.response.GenerateShareLinkResponse

import com.sisyphe.framework.networkAvailable
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import com.sisyphe.user.activity.adapter.CouponGiveAdapter
import com.sisyphe.mobile.databinding.LibUserActivityCouponGiveBinding
import com.sisyphe.user.dialog.CouponGiveDialog
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject


@Route(path = Router.ActivityScope.couponGiveActivity, name = "赠送优惠券")
@AndroidEntryPoint
class CouponGiveActivity : AppCompatActivity() {

    private lateinit var binding: LibUserActivityCouponGiveBinding

    private val couponViewModel: CouponViewModel by viewModels()

    @Inject
    lateinit var mAdapter: CouponGiveAdapter

    private var pageIndex = 1
    private val pageSize = 10

    private var selectItem = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = LibUserActivityCouponGiveBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()

        initView()
        initData()
    }

    private fun initView() {
        binding.libUserActivityCouponGiveTitle.apply {
            setTitleContent("选择优惠券")
            setClickBlock {
                finish()
            }
        }
        binding.libUserActivityCouponGiveRefresh.apply {
            setOnRefreshListener {
                getData(true)
            }
            setOnLoadMoreListener {
                getData()
            }
        }

        mAdapter.setClickBlock {
            selectItem = it
            binding.libUserActivityCouponGiveConfirm.apply {
                isSelected = true
                text = "下一步"
            }
        }

        binding.libUserActivityCouponGiveRecycler.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = mAdapter
            addItemDecoration(object : ItemDecoration() {
                override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                    if (parent.getChildAdapterPosition(view) == 0) {
                        outRect.top = 8f.roundPx()
                    } else {
                        outRect.top = 4f.roundPx()
                    }
                }
            })
        }

        binding.libUserActivityCouponGiveConfirm.apply {
            setRepeatClickListener {
                if (isSelected) {
                    showGetShareLinkHint()
                }
            }
        }

        initFailed()
    }

    private fun initData() {
        getData(true)
    }

    private fun getData(isFirst: Boolean = false) {
        showLoading()
        if (isFirst) {
            pageIndex = 1
        } else {
            pageIndex += 1
        }
        couponViewModel.couponList(
            CouponListsRequest(
                couponStatus = 1,
                couponDonateStatus = 1,
                memberCode = Cache.userInfo?.userCode ?: "",
                pageNum = pageIndex,
                pageSize = pageSize
            )
        ).observeForever {
            it.response?.let { response ->
                if (pageIndex == 1) {
                    selectItem = -1
                    mAdapter.selectItem = selectItem
                    mAdapter.setData(response.data.records)
                } else {
                    mAdapter.addData(response.data.records)
                }
                binding.libUserActivityCouponGiveRefresh.setEnableLoadMore(response.data.hasNextPage)
                onFailed(FailedView.FAILED_NORMAL)
            } ?: it.errorResponse?.let { errorResponse ->
                onFailed(FailedView.V2_FAILED_FAIL)
                toast(errorResponse.errorMessage)
            }
            binding.libUserActivityCouponGiveRefresh.apply {
                finishRefresh()
                finishLoadMore()
            }
            dismissLoading()
        }
    }

    /**
     * 显示获取赠送链接二次提示
     */
    private fun showGetShareLinkHint() {
        showNormalDialog(
            titleStr = "温馨提示",
            contentStr = "优惠券分享后不可再使用，好友24小时未领取系统自动退回至您的账户。您确定分享吗？",
            cancelStr = "取消",
            confirmStr = "确认",
            mFragmentManager = supportFragmentManager
        ) {
            if (it) {
                getShareLink()
            }
        }
    }

    /**
     * 获取领取链接
     */
    private fun getShareLink() {
        showLoading()
        couponViewModel.generateShareLink(
            GenerateShareLinkRequest(couponInfoCode = mAdapter.getItemData(selectItem)?.couponCode ?: "")
        ).observeForever {
            it.response?.let { response ->
                response.data?.let { it1 ->
                    showDialog(it1)
                    EventBus.getDefault().post(CouponRefreshEvent())
                    getData(true)
                } ?: {
                    toast("请求失败，请重试")
                }
            } ?: it.errorResponse?.let { errorResponse ->
                toast(errorResponse.errorMessage)
            }
            dismissLoading()
        }
    }

    private fun showDialog(shareLinkBean: GenerateShareLinkResponse.DataBean) {
        val mDialog = CouponGiveDialog()
        val data = Bundle()
        data.putParcelable("shareLinkBean", shareLinkBean)
        mDialog.arguments = data
        mDialog.show(supportFragmentManager, "CouponGiveDialog")
    }

    private fun initFailed() {
        binding.libUserActivityCouponGiveFailed.apply {
            setFailedDataTips("暂无可赠送优惠券")
        }
    }

    private fun onFailed(failType: Int) {
        if (this.networkAvailable()) {
            /*有网络*/
            if ((binding.libUserActivityCouponGiveRecycler.adapter?.itemCount ?: 0) <= 0) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    binding.libUserActivityCouponGiveFailed.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    binding.libUserActivityCouponGiveFailed.setFailedType(FailedView.V2_NO_COUPONS)
                }
            } else {
                binding.libUserActivityCouponGiveFailed.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            /*没有网络*/
            if ((binding.libUserActivityCouponGiveRecycler.adapter?.itemCount ?: 0) <= 0) {
                binding.libUserActivityCouponGiveFailed.setFailedType(FailedView.V2_NET_FAIL)
            }
        }
    }
}