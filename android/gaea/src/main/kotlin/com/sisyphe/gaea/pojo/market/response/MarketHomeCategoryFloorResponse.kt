package com.sisyphe.gaea.pojo.market.response

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.market.entity.MarketHomeCategoryFloorEntity
import kotlinx.serialization.Serializable

/**
 * 商城首页分类楼层请求响应
 */
@Serializable
data class MarketHomeCategoryFloorResponse(
    var data: MutableList<MarketHomeCategoryFloorEntity> = mutableListOf()
) : SuperResponse()

