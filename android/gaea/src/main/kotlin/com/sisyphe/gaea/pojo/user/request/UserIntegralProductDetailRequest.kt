package com.sisyphe.gaea.pojo.user.request

import kotlinx.serialization.Serializable

@Serializable
data class UserIntegralProductDetailRequest(var productCode: String, var productName: String, var productType: String, var ruleId: String)