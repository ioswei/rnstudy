package com.sisyphe.login.util

import com.sisyphe.authorization.Authorization
import com.sisyphe.authorization.Authorization.userInfo
import com.sisyphe.login.event.LoginExceptionInterceptorEvent
import com.sisyphe.toolkit.CommonConstant
import com.poseidon.Poseidon
import org.greenrobot.eventbus.EventBus

object LoginInvalidInterceptor {

    /**
     * 记录登录拦截信息
     * */
    private fun recordLoginInterceptorCode(interceptorCode: String, userCode: String) {
        Poseidon.putString(CommonConstant.SpKey.LOGIN_INTERCETOR_CODE, interceptorCode)
        //401、403时保存
        Poseidon.putString(CommonConstant.SpKey.USER_CODE, userCode)
        Poseidon.putString(CommonConstant.SpKey.AUTHORIZATION, "")
        Authorization.exitForce()
    }

    /**
     * 是否处理拦截登录（返回首页）
     * */
    fun isDealLoginInterceptor(): Boolean {
        val intercetorCode = Poseidon.getString(CommonConstant.SpKey.LOGIN_INTERCETOR_CODE)
        if ("401" == intercetorCode || "403" == intercetorCode) {
            return true
        }
        return false
    }

    /**
     * 清除登录拦截信息
     * */
    fun clearLoginInterceptorCode() {
        Poseidon.putString(CommonConstant.SpKey.LOGIN_INTERCETOR_CODE, "")
    }

    /**
     * 登录失效拦截处理
     * */
    fun invalidLoginInterceptorDeal(errorCode: String) {
        userInfo.userCode?.let { recordLoginInterceptorCode(errorCode, it) }
        EventBus.getDefault().post(LoginExceptionInterceptorEvent())
    }
}