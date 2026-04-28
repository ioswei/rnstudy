package com.sisyphe.order.activity.shopping.dialog

import android.annotation.SuppressLint
import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.AddressViewModel
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.event.AddressModifyEvent
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.pojo.response.UserAddressListResponseX

import com.sisyphe.framework.networkAvailable
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import com.sisyphe.order.activity.shopping.adapter.ShippingAddressAdapter
import com.sisyphe.mobile.databinding.LibOrderDialogShippingAddressBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode


/**
 * 商品详情-选择配送地址
 */
@AndroidEntryPoint
class ShippingAddressDialog(
    private val selAddressId: String = "",
    private val backBlock: ((UserAddressListResponseX.DataBean) -> Unit)? = null,
) : BaseDialogFragment() {

    private var binding: LibOrderDialogShippingAddressBinding? = null

    private val addressViewModel: AddressViewModel by viewModels()

    private val mAdapter by lazy {
        ShippingAddressAdapter()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = LibOrderDialogShippingAddressBinding.inflate(inflater, container, false)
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
        mAdapter.setClickBlock { type, item ->
            if (type == 1) {
                backBlock?.invoke(item)
                dismiss()
            } else {
                ARouter.getInstance().build(Router.ActivityScope.addressNewAct)
                    .withParcelable(CommonConstant.BundleKey.ADDRESS_MODEL, item)
                    .withInt(CommonConstant.BundleKey.NEWAADDRESS, 1)
                    .navigation()
            }
        }
        binding?.libOrderDialogShippingAddressBg?.setRepeatClickListener {
            dismiss()
        }

        binding?.libOrderDialogShippingAddressRecycler?.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = mAdapter
            itemAnimator = null
        }

        binding?.libOrderDialogShippingAddressOther?.apply {
            setRepeatClickListener {
                ARouter.getInstance().build(Router.ActivityScope.addressNewAct)
                    .withInt(CommonConstant.BundleKey.NEWAADDRESS, 2)
                    .navigation()
            }
        }
        initFailed()
    }

    private fun initData() {
        mAdapter.setSelAddressId(selAddressId)

        getAddressList()
    }

    override fun onResume() {
        super.onResume()
        initData()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(any: AddressModifyEvent) {
        if (selAddressId == any.addressBean?.addressId) {
            any.addressBean?.let { backBlock?.invoke(it) }
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
    }

    /**
     * 获取收货地址列表
     */
    private fun getAddressList() {
        addressViewModel.userAddressList().observeForever {
            it.response?.let { response ->
                mAdapter.setData(response.data)
                onFailed(FailedView.FAILED_NORMAL)
            } ?: it.errorResponse?.let { errorResponse ->
                context?.toast(errorResponse.errorMessage)
                onFailed(FailedView.V2_FAILED_FAIL)
            }
        }
    }

    private fun initFailed() {
        binding?.libOrderDialogShippingAddressFailed?.apply {
            setFailedDataTips("暂无地址，先添加您的地址吧")
            onFailed(FailedView.FAILED_NORMAL)
        }
    }

    private fun onFailed(failType: Int) {
        if (context.networkAvailable()) {
            /*有网络*/
            if ((binding?.libOrderDialogShippingAddressRecycler?.adapter?.itemCount ?: 0) <= 0) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    binding?.libOrderDialogShippingAddressFailed?.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    binding?.libOrderDialogShippingAddressFailed?.setFailedType(FailedView.V2_NO_ADDRESS)
                }
            } else {
                binding?.libOrderDialogShippingAddressFailed?.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            /*没有网络*/
            if ((binding?.libOrderDialogShippingAddressRecycler?.adapter?.itemCount ?: 0) <= 0) {
                binding?.libOrderDialogShippingAddressFailed?.setFailedType(FailedView.V2_NET_FAIL)
            }
            context?.toast("网络不可用，请稍后再试")
        }
    }
}