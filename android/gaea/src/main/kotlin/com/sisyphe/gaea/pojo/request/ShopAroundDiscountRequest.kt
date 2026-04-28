package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class ShopAroundDiscountRequest(
    var pageNum: Int = 1,
    var pageSize: Int = 10,
    var stationCode: String = "",
    var marketingCategory: String? = null,
)