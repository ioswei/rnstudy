package com.sisyphe.gaea

import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.ext.exec.entity.SuperResponse
import retrofit2.Response

/**
 * Http 错误处理器
 */
interface IHttpErrorHandler {
    suspend fun <T : SuperResponse> handle(response: Response<T>): RemoteWrapResponse<T>
}