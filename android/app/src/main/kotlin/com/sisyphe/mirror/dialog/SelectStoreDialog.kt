package com.sisyphe.mirror.dialog

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.core.app.ActivityCompat
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.MirrorViewModel
import com.sisyphe.framework.IMirrorDialogGlue
import com.sisyphe.framework.InputMethodTool
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.event.SelectStoreLocationEvent
import com.sisyphe.framework.location
import com.sisyphe.framework.networkAvailable
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.pojo.mirror.request.MirrorListRequest
import com.sisyphe.gaea.pojo.mirror.request.MirrorSearchRequest
import com.sisyphe.gaea.pojo.mirror.response.MirrorStoreListResponse
import com.sisyphe.gaea.pojo.response.CityListResponse
import com.sisyphe.mirror.adapter.SelectStoreAdapter
import com.sisyphe.mobile.databinding.LibMirrorDialogSelectStoreBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus

/**
 * 选择门店
 */
@AndroidEntryPoint
class SelectStoreDialog(
    private val configBean: IMirrorDialogGlue.ConfigBean?,
    private val blockBean: IMirrorDialogGlue.BlockBean?,
    private val clickBlock: ((IMirrorDialogGlue.ConfigBean) -> Unit)? = null
) : BaseDialogFragment() {

    private var binding: LibMirrorDialogSelectStoreBinding? = null

    private val mirrorViewModel: MirrorViewModel by viewModels()

    private var isRequestPermission = false

    private var userCity: CityListResponse.CityBean? = null
    private var currentCity: CityListResponse.CityBean? = null

    private var mAdapter: SelectStoreAdapter? = null

    private var pageIndex: Int = 1
    private var pageSize: Int = 10
    private var searchStr: String = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibMirrorDialogSelectStoreBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()
        initData()
    }

    override fun onResume() {
        super.onResume()
        if (isRequestPermission
            && PackageManager.PERMISSION_GRANTED == context?.let { ActivityCompat.checkSelfPermission(it, Manifest.permission.ACCESS_FINE_LOCATION) }
        ) {
            EventBus.getDefault().post(SelectStoreLocationEvent())
            requestLocation()
        }
    }

    private fun initView() {
        mAdapter = SelectStoreAdapter().apply {
            setClickBlock { storeInfoEntity ->
                if (configBean?.comeFromInfo == 3) {
                    configBean.storeInfoEntity = storeInfoEntity
                    clickBlock?.invoke(configBean)
                    dismiss()
                } else {
                    blockBean?.storeCallback?.invoke(IMirrorDialogGlue.BackBean(isDismiss = true))
                    configBean?.comeFromInfo = 3
                    if (storeInfoEntity.stationCode.isNotEmpty()) {
                        ARouter.getInstance().build(Router.ActivityScope.indoorMapSearchActivity)
                            .withString(CommonConstant.BundleKey.STATION_CODE, storeInfoEntity.stationCode)
                            .withString(CommonConstant.BundleKey.STATION_NAME, storeInfoEntity.showName)
                            .navigation()
                    }
                    dismiss()
                }
            }
        }
        binding?.libMirrorDialogSelectStoreContent?.apply {
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            adapter = mAdapter
        }

        binding?.libMirrorDialogSelectStoreSearch?.apply {
            addTextChangedListener {
                binding?.libMirrorDialogSelectStoreSearchClear?.visibility = if (this.text.toString().isNotEmpty()) {
                    View.VISIBLE
                } else {
                    getStoreList()
                    View.GONE
                }
            }
            setOnEditorActionListener { textView, i, _ ->
                if (i == EditorInfo.IME_ACTION_SEARCH) {
                    searchStr = textView.text.toString()
                    if (searchStr.isEmpty()) {
                        context?.toast("请输入搜索内容")
                    } else {
                        InputMethodTool.hideSoftInput(context, this)
                        refreshData()
                    }
                }
                false
            }
        }
        binding?.libMirrorDialogSelectStoreSearchClear?.apply {
            setRepeatClickListener {
                binding?.libMirrorDialogSelectStoreSearch?.setText("")
            }
        }

        binding?.libMirrorDialogSelectStoreRefresh?.apply {
            setOnRefreshListener {
                refreshData()
            }
            setOnLoadMoreListener {
                searchStoreList(false)
            }
        }

        binding?.libMirrorDialogSelectStoreOpenLocation?.apply {
            setRepeatClickListener {
                isRequestPermission = true
                startActivity(Intent().apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    action = "android.settings.APPLICATION_DETAILS_SETTINGS"
                    data = Uri.fromParts("package", requireContext().packageName, null)
                })
            }
        }

        binding?.libMirrorDialogSelectStoreLocation?.apply {
            setRepeatClickListener {
                showSelectCity()
            }
        }

        binding?.libMirrorDialogSelectStoreRoot?.setRepeatClickListener { }
        binding?.libMirrorDialogSelectStoreRootView?.setRepeatClickListener {
            dismiss()
        }
        binding?.libMirrorDialogSelectStoreBack?.setRepeatClickListener {
            dismiss()
        }

        initFailedView()
    }

    private fun initData() {
        getLocation()
    }

    private fun refreshData() {
        if (searchStr.isEmpty()) {
            getStoreList()
        } else {
            searchStoreList()
        }
    }

    private fun getLocation() {
        if (PackageManager.PERMISSION_GRANTED == context?.let { ActivityCompat.checkSelfPermission(it, Manifest.permission.ACCESS_FINE_LOCATION) }) {
            requestLocation()
        } else {
            binding?.libMirrorDialogSelectStoreHintCl?.visibility = View.VISIBLE
            binding?.libMirrorDialogSelectStoreRefresh?.apply {
                setEnableLoadMore(false)
                setEnableRefresh(false)
            }
            onFailed(FailedView.V2_NO_LOCATION)
        }
    }

    private fun requestLocation() {
        onFailed(FailedView.FAILED_NORMAL)
        context?.location {
            userCity = CityListResponse.CityBean(
                cityAddress = it.address,
                cityAddressName = it.city,
                provinceAddressName = it.province,
                latitude = it.latitude,
                longitude = it.longitude
            )
            if (currentCity == null) {
                currentCity = userCity
            }
            setCityName()
        }
    }

    private fun showSelectCity() {
        val selectCityDialog = SelectCityDialog {
            if ((userCity?.cityAddressName ?: "") == it.cityAddressName) {
                this.currentCity = userCity
            } else {
                this.currentCity = it
                binding?.libMirrorDialogSelectStoreSearch?.setText("")
                searchStr = ""
            }
            setCityName()
        }
        selectCityDialog.open(childFragmentManager)
    }

    private fun setCityName() {
        val cityName = if ((currentCity?.cityAddressName?.length ?: 0) > 7) {
            "${currentCity?.cityAddressName?.substring(0, 6)}..."
        } else {
            currentCity?.cityAddressName ?: ""
        }
        binding?.libMirrorDialogSelectStoreLocation?.text = cityName
        if (cityName.isNotEmpty()) {
            binding?.libMirrorDialogSelectStoreRefresh?.apply {
                setEnableRefresh(true)
                setEnableLoadMore(true)
            }
            binding?.libMirrorDialogSelectStoreHintCl?.visibility = View.GONE
            getStoreList()
        }
    }

    private fun getStoreList() {
        if (currentCity != null) {
            val params = MirrorListRequest(
                cityAddressName = currentCity?.cityAddressName?.trimEnd { '市' == it },
                provinceAddressName = currentCity?.provinceAddressName?.trimEnd { '省' == it },
                glatitude = userCity?.latitude ?: 0.0,
                glongitude = userCity?.longitude ?: 0.0,
                isCurrentCity = userCity?.cityAddressName == currentCity?.cityAddressName,
                resultType = "CITY",
                isFilter = true,
            )
            mirrorViewModel.requestMirrorStoreList(params).observe(viewLifecycleOwner) {
                it.response?.let { response ->
                    binding?.libMirrorDialogSelectStoreHeadContent?.apply {
                        text = if (response.data.stationInfoType == MirrorStoreListResponse.MirrorStoreListEntity.StationInfoType.RECOMMEND) {
                            "推荐门店"
                        } else {
                            "附近门店"
                        }
                    }
                    mAdapter?.apply {
                        setHeadData(
                            SelectStoreAdapter.HeadBean(
                                if (response.data.stationInfoType == MirrorStoreListResponse.MirrorStoreListEntity.StationInfoType.RECOMMEND) {
                                    "推荐门店"
                                } else {
                                    "附近门店"
                                }
                            )
                        )
                        setBodyData(response.data.list)
                        setFoodData(
                            if (response.data.list.size > 0) {
                                SelectStoreAdapter.FoodBean("已显示全部门店")
                            } else {
                                null
                            }
                        )
                    }
                    binding?.libMirrorDialogSelectStoreRefresh?.apply {
                        finishRefresh()
                        finishLoadMore()
                        setEnableLoadMore(false)
                    }
                    onFailed(FailedView.FAILED_NORMAL)
                } ?: it.errorResponse?.let { errorResponse ->
                    context?.toast(errorResponse.errorMessage)
                    onFailed(FailedView.FAILED_FAIL)
                }
            }
        }
    }

    private fun searchStoreList(isFirstPage: Boolean = true) {
        if (searchStr.isEmpty()) return
        if (isFirstPage) {
            pageIndex = 1
            binding?.libMirrorDialogSelectStoreHeadContent?.apply {
                text = "门店结果"
            }
            mAdapter?.apply {
                setHeadData(SelectStoreAdapter.HeadBean("门店结果"))
                setBodyData(mutableListOf())
                setFoodData(null)
            }
            binding?.libMirrorDialogSelectStoreRefresh?.setEnableLoadMore(true)
        } else {
            pageIndex += 1
        }
        val params = MirrorSearchRequest(
            cityAddressName = userCity?.cityAddressName?.trimEnd { '市' == it },
            showName = searchStr,
            pageNum = pageIndex,
            pageSize = pageSize,
            glatitude = userCity?.latitude ?: 0.0,
            glongitude = userCity?.longitude ?: 0.0,
            isFilter = true,
        )
        mirrorViewModel.searchMirrorList(params).observe(viewLifecycleOwner) {
            it.response?.let { response ->
                mAdapter?.apply {
                    if (pageIndex == 1) {
                        setBodyData(response.data.records)
                    } else {
                        updateBodyData(response.data.records)
                    }
                    if (!response.data.hasNextPage && (mAdapter?.itemCount ?: 0) > 1) {
                        setFoodData(SelectStoreAdapter.FoodBean("已显示完全部门店结果"))
                        binding?.libMirrorDialogSelectStoreRefresh?.setEnableLoadMore(false)
                    }
                }
                binding?.libMirrorDialogSelectStoreRefresh?.apply {
                    finishRefresh()
                    finishLoadMore()
                }
                onFailed(FailedView.FAILED_NORMAL)
            } ?: it.errorResponse?.let { errorResponse ->
                context?.toast(errorResponse.errorMessage)
                onFailed(FailedView.FAILED_FAIL)
            }
        }
    }

    fun open(fm: FragmentManager) {
        show(fm, "${SelectStoreDialog::class.simpleName}_${System.currentTimeMillis()}")
    }

    private fun initFailedView() {
        binding?.libMirrorDialogSelectStoreFailed?.setRefreshShow(true)
        binding?.libMirrorDialogSelectStoreFailed?.setViewBackGround(Color.parseColor("#00FFFFFF"))
        binding?.libMirrorDialogSelectStoreFailed?.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                binding?.libMirrorDialogSelectStoreRefresh?.autoRefresh()
            }
        })
        onFailed(FailedView.FAILED_NORMAL)
    }

    private fun onFailed(failType: Int) {
        if (context.networkAvailable()) {
            /*有网络*/
            if ((binding?.libMirrorDialogSelectStoreContent?.adapter?.itemCount ?: 0) == 0) {
                when (failType) {
                    FailedView.V2_FAILED_FAIL -> {
                        binding?.libMirrorDialogSelectStoreFailed?.setFailedType(FailedView.V2_FAILED_FAIL)
                    }

                    FailedView.V2_NO_LOCATION -> {
                        binding?.libMirrorDialogSelectStoreFailed?.setFailedDataTips("请开启定位再试")
                        binding?.libMirrorDialogSelectStoreFailed?.setFailedType(FailedView.V2_NO_LOCATION)
                    }

                    else -> {
                        binding?.libMirrorDialogSelectStoreFailed?.setFailedDataTips("门店还在建设中，敬请期待")
                        binding?.libMirrorDialogSelectStoreFailed?.setFailedType(FailedView.V2_CREATE_STORE)
                    }
                }
            } else if ((binding?.libMirrorDialogSelectStoreContent?.adapter?.itemCount ?: 0) == 1) {
                binding?.libMirrorDialogSelectStoreFailed?.setFailedDataTips("门店还在建设中，敬请期待")
                binding?.libMirrorDialogSelectStoreFailed?.setFailedType(FailedView.V2_CREATE_STORE)
            } else {
                binding?.libMirrorDialogSelectStoreFailed?.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            /*没有网络*/
            if (binding?.libMirrorDialogSelectStoreContent?.adapter?.itemCount == 0) {
                binding?.libMirrorDialogSelectStoreFailed?.setFailedType(FailedView.V2_NET_FAIL)
            }
            context?.toast("网络不可用，请稍后再试")
        }
    }
}