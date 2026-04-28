package com.sisyphe.gaea.pojo.market.response

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.market.entity.MarketHomeActConfigFloorEntity
import kotlinx.serialization.Serializable

/**
 * 商城首页-营销活动楼层请求响应
 */
@Serializable
data class MarketHomeActConfigFloorResponse(
    var data: MutableList<MarketHomeActConfigFloorEntity> = mutableListOf()
) : SuperResponse()

