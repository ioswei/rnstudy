package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class CultureCollectStatusResponse(var data: Boolean = false) : SuperResponse()