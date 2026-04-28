package com.sisyphe.gaea.pojo.request

import java.io.Serializable

/**
 * 删除评论
 */
@kotlinx.serialization.Serializable
data class CommentDeleteRequest(
    var commentCode: String, // 评价ID
) : Serializable