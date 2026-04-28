package com.sisyphe.gaea.exec.impl

import com.gaea.ext.exec.entity.ErrorResponse
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.exec.ICacheHandler
import com.sisyphe.gaea.exec.IExecutor
import com.sisyphe.gaea.exec.IHttpExceptionHandler
import com.sisyphe.gaea.exec.IRemoteRepository
import com.sisyphe.gaea.exec.IResponseHandler
import com.sisyphe.toolkit.jsonInit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.DeserializationStrategy
import retrofit2.Call
import javax.inject.Inject

@Deprecated("")
class ExecutorImpl @Inject constructor() : IExecutor {

    private val json by lazy { jsonInit() }

    @Inject
    lateinit var remoteRepository: IRemoteRepository

    @Inject
    lateinit var responseHandler: IResponseHandler

    @Inject
    lateinit var httpExceptionHandler: IHttpExceptionHandler

    @Inject
    lateinit var cacheHandler: ICacheHandler

    override suspend fun <T : SuperResponse> run(clazz: DeserializationStrategy<T>, call: Call<T>): RemoteWrapResponse<T> {
        return withContext(Dispatchers.IO) {
            val cacheEntity = cacheHandler.handle(call)
            if (null != cacheEntity) {
                val body = cacheEntity.body ?: ""
                try {
                    val response = json.decodeFromString(clazz, body)
                    withContext(Dispatchers.Main) {
                        RemoteWrapResponse.Success(response)
                    }
                } catch (e: Exception) {
                    val response = responseHandler.handle(remoteRepository.provider(call))
                    withContext(Dispatchers.Main) {
                        response
                    }
                }
            } else {
                try {
                    val response = responseHandler.handle(remoteRepository.provider(call))
                    withContext(Dispatchers.Main) {
                        response
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        RemoteWrapResponse.Error(errorResponse = ErrorResponse(errorType = 503, errorMessage = "Network is unreachable"))
                    }
                }
            }
        }
    }
}