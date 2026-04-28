package com.sisyphe.gaea

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class AiSysExceptionResponse(var data: String = "") : SuperResponse()