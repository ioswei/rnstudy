package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 订单挽留文案
 */
@Serializable
data class OrderRetainInfoRequest(
    /**
     * 订单号
     */
    var orderCode: String = "",
    /**
     * 挽留文案类型,可用值:CANCEL_ORDER,EXIT_CHECKSTAND
     */
    var type: String = ""
)