package com.sisyphe.gaea.provider

import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.gaea.annotation.WithoutThreadSchedule
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.entity.ContentControlEntity
import com.sisyphe.gaea.entity.ContentTomorrowEntityResponse
import com.sisyphe.gaea.pojo.request.CalendarFeedbackRequest
import com.sisyphe.gaea.pojo.request.CalendarListRequest
import com.sisyphe.gaea.pojo.response.BannerResponseX
import com.sisyphe.gaea.pojo.response.CalendarListResponse
import com.sisyphe.gaea.pojo.response.CommonResponseX
import com.sisyphe.gaea.pojo.response.GetNumberResponseX
import com.sisyphe.gaea.pojo.response.SpecialCalendarListResponse
import com.sisyphe.gaea.pojo.response.SystemTimeResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * 首页聚焦接口
 */
@Provider
@ViewModel
interface FocusCardViewApi {

    /**
     * Banner接口-170版本
     */
    @GET("/app-application-common-api-v2/anonymous/common/banner/get-banner-list")
    @WithoutThreadSchedule
    fun getBannerListNew(@Query("page") pageType: String): Call<BannerResponseX>

    /**
     * Banner接口
     */
    @GET("/app-application-common-api-v2/anonymous/common/banner/get-banner-list")
    @WithoutThreadSchedule
    fun getBannerList(@Query("page") pageType: String): Call<BannerResponseX>

    /**
     * 获取服务器系统时间
     */
    @GET("/app-application-common-api-v2/anonymous/common/sys/get-system-time")
    @WithoutThreadSchedule
    fun getSystemTime(): Call<SystemTimeResponse>

    /**
     * 获取阅历特殊日集合
     */
    @POST("/app-application-content-api-v2/anonymous/content/calendar/h5/get-calendar-special-day-list")
    fun getCalendarSpecialDayList(@Body request: CalendarListRequest): Call<SpecialCalendarListResponse>

    /**
     * 获取阅历
     */
    @POST("/app-application-content-api-v2/anonymous/content/calendar/h5/get-calendar-by-date-list")
    fun getCalendarDayList(@Body request: CalendarListRequest): Call<CalendarListResponse>

    /**
     * 查询评论主体评论数
     */
    @GET("/app-application-mall-api-v2/anonymous/comment/get-app-effective-main-comment-count")
    @WithoutThreadSchedule
    fun getAppMainCommentCount(@Query("refType") refType: Int, @Query("refId") refId: String): Call<GetNumberResponseX>

    /**
     * 获取发布评论是否被管控
     * @param type 1-评论 2-动态
     */
    @GET("/app-application-content-api-v2/anonymous/content/content-control/get")
    fun getCommitProhibit(@Query("type") type: String): Call<CommonResponseX<ContentControlEntity>>

    /**
     * 阅历反馈
     */
    @POST("/app-application-content-api-v2/anonymous/content/calendar/feedback")
    fun getCalendarFeedback(@Body request: CalendarFeedbackRequest): Call<SuperResponse>

    /**
     * 请求明天见
     */
    @POST("/app-application-content-api-v2/anonymous/content/calendar/see-you-tomorrow")
    fun getCalendarTomorrow(): Call<ContentTomorrowEntityResponse>
}