package com.sisyphe.gaea.pojo.order.request

import kotlinx.serialization.Serializable

/**
 * 取消开票
 */
@Serializable
data class InvoiceCancelRequest(
    /**
     * 订单编码
     */
    val orderCode: String? = "",
)