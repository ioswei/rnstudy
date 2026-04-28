package com.sisyphe.mobile.activity.shop_around.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.king.ultraswiperefresh.NestedScrollMode
import com.king.ultraswiperefresh.UltraSwipeRefresh
import com.king.ultraswiperefresh.rememberUltraSwipeRefreshState
import com.lego.design.lego_design_spacing_s
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundHeavyRecommendViewModel
import com.sisyphe.mobile.view.SisypheRefreshComponent
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch


/**
 * 上拉加载下拉刷新控件
 */
@Composable
fun LazyColumnForUltraSwipe(
    pageCount: Int,
    shopAroundHeavyRecommendViewModel: ShopAroundHeavyRecommendViewModel = viewModel()
) {
    val refreshLayoutState = rememberUltraSwipeRefreshState()
    val isListCanLoadMore by remember { shopAroundHeavyRecommendViewModel.isListCanLoadMoreData[pageCount] }
    val shopAroundLists = remember {
        shopAroundHeavyRecommendViewModel.shopAroundListsData[pageCount]
    }

    val hasRequestData = remember {
        shopAroundHeavyRecommendViewModel.hasRequestData[pageCount]
    }

    val nowChooseSubTabBarIndex = remember {
        shopAroundHeavyRecommendViewModel.nowChooseSubTabBarIndexData[pageCount]
    }

    val nowChooseTabIndex = remember {
        shopAroundHeavyRecommendViewModel.nowChooseTabIndexData[pageCount]
    }

    val nowChooseTabSort = remember {
        shopAroundHeavyRecommendViewModel.nowChooseTabSortData[pageCount]
    }

    val isShowWaitDialog = remember {
        shopAroundHeavyRecommendViewModel.isShowWaitDialogList[pageCount]
    }

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    if (shopAroundLists.size <= 0) {
        if (!hasRequestData.value) {
            Column {
                repeat(5) { index ->
                    Image(
                        painter = painterResource(R.drawable.shop_around_skeleton_screen),
                        contentDescription = "Skeleton Screen ${index + 1}",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = lego_design_spacing_s,
                                end = lego_design_spacing_s,
                                top = lego_design_spacing_s
                            ),
                        contentScale = ContentScale.FillWidth
                    )
                }
            }
        } else {
            ShopAroundNoData(
                modifier = Modifier
                    .padding(top = lego_design_spacing_s)
                    .background(color = Color.White)
            )
        }

    } else {
        UltraSwipeRefresh(
            state = refreshLayoutState,
            onRefresh = {
                isShowWaitDialog.value = true
                shopAroundHeavyRecommendViewModel.refreshData(shopAroundHeavyRecommendViewModel.currentHorizontalNum)
            },
            onLoadMore = {
                shopAroundHeavyRecommendViewModel.loadMoreData()
            },
            headerIndicator = { SisypheRefreshComponent(isDark = true) },
            footerIndicator = { SisypheRefreshComponent(isDark = true) },
            headerScrollMode = NestedScrollMode.Translate,
            footerScrollMode = NestedScrollMode.Translate,
            refreshEnabled = true,
            loadMoreEnabled = isListCanLoadMore,
            modifier = Modifier
                .fillMaxSize()
                .padding(start = lego_design_spacing_s, end = lego_design_spacing_s, top = lego_design_spacing_s)
        ) {
            if (shopAroundLists.isNotEmpty()) {
                LazyColumn(modifier = Modifier.fillMaxSize(), state = listState) {

                    itemsIndexed(shopAroundLists) { index, item ->
                        ShopAroundHeavyRecommendItem(
                            item,
                            stationCode = shopAroundHeavyRecommendViewModel.stationCode,
                            sortNo = index
                        )
                    }

                    if (!isListCanLoadMore) {
                        item {
                            ShopAroundItTheEnd()
                        }
                    }

                }
            }
        }
        refreshLayoutState.isRefreshing = isShowWaitDialog.value
    }


    //刷新完成数据监听
    LaunchedEffect(
        key1 = shopAroundHeavyRecommendViewModel.inRefreshingData[pageCount].value,
        key2 = shopAroundHeavyRecommendViewModel.isListCanLoadMoreData[pageCount].value
    ) {
        snapshotFlow {
            Pair(
                shopAroundHeavyRecommendViewModel.inRefreshingData[pageCount].value,
                shopAroundHeavyRecommendViewModel.isListCanLoadMoreData[pageCount].value,
            )
        }.distinctUntilChanged().collect {
            if (!it.first) {
                refreshLayoutState.isRefreshing = false
            }

            if (!it.second) {
                refreshLayoutState.isLoading = false
            }
        }
    }

    //下拉刷新
    LaunchedEffect(refreshLayoutState.isRefreshing) {
        if (refreshLayoutState.isRefreshing) {
            shopAroundHeavyRecommendViewModel.inRefreshingData[pageCount].value = true
        }
    }

    //上拉加载
    LaunchedEffect(refreshLayoutState.isLoading) {
        if (refreshLayoutState.isLoading) {
            shopAroundHeavyRecommendViewModel.inLoadMoreData[pageCount].value = true
        }
    }

    /**
     * 监听最新 ，销量，价格变化
     */
    LaunchedEffect(key1 = nowChooseTabIndex, key2 = nowChooseTabSort) {
        snapshotFlow {
            Pair(
                shopAroundHeavyRecommendViewModel.nowChooseTabIndexData[pageCount].value,
                shopAroundHeavyRecommendViewModel.nowChooseTabSortData[pageCount].value
            )
        }.distinctUntilChanged().collect {
            when (it.first) {
                0, 1 -> {
                    if (it.first == 0) {
                        //最新
                        shopAroundHeavyRecommendViewModel.orderFieldData[pageCount] = "LATEST"
                        shopAroundHeavyRecommendViewModel.orderDirectionData[pageCount] = "ASC"
                    } else {
                        //销量
                        shopAroundHeavyRecommendViewModel.orderFieldData[pageCount] = "TOTAL_SOLD_VOLUME"
                        shopAroundHeavyRecommendViewModel.orderDirectionData[pageCount] = "ASC"
                    }
                    coroutineScope.launch {
                        listState.animateScrollToItem(index = 0)
                    }
                    shopAroundHeavyRecommendViewModel.refreshData(pageCount)
                }

                2 -> {
                    //0 升序 1 倒序 2 默认
                    when (it.second) {
                        0 -> {
                            shopAroundHeavyRecommendViewModel.orderFieldData[pageCount] = "PRICE"
                            shopAroundHeavyRecommendViewModel.orderDirectionData[pageCount] = "ASC"
                        }

                        1 -> {
                            shopAroundHeavyRecommendViewModel.orderFieldData[pageCount] = "PRICE"
                            shopAroundHeavyRecommendViewModel.orderDirectionData[pageCount] = "DESC"
                        }

                        else -> {
                            shopAroundHeavyRecommendViewModel.orderFieldData[pageCount] = "PRICE"
                            shopAroundHeavyRecommendViewModel.orderDirectionData[pageCount] = "ASC"
                        }
                    }

                    coroutineScope.launch {
                        listState.animateScrollToItem(index = 0)
                    }
                    shopAroundHeavyRecommendViewModel.refreshData(pageCount)
                }

                else -> {
                    //-1 不去刷新数据
                }
            }


        }

    }

    /**
     * 点击副标题，重新请求数据
     */
    LaunchedEffect(shopAroundHeavyRecommendViewModel.nowChooseSubTabBarIndexData[pageCount].intValue) {
//        snapshotFlow { shopAroundHeavyRecommendViewModel.nowChooseSubTabBarIndexData[pageCount].intValue }.distinctUntilChanged().collectLatest {
        if (shopAroundHeavyRecommendViewModel.nowChooseSubTabBarIndexData[pageCount].intValue != -1) {
            val currentHorizontalNum = shopAroundHeavyRecommendViewModel.currentHorizontalNum
            val shopAroundExclusiveBean =
                shopAroundHeavyRecommendViewModel.subTabOriginListData[currentHorizontalNum][nowChooseSubTabBarIndex.intValue]
            shopAroundHeavyRecommendViewModel.categoryCodeData[pageCount] = shopAroundExclusiveBean.categoryCode
            shopAroundHeavyRecommendViewModel.refreshData(pageCount)
//            }
        }
    }

}