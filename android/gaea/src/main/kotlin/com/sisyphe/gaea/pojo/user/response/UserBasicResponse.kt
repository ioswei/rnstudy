package com.sisyphe.gaea.pojo.user.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class UserBasicResponse(val data: UserBasicEntity = UserBasicEntity()) : SuperResponse() {

    @Serializable
    data class UserBasicEntity(
        /**
         * 积分数
         */
        val integral: Double = 0.0,
        /**
         * 优惠券张数
         */
        val coupon: Int = 0,
        /**
         * 卡包余额
         */
        val balance: Double = 0.0,
        /**
         * 待付款订单数
         */
        val orderWaitPay: Int = 0,
        /**
         * 待发货订单数
         */
        val orderWaitDeliver: Int = 0,
        /**
         * 待收货订单数
         */
        val orderWaitReceiving: Int = 0,
        /**
         * 售后订单数
         */
        val afterSaleCount: Int = 0,
        /**
         * 消息数量
         */
        val msgCount: Int = 0,
    )
}