package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.read.ArticleRecommendCardInfo
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

@Serializable
data class MonthBrandListResponse(var data: PageEntity<ArticleRecommendCardInfo> = PageEntity()) : SuperResponse()