package com.sisyphe.gaea

import android.app.Application
import com.gaea.FileStreamConvertFactory
import com.gaea.annotation.Client
import com.sisyphe.config.DomainMapping
import com.sisyphe.config.IDomainMapping
import com.sisyphe.config.MultipleDomainInterceptor
import com.sisyphe.config.SisypheConfig
import com.sisyphe.devtools.DevTools
import com.sisyphe.gaea.cache.CachePersistenceInterceptor
import com.sisyphe.gaea.interceptor.DelayInterceptor
import com.sisyphe.gaea.interceptor.HeaderInterceptor
import com.sisyphe.gaea.interceptor.HttpGetHeadInterceptor
import com.sisyphe.toolkit.jsonInit
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.io.File
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Client
class RetrofitClient(application: Application) : IDomainMapping {

    private val cacheDirectory by lazy {
        File("${application.cacheDir}/image/")
    }

    @Singleton
    private val okHttpClient by lazy {
        OkHttpClient.Builder()
            .eventListener(TrackEventListener())
            .addNetworkInterceptor(HttpLoggingInterceptor().apply {
                level = if (SisypheConfig.DEBUG) {
                    HttpLoggingInterceptor.Level.BODY
                } else {
                    HttpLoggingInterceptor.Level.NONE
                }
            })
            .addNetworkInterceptor(DelayInterceptor())
            .addNetworkInterceptor(HttpGetHeadInterceptor())
            .addNetworkInterceptor(HeaderInterceptor())
            .addInterceptor(CachePersistenceInterceptor(application.applicationContext))
            .addInterceptor(MultipleDomainInterceptor(this))
            .proxy(DevTools.proxy())
            .connectTimeout(60L, TimeUnit.SECONDS)
            .writeTimeout(60L, TimeUnit.SECONDS)
            .readTimeout(60L, TimeUnit.SECONDS)
            .build()
    }

    private val json = jsonInit()

    @Singleton
    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(SisypheConfig.API_URL)
            .addConverterFactory(FileStreamConvertFactory.create(cacheDirectory = cacheDirectory, json = json))
            .client(okHttpClient)
            .build()
    }

    override fun filterDomainMapper(domainMapping: DomainMapping): DomainMapping {
        return domainMapping
    }
}
