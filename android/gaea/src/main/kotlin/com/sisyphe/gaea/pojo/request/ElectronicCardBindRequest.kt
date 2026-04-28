package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 电子卡绑定
 */
@Serializable
data class ElectronicCardBindRequest(
    /**
     * 密码
     */
    var newPassword: String? = null,

    /**
     * 凭证编码
     */
    var certificateCode: String? = null,

    /**
     * 兑换码
     */
    var exchangeCode: String? = null,

    )