package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 提交订单
 */
@Serializable
data class CommitOrderExchangeRequest(
    /**
     * 优惠券活动编码
     */
    var couponActivityInfoCode: String? = null,
    /**
     * 优惠券实例编码
     */
    var couponActivityInstanceCode: String? = null,
    /**
     * SKU数量
     */
    var quantity: Int? = null,
    /**
     * SKU编码
     */
    var skuCode: String? = null,

    ) : ConfirmOrderMoneyRequest()