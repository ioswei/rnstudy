package com.sisyphe.gaea.pojo.market.request

import kotlinx.serialization.Serializable

@Serializable
data class ListTopicBySpuRequest(
    /**
     * spuCode
     */
    var spuCode: String? = null,
)