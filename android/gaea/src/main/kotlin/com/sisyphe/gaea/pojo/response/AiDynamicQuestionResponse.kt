package com.sisyphe.gaea.pojo.response


import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class AiDynamicQuestionResponse(var data: List<List<DefaultQuestionItem>>) :
    SuperResponse() {

    @Serializable
    data class DefaultQuestionItem(
        var group: String = "",
        var problemType: String = "",
        var problem: String = "",
    )
}