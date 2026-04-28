package com.sisyphe.mobile.activity.shop_around.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.viewModelScope
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.ShopAroundViewModel
import com.sisyphe.gaea.pojo.request.ShopAroundDiscountRequest
import com.sisyphe.gaea.pojo.response.ShopAroundDetailQueryResponse
import com.sisyphe.gaea.pojo.response.ShopAroundDiscountsResponse.ShopAroundExclusiveBean
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 本店优惠
 */
open class ShopAroundDiscountsViewModel(application: Application) : ShopAroundViewModel(application) {

    var imageUrl = mutableStateOf("")

    //0 最新 1最热 2价格
    var nowChooseTabIndex = mutableIntStateOf(-1)

    var tabBarOriginList = mutableStateListOf(ShopAroundExclusiveBean())

    var tabBarList = mutableStateListOf("")

    var listData = mutableStateListOf<ShopAroundDetailQueryResponse.ShopAroundDetailQueryEntity.ConditionActivityEntity>()
    var nowChooseCategoryCode = mutableStateOf("")

    /**
     * 顶部tab选中位置
     */
    val nowChooseTabIndexData = mutableIntStateOf(-1)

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

    val orderDirectionData = mutableStateOf("ASC")

    val orderFieldData = mutableStateOf("LATEST")

    var stationCode: String = ""

    var isShowWaitDialog = mutableStateOf(false)


    /**
     * 刷新列表数据
     */
    fun refreshData() {
        nowChoosePageIndexData = 1
        isListCanLoadMore.value = true

        getStoreActivityPageForCompose(
            ShopAroundDiscountRequest(
                pageNum = 1,
                stationCode = stationCode,
                marketingCategory = nowChooseCategoryCode.value
            )
        )
    }


    fun loadMoreData() {
        nowChoosePageIndexData += 1
        getStoreActivityPageForCompose(
            ShopAroundDiscountRequest(
                pageNum = nowChoosePageIndexData,
                stationCode = stationCode,
                marketingCategory = nowChooseCategoryCode.value
            )
        )
    }


    /**
     * 分类
     */
    val getToreMarketingCategoryListTag = MediatorLiveData<Unit>().apply {
        addSource(getToreMarketingCategoryListOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {

                }

                is RemoteWrapResponse.Success -> {
                    response.response?.data?.let {
                        tabBarList.clear()
                        tabBarOriginList.clear()
                        tabBarOriginList.addAll(it.toList())
                        it.forEach {
                            tabBarList.add(it.marketingCategoryName)
                        }
                    }

                    //设置默认初始值
                    nowChooseTabIndexData.value = 0
                    nowChooseCategoryCode.value = tabBarOriginList[0].marketingCategory ?: ""
                }
            }
        }
    }


    /**
     * 请求列表数据
     */
    val getStoreActivityPageTag = MediatorLiveData<Unit>().apply {
        addSource(getStoreActivityPageOfLiveData) { response ->
            isShowWaitDialog.value = false
            when (response) {
                is RemoteWrapResponse.Error -> {

                }

                is RemoteWrapResponse.Success -> {
                    response.response?.data?.records?.let {
                        if (nowChoosePageIndexData == 1) {
                            listData.clear()
                        }

                        if (it.size < 10) {
                            isListCanLoadMore.value = false
                        }

                        listData.addAll(it.toList())
                    }
                }
            }
        }
    }

    /**
     * 重置优惠查询
     */
    val getRechargeDiscountTag = MediatorLiveData<Unit>().apply {
        addSource(getRechargeDiscountOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {

                }

                is RemoteWrapResponse.Success -> {
                    response.response?.data?.let {
                        imageUrl.value = it.imgUrl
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