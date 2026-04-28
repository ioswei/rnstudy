package com.sisyphe.gaea.pojo.order.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class UploadFileResponse(var data: UploadFileEntity? = null) : SuperResponse() {

    @Serializable
    data class UploadFileEntity(var fileName: String, var url: String)
}