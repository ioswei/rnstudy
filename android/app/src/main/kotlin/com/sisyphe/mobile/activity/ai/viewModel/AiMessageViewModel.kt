package com.sisyphe.mobile.activity.ai.viewModel

import android.app.Application
import android.util.Log
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.viewModelScope
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.AiViewModel
import com.google.gson.Gson
import com.poseidon.Poseidon
import com.sisyphe.authorization.ai.AiNetworkModule
import com.sisyphe.authorization.ai.ChatGPTIntentService
import com.sisyphe.authorization.ai.ChatGPTStreamService
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.clickTrack
import com.sisyphe.framework.utils.VibratorUtils
import com.sisyphe.gaea.AiSysExceptionResponse
import com.sisyphe.gaea.pojo.mirror.request.AiRequestHistoryDetailResponse.AiRequestHistoryDetailItem
import com.sisyphe.gaea.pojo.request.AiNewRequest
import com.sisyphe.gaea.pojo.request.AiNewRequest.AiNewRequestInput
import com.sisyphe.gaea.pojo.request.AiNewRequest.AiNewRequestInput.AppParamsItem
import com.sisyphe.gaea.pojo.response.AiNewResponse
import com.sisyphe.gaea.pojo.response.CouponResponseX.ListBean
import com.sisyphe.mobile.activity.ai.AiIntentAnalyseManage
import com.sisyphe.mobile.activity.ai.AiLocationManage
import com.sisyphe.mobile.activity.ai.data.AiMessageData
import com.sisyphe.mobile.activity.ai.data.ResponseState
import com.sisyphe.mobile.activity.ai.data.Type
import com.sisyphe.mobile.activity.ai.data.covert
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.jsonInit
import com.troy.Trojan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import okhttp3.ResponseBody
import okio.IOException
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.net.SocketException

open class AiMessageViewModel(application: Application) : AiViewModel(application) {

    private val trojan by lazy { Trojan.getFactory(AiMessageViewModel::class.java) }

    private var chatGPTSteamService: ChatGPTStreamService? = null
    private var chatGPTIntentService: ChatGPTIntentService? = null

    /**
     * 意图管理
     */
    private val aiIntentAnalyseManage: AiIntentAnalyseManage = AiIntentAnalyseManage()

    /**
     * 语音识别结果
     */
    val recognitionResult = mutableStateOf("")

    /**
     * 语音识别波形数值
     */
    private val recognitionEnergy = mutableFloatStateOf(0f)

    /**
     * 整个数据列表
     */
    val messageDataList = mutableStateListOf<AiMessageData>()


    /**
     * 定位数据
     */
    val aiLocationCity = mutableStateOf<AiLocationManage.AiLocationCity?>(null)

    /**
     * 站点code
     */
    var stationCode = ""

    var stationName = ""

    fun setLocationData(aiLocationCity: AiLocationManage.AiLocationCity) {
        this.aiLocationCity.value = aiLocationCity
    }

    /**
     * ：AI、STORE_VISIT_HOME
     */
    var comeFrom = mutableStateOf("AI")

    /**
     * 如果来自门店，则对应的spucode
     */
    var comeFromShopAroundSpuCode: String? = null

    /**
     * 聊天id
     */
    private var lastSessionId = ""
    private var taskId = ""

    var showLoginAnim = mutableStateOf(false)

    /**
     * 更新用户信息
     */
    private fun updateUserMessage(data: String) {
        messageDataList.add(AiMessageData(message = mutableStateOf(data)))
        messageDataList.add(
            AiMessageData(
                isGpt = true,
                message = mutableStateOf(""),
                state = mutableStateOf(ResponseState.LOADING)
            )
        )
    }


    /**
     * 滑动到底部状态标识
     */
    var isScrollToBottom = mutableLongStateOf(0L)

    /**
     * 书本推荐
     */
    var bookRecommendationQuestion = mutableStateListOf(
        "《百年孤独》这本书适合什么年龄段的读者？",
        "有哪些书可以作为《追风筝的人》的替代选择？",
        "推荐一些关于人工智能的非技术类书籍"
    )

    /**
     * 门店推荐
     */
    var storeRecommendationQuestion = mutableStateListOf(
        "《白夜行》这本书在北京的哪些门店有售？",
        "上海的哪家门店可以找到《百年孤独》？",
        "深圳，我可以在哪些门店买到《挪威的森林》？"
    )

    /**
     * ai 消息回复是否完成
     */
    var gptMessageIsDone = mutableStateOf(true)


    fun insertRecognitionResult(recognitionResult: String) {
        this.recognitionResult.value = recognitionResult
    }

    fun updateRecognitionEnergy(recognitionEnergy: Float) {
        this.recognitionEnergy.value = recognitionEnergy
    }

    fun initDefaultData(application: Application) {
        val aiNetworkModule = AiNetworkModule(application)

        val retrofitSteam = aiNetworkModule.provideRetrofit(true)
        chatGPTSteamService = aiNetworkModule.provideChatGPTSteamService(retrofitSteam)

        val retrofitIntent = aiNetworkModule.provideRetrofit(false)
        chatGPTIntentService = aiNetworkModule.provideChatGPTIntentService(retrofitIntent)

    }

    /**
     * 是否隐藏开启定位提示
     */
    val isHideStartLocationAlert = mutableStateOf(false)


    /**
     * 滚动到底部
     * isUserClick 是否用户主动点击
     */
    fun updateToBottom(isUserClick: Boolean = false) {
        if (isUserClick) {
            fingerOnTheScreen.value = false
            isScrollToBottom.value += 1
        } else {
            if (!fingerOnTheScreen.value && isScrollingDown.value) {
                isScrollToBottom.value += 1
            }
        }
    }

    /**
     * 显示用户信息
     */
    fun sendUserMessage(text: String) {
        viewModelScope.launch {
            if (!gptMessageIsDone.value) {
                pauseGpt()
                delay(200)
                gptMessageIsDone.value = true
            }
            fingerOnTheScreen.value = false
            deleteWelcomeData()
            hideLocationAlert()
            loginIntercept {
                if (messageDataList.size == 0) {
                    clickTrack {
                        buildJsonObject {
                            put("Page", "AI助手")
                            put("Component", "AI助手_发起聊天对话")
                        }
                    }
                }
                gptMessageIsDone.value = false
                updateUserMessage(text)
                getNewGtpMessage(text)
                updateToBottom()
            }
        }
    }

    var isShowWelcome = mutableStateOf(true)
    private fun deleteWelcomeData() {
        if (isShowWelcome.value) {
            isShowWelcome.value = false
        }
    }

    private fun hideLocationAlert() {
        if (!isHideStartLocationAlert.value) {
            Poseidon.putBoolean(
                CommonConstant.SpKey.HAS_SHOW_LOCATION_ALERT,
                true
            )
            isHideStartLocationAlert.value = true
        }
    }


    /**
     * 登录拦截
     */
    private fun loginIntercept(clickBlock: (() -> Unit)) {
        if (LoginJumpUtils.isLoginJump(getApplication(), false)) {
            messageDataList.removeIf { it.messageType == Type.EXCEPTION }
            clickBlock.invoke()
        } else {
            val hasLoginView = messageDataList.any { it.messageType == Type.LOGIN }
            if (!hasLoginView) {
                val aiMessageData = AiMessageData(
                    isGpt = true,
                    message = mutableStateOf(""),
                    messageType = Type.LOGIN,
                    state = mutableStateOf(ResponseState.IDLE),
                )
                //登录拦截
                messageDataList.add(aiMessageData)
            } else {
                //显示动画
                showLoginAnim.value = true
                viewModelScope.launch {
                    delay(500)
                    showLoginAnim.value = false
                }
            }
        }
    }


    fun pauseGpt() {
        aiStreamResponse?.cancel()
    }

    /**
     * 显示失败信息
     * 移除gpt回复的状态信息,修改为系统异常模块
     */
    private fun showGptFailure(data: String) {
        viewModelScope.launch(Dispatchers.Main) {
            messageDataList.removeLast()
            messageDataList.add(
                AiMessageData(
                    message = mutableStateOf(data),
                    messageType = Type.EXCEPTION,
                    isGpt = true
                )
            )
        }
    }

    /**
     * 中断提示
     */
    private fun showInterruptFailure() {
        viewModelScope.launch(Dispatchers.Main) {
            messageDataList.removeLast()
            messageDataList.add(
                AiMessageData(
                    message = mutableStateOf(""),
                    messageType = Type.INTERRUPT_ANSWER,
                    isGpt = true
                )
            )
        }
    }

    /**
     * 直接掉西西弗本地的gpt聊天
     */
    private fun getNewGtpMessage(text: String) {
        gptMessageIsDone.value = false
        val aiMessageData = AiMessageData(
            isGpt = true,
            message = mutableStateOf(""),
            messageType = Type.NEW_VERSION,
            state = mutableStateOf(ResponseState.LOADING),
        )
        messageDataList[messageDataList.lastIndex] = aiMessageData
        viewModelScope.launch(Dispatchers.IO) {

            var sceneCode = when (comeFrom.value) {
                "AI" -> {
                    "01"
                }
                "STORE_VISIT_HOME" -> {
                    "02"
                }
                else -> {
                    "03"
                }
            }
            aiStreamResponse = chatGPTSteamService?.sendNewMessage(
                AiNewRequest(
                    query = text,
                    conversation_id = lastSessionId,
                    inputs = AiNewRequestInput(
                        cityAddressName = aiLocationCity.value?.cityName ?: "",
                        glatitude = aiLocationCity.value?.latitude,
                        glongitude = aiLocationCity.value?.longitude,
                        siteCode = stationCode,
                        siteName = stationName,
                        appParams = AppParamsItem(
                            sceneCode = sceneCode,
                            sku_code = comeFromShopAroundSpuCode
                        )
                    )
                )
            )
            aiStreamResponse?.let { response ->
                response.enqueue(object : Callback<ResponseBody> {
                    override fun onResponse(
                        call: Call<ResponseBody>,
                        response: Response<ResponseBody>
                    ) {
                        viewModelScope.launch(Dispatchers.IO) {
                            aiMessageData.state.value = ResponseState.RESPONDING
                            val gptStreamMessage = aiMessageData.message
                            VibratorUtils.triggerHaptic(
                                getApplication(),
                                VibratorUtils.FeedbackLevel.MEDIUM
                            )
                            if (response.isSuccessful) {
                                response.body()?.let { responseBody ->
                                    val inputStream = responseBody.byteStream()
                                    val reader = inputStream.bufferedReader()
                                    try {
                                        reader.forEachLine { line ->
                                            if (call.isCanceled) {
                                                return@forEachLine
                                            }
                                            appendNewData(line, gptStreamMessage)
                                        }
                                    } catch (e: Exception) {
                                        Log.d("Exception", "Exception=" + e.message)
                                        if (e is SocketException) {
                                            //本地中断会触发此SocketException，网络中断会走onFailure
                                            gptMessageIsDone.value = true
                                        } else {
                                            gptMessageIsDone.value = true
                                            showGptFailure("")
                                        }
                                    } finally {
                                        gptMessageIsDone.value = true
                                        VibratorUtils.triggerHaptic(
                                            getApplication(),
                                            VibratorUtils.FeedbackLevel.MEDIUM
                                        )
                                    }
                                }
                            } else {
                                gptMessageIsDone.value = true
                                showGptFailure("")
                            }
                        }
                    }

                    override fun onFailure(p0: Call<ResponseBody>, p1: Throwable) {
                        gptMessageIsDone.value = true
                        if (p1 is IOException) {
                            showInterruptFailure()
                        } else {
                            showGptFailure("")
                        }
                    }
                })
            }
        }
    }


    /**
     * 恢复历史数据
     */
    fun getHistoryData(aiRequestHistoryDetailItem: List<AiRequestHistoryDetailItem>? = null) {
        deleteWelcomeData()
        aiRequestHistoryDetailItem?.let {
            aiRequestHistoryDetailItem.forEach {

                //历史记录
                val aiMessageData = AiMessageData(message = mutableStateOf(""))

                if (it.messageType != "USER") {
                    aiMessageData.isGpt = true
                    aiMessageData.messageType = Type.NEW_VERSION
                } else {
                    aiMessageData.isGpt = false
                    aiMessageData.messageType = Type.AI
                }

                val messageContentList = it.messageContentList
                val gson = Gson()
                // 遍历 messageContentList 并解析每个字符串
                messageContentList?.forEach { messageContentListItem ->
                    // 将 JSON 字符串解析为 MessageContent 对象

                    val jsonString = messageContentListItem.messageContent
                    val messageContent = gson.fromJson(jsonString, AiNewResponse::class.java)

                    val conversationId = messageContent.conversation_id
                    if (conversationId.isNotBlank()) {
                        lastSessionId = conversationId
                    }

                    if (messageContent.event == "message") {
                        //回复消息
                        aiMessageData.message = mutableStateOf(messageContent.answer ?: "")
                    } else {
                        val type = messageContent.type
                        //卡片信息
                        if (type == "CARD") {

                            //数据转换，把后端转的数据封装成可观察的数据
                            val payload = messageContent.payload

                            //商品信息
                            payload?.info?.goodsInfo?.let { goodInfo ->
                                aiMessageData.goodsInfo.value = goodInfo
                            }

                            //当前站点信息
                            payload?.info?.currentStation?.let { currentStation ->
                                aiMessageData.currentStation.value = currentStation
                            }

                            //其他门店有库存
                            payload?.info?.otherStation?.let { otherStation ->
                                otherStation.forEach { station ->
                                    aiMessageData.otherStation.add(station.covert())
                                }
                            }

                            //卡片列表信息
                            payload?.info?.cardList?.let { cardList ->
                                cardList.forEach { card ->
                                    aiMessageData.cardList.add(card)
                                }
                            }

                            payload?.info?.message?.let { message ->
                                aiMessageData.cardListTopMessage = message
                            }

                            //有库存的门店数量
                            aiMessageData.inStockStationQuantity = payload?.info?.inStockStationQuantity ?: 0

                            //卡片id
                            aiMessageData.cardID.value = payload?.cardID ?: ""

                        } else if (type == "APP_FUNCTION") {
                            val desc = arrayListOf(messageContent.payload?.desc ?: "")
                            aiIntentAnalyseManage.intentFunctionAnalyse(
                                data = desc,
                                toAddMessageDataList = { data ->
                                    aiMessageData.messageType = data.messageType
                                    aiMessageData.function = data.function
                                    aiMessageData.state.value = ResponseState.IDLE
                                    gptMessageIsDone.value = true
                                },
                                toSetNormMessage = {},
                                originText = messageContent.payload?.desc ?: ""
                            )
                        }

                        //卡片消息
                        aiMessageData.payload = messageContent.payload
                    }
                }
                messageDataList.add(aiMessageData)

            }
        }
    }


    /**
     * 请求gpt消息
     */
    private var aiStreamResponse: Call<ResponseBody>? = null

    /**
     * 重试数据请求
     */
    fun retrySendMessage() {
        //最后一条重试ui
        val last = messageDataList.size - 1
        //用户发送ui
        val text = messageDataList[last - 1].message
        //removeRange 不包含最后一条，所以需要加1
        messageDataList.removeRange(last - 1, last + 1)
        //重新执行发送逻辑
        sendUserMessage(text.value)
    }

    /**
     * 对外提供获取本地方法（如我的二维码，我的积分）
     */
    fun getLocalFunction(data: ArrayList<String>) {
        loginIntercept {
            viewModelScope.launch {
                if (!gptMessageIsDone.value) {
                    pauseGpt()
                    delay(200)
                    gptMessageIsDone.value = true
                }
                fingerOnTheScreen.value = false
                deleteWelcomeData()
                aiIntentAnalyseManage.intentFunctionAnalyse(data, toAddMessageDataList = {
                    messageDataList.add(it)
                    deleteWelcomeData()
                }, toSetNormMessage = {}, "")
            }
        }
    }

    fun deleteMessage(position: Int) {
        messageDataList.removeAt(position)
    }


    private var lastIsThought = false
    private fun appendNewData(responseBody: String, gptStreamMessage: MutableState<String>) {
        if (responseBody.contains("data:{")) {

            val data = responseBody.replace("data:", "")
            val messageData = jsonInit().decodeFromString<AiNewResponse>(data)

            val event = messageData.event
            lastIsThought = event == "agent_thought_message"

            when (event) {

                //思考过程
                "agent_thought_message" -> {
                    messageDataList[messageDataList.lastIndex].thoughtData.value = messageData.thought ?: ""
                    val payload = messageData.payload
                    if (payload?.lastThought == true) {
                        messageDataList[messageDataList.lastIndex].lastIsThought.value = 1
                    } else {
                        messageDataList[messageDataList.lastIndex].lastIsThought.value = 0
                    }
                }

                //消息内容
                "message" -> {
                    gptStreamMessage.value += messageData.answer
                }

                //本地功能
                "struct_message" -> {
                    val type = messageData.type

                    //卡片信息
                    if (type == "CARD") {

                        //数据转换，把后端转的数据封装成可观察的数据
                        val payload = messageData.payload

                        //商品信息
                        payload?.info?.goodsInfo?.let {
                            messageDataList[messageDataList.lastIndex].goodsInfo.value = it
                        }

                        //当前站点信息
                        payload?.info?.currentStation?.let {
                            messageDataList[messageDataList.lastIndex].currentStation.value = it
                        }

                        //其他门店有库存
                        payload?.info?.otherStation?.let {
                            it.forEach { station ->
                                messageDataList[messageDataList.lastIndex].otherStation.add(station.covert())
                            }
                        }

                        //卡片列表信息
                        payload?.info?.cardList?.let {
                            it.forEach { card ->
                                messageDataList[messageDataList.lastIndex].cardList.add(card)
                            }
                        }

                        payload?.info?.message?.let {
                            messageDataList[messageDataList.lastIndex].cardListTopMessage = it
                        }


                        //有库存的门店数量
                        messageDataList[messageDataList.lastIndex].inStockStationQuantity =
                            payload?.info?.inStockStationQuantity ?: 0


                        //卡片id
                        messageDataList[messageDataList.lastIndex].cardID.value =
                            payload?.cardID ?: ""

                    } else if (type == "APP_FUNCTION") {
                        val desc = arrayListOf(messageData.payload?.desc ?: "")
                        aiIntentAnalyseManage.intentFunctionAnalyse(
                            data = desc,
                            toAddMessageDataList = { aiMessageData ->
                                messageDataList[messageDataList.lastIndex] = aiMessageData
                                messageDataList[messageDataList.lastIndex].state.value =
                                    ResponseState.IDLE
                                gptMessageIsDone.value = true
                            },
                            toSetNormMessage = {},
                            originText = messageData.payload?.desc ?: ""
                        )
                    }
                }

                //结束
                "message_end" -> {
                    messageDataList[messageDataList.lastIndex].state.value = ResponseState.IDLE
                    gptMessageIsDone.value = true
                    lastSessionId = messageData.conversation_id
                    taskId = messageData.task_id ?: ""
                    messageDataList[messageDataList.lastIndex].taskId = messageData.task_id ?: ""
                    messageDataList[messageDataList.lastIndex].conversationId = messageData.conversation_id
                }

                //出现错误
                "error" -> {
                    showGptFailure(messageData.message ?: "系统异常")
                }
            }
            updateToBottom()
        } else {
            //敏感词过滤
            try {
                val messageData = jsonInit().decodeFromString<AiSysExceptionResponse>(responseBody)
                if (messageData.code == "501") {
                    showGptFailure(messageData.message)
                } else {
                    showGptFailure("系统异常")
                }
            } catch (e: Exception) {
                Log.d("exception", e.message.toString())
            }
        }
    }

    /**
     * 输入框样式 0 文案输入和 1 按住说话 2 松开发送 3 放手取消
     */
    var inputType: MutableState<Int> = mutableStateOf(0)

    /**
     * 获取搜索结果
     */
    val searchByKeysForAiTag: MediatorLiveData<Unit> = MediatorLiveData<Unit>().apply {
        addSource(
            searchByKeysForAiOfLiveData
        ) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {
                    trojan.warn("${response.errorResponse?.errorMessage}")
                }

                is RemoteWrapResponse.Success -> {
                    val tracker = response.response?.tracker ?: "0"
                    val position = tracker.toInt()
                    response.response?.data?.let {
                        val originData = it
                        val targetData = messageDataList[position].aiSearchByKeysItem
                        originData.searchResult.forEach { item ->
                            targetData.value.searchResult.add(item)
                        }

                        originData.recommendResult.forEach { item ->
                            targetData.value.recommendResult.add(item)
                        }

                        messageDataList[position].aiSearchByKeysItem = targetData
                        updateToBottom()
                    }
                }
            }
        }
    }

    val searchProductListTag = MediatorLiveData<Unit>().apply {
        addSource(searchProductListOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    val tracker = response.response?.tracker ?: "0"
                    val searchResult = response.response?.data?.searchResult
                    val recommendResult = response.response?.data?.recommendResult ?: arrayListOf()
                    if (true == searchResult?.isNotEmpty()) {
                        searchResult.first().apply {
                            if (messageDataList.isNotEmpty()) {
                                messageDataList[tracker.toInt()].aiSearchProductEntity.value = this
                                messageDataList[tracker.toInt()].dataIsInLoading.value = false
                                updateToBottom()
                            }
                        }
                    } else {
                        if (messageDataList.isNotEmpty()) {
                            messageDataList[tracker.toInt()].aiSearchProductRecommendEntityList.addAll(
                                recommendResult
                            )
                            messageDataList[tracker.toInt()].dataIsInLoading.value = false
                            updateToBottom()
                        }
                    }
                }
            }
        }
    }

    /**
     * 会员码数据
     */
    val getDynamicQRCodeForComposeTag = MediatorLiveData<Unit>().apply {
        addSource(getDynamicQRCodeOfLiveData) { response ->
            val tracker = response.response?.tracker ?: "0"
            val position = tracker.toInt()
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    val data = response.response?.data
                    messageDataList[position].membershipCode.value.userCode.value =
                        data?.userCode ?: ""
                    messageDataList[position].membershipCode.value.rightsPackagesName =
                        data?.rightsPackagesName ?: ""
                    messageDataList[position].membershipCode.value.type = data?.type ?: 0
                }
            }
        }
    }

    /**
     * 基础信息
     */
    val userBasicInfoTag = MediatorLiveData<Unit>().apply {
        addSource(getUserBasicInfoOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    val tracker = response.response?.tracker ?: "0"
                    messageDataList[tracker.toInt()].userBasicEntity.value =
                        response.response?.data
                    updateToBottom()
                }
            }
        }
    }

    /**
     * 优惠券数据请求
     */
    val storeCouponTag = MediatorLiveData<Unit>().apply {
        addSource(couponListOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    val tracker = response.response?.tracker ?: "0"
                    val storeCouponCode = mutableStateListOf<ListBean>()
                    response.response?.data?.records?.let {
                        it.forEach { listBean ->
                            storeCouponCode.add(listBean)
                        }
                    }
                    messageDataList[tracker.toInt()].couponListBean.addAll(storeCouponCode)
                    updateToBottom()
                }
            }
        }
    }

    /**
     * 手指是否在屏幕上
     */
    var fingerOnTheScreen = mutableStateOf(false)

    /**
     * 当前是否正在向下滑
     */
    var isScrollingDown = mutableStateOf(false)


}