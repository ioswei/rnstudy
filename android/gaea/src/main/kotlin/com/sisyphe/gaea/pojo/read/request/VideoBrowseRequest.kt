package com.sisyphe.gaea.pojo.read.request

import kotlinx.serialization.Serializable

@Serializable
data class VideoBrowseRequest(
    var videoId: MutableList<String>
)