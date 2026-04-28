package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class VideoCollectionListRequest(
    /**
     * 是否只查询已发布
     */
    var onlyRelease: Boolean = false,
    /**
     * 客人态-目标用户ID
     */
    var userCode: String? = null,
    var pageNum: String? = null,
    var pageSize: String? = null,
)