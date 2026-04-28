package com.sisyphe.gaea.retrofit

import android.content.Context
import com.gaea.FileStreamConvertFactory
import com.sisyphe.config.DomainMapping
import com.sisyphe.config.IDomainMapping
import com.sisyphe.config.MultipleDomainInterceptor
import com.sisyphe.config.SisypheConfig
import com.sisyphe.devtools.DevTools
import com.sisyphe.gaea.TrackEventListener
import com.sisyphe.gaea.cache.CachePersistenceInterceptor
import com.sisyphe.gaea.interceptor.DelayInterceptor
import com.sisyphe.gaea.interceptor.HeaderInterceptor
import com.sisyphe.gaea.interceptor.HttpGetHeadInterceptor
import com.sisyphe.gaea.provider.CommentsApi
import com.sisyphe.gaea.provider.FileOperatorApi
import com.sisyphe.gaea.provider.FocusCardViewApi
import com.sisyphe.gaea.provider.IProductApi
import com.sisyphe.gaea.provider.MirrorDetailApi
import com.sisyphe.gaea.provider.ReadApi
import com.sisyphe.gaea.provider.ReportApi
import com.sisyphe.gaea.provider.UserApi
import com.sisyphe.toolkit.jsonInit
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.io.File
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
@Deprecated(
    message = "该方法已被废弃，请使用新的网络请求框架",
    replaceWith = ReplaceWith(imports = ["com.sisyphe.gaea"], expression = "RetrofitClient"),
    level = DeprecationLevel.WARNING
)
class RetrofitClient @Inject constructor(@ApplicationContext context: Context) : IDomainMapping {

    private val cacheDirectory by lazy {
        File("${context.cacheDir}/image/")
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
            .addInterceptor(CachePersistenceInterceptor(context))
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

    @Singleton
    val downloadRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://imageapp.sisyphe.cn")
            .addConverterFactory(FileStreamConvertFactory.create(cacheDirectory = cacheDirectory, json = json))
            .client(OkHttpClient.Builder().proxy(DevTools.proxy()).build())
            .build()
    }

    @Singleton
    val focusCardViewApi: FocusCardViewApi by lazy {
        retrofit.create(FocusCardViewApi::class.java)
    }

    @Singleton
    val userApi: UserApi by lazy {
        retrofit.create(UserApi::class.java)
    }

    @Singleton
    val reportApi: ReportApi by lazy {
        retrofit.create(ReportApi::class.java)
    }

    @Singleton
    val readApi: ReadApi by lazy {
        retrofit.create(ReadApi::class.java)
    }

    @Singleton
    val commentsApi: CommentsApi by lazy {
        retrofit.create(CommentsApi::class.java)
    }

    @Singleton
    val fileOperatorApi: FileOperatorApi by lazy {
        retrofit.create(FileOperatorApi::class.java)
    }

    @Singleton
    val fileDownloadOperatorApi: FileOperatorApi by lazy {
        downloadRetrofit.create(FileOperatorApi::class.java)
    }

    @Singleton
    val productApi: IProductApi by lazy {
        retrofit.create(IProductApi::class.java)
    }

    @Singleton
    val mirrorDetailApi: MirrorDetailApi by lazy {
        retrofit.create(MirrorDetailApi::class.java)
    }

    override fun filterDomainMapper(domainMapping: DomainMapping): DomainMapping {
        return domainMapping
    }
}
