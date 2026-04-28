package com.sisyphe.gaea.pojo.valuecard.request

import kotlinx.serialization.Serializable

/**
 * 激活码校验
 */
@Serializable
data class CheckCodeActionCardRequest(
    /**
     * 激活码
     */
    var activationCode: String? = null,
    /**
     * 储值卡、礼品卡的卡号(凭证编码)
     */
    var certificateCode: String? = null,
)