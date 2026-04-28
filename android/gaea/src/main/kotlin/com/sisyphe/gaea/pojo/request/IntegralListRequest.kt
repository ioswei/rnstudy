package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class IntegralListRequest(
    var pageNum: Int,
    var pageSize: Int,
    var integralDetailType: Int,
    var integralDetailStatus: Int? = 1,
    /**
     * 查询起始时间. 例：2022-01-01 00:00:00
     */
    var startTime: String? = null,
    /**
     * 查询结束时间. 例：2022-12-31 23:59:59
     */
    var endTime: String? = null,
)