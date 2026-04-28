package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class LuckyDrawOneRecordRequest(
    /**
     *中奖记录ID
     */
    var id: String
)