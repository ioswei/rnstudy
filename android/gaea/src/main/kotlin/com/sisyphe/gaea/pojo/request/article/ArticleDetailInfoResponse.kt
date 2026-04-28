package com.sisyphe.gaea.pojo.request.article

import com.sisyphe.gaea.entity.read.ArticleDetailInfo
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 文章详情(原书单详情)
 */
@Serializable
data class ArticleDetailInfoResponse(var data: ArticleDetailInfo? = null) : SuperResponse()