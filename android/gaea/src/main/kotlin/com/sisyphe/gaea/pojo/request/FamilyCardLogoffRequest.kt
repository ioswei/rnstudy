package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 亲情卡-注销
 */
@Serializable
data class FamilyCardLogoffRequest(

    /**
     * 亲情卡凭证编码
     */
    var certificateCode: String = "",
    /**
     *手机号码
     */
    var phone: String = "",
    /**
     *手机号码区号
     */
    var phoneAreaCode: String = "",
    /**
     *验证码
     */
    var verificationCode: String = "",
)