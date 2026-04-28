package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class GoodsActivityListRequest(
    var skuCode: String,
    var quantity: Int,
    /**
     * 是否需要过滤券活动 1需要（默认） 2不需要
     */
    var filterCoupon: Int = 1,
)