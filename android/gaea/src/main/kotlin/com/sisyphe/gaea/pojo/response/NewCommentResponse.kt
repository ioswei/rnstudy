package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.BookExtractCommentEntity
import com.sisyphe.gaea.entity.CommentEntity
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

/**
 *Created by chm
 *on 2020/12/30
 */
@Serializable
data class NewCommentResponse(var data: PageEntity<BaseCommentBean> = PageEntity()) : SuperResponse() {

    @Serializable
    data class BaseCommentBean(
        var action: Int = 0,
        var appComment: CommentEntity? = null,
        /**
         * 点赞我的
         */
        var commentThumbup: CommentEntity? = null,
        var content: String? = null,
        var createTime: String? = null,
        var linkType: String = "",
        var pageType: Int = 0,
        var status: Int = 0,
        var tag: Int = 0,
        var title: String? = null,
        var url: String? = null,
        var id: Int,
        /**
         * 如果类型为书评书摘，则取当前字段
         */
        var review: BookExtractCommentEntity? = null,
        /**
         * 是否显示书摘、书评
         */
        var show: Boolean = true,
        /**
         * 不显示书摘、书评原因
         */
        var errorMessage: String = "",
    )
}