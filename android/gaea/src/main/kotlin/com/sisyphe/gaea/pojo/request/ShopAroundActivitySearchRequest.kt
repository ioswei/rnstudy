package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class ShopAroundActivitySearchRequest(
    var pageNum: Int = 1,
    var pageSize: Int = 10,
    var stationCode: String = "",
    var activityCode: String = "",
    var orderDirection: String = "",
    var keyword: String = "",
    var orderField: String = ""
)