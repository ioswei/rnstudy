package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class GetVideoContentPushUserByIdRequest(
    /**
     * 视频id
     */
    var videoId: String? = "",
)