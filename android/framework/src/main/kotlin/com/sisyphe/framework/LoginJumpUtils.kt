package com.sisyphe.framework

import android.content.Context
import com.alibaba.android.arouter.launcher.ARouter
import com.geetest.onelogin.OneLoginHelper
import com.sisyphe.authorization.Authorization
import com.sisyphe.login.LoginRouter
import com.sisyphe.login.event.LoginBindPhoneEvent
import com.sisyphe.login.event.LoginResultEvent
import com.sisyphe.toolkit.CommonConstant
import com.poseidon.Poseidon
import com.sisyphe.ui.OneKeyLoginUtils
import org.greenrobot.eventbus.EventBus

object LoginJumpUtils {

    fun oneKeyLogin(context: Context) {
        OneKeyLoginUtils.isPreGetTokenResult { isPreGetTokenResult ->
            if (!isPreGetTokenResult) {
                OneKeyLoginUtils.init(context.applicationContext)
                //一键登录失败，跳转其他登录方式
                ARouter.getInstance().build(LoginRouter.login).navigation()
            } else {
                OneKeyLoginUtils.requestToken(
                    context = context,
                    block = {
                        // 三方登录、一键登录成功回调
                        if (it) {
                            val phoneNum = Authorization.userInfo.phone
                            val phoneAreaCode = Authorization.userInfo.phoneAreaCode.alias
                            phoneNum?.let {
                                EventBus.getDefault().post(LoginBindPhoneEvent(phoneNum, phoneAreaCode, CommonConstant.LoginType.OKY))
                            }
                        } else {
                            ARouter.getInstance().build(LoginRouter.login).navigation()
                        }
                        EventBus.getDefault().post(LoginResultEvent(0, CommonConstant.LoginType.OKY, null))
                        true
                    },
                    cancelBlock = {
                        //取消登录回调
                        EventBus.getDefault().post(LoginResultEvent(1, CommonConstant.LoginType.OKY, null))
                        true
                    },
                    switchBlock = {
                        // 跳转登录页面(非一键登录)
                        OneLoginHelper.with().dismissAuthActivity()
                        ARouter.getInstance().build(LoginRouter.login).navigation()
                        false
                    },
                    thirdPartBlock = {
                        // 跳转绑定手机号页面
                        ARouter.getInstance().build(LoginRouter.bindPhone)
                            .withString(CommonConstant.BundleKey.CODE, it)
                            .navigation()
                        true
                    }
                )
            }
        }
    }

    /**
     * 判断是否登录
     * @param context
     * @param isJump 是否跳转至登录页
     * @see [isLoginJump]
     */
    fun isLoginJump(context: Context, isJump: Boolean): Boolean {
        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
        if (isJump && token.isEmpty()) {
            oneKeyLogin(context)
        }
        return token.isNotEmpty()
    }

    /**
     * 登录则回调，否则跳转登录页
     */
    inline fun isLoginJump(context: Context, crossinline block: () -> Unit) {
        if (Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION, "").isNotEmpty()) {
            block()
        } else {
            oneKeyLogin(context)
        }
    }


}