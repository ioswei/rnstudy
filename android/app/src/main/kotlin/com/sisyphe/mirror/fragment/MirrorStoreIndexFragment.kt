package com.sisyphe.mirror.fragment

import android.Manifest
import android.animation.ObjectAnimator
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.OnScrollListener
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.amap.api.maps.model.LatLng
import com.amap.api.maps.model.Marker
import com.amap.api.maps.model.animation.Animation
import com.amap.api.maps.model.animation.Animation.AnimationListener
import com.amap.api.maps.model.animation.ScaleAnimation
import com.gaea.viewModel.MirrorViewModel
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetBehavior.BottomSheetCallback
import com.pocket.doraemon.statusBarHeight
import com.poseidon.Poseidon
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.event.LogoutEvent
import com.sisyphe.framework.event.MirrorStoreIndexFragmentOnResumeEvent
import com.sisyphe.framework.event.SelectCityEvent
import com.sisyphe.framework.location
import com.sisyphe.framework.location.LocationUtils
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.trackLambda
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.gaea.pojo.mirror.request.MirrorListRequest
import com.sisyphe.gaea.pojo.mirror.response.CampaignMirrorStoreListResponse
import com.sisyphe.gaea.pojo.mirror.response.MirrorStoreListResponse
import com.sisyphe.gaea.pojo.request.MirrorHistoryRequest
import com.sisyphe.gaea.pojo.request.MirrorRecommendListRequest
import com.sisyphe.login.event.AppAwakeEvent
import com.sisyphe.mobile.R
import com.sisyphe.mirror.event.MirrorDetailEntranceEvent
import com.sisyphe.mirror.fragment.adapter.MirrorStoreListAdapter
import com.sisyphe.mirror.fragment.util.amap.AMapController
import com.sisyphe.mirror.fragment.util.overlay.Cluster
import com.sisyphe.mirror.fragment.util.overlay.OverlayDataUtil
import com.sisyphe.mirror.fragment.util.overlay.RegionItem
import com.sisyphe.mirror.fragment.util.search.requestGeocodeLatLng
import com.sisyphe.mobile.databinding.LibMirrorFragmentMirrorStoreIndexBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import javax.inject.Inject

/**
 * 新版镜像店首页
 *
 * 门店列表 Adapter @see [com.sisyphe.mirror.fragment.adapter.MirrorStoreListAdapter]
 *
 * 气泡点击弹窗 @see [com.sisyphe.mirror.fragment.dialog.MirrorStoreClickableBubbleView]
 *
 * 地图控制器工具 @see [com.sisyphe.mirror.fragment.util.amap.AMapController]
 */
@Route(path = Router.FragmentScope.STORE_INDEX_FRAGMENT, name = "新版镜像店首页")
@AndroidEntryPoint
class MirrorStoreIndexFragment : Fragment(), CoroutineScope by MainScope() {

    private var binding: LibMirrorFragmentMirrorStoreIndexBinding? = null

    private val mirrorViewModel: MirrorViewModel by viewModels()

    @Inject
    lateinit var mirrorStoreListAdapter: MirrorStoreListAdapter

    /**
     * 记录当前 BottomSheet 状态
     */
    private var currentBottomSheetState = BottomSheetBehavior.STATE_HALF_EXPANDED

    private var bottomSheetBehavior: BottomSheetBehavior<LinearLayout>? = null

    @JvmField
    @Autowired(name = CommonConstant.FragmentKey.IS_IN_ACTIVITY)
    var isInActivity: Boolean = false

    /**
     * 城市缓存
     */
    private var locationCity = LocationCity()

    /**
     * 当前定位城市名缓存
     */
    private var currentLocationCityNameCache = ""

    /**
     * 推荐门店翻页
     */
    private var pageNum = 1

    /**
     * 当前地图显示区域中城市门店的缓存
     */
    private val visibleRegionStoreList = arrayListOf<StoreInfoEntity>()

    /**
     * 地图控制器工具
     */
    private var aMapController: AMapController? = null

    /**
     * 是否有定位权限
     */
    private var isHasLocationPermission = false

    private var permissionLauncher: ActivityResultLauncher<String>? = null

    /**
     * 当前选中的 Marker
     */
    private var currentMarker: Marker? = null

    /**
     * 系统是否触发了权限弹框
     */
    private var mHasShowSystemPermissionDialog = false


    private val mOverlayDataUtil by lazy {
        OverlayDataUtil()
    }


    /***
     *  registerForActivityResult 只能作用于onCreate
     * 具体的调用操作在onViewCreate
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        EventBus.getDefault().register(this)
        ARouter.getInstance().inject(this)

        //权限的申请只能走onCreate,如果有权限，变会走isGrant方法
        permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGrant ->
            if (isGrant) {
                isHasLocationPermission = true
                aMapController?.initAvatarOverlay()
                requestLocation(
                    failure = {
                        isHasLocationPermission = false
                        binding?.libMirrorFragmentMirrorStoreIndexSelectCityButton?.text = String.format("%s", locationCity.cityName)
                        requestMirrorStoreList(locationCity = locationCity)
                        requestMirrorStoreBubble(locationCity = locationCity)
                    },
                    finish = {
                        requestMirrorStoreList(locationCity = it)
                        requestMirrorStoreBubble(locationCity = it)
                        requestMirrorStoreVisitHistoryList(locationCity.latitude, locationCity.longitude)
                    }
                )
            } else {
                isHasLocationPermission = false
                binding?.libMirrorFragmentMirrorStoreIndexSelectCityButton?.text = String.format("%s", locationCity.cityName)
                requestMirrorStoreList(locationCity = locationCity)
                requestMirrorStoreBubble(locationCity = locationCity)
            }
            binding?.libMirrorFragmentMirrorStoreIndexPermission?.visibility = View.GONE
            fixedBurialPoint()
        }
        mHasShowSystemPermissionDialog = true
    }

    /**
     * 埋点上报
     */
    private fun fixedBurialPoint() {
        val longitude = LocationUtils.getInstance().mLocationCity?.longitude
        val latitude = LocationUtils.getInstance().mLocationCity?.latitude
        val updateLongitude = if (longitude == 0.0) {
            ""
        } else {
            longitude.toString()
        }
        val updateLatitude = if (latitude == 0.0) {
            ""
        } else {
            latitude.toString()
        }
        trackLambda("OfflineStorePageView") {
            buildJsonObject {
                put("Latitude", updateLatitude)
                put("Longitude", updateLongitude)
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibMirrorFragmentMirrorStoreIndexBinding.inflate(inflater, container, false)
        checkPermissionToShowDialog()
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (isInActivity) {
            binding?.libMirrorFragmentMirrorStoreIndexNavButton?.apply {
                visibility = View.VISIBLE
                setOnClickListener {
                    if (isAdded) {
                        requireActivity().finish()
                    }
                }
            }
        } else {
            binding?.libMirrorFragmentMirrorStoreIndexNavButton?.visibility = View.GONE
        }

        binding?.libMirrorFragmentMirrorStoreIndexMapView?.apply {
            onCreate(savedInstanceState)

            aMapController = AMapController(context = requireContext(), aMap = map).apply {
                setOnMapClickListener {
                    if (BottomSheetBehavior.STATE_COLLAPSED != bottomSheetBehavior?.state) {
                        bottomSheetBehavior?.state = BottomSheetBehavior.STATE_COLLAPSED
                    }
                }
                setOnMapLoadListener {
                    aMapController?.initClusterOverlay()
                    aMapController?.initCountryOverlay()
                    requestMirrorStoreListOnProvince()
                    checkPermissionToShowDialog()
                    checkPermission()
                }
                setOnMarkerListener {
                    val cluster = it.`object` as Cluster?
                    if (cluster?.getClusterCount() == 1) {
                        val storeInfoEntity = cluster.getClusterList()[0].getStoreInfoEntity()
                        val position = visibleRegionStoreList.indexOfFirst { entity ->
                            entity.stationCode == storeInfoEntity.stationCode
                        }

                        bottomSheetBehavior?.state = BottomSheetBehavior.STATE_COLLAPSED

                        binding?.libMirrorFragmentMirrorStoreIndexClickableBubbleView?.apply {
                            visibility = View.VISIBLE
                            setData(visibleRegionStoreList, position)
                            setShowDistance(currentLocationCityNameCache == locationCity.cityName)
                        }

                        currentMarker?.setAnimation(ScaleAnimation(1.2f, 1f, 1.2f, 1f).apply {
                            setDuration(300L)
                            setInterpolator(OvershootInterpolator())
                            this.fillMode = Animation.FILL_MODE_FORWARDS
                        })
                        currentMarker?.startAnimation()

                        it.setAnimation(ScaleAnimation(1f, 1.2f, 1f, 1.2f).apply {
                            setDuration(300L)
                            setInterpolator(OvershootInterpolator())
                            this.fillMode = Animation.FILL_MODE_FORWARDS
                            setAnimationListener(object : AnimationListener {
                                override fun onAnimationStart() {
                                }

                                override fun onAnimationEnd() {
                                    currentMarker = it
                                }
                            })
                        })
                        it.startAnimation()
                    }
                }
                setOnCameraChangeFinishListener { provinceName, cityName, _ ->
                    val latitude = aMapController?.getLatLng()?.latitude ?: 0.0
                    val longitude = aMapController?.getLatLng()?.longitude ?: 0.0
                    requestMirrorStoreBubble(
                        LocationCity(
                            provinceName = provinceName,
                            cityName = cityName,
                            latitude = latitude,
                            longitude = longitude
                        )
                    )

                    mirrorViewModel.requestMirrorStoreList(
                        MirrorListRequest(
                            provinceAddressName = provinceName,
                            cityAddressName = cityName,
                            glatitude = latitude,
                            glongitude = longitude,
                        )
                    ).observe(viewLifecycleOwner) { response ->
                        response.response?.let {
                            val items = arrayListOf<RegionItem>()
                            it.data.list.forEach { storeInfoEntity ->
                                val regionItem = RegionItem(LatLng(storeInfoEntity.glatitude, storeInfoEntity.glongitude, true), storeInfoEntity)
                                items.add(regionItem)
                            }
                            //更新门店数据的时候需要同步更新地图，设置30周年或者相关逻辑
                            mOverlayDataUtil.assembleData(items, object : OverlayDataUtil.AssembleDataDataListener {
                                override fun getStoreDataCallback(regions: ArrayList<RegionItem>) {
                                    aMapController?.updateClusterMarker(items)
                                }
                            })
                        }
                    }
                }
            }
        }

        binding?.libMirrorFragmentMirrorStoreIndexActionBar?.apply {
            layoutParams = (this.layoutParams as LayoutParams).apply {
                setMargins(0, statusBarHeight() + 0.5f.roundPx(), 0, 0)
            }
        }

        binding?.libMirrorFragmentMirrorStoreIndexClickableBubbleView?.apply {
            layoutParams = (this.layoutParams as LayoutParams).apply {
                setMargins(0, 0, 0, 0.roundPx())
            }
            visibility = View.GONE

            setOnDismissListener {
                bottomSheetBehavior?.state = BottomSheetBehavior.STATE_HALF_EXPANDED
            }
        }

        binding?.libMirrorFragmentMirrorStoreIndexSelectCityButton?.setRepeatClickListener {
            ARouter.getInstance()
                .build(Router.ActivityScope.citySearch)
                .withString(CommonConstant.BundleKey.COME_FROM_INFO, Router.FragmentScope.STORE_INDEX_FRAGMENT)
                .navigation()
        }

        binding?.libMirrorFragmentMirrorStoreIndexSearchButton?.setRepeatClickListener {
            ARouter.getInstance()
                .build(Router.ActivityScope.mirrorSearchStore)
                .withDouble(CommonConstant.BundleKey.CURRENT_LOCATION_LATITUDE, locationCity.latitude)
                .withDouble(CommonConstant.BundleKey.CURRENT_LOCATION_LONGITUDE, locationCity.longitude)
                .withString(CommonConstant.BundleKey.CATEGORY_TYPE, locationCity.cityName)
                .withString(CommonConstant.BundleKey.TITLE, locationCity.cityName)
                .withString(CommonConstant.BundleKey.SOURCE_FROM, Router.FragmentScope.STORE_INDEX_FRAGMENT)
                .navigation()
        }

        binding?.libMirrorFragmentMirrorStoreIndexUserIndicatorView?.apply {
            setRepeatClickListener {
                context.location(
                    error = {
                        binding?.libMirrorFragmentMirrorStoreIndexPermissionDenyTipsView?.visibility = View.VISIBLE
                    },
                    success = { aMapLocation ->
                        aMapController?.resetCamera(latitude = aMapLocation.latitude, longitude = aMapLocation.longitude, zoom = 15f, animationDuration = 800L)
                        binding?.libMirrorFragmentMirrorStoreIndexSelectCityButton?.text = String.format("%s", aMapLocation.city)

                        requestMirrorStoreList(
                            LocationCity(
                                provinceName = aMapLocation.province, cityName = aMapLocation.city,
                                latitude = aMapController?.getLatLng()?.latitude ?: 0.0, longitude = aMapController?.getLatLng()?.longitude ?: 0.0
                            )
                        )

                        requestMirrorStoreVisitHistoryList(locationCity.latitude, locationCity.longitude)
                    }
                )
                aMapController?.initAvatarOverlay()
            }
        }

        //点击地点按钮回到当前位置事件
        binding?.libMirrorFragmentMirrorStoreIndexAnchorPoint?.apply {
            setRepeatClickListener {
                context.location(
                    error = {
                        binding?.libMirrorFragmentMirrorStoreIndexPermissionDenyTipsView?.visibility = View.VISIBLE
                    },
                    success = { aMapLocation ->
                        mirrorStoreListAdapter.clearAllData()
                        aMapController?.resetCamera(latitude = aMapLocation.latitude, longitude = aMapLocation.longitude, zoom = 15f, animationDuration = 800L)
                        binding?.libMirrorFragmentMirrorStoreIndexSelectCityButton?.text = String.format("%s", aMapLocation.city)

                        requestMirrorStoreList(
                            LocationCity(
                                provinceName = aMapLocation.province, cityName = aMapLocation.city,
                                latitude = aMapController?.getLatLng()?.latitude ?: 0.0, longitude = aMapController?.getLatLng()?.longitude ?: 0.0
                            ), false
                        )

                        requestMirrorStoreVisitHistoryList(aMapController?.getLatLng()?.latitude ?: 0.0, aMapController?.getLatLng()?.longitude ?: 0.0)
                        saveLocationData(aMapLocation.city, aMapLocation.province, aMapLocation.latitude, aMapLocation.longitude)

                    }
                )

                aMapController?.initAvatarOverlay()
            }
        }

        binding?.libMirrorFragmentMirrorStoreIndexStoreListRecyclerView?.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = mirrorStoreListAdapter.apply {
                setOnRefreshClickListener {
                    requestRecommendMirrorStoreList()
                }

                setOnCampaignStoreListCollapsedListener {
                    if (MirrorStoreListAdapter.CampaignState.COLLAPSED == it) {
                        launch {
                            delay(250)
                            withContext(Dispatchers.Main) {
                                binding?.libMirrorFragmentMirrorStoreIndexStoreListRecyclerView?.smoothScrollToPosition(0)
                            }
                        }
                    }
                }
            }


            layoutParams = (this.layoutParams as FrameLayout.LayoutParams).apply {
                setMargins(0, 0, 0, statusBarHeight() + 57.roundPx() + 60.roundPx())
            }

            addOnScrollListener(object : OnScrollListener() {
                override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                    super.onScrollStateChanged(recyclerView, newState)
                }

                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    if (0 < dy) {
                        /* 向上滚动 */
                        (recyclerView.layoutManager as LinearLayoutManager).apply {
                            val firstVisibleItemPosition = findFirstVisibleItemPosition()
                            (recyclerView.adapter as MirrorStoreListAdapter).apply {
                                val itemView = recyclerView.findViewHolderForAdapterPosition(firstVisibleItemPosition)?.itemView
                                when ((itemView?.top ?: 0) - (itemView?.paddingTop ?: 0)) {
                                    in -(50.roundPx())..0 -> {
                                        if (isGroupHeader(firstVisibleItemPosition)) {
                                            binding?.libMirrorFragmentMirrorStoreIndexStickView?.update(getGroupName(firstVisibleItemPosition))
                                        }
                                    }

                                    else -> {

                                    }
                                }
                            }
                        }
                    } else if (0 > dy) {
                        /* 向下滚动 */
                        (recyclerView.layoutManager as LinearLayoutManager).apply {
                            val firstVisibleItemPosition = findFirstCompletelyVisibleItemPosition()
                            (recyclerView.adapter as MirrorStoreListAdapter).apply {
                                val itemView = recyclerView.findViewHolderForAdapterPosition(firstVisibleItemPosition)?.itemView
                                when ((itemView?.top ?: 0) - (itemView?.paddingTop ?: 0)) {
                                    in 0..50.roundPx() -> {
                                        if (isGroupHeader(firstVisibleItemPosition)) {
                                            binding?.libMirrorFragmentMirrorStoreIndexStickView?.update(getGroupName(firstVisibleItemPosition))
                                        }
                                    }

                                    else -> {
                                        if (isGroupHeader(firstVisibleItemPosition)) {
                                            binding?.libMirrorFragmentMirrorStoreIndexStickView?.update(getPreviewGroupName(firstVisibleItemPosition))
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        (recyclerView.layoutManager as LinearLayoutManager).apply {
                            val firstVisibleItemPosition = findFirstVisibleItemPosition()
                            (recyclerView.adapter as MirrorStoreListAdapter).apply {
                                if (isGroupHeader(firstVisibleItemPosition)) {
                                    binding?.libMirrorFragmentMirrorStoreIndexStickView?.update(getGroupName(firstVisibleItemPosition))
                                }
                            }
                        }
                    }
                }
            })

            itemAnimator = object : DefaultItemAnimator() {

                override fun animateAdd(holder: RecyclerView.ViewHolder?): Boolean {
                    ObjectAnimator.ofFloat(holder?.itemView, "alpha", 0F, 1F).apply {
                        duration = 1000L
                    }.start()
                    return super.animateAdd(holder)
                }
            }
        }

        binding?.libMirrorFragmentMirrorStoreIndexBottomSheet?.apply {
            bottomSheetBehavior = BottomSheetBehavior.from(this).apply {
                state = BottomSheetBehavior.STATE_HALF_EXPANDED
                peekHeight = 176.roundPx()
                isFitToContents = false
                halfExpandedRatio = .49f
                expandedOffset = statusBarHeight() + 114.roundPx()
                addBottomSheetCallback(object : BottomSheetCallback() {
                    override fun onStateChanged(bottomSheet: View, newState: Int) {
                        currentBottomSheetState = newState

                        when (newState) {
                            BottomSheetBehavior.STATE_EXPANDED -> {
                                binding?.libMirrorFragmentMirrorStoreIndexMaskView?.visibility = View.VISIBLE
                            }

                            BottomSheetBehavior.STATE_HALF_EXPANDED -> {
                                binding?.libMirrorFragmentMirrorStoreIndexMaskView?.visibility = View.GONE
                            }

                            BottomSheetBehavior.STATE_COLLAPSED -> {
                                binding?.libMirrorFragmentMirrorStoreIndexMaskView?.visibility = View.GONE
                            }

                            else -> {}
                        }
                    }

                    override fun onSlide(bottomSheet: View, slideOffset: Float) {
                        when (currentBottomSheetState) {
                            BottomSheetBehavior.STATE_COLLAPSED -> {
                                binding?.libMirrorFragmentMirrorStoreIndexMaskView?.visibility = View.GONE
                            }

                            BottomSheetBehavior.STATE_HALF_EXPANDED -> {
                                binding?.libMirrorFragmentMirrorStoreIndexMaskView?.visibility = View.GONE
                            }

                            BottomSheetBehavior.STATE_EXPANDED -> {
                                binding?.libMirrorFragmentMirrorStoreIndexMaskView?.visibility = View.VISIBLE
                            }

                            BottomSheetBehavior.STATE_DRAGGING -> {
                                if (slideOffset >= .58f) {
                                    binding?.libMirrorFragmentMirrorStoreIndexMaskView?.apply {
                                        alpha = slideOffset
                                        visibility = View.VISIBLE
                                    }
                                } else {
                                    binding?.libMirrorFragmentMirrorStoreIndexMaskView?.visibility = View.GONE
                                }
                            }
                        }
                    }
                })
            }
        }

        binding?.libMirrorFragmentMirrorStoreIndexMaskView?.setRepeatClickListener {
            bottomSheetBehavior?.state = BottomSheetBehavior.STATE_HALF_EXPANDED
        }

        binding?.libMirrorFragmentMirrorStoreIndexPermissionDenyViewCloseButton?.setRepeatClickListener {
            binding?.libMirrorFragmentMirrorStoreIndexPermissionDenyTipsView?.visibility = View.GONE
        }
    }


    /**
     * 请求o2o引导
     * 本地门店
     * 目前主要用于初音未来的广告，后续不止这一处
     * showLocalCampaignAnim 是否显示本地活动动画
     */
    private fun requestCampaignMirrorStore(provinceAddressName: String, cityAddressName: String, showLocalCampaignAnim: Boolean = true) {
        mOverlayDataUtil.requestCampaignMirrorStore(mirrorViewModel, provinceAddressName = provinceAddressName,
            cityAddressName = cityAddressName, object : OverlayDataUtil.CampaignMirrorStoreDataListener {
                override fun getStoreDataCallback(mCampaignMirrorStoreListResponse: CampaignMirrorStoreListResponse?) {
                    mCampaignMirrorStoreListResponse?.let {
                        if (mCampaignMirrorStoreListResponse.data.storeActivityInfoList.size > 0) {
                            mirrorStoreListAdapter.insertCampaignStoreList(
                                mCampaignMirrorStoreListResponse.data.storeActivityInfoList,
                                object : MirrorStoreListAdapter.CampaignMirrorStoreAddStatusListener {
                                    override fun done() {
                                        if (isHasLocationPermission && (currentLocationCityNameCache == locationCity.cityName)) {
                                            binding?.libMirrorFragmentMirrorStoreIndexStickView?.update("本地活动", mCampaignMirrorStoreListResponse.data)
                                        } else {
                                            binding?.libMirrorFragmentMirrorStoreIndexStickView?.update("本地活动")
                                        }
                                    }
                                }, showLocalCampaignAnim
                            )
                        } else {
                            //当showLocalCampaignAnim为false表示不显示动画，这里的逻辑处理为数据加载后未更新页面，等待本地活动加载完成后一起更新
                            //但是本地活动如果没有数据的时候会一直不更新ui，所以这里进行了adapter的ui更新
                            if (showLocalCampaignAnim) {
                                return
                            }
                            mirrorStoreListAdapter.updateAllData()
                        }
                    }
                }
            })
    }

    override fun onStart() {
        super.onStart()
        requireActivity().statusBarLightModeFullScreen()
    }

    /**
     * 使用经纬度信息在地图上渲染门店信息
     */
    private fun renderCityMarkerOnMap(coordinateList: ArrayList<StoreInfoEntity>) {
        val items = arrayListOf<RegionItem>()
        coordinateList.forEach { storeInfoEntity ->
            val latLng = LatLng(storeInfoEntity.glatitude, storeInfoEntity.glongitude, false)
            val regionItem = RegionItem(latLng, storeInfoEntity)
            items.add(regionItem)
        }
        mOverlayDataUtil.assembleData(items, object : OverlayDataUtil.AssembleDataDataListener {
            override fun getStoreDataCallback(regions: ArrayList<RegionItem>) {
//                aMapController?.initClusterOverlay(bubbleList = regions)
                aMapController?.updateClusterMarker(regions)
            }
        })
    }

    /**
     * 请求全国34省是否有门店
     */
    private fun requestMirrorStoreListOnProvince() {
        mirrorViewModel.requestMirrorStoreCountOnProvince().observe(viewLifecycleOwner) { response ->
            response.response?.let {
                val arrayList = it.data.filter { entity -> 0 < entity.storeCount }
                aMapController?.initProvinceOverlay(arrayList)
            }
        }
    }

    /**
     * 请求刷新门店列表
     * @param locationCity 当前城市信息
     * @param showLocalAnimCampaign 是否显示本地活动的动画，及延迟1s加载的效果，这个动画只有手动定位的时候不显示
     */
    private fun requestMirrorStoreList(locationCity: LocationCity, showLocalAnimCampaign: Boolean = true) {
        if (locationCity.cityName.isNotEmpty() && locationCity.provinceName.isNotEmpty()) {
            mirrorViewModel.requestMirrorStoreList(
                MirrorListRequest(
                    cityAddressName = locationCity.cityName,
                    provinceAddressName = locationCity.provinceName,
                    glatitude = locationCity.latitude,
                    glongitude = locationCity.longitude,
                    isCurrentCity = currentLocationCityNameCache == locationCity.cityName
                )
            ).observe(viewLifecycleOwner) { response ->
                response.response?.let {
                    if (it.data.list.isNotEmpty()) {
                        if (isHasLocationPermission) {
                            /* 有数据同时也有定位权限则隐藏掉无权限提示 View */
                            binding?.libMirrorFragmentMirrorStoreIndexPermissionDenyTipsView?.visibility = View.GONE
                        } else {
                            /* 有数据但没有定位权限则显示无权限提示 View */
                            binding?.libMirrorFragmentMirrorStoreIndexPermissionDenyTipsView?.visibility = View.VISIBLE
                            binding?.libMirrorFragmentMirrorStoreIndexPermissionDenyViewTitle?.text = "定位服务未开启，无法查看附近的门店"
                            binding?.libMirrorFragmentMirrorStoreIndexPermissionDenyOpenButton?.apply {
                                text = "去开启"
                                setTextColor(Color.WHITE)
                                setBackgroundResource(R.drawable.lib_mirror_fragment_mirror_store_index_ic_permission_deny_open_button_shape)
                                setRepeatClickListener {
                                    startActivity(Intent().apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        action = "android.settings.APPLICATION_DETAILS_SETTINGS"
                                        data = Uri.fromParts("package", requireContext().packageName, null)
                                    })
                                }
                            }
                        }

                        val mirrorStoreList = arrayListOf<StoreInfoEntity>()
                        if (isHasLocationPermission && (currentLocationCityNameCache == locationCity.cityName)) {
                            val nearbyStoreEntity = it.data.list.removeAt(0)
                            mirrorStoreList.add(StoreInfoEntity(type = StoreInfoEntity.DataType.TYPE_TITLE, typeTitle = "距离最近", storeType = StoreInfoEntity.StoreDataFromType.NEARBY))
                            mirrorStoreList.add(nearbyStoreEntity.apply {
                                type = StoreInfoEntity.DataType.TYPE_STORE
                                storeType = StoreInfoEntity.StoreDataFromType.NEARBY
                            })
                        }

                        if (it.data.list.isNotEmpty()) {
                            when (it.data.stationInfoType) {
                                MirrorStoreListResponse.MirrorStoreListEntity.StationInfoType.MATCHING -> {
                                    mirrorStoreList.add(StoreInfoEntity(type = StoreInfoEntity.DataType.TYPE_TITLE, typeTitle = "附近全部门店", storeType = StoreInfoEntity.StoreDataFromType.DEFAULT))
                                }

                                MirrorStoreListResponse.MirrorStoreListEntity.StationInfoType.RECOMMEND -> {
                                    mirrorStoreList.add(StoreInfoEntity(type = StoreInfoEntity.DataType.TYPE_TITLE, typeTitle = "推荐门店", storeType = StoreInfoEntity.StoreDataFromType.DEFAULT))
                                }
                            }
                        }

                        it.data.list.forEachIndexed { index, storeInfoEntity ->
                            mirrorStoreList.add(storeInfoEntity.apply {
                                type = StoreInfoEntity.DataType.TYPE_STORE
                                storeType = StoreInfoEntity.StoreDataFromType.DEFAULT
                                if (0 == index && isHasLocationPermission && (currentLocationCityNameCache == locationCity.cityName)) {
                                    isShowNearest = true
                                }
                            })
                        }

                        mirrorStoreListAdapter.insert(mirrorStoreList, currentLocationCityNameCache == locationCity.cityName, showLocalAnimCampaign)
                        requestCampaignMirrorStore(
                            cityAddressName = locationCity.cityName,
                            provinceAddressName = locationCity.provinceName, showLocalCampaignAnim = showLocalAnimCampaign
                        )

                    } else {
                        /* 当请求没有数据时需判断是否有定位权限 */
                        if (isHasLocationPermission) {
                            /* 无数据但有定位权限则请求推荐门店 */
                            if (Poseidon.getBoolean(CommonConstant.SpKey.NEAREST_MIRROR_EMPTY_TIPS_SHOWS, true)) {
                                binding?.libMirrorFragmentMirrorStoreIndexPermissionDenyTipsView?.visibility = View.VISIBLE
                            } else {
                                binding?.libMirrorFragmentMirrorStoreIndexPermissionDenyTipsView?.visibility = View.GONE
                            }

                            binding?.libMirrorFragmentMirrorStoreIndexPermissionDenyViewTitle?.text = String.format("%s", "附近尚无西西弗门店，看看以下推荐门店")
                            binding?.libMirrorFragmentMirrorStoreIndexPermissionDenyOpenButton?.apply {
                                text = String.format("%s", "知道了")
                                setTextColor(Color.parseColor("#D7A462"))
                                setBackgroundColor(Color.TRANSPARENT)
                                setOnClickListener {
                                    Poseidon.putBoolean(CommonConstant.SpKey.NEAREST_MIRROR_EMPTY_TIPS_SHOWS, false)
                                    binding?.libMirrorFragmentMirrorStoreIndexPermissionDenyTipsView?.visibility = View.GONE
                                }
                            }

                            requestRecommendMirrorStoreList()
                        } else {
                            /* 无数据同时也没有定位权限，这种情况不存在 */
                        }
                    }
                    binding?.libMirrorFragmentMirrorStoreIndexStickView?.update(mirrorStoreListAdapter.getGroupName(0))
                } ?: response.errorResponse?.let {
                    context?.toast(it.errorMessage)
                }
            }
        }
    }

    /**
     * 请求刷新地图气泡点
     */
    private fun requestMirrorStoreBubble(locationCity: LocationCity) {
        mirrorViewModel.requestMirrorStoreList(
            MirrorListRequest(
                cityAddressName = locationCity.cityName,
                provinceAddressName = locationCity.provinceName,
                glatitude = locationCity.latitude,
                glongitude = locationCity.longitude,
                isCurrentCity = currentLocationCityNameCache == locationCity.cityName
            )
        ).observe(viewLifecycleOwner) { response ->
            response.response?.let {
                if (it.data.list.isNotEmpty()) {
                    if (isHasLocationPermission) {
                        /* 有数据同时也有定位权限则隐藏掉无权限提示 View */
                        binding?.libMirrorFragmentMirrorStoreIndexPermissionDenyTipsView?.visibility = View.GONE
                    } else {
                        /* 有数据但没有定位权限则显示无权限提示 View */
                        binding?.libMirrorFragmentMirrorStoreIndexPermissionDenyTipsView?.visibility = View.VISIBLE
                        binding?.libMirrorFragmentMirrorStoreIndexPermissionDenyViewTitle?.text = "定位服务未开启，无法查看附近的门店"
                        binding?.libMirrorFragmentMirrorStoreIndexPermissionDenyOpenButton?.apply {
                            text = "去开启"
                            setTextColor(Color.WHITE)
                            setBackgroundResource(R.drawable.lib_mirror_fragment_mirror_store_index_ic_permission_deny_open_button_shape)
                            setRepeatClickListener {
                                startActivity(Intent().apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    action = "android.settings.APPLICATION_DETAILS_SETTINGS"
                                    data = Uri.fromParts("package", requireContext().packageName, null)
                                })
                            }
                        }
                    }

                    visibleRegionStoreList.apply {
                        clear()
                        addAll(it.data.list)
                    }
                    renderCityMarkerOnMap(visibleRegionStoreList)
                }
            } ?: response.errorResponse?.let {
                context?.toast(it.errorMessage)
            }
        }
    }

    /**
     * 请求推荐门店列表
     */
    private fun requestRecommendMirrorStoreList() {
        //经纬度为空时不能调这个接口
        if (locationCity.latitude == 0.00 || locationCity.longitude == 0.00) return
        mirrorViewModel.getRecommendMirrorStoreList(MirrorRecommendListRequest(pageSize = 10, pageNum = pageNum, glatitude = locationCity.latitude, glongitude = locationCity.longitude))
            .observe(viewLifecycleOwner) { response ->
                response.response?.let {
                    if (it.data.hasNextPage) {
                        pageNum++
                    } else {
                        pageNum = 1
                    }
                    if (it.data.records.isNotEmpty()) {
                        visibleRegionStoreList.apply {
                            clear()
                            addAll(it.data.records)
                        }
                        renderCityMarkerOnMap(visibleRegionStoreList)

                        val mirrorStoreList = arrayListOf<StoreInfoEntity>()
                        mirrorStoreList.add(StoreInfoEntity(type = StoreInfoEntity.DataType.TYPE_TITLE, typeTitle = "附近暂无门店，你可以逛逛"))

                        it.data.records.forEach { storeInfoEntity ->
                            mirrorStoreList.add(storeInfoEntity.apply {
                                type = StoreInfoEntity.DataType.TYPE_STORE
                            })
                        }

                        mirrorStoreListAdapter.insert(mirrorStoreList, currentLocationCityNameCache == locationCity.cityName)
                    }
                } ?: response.errorResponse?.let {

                }
            }
    }

    /**
     * 请求镜像店访问历史
     */
    private fun requestMirrorStoreVisitHistoryList(latitude: Double, longitude: Double) {
        if (LoginJumpUtils.isLoginJump(requireContext(), false)) {
            mirrorViewModel.getMirrorStoreVisitHistoryList(MirrorHistoryRequest(latitude, longitude)).observe(viewLifecycleOwner) { response ->
                response.response?.let {
                    val historyMirrorList = it.data
                    if (historyMirrorList.isNotEmpty()) {
                        historyMirrorList.forEach { storeInfoEntity ->
                            storeInfoEntity.type = StoreInfoEntity.DataType.TYPE_STORE
                            storeInfoEntity.storeType = StoreInfoEntity.StoreDataFromType.HISTORY
                            storeInfoEntity.isShowDistance = currentLocationCityNameCache == storeInfoEntity.cityAddressName
                        }
                        historyMirrorList.add(0, StoreInfoEntity(type = StoreInfoEntity.DataType.TYPE_TITLE, typeTitle = "常逛门店", storeType = StoreInfoEntity.StoreDataFromType.HISTORY))
                        try {
                            mirrorStoreListAdapter.insertHistory(historyMirrorList)
                        } catch (ignore: ConcurrentModificationException) {
                        }
                    }
                }
            }
        } else {
            mirrorStoreListAdapter.removeHistory()
        }
    }

    override fun onResume() {
        binding?.libMirrorFragmentMirrorStoreIndexMapView?.onResume()
        super.onResume()
    }

    /**
     * 是否显示定位权限弹窗
     */
    private fun checkPermissionToShowDialog() {
        if (!mHasShowSystemPermissionDialog) {
            binding?.libMirrorFragmentMirrorStoreIndexPermission?.visibility = View.GONE
        } else if (PackageManager.PERMISSION_GRANTED == ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)) {
            binding?.libMirrorFragmentMirrorStoreIndexPermission?.visibility = View.GONE
        } else {
            binding?.libMirrorFragmentMirrorStoreIndexPermission?.visibility = View.VISIBLE
            binding?.libMirrorFragmentMirrorStoreIndexPermission?.setOnClickListener {
                //用于拦截底层穿透事件
            }
        }
    }


    /**
     * 主动请求权限
     * 有权限走checkPermission 方法下面的成功回调逻辑
     * 没有权限走申请权限逻辑，走onCreate
     */
    private fun checkPermission(): Boolean {
        if (PackageManager.PERMISSION_GRANTED == ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)) {
            aMapController?.initAvatarOverlay()

            requestLocation(
                failure = {
                    isHasLocationPermission = false
                    binding?.libMirrorFragmentMirrorStoreIndexSelectCityButton?.text = String.format("%s", locationCity.cityName)

                    requestMirrorStoreList(locationCity = locationCity)
                    requestMirrorStoreBubble(locationCity = locationCity)
                },
                finish = {
                    isHasLocationPermission = true

                    requestMirrorStoreList(locationCity = it)
                    requestMirrorStoreBubble(locationCity = it)
                    requestMirrorStoreVisitHistoryList(locationCity.latitude, locationCity.longitude)
                }
            )

            return true
        } else {
            permissionLauncher?.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            return false
        }
    }

    /**
     * 发起定位
     */
    private fun requestLocation(failure: () -> Unit = {}, finish: (LocationCity) -> Unit) {
        context?.location(
            error = {
                binding?.libMirrorFragmentMirrorStoreIndexPermissionDenyTipsView?.visibility = View.VISIBLE
                failure()
            },
            success = { aMapLocation ->
                with(locationCity) {
                    cityName = aMapLocation.city
                    provinceName = aMapLocation.province
                    latitude = aMapLocation.latitude
                    longitude = aMapLocation.longitude

                    saveLocationData(cityName, provinceName, latitude, longitude)
                }

                currentLocationCityNameCache = locationCity.cityName

                binding?.libMirrorFragmentMirrorStoreIndexSelectCityButton?.text = String.format("%s", locationCity.cityName)

                aMapController?.resetCamera(latitude = locationCity.latitude, longitude = locationCity.longitude, animationDuration = 800L)

                finish(locationCity)
            }
        )
    }


    /**
     * 保存当前定位信息或者选择定位信息
     */
    private fun saveLocationData(city: String, province: String, latitude: Double, longitude: Double) {
        LocationUtils.getInstance().setLocationData(
            LocationUtils.LocationCity(
                cityName = city,
                provinceName = province,
                latitude = latitude,
                longitude = longitude
            )
        )
    }

    override fun onPause() {
        binding?.libMirrorFragmentMirrorStoreIndexMapView?.onPause()
        super.onPause()
    }

    override fun onDestroy() {
        binding?.libMirrorFragmentMirrorStoreIndexMapView?.onDestroy()
        EventBus.getDefault().unregister(this)
        binding = null

        aMapController?.onDestroy()
        super.onDestroy()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        binding?.libMirrorFragmentMirrorStoreIndexMapView?.onSaveInstanceState(outState)
    }

    @Subscribe
    fun onEvent(event: Any) {
        when (event) {
            is MirrorDetailEntranceEvent -> {
                requestMirrorStoreVisitHistoryList(locationCity.latitude, locationCity.longitude)
            }

            is LogoutEvent -> {
            }

            is SelectCityEvent -> {
                if (Router.FragmentScope.STORE_INDEX_FRAGMENT == event.comeFromInfo) {
                    mOverlayDataUtil.clearAllData()
                    //当切换回本城市时，需要判断是否有权限且拿到了定位信息
                    if (isHasLocationPermission && (currentLocationCityNameCache == event.cityName)) {
                        requestLocation(
                            failure = {
                                locationCity.provinceName = event.provinceName
                                locationCity.cityName = event.cityName
                                binding?.libMirrorFragmentMirrorStoreIndexSelectCityButton?.text = String.format("%s", event.cityName)
                                binding?.libMirrorFragmentMirrorStoreIndexClickableBubbleView?.performDismissClick()
                                requireContext().requestGeocodeLatLng(locationCity.cityName, locationCity.provinceName) {
                                    selectCity(it)
                                }
                            },
                            finish = {
                                locationCity.provinceName = it.provinceName
                                locationCity.cityName = it.cityName
                                binding?.libMirrorFragmentMirrorStoreIndexSelectCityButton?.text = String.format("%s", event.cityName)
                                binding?.libMirrorFragmentMirrorStoreIndexClickableBubbleView?.performDismissClick()
                                selectCity(LatLng(it.latitude, it.longitude))
                            }
                        )
                    } else {
                        locationCity.provinceName = event.provinceName
                        locationCity.cityName = event.cityName
                        binding?.libMirrorFragmentMirrorStoreIndexSelectCityButton?.text = String.format("%s", event.cityName)
                        binding?.libMirrorFragmentMirrorStoreIndexClickableBubbleView?.performDismissClick()
                        requireContext().requestGeocodeLatLng(locationCity.cityName, locationCity.provinceName) {
                            selectCity(it)
                        }
                    }
                }
            }

            is MirrorStoreIndexFragmentOnResumeEvent -> {
                aMapController?.initAvatarOverlay()
            }

            is AppAwakeEvent -> {
                if (!isHasLocationPermission) {
                    checkPermissionToShowDialog()
                    checkPermission()
                } else {
                    requestMirrorStoreVisitHistoryList(locationCity.latitude, locationCity.longitude)
                }
            }
        }
    }


    /**
     * 提出来SelectCityEvent之后逻辑
     * 选择城市后的逻辑，主要用来刷新当前列表等
     */
    private fun selectCity(location: LatLng) {
        aMapController?.resetCamera(latitude = location.latitude, longitude = location.longitude, animationDuration = 800L, resetTilt = false)
        saveLocationData(locationCity.cityName, locationCity.provinceName, location.latitude, location.longitude)
        requestMirrorStoreList(
            LocationCity(
                provinceName = locationCity.provinceName, cityName = locationCity.cityName,
                latitude = aMapController?.getLatLng()?.latitude ?: 0.0, longitude = aMapController?.getLatLng()?.longitude ?: 0.0
            )
        )

        requestMirrorStoreBubble(
            LocationCity(
                provinceName = locationCity.provinceName, cityName = locationCity.cityName,
                latitude = aMapController?.getLatLng()?.latitude ?: 0.0, longitude = aMapController?.getLatLng()?.longitude ?: 0.0
            )
        )
    }


    /**
     * 定位城市信息
     */
    data class LocationCity(
        var cityName: String = "北京市",
        var provinceName: String = "北京市",
        var latitude: Double = 0.0,
        var longitude: Double = 0.0,
    )
}