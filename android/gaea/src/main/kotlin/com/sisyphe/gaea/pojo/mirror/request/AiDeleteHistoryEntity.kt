package com.sisyphe.gaea.pojo.mirror.request

import kotlinx.serialization.Serializable

@Serializable
data class AiDeleteHistoryEntity(
    var conversationId: String = "",
)

