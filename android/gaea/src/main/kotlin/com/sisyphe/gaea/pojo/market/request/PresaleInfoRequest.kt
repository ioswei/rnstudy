package com.sisyphe.gaea.pojo.market.request

import kotlinx.serialization.Serializable

@Serializable
data class PresaleInfoRequest(
    /**
     * skuCode
     */
    var skuCode: String? = null,
)