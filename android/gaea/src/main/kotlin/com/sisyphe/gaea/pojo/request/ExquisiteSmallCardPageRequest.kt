package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class ExquisiteSmallCardPageRequest(
    /**
     * 分类编码完整路径
     */
    var categoryFullCode: String? = null,
    var pageNum: Int = 1,
    var pageSize: Int = 10
)