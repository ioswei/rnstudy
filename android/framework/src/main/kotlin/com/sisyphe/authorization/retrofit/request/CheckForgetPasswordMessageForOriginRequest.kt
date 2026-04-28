package com.sisyphe.authorization.retrofit.request

import kotlinx.serialization.Serializable

/**
 * 忘记密码短信验证
 */
@Serializable
data class CheckForgetPasswordMessageForOriginRequest(
    var phone: String = "",
    var phoneAreaCode: String = "",
    var verificationCode: String = "",
    /**
     * 手机登
     * 录: LOGIN;找回密码:
     * RETRIEVE PASSWORD;修
     * 改密码:
     * CHANGE PASSWORD; 注
     * 销用户:
     * codeType
     * WRITEOFF_USER; ...,可用
     * 值:CHANGE PASSWORD,C
     * HANGE PHONE.CHANGE
     * USER RIGHTS,EMPLOEE C
     * REATE，LOGIN，REGISTER，R
     * ETRIEVE PASSWORDUSER
     * CARD LOSS REPORTUSE
     * R CARD REMOVE LOSS R
     * EPORT.WRITEOFF USER
     */
    var codeType: String = "",
) : AuthorizationBaseRequest()

