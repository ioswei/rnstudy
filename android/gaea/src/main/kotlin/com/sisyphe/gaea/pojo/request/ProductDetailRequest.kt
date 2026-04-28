package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class ProductDetailRequest(
    var spuCode: String?,
    var stationCode: String? = null,
    var displayChannel: String? = null,
)