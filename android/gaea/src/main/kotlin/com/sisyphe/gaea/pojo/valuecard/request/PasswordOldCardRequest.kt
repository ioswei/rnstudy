package com.sisyphe.gaea.pojo.valuecard.request

import kotlinx.serialization.Serializable

/**
 * 储值卡修改密码、忘记密码(老卡)、校验密码
 */
@Serializable
data class PasswordOldCardRequest(
    /**
     * 储值卡、礼品卡的卡号(凭证编码)
     */
    var certificateCode: String? = null,
    /**
     * 密码
     */
    var newPassword: String? = null,

    /**
     * 旧密码
     */
    var oldPassword: String? = null,

    /**
     * 密码修改类型 (OLD_PASSWORD_MODIFY=旧密码修改、SMS_MODIFY=短信修改),可用值:OLD_PASSWORD_MODIFY,SMS_MODIFY
     */
    var passwordModifyType: String? = null
)