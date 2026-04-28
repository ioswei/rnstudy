package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class GiftCancelRequest(
    /**
     * 转赠ID
     */
    var donateId: String
)