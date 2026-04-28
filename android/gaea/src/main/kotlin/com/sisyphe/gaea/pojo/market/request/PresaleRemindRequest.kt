package com.sisyphe.gaea.pojo.market.request

import kotlinx.serialization.Serializable

@Serializable
data class PresaleRemindRequest(
    val spuCode: String,
)