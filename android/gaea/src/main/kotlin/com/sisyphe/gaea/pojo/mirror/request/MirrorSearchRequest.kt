package com.sisyphe.gaea.pojo.mirror.request

import kotlinx.serialization.Serializable

/**
 *Created by chm
 *on 2021/3/18
 */
@Serializable
data class MirrorSearchRequest(
    var cityAddressName: String? = null,
    var showName: String? = null,
    var glatitude: Double? = null,
    var glongitude: Double? = null,
    var pageNum: Int = 1,
    var pageSize: Int = 10,
    /**
     * 是否过滤发布地图的门店
     */
    var isFilter: Boolean? = false,
)