package com.sisyphe.gaea.pojo.market.request

import kotlinx.serialization.Serializable

/**
 * 商城-分类楼层详情
 */
@Serializable
data class MarketHomeCategoryFloorInfoRequest(
    /**
     * 楼层Id
     */
    var id: String? = null,
)