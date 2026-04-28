package com.sisyphe.gaea.pojo.market.response

import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import com.sisyphe.gaea.pojo.market.entity.FloorProductInfo
import kotlinx.serialization.Serializable

/**
 * 商城-楼层tab分页查询
 */
@Serializable
data class MarketHomeCategoryFloorTabPageResponse(
    var data: PageEntity<FloorProductInfo>? = null
) : SuperResponse()

