package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class AnimDetailRequest (
    var pageNum: Int = 0,
)