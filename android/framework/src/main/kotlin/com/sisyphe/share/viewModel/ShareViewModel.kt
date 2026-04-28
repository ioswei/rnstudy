package com.sisyphe.share.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.sisyphe.gaea.exec.IExecutor
import com.sisyphe.gaea.pojo.request.GetOneLevelCommentPageRequest
import com.sisyphe.gaea.pojo.response.CommentsOneAnswersListResponse
import com.sisyphe.gaea.provider.CommentsProvider
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ShareViewModel @Inject constructor() : ViewModel() {

    @Inject
    lateinit var provider: CommentsProvider

    @Inject
    lateinit var executor: IExecutor

    fun getOneLevelCommentPage(params: GetOneLevelCommentPageRequest): MutableLiveData<RemoteWrapResponse<CommentsOneAnswersListResponse>> {
        return MutableLiveData<RemoteWrapResponse<CommentsOneAnswersListResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(CommentsOneAnswersListResponse.serializer(), provider.getOneLevelCommentPage(params))
                it.value = response
            }
        }
    }
}