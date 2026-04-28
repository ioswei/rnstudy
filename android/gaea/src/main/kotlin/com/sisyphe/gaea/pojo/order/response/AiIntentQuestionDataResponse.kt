package com.sisyphe.gaea.pojo.order.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AiIntentQuestionDataResponse(

    var output: AiIntentOutput,

    @SerialName("request_id")
    var requestId: String = ""

) {
    @Serializable
    data class AiIntentOutput(

        @SerialName("finish_reason")
        var finishReason: String = "",

        @SerialName("session_id")
        var sessionId: String = "",

        var text: String = ""
    )
}

@Serializable
data class SuggestionsData(
    var suggestions: List<String> = arrayListOf()
)