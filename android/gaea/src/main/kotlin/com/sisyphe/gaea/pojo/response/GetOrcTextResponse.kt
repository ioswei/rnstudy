package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class GetOrcTextResponse(var data: MutableList<DataBean> = mutableListOf()) : SuperResponse() {

    @Serializable
    data class DataBean(
        var words: String = ""
    )
}