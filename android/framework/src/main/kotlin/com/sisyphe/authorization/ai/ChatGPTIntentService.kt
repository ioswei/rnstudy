
package com.sisyphe.authorization.ai

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.mirror.request.AiDeleteHistoryEntity
import com.sisyphe.gaea.pojo.mirror.request.AiRequestHistoryDetailEntity
import com.sisyphe.gaea.pojo.mirror.request.AiRequestHistoryDetailResponse
import com.sisyphe.gaea.pojo.mirror.request.AiRequestHistoryEntity
import com.sisyphe.gaea.pojo.mirror.request.AiRequestHistoryResponse
import com.sisyphe.gaea.pojo.order.response.AiIntentDataResponse
import com.sisyphe.gaea.pojo.order.response.AiIntentQuestionDataResponse
import com.sisyphe.gaea.pojo.request.AiIntentRequest
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface ChatGPTIntentService {

    @POST("ai/call")
    fun getUserIntent(@Body request: AiIntentRequest): Call<AiIntentDataResponse>
    
//    @POST("ai/call")
//    fun getConversationSummary(@Body request: AiIntentRequest): Call<AiSummaryDataResponse>

    /**
     * 请求历史记录
     */
    @POST("history/page")
    fun getHistory(@Body request: AiRequestHistoryEntity): Call<AiRequestHistoryResponse>

    //删除历史记录
    @POST("history/delete")
    fun deleteHistory(@Body request: AiDeleteHistoryEntity): Call<SuperResponse>


    /**
     * 请求历史记录详情
     */
    @POST("history/detail")
    fun getHistoryDetail(@Body request: AiRequestHistoryDetailEntity): Call<AiRequestHistoryDetailResponse>


    @POST("ai/call")
    fun getDefaultQuest(@Body request: AiIntentRequest): Call<AiIntentQuestionDataResponse>


}
