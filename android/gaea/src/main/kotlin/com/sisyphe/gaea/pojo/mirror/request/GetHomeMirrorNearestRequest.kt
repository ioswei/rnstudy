package com.sisyphe.gaea.pojo.mirror.request

import kotlinx.serialization.Serializable

@Serializable
data class GetHomeMirrorNearestRequest(
    var glatitude: Double? = null,
    var glongitude: Double? = null,
)