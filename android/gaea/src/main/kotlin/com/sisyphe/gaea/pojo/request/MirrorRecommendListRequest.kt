package com.sisyphe.gaea.pojo.request

@kotlinx.serialization.Serializable
data class MirrorRecommendListRequest(
    var glatitude: Double,
    var glongitude: Double,
    var pageNum: Int = 0,
    var pageSize: Int = 0
)