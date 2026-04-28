package com.sisyphe.gaea.impl

import com.sisyphe.gaea.IRemoteRepository
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Call
import retrofit2.Response

class RemoteRepositoryImpl : IRemoteRepository {

    override suspend fun <T : SuperResponse> provider(call: Call<T>): Response<T> {
        return withContext(Dispatchers.Default) {
            try {
                call.execute()
            } catch (e: Exception) {
                e.printStackTrace()
                Response.error(503, "Network is unreachable".toResponseBody("text/plain".toMediaType()))
            }
        }
    }

}