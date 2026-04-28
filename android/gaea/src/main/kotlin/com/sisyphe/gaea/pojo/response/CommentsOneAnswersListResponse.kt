package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.CommentEntity
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import java.io.Serializable

/**
 * @description 单条评论所有回复
 * @author Kevin.He
 * @date 2020/9/19
 */
@kotlinx.serialization.Serializable
data class CommentsOneAnswersListResponse(
    var data: PageEntity<CommentEntity> = PageEntity(),
    var tag: String = ""
) : SuperResponse(), Serializable