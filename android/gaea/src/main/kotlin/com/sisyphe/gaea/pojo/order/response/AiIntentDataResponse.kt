package com.sisyphe.gaea.pojo.order.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AiIntentDataResponse(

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

        var text: String = "",
    ) {
        @Serializable
        data class AiIntentText(
            var thought: String = "",
            var subject: String = "",
            var authors: ArrayList<String> = arrayListOf(),
            var books: ArrayList<String> = arrayListOf(),
            var functions: ArrayList<String> = arrayListOf(),
            var city: String = "",
            var province: String = ""
        )
    }


}

