@file:JvmName("LocationUtil")
@file:JvmMultifileClass

package com.sisyphe.framework

import android.content.Context
import android.location.Location
import android.location.LocationManager
import com.amap.api.location.AMapLocation
import com.amap.api.location.AMapLocationClient
import com.amap.api.location.AMapLocationClientOption
import com.amap.api.maps.model.LatLng
import com.amap.api.services.geocoder.RegeocodeAddress
import com.poseidon.Poseidon
import com.sisyphe.framework.location.LocationUtils
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.trojan
import com.troy.Trojan

/**
 * 定位工具
 * @param isMock 定位失败时是否返回模拟数据
 * @param error 定位失败
 * @param success 定位成功
 */
inline fun Context.location(isMock: Boolean = true, crossinline error: (AMapLocation) -> Unit = {}, crossinline success: (AMapLocation) -> Unit) {
    AMapLocationClient(applicationContext).apply {
        setLocationOption(AMapLocationClientOption().apply {
            locationMode = AMapLocationClientOption.AMapLocationMode.Hight_Accuracy
            isLocationCacheEnable = true
            isOnceLocation = true

            /* 以下设置用于开发测试，上线请关闭 */
//            isNeedAddress = true
//            isMockEnable = true
//            cacheTimeOut = 60000
//            isLocationCacheEnable = true
//            locationMode = AMapLocationClientOption.AMapLocationMode.Hight_Accuracy
        })
        setLocationListener {
            trojan.debug("location: ${it.toStr()}")
            if (AMapLocation.LOCATION_SUCCESS == it.errorCode) {
                val latLng = Poseidon.getObject(CommonConstant.SpKey.GPS_PICK_OBJECT, LatLng::class.java)
                val reGeocodeAddress = Poseidon.getObject(CommonConstant.SpKey.ADDRESS_PICK_OBJECT, RegeocodeAddress::class.java)
                if (null != latLng && null != reGeocodeAddress) {
                    it.latitude = latLng.latitude
                    it.longitude = latLng.longitude
                    it.district = reGeocodeAddress.district
                    it.city = reGeocodeAddress.city
                    it.cityCode = reGeocodeAddress.cityCode
                    it.province = reGeocodeAddress.province
                    it.address = reGeocodeAddress.formatAddress
                    it.adCode = reGeocodeAddress.adCode
                    it.country = reGeocodeAddress.country
                }
                success(it)
            } else {
                if (isMock) {
                    val aMapLocation = AMapLocation(Location(LocationManager.NETWORK_PROVIDER))
                    aMapLocation.errorCode = AMapLocation.LOCATION_SUCCESS
                    aMapLocation.latitude = 39.90848166273722
                    aMapLocation.longitude = 116.39720210983462
                    aMapLocation.district = "东城区"
                    aMapLocation.city = "北京市"
                    aMapLocation.province = "北京市"
                    success(aMapLocation)
                } else {
                    error(it)
                }
            }
        }
    }.startLocation()
}
