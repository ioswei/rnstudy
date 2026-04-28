package com.sisyphe.gaea.pojo.valuecard.request

import kotlinx.serialization.Serializable

/**
 * 校验密码
 */
@Serializable
data class PasswordCheckCardRequest(
    /**
     * 储值卡、礼品卡的卡号(凭证编码)
     */
    var certificateCode: String? = null,
    /**
     * 密码
     */
    var newPassword: String? = null
)