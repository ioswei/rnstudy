package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class ReviewThumbCollectResponse(var data: Int = 1) : SuperResponse()