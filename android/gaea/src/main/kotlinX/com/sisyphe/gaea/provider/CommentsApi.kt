package com.sisyphe.gaea.provider

import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.gaea.annotation.WithoutThreadSchedule
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.request.AddCommentRequest
import com.sisyphe.gaea.pojo.request.BookCommentAndBookExtractRelatedRequest
import com.sisyphe.gaea.pojo.request.BookCommentAndBookExtractRelatedResponse
import com.sisyphe.gaea.pojo.request.CommentDeleteRequest
import com.sisyphe.gaea.pojo.request.CommentReportRequest
import com.sisyphe.gaea.pojo.request.CommentThumbUpRequest
import com.sisyphe.gaea.pojo.request.GetOneLevelCommentPageRequest
import com.sisyphe.gaea.pojo.request.GetTwoLevelCommentByParentCodeRequest
import com.sisyphe.gaea.pojo.request.OneCommentAnswersListRequest
import com.sisyphe.gaea.pojo.request.PersonalHomepageGetCommentsRequest
import com.sisyphe.gaea.pojo.response.AddCommentResponse
import com.sisyphe.gaea.pojo.response.CommentMainInfoResponse
import com.sisyphe.gaea.pojo.response.CommentsOneAnswersListResponse
import com.sisyphe.gaea.pojo.response.CommentsOneDetailListResponse
import com.sisyphe.gaea.pojo.response.GetTwoLevelCommentByParentCodeResponse
import com.sisyphe.gaea.pojo.response.PersonalHomepageCommentsResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

@Provider
@ViewModel
interface CommentsApi {

    /**
     * 主客态-评论、点赞页列表(无权限查看返回200019状态码)
     */
    @POST("/app-application-common-api-v2/anonymous/interaction/get-home-away-app-user-comment")
    fun getPersonalHomepageComment(@Body params: PersonalHomepageGetCommentsRequest): Call<PersonalHomepageCommentsResponse>

    @POST("/app-application-common-api-v2/anonymous/interaction/get-home-away-app-user-comment-v2")
    fun getPersonalHomepageCommentV2(@Body params: PersonalHomepageGetCommentsRequest): Call<PersonalHomepageCommentsResponse>

    /**
     * 点赞评论
     */
    @POST("/app-application-mall-api-v2/comment/comment-thumbup")
    fun delOrAddFabulousComment(@Body params: CommentThumbUpRequest): Call<SuperResponse>

    /**
     * 添加评论
     */
    @POST("/app-application-mall-api-v2/comment/add-comment")
    fun addComment(@Body params: AddCommentRequest): Call<AddCommentResponse>

    /**
     * 获取评论主体
     */
    @GET("/app-application-mall-api-v2/anonymous/comment/get-app-comment-main-info")
    fun getAppCommentMainInfo(@Query("refType") refType: Int, @Query("refId") refId: String): Call<CommentMainInfoResponse>

    /**
     * 获取单条评论详情
     */
    @GET("/app-application-mall-api-v2/anonymous/comment/get-app-comment-detail")
    fun commentOneDetailListGet(@Query("commentCode") refId: String): Call<CommentsOneDetailListResponse>

    /**
     * 获取单条评论列表
     */
    @POST("/app-application-mall-api-v2/anonymous/comment/get-app-single-comment")
    fun oneCommentAnswersList(@Body params: OneCommentAnswersListRequest): Call<CommentsOneAnswersListResponse>

    /**
     * 分页查询全部评论页列表(一级评论)
     */
    @POST("/app-application-mall-api-v2/anonymous/comment/get-one-level-comment-page")
    @WithoutThreadSchedule
    fun getOneLevelCommentPage(@Body params: GetOneLevelCommentPageRequest): Call<CommentsOneAnswersListResponse>

    /**
     * 分页查询全部评论页列表(一级评论)
     */
    @POST("/app-application-content-api-v2/anonymous/comment/get-one-level-comment-page")
    @WithoutThreadSchedule
    fun getOneLevelCommentPageNew(@Body params: GetOneLevelCommentPageRequest): Call<CommentsOneAnswersListResponse>

    /**
     * 查询一级评论下的(二级评论)
     */
    @POST("/app-application-mall-api-v2/anonymous/comment/get-two-level-comment-by-parent-code")
    fun getTwoLevelCommentByParentCode(@Body params: GetTwoLevelCommentByParentCodeRequest): Call<GetTwoLevelCommentByParentCodeResponse>

    /**
     * 删除评论
     */
    @POST("/app-application-mall-api-v2/comment/del-comment")
    fun delComment(@Body params: CommentDeleteRequest): Call<SuperResponse>

    /**
     * 举报评论
     */
    @POST("/app-application-mall-api-v2/comment/tipoff-comment")
    fun commentReport(@Body params: CommentReportRequest): Call<SuperResponse>

    /**
     * 书摘、书评详情页相关书摘、书评
     */
    @POST("app-application-content-api-v2/anonymous/review/data/activityReviewRecommend")
    @WithoutThreadSchedule
    fun getBookCommentAndBookExtractRelated(@Body request: BookCommentAndBookExtractRelatedRequest): Call<BookCommentAndBookExtractRelatedResponse>
}