package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class AbTestResponse(var data: MutableList<AbTestEntity> = mutableListOf()) : SuperResponse() {

    @Serializable
    data class AbTestEntity(
            var functionTypeEnum: String = "",
            var schemeTypeEnum: String = ""
    )
}