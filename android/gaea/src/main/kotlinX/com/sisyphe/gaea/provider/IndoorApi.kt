package com.sisyphe.gaea.provider

import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.gaea.annotation.WithoutThreadSchedule
import com.sisyphe.gaea.pojo.indoor.response.IndoorZonePropResponse
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * 室内地图-问闻书店
 */
@Provider
@ViewModel
interface IndoorApi {

    /**
     * 室内区位道具坐标
     */
    @GET("/app-application-content-api-v2/anonymous/mirror/station/maps")
    @WithoutThreadSchedule
    fun getIndoorZoneProp(@Query("stationCode") stationCode: String?): Call<IndoorZonePropResponse>

}