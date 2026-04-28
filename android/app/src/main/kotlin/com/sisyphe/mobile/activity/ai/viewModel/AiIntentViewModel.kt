package com.sisyphe.mobile.activity.ai.viewModel

import android.app.Application
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.viewModelScope
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.AiViewModel
import com.sisyphe.gaea.pojo.mirror.request.AiLBSResponse.AiLBSEntity
import com.sisyphe.gaea.pojo.response.AiDynamicQuestionResponse
import com.sisyphe.gaea.pojo.response.NearByShopResponse.NearByShopInfo
import com.sisyphe.mobile.activity.ai.AiLocationManage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

/**
 * 非主列表的数据
 */
open class AiIntentViewModel(application: Application) : AiViewModel(application) {

    /**
     * 底部弹框类型  0 门店选择 1是举报
     */
    var isShowBottomSheetType = mutableStateOf(0)
    var isShowBottomSheet = mutableStateOf(false)

    /**
     * ：AI、STORE_VISIT
     */
    var comeFrom = mutableStateOf("AI")
    var comeFromShopAroundSpuCode = ""

    /**
     * 输入框alert
     */
    var isShowInputHint = "阅读相关的都可以问我..."

    /**
     * 定位状态
     */
    var isLocationSuccess: MutableState<Boolean> = mutableStateOf(false)

    /**
     * 权限状态
     */
    var isLocationPermissionSuccess: MutableState<Boolean> = mutableStateOf(false)

    /**
     * 附近门店列表
     */
    val storeList = mutableStateListOf<AiLBSEntity>()

    /**
     * 弹窗选择门店位置
     */
    val selectedStoreIndex = mutableIntStateOf(-1)

    /**
     * 显示全局加载框
     */
    val isShowAwaitDialog = mutableStateOf(true)

    /**
     * 当前是否正在显示二维码
     */
    val isShowMemberShipCode = mutableStateOf(false)

    val membershipCodeContainerHeight = mutableIntStateOf(0)

    /**
     * 开启定位view位置信息
     */
    val startLocationViewPositionX = mutableStateOf(0f)


    fun hideAwaitDialog() {
        viewModelScope.launch {
            delay(100)
            isShowAwaitDialog.value = false
        }
    }

    /**
     * 修改选中的门店
     */
    fun updateSelectedStoreIndex(selectedStoreIndex: Int) {
        this.selectedStoreIndex.intValue = selectedStoreIndex
        if (storeList.isNotEmpty() && selectedStoreIndex in 0..storeList.lastIndex) {
            this.storeList.filter { it.isSelected }.forEach { it.isSelected = false }
            this.storeList[selectedStoreIndex].isSelected = true
        }
    }

    /**
     * 定位数据
     */
    val aiLocationCity = mutableStateOf<AiLocationManage.AiLocationCity?>(null)

    fun setLocationData(aiLocationCity: AiLocationManage.AiLocationCity) {
        this.aiLocationCity.value = aiLocationCity
    }

    /**
     * 是否已经获取到定位权限
     */
    var hasGetLocationPermission = mutableStateOf(false)

    /**
     * 推荐门店
     */
    var recommendAiLBSEntity = AiLBSEntity()

    /**
     * 获取最近的门店信息
     */
    val aiLocationCityTag = MediatorLiveData<Unit>().apply {
        addSource(requestLBSInfoOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    val mirrorList = response.response?.data ?: arrayListOf()

                    if (mirrorList.isNotEmpty()) {
                        this@AiIntentViewModel.storeList.clear()

                        if (mirrorList.size > 1) {
                            val hasMirror = mirrorList[1]
                            //如果当前位置小于10公里
                            if (hasMirror.distance < 10) {
                                updateRecommendAiLBSEntity(hasMirror)
                            } else {
                                updateRecommendAiLBSEntity(mirrorList[0])
                            }
                        } else {
                            updateRecommendAiLBSEntity(mirrorList[0])
                        }
                        this@AiIntentViewModel.storeList.addAll(mirrorList)
                    }
                }
            }
        }
    }


    /**
     * 组装推荐门店数据
     */
    private fun updateRecommendAiLBSEntity(aiLBSEntity: AiLBSEntity) {
        recommendAiLBSEntity.isSelected = aiLBSEntity.isSelected
        recommendAiLBSEntity.stationCode = aiLBSEntity.stationCode
        recommendAiLBSEntity.addressDetail = aiLBSEntity.addressDetail
        recommendAiLBSEntity.showName = aiLBSEntity.showName
        recommendAiLBSEntity.distance = aiLBSEntity.distance
    }


    /**
     * 默认问题
     */
    private var defaultQuestionAllData: List<List<AiDynamicQuestionResponse.DefaultQuestionItem>> =
        arrayListOf()

    val defaultQuestionItemList =
        mutableStateListOf<AiDynamicQuestionResponse.DefaultQuestionItem>()

    private var nowDefaultPosition = 0

    fun updateDefaultQuestionItemList() {
        defaultQuestionItemList.clear()
        if (defaultQuestionAllData.isNotEmpty()) {
            if (defaultQuestionAllData.size > nowDefaultPosition) {
                defaultQuestionAllData[nowDefaultPosition].forEach { item ->
                    val defaultQuestionItem = AiDynamicQuestionResponse.DefaultQuestionItem()
                    defaultQuestionItem.group = item.group
                    defaultQuestionItem.problemType = item.problemType
                    defaultQuestionItem.problem = item.problem
                    defaultQuestionItemList.add(defaultQuestionItem)
                }
                nowDefaultPosition += 1
            } else {
                defaultQuestionAllData[0].forEach { item ->
                    val defaultQuestionItem = AiDynamicQuestionResponse.DefaultQuestionItem()
                    defaultQuestionItem.group = item.group
                    defaultQuestionItem.problemType = item.problemType
                    defaultQuestionItem.problem = item.problem
                    defaultQuestionItemList.add(defaultQuestionItem)
                }
                nowDefaultPosition = 1
            }
        }
    }

    /**
     * 获取默认消息
     */
    val aiDefaultDynamicQuestionTag = MediatorLiveData<Unit>().apply {
        addSource(requestDynamicProblemQuestionOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    response.response?.data?.let {
                        this@AiIntentViewModel.defaultQuestionAllData = it
                        updateDefaultQuestionItemList()

                    }
                    hideAwaitDialog()
                }
            }
        }
    }


    /**
     * 获取默认消息
     */
    val aiDefaultDynamicQuestionStoreVisitTag = MediatorLiveData<Unit>().apply {
        addSource(requestDynamicProblemQuestionStoreVisitOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    response.response?.data?.let {
                        this@AiIntentViewModel.defaultQuestionAllData = it
                        updateDefaultQuestionItemList()

                    }
                    hideAwaitDialog()
                }
            }
        }
    }


    /**
     * 获取默认消息,支持Spucode
     */
    val requestDynamicProblemQueryTag = MediatorLiveData<Unit>().apply {
        addSource(requestDynamicProblemQueryOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    response.response?.data?.let {
                        this@AiIntentViewModel.defaultQuestionAllData = it
                        updateDefaultQuestionItemList()

                    }
                    hideAwaitDialog()
                }
            }
        }
    }


    /***
     * 是否触发滚动到底部
     */
    var isScrollToBottom = mutableStateOf(false)

    /***
     * 是否触发滚动到底部
     */
    var isScrollNoAnimToBottom = mutableLongStateOf(0L)

    /**
     * 是否是用户主动触发滚动到底部
     * 用户主动点击按钮，直接隐藏滚动到底部按钮
     */
    var isUserClickScrollToBottom = mutableStateOf(false)

    /**
     * 底部输入框意样式类型
     */
    var inputClickType = mutableStateOf(0)

    /**
     * 是否弹出删除，举报弹出宽
     */
    var isShowChatCoverCompose: MutableState<ShowChatCoverData> =
        mutableStateOf(ShowChatCoverData())


    /**
     * 举报弹出层数据
     */
    @Serializable
    data class ShowChatCoverData(
        var isShowChatCoverCompose: MutableState<Boolean> = mutableStateOf(false),
        var position: MutableState<Int> = mutableStateOf(0),
        var positionX: Float = 0f,
        var positionY: Float = 0f,
        var isGpt: Boolean = true,
        var originText: String = ""
    )

    /**
     * 其他门店列表弹窗
     */
    val isOtherStoreListDialogVisible = mutableStateOf(false)

    fun showOtherStoreListDialog() {
        isOtherStoreListDialogVisible.value = true
    }

    fun hideOtherStoreListDialog() {
        isOtherStoreListDialogVisible.value = false
    }

    /**
     * 其他门店列表数据
     */
    val targetProductSpuCode = mutableStateOf("")
    fun insertTargetProductSpuCode(spuCode: String) {
        this.targetProductSpuCode.value = spuCode
    }


    val otherStoreList = mutableStateListOf<NearByShopInfo>()

    fun updateOtherStoreList(data: List<NearByShopInfo>) {
        otherStoreList.clear()
        otherStoreList.addAll(data)
    }

    /**
     * 隐藏键盘标识
     */
    var isHideKeyBord = mutableStateOf(false)

    /**
     * 是否默认打开键盘
     */
    var isOpenKeyBord = mutableStateOf(false)

    /**
     * 当前举报类型
     */
    var isReportType = mutableStateOf(0)

    /**
     * 举报消息
     */
    var reportMessage = mutableStateOf("")

    /**
     * 清楚举报消息
     */
    fun cleanReportMessage() {
        isReportType.value = 0
        reportMessage.value = ""
    }

    /**
     * 当前lazyColum 是否滑动在屏幕底部
     */
    var isAtBottom = mutableStateOf(false)


}