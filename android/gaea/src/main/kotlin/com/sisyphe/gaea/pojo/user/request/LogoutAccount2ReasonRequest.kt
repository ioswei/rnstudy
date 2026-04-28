package com.sisyphe.gaea.pojo.user.request

import kotlinx.serialization.Serializable

/**
 * 申请注销账号（原因）
 */
@Serializable
data class LogoutAccount2ReasonRequest(
    /**
     * 验证码业务类型：手机登录：LOGIN；找回密码：RETRIEVE_PASSWORD；修改密码：CHANGE_PASSWORD；注销用户：WRITEOFF_USER；...,可用值:REGISTER,LOGIN,CHANGE_PHONE,RETRIEVE_PASSWORD,CHANGE_PASSWORD,CHANGE_USER_RIGHTS,USER_CARD_LOSS_REPORT,USER_CARD_REMOVE_LOSS_REPORT,EMPLOEE_CREATE,WRITEOFF_USER
     */
    var codeType: String,
    /**
     * 手机号
     */
    var phone: String,
    /**
     * 国际区号（不需要‘ + ’）
     */
    var phoneAreaCode: String,
    /**
     *注销原因
     */
    var reason: String,
    /**
     *验证码
     */
    var verificationCode: String,
    /**
     *操作终端
     */
    var xxfAppId: String
)