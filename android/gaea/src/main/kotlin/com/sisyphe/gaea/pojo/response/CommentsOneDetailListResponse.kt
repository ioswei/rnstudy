package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.CommentEntity
import com.gaea.ext.exec.entity.SuperResponse
import java.io.Serializable

/**
 * @description 单条评论详情
 * @author Kevin.He
 * @date 2020/9/19
 */
@kotlinx.serialization.Serializable
data class CommentsOneDetailListResponse(
    var data: CommentEntity? = null,
) : SuperResponse(), Serializable