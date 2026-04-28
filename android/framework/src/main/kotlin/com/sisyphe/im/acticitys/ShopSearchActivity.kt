package com.sisyphe.im.acticitys

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Rect
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.MirrorViewModel

import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibImActivityShopSearchLayoutBinding
import com.sisyphe.framework.dialog.PermissionDescriptionDialog
import com.sisyphe.framework.dialog.PermissionDescriptionDialogHelper
import com.sisyphe.framework.event.LocationPermissionEvent
import com.sisyphe.framework.event.SelectCityEvent
import com.sisyphe.framework.location
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.utils.showCenterToast
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.MapDialog
import com.sisyphe.gaea.entity.MapBean
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.gaea.pojo.mirror.request.MirrorListRequest
import com.sisyphe.gaea.pojo.mirror.request.MirrorSearchRequest
import com.sisyphe.im.adapter.ShopSearchAdapter
import com.sisyphe.im.utils.MapUtils

import com.sisyphe.framework.networkAvailable
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject


@Route(path = Router.ActivityScope.shopSearch, name = "门店查询")
@AndroidEntryPoint
class ShopSearchActivity : AppCompatActivity() {

    private var permissions = arrayListOf<String>()

    private lateinit var shopViewBinding: LibImActivityShopSearchLayoutBinding

    private val workManagerViewModel: MirrorViewModel by viewModels()

    @Inject
    lateinit var adapter: ShopSearchAdapter

    private val maps = mutableListOf<MapBean>()

    private var newMaps = mutableListOf<MapBean>()

    private var mPageNum = 1

    /**
     * 关键词
     */
    private var keyWord = ""
    private var lat: Double = 0.0
    private var lng: Double = 0.0
    private var cityName: String = ""
    private var locationCityName: String = ""
    private var isLocation = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        shopViewBinding = LibImActivityShopSearchLayoutBinding.inflate(layoutInflater)
        setContentView(shopViewBinding.root)

        statusBarLightModeFullScreen()

        EventBus.getDefault().register(this)
        ARouter.getInstance().inject(this)

        initRecyclerView()
        initRefreshView()
        initFailed()
        initListener()
        initMapData()
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        checkPermission()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(any: Any) {
        when (any) {
            is LocationPermissionEvent -> {
                if (any.isGranted) {
                    location {
                        setLocationData(it.city, it.longitude, it.latitude)
                    }
                }
            }

            is SelectCityEvent -> {
                if (any.comeFromInfo == Router.ActivityScope.shopSearch) {
                    if (any.cityName.isNotEmpty()) {
                        cityName = any.cityName
                        shopViewBinding.libImLocationTv.text = cityName
                    }
                    lat = any.latitude
                    lng = any.longitude
                    isLocation = cityName == locationCityName
                    getMirrorListInCity()
                }
            }
        }
    }

    /**
     * 检查定位权限
     */
    private fun checkPermission() {
        //检查定位权限
        if (Build.VERSION_CODES.TIRAMISU <= Build.VERSION.SDK_INT) {
            location {
                setLocationData(it.city, it.longitude, it.latitude)
            }
        } else {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
            }
            if (permissions.size == 0) {
                location {
                    setLocationData(it.city, it.longitude, it.latitude)
                }
            } else {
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
        }
    }

    /**
     * 设置定位数据
     */
    private fun setLocationData(cityName: String, longitude: Double, latitude: Double) {
        if (cityName == "") {
            this.cityName = "重庆市"
        } else {
            this.cityName = cityName
            this.locationCityName = cityName
        }
        lng = longitude
        lat = latitude
        if (lng != 0.0 && lat != 0.0) {
            isLocation = true
        }
        shopViewBinding.libImLocationTv.text = this.cityName
        getMirrorListInCity()
    }

    private fun initMapData() {
        maps.add(MapBean("com.baidu.BaiduMap", "百度地图"))
        maps.add(MapBean("com.autonavi.minimap", "高德地图"))
        maps.add(MapBean("com.tencent.map", "腾讯地图"))
        for (index in 0 until maps.size) {
            val isInstall = MapUtils.isAvilible(this, maps[index].packageName)
            if (isInstall) {
                newMaps.add(maps[index])
            }
        }
    }

    private fun initRecyclerView() {
        with(shopViewBinding.libImIncludeListLayout.libImIncludeListView) {
            layoutManager = LinearLayoutManager(this@ShopSearchActivity)
            adapter = this@ShopSearchActivity.adapter
            addItemDecoration(object : RecyclerView.ItemDecoration() {
                override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                    outRect.bottom = 12f.roundPx()
                }
            })
        }
        with(adapter) {
            this.onItemClickListener = object : ShopSearchAdapter.OnShopItemClick {
                override fun onItemClick(shooBean: StoreInfoEntity) {
                    if (newMaps.size > 0) {
                        //弹出地图
                        val mapDialog = MapDialog(this@ShopSearchActivity)
                        mapDialog.initData(newMaps)
                        with(mapDialog) {
                            this.mDialogCallBack = object : MapDialog.DialogCallBack {
                                override fun onCallBack(data: MapBean) {
                                    when (data.name) {
                                        "百度地图" -> {
                                            MapUtils.goToBaiduMap(
                                                this@ShopSearchActivity,
                                                shooBean.showName,
                                                "bd09ll",
                                                this@ShopSearchActivity.packageName,
                                                "${shooBean.blatitude},${shooBean.blongitude}"
                                            )
                                        }

                                        "高德地图" -> {
                                            MapUtils.goToNaviMap(
                                                this@ShopSearchActivity,
                                                this@ShopSearchActivity.packageName,
                                                shooBean.showName,
                                                shooBean.glatitude.toString(),
                                                shooBean.glongitude.toString(),
                                                "0",
                                                "0"
                                            )
                                        }

                                        "腾讯地图" -> {
                                            MapUtils.goToTencentMap(
                                                this@ShopSearchActivity,
                                                "drive",
                                                "",
                                                "",
                                                "",
                                                shooBean.showName,
                                                "${shooBean.glatitude},${shooBean.glongitude}",
                                                "",
                                                this@ShopSearchActivity.packageName
                                            )
                                        }
                                    }
                                    mapDialog.dismiss()
                                }
                            }
                        }
                        mapDialog.show()
                    } else {
                        showCenterToast(this@ShopSearchActivity, "暂未找到第三方导航，请先下载导航哦 ")
                    }
                }
            }
        }
    }

    private fun initRefreshView() {
        shopViewBinding.libImIncludeListLayout.libImIncludeSmartRefresh.setOnRefreshListener {
            mPageNum = 1
            getSearchShopList()
        }
        shopViewBinding.libImIncludeListLayout.libImIncludeSmartRefresh.setOnLoadMoreListener {
            ++mPageNum
            getSearchShopList()
        }
    }

    private fun initListener() {
        shopViewBinding.libImIncludeSearchLayout.root.setRepeatClickListener {
            ARouter.getInstance().build(Router.ActivityScope.mirrorSearchStore)
                .withDouble(CommonConstant.BundleKey.CURRENT_LOCATION_LATITUDE, lat)
                .withDouble(CommonConstant.BundleKey.CURRENT_LOCATION_LONGITUDE, lng)
                .withString(CommonConstant.BundleKey.CATEGORY_TYPE, cityName)
                .withString(CommonConstant.BundleKey.TITLE, cityName)
                .withString(CommonConstant.BundleKey.SOURCE_FROM, Router.ActivityScope.shopSearch)
                .navigation()
        }
        shopViewBinding.libImShopBackBtn.setOnClickListener { onBackPressed() }
        shopViewBinding.libImLocationTv.setRepeatClickListener {
            ARouter.getInstance().build(Router.ActivityScope.citySearch)
                .withString(CommonConstant.BundleKey.COME_FROM_INFO, Router.ActivityScope.shopSearch)
                .navigation(this)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 2) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                this.permissions.clear()
                location {
                    setLocationData(it.city, it.longitude, it.latitude)
                }
            } else {
                toast("未同意获取定位权限")
                cityName = "重庆市"
                shopViewBinding.libImLocationTv.text = cityName
                getMirrorListInCity()
            }
        }
    }

    private fun initFailed() {
        shopViewBinding.libImIncludeListLayout.libImIncludeNetFailed.setFailedDataTips("门店也许正在建设中，敬请期待")
    }

    private fun onFailed(failType: Int) {
        if (this.networkAvailable()) {
            if (adapter.itemCount == 0) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    shopViewBinding.libImIncludeListLayout.libImIncludeNetFailed.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    shopViewBinding.libImIncludeListLayout.libImIncludeNetFailed.setFailedType(FailedView.V2_CREATE_STORE)
                }
            } else {
                shopViewBinding.libImIncludeListLayout.libImIncludeNetFailed.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            shopViewBinding.libImIncludeListLayout.libImIncludeNetFailed.setFailedType(FailedView.V2_NET_FAIL)
            toast("网络不可用，请稍后再试")
        }
    }

    /**
     * 获取同城市门店
     */
    private fun getMirrorListInCity() {
        mPageNum = 1
        val request = MirrorListRequest().apply {
            showName = keyWord
        }
        if (lat != 0.0 && lng != 0.0) {
            request.apply {
                cityAddressName = cityName.trimEnd('市')
                glatitude = lat
                glongitude = lng
            }
        } else {
            request.apply {
                cityAddressName = cityName.trimEnd('市')
            }
        }
        workManagerViewModel.getMirrorListInCity(request).observe(this) {
            if (it.response != null) {
                adapter.setData(it?.response?.data, isLocation)
            } else {
                adapter.setData(mutableListOf(), isLocation)
            }
            onFailed(FailedView.FAILED_DEFAULT)
            shopViewBinding.libImIncludeListLayout.libImIncludeSmartRefresh.setEnableRefresh(false)
            shopViewBinding.libImIncludeListLayout.libImIncludeSmartRefresh.setEnableLoadMore(false)
        }
    }

    /**
     * 搜索获取门店
     */
    private fun getSearchShopList() {
        // showName 不能为空，为空的时候不调用接口
        if (keyWord.isEmpty()) return
        val request = MirrorSearchRequest(cityAddressName = cityName, glatitude = lat, glongitude = lng, showName = keyWord, pageNum = mPageNum)
        workManagerViewModel.searchMirrorList(request).observe(this@ShopSearchActivity) {
            shopViewBinding.libImIncludeListLayout.libImIncludeSmartRefresh.setEnableRefresh(true)
            if (it.response != null) {
                if (mPageNum == 1) {
                    shopViewBinding.libImIncludeListLayout.libImIncludeSmartRefresh.finishRefresh()
                    adapter.setData(it?.response?.data?.records, isLocation)
                } else {
                    shopViewBinding.libImIncludeListLayout.libImIncludeSmartRefresh.finishLoadMore()
                    adapter.addData(it?.response?.data?.records)
                }

                if (true == it?.response?.data?.hasNextPage) {
                    shopViewBinding.libImIncludeListLayout.libImIncludeSmartRefresh.setEnableLoadMore(true)
                } else {
                    shopViewBinding.libImIncludeListLayout.libImIncludeSmartRefresh.setEnableLoadMore(false)
                }

                onFailed(FailedView.FAILED_DEFAULT)
            } else {
                onFailed(FailedView.V2_FAILED_FAIL)
                shopViewBinding.libImIncludeListLayout.libImIncludeSmartRefresh.apply {
                    finishLoadMore()
                    finishRefresh()
                }
            }

        }
    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }
}