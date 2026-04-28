package com.sisyphe.gaea.impl

import android.app.Application
import com.gaea.annotation.Executor
import com.gaea.ext.exec.IExecutor
import com.gaea.ext.exec.entity.CacheWrapResponse
import com.gaea.ext.exec.entity.ErrorResponse
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.toolkit.jsonInit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.DeserializationStrategy
import retrofit2.Call

@Executor
class ExecutorImpl(application: Application) : IExecutor {

    private val json by lazy { jsonInit() }

    private val remoteRepository by lazy { RemoteRepositoryImpl() }

    private val responseHandler by lazy { ResponseHandlerImpl(application) }

    private val cacheHandler by lazy { CacheHandlerImpl(application) }

    override suspend fun <T : SuperResponse> runByCache(clazz: DeserializationStrategy<T>, call: Call<T>): CacheWrapResponse<T> {
        return withContext(Dispatchers.IO) {
            val cacheEntity = cacheHandler.handle(call)
            if (null != cacheEntity) {
                val body = cacheEntity.body ?: ""
                try {
                    /* 命中缓存，解析缓存数据去展示 */
                    val response = json.decodeFromString(clazz, body)
                    withContext(Dispatchers.Main) {
                        CacheWrapResponse.Cache(cacheResponse = response)
                    }
                } catch (e: Exception) {
                    val cacheError = ErrorResponse(errorType = 404, errorMessage = "缓存不存在")
                    withContext(Dispatchers.Main) {
                        CacheWrapResponse.Cache(cacheResponse = null)
                    }
                }
            } else {
                val cacheError = ErrorResponse(errorType = 404, errorMessage = "缓存不存在")
                withContext(Dispatchers.Main) {
                    CacheWrapResponse.Cache(cacheResponse = null)
                }
            }
        }
    }

    override suspend fun <T : SuperResponse> runByRemote(clazz: DeserializationStrategy<T>, call: Call<T>): RemoteWrapResponse<T> {
        return withContext(Dispatchers.IO) {
            try {
                val response = responseHandler.handle(remoteRepository.provider(call))
                withContext(Dispatchers.Main) {
                    response
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    RemoteWrapResponse.Error(errorResponse = ErrorResponse(tracker = "", errorType = 503, "Network is unreachable"))
                }
            }
        }
    }
}