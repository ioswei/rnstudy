package com.sisyphe.mobile.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.king.ultraswiperefresh.rememberUltraSwipeRefreshState
import com.sisyphe.framework.view.ComposeRefreshNew
import com.sisyphe.framework.view.NoMoreHintComponent
import com.sisyphe.mobile.viewModel.HeavyAggregateModel
import com.sisyphe.mobile.viewModel.isChooseNewYears
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * 重磅详情，小卡片样式
 */
@Composable
fun HeavyDetailsSmallList(
    isShowSubTitle: MutableState<Boolean>,
    block: (isPreLoadMore: Boolean) -> Unit,
    heavyDetailViewModel: HeavyAggregateModel = viewModel()
) {
    val gridState = rememberLazyGridState()
    var lastScrollPosition = remember { 0 }
    var lastScrollOffset = remember { 0 }


    val isBestHot = remember {
        heavyDetailViewModel.isBestHot
    }

    /**
     * 滑动监听
     * 1:置顶逻辑判断
     * 2：数据预加载
     * 3：顶部动画逻辑
     * 4：年份的展示
     */
    LaunchedEffect(key1 = gridState) {

        // 是否置顶逻辑显示
        launch {
            snapshotFlow { gridState.layoutInfo.visibleItemsInfo }
                .map { visibleItems ->
                    // 生成一个列表，包含所有可见的项目索引
                    visibleItems.map { it.index }
                }
                .collect { visibleItemIndices ->
                    if (!isBestHot.value) {

                        var isShow = true
                        // 在这里处理可见项的索引
                        visibleItemIndices.forEach { index ->
                            if (index < heavyDetailViewModel.detailPageEntityList.size) {
                                if (heavyDetailViewModel.detailPageEntityList[index].releaseCalendarId == heavyDetailViewModel.closestTheDay) {
                                    isShow = false
                                }
                            } else if (heavyDetailViewModel.detailPageEntityList.size == 0) {
                                isShow = false
                            }
                        }
                        heavyDetailViewModel.isShowBackTopBottom.value = isShow
                    } else {
                        val currentPage = gridState.firstVisibleItemIndex
                        heavyDetailViewModel.isShowBackTopBottom.value = currentPage > 11
                    }
                }
        }

        launch {
            snapshotFlow {
                Pair(
                    gridState.firstVisibleItemIndex,
                    gridState.firstVisibleItemScrollOffset
                )
            }
                .collect { (index, offset) ->
                    if (heavyDetailViewModel.nowChooseRealTimeIndexPosition.intValue != index) {
                        heavyDetailViewModel.nowChooseRealTimeIndexPosition.intValue = index
                    }

                    if (heavyDetailViewModel.detailPageEntityList.size > 0) {
                        if (heavyDetailViewModel.canAnimExecuteSubTitle.value) {
                            //标题的显示隐藏
                            val isScrollingDown =
                                index > lastScrollPosition || (index == lastScrollPosition && offset > lastScrollOffset)
                            if (lastScrollPosition == 0 && offset == 0 && index != 0) {
                                isShowSubTitle.value = true
                            } else {
                                isShowSubTitle.value = !isScrollingDown
                            }
                        }

                        if (lastScrollPosition != index) {
                            //年份的显示隐藏
                            if (heavyDetailViewModel.detailPageEntityList.size > index) {
                                isChooseNewYears(
                                    heavyDetailViewModel = heavyDetailViewModel,
                                    releaseDate = heavyDetailViewModel.detailPageEntityList[index].releaseDate,
                                    currentIndex = index,
                                )
                            }
                        }

                        lastScrollPosition = index
                        lastScrollOffset = offset

                        //预加载
                        val layoutInfo = gridState.layoutInfo
                        val totalItemsCount = layoutInfo.totalItemsCount
                        val lastVisibleItemIndex =
                            layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0

                        // 当前页面接近底部时预加载下一页数据
                        if (lastVisibleItemIndex >= totalItemsCount - 3) {
                            block(true)
                        }
                        // 当前页面接近顶部时预加载上一页数据
                        if (gridState.firstVisibleItemIndex in 0..2) {
                            block(false)
                        }
                    }
                }
        }

        // 没有更多数据了，就不在执行子标题的显示隐藏动画
        launch {
            snapshotFlow { gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
                .collect { lastIndex ->
                    //当前选中模式
                    val nowChooseType = heavyDetailViewModel.isBestHot.value
                    if (nowChooseType) {
                        val hasMoreData = heavyDetailViewModel.hasMoreHotData.value
                        heavyDetailViewModel.canAnimExecuteSubTitle.value =
                            !(!hasMoreData && lastIndex == heavyDetailViewModel.detailPageEntityList.size && lastIndex > 8)
                    } else {
                        val hasMoreData = heavyDetailViewModel.hasBeforeData.value
                        heavyDetailViewModel.canAnimExecuteSubTitle.value =
                            !(!hasMoreData && lastIndex == heavyDetailViewModel.detailPageEntityList.size && lastIndex > 8)
                    }
                }
        }
    }

    //内边距
    val paddingStart = 8.dp
    //item 间距
    val paddingSpan = 8.dp
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    //单个item的宽度
    val itemWidth = (screenWidth - paddingStart - paddingStart - paddingSpan) / 2
    //单个item的高度
    val itemHeight = itemWidth * 1.335f
    val heavyDetailPageEntity = remember {
        heavyDetailViewModel.detailPageEntityList
    }


    //verticalPage滚动状态监听
    val coroutineScope = rememberCoroutineScope()
    val nestedScrollSource by remember { heavyDetailViewModel.nestedScrollSource2 }
    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                coroutineScope.launch {
                    heavyDetailViewModel.updateNestedScrollSource2(null)
                }
                return super.onPostFling(consumed, available)
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                coroutineScope.launch {
                    heavyDetailViewModel.updateNestedScrollSource2(NestedScrollSource.Fling)
                }
                return super.onPreFling(available)
            }

            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (NestedScrollSource.Drag == source) {
                    coroutineScope.launch {
                        heavyDetailViewModel.updateNestedScrollSource2(source)
                    }
                }
                return super.onPreScroll(available, source)
            }
        }
    }

    /**
     * 预加载数据叠加
     */
    LaunchedEffect(key1 = nestedScrollSource) {
        /* 监听列表滚动状态，当列表处于停滞时并且在第一条则触发机制 */
        snapshotFlow { nestedScrollSource }
            .map { null == it && heavyDetailViewModel.isNeedPreData.value && !isBestHot.value }
            .distinctUntilChanged()
            .filter { it }
            .collect {
                val afterCategoryList = heavyDetailViewModel.saveAfterCategoryList
                if (afterCategoryList.size > 0) {
                    val updateChoosePosition =
                        heavyDetailViewModel.nowChooseRealTimeIndexPosition.intValue
                    //叠加在最前
                    heavyDetailViewModel.detailPageEntityList.addAll(0, afterCategoryList)
                    gridState.scrollToItem(
                        updateChoosePosition + afterCategoryList.size,
                        gridState.firstVisibleItemScrollOffset
                    )
                    heavyDetailViewModel.saveAfterCategoryList.clear()
                    heavyDetailViewModel.updateIsNeedPreData(false)
                }
            }
    }

    val isScrollToPosition = remember {
        heavyDetailViewModel.isScrollToPosition
    }

    val nowChooseIndexPosition = remember {
        heavyDetailViewModel.nowChooseIndexPosition
    }

    LaunchedEffect(isScrollToPosition.value) {
        if (isScrollToPosition.value) {
            gridState.scrollToItem(nowChooseIndexPosition)
            isScrollToPosition.value = false
        }
    }

    val isChooseSmallImage = remember {
        heavyDetailViewModel.isChooseSmallImage
    }

    //切换switch 后告知position
    LaunchedEffect(key1 = isChooseSmallImage.value) {
        snapshotFlow {
            isChooseSmallImage.value
        }.distinctUntilChanged().collectLatest {
            if (!it) {
                heavyDetailViewModel.updateChooseIndexPosition(gridState.firstVisibleItemIndex)
            }
        }
    }

    if (isBestHot.value) {
        val hasMoreHotData = remember {
            heavyDetailViewModel.hasMoreHotData
        }

        val state = rememberUltraSwipeRefreshState()


        //下拉刷新
        LaunchedEffect(state.isRefreshing) {
            if (state.isRefreshing) {
                gridState.scrollToItem(0)
                heavyDetailViewModel.inRefreshing.value = true
            }
        }

        //上拉加载
        LaunchedEffect(state.isLoading) {
            if (state.isLoading) {
                heavyDetailViewModel.inLoadMore.value = true
            }
        }

        LaunchedEffect(
            key1 = heavyDetailViewModel.inLoadMore.value,
            key2 = heavyDetailViewModel.inRefreshing.value
        ) {
            snapshotFlow {
                Pair(
                    heavyDetailViewModel.inLoadMore.value,
                    heavyDetailViewModel.inRefreshing.value
                )
            }.distinctUntilChanged().collect {
                if (!it.first) {
                    state.isLoading = false
                }

                if (!it.second) {
                    state.isRefreshing = false
                }
            }
        }

        ComposeRefreshNew(
            state = state,
            onRefresh = {
                state.isRefreshing = true
            },
            onLoadMore = {
                state.isLoading = true
            },
            loadMoreEnabled = hasMoreHotData.value,
        ) {
            LazyVerticalGrid(
                modifier = Modifier
                    .nestedScroll(nestedScrollConnection)
                    .background(Color.White)
                    .padding(start = 4.dp, end = 4.dp),
                columns = GridCells.Fixed(2),
                state = gridState,
                horizontalArrangement = Arrangement.spacedBy(paddingSpan),
                contentPadding = PaddingValues(
                    start = paddingSpan,
                    end = paddingSpan,
                ),
                verticalArrangement = Arrangement.spacedBy(paddingSpan),
                content = {
                    repeat(heavyDetailPageEntity.size) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(itemHeight)
                            ) {
                                HeavyAggregateSmallListItem(heavyDetailPageEntity[it])
                            }
                        }
                    }

                    //底部文案
                    if (!hasMoreHotData.value) {
                        item(
                            span = {
                                GridItemSpan(maxLineSpan)
                            }
                        ) {
                            NoMoreHintComponent()
                        }
                    }
                }
            )
        }

    } else {
        //最新
        LazyVerticalGrid(
            modifier = Modifier
                .nestedScroll(nestedScrollConnection)
                .padding(start = 4.dp, end = 4.dp),
            columns = GridCells.Fixed(2),
            state = gridState,
            horizontalArrangement = Arrangement.spacedBy(paddingSpan),
            contentPadding = PaddingValues(
                start = paddingSpan,
                end = paddingSpan,
            ),
            verticalArrangement = Arrangement.spacedBy(paddingSpan),
            content = {
                repeat(heavyDetailPageEntity.size) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(itemHeight)
                        ) {
                            HeavyAggregateSmallListItem(heavyDetailPageEntity[it])
                        }
                    }
                }

                //底部文案
                if (!heavyDetailViewModel.hasBeforeData.value) {
                    item(
                        span = {
                            GridItemSpan(maxLineSpan)
                        }
                    ) {
                        NoMoreHintComponent()
                    }
                }
            }
        )
    }
}


