package com.sisyphe.gaea.pojo.market.response

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.market.entity.MarketHomeMarketingFloorEntity
import kotlinx.serialization.Serializable

/**
 * 商城首页营销楼层请求响应
 */
@Serializable
data class MarketHomeMarketingFloorResponse(var data: MutableList<MarketHomeMarketingFloorEntity>) : SuperResponse()
