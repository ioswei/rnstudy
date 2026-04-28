package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 查询交易记录
 */
@Serializable
data class QueryTradeRecordRequest(
    val certificateCode: String = "",
    var isQueryAll:Boolean = true,
    val pageNum: Int = 0,
    val pageSize: Int = 0,
)
