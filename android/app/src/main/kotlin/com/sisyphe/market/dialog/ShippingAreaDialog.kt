package com.sisyphe.market.dialog

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.gaea.viewModel.WorkManagerViewModel
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.entity.AreaEntity
import com.sisyphe.toolkit.CommonConstant
import dagger.hilt.android.AndroidEntryPoint
import com.sisyphe.mobile.databinding.LibMarketDialogShippingAreaBinding
import com.sisyphe.market.dialog.adapter.ShippingAreaAdapter
import com.poseidon.Poseidon
import com.sisyphe.toolkit.toast


/**
 * 商品详情-选择配送地址
 */
@AndroidEntryPoint
class ShippingAreaDialog(
    private val backBlock: ((Boolean) -> Unit)? = null,
) : BaseDialogFragment() {

    private var binding: LibMarketDialogShippingAreaBinding? = null

    private val workManagerViewModel: WorkManagerViewModel by viewModels()

    private val mAdapter by lazy {
        ShippingAreaAdapter()
    }

    private var selProvince: AreaEntity? = null
    private var selCity: AreaEntity? = null
    private var selCounty: AreaEntity? = null
    private var currentGrade = 0

    private var areaList = mutableListOf<AreaEntity>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = LibMarketDialogShippingAreaBinding.inflate(inflater, container, false)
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
            when (currentGrade) {
                0 -> {
                    selProvince = it
                    setAreaView(1)
                    selProvince?.child?.let { it1 -> mAdapter.setData(it1) }
                }
                1 -> {
                    selCity = it
                    setAreaView(2)
                    selCity?.child?.let { it1 -> mAdapter.setData(it1) }
                }
                2 -> {
                    selCounty = it
                }
            }
        }
        setAreaView(0)
        binding?.libMarketDialogShippingAreaRecycler?.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = mAdapter
            itemAnimator = null
        }
        binding?.libMarketDialogShippingAreaConfirm?.apply {
            setRepeatClickListener {
                selProvince?.let {
                    Poseidon.putObject(CommonConstant.SpKey.SHIPPING_AREA, it)
                    Poseidon.clear(CommonConstant.SpKey.SHIPPING_ADDRESS)
                }
                backBlock?.invoke(true)
            }
        }
        binding?.libMarketDialogShippingAreaProvince?.setRepeatClickListener {
            setAreaView(0)
            mAdapter.apply {
                setData(areaList)
                setSelectAreaId(selProvince?.code ?: "")
            }
        }
        binding?.libMarketDialogShippingAreaCity?.setRepeatClickListener {
            setAreaView(1)
            mAdapter.apply {
                selProvince?.child?.let { setData(it) }
                setSelectAreaId(selCity?.code ?: "")
            }
        }
        binding?.libMarketDialogShippingAreaCounty?.setRepeatClickListener {
            setAreaView(2)
            mAdapter.apply {
                selCity?.child?.let { setData(it) }
                setSelectAreaId(selCounty?.code ?: "")
            }
        }
    }

    private fun initData() {
        getAddressList()
    }

    /**
     * 获取收货地址列表
     */
    private fun getAddressList() {
        workManagerViewModel.getAddressList().observe(viewLifecycleOwner) {
            it.response?.let { response ->
                response.data?.let { it1 ->
                    areaList.apply {
                        clear()
                        addAll(it1)
                    }
                    mAdapter.setData(it1)
                }
            } ?: it.errorResponse?.let { errorResponse ->
                context?.toast(errorResponse.errorMessage)
            }
        }
    }

    private fun setAreaView(grade: Int) {
        currentGrade = grade
        binding?.libMarketDialogShippingAreaProvince?.visibility = View.GONE
        binding?.libMarketDialogShippingAreaProvinceLabel?.visibility = View.GONE
        binding?.libMarketDialogShippingAreaCity?.visibility = View.GONE
        binding?.libMarketDialogShippingAreaCityLabel?.visibility = View.GONE
        binding?.libMarketDialogShippingAreaCounty?.visibility = View.GONE
        binding?.libMarketDialogShippingAreaCountyLabel?.visibility = View.GONE
        when (grade) {
            0 -> {
                binding?.libMarketDialogShippingAreaProvince?.visibility = View.VISIBLE
                binding?.libMarketDialogShippingAreaProvince?.text = "请选择省"
                binding?.libMarketDialogShippingAreaProvinceLabel?.visibility = View.VISIBLE
            }
            1 -> {
                binding?.libMarketDialogShippingAreaProvince?.visibility = View.VISIBLE
                binding?.libMarketDialogShippingAreaCity?.visibility = View.VISIBLE
                binding?.libMarketDialogShippingAreaCity?.text = "请选择市"
                binding?.libMarketDialogShippingAreaCityLabel?.visibility = View.VISIBLE
            }
            2 -> {
                binding?.libMarketDialogShippingAreaProvince?.visibility = View.VISIBLE
                binding?.libMarketDialogShippingAreaCity?.visibility = View.VISIBLE
                binding?.libMarketDialogShippingAreaCounty?.visibility = View.VISIBLE
                binding?.libMarketDialogShippingAreaCounty?.text = "请选择区"
                binding?.libMarketDialogShippingAreaCountyLabel?.visibility = View.VISIBLE
            }
        }
    }
}