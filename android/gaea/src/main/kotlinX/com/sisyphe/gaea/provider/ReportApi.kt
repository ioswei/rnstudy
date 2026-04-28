package com.sisyphe.gaea.provider

import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.request.TopActivityReportRequest
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * 数据上报接口
 */
@Provider
@ViewModel
interface ReportApi {

    /**
     * 年度榜单
     */
    @POST("/app-application-mall-api-v2/anonymous/annual-crunchies/add-buried-point")
    fun topActivityReport(@Body request: TopActivityReportRequest): Call<SuperResponse>

}