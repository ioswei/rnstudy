package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.BookExtractCommentEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class ReviewInfoResponse(var data: BookExtractCommentEntity? = null) : SuperResponse()