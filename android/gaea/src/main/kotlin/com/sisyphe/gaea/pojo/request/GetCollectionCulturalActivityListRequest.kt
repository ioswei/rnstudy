package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 提交订单
 */
@Serializable
data class GetCollectionCulturalActivityListRequest(
    var userCode: String? = null,
    var pageNum: String? = null,
    var pageSize: String? = null,
    /**
     * 是否只查询已发布
     */
    var onlyRelease: Boolean? = false,
)