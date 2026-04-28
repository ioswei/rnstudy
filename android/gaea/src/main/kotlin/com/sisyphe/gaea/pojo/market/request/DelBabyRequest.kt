package com.sisyphe.gaea.pojo.market.request

import kotlinx.serialization.Serializable

@Serializable
data class DelBabyRequest(
    /**
     * 宝贝code
     */
    var babyCode: String = "",
)