package com.sisyphe.gaea.pojo.market

import kotlinx.serialization.Serializable

@Serializable
data class FootprintRequest(
    var createTime: String? = null,
    var pageNum: Int = 1,
    var pageSize: Int = 9,
)