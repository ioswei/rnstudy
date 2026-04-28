package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 亲情卡-开卡赠送亲情卡
 */
@Serializable
data class FamilyCardGiftingRequest(

    /**
     * 阅读卡卡号
     */
    var certificateCode: String = "",
    /**
     * 每日消费限额,没有设置就不传!
     */
    var dailyLimitAmount: String? = null,
    /**
     * 被赠送人手机号
     */
    var phone: String = "",
    /**
     * 电话区号
     */
    var phoneAreaCode: String = "",
    /**
     *支付密码
     */
    var password: String = "",
)