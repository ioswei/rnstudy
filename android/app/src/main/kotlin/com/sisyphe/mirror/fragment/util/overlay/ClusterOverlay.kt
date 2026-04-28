package com.sisyphe.mirror.fragment.util.overlay

import android.content.Context
import android.graphics.drawable.Drawable
import androidx.core.util.lruCache
import com.amap.api.maps.AMap
import com.amap.api.maps.AMap.OnCameraChangeListener
import com.amap.api.maps.AMapUtils
import com.amap.api.maps.model.BitmapDescriptor
import com.amap.api.maps.model.BitmapDescriptorFactory
import com.amap.api.maps.model.CameraPosition
import com.amap.api.maps.model.LatLng
import com.amap.api.maps.model.Marker
import com.amap.api.maps.model.MarkerOptions
import com.amap.api.maps.model.animation.AlphaAnimation
import com.amap.api.maps.model.animation.Animation.AnimationListener
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.sisyphe.mobile.R
import com.sisyphe.mirror.fragment.view.MirrorStoreCityMarkerView
import com.sisyphe.mirror.fragment.view.MirrorStoreProvinceMarkerView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.math.BigDecimal

/**
 * 集群覆盖物工具
 *
 * 城市门店地图气泡 @see [com.sisyphe.mirror.fragment.view.MirrorStoreCityMarkerView]
 *
 * 省门店地图气泡 @see [com.sisyphe.mirror.fragment.view.MirrorStoreProvinceMarkerView]
 */
class ClusterOverlay(
    /**
     * 上下文
     */
    private val context: Context,

    /**
     * 地图控件
     */
    private val aMap: AMap,
    /**
     * 集群物理尺寸大小（单位：像素）（数值越小触发气泡聚合的距离越短）
     */
    private val clusterSize: UInt = 150u,
    /**
     * 是否开启离屏渲染
     */
    private val offScreenRendering: Boolean = false,
    /**
     * 气泡数据
     */
    private val bubbleList: ArrayList<RegionItem> = arrayListOf()

) : OnCameraChangeListener, CoroutineScope by MainScope() {

    companion object {
        /**
         * 气泡点最大缓存数（单位：个）
         */
        private const val BUBBLE_MAX_SIZE = 40
    }

    private var onCameraChangeListener: OnCameraChangeListener? = null

    /**
     * 记录的最后一次缩放等级
     */
    private var lastZoom = 0F

    fun setOnCameraChangeListener(onCameraChangeListener: OnCameraChangeListener) {
        this.onCameraChangeListener = onCameraChangeListener
    }

    /**
     * 更新城市气泡数据
     */
    fun updateBubbleList(bubbleList: List<RegionItem> = listOf()) {
        this.bubbleList.apply {
            clear()
            addAll(bubbleList)
        }
    }

    /**
     * 气泡点的缓存，提高性能的同时防止 OOM
     */
    private val lruCache by lazy {
        lruCache<Int, BitmapDescriptor>(maxSize = BUBBLE_MAX_SIZE) { _, _, oldValue, _ ->
            oldValue.bitmap.apply {
                if (!this.isRecycled) {
                    recycle()
                }
            }
        }
    }

    /**
     * 集群物理半径（根据地图比例尺实时缩放）
     */
    private var clusterDistance = 0.0

    /**
     * 集群列表
     */
    private val clusterList = arrayListOf<Cluster>()

    /**
     * 地图上气泡对象列表
     */
    private val markerList = arrayListOf<Marker>()

    /**
     * 集群添加到地图的动画
     */
    private val alphaAddAnimation by lazy {
        AlphaAnimation(0f, 1f).apply {
            setDuration(500L)
        }
    }

    init {
        /* 单位像素对应地图上的实际距离（单位：米） */
        val pxInMeter = aMap.scalePerPixel
        clusterDistance = BigDecimal(String.format("%f", pxInMeter)).multiply(BigDecimal(String.format("%d", clusterSize.toInt()))).toDouble()
        aMap.setOnCameraChangeListener(this)
    }

    fun onDestroy() {
        lruCache.evictAll()
    }

    override fun onCameraChange(p0: CameraPosition?) {
        if (null != p0) {
            onCameraChangeListener?.onCameraChange(p0)
        }
    }

    override fun onCameraChangeFinish(p0: CameraPosition?) {
        val zoom = p0?.zoom ?: 0F
        if (zoom != lastZoom) {
            lastZoom = p0?.zoom ?: 0F
            val pxInMeter = aMap.scalePerPixel
            clusterDistance = BigDecimal(String.format("%f", pxInMeter)).multiply(BigDecimal(String.format("%d", clusterSize.toInt()))).toDouble()

            assignCluster()

            if (null != p0) {
                onCameraChangeListener?.onCameraChangeFinish(p0)
            }
        }
    }

    /**
     * 分配集群
     */
    private fun assignCluster() {
        launch(Dispatchers.IO) {
            calculate()
            withContext(Dispatchers.Main) {
                addClusterToMap(clusterList)
            }
        }
    }

    /**
     * 遍历计算集群组合
     */
    @Synchronized
    private fun calculate() {
        val localBubbleList: ArrayList<RegionItem> = arrayListOf()
        localBubbleList.addAll(bubbleList)
        synchronized(localBubbleList) {
            clusterList.clear()
            val visibleBounds = aMap.projection.visibleRegion.latLngBounds
            localBubbleList.forEach {
                val latLng = it.getPosition()
                if (!offScreenRendering) {
                    if (visibleBounds.contains(latLng)) {
                        val cluster = getCluster(latLng, clusterList)
                        if (null != cluster) {
                            cluster.addClusterItem(it)
                        } else {
                            clusterList.add(Cluster(latLng).apply {
                                addClusterItem(it)
                            })
                        }
                    }
                } else {
                    val cluster = getCluster(latLng, clusterList)
                    if (null != cluster) {
                        cluster.addClusterItem(it)
                    } else {
                        clusterList.add(Cluster(latLng).apply {
                            addClusterItem(it)
                        })
                    }
                }
            }
        }
    }

    /**
     * 集群渲染前置操作
     */
    private fun addClusterToMap(clusterList: ArrayList<Cluster> = arrayListOf()) {
        val allClusterList = arrayListOf<Cluster>()
        allClusterList.addAll(clusterList)

        val removeMarkerList = arrayListOf<Marker>()
        removeMarkerList.addAll(markerList)
        val alphaAnimation = AlphaAnimation(1f, 0f).apply {
            setDuration(500L)
        }
        val alphaRemoveAnimationListener = AlphaRemoveAnimationListener(removeMarkerList)
        removeMarkerList.forEach {
            it.setAnimation(alphaAnimation)
            it.setAnimationListener(alphaRemoveAnimationListener)
            it.startAnimation()
        }

        allClusterList.forEach {
            addSingleClusterToMap(it)
        }
    }

    /**
     * 渲染单个集群
     */
    private fun addSingleClusterToMap(cluster: Cluster) {
        cluster?.getClusterCount()?.let {
            //聚合图层只有一个城市站点
            if (it == 1) {
                showSingleOverlay(cluster)
            } else {
                //聚合图层不止一个城市站点
                val data = cluster.getClusterList()
                if (data.size > 1) {
                    showCityThirtyYearsHead(data, cluster)
                } else {
                    val descriptor = BitmapDescriptorFactory.fromView(
                        MirrorStoreProvinceMarkerView(context).apply {
                            setData(it.toUInt(), cluster.getClusterList(), lastZoom)
                        }
                    )
                    addMarker(cluster, descriptor)
                }
            }
        }
    }


    /**
     * 聚合图层上面只有1和图钉的情况
     */
    private fun showSingleOverlay(cluster: Cluster) {
        val storeInfoEntity = cluster.getClusterList()[0].getStoreInfoEntity()
        if (storeInfoEntity.hasGuideAd && storeInfoEntity.guideAdImagePath.isNotEmpty()) {
            Glide.with(context).asDrawable()
                .load(storeInfoEntity.guideAdImagePath)
                .into(object : CustomTarget<Drawable>() {
                    override fun onResourceReady(resource: Drawable, transition: com.bumptech.glide.request.transition.Transition<in Drawable>?) {
                        val descriptor = BitmapDescriptorFactory.fromView(
                            MirrorStoreCityMarkerView(context).apply {
                                setData(storeInfoEntity, lastZoom, resource)
                            }
                        )
                        addMarker(cluster, descriptor)
                    }

                    override fun onLoadCleared(placeholder: Drawable?) {
                    }
                })
            return

        }
        val descriptor = BitmapDescriptorFactory.fromView(
            MirrorStoreCityMarkerView(context).apply {
                setData(storeInfoEntity, lastZoom)
            }
        )
        addMarker(cluster, descriptor)
    }


    private fun showCityThirtyYearsHead(regionList: ArrayList<RegionItem> = arrayListOf(), cluster: Cluster) {
        val items = arrayListOf<RegionItem>()
        items.addAll(regionList)
        items.forEachIndexed { index, regionItem ->
            if (regionItem.getStoreInfoEntity().hasGuideAd && regionItem.getStoreInfoEntity().guideAdImagePath.isNotEmpty()) {
                Glide.with(context).asDrawable()
                    .load(regionItem.getStoreInfoEntity().guideAdImagePath)
                    .placeholder(R.mipmap.ic_share_download_logo)
                    .into(object : CustomTarget<Drawable>() {
                        override fun onResourceReady(resource: Drawable, transition: com.bumptech.glide.request.transition.Transition<in Drawable>?) {
                            val descriptor = BitmapDescriptorFactory.fromView(
                                MirrorStoreProvinceMarkerView(context).apply {
                                    setData(cluster.getClusterCount().toUInt(), cluster.getClusterList(), lastZoom, resource)
                                }
                            )
                            addMarker(cluster, descriptor)
                        }

                        override fun onLoadCleared(placeholder: Drawable?) {
                        }
                    })
                return
            }

            if (index == items.size - 1) {
                val descriptor = BitmapDescriptorFactory.fromView(
                    MirrorStoreProvinceMarkerView(context).apply {
                        setData(cluster.getClusterCount().toUInt(), cluster.getClusterList(), lastZoom)
                    }
                )
                addMarker(cluster, descriptor)
            }
        }
    }


    private fun addMarker(cluster: Cluster, descriptor: BitmapDescriptor) {
        val latLng = cluster.getClusterCenter()
        val markerOption = MarkerOptions().apply {
            anchor(.5f, .5f)
            icon(descriptor)
            position(latLng)
        }
        val marker = aMap.addMarker(markerOption)
        marker.setAnimation(alphaAddAnimation)
        marker.`object` = cluster
        cluster.setMarker(marker)
        markerList.add(marker)
    }


    /**
     * 判断目标经纬度是否可以依附在某个集群内，如果可以则返回该集群，反之则返回空
     *
     * @param latLng 目标经纬度
     *
     * @param clusterList 集群
     */
    private fun getCluster(latLng: LatLng, clusterList: ArrayList<Cluster>): Cluster? {
        clusterList.forEach {
            val clusterCenterPoint = it.getClusterCenter()
            val distance = AMapUtils.calculateLineDistance(latLng, clusterCenterPoint)
            /* 此处剔除室内模式 */
            if (aMap.cameraPosition.zoom < 19 && (distance < clusterDistance)) {
                return it
            }
        }
        return null
    }

    fun showCityStoreMarker() {
        assignCluster()
    }

    fun hideCityStoreMarker() {
        assignCluster()
    }

    /**
     * 气泡消失动画
     */
    private inner class AlphaRemoveAnimationListener(private val removeMarkerList: ArrayList<Marker>) : AnimationListener {

        override fun onAnimationStart() {
            removeMarkerList.forEach {
                if (!it.isRemoved) {
                    it.remove()
                }
            }
        }

        override fun onAnimationEnd() {
            removeMarkerList.clear()
        }
    }

    interface OnCameraChangeListener {
        fun onCameraChange(cameraPosition: CameraPosition)
        fun onCameraChangeFinish(cameraPosition: CameraPosition)
    }
}