package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.CommentObjEntity
import com.gaea.ext.exec.entity.SuperResponse
import java.io.Serializable

/**
 * 评论主体
 */
@kotlinx.serialization.Serializable
data class CommentMainInfoResponse(
    var data: CommentObjEntity? = null,

    @Transient
    var tag: String = ""
) : SuperResponse(), Serializable