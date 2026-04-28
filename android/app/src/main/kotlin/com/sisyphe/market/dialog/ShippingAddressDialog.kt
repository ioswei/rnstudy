package com.sisyphe.market.dialog

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.gaea.viewModel.AddressViewModel
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.pojo.response.UserAddressListResponseX
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import com.sisyphe.mobile.databinding.LibMarketDialogShippingAddressBinding
import com.sisyphe.market.dialog.adapter.ShippingAddressAdapter

import com.poseidon.Poseidon
import com.sisyphe.framework.networkAvailable


/**
 * 商品详情-选择配送地址
 */
@AndroidEntryPoint
class ShippingAddressDialog(
    private val backBlock: ((Boolean) -> Unit)? = null,
) : BaseDialogFragment() {

    private var binding: LibMarketDialogShippingAddressBinding? = null

    private val addressViewModel: AddressViewModel by viewModels()

    private val mAdapter by lazy {
        ShippingAddressAdapter()
    }


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = LibMarketDialogShippingAddressBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()
        initData()
    }

    @SuppressLint("SetTextI18n")
    private fun initView() {
        mAdapter.setClickBlock {
            Poseidon.putObject(CommonConstant.SpKey.SHIPPING_ADDRESS, it)
            Poseidon.clear(CommonConstant.SpKey.SHIPPING_AREA)
            backBlock?.invoke(true)
            dismiss()
        }

        binding?.libMarketDialogShippingAddressBg?.setRepeatClickListener {
            dismiss()
        }

        binding?.libMarketDialogShippingAddressRecycler?.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = mAdapter
            itemAnimator = null
        }

        binding?.libMarketDialogShippingAddressOther?.apply {
            setRepeatClickListener {
                backBlock?.invoke(false)
                dismiss()
            }
        }

        initFailed()
    }

    private fun initData() {
        val addressEntity = Poseidon.getObject(CommonConstant.SpKey.SHIPPING_ADDRESS, UserAddressListResponseX.DataBean::class.java)
        mAdapter.setSelectAddressId(addressEntity?.addressId ?: "")

        getAddressList()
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
        binding?.libMarketDialogShippingAddressFailed?.apply {
            setFailedDataTips("暂无地址，先添加您的地址吧")
            onFailed(FailedView.FAILED_NORMAL)
        }
    }

    private fun onFailed(failType: Int) {
        if (context.networkAvailable()) {
            /*有网络*/
            if ((binding?.libMarketDialogShippingAddressRecycler?.adapter?.itemCount ?: 0) <= 0) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    binding?.libMarketDialogShippingAddressFailed?.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    binding?.libMarketDialogShippingAddressFailed?.setFailedType(FailedView.V2_NO_ADDRESS)
                }
            } else {
                binding?.libMarketDialogShippingAddressFailed?.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            /*没有网络*/
            if ((binding?.libMarketDialogShippingAddressRecycler?.adapter?.itemCount ?: 0) <= 0) {
                binding?.libMarketDialogShippingAddressFailed?.setFailedType(FailedView.V2_NET_FAIL)
            }
            context?.toast("网络不可用，请稍后再试")
        }
    }
}