package com.sisyphe.gaea.pojo.request.article

import kotlinx.serialization.Serializable

/**
 * 文章详情-收藏
 * @param articleId  文章ID
 * @param oprType 操作类型 1收藏 2取消收藏
 */
@Serializable
data class ArticleCollectionRequest(var articleId: String? = null, var oprType: Int = 0)