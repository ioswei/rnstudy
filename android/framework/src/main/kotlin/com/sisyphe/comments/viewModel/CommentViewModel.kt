package com.sisyphe.comments.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.entity.ContentControlEntity
import com.sisyphe.gaea.exec.IExecutor
import com.sisyphe.gaea.pojo.request.AddCommentRequest
import com.sisyphe.gaea.pojo.request.CommentDeleteRequest
import com.sisyphe.gaea.pojo.request.CommentReportRequest
import com.sisyphe.gaea.pojo.request.CommentThumbUpRequest
import com.sisyphe.gaea.pojo.request.GetOneLevelCommentPageRequest
import com.sisyphe.gaea.pojo.request.GetTwoLevelCommentByParentCodeRequest
import com.sisyphe.gaea.pojo.response.AddCommentResponse
import com.sisyphe.gaea.pojo.response.CommentMainInfoResponse
import com.sisyphe.gaea.pojo.response.CommentsOneAnswersListResponse
import com.sisyphe.gaea.pojo.response.CommentsOneDetailListResponse
import com.sisyphe.gaea.pojo.response.CommonResponseX
import com.sisyphe.gaea.pojo.response.GetNumberResponseX
import com.sisyphe.gaea.pojo.response.GetTwoLevelCommentByParentCodeResponse
import com.sisyphe.gaea.provider.CommentsProvider
import kotlinx.coroutines.launch
import javax.inject.Inject

class CommentViewModel @Inject constructor() : ViewModel() {

    @Inject
    lateinit var provider: CommentsProvider

    @Inject
    lateinit var executor: IExecutor

    fun thumbUpComment(request: CommentThumbUpRequest): MutableLiveData<RemoteWrapResponse<SuperResponse>> {
        return MutableLiveData<RemoteWrapResponse<SuperResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(SuperResponse.serializer(), provider.delOrAddFabulousComment(request))
                it.value = response
            }
        }
    }

    fun addComment(request: AddCommentRequest): MutableLiveData<RemoteWrapResponse<AddCommentResponse>> {
        return MutableLiveData<RemoteWrapResponse<AddCommentResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(AddCommentResponse.serializer(), provider.addComment(request))
                it.value = response
            }
        }
    }

    fun getAppCommentMainInfo(refType: Int, refId: String): MutableLiveData<RemoteWrapResponse<CommentMainInfoResponse>> {
        return MutableLiveData<RemoteWrapResponse<CommentMainInfoResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(CommentMainInfoResponse.serializer(), provider.getAppCommentMainInfo(refType, refId))
                it.value = response
            }
        }
    }

    fun _getAppCommentMainInfo(refType: Int, refId: String, tag: String): MutableLiveData<RemoteWrapResponse<CommentMainInfoResponse>> {
        return MutableLiveData<RemoteWrapResponse<CommentMainInfoResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(CommentMainInfoResponse.serializer(), provider.getAppCommentMainInfo(refType, refId))
                it.value = response.apply {
                    response.response?.data?.tag = tag
                }
            }
        }
    }

    fun commentOneDetailListGet(refId: String): MutableLiveData<RemoteWrapResponse<CommentsOneDetailListResponse>> {
        return MutableLiveData<RemoteWrapResponse<CommentsOneDetailListResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(CommentsOneDetailListResponse.serializer(), provider.commentOneDetailListGet(refId))
                it.value = response
            }
        }
    }

    fun getOneLevelCommentPage(params: GetOneLevelCommentPageRequest): MutableLiveData<RemoteWrapResponse<CommentsOneAnswersListResponse>> {
        return MutableLiveData<RemoteWrapResponse<CommentsOneAnswersListResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(CommentsOneAnswersListResponse.serializer(), provider.getOneLevelCommentPage(params))
                it.value = response
            }
        }
    }

    fun _getOneLevelCommentPage(params: GetOneLevelCommentPageRequest, tag: String): MutableLiveData<RemoteWrapResponse<CommentsOneAnswersListResponse>> {
        return MutableLiveData<RemoteWrapResponse<CommentsOneAnswersListResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(CommentsOneAnswersListResponse.serializer(), provider._getOneLevelCommentPage(params))
                it.value = response.apply {
                    response.response?.tag = tag
                }
            }
        }
    }

    fun getTwoLevelCommentByParentCode(params: GetTwoLevelCommentByParentCodeRequest): MutableLiveData<RemoteWrapResponse<GetTwoLevelCommentByParentCodeResponse>> {
        return MutableLiveData<RemoteWrapResponse<GetTwoLevelCommentByParentCodeResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(GetTwoLevelCommentByParentCodeResponse.serializer(), provider.getTwoLevelCommentByParentCode(params))
                it.value = response
            }
        }
    }

    fun delComment(params: CommentDeleteRequest): MutableLiveData<RemoteWrapResponse<SuperResponse>> {
        return MutableLiveData<RemoteWrapResponse<SuperResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(SuperResponse.serializer(), provider.delComment(params))
                it.value = response
            }
        }
    }

    fun commentReport(params: CommentReportRequest): MutableLiveData<RemoteWrapResponse<SuperResponse>> {
        return MutableLiveData<RemoteWrapResponse<SuperResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(SuperResponse.serializer(), provider.commentReport(params))
                it.value = response
            }
        }
    }

    fun getAppMainCommentCount(refType: Int, refId: String): MutableLiveData<RemoteWrapResponse<GetNumberResponseX>> {
        return MutableLiveData<RemoteWrapResponse<GetNumberResponseX>>().also {
            viewModelScope.launch {
                val response = executor.run(GetNumberResponseX.serializer(), provider.getAppMainCommentCount(refType, refId))
                it.value = response
            }
        }
    }

    fun _getAppMainCommentCount(refType: Int, refId: String, tag: String): MutableLiveData<RemoteWrapResponse<GetNumberResponseX>> {
        return MutableLiveData<RemoteWrapResponse<GetNumberResponseX>>().also {
            viewModelScope.launch {
                val response = executor.run(GetNumberResponseX.serializer(), provider.getAppMainCommentCount(refType, refId))
                it.value = response.apply {
                    response.response?.tag = tag
                }
            }
        }
    }

    fun getCommitProhibit(type: String): MutableLiveData<RemoteWrapResponse<CommonResponseX<ContentControlEntity>>> {
        return MutableLiveData<RemoteWrapResponse<CommonResponseX<ContentControlEntity>>>().also {
            viewModelScope.launch {
                val response = executor.run(CommonResponseX.serializer(ContentControlEntity.serializer()), provider.getCommitProhibit(type))
                it.value = response
            }
        }
    }
}