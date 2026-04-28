package com.sisyphe.gaea.pojo.valuecard.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 通用返回参数data is boolean
 */
@Serializable
data class MoneyCardCardNormalResultResponse(var data: Boolean? = false) : SuperResponse()
