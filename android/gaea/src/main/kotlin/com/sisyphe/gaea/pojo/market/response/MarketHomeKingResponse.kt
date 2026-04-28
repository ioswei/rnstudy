package com.sisyphe.gaea.pojo.market.response

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.market.entity.MarketHomeKingEntity
import kotlinx.serialization.Serializable

/**
 * 商城首页金刚区请求响应
 */
@Serializable
data class MarketHomeKingResponse(var data: MarketHomeKingEntity) : SuperResponse()
