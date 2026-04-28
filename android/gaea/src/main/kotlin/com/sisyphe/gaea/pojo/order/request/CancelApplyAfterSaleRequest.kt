package com.sisyphe.gaea.pojo.order.request

import kotlinx.serialization.Serializable

@Serializable
data class CancelApplyAfterSaleRequest(var afterSaleOrderCode: String, var cancelReason: String, var cancelType: String = "MEMBER")