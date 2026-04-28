package com.sisyphe.order.activity.dialog

import android.annotation.SuppressLint
import android.content.DialogInterface
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.AddressViewModel
import com.gaea.viewModel.OrderViewModel
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.dismissLoading
import com.sisyphe.framework.event.AddressModifyEvent
import com.sisyphe.framework.showLoading
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.showNormalDialog
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.entity.OrderEntity
import com.sisyphe.gaea.entity.TitleEntity
import com.sisyphe.gaea.pojo.request.AddressShippingAllRequest
import com.sisyphe.gaea.pojo.request.PreCheckUpdateOrderAddressRequest
import com.sisyphe.gaea.pojo.response.UserAddressListResponseX

import com.sisyphe.framework.networkAvailable
import com.sisyphe.order.activity.adapter.OrderDetailModifyAddressAdapter
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import com.sisyphe.mobile.databinding.LibOrderDialogOrderDetailModifyAddressBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

/**
 * 商品详情-选择配送地址
 */
@AndroidEntryPoint
class OrderDetailModifyAddressDialog(
    private val orderEntity: OrderEntity? = null,
    private val backBlock: ((Boolean) -> Unit)? = null,
) : BaseDialogFragment() {

    private var binding: LibOrderDialogOrderDetailModifyAddressBinding? = null

    private val addressViewModel: AddressViewModel by viewModels()
    private val orderViewModel: OrderViewModel by viewModels()

    private val mAdapter by lazy {
        OrderDetailModifyAddressAdapter()
    }

    private var defaultSelectAddress: UserAddressListResponseX.DataBean? = null
    private var selectAddress: UserAddressListResponseX.DataBean? = null
    private var editAddress: UserAddressListResponseX.DataBean? = null


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = LibOrderDialogOrderDetailModifyAddressBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }
        initView()
    }

    @SuppressLint("SetTextI18n")
    private fun initView() {
        binding?.libOrderDialogOrderDetailModifyAddressBg?.apply {
            setRepeatClickListener {
                dismiss()
            }
        }
        binding?.libOrderDialogOrderDetailModifyAddressAdd?.apply {
            setRepeatClickListener {
                addAddress()
            }
        }
        binding?.libOrderDialogOrderDetailModifyAddressHintContent?.apply {
            text = if (orderEntity?.orderStatus == 1) {
                "提示：修改地址可能导致订单运费和参与活动变化。如有疑问，请联系客服"
            } else {
                "温馨提示：若发生运费变化、商品出库等将造成修改地址失败。如有疑问，请联系客服"
            }
        }

        mAdapter.setClickBlock { item, clickType ->
            when(clickType) {
                OrderDetailModifyAddressAdapter.ClickType.EDIT -> {
                    item?.let { editAddress(it) }
                }
                OrderDetailModifyAddressAdapter.ClickType.SELECT -> {
                    selectAddress = item
                }
            }
        }
        binding?.libOrderDialogOrderDetailModifyAddressRecycler?.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = mAdapter
            itemAnimator = null
        }

        binding?.libOrderDialogOrderDetailModifyAddressConfirm?.apply {
            setRepeatClickListener {
                selectAddress?.let {
                    if (it.addressId == defaultSelectAddress?.addressId) {
                        dismiss()
                    } else {
                        if (orderEntity?.orderStatus == 1) {
                            countFreight()
                        } else {
                            modifyAddress()
                        }
                    }
                } ?: run {
                    context.toast("请选择收货地址")
                }
            }
        }
        initFailed()

        initData()
    }

    private fun initData() {
        getAddressList()
    }

    /**
     * 获取收货地址列表
     */
    private fun getAddressList() {
        selectAddress = null
        addressViewModel.addressShippingAll(
            AddressShippingAllRequest(
                orderCode = orderEntity?.orderCode
            )
        ).observeForever {
            it.response?.let { response ->
                val data = mutableListOf<Any>()
                response.data?.originOrderConsigneeInfo?.let { entity ->
                    data.add(TitleEntity(
                        titleStr = "原地址"
                    ))
                    entity.isEnabled = false
                    data.add(entity)
                }
                if (!response.data?.availableAddresses.isNullOrEmpty()) {
                    data.add(TitleEntity(
                        titleStr = "可选地址",
                        hasBackground = true
                    ))
                    response.data?.availableAddresses?.forEach { entity ->
                        entity.isSelected = entity.defaultSelected
                        if (entity.isSelected) {
                            selectAddress = entity
                            defaultSelectAddress = entity
                        }
                        data.add(entity)
                    }
                }
                if (!response.data?.unavailableAddresses.isNullOrEmpty()) {
                    data.add(TitleEntity(
                        titleStr = "以下地址不可选"
                    ))
                    response.data?.unavailableAddresses?.forEach { entity ->
                        entity.isEnabled = false
                        data.add(entity)
                    }
                }
                mAdapter.setData(data)
                onFailed(FailedView.FAILED_NORMAL)
            } ?: it.errorResponse?.let { errorResponse ->
                context?.toast(errorResponse.errorMessage)
                onFailed(FailedView.V2_FAILED_FAIL)
            }
        }
    }

    /**
     * 编辑地址
     */
    private fun editAddress(data: UserAddressListResponseX.DataBean) {
        ARouter.getInstance().build(Router.ActivityScope.addressNewAct)
            .withInt(CommonConstant.BundleKey.NEWAADDRESS, 1)
            .withParcelable(CommonConstant.BundleKey.ADDRESS_MODEL, data)
            .navigation()
    }

    /**
     * 新增地址
     */
    private fun addAddress() {
        ARouter.getInstance().build(Router.ActivityScope.addressNewAct)
            .withInt(CommonConstant.BundleKey.NEWAADDRESS, 2)
            .navigation()
    }

    /**
     * 计算运费
     */
    private fun countFreight() {
        context?.showLoading()
        orderViewModel.preCheckUpdateOrderAddress(
            PreCheckUpdateOrderAddressRequest(
                addressDetail = selectAddress?.address,
                cityCode = selectAddress?.cityId.toString(),
                cityName = selectAddress?.cityName,
                consignee = selectAddress?.addressee,
                consigneePhone = selectAddress?.telephone,
                consigneePhoneAreaCode = selectAddress?.areaCode,
                districtCode = selectAddress?.areaId.toString(),
                districtName = selectAddress?.areaName,
                orderCode = orderEntity?.orderCode,
                provinceCode = selectAddress?.provinceId.toString(),
                provinceName = selectAddress?.provinceName,
                receiptLatitude = selectAddress?.lat,
                receiptLongitude = selectAddress?.lng,
            )
        ).observeForever {
            it.response?.let { response ->
                if (response.data?.shippingFeeChanged == true) {
                    context?.dismissLoading()
                    showFreightHintDialog(response.data?.shippingFeeChangeAmount ?: 0.0)
                } else {
                    modifyAddress()
                }
            } ?: it.errorResponse?.let { errorResponse ->
                context?.dismissLoading()
                context?.toast(errorResponse.errorMessage)
            }
        }
    }

    /**
     * 显示运费浮动提示
     */
    private fun showFreightHintDialog(money: Double) {
        val contentSpannable = SpannableStringBuilder()
        contentSpannable.apply {
            append("新地址将导致运费增加")
            append(String.format("%.2f", money), ForegroundColorSpan(Color.parseColor("#C50000")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
            append("元", ForegroundColorSpan(Color.parseColor("#C50000")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
            append("，是否确认继续操作？")
            setSpan(StyleSpan(Typeface.BOLD), 10, 10 + String.format("%.2f", money).length + 1, Spannable.SPAN_EXCLUSIVE_INCLUSIVE)
        }
        showNormalDialog(
            contentSpannableStr = contentSpannable,
            cancelStr = "确认",
            confirmStr = "取消",
            mFragmentManager = childFragmentManager
        ) {
            if (!it) {
                /* 确认 */
                modifyAddress()
            } else {
                /* 取消*/

            }
        }
    }

    /**
     * 修改地址
     */
    private fun modifyAddress() {
        orderViewModel.updateOrderAddress(
            PreCheckUpdateOrderAddressRequest(
                addressDetail = selectAddress?.address,
                cityCode = selectAddress?.cityId.toString(),
                cityName = selectAddress?.cityName,
                consignee = selectAddress?.addressee,
                consigneePhone = selectAddress?.telephone,
                consigneePhoneAreaCode = selectAddress?.areaCode,
                districtCode = selectAddress?.areaId.toString(),
                districtName = selectAddress?.areaName,
                orderCode = orderEntity?.orderCode,
                provinceCode = selectAddress?.provinceId.toString(),
                provinceName = selectAddress?.provinceName,
                receiptLatitude = selectAddress?.lat,
                receiptLongitude = selectAddress?.lng,
            )
        ).observeForever {
            it.response?.let { response ->
                if (response.data?.modificationSuccessful == true) {
                    context?.toast(response.data?.msg ?: "修改成功，收货信息稍后更新")
                    backBlock?.invoke(true)
                    dismiss()
                } else {
                    response.data?.msg?.let { it1 ->
                        modifyAddressFailed(it1)
                    } ?: run {
                        context?.toast("修改失败，请重试")
                    }
                }
            } ?: it.errorResponse?.let {
                context?.toast("修改失败，请重试")
            }
            context?.dismissLoading()
        }
    }

    /**
     * 修改地址失败
     */
    private fun modifyAddressFailed(contentStr: String) {
        showNormalDialog(
            titleStr = "修改失败",
            contentStr = contentStr,
            cancelAble = false,
            confirmStr = "我知道了",
            mFragmentManager = childFragmentManager
        )
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(any: AddressModifyEvent) {
        getAddressList()
//        if (editAddress?.addressId == any.addressBean?.addressId) {
//            any.addressBean?.let {
//                mAdapter.updateAddress(it)
//            }
//        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
    }

    private fun initFailed() {
        binding?.libOrderDialogOrderDetailModifyAddressFailed?.apply {
            setFailedDataTips("暂无地址，先添加您的地址吧")
            onFailed(FailedView.FAILED_NORMAL)
        }
    }

    private fun onFailed(failType: Int) {
        if (context.networkAvailable()) {
            /*有网络*/
            if ((binding?.libOrderDialogOrderDetailModifyAddressRecycler?.adapter?.itemCount ?: 0) <= 0) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    binding?.libOrderDialogOrderDetailModifyAddressFailed?.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    binding?.libOrderDialogOrderDetailModifyAddressFailed?.setFailedType(FailedView.V2_NO_ADDRESS)
                }
            } else {
                binding?.libOrderDialogOrderDetailModifyAddressFailed?.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            /*没有网络*/
            if ((binding?.libOrderDialogOrderDetailModifyAddressRecycler?.adapter?.itemCount ?: 0) <= 0) {
                binding?.libOrderDialogOrderDetailModifyAddressFailed?.setFailedType(FailedView.V2_NET_FAIL)
            }
            context?.toast("网络不可用，请稍后再试")
        }
    }
}