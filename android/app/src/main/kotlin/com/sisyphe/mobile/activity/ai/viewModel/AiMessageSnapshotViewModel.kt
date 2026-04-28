package com.sisyphe.mobile.activity.ai.viewModel

import android.app.Application
import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.viewModelScope
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.viewModel.AiViewModel
import com.google.gson.Gson
import com.sisyphe.authorization.ai.AiNetworkModule
import com.sisyphe.authorization.ai.ChatGPTIntentService
import com.sisyphe.gaea.pojo.mirror.request.AiDeleteHistoryEntity
import com.sisyphe.gaea.pojo.mirror.request.AiRequestHistoryDetailEntity
import com.sisyphe.gaea.pojo.mirror.request.AiRequestHistoryDetailResponse
import com.sisyphe.gaea.pojo.mirror.request.AiRequestHistoryEntity
import com.sisyphe.gaea.pojo.mirror.request.AiRequestHistoryResponse
import com.sisyphe.gaea.pojo.mirror.request.AiRequestHistoryResponse.AiRequestHistoryItem
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AiMessageSnapshotViewModel(application: Application) : AiViewModel(application) {


    private var chatGPTIntentService: ChatGPTIntentService? = null
    var isDefaultShowKeyboard = mutableStateOf(true)

    /**
     * 是否关闭历史记录页
     */
    var isFinishHistoryActivity = mutableStateOf(false)

    /**
     * 是否请求了数据
     */
    var isRequestData = mutableStateOf(false)

    init {
        val aiNetworkModule = AiNetworkModule(application)
        val retrofitIntent = aiNetworkModule.provideRetrofit(false)
        chatGPTIntentService = aiNetworkModule.provideChatGPTIntentService(retrofitIntent)
    }

    val conversationList = mutableStateListOf<AiRequestHistoryItem>()

    /**
     * 得到用户意图
     */
    private var aiIntentResponse: Call<AiRequestHistoryResponse>? = null
    fun getHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            aiIntentResponse = chatGPTIntentService?.getHistory(AiRequestHistoryEntity())
            aiIntentResponse?.let { response ->
                response.enqueue(object : Callback<AiRequestHistoryResponse> {
                    override fun onResponse(
                        call: Call<AiRequestHistoryResponse>,
                        response: Response<AiRequestHistoryResponse>
                    ) {
                        isRequestData.value=true
                        viewModelScope.launch(Dispatchers.IO) {
                            if (response.isSuccessful) {
                                response.body()?.let { aiRequestHistoryResponse ->
                                    val records = aiRequestHistoryResponse.data.records
                                    conversationList.clear()
                                    conversationList.addAll(records)
                                }
                            }
                        }
                    }

                    override fun onFailure(
                        p0: Call<AiRequestHistoryResponse>,
                        p1: Throwable
                    ) {

                    }
                })
            }
        }
    }

    /**
     * 获取历史详情
     */
    private var aiHistoryDetailResponse: Call<AiRequestHistoryDetailResponse>? = null
    fun getHistoryDetail(conversationId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            aiHistoryDetailResponse = chatGPTIntentService?.getHistoryDetail(
                AiRequestHistoryDetailEntity(
                    conversationId = conversationId
                )
            )
            aiHistoryDetailResponse?.let { response ->
                response.enqueue(object : Callback<AiRequestHistoryDetailResponse> {
                    override fun onResponse(
                        call: Call<AiRequestHistoryDetailResponse>,
                        response: Response<AiRequestHistoryDetailResponse>
                    ) {
                        viewModelScope.launch(Dispatchers.IO) {
                            if (response.isSuccessful) {
                                isFinishHistoryActivity.value = true
                                response.body()?.let { aiRequestHistoryDetailResponse ->
                                    val data = aiRequestHistoryDetailResponse.data
                                    val json = Gson().toJson(data)
                                    ARouter
                                        .getInstance()
                                        .build(Router.ActivityScope.aiConversationActivity)
                                        .withBoolean(
                                            CommonConstant.BundleKey.SHOW_AI_HISTORY,
                                            true
                                        )
                                        .withString(CommonConstant.BundleKey.AI_HISTORY_DATA, json) // 传递对象
                                        .navigation()
                                }
                            }
                        }
                    }

                    override fun onFailure(
                        p0: Call<AiRequestHistoryDetailResponse>,
                        p1: Throwable
                    ) {
                        Log.d("onFailure", "onFailure" + p1.message)

                    }
                })
            }
        }
    }

    /**
     * 删除单个历史记录
     */
    var longClickConversationId = mutableStateOf("")
    private var aiDeleteHistoryResponse: Call<SuperResponse>? = null
    fun deleteHistoryDetail() {
        viewModelScope.launch(Dispatchers.IO) {
            aiDeleteHistoryResponse = chatGPTIntentService?.deleteHistory(
                AiDeleteHistoryEntity(
                    conversationId = longClickConversationId.value
                )
            )
            aiDeleteHistoryResponse?.let { response ->
                response.enqueue(object : Callback<SuperResponse> {
                    override fun onResponse(
                        call: Call<SuperResponse>,
                        response: Response<SuperResponse>
                    ) {
                        viewModelScope.launch(Dispatchers.IO) {
                            if (response.isSuccessful) {
                                conversationList.removeIf {
                                    it.conversationId == longClickConversationId.value
                                }
                            }
                        }
                    }

                    override fun onFailure(
                        p0: Call<SuperResponse>,
                        p1: Throwable
                    ) {
                        Log.d("onFailure", "onFailure" + p1.message)

                    }
                })
            }
        }
    }


}
