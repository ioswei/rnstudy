package com.sisyphe.gaea.exec

import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.ext.exec.entity.SuperResponse
import retrofit2.Response

/**
 * Http 错误处理器
 */
@Deprecated("")
interface IHttpErrorHandler {
    suspend fun <T : SuperResponse> handle(response: Response<T>): RemoteWrapResponse<T>
}