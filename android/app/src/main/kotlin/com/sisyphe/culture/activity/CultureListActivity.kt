package com.sisyphe.culture.activity

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.ethanhua.skeleton.ViewSkeletonScreen
import com.gaea.viewModel.SearchViewModel
import com.lego.LegoSkeleton
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_title_03_500
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.culture.adapter.CultureListAdapter
import com.sisyphe.culture.viewmodel.SubscriberManagementViewModel
import com.sisyphe.mobile.databinding.LibCultureActivityCultureListBinding
import com.sisyphe.framework.dialog.PermissionDescriptionDialog
import com.sisyphe.framework.dialog.PermissionDescriptionDialogHelper
import com.sisyphe.framework.event.SelectCityEvent
import com.sisyphe.framework.location
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.pojo.request.CityCultureActivityListRequest
import com.sisyphe.gaea.pojo.request.SearchShadingRequest
import com.sisyphe.gaea.pojo.response.CityListResponse
import com.sisyphe.framework.networkAvailable
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject

@AndroidEntryPoint
@Route(path = Router.ActivityScope.cultureList, name = "文化活动列表")
class CultureListActivity : AppCompatActivity() {

    private val cultureViewModel: SubscriberManagementViewModel by viewModels()

    private val searchNewViewModel: SearchViewModel by viewModels()

    @Inject
    lateinit var mAdapter: CultureListAdapter

    @Autowired(name = CommonConstant.BundleKey.NEED_LOCATION)
    @JvmField
    var isNeedLocation = true

    @Autowired(name = CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM_STATION_CODE)
    @JvmField
    var stationCode = ""


    private var pageIndex: Int = 0

    private var cityEntity = CityListResponse.CityBean(
        cityAddressName = "全国"
    )

    private var skeleton: ViewSkeletonScreen? = null

    private var permissions = arrayListOf<String>()

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    lateinit var mViewBinding: LibCultureActivityCultureListBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mViewBinding = LibCultureActivityCultureListBinding.inflate(this.layoutInflater)
        setContentView(mViewBinding.root)

        ARouter.getInstance().inject(this)

        setStatusBarColor(android.R.color.transparent)
        statusBarLightModeFullScreen()
        mAdapter.setStationCode(stationCode)

        initView()

        if (isNeedLocation) {
            checkPermission()
        } else {
            cityEntity.cityAddressName = "全国"
            cityEntity.provinceAddressName = "全国"
            getData(true)
        }

    }

    private fun initView() {
        mViewBinding.libCultureActivityCultureListLoading.setContent {
            LegoSkeleton(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 88.dp)
            )
        }

        mViewBinding.libCultureActivityCultureListTitle.setContent {

            Box(
                modifier = Modifier
                    .background(Color.White)
                    .padding(
                        start = lego_design_spacing_m, end = lego_design_spacing_m,
                    ),
                contentAlignment = Alignment.CenterStart
            ) {
                Icon(
                    imageVector = Lego.Default.ArrowLeft(),
                    "",
                    modifier = Modifier.clickable {
                        finish()
                    }
                )

                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    LegoText("文化活动", attribute = lego_design_title_03_500)
                }

                val isLocationSuccess = remember {
                    cultureViewModel.isLocationSuccess
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {

                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickableNoInteraction {
                        ARouter.getInstance().build(Router.ActivityScope.calendarCultureList)
                            .withString(CommonConstant.BundleKey.CULTURE_ACTIVITY_CITY, cityEntity.cityAddressName)
                            .navigation()
                    }) {
                        Image(
                            painter = painterResource(R.drawable.lib_culture_ic_calendar_new_black),
                            contentDescription = "日历",
                            modifier = Modifier
                                .width(16.dp)
                                .height(16.dp)
                        )
                        Spacer(modifier = Modifier.width(lego_design_spacing_xxs))
                        LegoText("日历", attribute = lego_design_label_02_400, color = Color(0xE6000000))
                    }


                    if (isLocationSuccess.value && stationCode.isBlank()) {
                        Spacer(modifier = Modifier.width(lego_design_spacing_m))
                        val locationDataList = cultureViewModel.locationData
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickableNoInteraction {
                            ARouter.getInstance().build(Router.ActivityScope.citySearch)
                                .withBoolean(CommonConstant.BundleKey.IS_INCLUDE_COUNTRY, true)
                                .withString(
                                    CommonConstant.BundleKey.COME_FROM_INFO,
                                    Router.FragmentScope.focusIndexCultureFragment
                                )
                                .navigation()
                        }) {

                            if (locationDataList.size > 0) {
                                val locationData = locationDataList[0]
                                val text = locationData.cityAddressName.replace("市", "").let {
                                    if (it.length > 4) {
                                        "${it.substring(0, 3)}..."
                                    } else {
                                        it
                                    }
                                }

                                Image(
                                    painter = painterResource(R.drawable.ic_culture_location_default),
                                    contentDescription = "城市",
                                    modifier = Modifier
                                        .width(16.dp)
                                        .height(16.dp)
                                )
                                Spacer(modifier = Modifier.width(lego_design_spacing_xxs))
                                LegoText(
                                    text, attribute = lego_design_label_02_400,
                                    color = Color(0xE6000000),
                                    modifier = Modifier.widthIn(max = 40.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        if (!EventBus.getDefault().isRegistered(this)) EventBus.getDefault().register(this)
//        if (mAdapter.itemCount == 0) {
//            skeleton = SkeletonUtil.show(mViewBinding.libCultureActivityCultureListRefresh, R.layout.lib_skeleton_fragment_focus_index_culture)
//        }
        mViewBinding.libCultureActivityCultureListRefresh.apply {
            setOnRefreshListener {
                getData(true)
            }
            setOnLoadMoreListener {
                getData()
            }
        }
        mViewBinding.libCultureActivityCultureListRecyclerView.apply {
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            adapter = mAdapter
        }
        initFailed()
    }

    private fun initData() {
        mViewBinding.libCultureActivityCultureListFailed.setThemeColor(-1)
//        mAdapter.insertHeadData(mutableListOf(cityEntity))
        getData(true)

        searchNewViewModel.getShadingByChannel(SearchShadingRequest(searchShadingChannel = "2"))
            .observe(this) {
                val shadingList = mutableListOf<String>()
                it.cacheResponse?.data.let { list ->
                    list?.forEach { shading ->
                        shadingList.add(shading.shadingKey)
                    }
                }
                if (shadingList.isEmpty()) shadingList.add("搜索")
            }

    }

    private fun getData(isFirstPage: Boolean = false) {
        mViewBinding.libCultureActivityCultureListPermissionView.visibility = View.GONE
        if (isFirstPage) {
            pageIndex = 1
        } else {
            pageIndex += 1
        }
        cultureViewModel.getCityCultureActivityList(
            CityCultureActivityListRequest(
                cityName = if (cityEntity.cityAddressName == "全国") {
                    ""
                } else {
                    cityEntity.cityAddressName.replace("市", "")
                },
                pageNum = pageIndex,
                pageSize = 20,
                stationCode = stationCode
            )
        ).observe(this) {
            it.response?.let { response ->
                if (pageIndex == 1) {
                    if (mViewBinding.libCultureActivityCultureListLoading.visibility == View.VISIBLE) {
                        mViewBinding.libCultureActivityCultureListLoading.visibility = View.GONE
                    }
                    cultureViewModel.updateLocationData(mutableListOf(cityEntity))
//                    mAdapter.insertHeadData(mutableListOf(cityEntity))
                    mAdapter.insertData(response.data.records)
                    skeleton?.hide()
                    skeleton = null
                } else {
                    mAdapter.updateData(response.data.records)
                }
                onFailed(FailedView.FAILED_NORMAL)
                if (response.data.hasNextPage) {
                    mViewBinding.libCultureActivityCultureListRefresh.setEnableLoadMore(true)
                } else {
                    if (response.data.size > 0) {
                        mAdapter.updateNoMore()
                    }
                    mViewBinding.libCultureActivityCultureListRefresh.setEnableLoadMore(false)
                }
            } ?: it.errorResponse?.let {
                onFailed(FailedView.FAILED_FAIL)
                skeleton?.hide()
                skeleton = null
            }
            mViewBinding.libCultureActivityCultureListRefresh.apply {
                finishLoadMore()
                finishRefresh()
            }
        }
    }

    /**
     * 检查定位权限
     */
    private fun checkPermission() {
        //检查定位权限
        if (Build.VERSION_CODES.TIRAMISU <= Build.VERSION.SDK_INT) {
            getLocation()
        } else {
            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
            }
            if (permissions.size == 0) {
                getLocation()
            } else {
                mViewBinding.libCultureActivityCultureListPermissionView.visibility = View.VISIBLE
                showPermissionDescription()
            }
        }
    }

    private fun getLocation() {
        location(
            error = {
                showPermissionDescription()
            },
            success = {
                cityEntity.cityAddressName = it.city
                cityEntity.provinceAddressName = it.province
                getData(true)
            }
        )
    }


    private fun showPermissionDescription() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        PermissionDescriptionDialogHelper.showPermissionDescription(
            fragmentManager = supportFragmentManager,
            permissionType = PermissionDescriptionDialog.LOCATION_TYPE,
        ) { type ->
            if (type == 1) {
                ActivityCompat.requestPermissions(this, permissions.toTypedArray(), 2)
            } else {
                onRequestPermissionsResult(2, arrayOf(""), IntArray(1).apply { set(0, -1) })
            }
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 2) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                this.permissions.clear()
                getLocation()
            } else {
                toast("未同意获取定位权限")
                cityEntity.cityAddressName = "全国"
                cityEntity.provinceAddressName = "全国"
                getData(true)
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun eventCallBack(event: Any) {
        when (event) {
            is SelectCityEvent -> {
                if (event.comeFromInfo == Router.FragmentScope.focusIndexCultureFragment) {
                    mViewBinding.libCultureActivityCultureListFailed.setFailedType(FailedView.FAILED_NORMAL)
                    cityEntity.cityAddressName = event.cityName
                    cityEntity.provinceAddressName = event.provinceName
                    getData(true)
                }
            }
        }
    }

    private fun initFailed() {
        mViewBinding.libCultureActivityCultureListFailed.apply {
            setFailedDataTips("当前暂无文化活动")
            setViewBackGround(android.graphics.Color.WHITE)
            setRefreshShow(true)
            setRefreshShowNoData(true, "查看全国")
            setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
                override fun onRefresh() {
                    if (nowFailedType == FailedView.V2_NO_DATA) {
                        setFailedType(FailedView.FAILED_NORMAL)
                        cityEntity = CityListResponse.CityBean(
                            cityAddressName = "全国"
                        )
                        initData()
                    } else {
                        setFailedType(FailedView.FAILED_NORMAL)
                        mViewBinding.libCultureActivityCultureListRefresh.autoRefresh()
                    }
                }
            })
        }
    }

    private fun onFailed(failType: Int) {
        if (this.networkAvailable()) {
            /*有网络*/
            if ((mViewBinding.libCultureActivityCultureListRecyclerView.adapter?.itemCount
                    ?: 0) <= 1
            ) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    mViewBinding.libCultureActivityCultureListFailed.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    mViewBinding.libCultureActivityCultureListFailed.setFailedType(FailedView.V2_NO_DATA)
                }
            } else {
                mViewBinding.libCultureActivityCultureListFailed.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            /*没有网络*/
            if ((mViewBinding.libCultureActivityCultureListRecyclerView.adapter?.itemCount
                    ?: 0) <= 1
            ) {
                mViewBinding.libCultureActivityCultureListFailed.setFailedType(FailedView.V2_NET_FAIL)
            }
            toast("网络不可用，请稍后再试")
        }
    }
}