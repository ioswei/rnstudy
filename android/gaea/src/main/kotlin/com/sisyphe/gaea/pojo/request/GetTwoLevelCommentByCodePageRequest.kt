package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 分页查询一级评论下的(二级评论)
 */
@Serializable
data class GetTwoLevelCommentByCodePageRequest(
    /**
     * 页码
     */
    var pageNum: Int = 0,

    /**
     * 分页大小
     */
    var pageSize: Int = 0,

    /**
     * 父级评论code（一级评论Code）
     */
    var parentCommentCode: String? = null,
)