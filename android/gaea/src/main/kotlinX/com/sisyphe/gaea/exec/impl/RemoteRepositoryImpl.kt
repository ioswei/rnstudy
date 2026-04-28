package com.sisyphe.gaea.exec.impl

import com.sisyphe.gaea.exec.IRemoteRepository
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Response
import javax.inject.Inject

@Deprecated("")
class RemoteRepositoryImpl @Inject constructor() : IRemoteRepository {

    override suspend fun <T : SuperResponse> provider(call: Call<T>): Response<T> {
        return withContext(Dispatchers.Default) {
            try {
                call.execute()
            } catch (e: Exception) {
                e.printStackTrace()
                Response.error(
                    503, ResponseBody.create(
//                    MediaType.parse("text/plain"),
                        "text/plain".toMediaType(),
                        "Network is unreachable"
                    )
                )
            }
        }
    }

}