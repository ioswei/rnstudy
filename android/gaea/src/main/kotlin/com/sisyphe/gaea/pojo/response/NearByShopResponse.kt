package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

/**
 * 商品详情获取附近门店
 */
@Serializable
data class NearByShopResponse(var data: ArrayList<NearByShopInfo> = arrayListOf()) : SuperResponse() {

    @Serializable
    @Parcelize
    class NearByShopInfo(
        /**
         * 纬度 百度坐标系 (BD-09)
         */
        var blatitude: Double = 0.0,
        /**
         * 经度 百度坐标系 (BD-09)
         */
        var blongitude: Double = 0.0,
        /**
         * 纬度 火星坐标系 (GCJ-02)
         */
        var glatitude: Double = 0.0,
        /**
         * 经度 火星坐标系 (GCJ-02)
         */
        var glongitude: Double = 0.0,
        /**
         * 纬度 地心坐标系 (WGS-84)
         */
        var wlatitude: Double = 0.0,
        /**
         * 经度 地心坐标系 (WGS-84)
         */
        var wlongitude: Double = 0.0,
        /**
         * 详细地址
         */
        var addressDetail: String = "",
        /**
         * 直线距离 单位公里
         */
        var distance: Double = 0.0,
        /**
         * 显示名字
         */
        var showName: String = "",
        /**
         * 是否有库存
         */
        var stock: Boolean = false,
        /**
         * 是否是线上商城
         */
        var isOnlineStation: Boolean = false,
        /**
         * 站点编码
         */
        var stationCode: String = "",
    ) : Parcelable

}