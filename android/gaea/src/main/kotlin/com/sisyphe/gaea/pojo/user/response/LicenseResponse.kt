package com.sisyphe.gaea.pojo.user.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class LicenseResponse(var data: MutableList<DataEntity> = mutableListOf()) : SuperResponse() {

    @Serializable
    data class DataEntity(var url: String)
}