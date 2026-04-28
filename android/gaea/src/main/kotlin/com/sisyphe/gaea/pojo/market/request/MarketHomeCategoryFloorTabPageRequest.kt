package com.sisyphe.gaea.pojo.market.request

import kotlinx.serialization.Serializable

/**
 * 商城-楼层tab分页查询
 */
@Serializable
data class MarketHomeCategoryFloorTabPageRequest(
    /**
     * 楼层Id
     */
    var id: String? = null,
    /**
     * 游标结束值
     */
    val cursorEnd: Int = 10,
    /**
     * 游标开始值
     */
    val cursorStart: Int = 1,

    /**
     * SELL,畅销；NEW_GOODS,新品；DISCOUNT,优惠,可用值:SELL,NEW_GOODS,DISCOUNT
     */
    val type: String = "",
)