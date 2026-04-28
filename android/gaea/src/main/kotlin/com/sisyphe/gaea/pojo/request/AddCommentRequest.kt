package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 *
 */
@Serializable
data class AddCommentRequest(
    /**
     * 评价内容
     */
    var content: String? = null,

    /**
     * 父级评论id 顶级评论父级id为0
     */
    var parentCode: String? = null,

    /**
     * 关联ID
     */
    var refId: String? = null,

    /**
     * 关联类型 1文章2阅历
     */
    var refType: Int = 0,
)