package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class AiRequest(
    val input: Input,
    val stream: Boolean = true,
    val parameters: Parameters = Parameters(),
    var type: String = "chat"
) {
    @Serializable
    data class Input(
        val prompt: String,
        val session_id: String? = null
    )

    @Serializable
    data class Parameters(
        var incremental_output: Boolean = true
    )
}