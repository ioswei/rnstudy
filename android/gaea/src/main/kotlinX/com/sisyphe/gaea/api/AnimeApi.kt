package com.sisyphe.gaea.api

import com.gaea.annotation.ComposeSupport
import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.sisyphe.gaea.pojo.request.AnimDetailRequest
import com.sisyphe.gaea.pojo.request.AnimeDoingsRequest
import com.sisyphe.gaea.pojo.response.AnimeDetailResponse
import com.sisyphe.gaea.pojo.response.AnimeDoingsFeedListResponse
import com.sisyphe.gaea.pojo.response.AnimeFeedListResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

@Provider
@ViewModel
interface AnimeApi {

    /**
     * 动漫馆上半部分接口
     */
    @GET("/app-application-mall-api-v2/anonymous/anime/home")
    @ComposeSupport
    fun doGetAnimeDetail(): Call<AnimeDetailResponse>

    /**
     * 动漫馆下半部分 Feed 列表
     */
    @POST("/app-application-mall-api-v2/anonymous/anime/feeds")
    @ComposeSupport
    fun doGetAnimeFeedList(@Body request: AnimDetailRequest): Call<AnimeFeedListResponse>

    /**
     * 动漫馆全部活动 Feed 进行中列表
     */
    @POST("/app-application-mall-api-v2/anonymous/anime/activity")
    @ComposeSupport
    fun doAnimeDoingsFeedList(@Body request: AnimeDoingsRequest): Call<AnimeDoingsFeedListResponse>

    /**
     * 动漫馆全部活动 Feed 已结束列表
     */
    @POST("/app-application-mall-api-v2/anonymous/anime/activity")
    @ComposeSupport
    fun doAnimeDoneFeedList(@Body request: AnimeDoingsRequest): Call<AnimeDoingsFeedListResponse>
}