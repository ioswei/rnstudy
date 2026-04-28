package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class ShopAroundDetailQuery(
    var stationCode: String = "",
    var spuCode: String = "",
)