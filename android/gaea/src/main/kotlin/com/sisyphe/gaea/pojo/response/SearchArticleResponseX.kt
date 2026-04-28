package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.read.ArticleListInfo
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

/**
 * AccessTokenResponse
 *
 * @author : Snow
 * @date : 2019-11-18 14:53
 */
@Serializable
data class SearchArticleResponseX(var data: PageEntity<ArticleListInfo> = PageEntity()) : SuperResponse()