package com.sisyphe.gaea.pojo.order.request

import kotlinx.serialization.Serializable

/**
 * 取消订单
 */
@Serializable
data class OrderNewCancelRequest(
    /**
     * 订单编号
     */
    val orderCode: String? = null,
    /**
     * 取消原因
     */
    val reason: String? = null,
    /**
     * 是否将订单商品放入购物车. true：是|false：否
     */
    val restoreCart: Boolean = true
)