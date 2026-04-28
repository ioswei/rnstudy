package com.sisyphe.gaea.pojo.market.response

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.market.entity.MarketHomeCategoryFloorEntity
import kotlinx.serialization.Serializable

/**
 * 商城-分类楼层详情
 */
@Serializable
data class MarketHomeCategoryFloorInfoResponse(
    var data: MarketHomeCategoryFloorEntity? = null
) : SuperResponse()

