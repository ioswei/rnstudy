package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 *
 */
@Serializable
data class OneCommentAnswersListRequest(
    /**
     * 页码
     */
    var beginNum: Int = 0,

    /**
     * 分页大小
     */
    var pageSize: Int = 0,

    /**
     * 一级评论ID
     */
    var parentCommentCode: String? = null,

    /**
     * 二级评论ID
     */
    var commentCode: String? = null,
)