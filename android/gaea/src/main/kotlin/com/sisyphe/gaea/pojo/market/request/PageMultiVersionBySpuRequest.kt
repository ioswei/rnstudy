package com.sisyphe.gaea.pojo.market.request

import kotlinx.serialization.Serializable

@Serializable
data class PageMultiVersionBySpuRequest(
    /**
     * spuCode
     */
    var spuCode: String? = null,
    /**
     * 当前页码 ,示例值(1)
     */
    var pageNum: Int? = 1,
    /**
     * 每页记录数 ,示例值(10)
     */
    var pageSize: Int? = 10,
)