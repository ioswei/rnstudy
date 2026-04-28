package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.CommentEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 添加评论
 */
@Serializable
data class AddCommentResponse(var data: CommentEntity? = null) : SuperResponse()
