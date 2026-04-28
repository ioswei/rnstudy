package com.sisyphe.gaea.provider

import com.gaea.annotation.Cache
import com.gaea.annotation.CachePolicy
import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.gaea.annotation.WithoutThreadSchedule
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.request.MainTagRequest
import com.sisyphe.gaea.pojo.request.ThemeSearchBookMySubscribe
import com.sisyphe.gaea.pojo.request.ThemeSearchBookSubscribe
import com.sisyphe.gaea.pojo.request.ThemeSearchBookUnSubscribe
import com.sisyphe.gaea.pojo.request.TopicDetailPvRequest
import com.sisyphe.gaea.pojo.topic.*
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

@Provider
@ViewModel
interface TopicApi {

    /**
     * 主题详情
     */
    @POST("/app-application-mall-api-v2/anonymous/topic/topic-detail")
    fun getTopicDetail(@Body request: TopicDetailRequest): Call<TopicDetailResponse>


    /**
     * 新版主题详情列表
     */
    @POST("/app-application-mall-api-v2/anonymous/topic/topic-detail-page-v2")
    fun getNewTopicDetailList(@Body request: TopicDetailListRequest): Call<NewTopicDetailListResponse>


    /**
     * 主题订阅
     */
    @POST("/app-application-mall-api-v2/anonymous/topic/subscribe")
    fun subscribeUsingPOST(@Body request: ThemeSearchBookSubscribe): Call<SubscribeResponse>

    /**
     * 我的订阅 我的历史
     */
    @POST("/app-application-mall-api-v2/anonymous/topic/mySubscribe")
    fun mySubscribe(@Body request: ThemeSearchBookMySubscribe): Call<MySubscribeResponse>

    /**
     * 取消主题订阅
     */
    @POST("/app-application-mall-api-v2/anonymous/topic/unSubscribe")
    fun unSubscribe(@Body request: ThemeSearchBookUnSubscribe): Call<SubscribeResponse>

    /**
     * 主题主页-最近浏览
     */
    @POST("/app-application-mall-api-v2/topic/topic-history")
    @WithoutThreadSchedule
    fun getTopicMainHistory(@Body request: MainTagRequest): Call<TopicListResponse>

    /**
     * 主题列表-列表
     */
    @POST("/app-application-mall-api-v2/anonymous/topic/topic-list")
    fun getTopicList(@Body request: MainTagRequest): Call<TopicListResponse>

    /**
     * 主题列表-搜索
     */
    @POST("/app-application-mall-api-v2/anonymous/topic/search")
    fun getTopicSearch(@Body request: MainTagRequest): Call<TopicListResponse>

    /**
     * 主题动画所有数据树
     */
    @POST("/app-application-mall-api-v2/anonymous/topic/v2/topic-tree")
    @Cache(maxAge = 60 * 60 * 24 * 7, cachePolicy = CachePolicy.CACHE_ONLY)
    fun getThemeBookTree(): Call<TopicAnimAllDataListResponse>

}