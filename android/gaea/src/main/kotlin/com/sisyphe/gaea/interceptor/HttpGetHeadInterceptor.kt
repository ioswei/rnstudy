package com.sisyphe.gaea.interceptor

import com.sisyphe.toolkit.CommonConstant
import com.poseidon.Poseidon
import okhttp3.Interceptor
import okhttp3.Response

/**
 * 刷新Token
 */
class HttpGetHeadInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val response = chain.proceed(chain.request())
        if (response.headers(CommonConstant.Args.TOKEN).isNotEmpty()) {
            for (header in response.headers(CommonConstant.Args.TOKEN)) {
                Poseidon.putString(CommonConstant.SpKey.AUTHORIZATION, header)
            }
        }
        return response
    }
}