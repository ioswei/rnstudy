package com.sisyphe.gaea.pojo.mirror.request

import kotlinx.serialization.Serializable

@Serializable
data class MirrorHastuneAdRequest(
    //站点编号
    var stationCode: String,
)