package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.read.ArticleListInfo
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class RecommendThemesResponse(var `data`: MutableList<ArticleListInfo>? = mutableListOf()) : SuperResponse()