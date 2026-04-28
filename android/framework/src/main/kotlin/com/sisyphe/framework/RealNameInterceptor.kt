package com.sisyphe.framework

import android.content.Context
import androidx.activity.viewModels
import com.alibaba.android.arouter.facade.Postcard
import com.alibaba.android.arouter.facade.annotation.Interceptor
import com.alibaba.android.arouter.facade.callback.InterceptorCallback
import com.alibaba.android.arouter.facade.template.IInterceptor
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.UserViewModel
import com.poseidon.Poseidon
import com.sisyphe.login.LoginRouter
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast

@Interceptor(priority = 100, name = "实名认证拦截器")
class RealNameInterceptor : IInterceptor {
    private var context: Context? = null

    override fun init(context: Context?) {
        this.context = context
    }

    override fun process(postcard: Postcard?, callback: InterceptorCallback?) {
        val path = postcard?.path
        val flag = postcard?.flags
        if (Router.ActivityScope.realNameMap.contains(path) && flag != 1) {
            ARouter.getInstance().build(Router.ActivityScope.realNameForRn).navigation()
        } else {
            callback?.onContinue(postcard)
        }
    }
}