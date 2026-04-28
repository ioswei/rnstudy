package com.sisyphe.gaea.pojo.user.request

import kotlinx.serialization.Serializable

/**
 * 设置商品数量
 */
@Serializable
data class SetIntegralProductPageRequest(
    var number: Int = 0,
    var productCode: String = "",
    var ruleId: Long = 0,
)