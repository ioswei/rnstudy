package com.sisyphe.mobile.activity.shop_around.viewmodel

import android.app.Application
import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.viewModelScope
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.ShopAroundViewModel
import com.sisyphe.gaea.pojo.request.ShopAroundDetailTagCodeRequest
import com.sisyphe.gaea.pojo.request.ShopAroundRecommendRequest
import com.sisyphe.gaea.pojo.response.ShopAroundBookTagResponse
import com.sisyphe.gaea.pojo.response.ShopAroundChildrenRecommendListResponse.ShopAroundChildrenRecommendListItem.childrenRecommendListItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class ShopAroundAiRecommendationViewModel(
    application: Application,
) : ShopAroundViewModel(application) {

    val messageDataList = mutableStateListOf<ShopAroundBookTagResponse.LocalShopAroundBookTagItem>()

    //除了lottie动画的总时长
    private val showWholeAnimDuration = 450L

    //是否显示lottie展示动画
    val isShowTransitionLottieAnim = mutableStateOf(false)

    //显示整个动画
    val isShowWholeTransitionAnim = mutableStateOf(false)

    //显示卡片滚动动画
    var isShowCardScrollAnim = mutableStateOf(false)

    //显示卡片滚动动画
    var isShowSetting = mutableStateOf(false)

    var isShowTabBar = mutableStateOf(true)

    //当前是否是黑色主题
    var isBlackTheme = mutableStateOf(false)
    var nowChooseTabBarIndex = mutableIntStateOf(0)
    var stationCode = ""
    var isShowSettingPage = false

    //儿童精选
    val childrenRecommendList = mutableStateListOf<childrenRecommendListItem>()

    //精选新书
    val curatedRecommendList = mutableStateListOf<childrenRecommendListItem>()

    var hasRequestData = mutableStateOf(false)

    //是否请求过标签
    var hasRequestBookTag = mutableStateOf(false)

    var isShowWaitDialog = mutableStateOf(false)

    var isRefreshData = mutableStateOf(false)

    /**
     * 是否保存了标签
     */
    var isSavaTagData = mutableStateOf(false)

    var rcmndId: String? = null

    var rcmndReqId: String? = null

    /**
     * lottie 无论如何都要显示2s
     */
    private var showBgAnimStartTime = 0L

    /**
     * 瀑布流lottie 动画
     */
    private var lottieShowDuration = 2000L

    /**
     * 重置viewpager
     */
    var isResetViewpager = mutableStateOf(false)


    /**
     * 保存标签数据
     */
    fun saveTagData(context: Context) {

        //如果打卡设置什么都没点击，则不在请求数据，直接关闭

        val alertTitle = findFirstInvalidItem()

        if (alertTitle.isNotBlank()) {
            Toast.makeText(context, "你还未选择$alertTitle", Toast.LENGTH_SHORT).show()
            return
        }
        isSavaTagData.value = true
        isShowSetting.value = false
        hasRequestData.value = false
        isBlackTheme.value = false

        val saveList = arrayListOf("")
        saveList.clear()
        messageDataList.forEach { messageDataItem ->
            //首层是不会有选中事件的，全是标题
            if (messageDataItem.checked.value) {
                saveList.add(messageDataItem.code)
            }

            messageDataItem.children.forEach { childrenItem ->
                if (childrenItem.checked.value) {
                    saveList.add(childrenItem.code)

                    childrenItem.children.forEach { threeItem ->
                        if (threeItem.checked.value) {
                            saveList.add(threeItem.code)
                        }


                        threeItem.children.forEach { fourItem ->
                            if (fourItem.checked.value) {
                                saveList.add(fourItem.code)
                            }
                        }
                    }
                }
            }
        }
        saveBookTagQueryForCompose(ShopAroundDetailTagCodeRequest(saveList))
    }


    /**
     * 首次请求数据以及保持设置数据后或者换一批才会执行动画
     */
    fun startShowAnim() {
        isShowTransitionLottieAnim.value = true
        isShowWholeTransitionAnim.value = true
        showBgAnimStartTime = System.currentTimeMillis()
    }


    fun refreshData() {
        //重置顶部tabbar选中位置的值
        nowChooseTabBarIndex.value = 0
        //重置ShopAroundTabBar选中位置
        isRefreshData.value = true
        //viewpager原生view重置
        isResetViewpager.value = true
        childrenRecommendList.clear()
        curatedRecommendList.clear()
        //开启动画
        startShowAnim()
        //请求推荐信息
        getBookRecommendForCompose(ShopAroundRecommendRequest(stationCode))
    }


    /**
     * 分类
     */
    val getBookTagQueryTag = MediatorLiveData<Unit>().apply {
        addSource(getBookTagQueryOfLiveData) { response ->
            hasRequestBookTag.value = true
            if (isShowSettingPage) {
                isShowWaitDialog.value = false
            }
            when (response) {
                is RemoteWrapResponse.Error -> {

                }

                is RemoteWrapResponse.Success -> {
                    response.response?.data?.let {
                        messageDataList.clear()
                        it.forEach { parent ->
                            val localShopAroundBookTagItem = ShopAroundBookTagResponse.LocalShopAroundBookTagItem()
                            localShopAroundBookTagItem.code = parent.code


                            //第二层
                            val childrenList =
                                arrayListOf<ShopAroundBookTagResponse.LocalShopAroundBookTagItem.LocalShopAroundBookChildrenItem>()
                            parent.children?.forEach { children ->
                                val localChildren =
                                    ShopAroundBookTagResponse.LocalShopAroundBookTagItem.LocalShopAroundBookChildrenItem()
                                localChildren.code = children.code
                                localChildren.checked.value = children.checked
                                localChildren.title.value = children.title
                                localChildren.minSelectionCount = children.minSelectionCount
                                localChildren.maxSelectionCount = children.maxSelectionCount

                                //嵌套数据
                                val childrenCList =
                                    arrayListOf<ShopAroundBookTagResponse.LocalShopAroundBookTagItem.LocalShopAroundBookChildrenItem>()
                                children.children?.forEach { childrenItem ->
                                    val item =
                                        ShopAroundBookTagResponse.LocalShopAroundBookTagItem.LocalShopAroundBookChildrenItem()
                                    item.code = childrenItem.code
                                    item.checked.value = childrenItem.checked
                                    item.title.value = childrenItem.title
                                    item.minSelectionCount = childrenItem.minSelectionCount
                                    item.maxSelectionCount = childrenItem.maxSelectionCount

                                    val threeChildrenList =
                                        arrayListOf<ShopAroundBookTagResponse.LocalShopAroundBookTagItem.LocalShopAroundBookChildrenItem>()
                                    //第三层
                                    childrenItem.children?.forEach { threeChildren ->
                                        val item =
                                            ShopAroundBookTagResponse.LocalShopAroundBookTagItem.LocalShopAroundBookChildrenItem()
                                        item.code = threeChildren.code
                                        item.checked.value = threeChildren.checked
                                        item.title.value = threeChildren.title
                                        item.minSelectionCount = threeChildren.minSelectionCount
                                        item.maxSelectionCount = threeChildren.maxSelectionCount
                                        threeChildrenList.add(item)
                                    }
                                    //第三层
                                    item.children.addAll(threeChildrenList)
                                    childrenCList.add(item)
                                }

                                //第二层
                                localChildren.children.addAll(childrenCList)
                                childrenList.add(localChildren)
                            }

                            //第一层
                            localShopAroundBookTagItem.title.value = parent.title
                            localShopAroundBookTagItem.children.addAll(childrenList)
                            localShopAroundBookTagItem.checked.value = parent.checked
                            localShopAroundBookTagItem.minSelectionCount = parent.minSelectionCount
                            localShopAroundBookTagItem.maxSelectionCount = parent.maxSelectionCount
                            messageDataList.add(localShopAroundBookTagItem)
                        }
                    }
                }
            }
        }
    }


    /**
     * 数据保存
     */
    val saveBookTagQueryTag = MediatorLiveData<Unit>().apply {
        addSource(saveBookTagQueryOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {
                }

                is RemoteWrapResponse.Success -> {
                    refreshData()
                }
            }
        }
    }


    /**
     * 获取推荐卡片列表
     */
    val getBookRecommendTag = MediatorLiveData<Unit>().apply {
        addSource(getBookRecommendOfLiveData) { response ->
            isShowWaitDialog.value = false
            when (response) {
                is RemoteWrapResponse.Error -> {
                    hasRequestData.value = true
                    isShowTransitionLottieAnim.value = false
                    isShowWholeTransitionAnim.value = false
                }

                is RemoteWrapResponse.Success -> {
                    nowChooseTabBarIndex.value = 0
                    hasRequestData.value = true
                    response.response?.data?.let {
                        rcmndId = it.rcmndId
                        rcmndReqId = it.rcmndReqId
                        childrenRecommendList.clear()
                        curatedRecommendList.clear()
                        childrenRecommendList.addAll(it.childrenRcmndResult.rcmndBookList)
                        curatedRecommendList.addAll(it.curatedRcmndResult.rcmndBookList)
                    }

                    val nowSystemTime = System.currentTimeMillis()
                    val difference = nowSystemTime - showBgAnimStartTime
                    if (difference < lottieShowDuration) {
                        viewModelScope.launch {
                            withContext(Dispatchers.IO) {
                                delay(lottieShowDuration - difference)
                                isShowCardScrollAnim.value = true
                                isShowTransitionLottieAnim.value = false
                                closeWholeTransitionAnim()
                            }
                        }
                    } else {
                        isShowCardScrollAnim.value = true
                        isShowTransitionLottieAnim.value = false
                        closeWholeTransitionAnim()
                    }
                }
            }
        }
    }


    val setUninterestedTag = MediatorLiveData<Unit>().apply {
        addSource(setUninterestedOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {

                }

                is RemoteWrapResponse.Success -> {

                }
            }
        }
    }


    /**
     * 逛店收藏
     */
    val getCollectFromStoreTag = MediatorLiveData<Unit>().apply {
        addSource(getCollectFromStoreOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {

                }

                is RemoteWrapResponse.Success -> {

                }
            }
        }
    }

    /**
     * 取消收藏
     */
    val getCancelCollectFromStoreTag = MediatorLiveData<Unit>().apply {
        addSource(getCancelCollectFromStoreOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {

                }

                is RemoteWrapResponse.Success -> {

                }
            }
        }
    }

    /**
     * 卡片动画总时长设置
     */
    private fun closeWholeTransitionAnim() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                delay(showWholeAnimDuration)
                isShowCardScrollAnim.value = false
                isShowWholeTransitionAnim.value = false
            }
        }
    }

    private fun findFirstInvalidItem(): String {
        for (item in messageDataList) {
            // 检查当前项是否为不满足条件的父项

            if (item.minSelectionCount > 0 && item.children.size > 0) {
                val falseCount = item.children.count { it.checked.value }
                if (falseCount < item.minSelectionCount) {
                    return item.title.value
                }
            }

            // 递归检查子项（如果有）
            val childResult = item.children.let { findFirstInvalidItem2(it.toList()) }
            if (childResult.isNotBlank()) {
                return childResult
            }

        }
        return ""
    }


    private fun findFirstInvalidItem2(items: List<ShopAroundBookTagResponse.LocalShopAroundBookTagItem.LocalShopAroundBookChildrenItem>): String {
        for (item in items) {
            // 检查当前项是否为不满足条件的父项

            if (item.minSelectionCount > 0 && item.children.size > 0) {
                val falseCount = item.children.count { it.checked.value }
                if (falseCount < item.minSelectionCount) {
                    return item.title.value
                }
            }


            if (item.checked.value) {
                // 递归检查子项（如果有）
                val childResult = item.children.let { findFirstInvalidItem2(it.toList()) }
                if (childResult.isNotBlank()) {
                    return childResult
                }
            }


        }
        return ""
    }
}
