package com.sisyphe.mirror.view

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityCompat
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.MirrorViewModel
import com.sisyphe.framework.IMirrorDialogGlue
import com.sisyphe.framework.InputMethodTool
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.location
import com.sisyphe.framework.networkAvailable
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.gaea.pojo.mirror.request.MirrorListRequest
import com.sisyphe.gaea.pojo.mirror.request.MirrorSearchRequest
import com.sisyphe.gaea.pojo.mirror.response.MirrorStoreListResponse
import com.sisyphe.gaea.pojo.request.StoreListRequest
import com.sisyphe.gaea.pojo.response.CityListResponse
import com.sisyphe.mirror.adapter.SelectStoreAdapter
import com.sisyphe.mobile.databinding.LibMirrorViewSelectStoreBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import com.sisyphe.toolkit.urlDecode
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONObject
import javax.inject.Inject

@AndroidEntryPoint
class SelectStoreView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding =
        LibMirrorViewSelectStoreBinding.inflate(LayoutInflater.from(context), this, true)

    private var mirrorViewModel: MirrorViewModel? = null

    private var configBean: IMirrorDialogGlue.ConfigBean? = null
    private var blockBean: IMirrorDialogGlue.BlockBean? = null

    private var isRequestPermission = false

    private var userCity: CityListResponse.CityBean? = null
    private var currentCity: CityListResponse.CityBean? = null

    @Inject
    lateinit var mAdapter: SelectStoreAdapter

    private var pageIndex: Int = 1
    private var pageSize: Int = 10
    private var searchStr: String = ""

    private var clickBlock: (BlockType, IMirrorDialogGlue.ConfigBean?) -> Unit = { _, _ -> }

    //用于本地搜索处理
    private var storeInfoEntityList = mutableListOf<StoreInfoEntity>()

    init {
        initView()
    }

    fun bindData(
        configBean: IMirrorDialogGlue.ConfigBean?,
        blockBean: IMirrorDialogGlue.BlockBean?,
        mirrorViewModel: MirrorViewModel
    ) {
        this.configBean = configBean
        this.blockBean = blockBean
        this.mirrorViewModel = mirrorViewModel
        initData()

        binding.libMirrorDialogSelectStoreBack.apply {
            binding.libMirrorDialogSelectStoreBack.visibility = if (configBean?.comeFromInfo == 6) {
                View.INVISIBLE
            } else {
                View.VISIBLE
            }
        }
    }

    fun setOnStoreItemClickListener(clickBlock: (BlockType, IMirrorDialogGlue.ConfigBean?) -> Unit) {
        this.clickBlock = clickBlock
    }

    /**
     * 使用页面在OnResume发放调用
     */
    fun onResume() {
        if (isRequestPermission
            && PackageManager.PERMISSION_GRANTED == context?.let {
                ActivityCompat.checkSelfPermission(
                    it,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            }
        ) {
            isRequestPermission = false
            requestLocation()
        }
    }

    /**
     * 设置选中城市
     */
    fun setSelectCity(cityBean: CityListResponse.CityBean) {
        if ((userCity?.cityAddressName ?: "") == cityBean.cityAddressName) {
            this.currentCity = userCity
        } else {
            this.currentCity = cityBean
            binding.libMirrorDialogSelectStoreSearch.setText("")
            searchStr = ""
        }
        setCityName()
    }

    private fun initView() {
        binding.libMirrorDialogSelectStoreContent.apply {
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            adapter = mAdapter.apply {
                setClickBlock { storeInfoEntity ->
                    when (configBean?.comeFromInfo) {
                        2 -> {
                            configBean?.storeInfoEntity = storeInfoEntity
                            clickBlock.invoke(BlockType.TYPE_RESULT, configBean)
                        }

                        4 -> {
                            configBean?.storeInfoEntity = storeInfoEntity
                            blockBean?.storeCallback?.invoke(
                                IMirrorDialogGlue.BackBean(
                                    storeInfoEntity = storeInfoEntity,
                                    isDismiss = true
                                )
                            )

                            binding.libMirrorDialogSelectStoreBack.performClick()
                        }

                        6 -> {
                            configBean?.storeInfoEntity = storeInfoEntity
                            blockBean?.storeCallback?.invoke(
                                IMirrorDialogGlue.BackBean(
                                    storeInfoEntity = storeInfoEntity,
                                    isDismiss = true
                                )
                            )

                            binding.libMirrorDialogSelectStoreBack.performClick()
                        }

                        else -> {
                            blockBean?.storeCallback?.invoke(IMirrorDialogGlue.BackBean(isDismiss = true))
                            configBean?.storeInfoEntity = storeInfoEntity
                            if (storeInfoEntity.stationCode.isNotEmpty()) {
                                ARouter.getInstance()
                                    .build(Router.ActivityScope.indoorMapSearchActivity)
                                    .withString(
                                        CommonConstant.BundleKey.STATION_CODE,
                                        storeInfoEntity.stationCode
                                    )
                                    .withString(
                                        CommonConstant.BundleKey.STATION_NAME,
                                        storeInfoEntity.showName
                                    )
                                    .navigation()
                            }

                            binding.libMirrorDialogSelectStoreBack.performClick()
                        }
                    }
                }
            }
        }

        binding.libMirrorDialogSelectStoreSearch.apply {
            addTextChangedListener {
                binding.libMirrorDialogSelectStoreSearchClear.visibility =
                    if (this.text.toString().isNotEmpty()) {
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
                        if (configBean?.comeFromInfo == 6) {
                            queryStoreList()
                        } else {
                            refreshData()
                        }
                    }
                }
                false
            }
        }
        binding.libMirrorDialogSelectStoreSearchClear.apply {
            setRepeatClickListener {
                binding.libMirrorDialogSelectStoreSearch.setText("")
                //按照测试要求修改(ykq):清除搜索字段重新执行搜索门店
                searchStr = ""
                refreshData()
            }
        }

        binding.libMirrorDialogSelectStoreRefresh.apply {
            setOnRefreshListener {
                refreshData()
            }
            setOnLoadMoreListener {
                if (configBean?.comeFromInfo == 6) {
                    // 初音活动，一次性加载，无分页，不需要加载更多
                } else {
                    searchStoreList(false)
                }
            }
        }
        binding.libMirrorViewSelectStoreNoPermissionGrantButton.apply {
            setRepeatClickListener {
                isRequestPermission = true
                context.startActivity(Intent().apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    action = "android.settings.APPLICATION_DETAILS_SETTINGS"
                    data = Uri.fromParts("package", context.packageName, null)
                })
            }
        }

        binding.libMirrorDialogSelectStoreLocation.apply {
            setRepeatClickListener {
                isRequestPermission = true
                showSelectCity()
            }
        }

        binding.libMirrorDialogSelectStoreRoot.apply {
            layoutParams = (layoutParams as LayoutParams).apply {
                setMargins(0, 50.roundPx(), 0, 0)
            }
        }

        binding.libMirrorDialogSelectStoreRoot.setRepeatClickListener { }
        binding.libMirrorDialogSelectStoreRootView.setRepeatClickListener {
            binding.libMirrorDialogSelectStoreBack.performClick()
        }
        binding.libMirrorDialogSelectStoreBack.setRepeatClickListener {
            clickBlock.invoke(BlockType.TYPE_BACK, null)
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
            if (configBean?.comeFromInfo == 6) {
                getActionStoreList()
            } else {
                searchStoreList()
            }
        }
    }

    private fun getLocation() {
        if (PackageManager.PERMISSION_GRANTED == context?.let {
                ActivityCompat.checkSelfPermission(
                    it,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            }) {
            requestLocation()
        } else {
            binding.libMirrorViewSelectStoreNoPermissionContainer.visibility = View.VISIBLE
            binding.libMirrorDialogSelectStoreRefresh.apply {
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
        clickBlock.invoke(BlockType.TYPE_SELECT_CITY, null)
    }

    private fun setCityName() {
        val cityName = if ((currentCity?.cityAddressName?.length ?: 0) > 7) {
            "${currentCity?.cityAddressName?.substring(0, 6)}..."
        } else {
            currentCity?.cityAddressName ?: ""
        }
        binding.libMirrorDialogSelectStoreLocation.text = cityName
        if (cityName.isNotEmpty()) {
            binding.libMirrorDialogSelectStoreRefresh.apply {
                setEnableRefresh(true)
                setEnableLoadMore(true)
            }
            binding.libMirrorViewSelectStoreNoPermissionContainer.visibility = View.GONE
            getStoreList()
        }
    }

    private fun getStoreList() {
        if (configBean?.comeFromInfo == 6) {
            getActionStoreList()
        } else {
            getNormalStoreList()
        }
    }

    /**
     * 默认门店搜索
     */
    private fun getNormalStoreList() {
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
            mirrorViewModel?.requestMirrorStoreList(params)?.observeForever {
                it.response?.let { response ->
                    binding.libMirrorDialogSelectStoreHeadContent.apply {
                        text =
                            if (response.data.stationInfoType == MirrorStoreListResponse.MirrorStoreListEntity.StationInfoType.RECOMMEND) {
                                "推荐门店"
                            } else {
                                "附近门店"
                            }
                    }
                    mAdapter.apply {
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
                    binding.libMirrorDialogSelectStoreRefresh.apply {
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

    /**
     * 初音活动门店搜索
     */
    private fun getActionStoreList() {
        if (currentCity != null && configBean?.jsData != null) {
            val jsonObject = JSONObject(configBean?.jsData.urlDecode())
            val located = jsonObject.optBoolean("located")
            val preSaleId = jsonObject.optString("preSaleId")
            val preSaleSkuCode = jsonObject.optString("preSaleSkuCode")
            val params = StoreListRequest(
                glatitude = userCity?.latitude ?: 0.0,
                glongitude = userCity?.longitude ?: 0.0,
                cityAddressName = currentCity?.cityAddressName?.trimEnd { '市' == it },
                filterStock = true,
                located = located,
                preSaleId = preSaleId,
                preSaleSkuCode = preSaleSkuCode
            )
            mirrorViewModel?.getStoreListAddress(params)?.observeForever {
                it.response?.let { response ->
                    binding.libMirrorDialogSelectStoreHeadContent.apply {
                        text = if (userCity?.cityAddressName != currentCity?.cityAddressName) {
                            "推荐门店"
                        } else {
                            "附近门店"
                        }
                    }
                    mAdapter.apply {
                        setHeadData(
                            SelectStoreAdapter.HeadBean(
                                if (userCity?.cityAddressName != currentCity?.cityAddressName) {
                                    "推荐门店"
                                } else {
                                    "附近门店"
                                }
                            )
                        )
                        storeInfoEntityList.clear()
                        storeInfoEntityList.addAll(response.data)
                        val showData = if (searchStr.isNotEmpty()) {
                            storeInfoEntityList.filter { entity ->
                                entity.showName.contains(searchStr)
                            }
                        } else {
                            response.data
                        }
                        setBodyData(showData.toMutableList())
                        setFoodData(
                            if (response.data.size > 0) {
                                SelectStoreAdapter.FoodBean("已显示全部门店")
                            } else {
                                null
                            }
                        )
                    }
                    binding.libMirrorDialogSelectStoreRefresh.apply {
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
        // showName 不能为空，为空的时候不调用接口
        if (searchStr.isEmpty()) return
        if (isFirstPage) {
            pageIndex = 1
            binding.libMirrorDialogSelectStoreHeadContent.apply {
                text = "门店结果"
            }
            mAdapter.apply {
                setHeadData(SelectStoreAdapter.HeadBean("门店结果"))
                setBodyData(mutableListOf())
                setFoodData(null)
            }
            binding.libMirrorDialogSelectStoreRefresh.setEnableLoadMore(true)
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
        mirrorViewModel?.searchMirrorList(params)?.observeForever {
            it.response?.let { response ->
                mAdapter.apply {
                    if (pageIndex == 1) {
                        setBodyData(response.data.records)
                    } else {
                        updateBodyData(response.data.records)
                    }
                    if (!response.data.hasNextPage && mAdapter.itemCount > 1) {
                        setFoodData(SelectStoreAdapter.FoodBean("已显示完全部门店结果"))
                        binding.libMirrorDialogSelectStoreRefresh.setEnableLoadMore(false)
                    }
                }
                binding.libMirrorDialogSelectStoreRefresh.apply {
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

    private fun queryStoreList() {
        val queryStoreInfoList = storeInfoEntityList.filter { it.showName.contains(searchStr) }
        mAdapter.apply {
            setBodyData(queryStoreInfoList.toMutableList())
            setFoodData(SelectStoreAdapter.FoodBean("已显示完全部门店结果"))
            binding.libMirrorDialogSelectStoreRefresh.setEnableLoadMore(false)
        }
    }

    private fun initFailedView() {
        binding.libMirrorDialogSelectStoreFailed.setRefreshShow(true)
        binding.libMirrorDialogSelectStoreFailed.setViewBackGround(Color.parseColor("#00FFFFFF"))
        binding.libMirrorDialogSelectStoreFailed.setOnRefreshClickListener(object :
            FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                binding.libMirrorDialogSelectStoreRefresh.autoRefresh()
            }
        })
        onFailed(FailedView.FAILED_NORMAL)
    }

    private fun onFailed(failType: Int) {
        if (context.networkAvailable()) {
            /*有网络*/
            if ((binding.libMirrorDialogSelectStoreContent.adapter?.itemCount ?: 0) == 0) {
                when (failType) {
                    FailedView.V2_FAILED_FAIL -> {
                        binding.libMirrorDialogSelectStoreFailed.setFailedType(FailedView.V2_FAILED_FAIL)
                    }

                    FailedView.V2_NO_LOCATION -> {
                        binding.libMirrorDialogSelectStoreFailed.setFailedDataTips("请开启定位再试")
                        binding.libMirrorDialogSelectStoreFailed.setFailedType(FailedView.V2_NO_LOCATION)
                    }

                    else -> {
                        binding.libMirrorDialogSelectStoreFailed.setFailedDataTips("门店还在建设中，敬请期待")
                        binding.libMirrorDialogSelectStoreFailed.setFailedType(FailedView.V2_CREATE_STORE)
                    }
                }
            } else {
                binding.libMirrorDialogSelectStoreFailed.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            /*没有网络*/
            if (binding.libMirrorDialogSelectStoreContent.adapter?.itemCount == 0) {
                binding.libMirrorDialogSelectStoreFailed.setFailedType(FailedView.V2_NET_FAIL)
            }
            context?.toast("网络不可用，请稍后再试")
        }
    }

    enum class BlockType {
        /**
         * 返回
         */
        TYPE_BACK,

        /**
         * 结果
         */
        TYPE_RESULT,

        /**
         * 选择城市
         */
        TYPE_SELECT_CITY,
    }

}