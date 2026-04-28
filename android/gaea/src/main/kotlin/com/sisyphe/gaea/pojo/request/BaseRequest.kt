package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 *Created by chm
 *on 2020/12/30
 */
@Serializable
data class BaseRequest(
    var pageNum: Int = 0,
    var pageSize: Int = 0
)