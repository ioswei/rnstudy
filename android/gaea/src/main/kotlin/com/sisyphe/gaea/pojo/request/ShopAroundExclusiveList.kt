package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class ShopAroundExclusiveList(
    /**
     * 	独家筛选类型,可用值:EXCLUSIVE_CHANNEL,TWINSTONE
     */
    var exclusiveType: String ? = null,
    var stationCode: String = "",
    /**
     * 	主推筛选类型,可用值:NEW,SELL_WELL
     */
    var mainPromotedType: String? = null,
)