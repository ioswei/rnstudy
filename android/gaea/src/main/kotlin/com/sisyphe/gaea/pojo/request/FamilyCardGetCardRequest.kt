package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 亲情卡-领取亲情卡
 */
@Serializable
data class FamilyCardGetCardRequest(

    /**
     * 邀请记录id
     */
    var inviteId: String = "",
    /**
     *支付密码
     */
    var password: String = "",
)