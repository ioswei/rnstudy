package com.sisyphe.gaea.pojo.author.respons

import com.sisyphe.gaea.entity.read.ArticleListInfo
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

@Serializable
class AuthorArticleResponse(var data: PageEntity<ArticleListInfo>) : SuperResponse()