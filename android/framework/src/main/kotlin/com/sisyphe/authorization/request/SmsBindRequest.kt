package com.sisyphe.authorization.request

/**
 * 短信验证码绑定
 */
data class SmsBindRequest(var phone: String, var phoneAreaCode: String, var smsCode: String, var thirdPartCode: String)