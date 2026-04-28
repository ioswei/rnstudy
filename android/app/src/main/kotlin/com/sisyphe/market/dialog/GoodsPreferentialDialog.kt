package com.sisyphe.market.dialog

import android.graphics.Rect
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.OrderViewModel
import com.gaea.viewModel.ProductViewModel
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.dismissLoading
import com.sisyphe.framework.showLoading
import com.sisyphe.framework.utils.setDrawableRes
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.gaea.entity.SkuEntity
import com.sisyphe.gaea.pojo.request.user.QueryApplyCouponRequest
import com.sisyphe.gaea.pojo.request.user.ReceiveCouponRequest
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketDialogGoodsPreferentialBinding
import com.sisyphe.market.dialog.adapter.GoodsPreferentialDialogAdapter
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint

/**
 * 商品详情-活动列表
 */
@AndroidEntryPoint
class GoodsPreferentialDialog : BaseDialogFragment() {

    private lateinit var binding: LibMarketDialogGoodsPreferentialBinding

    private val orderViewModel: OrderViewModel by viewModels()

    private val productViewModel: ProductViewModel by viewModels()

    private var mData = mutableListOf<GoodsActivityEntity>()

    private var skuList = mutableListOf<SkuEntity>()

    private val mAdapter by lazy { GoodsPreferentialDialogAdapter() }

    private var comeFrom: String? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = LibMarketDialogGoodsPreferentialBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        initView()
    }

    private fun initView() {
        mData.clear()

        arguments?.getParcelableArrayList<GoodsActivityEntity>("entities")?.let {
            mData.addAll(it)
        }
        arguments?.getParcelableArrayList<SkuEntity>("skuList")?.let {
            skuList.addAll(it)
        }
        comeFrom = arguments?.getString("comeFrom")

        binding.libMarketDialogGoodsPreferentialTitle.apply {
            text = if (comeFrom == "Heavy") {
                "优惠活动"
            } else {
                "优惠券"
            }
        }

        binding.libMarketDialogGoodsPreferentialContent.apply {
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            adapter = mAdapter
            addItemDecoration(object : RecyclerView.ItemDecoration() {
                override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                    val position = parent.getChildAdapterPosition(view)
                    when (parent.adapter?.getItemViewType(position)) {
                        GoodsPreferentialDialogAdapter.ItemType.TYPE_TITLE.value -> {
                            outRect.top = if (position == 0) {
                                12f.roundPx()
                            } else {
                                28f.roundPx()
                            }
                            outRect.bottom = 12f.roundPx()
                        }

                        GoodsPreferentialDialogAdapter.ItemType.TYPE_COUPON.value -> {
                            outRect.top = if (
                                    position > 0 &&
                                    parent.adapter?.getItemViewType(position - 1) == GoodsPreferentialDialogAdapter.ItemType.TYPE_COUPON.value
                            ) {
                                16f.roundPx()
                            } else {
                                0
                            }
                            outRect.bottom = 0
                        }

                        GoodsPreferentialDialogAdapter.ItemType.TYPE_CONDITION.value -> {
                            outRect.top = if (
                                    position > 0 &&
                                    parent.adapter?.getItemViewType(position - 1) == GoodsPreferentialDialogAdapter.ItemType.TYPE_CONDITION.value
                            ) {
                                16f.roundPx()
                            } else {
                                0
                            }
                            outRect.bottom = 0
                        }
                    }
                }
            })
        }

        mAdapter.seiBlock { clickType, entity ->
            when (clickType) {
                GoodsPreferentialDialogAdapter.ClickType.TYPE_DETAIL -> {
                    /*进入活动详情*/
                    goGoodsPreferentialDetail(entity)
                }

                GoodsPreferentialDialogAdapter.ClickType.TYPE_RECEIVE -> {
                    /*领取优惠券*/
                    entity.activityCode?.let { receiveCoupon(it) }
                }
            }
        }

        binding.root.setRepeatClickListener {
            dismiss()
        }
        binding.libMarketDialogGoodsPreferentialBg.setRepeatClickListener { }

        getCouponList()
    }

    /**
     * 获取优惠券列表
     */
    private fun getCouponList() {
        val queryBody = mutableListOf<QueryApplyCouponRequest.QueryBody>()
        skuList.forEach {
            queryBody.add(
                    QueryApplyCouponRequest.QueryBody(
                            amount = 1,
                            skuCode = it.skuCode
                    )
            )
        }
        val params = QueryApplyCouponRequest(
                queryBody = queryBody
        )
        orderViewModel.queryApplyCoupon(params).observe(viewLifecycleOwner) {
            val adapterData = mutableListOf<Any>()
            val couponList = mutableListOf<GoodsActivityEntity>()
            val conditionList = mData.filter { entity -> entity.activityType == "CONDITION" }

            it.response?.let { response ->
                response.data.forEach { entity ->
                    entity.activityType = "COUPON"
                }
                couponList.addAll(response.data)
            } ?: it.errorResponse?.let {

            }
            if (conditionList.isNotEmpty()) {
                adapterData.add("活动")
                adapterData.addAll(conditionList)
            }
            if (couponList.isNotEmpty()) {
                adapterData.add("优惠券")
                adapterData.addAll(couponList)
                binding.libMarketDialogGoodsPreferentialTitle.apply {
                    setRepeatClickListener {
                        isSelected = !isSelected
                        binding.libMarketDialogGoodsPreferentialHint.visibility = if (isSelected) {
                            View.VISIBLE
                        } else {
                            View.GONE
                        }
                        binding.libMarketDialogGoodsPreferentialHintLabel.visibility = if (isSelected) {
                            View.VISIBLE
                        } else {
                            View.GONE
                        }
                    }
                    setDrawableRes(
                            rightDrawableRes = R.drawable.lib_framework_ic_gray_warning_two,
                            drawablePadding = 3f
                    )
                }
            } else {
                binding.libMarketDialogGoodsPreferentialTitle.setDrawableRes()
            }
            mAdapter.setData(adapterData)
        }
    }

    /**
     * 领取券
     */
    private fun receiveCoupon(couponCode: String) {
        context?.showLoading()
        val params = ReceiveCouponRequest(
                activityCode = mutableListOf<String>().apply { add(couponCode) }
        )
        orderViewModel.receiveCoupon(params).observe(viewLifecycleOwner) {
            it.response?.let { response ->
                response.data.find { entity -> entity.activityCode == couponCode }?.let { it1 -> mAdapter.setReceiveState(it1) }
                context?.toast("领取成功，该券已放入您的优惠券包中")
            } ?: it.errorResponse?.let { response ->
                context?.toast(response.errorMessage)
            }
            context?.dismissLoading()
        }
    }

    /**
     * 进入活动详情
     */
    private fun goGoodsPreferentialDetail(entity: GoodsActivityEntity) {
        val params = mutableMapOf<String, String>()
        val activityCode = entity.activityCode
        if (true == activityCode?.isNotEmpty()) {
            params["activityCode"] = activityCode
        }
        val couponCode = entity.couponInfoCode
        if (couponCode.isNotEmpty()) {
            params["couponCode"] = couponCode
        }
        productViewModel.getActivityDetailsInfo(params).observeForever {
            it.response?.let { response ->
                if (response.data?.activityInvalid != true) {
                    ARouter.getInstance()
                            .build(Router.ActivityScope.goodsPreferentialDetailActivity)
                            .withParcelable(CommonConstant.BundleKey.GOODS_ACTIVITY, entity)
                            .withString(CommonConstant.BundleKey.GOODS_ACTIVITY_CODE, entity.activityCode
                                    ?: entity.activityCode)
                            .navigation()
                    dismiss()
                } else {
                    context?.toast("活动已失效")
                }
            } ?: it.errorResponse?.let { errorResponse ->
                context?.toast(errorResponse.errorMessage)
            }
        }
    }

}