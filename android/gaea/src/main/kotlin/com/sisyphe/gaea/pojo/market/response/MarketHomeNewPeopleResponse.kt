package com.sisyphe.gaea.pojo.market.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 商城首页新人专区请求响应
 */
@Serializable
data class MarketHomeNewPeopleResponse(var data: Link) : SuperResponse()

@Serializable
data class Link(var imgUrl:String)
