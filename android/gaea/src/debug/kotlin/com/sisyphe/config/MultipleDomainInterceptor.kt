package com.sisyphe.config

import okhttp3.Interceptor
import okhttp3.Response

class MultipleDomainInterceptor(private val IDomainMapping: IDomainMapping) : Interceptor {

    private val domainMapping by lazy {
        DomainMapping()
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val httpUrl = request.url

        val domainPath = try {
            httpUrl.pathSegments.first()
        } catch (e: NoSuchElementException) {
            ""
        }
        val newDomainMapping = IDomainMapping.filterDomainMapper(domainMapping)
        val newDomain = newDomainMapping.getDomain(domainPath)
        val httpBuilder = httpUrl.newBuilder(httpUrl.toString())
        if (null != httpBuilder) {
            if (newDomain.isNotEmpty()) {
                httpBuilder.host(newDomain)
            } else {
                httpBuilder.host(SisypheConfig.API_URL)
            }
        } else {
            return chain.proceed(request)
        }

        val newRequest = request.newBuilder().url(httpBuilder.build())
            .build()
        return try {
            chain.proceed(newRequest)
        } catch (e: Exception) {
            e.printStackTrace()
            chain.proceed(request)
        }
    }

}