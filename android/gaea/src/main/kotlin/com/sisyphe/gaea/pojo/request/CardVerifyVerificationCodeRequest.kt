package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable


/**
 * 储值卡验证短信
 */
@Serializable
data class CardVerifyVerificationCodeRequest(
    var businessType: String = "",
    var phone: String = "",
    var phoneAreaCode: String = "",
    var verificationCode: String = "",
)