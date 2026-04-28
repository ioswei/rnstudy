package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.read.ArticleListInfo
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

/**
 * 用户主页-好文收藏
 */
@Serializable
data class CollectionArticleListResponse(var data: PageEntity<ArticleListInfo> = PageEntity()) : SuperResponse()