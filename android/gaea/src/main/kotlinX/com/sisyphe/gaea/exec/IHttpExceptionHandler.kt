package com.sisyphe.gaea.exec

import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.ext.exec.entity.SuperResponse

/**
 * Http 异常处理器
 */
@Deprecated("")
interface IHttpExceptionHandler {
    suspend fun <T : SuperResponse> handle(exception: Exception): RemoteWrapResponse<T>
}