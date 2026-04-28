

package com.sisyphe.authorization.ai

import javax.inject.Inject
import okhttp3.Interceptor
import okhttp3.Response

class GPTInterceptor @Inject constructor(private var isNeedSteam:Boolean) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val originalUrl = originalRequest.url
        val url = originalUrl.newBuilder().build()
        val requestBuilder = originalRequest.newBuilder().url(url).apply {
            if(isNeedSteam){
                addHeader("X-DashScope-SSE", "enable")
            }
            addHeader("PROJECT_IDENTIFICATION", "APP")
        }
        val request = requestBuilder.build()
        return chain.proceed(request)
    }
}
