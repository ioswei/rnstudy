package com.sisyphe.gaea.pojo.user.request

import kotlinx.serialization.Serializable

/**
 * 加入购物袋
 */
@Serializable
data class UserAddIntegralProductRequest(var productCode: String = "", var productName: String = "", var productType: String = "", var ruleId: Long = 0L)