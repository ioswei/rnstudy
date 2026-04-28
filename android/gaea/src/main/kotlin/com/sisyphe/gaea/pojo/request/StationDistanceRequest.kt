package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class StationDistanceRequest(
    /**
     * 站点编码
     */
    var stationCode: String? = null,
    /**
     * 经度
     */
    var glongitude: String? = null,
    /**
     * 纬度
     */
    var glatitude: String? = null,
)