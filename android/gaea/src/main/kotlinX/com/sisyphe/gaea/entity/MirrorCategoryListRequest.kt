package com.sisyphe.gaea.entity

import kotlinx.serialization.Serializable

@Serializable
data class MirrorCategoryListRequest(
    var stationCode: String? = null,
    var firstCategoryCode: String? = null,
    var zoneCode: String? = null,
)