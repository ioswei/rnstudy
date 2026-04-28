package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class ShopAroundRequest(
    var orderDirection: String = "ASC",
    var orderField: String = "LATEST",
    var pageNum: Int = 1,
    var pageSize: Int = 10,
    var stationCode: String = "",
    var mainPromotedType: String = "",
    var categoryCode: String? = null,
    var exclusiveType: String? = null,
)