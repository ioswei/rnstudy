package com.sisyphe.gaea.pojo.read.response

import com.sisyphe.gaea.entity.read.ArticleColumnCategoryInfo
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 文章-专栏分类
 */
@Serializable
data class ArticleColumnCategoryResponse(var `data`: MutableList<ArticleColumnCategoryInfo> = mutableListOf()) : SuperResponse()