package com.sisyphe.gaea.exec

import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.ext.exec.entity.SuperResponse
import retrofit2.Response

/**
 * 返回值处理器
 */
@Deprecated("")
interface IResponseHandler {
    suspend fun <T : SuperResponse> handle(response: Response<T>): RemoteWrapResponse<T>
}