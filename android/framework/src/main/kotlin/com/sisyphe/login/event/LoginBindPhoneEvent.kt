package com.sisyphe.login.event

/**
 * 微信绑定手机号成功
 * @param type:什么方式登录，请参见CommonConstant.LoginType
 * */
data class LoginBindPhoneEvent(val phoneNum: String, val areaCode: String, val type: Int)