package com.sisyphe.gaea.pojo.user.request

import kotlinx.serialization.Serializable


/**
 * App查看完整储值卡卡号发送短信
 */
@Serializable
data class CardNumberSendSMSRequest(
    var phone: String = "",
    var phoneAreaCode: String = "",
)