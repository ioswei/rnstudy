package com.sisyphe.gaea.pojo.mirror.request

import kotlinx.serialization.Serializable

@Serializable
data class MirrorListRequest(
    var cityAddressName: String? = null,
    var provinceAddressName: String? = null,
    var showName: String? = null,
    var glatitude: Double? = null,
    var glongitude: Double? = null,
    var isCurrentCity: Boolean = false,
    /**
     * 返回数据级别类型 可用值:PROVINCE-省级,CITY-城市
     */
    var resultType: String = "CITY",
    /**
     * 是否只查询当前城市
     */
    var isFilter: Boolean = false,
)