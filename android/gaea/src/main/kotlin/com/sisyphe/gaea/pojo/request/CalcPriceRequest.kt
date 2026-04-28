package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 规格选择器金额请求
 */
@Serializable
data class CalcPriceRequest(
    var activityCode: String?,
    var quantity: Int,
    var skuCode: String = "",
    var goodsTypeEnum: String,
    var activityType: String?

)