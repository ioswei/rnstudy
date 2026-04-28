package com.sisyphe.login

object LoginRouter {

    /**
     * 需要登录校验路由
     */
    val loginMap = arrayListOf<String>()

    /**
     * 登录页面
     */
    const val agreement = "/login/agreement"

    /**
     * 绑定手机
     */
    const val bindPhone = "/login/bindPhone"

    /**
     * 忘记密码
     */
    const val forgetPassword = "/login/forgetPassword"

    /**
     * 设置新密码
     */
    const val setupPassword = "/login/setupPassword"

    /**
     * 登录
     */
    const val login = "/login/login"

    /**
     * 验证码验证
     */
    const val smsCode = "/login/smsCode"

}