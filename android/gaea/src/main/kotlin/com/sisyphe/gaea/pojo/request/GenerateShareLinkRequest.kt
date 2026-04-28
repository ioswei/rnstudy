package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class GenerateShareLinkRequest(
    /**
     * 优惠券Code
     */
    var couponInfoCode: String = ""
)