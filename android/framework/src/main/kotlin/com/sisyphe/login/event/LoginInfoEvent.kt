package com.sisyphe.login.event


/**
 * 编辑用信息（第一次登录主动弹出）
 *         -1//NORMAL
 *         const val OKY: Int = 0//一键登录
 *         const val SMS: Int = 1//短信验证码登录
 *         const val PWD: Int = 2//密码登录
 *         const val THIRD_WX: Int = 3//三方登录_微信
 * */
class LoginInfoEvent(val type: Int)