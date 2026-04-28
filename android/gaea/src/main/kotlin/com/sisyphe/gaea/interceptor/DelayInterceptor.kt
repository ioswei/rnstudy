package com.sisyphe.gaea.interceptor

import com.poseidon.Poseidon
import com.sisyphe.toolkit.CommonConstant
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response


/**
 * 延迟拦截器
 */
class DelayInterceptor: Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request: Request = chain.request()


        try {
            // 延迟指定的秒数
            Thread.sleep(Poseidon.getLong(CommonConstant.SpKey.NETWORK_DELAY_TIME, 0L))
        } catch (e: InterruptedException) {
            // 处理中断异常
            Thread.currentThread().interrupt()
        }

        // 重新发起请求
        return chain.proceed(request)
    }

}