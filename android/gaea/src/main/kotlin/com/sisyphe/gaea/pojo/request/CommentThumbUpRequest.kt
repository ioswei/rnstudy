package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable


/**
 * 点赞评论
 */
@Serializable
data class CommentThumbUpRequest(
    var commentCode: String, // 评价ID
    var oprType: String, // 操作类型 1点赞 2取消点赞"
)