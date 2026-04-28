package com.sisyphe.gaea.provider

import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.sisyphe.gaea.pojo.response.PayResponse
import retrofit2.Call
import retrofit2.http.GET

@Provider
@ViewModel
interface PayApi {

    @GET("/app-application-mall-api-v2/anonymous/paysandbox/isEnableAlipayBoxSwitch")
    fun getSandBoxConfig(): Call<PayResponse>
}