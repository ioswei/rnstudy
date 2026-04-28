package com.sisyphe.gaea.pojo.read.request

import kotlinx.serialization.Serializable

@Serializable
data class VideoDetailRequest(
    var videoId: String? = null
)