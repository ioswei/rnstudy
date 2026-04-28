package com.sisyphe.gaea.provider

import com.gaea.annotation.ComposeSupport
import com.gaea.annotation.Ignore
import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.entity.CultureActivityEntity
import com.sisyphe.gaea.entity.CultureReviewResponse
import com.sisyphe.gaea.pojo.request.CityCultureActivityListRequest
import com.sisyphe.gaea.pojo.request.GetCollectionCulturalActivityListRequest
import com.sisyphe.gaea.pojo.response.ActivityDetailDynInfoResponse
import com.sisyphe.gaea.pojo.response.ApplicantBean
import com.sisyphe.gaea.pojo.response.CityCultureActivityListResponse
import com.sisyphe.gaea.pojo.response.CommonResponseX
import com.sisyphe.gaea.pojo.response.CultureActivityCalendarResponse
import com.sisyphe.gaea.pojo.response.CultureActivityListResponse
import com.sisyphe.gaea.pojo.response.CultureAddressDetailResponse
import com.sisyphe.gaea.pojo.response.CultureAnswerListRequest
import com.sisyphe.gaea.pojo.response.CultureApplicantResponse
import com.sisyphe.gaea.pojo.response.CultureApplyConformResponse
import com.sisyphe.gaea.pojo.response.CultureApplyIsSuccessResponse
import com.sisyphe.gaea.pojo.response.CultureApplyRequest
import com.sisyphe.gaea.pojo.response.CultureApplySuccessResponse
import com.sisyphe.gaea.pojo.response.CultureCollectStatusResponse
import com.sisyphe.gaea.pojo.response.CultureDetailResponse
import com.sisyphe.gaea.pojo.response.CultureGetPreFilledRequest
import com.sisyphe.gaea.pojo.response.CulturePreFilledRequest
import com.sisyphe.gaea.pojo.response.CulturePreFilledResponse
import com.sisyphe.gaea.pojo.response.CultureProductListResponse
import com.sisyphe.gaea.pojo.response.CultureQuestionListResponse
import com.sisyphe.gaea.pojo.response.CultureRefreshQRCodeResponse
import com.sisyphe.gaea.pojo.response.CultureSessionResponse
import com.sisyphe.gaea.pojo.response.CultureShareResponse
import com.sisyphe.gaea.pojo.response.CultureToggleSubscribeStatusResponse
import com.sisyphe.gaea.pojo.response.CultureVerifyQRCodeResponse
import com.sisyphe.gaea.pojo.response.RecommendSignActivityRequest
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Streaming
import retrofit2.http.Url
import java.io.InputStream

@Provider
@ViewModel
interface CultureApi {

    @GET("/app-application-cultural-activity-api-v2/anonymous/cultural/activities/v2/detail-info")
    fun cultureDetail(@Query("activityId") activityId: String): Call<CultureDetailResponse>

    /**
     * 文化活动地址详细信息
     */
    @GET("/app-application-cultural-activity-api-v2/anonymous/cultural/activities/detail-address-ream")
    fun cultureAddressDetail(@Query("activityId") activityId: String): Call<CultureAddressDetailResponse>

    /**
     * 巡回活动列表
     */
    @GET("/app-application-cultural-activity-api-v2/anonymous/cultural/activities/tour-info")
    @ComposeSupport
    fun sessionList(@Query("tourActivityId") tourActivityId: String): Call<CultureSessionResponse>

    /**
     * 活动报名信息确认
     */
    @GET("/app-application-cultural-activity-api-v2/cultural/activities/apply/confirm-info")
    fun applyConfirmDetail(@Query("activityId") activityId: String): Call<CultureApplyConformResponse>

    /**
     * 报名人列表
     */
    @GET("/app-application-cultural-activity-api-v2/cultural/activities/apply/applicant/list")
    @ComposeSupport
    fun applicantList(): Call<CultureApplicantResponse>

    /**
     * 新增报名人
     */
    @POST("/app-application-cultural-activity-api-v2/cultural/activities/apply/applicant/add")
    fun addApplicant(@Body applicantBean: ApplicantBean): Call<SuperResponse>

    /**
     * 删除报名人
     */
    @FormUrlEncoded
    @POST("/app-application-cultural-activity-api-v2/cultural/activities/apply/applicant/remove")
    fun removeApplicant(@Field("applicantId") applicantId: String): Call<SuperResponse>

    /**
     * 收藏文化活动
     */
    @FormUrlEncoded
    @POST("/app-application-cultural-activity-api-v2/cultural/activities/collection/add")
    fun doCollect(@Field("activityId") activityId: String): Call<SuperResponse>

    /**
     * 取消收藏文化活动
     */
    @FormUrlEncoded
    @POST("/app-application-cultural-activity-api-v2/cultural/activities/collection/cancel")
    fun doCancelCollect(@Field("activityId") activityId: String): Call<SuperResponse>

    /**
     * 获取用户是否收藏该文化活动
     */
    @GET("/app-application-cultural-activity-api-v2/cultural/activities/collection/user-whether")
    fun getCollectStatus(@Query("activityId") activityId: String): Call<CultureCollectStatusResponse>

    /**
     * 获取用户是否报名成功
     */
    @GET("/app-application-cultural-activity-api-v2/cultural/activities/apply/user-whether")
    fun getApplyIsSuccess(@Query("activityId") activityId: String): Call<CultureApplyIsSuccessResponse>

    /**
     * 报名成功信息
     */
    @GET("/app-application-cultural-activity-api-v2/cultural/activities/apply/latest-apply-info")
    fun getApplySuccess(@Query("activityId") activityId: String): Call<CultureApplySuccessResponse>

    /**
     * 刷新二维码
     */
    @FormUrlEncoded
    @POST("/app-application-cultural-activity-api-v2/cultural/activities/apply/success/refresh-code")
    @ComposeSupport
    fun refreshQRCode(@Field("activityId") activityId: String): Call<CultureRefreshQRCodeResponse>

    /**
     * 二维码状态验证
     */
    @GET("/app-application-cultural-activity-api-v2/cultural/activities/apply/loadVerifyStatus")
    fun verifyStatusQRCode(@Query("code") code: String): Call<CultureVerifyQRCodeResponse>

    /**
     * 取消报名
     */
    @FormUrlEncoded
    @POST("/app-application-cultural-activity-api-v2/cultural/activities/apply/cancel")
    fun cancelApply(@Field("activityId") activityId: String): Call<SuperResponse>

    /**
     * 提交报名信息
     */
    @POST("/app-application-cultural-activity-api-v2/cultural/activities/apply/submit")
    fun requestApply(@Body cultureApplyRequest: CultureApplyRequest): Call<SuperResponse>

    /**
     * 立即报名（已预填信息）
     */
    @POST("/app-application-cultural-activity-api-v2/cultural/activities/apply/submit")
    fun requestApplyRightNow(@Body cultureGetPreFilledRequest: CultureGetPreFilledRequest): Call<SuperResponse>

    /**
     * 分享
     */
    @GET("/app-application-cultural-activity-api-v2/anonymous/cultural/activities/share-info")
    fun share(@Query("activityId") activityId: String): Call<CultureShareResponse>

    /**
     * 获取我的活动列表
     */
    @GET("/app-application-cultural-activity-api-v2/cultural/activities/apply/success/list")
    fun getMyCultureActivityList(
        @Query("pageNum") pageNum: String,
        @Query("pageSize") pageSize: String
    ): Call<CultureActivityListResponse>

    /**
     * 我的收藏-文化活动
     */
    @POST("/app-application-cultural-activity-api-v2/anonymous/cultural/activities/collection/list")
    fun getCollectionCulturalActivityList(@Body params: GetCollectionCulturalActivityListRequest): Call<CultureActivityListResponse>

    /**
     * 查询文化活动频道页
     */
    @POST("/app-application-cultural-activity-api-v2/anonymous/cultural/activities/channel-home")
    @ComposeSupport
    fun getCityCultureActivityList(@Body params: CityCultureActivityListRequest): Call<CityCultureActivityListResponse>

    /**
     * 获取文化活动日历
     */
    @GET("/app-application-cultural-activity-api-v2/anonymous/cultural/activities/calendar")
    fun getCultureActivityCalendar(@Query("cityName") cityName: String): Call<CultureActivityCalendarResponse>

    @POST("/app-application-cultural-activity-api-v2/anonymous/cultural/activities/recommend-sign-activity")
    fun recommendSignActivity(@Body params: RecommendSignActivityRequest): Call<CommonResponseX<CultureActivityEntity>>

    /**
     * 获取文化活动回顾列表
     */
    @GET("/app-application-cultural-activity-api-v2/anonymous/cultural/activities/get-review-record")
    fun getCultureReviewList(): Call<CultureReviewResponse>

    /**
     * 下载工具
     */
    @GET
    @Ignore
    @Streaming
    fun download(@Url url: String): Call<InputStream>

    /**
     * 获取文化活动预填写信息
     */
    @POST("/app-application-cultural-activity-api-v2/cultural/activities/pre-apply-info/get")
    @ComposeSupport
    fun getPreFilledInfo(@Body request: CultureGetPreFilledRequest): Call<CulturePreFilledResponse>

    /**
     * 新增/修改文化活动预填写信息
     */
    @POST("/app-application-cultural-activity-api-v2/cultural/activities/pre-apply-info/update")
    @ComposeSupport
    fun updatePreFilledInfo(@Body request: CulturePreFilledRequest): Call<SuperResponse>

    /**
     * 获取报名时需要答题的问题
     */
    @POST("/app-application-cultural-activity-api-v2/cultural/activities/answer-questions/get")
    @ComposeSupport
    fun getQuestionList(@Body request: CultureGetPreFilledRequest): Call<CultureQuestionListResponse>

    /**
     * 提交报名时需要答题的答案
     */
    @POST("/app-application-cultural-activity-api-v2/cultural/activities/answer-questions/submit")
    @ComposeSupport
    fun submitAnswerList(@Body request: CultureAnswerListRequest): Call<SuperResponse>

    /**
     * 切换订阅状态
     */
    @POST("/app-application-cultural-activity-api-v2/cultural/activities/subscribe-or-cancel")
    @ComposeSupport
    fun toggleSubscribeStatus(@Body request: CultureGetPreFilledRequest): Call<CultureToggleSubscribeStatusResponse>

    /**
     * 获取文化活动相关推荐商品列表
     */
    @GET("/app-application-cultural-activity-api-v2/anonymous/cultural/activities/get-guest-works")
    @ComposeSupport
    fun getCultureProductList(@Query("activityId") activityId: String): Call<CultureProductListResponse>

    /**
     * 获取获取单场文化活动相关动态信息，只作用于取消报名后刷新报名状态接口和首次进入查看用户状态信息
     */
    @POST("/app-application-cultural-activity-api-v2/anonymous/cultural/activities/v2/detail-dyn-info")
    @ComposeSupport
    fun getActivityDetailDnyInfo(@Body request: CultureGetPreFilledRequest): Call<ActivityDetailDynInfoResponse>


}