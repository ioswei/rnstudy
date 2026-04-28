package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.read.ArticleListInfo
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

/**
 * 用户主页-好文点赞
 */
@Serializable
data class FabulousArticleListResponse(var data: PageEntity<ArticleListInfo> = PageEntity()) : SuperResponse()