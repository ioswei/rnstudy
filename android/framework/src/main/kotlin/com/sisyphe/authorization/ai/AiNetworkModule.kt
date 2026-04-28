package com.sisyphe.authorization.ai

import android.app.Application
import com.gaea.FileStreamConvertFactory
import com.sisyphe.config.Env
import com.sisyphe.config.SisypheConfig
import com.sisyphe.devtools.DevTools
import com.sisyphe.gaea.interceptor.HeaderInterceptor
import com.sisyphe.toolkit.jsonInit
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.create
import java.io.File
import java.util.concurrent.TimeUnit

class AiNetworkModule(application: Application) {

    private var baseUrl = ""

    init {
        when (SisypheConfig.ENV) {
            Env.DEV -> {
                baseUrl = "https://chat.dev.sisyphe.tech/"
            }

            Env.TEST -> {
                baseUrl = "https://chat.test.sisyphe.tech/"
            }

            Env.PRE_PROD -> {
                baseUrl = "https://chat.preprod.sisyphe.tech/"
            }

            Env.PRD -> {
                baseUrl = "https://chat.sisyphe.top/"
            }
        }
    }


    private val cacheDirectory by lazy {
        File("${application.cacheDir}/image/")
    }

    private val json = jsonInit()

    private fun provideOkHttpClient(isNeedSteam: Boolean): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(GPTInterceptor(isNeedSteam))
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(HeaderInterceptor())
            .proxy(DevTools.proxy())
            .build()
    }

    fun provideRetrofit(isNeedSteam: Boolean): Retrofit {
        return Retrofit.Builder()
            .client(provideOkHttpClient(isNeedSteam))
            .baseUrl(baseUrl)
            .addConverterFactory(FileStreamConvertFactory.create(cacheDirectory = cacheDirectory, json = json))
            .build()
    }

    fun provideChatGPTSteamService(retrofit: Retrofit): ChatGPTStreamService = retrofit.create()
    fun provideChatGPTIntentService(retrofit: Retrofit): ChatGPTIntentService = retrofit.create()
}
