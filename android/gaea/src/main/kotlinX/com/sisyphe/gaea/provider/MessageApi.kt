package com.sisyphe.gaea.provider

import com.gaea.annotation.ComposeSupport
import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.request.AllMessageCountRequest
import com.sisyphe.gaea.pojo.request.BaseRequest
import com.sisyphe.gaea.pojo.request.NoticeMessageRequest
import com.sisyphe.gaea.pojo.response.AllMessageNumResponse
import com.sisyphe.gaea.pojo.response.IMSdkAppConfigResponse
import com.sisyphe.gaea.pojo.response.NewCommentResponse
import com.sisyphe.gaea.pojo.response.NoticeMessageResponse
import com.sisyphe.gaea.pojo.response.UserExtInfoResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

/**
 *Created by chm
 *on 2020/12/25
 */
@Provider
@ViewModel
interface MessageApi {

    /**
     * 获取全部消息数量
     */
    @ComposeSupport
    @POST("/app-application-common-api-v2/common/message-internal/new/query-msg-count")
    fun getAllMessageCount(@Body params: AllMessageCountRequest): Call<AllMessageNumResponse>

    /**
     * 获取通知消息
     */
    @ComposeSupport
    @POST("/app-application-common-api-v2/common/message-internal/new/get-notice-list")
    fun getNoticeMessage(@Body params: NoticeMessageRequest): Call<NoticeMessageResponse>

    /**
     * 获取评论我的
     */
    @POST("/app-application-common-api-v2/common/message-internal/new/get-comment-list")
    fun getCommentMessage(@Body params: BaseRequest): Call<NewCommentResponse>

    /**
     * 获取点赞我的
     */
    @POST("/app-application-common-api-v2/common/message-internal/new/get-thumb-up-list")
    fun getPraiseMessage(@Body params: BaseRequest): Call<NewCommentResponse>

    /**
     * 获取单条已读
     */
    @GET("/app-application-common-api-v2/common/message-internal/new/read-msg")
    fun getReadMessage(@Query("id") params: Int): Call<SuperResponse>

    /**
     * 标记全部已读
     */
    @ComposeSupport
    @POST("/app-application-common-api-v2/common/message-internal/new/read-msg-by-tag")
    fun getAllReadMessage(@Body params: AllMessageCountRequest): Call<SuperResponse>

    /**
     *删除信息
     */
    @GET("/app-application-common-api-v2/common/message-internal/new/delete-msg")
    fun deleteMessage(@Query("id") params: Int): Call<SuperResponse>

    /**
     *获取app配置
     */
    @GET("/app-application-common-api-v2/user/get-app-configuration")
    fun getAppConfig(): Call<IMSdkAppConfigResponse>

    /**
     * baseinfo
     */
    @GET("/app-application-common-api-v2/anonymous/user/user-info")
    fun getBaseInfo(@Query("userCode") params: String): Call<UserExtInfoResponse>
}