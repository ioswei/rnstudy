package com.sisyphe.gaea.exec

import com.gaea.ext.exec.entity.SuperResponse
import retrofit2.Call
import retrofit2.Response

/**
 * 网络数据存储区
 */
@Deprecated("")
interface IRemoteRepository {
    suspend fun <T : SuperResponse> provider(call: Call<T>): Response<T>
}