package com.sisyphe.gaea.provider

import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.market.FootprintOverviewResponse
import com.sisyphe.gaea.pojo.market.FootprintRequest
import com.sisyphe.gaea.pojo.market.FootprintResponse
import com.sisyphe.gaea.pojo.request.RecordFootprintRequest
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

@Provider
@ViewModel
interface FootprintApi {

    /**
     * 获取足迹列表
     */
    @POST("/app-application-common-api-v2/anonymous/myfootprint/query")
    fun getMyFootprintList(@Body request: FootprintRequest): Call<FootprintResponse>

    /**
     * 添加足迹
     */
    @POST("/app-application-common-api-v2/anonymous/myfootprint/add")
    fun recordFootprint(@Body request: RecordFootprintRequest): Call<SuperResponse>

    /**
     * 获取前30天足迹数
     */
    @GET("/app-application-common-api-v2/anonymous/myfootprint/query-myfootprint-time")
    fun getFootprintOverview(): Call<FootprintOverviewResponse>

}