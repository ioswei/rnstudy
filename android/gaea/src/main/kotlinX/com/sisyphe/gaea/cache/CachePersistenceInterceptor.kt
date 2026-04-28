package com.sisyphe.gaea.cache

import android.content.Context
import com.gaea.CacheConstant
import com.gaea.CacheEntity
import com.gaea.Environment
import com.gaea.cache.CacheMap
import com.gaea.cache.Policy
import com.sisyphe.config.Env
import com.sisyphe.config.SisypheConfig
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.toolkit.versionCode
import com.sisyphe.toolkit.versionName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import java.net.SocketTimeoutException
import java.nio.charset.StandardCharsets

/**
 * 缓存持久化拦截器
 */
class CachePersistenceInterceptor(private val context: Context) : Interceptor, CoroutineScope by MainScope() {

    private val dao by lazy { CacheConstant.dao(context.applicationContext) }

    override fun intercept(chain: Interceptor.Chain): Response {
        try {
            val request = chain.request().newBuilder().build()
            val uri = request.url
            val url = uri.encodedPath
            val requestBody = request.body
            val response = chain.proceed(request)

            val responseHeaders = response.headers
            if (true == responseHeaders["enableCache"]?.isNotEmpty() && "0" == responseHeaders["enableCache"]) {
                launch { clearCache() }
                return response
            }

            val requestBodyString = if (null != requestBody) {
                val buffer = Buffer()
                requestBody.writeTo(buffer)
                buffer.clone().readString(charset = StandardCharsets.UTF_8)
            } else {
                ""
            }

            if (CacheMap.cacheMap.containsKey(url)) {
                val policy = CacheMap.cacheMap[url] as Policy
                val source = response.body?.source()
                val requestMethod = request.method

                val tag = when (requestMethod) {
                    "GET" -> {
                        uri.toString().hashCode()
                    }

                    "POST" -> {
                        if (requestBodyString.isNotEmpty()) {
                            requestBodyString.hashCode()
                        } else {
                            uri.hashCode()
                        }
                    }

                    else -> {
                        0
                    }
                }

                source?.request(Long.MAX_VALUE)
                val buffer = source?.buffer
                if (null != buffer && 0L != buffer.size) {
                    val string = buffer.clone().readString(StandardCharsets.UTF_8)
                    val env = when (SisypheConfig.ENV) {
                        Env.DEV -> Environment.DEV
                        Env.TEST -> Environment.TEST
                        Env.PRE_PROD -> Environment.PRE_PRD
                        Env.PRD -> Environment.PRD
                        else -> Environment.PRD
                    }
                    launch(Dispatchers.IO) {
                        saveCache(
                            CacheEntity(
                                method = requestMethod,
                                host = request.url.host,
                                requestHeaders = request.headers.toString(),
                                path = request.url.encodedPath,
                                params = request.url.encodedQuery,
                                requestBody = requestBodyString,
                                code = response.code,
                                responseHeaders = responseHeaders.toString(),
                                body = string,
                                createTime = System.currentTimeMillis(),
                                updateTime = System.currentTimeMillis(),
                                maxAge = policy.maxAge,
                                tag = tag,
                                versionCode = context.versionCode(),
                                versionName = context.versionName(),
                                env = env.name,
                                alias = policy.alias
                            )
                        )
                    }
                }
            }
            return response
        } catch (e: Exception) {
            if (e is SocketTimeoutException) {
                return Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(ErrorType.SOCKET_TIMEOUT.code)
                    .message(ErrorType.SOCKET_TIMEOUT.errorMessage)
                    .body("Network is unreachable.".toResponseBody(null))
                    .build()
            } else {
                return Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(ErrorType.SOCKET_TIMEOUT.code)
                    .message("请检查网络")
                    .body("Network is unreachable.".toResponseBody(null))
                    .build()
            }
        }
    }

    private suspend fun saveCache(cacheEntity: CacheEntity) {
        withContext(Dispatchers.IO) {
            runCatching {
                dao.insertOrUpdate(cacheEntity)
            }
        }
    }

    private suspend fun clearCache() {
        withContext(Dispatchers.IO) {
            dao.clear()
        }
    }

}