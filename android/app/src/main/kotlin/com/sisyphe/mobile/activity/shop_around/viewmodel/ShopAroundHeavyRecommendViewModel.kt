package com.sisyphe.mobile.activity.shop_around.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.MediatorLiveData
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.ShopAroundViewModel
import com.sisyphe.gaea.pojo.request.ShopAroundRequest
import com.sisyphe.gaea.pojo.request.ShopAroundSaveTabRequest
import com.sisyphe.gaea.pojo.response.ShopAroundExclusiveResponse
import com.sisyphe.gaea.pojo.response.ShopAroundResponse
import com.sisyphe.mobile.activity.shop_around.ShopAroundCollectEvent

/**
 * 重磅推荐  独家定制  主推商品
 * 通用viewmodel
 */
open class ShopAroundHeavyRecommendViewModel(application: Application) : ShopAroundViewModel(application) {

    /**
     * 顶部tabBar位置
     */
    var nowChooseTabBarIndex = mutableIntStateOf(0)
    var sourceFrom = 0

    val isShowWaitDialogList = listOf(
        mutableStateOf(false),
        mutableStateOf(false),
        mutableStateOf(false)
    )


    /**
     * 顶部副tabBar位置
     */
    val nowChooseSubTabBarIndexData = listOf(
        mutableIntStateOf(-1),
        mutableIntStateOf(-1),
        mutableIntStateOf(-1)
    )


    /**
     * 是否已请求副标题数据,防止重复请求，只针对独家和主推
     */
    val hasRequestSubTitleData = listOf(
        mutableStateOf(false),
        mutableStateOf(false),
        mutableStateOf(false)
    )


    var nowChooseTabIndex = mutableIntStateOf(-1)

    /**
     * 顶部tab选中位置  最新最热价格
     * 0 最新 1最热 2价格
     */
    val nowChooseTabIndexData = listOf(
        mutableIntStateOf(-1),
        mutableIntStateOf(-1),
        mutableIntStateOf(-1)
    )


    /**
     * 0 升序
     * 1 倒序
     * 2 默认
     */
    val nowChooseTabSortData = listOf(
        mutableIntStateOf(0),
        mutableIntStateOf(0),
        mutableIntStateOf(0)
    )


    /**
     * 底部数据
     */
    val shopAroundListsData = listOf(
        mutableStateListOf<ShopAroundResponse.LocalShopAroundEntity>(),
        mutableStateListOf(),
        mutableStateListOf()
    )

    /**
     * 是否已经请求到数据
     */
    val hasRequestData = listOf(
        mutableStateOf(false),
        mutableStateOf(false),
        mutableStateOf(false)
    )

    val isListCanLoadMoreData = listOf(
        mutableStateOf(true),
        mutableStateOf(true),
        mutableStateOf(true)
    )


    /**
     * 当前是正在刷新
     */
    var inRefreshing = mutableStateOf(false)
    val inRefreshingData = listOf(
        mutableStateOf(false),
        mutableStateOf(false),
        mutableStateOf(false)
    )


    /**
     * 当前正在上拉加载更多
     */
    var inLoadMore = mutableStateOf(false)
    val inLoadMoreData = listOf(
        mutableStateOf(false),
        mutableStateOf(false),
        mutableStateOf(false)
    )


    /**
     * 分页数量
     */
    private val nowChoosePageIndexData = mutableListOf(
        1,
        1,
        1
    )


    //horizontal 位置
    var currentHorizontalNum = 0
    val subTabListData = listOf(
        mutableStateListOf<String>(),
        mutableStateListOf(),
        mutableStateListOf()
    )

    val subTabOriginListData = listOf(
        mutableListOf(ShopAroundExclusiveResponse.ShopAroundExclusiveBean()),
        mutableListOf(ShopAroundExclusiveResponse.ShopAroundExclusiveBean()),
        mutableListOf(ShopAroundExclusiveResponse.ShopAroundExclusiveBean())
    )


    var orderDirection: String = "ASC"

    val orderDirectionData = mutableListOf(
        "ASC",
        "ASC",
        "ASC"
    )


    var orderField: String = "LATEST"
    val orderFieldData = mutableListOf(
        "LATEST",
        "LATEST",
        "LATEST"
    )


    var stationCode: String = ""

    val categoryCodeData = mutableListOf(
        null,
        "",
        ""
    )


    /**
     * 全部  ：不传
     * 推石定制 TWINSTONE
     * 独家渠道 EXCLUSIVE_CHANNEL
     */
    var exclusiveTypeData = arrayOf(
        mutableStateOf(null),
        mutableStateOf("TWINSTONE"),
        mutableStateOf("EXCLUSIVE_CHANNEL")
    )


    /**
     * 主推商品顶部选择
     */
    var mainPromotedTypeData = arrayOf(
        mutableStateOf("NEW"),
        mutableStateOf("SELL_WELL"),
    )

    fun setShopAroundCollectEvent(shopAroundCollectEvent: ShopAroundCollectEvent) {
        val isCollect = shopAroundCollectEvent.isCollect
        val spuCode = shopAroundCollectEvent.spuCode
        shopAroundListsData[currentHorizontalNum].find {
            it.spuCode == spuCode
        }?.collected?.value = isCollect


    }


    /**
     * 刷新列表数据
     */
    fun refreshData(horizontalNum: Int) {
        nowChoosePageIndexData[horizontalNum] = 1
        isListCanLoadMoreData[horizontalNum].value = true
        when (sourceFrom) {
            0 -> {
                doGetHeavyRecommendPageListForCompose(
                    tracker = horizontalNum.toString(),
                    ShopAroundRequest(
                        pageNum = 1,
                        orderDirection = orderDirectionData[horizontalNum],
                        orderField = orderFieldData[horizontalNum],
                        stationCode = stationCode,
                        categoryCode = categoryCodeData[horizontalNum],
                        exclusiveType = exclusiveTypeData[horizontalNum].value
                    )
                )
            }

            1 -> {
                doGetExclusiveRecommendPageListForCompose(
                    tracker = horizontalNum.toString(),
                    ShopAroundRequest(
                        pageNum = 1,
                        orderDirection = orderDirectionData[horizontalNum],
                        orderField = orderFieldData[horizontalNum],
                        stationCode = stationCode,
                        categoryCode = categoryCodeData[horizontalNum],
                        exclusiveType = exclusiveTypeData[horizontalNum].value
                    )
                )
            }

            else -> {
                doGetMainPromotedPageListForCompose(
                    tracker = horizontalNum.toString(),
                    ShopAroundRequest(
                        pageNum = 1,
                        orderDirection = orderDirectionData[horizontalNum],
                        orderField = orderFieldData[horizontalNum],
                        stationCode = stationCode,
                        categoryCode = categoryCodeData[horizontalNum],
                        exclusiveType = null,
                        mainPromotedType = mainPromotedTypeData[horizontalNum].value
                    )
                )
            }
        }
    }


    fun loadMoreData() {
        nowChoosePageIndexData[currentHorizontalNum] += 1


        when (sourceFrom) {
            0 -> {
                doGetHeavyRecommendPageListForCompose(
                    tracker = currentHorizontalNum.toString(),
                    ShopAroundRequest(
                        pageNum = nowChoosePageIndexData[currentHorizontalNum],
                        orderDirection = orderDirectionData[currentHorizontalNum],
                        orderField = orderFieldData[currentHorizontalNum],
                        stationCode = stationCode,
                        categoryCode = categoryCodeData[currentHorizontalNum],
                        exclusiveType = exclusiveTypeData[currentHorizontalNum].value
                    )
                )
            }

            1 -> {
                doGetExclusiveRecommendPageListForCompose(
                    tracker = currentHorizontalNum.toString(),
                    ShopAroundRequest(
                        pageNum = nowChoosePageIndexData[currentHorizontalNum],
                        orderDirection = orderDirectionData[currentHorizontalNum],
                        orderField = orderFieldData[currentHorizontalNum],
                        stationCode = stationCode,
                        categoryCode = categoryCodeData[currentHorizontalNum],
                        exclusiveType = exclusiveTypeData[currentHorizontalNum].value
                    )
                )
            }

            else -> {
                doGetMainPromotedPageListForCompose(
                    tracker = currentHorizontalNum.toString(),
                    ShopAroundRequest(
                        pageNum = nowChoosePageIndexData[currentHorizontalNum],
                        orderDirection = orderDirectionData[currentHorizontalNum],
                        orderField = orderFieldData[currentHorizontalNum],
                        stationCode = stationCode,
                        categoryCode = categoryCodeData[currentHorizontalNum],
                        exclusiveType = null,
                        mainPromotedType = mainPromotedTypeData[currentHorizontalNum].value
                    )
                )
            }
        }
    }

    val nowSaveSubTabListData: ArrayList<String> = arrayListOf()
    fun upDateSaveSubTabListData() {
        nowSaveSubTabListData.clear()
        subTabListData[currentHorizontalNum].forEachIndexed { index, data ->
            if (index != 0) {
                nowSaveSubTabListData.add(data)
            }
        }
    }

    /**
     * 设置保存数据
     */
    private var nowChangeSaveSubTabListData: List<String> = arrayListOf()
    private var hasSetSaveData = false
    fun setSaveSubTabListData(saveSubTabListData: List<String>) {
        nowChangeSaveSubTabListData = saveSubTabListData
        hasSetSaveData = true
    }

    /**
     * 保存拖拽后的数据，
     * 纠正拖拽后的数据
     */
    fun saveSubTabListData() {
        if (hasSetSaveData) {
            hasSetSaveData = false

            //上次选中的tabBar位置
            val lastChooseTabBarIndex = nowChooseSubTabBarIndexData[currentHorizontalNum]
            val bean = subTabOriginListData[currentHorizontalNum]
            val lastChooseItemName = bean[lastChooseTabBarIndex.value].categoryName


            // 浅拷贝
            val copiedList: MutableList<String?> = nowChangeSaveSubTabListData.toMutableList()
            copiedList.add(0, null)


            // 创建参考列表中 name 到索引的映射
            val nameIndexMap = copiedList.withIndex().associate { it.value to it.index }
            val subTabOriginListData = subTabOriginListData[currentHorizontalNum]

            // 根据参考列表的顺序对目标列表进行排序
            subTabOriginListData.sortBy { nameIndexMap[it.categoryName] }
            val targetSubTabListData = subTabListData[currentHorizontalNum]
            targetSubTabListData.sortBy { nameIndexMap[it] }


            //保存数据
            val saveData: ArrayList<String?> = arrayListOf()
            subTabOriginListData.forEach {
                it.categoryCode?.let {
                    if (it.isNotBlank()) {
                        saveData.add(it)
                    }
                }
            }

            doGetCategorySortSaveForCompose(
                ShopAroundSaveTabRequest(
                    stationCode = stationCode,
                    categoryCodeList = saveData
                )
            )

            val nowIndex = targetSubTabListData.indexOf(lastChooseItemName) // 返回 1
            nowChooseSubTabBarIndexData[currentHorizontalNum].value = nowIndex

            refreshData(currentHorizontalNum)
        }
    }


    /**
     * 请求重磅列表页
     */
    val doGetHeavyRecommendPageListTag = MediatorLiveData<Unit>().apply {
        addSource(doGetHeavyRecommendPageListOfLiveData) { response ->
            isShowWaitDialogList[currentHorizontalNum].value = false
            when (response) {
                is RemoteWrapResponse.Error -> {
                    hasRequestData[currentHorizontalNum].value = true
                    if (!inRefreshingData[currentHorizontalNum].value) {
                        inRefreshingData[currentHorizontalNum].value = true
                    }

                    if (!inLoadMoreData[currentHorizontalNum].value) {
                        inLoadMoreData[currentHorizontalNum].value = true
                    }
                }

                is RemoteWrapResponse.Success -> {
                    hasRequestData[currentHorizontalNum].value = true



                    if (!inRefreshingData[currentHorizontalNum].value) {
                        inRefreshingData[currentHorizontalNum].value = true
                    }

                    if (!inLoadMoreData[currentHorizontalNum].value) {
                        inLoadMoreData[currentHorizontalNum].value = true
                    }

                    response.response?.data?.records?.let {

                        if (it.size < 10) {
                            isListCanLoadMoreData[currentHorizontalNum].value = false
                        }

                        if (nowChoosePageIndexData[currentHorizontalNum] == 1) {
                            shopAroundListsData[currentHorizontalNum].clear()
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
                            shopAroundListsData[currentHorizontalNum].addAll(copyList)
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
                                shopAroundListsData[currentHorizontalNum].add(localShopAroundEntity)
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * 请求独家列表页
     */
    val doGetExclusiveRecommendPageListTag = MediatorLiveData<Unit>().apply {
        addSource(doGetExclusiveRecommendPageListOfLiveData) { response ->
            val tracker = response.response?.tracker ?: "0"
            val position = tracker.toInt()
            isShowWaitDialogList[currentHorizontalNum].value = false
            when (response) {

                is RemoteWrapResponse.Error -> {
                    hasRequestData[position].value = true
                    if (!inRefreshingData[position].value) {
                        inRefreshingData[position].value = true
                    }

                    if (!inLoadMoreData[position].value) {
                        inLoadMoreData[position].value = true
                    }
                }

                is RemoteWrapResponse.Success -> {
                    hasRequestData[position].value = true

                    if (!inRefreshingData[position].value) {
                        inRefreshingData[position].value = true
                    }

                    if (!inLoadMoreData[position].value) {
                        inLoadMoreData[position].value = true
                    }

                    response.response?.data?.records?.let {

                        if (it.size < 10) {
                            isListCanLoadMoreData[position].value = false
                        }

                        if (nowChoosePageIndexData[position] == 1) {
                            shopAroundListsData[position].clear()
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
                            shopAroundListsData[position].addAll(copyList)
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
                                shopAroundListsData[position].add(localShopAroundEntity)
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * 主推商品list
     */
    val doGetMainPromotedPageListTag = MediatorLiveData<Unit>().apply {
        addSource(doGetMainPromotedPageListOfLiveData) { response ->
            val tracker = response.response?.tracker ?: "0"
            val position = tracker.toInt()
            isShowWaitDialogList[currentHorizontalNum].value = false
            when (response) {
                is RemoteWrapResponse.Error -> {
                    hasRequestData[position].value = true
                    if (!inRefreshingData[position].value) {
                        inRefreshingData[position].value = true
                    }

                    if (!inLoadMoreData[position].value) {
                        inLoadMoreData[position].value = true
                    }
                }

                is RemoteWrapResponse.Success -> {
                    hasRequestData[position].value = true
                    response.response?.data?.records?.let {
                        if (!inRefreshingData[position].value) {
                            inRefreshingData[position].value = true
                        }

                        if (!inLoadMoreData[position].value) {
                            inLoadMoreData[position].value = true
                        }

                        response.response?.data?.records?.let {

                            if (it.size < 10) {
                                isListCanLoadMoreData[position].value = false
                            }

                            if (nowChoosePageIndexData[position] == 1) {
                                shopAroundListsData[position].clear()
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
                                shopAroundListsData[position].addAll(copyList)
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
                                    shopAroundListsData[position].add(localShopAroundEntity)
                                }
                            }
                        }
                    }
                }
            }
        }
    }


    /**
     * 请求独家tab
     */
    val doExclusiveRecommendCategoryTabTag = MediatorLiveData<Unit>().apply {
        addSource(doExclusiveRecommendCategoryTabOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {

                }

                is RemoteWrapResponse.Success -> {
                    val tracker = response.response?.tracker ?: "0"
                    val position = tracker.toInt()
                    hasRequestSubTitleData[position].value = true
                    response.response?.data?.let {
                        subTabListData[position].clear()
                        subTabOriginListData[position].clear()
                        subTabOriginListData[position].addAll(it)
                        it.forEach {
                            subTabListData[position].add(it.categoryName)
                        }
                        //设置默认选中
                        nowChooseSubTabBarIndexData[position].value = 0
                    }
                }
            }
        }
    }

    /**
     * 请求主推分类Tab
     */
    val doMainPromotedCategoryTabTag = MediatorLiveData<Unit>().apply {
        addSource(doMainPromotedCategoryTabOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {

                }

                is RemoteWrapResponse.Success -> {
                    val tracker = response.response?.tracker ?: "0"
                    val position = tracker.toInt()
                    hasRequestSubTitleData[position].value = true
                    response.response?.data?.let {
                        subTabListData[position].clear()
                        subTabOriginListData[position].clear()
                        subTabOriginListData[position].addAll(it)
                        it.forEach {
                            subTabListData[position].add(it.categoryName)
                        }
                        nowChooseSubTabBarIndexData[position].value = 0
                    }

                }
            }
        }
    }


    /**
     * 分类保存
     */
    val doGetCategorySortSaveTag = MediatorLiveData<Unit>().apply {
        addSource(doGetCategorySortSaveOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {

                }

                is RemoteWrapResponse.Success -> {

                }
            }
        }
    }

}