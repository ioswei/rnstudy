package com.sisyphe.gaea.pojo.market.request

import kotlinx.serialization.Serializable

@Serializable
data class SearchHomeFutureReadingRequest(
    /**
     * 年龄
     */
    var age: String? = null,
    /**
     * 升序降序,可用值:ASC,DESC
     */
    var orderDirection: String? = null,
    /**
     * 排序字段
     */
    var orderField: MutableList<String>? = null,
    /**
     * 当前页码 ,示例值(1)
     */
    var pageNum: Int? = 1,
    /**
     * 每页记录数 ,示例值(10)
     */
    var pageSize: Int? = 10,
    /**
     * 标签code
     */
    var tagCode: MutableList<String>? = null,
)