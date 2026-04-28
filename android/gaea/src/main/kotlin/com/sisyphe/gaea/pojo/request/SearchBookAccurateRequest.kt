package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class SearchBookAccurateRequest(
    var keywords: String? = null,
    var pageNum: Int = 1,
    var pageSize: Int = 10,
    /**
     * 商品类型 1图书 3文创",
     */
    var spuType: Int? = null,
    /**
     * 站点编码
     */
    var stationCode: String? = null,
)