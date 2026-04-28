package com.sisyphe.gaea.provider

import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.sisyphe.gaea.pojo.request.*
import com.sisyphe.gaea.pojo.response.*
import com.sisyphe.gaea.pojo.user.request.*
import com.sisyphe.gaea.pojo.user.response.*
import retrofit2.Call
import retrofit2.http.*

@Provider
@ViewModel
interface ChatApi {

    /**
     * 记录会话日志
     */
    @POST("/app-application-mall-api-v2/customerservice/session/write-log")
    fun sessionRecord(@Body request: SessionRequest): Call<CommonResponse>

}