package com.sisyphe.gaea.pojo.user.request

import kotlinx.serialization.Serializable

/**
 * App查看完整储值卡，验证短信
 */
@Serializable
data class VerificationCodeRequest(
    var phone: String = "",
    var phoneAreaCode: String = "",
    var verificationCode: String = "",
)