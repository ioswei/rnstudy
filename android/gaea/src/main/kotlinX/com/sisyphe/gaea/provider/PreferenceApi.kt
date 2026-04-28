package com.sisyphe.gaea.provider

import com.gaea.annotation.ComposeSupport
import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.gaea.annotation.WithoutThreadSchedule
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.request.AbTestRequest
import com.sisyphe.gaea.pojo.request.CheckUpdateForFunctionRequest
import com.sisyphe.gaea.pojo.request.FeedbackRequest
import com.sisyphe.gaea.pojo.response.AbTestResponse
import com.sisyphe.gaea.pojo.response.CheckUpdateResponseX
import com.sisyphe.gaea.pojo.response.DataAnalysisConfigResponse
import com.sisyphe.gaea.pojo.response.ProtocolUpdateResponseX
import com.sisyphe.gaea.pojo.user.response.LicenseResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * 优惠券接口
 */
@Provider
@ViewModel
interface PreferenceApi {

    /**
     * 检查更新
     */
    @GET("/app-application-common-api-v2/anonymous/common/app-version/latest-version")
    @ComposeSupport
    fun checkUpdate(@Query("versionNo") versionNo: String, @Query("platform") platform: Int): Call<CheckUpdateResponseX>

    /**
     * 单功能更新接口
     */
    @POST("/app-application-common-api-v2/anonymous/reminder/findInfo")
    fun checkUpdateForFunction(@Body request: CheckUpdateForFunctionRequest): Call<CheckUpdateResponseX>

    /**
     * 用户协议更新
     */
    @GET("/app-application-common-api-v2/anonymous/common/agreement/latest-user-protocol-version")
    @WithoutThreadSchedule
    fun protocolUpdate(): Call<ProtocolUpdateResponseX>

    /**
     * 意见反馈
     */
    @POST("/app-application-common-api-v2/common/feedback/add")
    fun feedBack(@Body request: FeedbackRequest): Call<SuperResponse>

    /**
     * 获取营业执照
     */
    @GET("/app-application-common-api-v2/anonymous/common/license/select-license-list")
    fun getLicense(): Call<LicenseResponse>

    /**
     * 获取abTest
     */
    @POST("/app-application-common-api-v2/anonymous/common/sys/ab-config")
    fun getAbTestPolicy(@Body request: AbTestRequest): Call<AbTestResponse>

    /**
     * 获取数据分析配置
     */
    @GET("/app-application-common-api-v2/anonymous/common/sys/get-burying-point-config")
    fun getDataAnalysisConfig(): Call<DataAnalysisConfigResponse>
}