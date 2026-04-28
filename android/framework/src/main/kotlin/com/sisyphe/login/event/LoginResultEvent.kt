package com.sisyphe.login.event

import com.sisyphe.authorization.response.UserInfoResponse

/**
 * 成功登录，发出登录结果事件通知
 * @param resultCode：是否登录成功,0:成功，1：取消，-1：失败
 * @param type:什么方式登录，请参见CommonConstant.LoginType
 * @param userInfo：是否获取用户信息，null：未获取用户信息，反正是已获取用户信息并存储
 * */
data class LoginResultEvent(val resultCode: Int, val type: Int, val userInfo: UserInfoResponse?)