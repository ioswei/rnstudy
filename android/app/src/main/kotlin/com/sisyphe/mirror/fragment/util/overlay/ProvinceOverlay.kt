package com.sisyphe.mirror.fragment.util.overlay

import android.content.Context
import android.graphics.drawable.Drawable
import com.amap.api.maps.AMap
import com.amap.api.maps.model.BitmapDescriptorFactory
import com.amap.api.maps.model.LatLng
import com.amap.api.maps.model.Marker
import com.amap.api.maps.model.MarkerOptions
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.sisyphe.gaea.pojo.mirror.response.ProvinceMirrorStoreListResponse
import com.sisyphe.mirror.fragment.view.MirrorStoreProvinceMarkerView

/**
 * 省门店覆盖物工具
 */
class ProvinceOverlay(private val context: Context, private val aMap: AMap, private val arrayList: List<ProvinceMirrorStoreListResponse.ProvinceMirrorStoreListEntity>) {

    /**
     * 省门店气泡数据缓存（仅用于回收气泡用）
     */
    private val provinceMarkerList = arrayListOf<Marker>()

    private val markerList = arrayListOf<MarkerOptions>()

    init {
        assignMarker()
    }

    /**
     * 通过数据
     */
    private fun assignMarker() {
        arrayList.forEach {
            if (it.mapIconUrl.isNotEmpty()) {
                Glide.with(context)
                    .load(it.mapIconUrl)
                    .into(object : CustomTarget<Drawable>() {
                        override fun onResourceReady(resource: Drawable, transition: com.bumptech.glide.request.transition.Transition<in Drawable>?) {
                            addMarkerOptionsData(it, resource)
                        }

                        override fun onLoadCleared(placeholder: Drawable?) {
                            addMarkerOptionsData(it, null)
                        }
                    })
            } else {
                addMarkerOptionsData(it, null)
            }
        }
    }

    /**
     * 临时解决方案，解决图片在地图上显示不全的问题
     */
    private fun addMarkerOptionsData(provinceMirrorStoreListEntity: ProvinceMirrorStoreListResponse.ProvinceMirrorStoreListEntity, resource: Drawable?) {
        markerList.add(
            MarkerOptions().apply {
                position(LatLng(provinceMirrorStoreListEntity.basePoint[0], provinceMirrorStoreListEntity.basePoint[1]))
                draggable(false)
                icon(
                    BitmapDescriptorFactory.fromView(
                        MirrorStoreProvinceMarkerView(context).apply {
                            if (resource != null) {
                                setProvinceThirtyYearsHead(resource)
                            }
                            setData()
                        }
                    )
                )
                isFlat = false
            }
        )
    }

    /**
     * 将省气泡渲染至地图
     */
    private fun pinProvinceMarkerToMap() {
        aMap.apply {
            provinceMarkerList.forEach {
                it.remove()
                it.destroy()
            }
            provinceMarkerList.clear()
            provinceMarkerList.addAll(addMarkers(markerList, false))
        }
    }

    /**
     * 显示省门店气泡
     */
    fun showProvinceStoreMarker() {
        pinProvinceMarkerToMap()
    }

    /**
     * 隐藏省门店气泡
     */
    fun hideProvinceStoreMarker() {
        provinceMarkerList.forEach {
            it.remove()
            it.destroy()
        }

        provinceMarkerList.clear()
    }

    fun destroy() {
        provinceMarkerList.clear()
        markerList.clear()
    }

}