package com.sisyphe.authorization.request

/**
 * 登录后绑定
 */
data class ThirdPartBindRequest(var thirdPartCode: String, var thirdPartState: String)