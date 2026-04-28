package com.sisyphe.gaea.exec

import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.DeserializationStrategy
import retrofit2.Call

@Deprecated("")
interface IExecutor {

    suspend fun <T : SuperResponse> run(clazz: DeserializationStrategy<T>, call: Call<T>): RemoteWrapResponse<T>
}