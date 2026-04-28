package com.sisyphe.framework

import android.app.Activity
import android.content.Context
import com.alibaba.android.arouter.facade.Postcard
import com.alibaba.android.arouter.facade.annotation.Interceptor
import com.alibaba.android.arouter.facade.callback.InterceptorCallback
import com.alibaba.android.arouter.facade.template.IInterceptor
import com.sisyphe.login.LoginRouter
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.poseidon.Poseidon

@Interceptor(priority = 1, name = "登录校验拦截器")
class LoginInterceptor : IInterceptor {

    private var context: Context? = null

    override fun init(context: Context?) {
        this.context = context
    }

    override fun process(postcard: Postcard?, callback: InterceptorCallback?) {
        postcard?.timeout = 1
        val path = postcard?.path
        if (Router.ActivityScope.loginMap.contains(path) || LoginRouter.loginMap.contains(path)) {
            if ("" == Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION, "")) {
                context?.let {
                    closeCurrentActivityStackTop(it)
                }
            } else {
                callback?.onContinue(postcard)
            }
        } else {
            callback?.onContinue(postcard)
        }
    }

    /**
     * 获取本地 Activity Stack 并获取栈顶 Activity 实例
     */
    @Throws(NoSuchFieldException::class, IllegalAccessException::class)
    private fun closeCurrentActivityStackTop(context: Context) {
        val clazz = context::class.java
        try {
            val activityStack = clazz.getDeclaredField("activityStack")
            activityStack.isAccessible = true
            try {
                val field = activityStack.get(context)
                if (field is ArrayList<*>?) {
                    if (true == field?.isNotEmpty()) {
                        val targetActivity = field.last()
                        if (targetActivity is Activity) {
                            LoginJumpUtils.oneKeyLogin(targetActivity)
                        }
                    }
                }
            } catch (ignore: IllegalAccessException) {

            }
        } catch (ignore: NoSuchFieldException) {

        }
    }
}
