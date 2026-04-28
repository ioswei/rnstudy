package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class AddressShippingAllRequest(
    /**
     * 订单编号
     */
    var orderCode: String? = null,
)