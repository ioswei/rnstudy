package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class AiIntentRequest(
    val input: Input,
    val type: String = "intent"
) {
    @Serializable
    data class Input(
        val prompt: String,
        val session_id: String = "",
    )
}