package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.CommentEntity
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

/**
 * 全部评论
 */
@Serializable
data class AllCommentsListResponse(var data: PageEntity<CommentEntity>? = null) : SuperResponse()