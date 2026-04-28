package com.sisyphe.mobile.activity.ai

import androidx.compose.runtime.mutableStateOf
import com.sisyphe.gaea.pojo.order.response.AiIntentDataResponse
import com.sisyphe.mobile.activity.ai.data.AiMessageData
import com.sisyphe.mobile.activity.ai.data.AiMessageDataFunction
import com.sisyphe.mobile.activity.ai.data.FunctionType
import com.sisyphe.mobile.activity.ai.data.ResponseState
import com.sisyphe.mobile.activity.ai.data.Type
import com.sisyphe.mobile.activity.ai.function.extractBookNames

class AiIntentAnalyseManage {

    /**
     * 通过意图执行用户需要进行的步骤
     */
    fun intentAnalyse(
        data: AiIntentDataResponse.AiIntentOutput.AiIntentText,
        originText: String,
        toGetGtpMessage: (data: String, aiMessageData: AiMessageData) -> Unit,
        toAddMessageDataList: (aiMessageData: AiMessageData) -> Unit,
        toSetNormMessage: (originText: String) -> Unit,
    ) {
        val subject = data.subject

        when {

            subject.contains("搜索作者") -> {
                val aiMessageData = AiMessageData(
                    isGpt = true,
                    message = mutableStateOf(""),
                    messageType = Type.SEARCH_AUTHOR,
                    intentData = data,
                    state = mutableStateOf(ResponseState.LOADING),
                )
                if (data.authors.isNotEmpty()) {
                    toGetGtpMessage.invoke("介绍这个作者： ${data.authors[0]}", aiMessageData)
                } else {
                    toGetGtpMessage.invoke(originText, aiMessageData)
                }
            }

            subject.contains("搜索图书") -> {
                val books = data.books
                if (books.size == 0) {
                    val bookNames = extractBookNames(data.thought)
                    books.addAll(bookNames)
                }

                val aiMessageData = AiMessageData(
                    isGpt = true,
                    message = mutableStateOf(""),
                    messageType = Type.SEARCH_BOOK,
                    intentData = data,
                    state = mutableStateOf(ResponseState.LOADING),
                )
                if (books.isNotEmpty()) {
                    toGetGtpMessage.invoke("介绍这本书： ${books[0]}。不用再推荐其他书了。", aiMessageData)
                } else {
                    toGetGtpMessage.invoke(originText, aiMessageData)
                }
            }

            subject.contains("图书推荐") -> {
                val aiMessageData = AiMessageData(
                    isGpt = true,
                    message = mutableStateOf(""),
                    messageType = Type.RECOMMENDED_BOOK,
                    intentData = data,
                    state = mutableStateOf(ResponseState.LOADING),
                )
                toGetGtpMessage.invoke(originText, aiMessageData)
            }

            subject.contains("门店找书") -> {
                if (data.books.isNotEmpty()) {
                    val aiMessageData = AiMessageData(
                        isGpt = true,
                        message = mutableStateOf(""),
                        messageType = Type.INDOOR_SEARCH,
                        intentData = data,
                        state = mutableStateOf(ResponseState.LOADING),
                    )
                    toAddMessageDataList.invoke(aiMessageData)
                } else {
                    toSetNormMessage.invoke(originText)
                }
            }

            subject.contains("门店库存") -> {
                if (data.books.isNotEmpty()) {
                    val aiMessageData = AiMessageData(
                        isGpt = true,
                        message = mutableStateOf(""),
                        messageType = Type.STORE_INVENTORY,
                        intentData = data,
                        state = mutableStateOf(ResponseState.LOADING),
                    )
                    toAddMessageDataList.invoke(aiMessageData)
                } else {
                    toSetNormMessage.invoke(originText)
                }
            }

            subject.contains("App功能") -> {
                intentFunctionAnalyse(
                    data = data.functions,
                    toAddMessageDataList = toAddMessageDataList,
                    toSetNormMessage = toSetNormMessage,
                    originText = originText
                )
            }


            subject.contains("售后相关") -> {
                val aiMessageData = AiMessageData(
                    isGpt = true,
                    message = mutableStateOf("\uD83D\uDCAC 如有其他疑问，欢迎[联系客服](sisyphe://v1/framework/customerService)，我们会尽快为您解答。"),
                    messageType = Type.AI,
                    state = mutableStateOf(ResponseState.IDLE),
                )
                toAddMessageDataList.invoke(aiMessageData)
            }


            //模型问题 临时增加测试
            subject.contains("订单") -> {
                val aiMessageData = AiMessageData(
                    isGpt = true,
                    message = mutableStateOf(""),
                    messageType = Type.FUNCTION,
                    function = AiMessageDataFunction(isType = FunctionType.ORDER),
                    state = mutableStateOf(ResponseState.LOADING),
                )

                toAddMessageDataList.invoke(aiMessageData)
            }


            else -> {
                toSetNormMessage.invoke(originText)
            }
        }
    }

    /**
     * 获取本地方法
     */
    fun intentFunctionAnalyse(
        data: ArrayList<String>,
        toAddMessageDataList: (aiMessageData: AiMessageData) -> Unit,
        toSetNormMessage: (originText: String) -> Unit,
        originText: String,
    ) {
        val target = data[0]
        if (target.isBlank()) {
            toSetNormMessage.invoke(originText)
            return
        }
        when {
            target.contains("会员码") -> {
                val userMessageData = AiMessageData(
                    isGpt = false,
                    message = mutableStateOf("会员码"),
                    state = mutableStateOf(ResponseState.IDLE),
                )
                val aiMessageData = AiMessageData(
                    isGpt = true,
                    message = mutableStateOf(""),
                    messageType = Type.FUNCTION,
                    function = AiMessageDataFunction(isType = FunctionType.MEMBERSHIP_CODE),
                    state = mutableStateOf(ResponseState.IDLE),
                )
                toAddMessageDataList.invoke(userMessageData)
                toAddMessageDataList.invoke(aiMessageData)
            }

            target.contains("积分") -> {
                val userMessageData = AiMessageData(
                    isGpt = false,
                    message = mutableStateOf("积分"),
                    state = mutableStateOf(ResponseState.IDLE),
                )
                val aiMessageData = AiMessageData(
                    isGpt = true,
                    message = mutableStateOf(""),
                    messageType = Type.FUNCTION,
                    function = AiMessageDataFunction(isType = FunctionType.INTEGRAL),
                    state = mutableStateOf(ResponseState.IDLE),
                )
                toAddMessageDataList.invoke(userMessageData)
                toAddMessageDataList.invoke(aiMessageData)
            }

            target.contains("订单") -> {
                val userMessageData = AiMessageData(
                    isGpt = false,
                    message = mutableStateOf("订单"),
                    state = mutableStateOf(ResponseState.IDLE),
                )
                val aiMessageData = AiMessageData(
                    isGpt = true,
                    message = mutableStateOf(""),
                    messageType = Type.FUNCTION,
                    function = AiMessageDataFunction(isType = FunctionType.ORDER),
                    state = mutableStateOf(ResponseState.IDLE),
                )
                toAddMessageDataList.invoke(userMessageData)
                toAddMessageDataList.invoke(aiMessageData)
            }


            target.contains("卡包") -> {
                val userMessageData = AiMessageData(
                    isGpt = false,
                    message = mutableStateOf("卡包"),
                    state = mutableStateOf(ResponseState.IDLE),
                )
                val aiMessageData = AiMessageData(
                    isGpt = true,
                    message = mutableStateOf(""),
                    messageType = Type.FUNCTION,
                    function = AiMessageDataFunction(isType = FunctionType.CARD_BAG),
                    state = mutableStateOf(ResponseState.IDLE),
                )
                toAddMessageDataList.invoke(userMessageData)
                toAddMessageDataList.invoke(aiMessageData)
            }


            target.contains("优惠券") -> {
                val userMessageData = AiMessageData(
                    isGpt = false,
                    message = mutableStateOf("优惠券"),
                    state = mutableStateOf(ResponseState.IDLE),
                )
                val aiMessageData = AiMessageData(
                    isGpt = true,
                    message = mutableStateOf(""),
                    messageType = Type.FUNCTION,
                    function = AiMessageDataFunction(isType = FunctionType.COUPON),
                    state = mutableStateOf(ResponseState.IDLE),
                )
                toAddMessageDataList.invoke(userMessageData)
                toAddMessageDataList.invoke(aiMessageData)
            }


            else -> {
                toSetNormMessage.invoke(originText)
            }
        }
    }
}

