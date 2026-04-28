package com.sisyphe.gaea.pojo.response


import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class AiDefaultQuestionResponse(var data: DefaultQuestion = DefaultQuestion()) : SuperResponse() {

    @Serializable
    data class DefaultQuestion(
        var welcomeGreeting: String = "",
        var defaultQuestion: ArrayList<DefaultQuestionItem> = ArrayList(),
    ) {

        @Serializable
        data class DefaultQuestionItem(
            var icon: String = "",
            var text: String = "",
        )
    }
}