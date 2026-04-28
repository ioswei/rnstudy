package com.sisyphe.gaea.pojo.market.request

import kotlinx.serialization.Serializable

/**
 * 商城-楼层的tab显示
 */
@Serializable
data class MarketHomeCategoryFloorTabShowRequest(
    /**
     * 楼层Id
     */
    var id: String? = null,
)