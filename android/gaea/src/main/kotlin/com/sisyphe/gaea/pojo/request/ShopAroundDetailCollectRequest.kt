package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class ShopAroundDetailCollectRequest(
    var stationCode: String = "",
    var spuCode: String = "",
)