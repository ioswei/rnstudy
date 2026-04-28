package com.sisyphe.gaea.provider

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.entity.ContentControlEntity
import com.sisyphe.gaea.pojo.request.AddCommentRequest
import com.sisyphe.gaea.pojo.request.CommentDeleteRequest
import com.sisyphe.gaea.pojo.request.CommentReportRequest
import com.sisyphe.gaea.pojo.request.CommentThumbUpRequest
import com.sisyphe.gaea.pojo.request.GetOneLevelCommentPageRequest
import com.sisyphe.gaea.pojo.request.GetTwoLevelCommentByParentCodeRequest
import com.sisyphe.gaea.pojo.request.PersonalHomepageGetCommentsRequest
import com.sisyphe.gaea.pojo.response.AddCommentResponse
import com.sisyphe.gaea.pojo.response.CommentMainInfoResponse
import com.sisyphe.gaea.pojo.response.CommentsOneAnswersListResponse
import com.sisyphe.gaea.pojo.response.CommentsOneDetailListResponse
import com.sisyphe.gaea.pojo.response.CommonResponseX
import com.sisyphe.gaea.pojo.response.GetNumberResponseX
import com.sisyphe.gaea.pojo.response.GetTwoLevelCommentByParentCodeResponse
import com.sisyphe.gaea.pojo.response.PersonalHomepageCommentsResponse
import com.sisyphe.gaea.retrofit.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Call
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CommentsProvider @Inject constructor() {

    @Inject
    lateinit var retrofitClient: RetrofitClient

    suspend fun getPersonalHomepageComment(params: PersonalHomepageGetCommentsRequest): Call<PersonalHomepageCommentsResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.commentsApi.getPersonalHomepageComment(params)
        }
    }

    suspend fun delOrAddFabulousComment(params: CommentThumbUpRequest): Call<SuperResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.commentsApi.delOrAddFabulousComment(params)
        }
    }

    suspend fun addComment(params: AddCommentRequest): Call<AddCommentResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.commentsApi.addComment(params)
        }
    }

    suspend fun getAppCommentMainInfo(refType: Int, refId: String): Call<CommentMainInfoResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.commentsApi.getAppCommentMainInfo(refType, refId)
        }
    }

    suspend fun commentOneDetailListGet(refId: String): Call<CommentsOneDetailListResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.commentsApi.commentOneDetailListGet(refId)
        }
    }

    suspend fun getOneLevelCommentPage(params: GetOneLevelCommentPageRequest): Call<CommentsOneAnswersListResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.commentsApi.getOneLevelCommentPage(params)
        }
    }

    suspend fun _getOneLevelCommentPage(params: GetOneLevelCommentPageRequest): Call<CommentsOneAnswersListResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.commentsApi.getOneLevelCommentPageNew(params)
        }
    }

    suspend fun getTwoLevelCommentByParentCode(params: GetTwoLevelCommentByParentCodeRequest): Call<GetTwoLevelCommentByParentCodeResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.commentsApi.getTwoLevelCommentByParentCode(params)
        }
    }

    suspend fun delComment(params: CommentDeleteRequest): Call<SuperResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.commentsApi.delComment(params)
        }
    }

    suspend fun commentReport(params: CommentReportRequest): Call<SuperResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.commentsApi.commentReport(params)
        }
    }

    suspend fun getAppMainCommentCount(refType: Int, refId: String): Call<GetNumberResponseX> {
        return withContext(Dispatchers.IO) {
            retrofitClient.focusCardViewApi.getAppMainCommentCount(refType, refId)
        }
    }

    suspend fun getCommitProhibit(type: String): Call<CommonResponseX<ContentControlEntity>> {
        return withContext(Dispatchers.IO) {
            retrofitClient.focusCardViewApi.getCommitProhibit(type)
        }
    }

}