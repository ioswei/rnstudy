package com.sisyphe.gaea.pojo.read.response

import com.sisyphe.gaea.entity.read.ArticleBooksCategoryInfo
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 文章分类
 */
@Serializable
data class CategoryByArticleResponse(var data: ArrayList<ArticleBooksCategoryInfo> = arrayListOf()) : SuperResponse()