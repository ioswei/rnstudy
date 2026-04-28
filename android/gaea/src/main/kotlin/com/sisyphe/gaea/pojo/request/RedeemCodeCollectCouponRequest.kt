package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class RedeemCodeCollectCouponRequest(
    /**
     * 兑换码
     */
    var redeemCode: String = ""
)