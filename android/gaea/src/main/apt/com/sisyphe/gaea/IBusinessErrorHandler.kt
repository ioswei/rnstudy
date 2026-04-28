package com.sisyphe.gaea

import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.ext.exec.entity.SuperResponse

/**
 * 业务错误处理器
 */
interface IBusinessErrorHandler {
    suspend fun <T : SuperResponse> handle(code: Int, result: T?): RemoteWrapResponse<T>
}