package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class SearchCorrectResponse(var data: DataBean? = null) : SuperResponse() {

    @Serializable
    data class DataBean(var keywords: String? = null)
}