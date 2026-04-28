package com.sisyphe.gaea.pojo.request.article

import kotlinx.serialization.Serializable

/**
 * 文章详情-点赞
 * @param articleId  文章ID
 * @param oprType 操作类型 1点赞 2取消点赞
 */
@Serializable
data class ArticleThumbsRequest(var articleId: String? = null, var oprType: Int = 0)