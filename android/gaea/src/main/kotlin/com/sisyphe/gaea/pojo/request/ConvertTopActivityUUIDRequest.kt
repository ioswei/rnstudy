package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class ConvertTopActivityUUIDRequest(
    var shareId: String? = "",
    var userUuid: String,
)