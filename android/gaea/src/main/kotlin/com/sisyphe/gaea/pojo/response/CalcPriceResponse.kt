package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 规格选择器计算金额
 */
@Serializable
data class CalcPriceResponse(var data: CalcPriceResponseEntity = CalcPriceResponseEntity()) : SuperResponse() {
    @Serializable
    data class CalcPriceResponseEntity(
        var amount: String = "",
    )
}