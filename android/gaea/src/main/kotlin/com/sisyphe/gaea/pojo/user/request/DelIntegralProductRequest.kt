package com.sisyphe.gaea.pojo.user.request

import kotlinx.serialization.Serializable

/**
 * 删除指定商品
 */
@Serializable
data class DelIntegralProductRequest(
    var productCode: String = "",
    var productType: String = "",
    var ruleId: Long = 0L,
)
