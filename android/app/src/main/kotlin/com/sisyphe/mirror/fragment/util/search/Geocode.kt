package com.sisyphe.mirror.fragment.util.search

import android.content.Context
import com.amap.api.maps.model.LatLng
import com.amap.api.services.core.LatLonPoint
import com.amap.api.services.geocoder.GeocodeQuery
import com.amap.api.services.geocoder.GeocodeResult
import com.amap.api.services.geocoder.GeocodeSearch
import com.amap.api.services.geocoder.RegeocodeAddress
import com.amap.api.services.geocoder.RegeocodeQuery
import com.amap.api.services.geocoder.RegeocodeResult

/**
 * 地理编码（将经纬度转换成城市信息）
 */
fun Context.requestGeocodeAddress(latitude: Double, longitude: Double, addressCallBack: (RegeocodeAddress?) -> Unit) {
    GeocodeSearch(this).apply {
        setOnGeocodeSearchListener(object : GeocodeSearch.OnGeocodeSearchListener {
            override fun onRegeocodeSearched(p0: RegeocodeResult?, p1: Int) {
                addressCallBack.invoke(p0?.regeocodeAddress)
            }

            override fun onGeocodeSearched(p0: GeocodeResult?, p1: Int) {
            }
        })
    }.getFromLocationAsyn(RegeocodeQuery(LatLonPoint(latitude, longitude), 200F, GeocodeSearch.AMAP))
}

/**
 * 逆地理编码（将城市信息转换成经纬度）
 */
fun Context.requestGeocodeLatLng(cityName: String, provinceName: String, block: (LatLng) -> Unit) {
    GeocodeSearch(this).apply {
        setOnGeocodeSearchListener(object : GeocodeSearch.OnGeocodeSearchListener {
            override fun onRegeocodeSearched(p0: RegeocodeResult?, p1: Int) {
                if (null != p0) {
                }
            }

            override fun onGeocodeSearched(p0: GeocodeResult?, p1: Int) {
                val addressArray = p0?.geocodeAddressList
                if (true == addressArray?.isNotEmpty()) {
                    block(LatLng(addressArray[0].latLonPoint.latitude, addressArray[0].latLonPoint.longitude, true))
                }
            }
        })
    }.getFromLocationNameAsyn(GeocodeQuery(cityName, provinceName))
}