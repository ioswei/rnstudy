package com.sisyphe.mirror.fragment.util.amap

import android.content.Context
import android.graphics.Point
import com.amap.api.maps.AMap
import com.amap.api.maps.AMapOptions
import com.amap.api.maps.CameraUpdateFactory
import com.amap.api.maps.model.CameraPosition
import com.amap.api.maps.model.CustomMapStyleOptions
import com.amap.api.maps.model.LatLng
import com.amap.api.maps.model.LatLngBounds
import com.amap.api.maps.model.Marker
import com.amap.api.maps.model.MyLocationStyle
import com.sisyphe.gaea.pojo.mirror.response.ProvinceMirrorStoreListResponse
import com.sisyphe.mirror.fragment.util.overlay.AvatarOverlay
import com.sisyphe.mirror.fragment.util.overlay.Cluster
import com.sisyphe.mirror.fragment.util.overlay.ClusterOverlay
import com.sisyphe.mirror.fragment.util.overlay.CountryOverlay
import com.sisyphe.mirror.fragment.util.overlay.ProvinceOverlay
import com.sisyphe.mirror.fragment.util.overlay.RegionItem
import com.sisyphe.mirror.fragment.util.search.requestGeocodeAddress
import com.sisyphe.toolkit.roundPx

/**
 * 地图控制器
 *
 * 用户指示器微型控件 @see [com.sisyphe.mirror.fragment.view.MirrorStoreUserIndicatorMiniView]
 *
 * 聚合效果工具 @see [com.sisyphe.mirror.fragment.util.overlay.ClusterOverlay]
 *
 * 全国覆盖物 @see [com.sisyphe.mirror.fragment.util.overlay.CountryOverlay]
 *
 * 省门店覆盖物 @see [com.sisyphe.mirror.fragment.util.overlay.ProvinceOverlay]
 *
 * 头像覆盖物 @see [com.sisyphe.mirror.fragment.util.overlay.AvatarOverlay]
 */
class AMapController(private val context: Context, private val aMap: AMap) : ClusterOverlay.OnCameraChangeListener {

    private var avatarOverlay: AvatarOverlay? = null

    private var countryOverlay: CountryOverlay? = null

    private var provinceOverlay: ProvinceOverlay? = null

    private var clusterOverlay: ClusterOverlay? = null

    init {
        initAMap()
    }

    private var onMapClickListener: () -> Unit = {}

    private var onMapLoadListener: () -> Unit = {}

    private var onMarkerClickListener: (Marker) -> Unit = {}

    private var onCameraChangeFinishListener: (provinceName: String, cityName: String, latLng: LatLng?) -> Unit = { _, _, _ -> }

    fun setOnCameraChangeFinishListener(onCameraChangeFinishListener: (provinceName: String, cityName: String, latLng: LatLng?) -> Unit) {
        this.onCameraChangeFinishListener = onCameraChangeFinishListener
    }

    fun setOnMapClickListener(onMapClickListener: () -> Unit) {
        this.onMapClickListener = onMapClickListener
    }

    fun setOnMapLoadListener(onMapLoadListener: () -> Unit) {
        this.onMapLoadListener = onMapLoadListener
    }

    fun setOnMarkerListener(onMarkerListener: (Marker) -> Unit) {
        this.onMarkerClickListener = onMarkerListener
    }

    private fun initAMap() {
        aMap.apply {
            isTrafficEnabled = false
            mapType = AMap.MAP_TYPE_NORMAL

            setCustomMapStyle(CustomMapStyleOptions().apply {
                isEnable = true

                val styleDataArray = context.assets?.open("amap/style.data")?.readBytes()
                val styleExtraDataArray = context.assets?.open("amap/style_extra.data")?.readBytes()

                styleData = styleDataArray
                styleExtraData = styleExtraDataArray
            })

            myLocationStyle = MyLocationStyle().apply {
                myLocationType(MyLocationStyle.LOCATION_TYPE_LOCATE)
                showMyLocation(false)
            }

            isMyLocationEnabled = false

            setOnMapClickListener {
                onMapClickListener()
            }

            setOnMapLoadedListener {
                onMapLoadListener()
            }

            setOnMarkerClickListener {
                it.setToTop()
                onMarkerClickListener(it)
                val cluster = it.`object` as Cluster?
                if (4 >= aMap.cameraPosition.zoom) {
                    //缩放到刚开始进入地图的级别
                    aMap.animateCamera(CameraUpdateFactory.newLatLngZoom(it.position, 5.5f), 800L, null)
                } else if (aMap.cameraPosition.zoom > 4 && 10f > aMap.cameraPosition.zoom) {
                    //缩放到刚开始进入地图的级别
                    aMap.animateCamera(CameraUpdateFactory.newLatLngZoom(it.position, 12f), 800L, null)
                } else if (10 <= aMap.cameraPosition.zoom) {
                    if ((cluster?.getClusterCount() ?: 0) > 1) {
                        //markClick(cluster)
                        aMap.animateCamera(CameraUpdateFactory.newLatLngZoom(it.position, 16f), 800L, null)
                    }
                }
                cluster?.getClusterCount() != 1
            }
        }

        aMap.uiSettings.apply {
            isZoomControlsEnabled = false
            isCompassEnabled = false
            isMyLocationButtonEnabled = false
            isScaleControlsEnabled = false
            isRotateGesturesEnabled = false
            isTiltGesturesEnabled = false
            logoPosition = AMapOptions.LOGO_POSITION_BOTTOM_LEFT
            setLogoBottomMargin(22.roundPx())
        }
    }


    /**
     * 动态调整地图展示整屏Marker
     * 所有Marker容纳在一个屏幕范围内
     */
    private fun markClick(cluster: Cluster? = null) {
        val builder = LatLngBounds.Builder()
        cluster?.let {
            for (item in it.getClusterList()) {
                builder.include(item.getPosition())
            }
        }
        val latLngBounds = builder.build()
        aMap.animateCamera(CameraUpdateFactory.newLatLngBounds(latLngBounds, 100.roundPx()))
    }

    /**
     * 重置相机位置
     *
     * @param latitude 纬度
     * @param longitude 经度
     * @param zoom 缩放级别
     * @param animationDuration 动画执行时长（0 表示没动画）
     * @param resetTilt 是否重置倾斜角
     * @param subHeight 头像向上便宜的屏幕高度
     */
    fun resetCamera(latitude: Double, longitude: Double, zoom: Float = 13f, animationDuration: Long = 0L, resetTilt: Boolean = true, subHeight: Int = (179 - 94).roundPx()) {
        if (resetTilt) {
            aMap.animateCamera(CameraUpdateFactory.changeTilt(0F), 300L, object : AMap.CancelableCallback {
                override fun onFinish() {
                    if (aMap.cameraPosition.zoom != zoom) {
                        aMap.animateCamera(CameraUpdateFactory.zoomTo(zoom), animationDuration, object : AMap.CancelableCallback {
                            override fun onFinish() {
                                val projection = aMap.projection
                                val center = projection.toScreenLocation(LatLng(latitude, longitude))
                                val curCenter = Point(center.x, center.y + subHeight)
                                val curLatLng = projection.fromScreenLocation(curCenter)
                                aMap.moveCamera(CameraUpdateFactory.newLatLng(curLatLng))
                            }

                            override fun onCancel() {
                            }
                        })
                    } else {
                        val projection = aMap.projection
                        val center = projection.toScreenLocation(LatLng(latitude, longitude))
                        val curCenter = Point(center.x, center.y + subHeight)
                        val curLatLng = projection.fromScreenLocation(curCenter)
                        aMap.moveCamera(CameraUpdateFactory.newLatLng(curLatLng))
                    }
                }

                override fun onCancel() = Unit
            })
        } else {
            if (aMap.cameraPosition.zoom != zoom) {
                aMap.animateCamera(CameraUpdateFactory.zoomTo(zoom), animationDuration, object : AMap.CancelableCallback {
                    override fun onFinish() {
                        val projection = aMap.projection
                        val center = projection.toScreenLocation(LatLng(latitude, longitude))
                        val curCenter = Point(center.x, center.y + subHeight)
                        val curLatLng = projection.fromScreenLocation(curCenter)
                        aMap.moveCamera(CameraUpdateFactory.newLatLng(curLatLng))
                    }

                    override fun onCancel() {
                    }
                })

            } else {
                val projection = aMap.projection
                val center = projection.toScreenLocation(LatLng(latitude, longitude))
                val curCenter = Point(center.x, center.y + subHeight)
                val curLatLng = projection.fromScreenLocation(curCenter)
                aMap.moveCamera(CameraUpdateFactory.newLatLng(curLatLng))
            }
        }
    }

    fun resetZoom(zoom: Float = 14f, animationDuration: Long = 300L) {
        aMap.animateCamera(CameraUpdateFactory.zoomTo(zoom), animationDuration, null)
    }

    /**
     * 初始化聚合层
     */
    fun initClusterOverlay(bubbleList: ArrayList<RegionItem>) {
        if (null == clusterOverlay) {
            clusterOverlay = ClusterOverlay(context = context, aMap = aMap, offScreenRendering = true, bubbleList = bubbleList)
        }
        clusterOverlay?.setOnCameraChangeListener(this)
    }


    /**
     * 初始化聚合层
     * 上面的方法可以废弃，因为在setOnCameraChangeFinishListener方法中通过方法
     * updateClusterMarker更新了bubbleList
     * 目前initClusterOverlay 构造暂时保留
     */
    fun initClusterOverlay() {
        if (null == clusterOverlay) {
            clusterOverlay = ClusterOverlay(context = context, aMap = aMap, offScreenRendering = true, bubbleList = arrayListOf())
        }
        clusterOverlay?.setOnCameraChangeListener(this)
    }

    /**
     * 初始化定位头像层
     */
    fun initAvatarOverlay() {
        if (null == avatarOverlay) {
            avatarOverlay = AvatarOverlay(context = context, aMap = aMap)
        }
        avatarOverlay?.refreshAvatarPosition()
    }

    /**
     * 初始化全国层
     */
    fun initCountryOverlay() {
        if (null == countryOverlay) {
            countryOverlay = CountryOverlay(context = context, aMap = aMap)
        }
    }

    /**
     * 初始化省门店层
     */
    fun initProvinceOverlay(arrayList: List<ProvinceMirrorStoreListResponse.ProvinceMirrorStoreListEntity>) {
        if (null == provinceOverlay) {
            provinceOverlay = ProvinceOverlay(context = context, aMap = aMap, arrayList = arrayList)
        }
    }

    override fun onCameraChange(cameraPosition: CameraPosition) {

    }

    /**
     * 刷新聚合层数据
     */
    fun updateClusterMarker(arrayList: ArrayList<RegionItem>) {
        clusterOverlay?.updateBubbleList(arrayList)
        clusterOverlay?.showCityStoreMarker()
    }

    /**
     * 获取定位经纬度
     */
    fun getLatLng(): LatLng? {
        return avatarOverlay?.getLatLng()
    }

    override fun onCameraChangeFinish(cameraPosition: CameraPosition) {
        if (4f >= cameraPosition.zoom) {
            /* 显示全国气泡 */
            countryOverlay?.showCountryStoreMarker()
            /* 隐藏省气泡 */
            provinceOverlay?.hideProvinceStoreMarker()
        } else if (4f < cameraPosition.zoom && 10f > cameraPosition.zoom) {
            /* 显示省门店气泡 */
            provinceOverlay?.showProvinceStoreMarker()

            /* 隐藏全国气泡 */
            countryOverlay?.hideCountryStoreMarker()

            /* 隐藏城市门店气泡 */
            clusterOverlay?.updateBubbleList()
            clusterOverlay?.hideCityStoreMarker()
        } else if (10f <= cameraPosition.zoom) {
            /* 隐藏省门店气泡 */
            provinceOverlay?.hideProvinceStoreMarker()

            /**
             * 显示城市门店气泡，此操作需要将当前中心经纬度转换成对应的城市再通知到外部请求数据；
             * 最后异步调用 @see [com.sisyphe.mirror.fragment.util.amap.AMapController.updateClusterMarker]
             * 方法刷新城市门店数据
             */
            context.requestGeocodeAddress(latitude = cameraPosition.target.latitude, longitude = cameraPosition.target.longitude) {
                /* 此处需要从外部获取新的城市门店数据 */
                onCameraChangeFinishListener(it?.province ?: "", it?.city ?: "", avatarOverlay?.getLatLng())
            }
        }
    }

    fun onDestroy() {
        avatarOverlay?.destroy()
        clusterOverlay?.onDestroy()
        provinceOverlay?.destroy()
    }
}


/* 以下是mini控件逻辑 */
//                override fun onCameraChange(p0: CameraPosition?) {
//                    if (null != p0) {
//                        val userLatitude = locationCity.latitude
//                        val userLongitude = locationCity.longitude
//
//                        val centerLatitude = p0.target.latitude
//                        val centerLongitude = p0.target.longitude
//
////                        val angle = atan2(centerLongitude - userLongitude, centerLatitude - userLatitude) * (180f / Math.PI)
////                        val isInVisibleRegion = projection.visibleRegion.latLngBounds.contains(LatLng(userLatitude, userLongitude))
////                        if (!isInVisibleRegion) {
////                            when {
////                                -15.0 <= angle && 75.0 > angle -> {
////                                    binding?.libMirrorFragmentMirrorStoreIndexUserIndicatorView?.apply {
////                                        layoutParams = LayoutParams(37.roundPx(), 37.roundPx()).apply {
////                                            leftToLeft = LayoutParams.PARENT_ID
////                                            bottomToBottom = LayoutParams.PARENT_ID
////
////                                            setMargins(16.roundPx(), 0, 0, 200.roundPx())
////                                        }
////
////                                        setDirection(Direction.SOUTH_AND_SOUTHWEST)
////                                    }
////                                }
////                                angle in 70.0..105.0 -> {
////                                    binding?.libMirrorFragmentMirrorStoreIndexUserIndicatorView?.apply {
////                                        layoutParams = LayoutParams(37.roundPx(), 37.roundPx()).apply {
////                                            leftToLeft = LayoutParams.PARENT_ID
////                                            bottomToBottom = LayoutParams.PARENT_ID
////                                            topToTop = LayoutParams.PARENT_ID
////
////                                            setMargins(16.roundPx(), 0, 0, 0)
////                                        }
////                                        setDirection(Direction.WEST)
////                                    }
////                                }
////                                105.0 < angle && 165.0 > angle -> {
////                                    binding?.libMirrorFragmentMirrorStoreIndexUserIndicatorView?.apply {
////                                        layoutParams = LayoutParams(37.roundPx(), 37.roundPx()).apply {
////                                            leftToLeft = LayoutParams.PARENT_ID
////                                            topToBottom = R.id.lib_mirror_fragment_mirror_store_index_action_bar
////
////                                            setMargins(16.roundPx(), 16.roundPx(), 0, 0)
////                                        }
////                                        setDirection(Direction.NORTHWEST)
////                                    }
////                                }
////                                angle in 165.0..180.0 || angle in -180.0..-165.0 -> {
////                                    binding?.libMirrorFragmentMirrorStoreIndexUserIndicatorView?.apply {
////                                        layoutParams = LayoutParams(37.roundPx(), 37.roundPx()).apply {
////                                            leftToLeft = LayoutParams.PARENT_ID
////                                            rightToRight = LayoutParams.PARENT_ID
////                                            topToBottom = R.id.lib_mirror_fragment_mirror_store_index_action_bar
////
////                                            setMargins(0, 2.roundPx(), 0, 0)
////                                        }
////                                        setDirection(Direction.NORTH)
////                                    }
////                                }
////                                -165.0 < angle && -105.0 > angle -> {
////                                    binding?.libMirrorFragmentMirrorStoreIndexUserIndicatorView?.apply {
////                                        layoutParams = LayoutParams(37.roundPx(), 37.roundPx()).apply {
////                                            rightToRight = LayoutParams.PARENT_ID
////                                            topToBottom = R.id.lib_mirror_fragment_mirror_store_index_action_bar
////
////                                            setMargins(0, 16.roundPx(), 16.roundPx(), 0)
////                                        }
////                                        setDirection(Direction.NORTHEAST)
////                                    }
////                                }
////                                angle in -105.0..-75.0 -> {
////                                    binding?.libMirrorFragmentMirrorStoreIndexUserIndicatorView?.apply {
////                                        layoutParams = LayoutParams(37.roundPx(), 37.roundPx()).apply {
////                                            rightToRight = LayoutParams.PARENT_ID
////                                            topToTop = LayoutParams.PARENT_ID
////                                            bottomToBottom = LayoutParams.PARENT_ID
////
////                                            setMargins(0, 0, 16.roundPx(), 0)
////                                        }
////                                        setDirection(Direction.EAST)
////                                    }
////                                }
////                                -75.0 < angle && -15.0 > angle -> {
////                                    binding?.libMirrorFragmentMirrorStoreIndexUserIndicatorView?.apply {
////                                        layoutParams = LayoutParams(37.roundPx(), 37.roundPx()).apply {
////                                            rightToRight = LayoutParams.PARENT_ID
////                                            bottomToBottom = LayoutParams.PARENT_ID
////
////                                            setMargins(0, 0, 16.roundPx(), 200.roundPx())
////                                        }
////                                        setDirection(Direction.SOUTHEAST)
////                                    }
////                                }
////                                else -> {
////                                    Direction.UNDEFINED
////                                    binding?.libMirrorFragmentMirrorStoreIndexUserIndicatorView?.apply {
////                                        setDirection(Direction.UNDEFINED)
////                                    }
////                                }
////                            }
////                        } else {
////                            binding?.libMirrorFragmentMirrorStoreIndexUserIndicatorView?.apply {
////                                setDirection(Direction.UNDEFINED)
////                            }
////                        }
//                    }
//                }
//        }
//    }