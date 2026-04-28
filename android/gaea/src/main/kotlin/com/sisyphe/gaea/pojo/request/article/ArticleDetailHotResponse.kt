package com.sisyphe.gaea.pojo.request.article

import com.sisyphe.gaea.entity.read.ArticleDetailHotInfo
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 文章详情收藏、评论和点赞
 */
@Serializable
data class ArticleDetailHotResponse(var `data`: ArticleDetailHotInfo? = null) : SuperResponse()