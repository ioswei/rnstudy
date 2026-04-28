package com.sisyphe.gaea.pojo.order.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AiSummaryDataResponse(

    val output: AiSummaryOutput = AiSummaryOutput(),

    @SerialName("request_id")
    val requestId: String = ""

) {
    @Serializable
    data class AiSummaryOutput(

        @SerialName("finish_reason")
        val finishReason: String = "",

        @SerialName("session_id")
        val sessionId: String = "",

        val text: String = "",
    )
}

@Serializable
data class AiSummaryText(
    val summary: String = "",
    val title: String = "新建会话",
)