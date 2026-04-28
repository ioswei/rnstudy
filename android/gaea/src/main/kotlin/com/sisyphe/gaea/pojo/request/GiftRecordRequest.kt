package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class GiftRecordRequest(
    /**
     * 常用功能信息集合
     */
    var pageNum: Int = 1,
    var pageSize: Int = 20,
)