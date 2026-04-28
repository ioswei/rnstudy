package com.sisyphe.framework.location


/**
 * 定位信息保存
 */
class LocationUtils {


    var mLocationCity: LocationCity? = null

    companion object {
        fun getInstance() = InstanceHelper.sSingle
    }


    fun setLocationData(locationCity: LocationCity) {
        mLocationCity = locationCity
    }


    object InstanceHelper {
        val sSingle = LocationUtils()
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