package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class ShopAroundHomeRequest(
    var glatitude: String = "",
    var glongitude: String = "",
    var stationCode: String = ""
)