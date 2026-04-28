package com.sisyphe.gaea.pojo.user.request

import kotlinx.serialization.Serializable

/**
 * 购物袋-加减商品
 */
@Serializable
data class ExchangeIntegralProductPageRequest(
    var creditOperationTypeEnum: String = "",
    var varnumber: Int = 0,
    var productCode: String = "",
    var ruleId: Int = 0,
)