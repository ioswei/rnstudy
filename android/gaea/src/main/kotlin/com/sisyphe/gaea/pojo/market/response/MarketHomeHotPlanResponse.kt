package com.sisyphe.gaea.pojo.market.response

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.market.entity.MarketHomeHotPlanEntity
import kotlinx.serialization.Serializable

/**
 * 商城首页热门策划请求响应
 */
@Serializable
data class MarketHomeHotPlanResponse(var data: MutableList<MarketHomeHotPlanEntity> = mutableListOf()) : SuperResponse()
