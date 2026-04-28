package com.sisyphe.mobile.activity.shop_around.viewmodel

import android.app.Application
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.viewModelScope
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.ShopAroundViewModel
import com.sisyphe.gaea.pojo.request.ShopAroundActivitySearchRequest
import com.sisyphe.gaea.pojo.response.ShopAroundDetailQueryResponse
import com.sisyphe.gaea.pojo.response.ShopAroundResponse
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 本店优惠
 */
open class ShopAroundSearchViewModel(application: Application) : ShopAroundViewModel(application) {

    var searchTitle: MutableState<String> = mutableStateOf("")

    var conditionActivityTopEntity: ShopAroundDetailQueryResponse.ShopAroundDetailQueryEntity.ConditionActivityEntity? = null

    //0 最新 1最热 2价格
    var nowChooseTabIndex = mutableIntStateOf(0)

    /**
     * 价格  0 升序 1 倒序 2 默认
     */
    val nowChooseTabSortData = mutableIntStateOf(0)


    var tabBarList = mutableStateListOf("")

    var listData = mutableStateListOf<ShopAroundResponse.LocalShopAroundEntity>()


    var isListCanLoadMore = mutableStateOf(true)

    /**
     * 当前是正在刷新
     */
    var inRefreshing = mutableStateOf(false)

    /**
     * 当前正在上拉加载更多
     */
    var inLoadMore = mutableStateOf(false)

    /**
     * 分页数量
     */
    private var nowChoosePageIndexData = 1

    val orderDirection = mutableStateOf("DESC")

    val orderField = mutableStateOf("LATEST")

    var stationCode: String = ""

    var hasRequestData = mutableStateOf(false)

    //主动关闭键盘
    var closeKeyBord = mutableStateOf(false)

    var isShowWaitDialog = mutableStateOf(false)

    /**
     * 刷新列表数据
     */
    fun refreshData() {
        nowChoosePageIndexData = 1
        isListCanLoadMore.value = true

        getActivityProductPageForCompose(
            ShopAroundActivitySearchRequest(
                activityCode = conditionActivityTopEntity?.activityCode ?: "",
                pageNum = 1,
                stationCode = stationCode,
                orderDirection = orderDirection.value,
                orderField = orderField.value,
                keyword = searchTitle.value
            )
        )
    }


    fun loadMoreData() {
        nowChoosePageIndexData += 1
        getActivityProductPageForCompose(
            ShopAroundActivitySearchRequest(
                activityCode = conditionActivityTopEntity?.activityCode ?: "",
                pageNum = nowChoosePageIndexData,
                stationCode = stationCode,
                orderDirection = orderDirection.value,
                orderField = orderField.value,
                keyword = searchTitle.value
            )
        )
    }


    /**
     * 请求列表数据
     */
    val getActivityProductPageTag = MediatorLiveData<Unit>().apply {
        addSource(getActivityProductPageOfLiveData) { response ->
            isShowWaitDialog.value = false
            when (response) {
                is RemoteWrapResponse.Error -> {
                    hasRequestData.value = true
                }

                is RemoteWrapResponse.Success -> {
                    hasRequestData.value = true
                    response.response?.data?.records?.let {

                        if (it.size < 10) {
                            isListCanLoadMore.value = false
                        }

                        if (nowChoosePageIndexData == 1) {
                            listData.clear()
                            val copyList = mutableStateListOf<ShopAroundResponse.LocalShopAroundEntity>()
                            it.forEach {
                                val localShopAroundEntity = ShopAroundResponse.LocalShopAroundEntity()
                                localShopAroundEntity.spuType = it.spuType
                                localShopAroundEntity.appImageUrl = it.appImageUrl
                                localShopAroundEntity.author = it.author
                                localShopAroundEntity.pressName = it.pressName
                                localShopAroundEntity.collected.value = it.collected
                                localShopAroundEntity.label = it.label
                                localShopAroundEntity.labelType = it.labelType
                                localShopAroundEntity.marketingActivityList = it.marketingActivityList
                                localShopAroundEntity.salePrice = it.salePrice
                                localShopAroundEntity.spuCode = it.spuCode
                                localShopAroundEntity.storeLocation = it.storeLocation
                                localShopAroundEntity.title = it.title
                                copyList.add(localShopAroundEntity)
                            }
                            listData.addAll(copyList)
                        } else {
                            it.forEach {
                                val localShopAroundEntity = ShopAroundResponse.LocalShopAroundEntity()
                                localShopAroundEntity.spuType = it.spuType
                                localShopAroundEntity.appImageUrl = it.appImageUrl
                                localShopAroundEntity.author = it.author
                                localShopAroundEntity.pressName = it.pressName
                                localShopAroundEntity.collected.value = it.collected
                                localShopAroundEntity.label = it.label
                                localShopAroundEntity.labelType = it.labelType
                                localShopAroundEntity.marketingActivityList = it.marketingActivityList
                                localShopAroundEntity.salePrice = it.salePrice
                                localShopAroundEntity.spuCode = it.spuCode
                                localShopAroundEntity.storeLocation = it.storeLocation
                                localShopAroundEntity.title = it.title
                                listData.add(localShopAroundEntity)
                            }
                        }
                    }
                }
            }
        }
    }


    val nowCount = mutableStateOf(0L)

    // 启动全局计时器
    fun startGlobalTimer() {
        viewModelScope.launch {
            while (true) {
                delay(1000) // 每秒更新一次
                nowCount.value += 1
            }
        }
    }


}