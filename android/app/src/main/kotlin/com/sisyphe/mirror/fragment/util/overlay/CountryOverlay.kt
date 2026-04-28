package com.sisyphe.mirror.fragment.util.overlay

import android.content.Context
import com.amap.api.maps.AMap
import com.amap.api.maps.model.BitmapDescriptorFactory
import com.amap.api.maps.model.Marker
import com.amap.api.maps.model.MarkerOptions
import com.sisyphe.mirror.fragment.view.MirrorStoreProvinceMarkerView

/**
 * 国家门店覆盖物工具
 */
class CountryOverlay(private val context: Context, private val aMap: AMap) {

    private var countryMarker: Marker? = null

    private var countryMarkerOption: MarkerOptions? = null

    init {
        assignMarker()
    }

    private fun assignMarker() {
        countryMarkerOption = MarkerOptions().apply {
            position(CAPITAL)
            draggable(false)
            icon(
                BitmapDescriptorFactory.fromView(
                    MirrorStoreProvinceMarkerView(context).apply {
                        setData()
                    }
                )
            )
            isFlat = false
        }
    }


    /**
     * 将全国气泡渲染至地图
     */
    private fun pinCountryMarkerToMap() {
        aMap.apply {
            countryMarkerOption?.let {
                countryMarker = addMarker(it)
            }
        }
    }

    /**
     * 显示全国气泡
     */
    fun showCountryStoreMarker() {
        pinCountryMarkerToMap()
    }

    /**
     * 隐藏全国气泡
     */
    fun hideCountryStoreMarker() {
        countryMarker?.destroy()
    }

    fun destroy() {
        countryMarker?.apply {
            this.remove()
            this.destroy()
        }
        countryMarker = null

        countryMarkerOption = null
    }

}