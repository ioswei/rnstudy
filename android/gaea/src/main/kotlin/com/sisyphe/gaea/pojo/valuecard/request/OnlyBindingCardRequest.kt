package com.sisyphe.gaea.pojo.valuecard.request

import kotlinx.serialization.Serializable

/**
 * 储值卡绑定
 */
@Serializable
data class OnlyBindingCardRequest(
    /**
     * 储值卡、礼品卡的卡号
     */
    var certificateCode: String? = null,
    /**
     * 密码
     */
    var password: String? = null
)