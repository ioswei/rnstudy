package com.sisyphe.gaea.pojo.valuecard.request

import kotlinx.serialization.Serializable

/**
 * 储值卡绑定
 */
@Serializable
data class BindingActionCardRequest(
    /**
     * 激活码
     */
    var activationCode: String? = null,
    /**
     * 储值卡、礼品卡的卡号(凭证编码)
     */
    var certificateCode: String? = null,
    /**
     * 密码
     */
    var newPassword: String? = null
)