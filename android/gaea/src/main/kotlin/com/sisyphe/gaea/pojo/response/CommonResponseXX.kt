package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 公共
 */
@Serializable
data class CommonResponseXX(var data: String = "") : SuperResponse()