package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class ShopAroundLocationRequest(
    //维度
    var glatitude: String = "",
    //精度
    var glongitude: String = "",
)