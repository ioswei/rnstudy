package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class ShadingKeyResponse(val data: List<SearchShading> = arrayListOf()) : SuperResponse() {

    @Serializable
    data class SearchShading(
        val shadingKey: String = ""
    )
}