package com.sisyphe.mobile.component

import android.content.Context
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.king.ultraswiperefresh.rememberUltraSwipeRefreshState
import com.sisyphe.framework.view.ComposeRefreshNew
import com.sisyphe.framework.view.NoMoreHintComponent
import com.sisyphe.gaea.pojo.response.HeavyDetailPageResponse
import com.sisyphe.mobile.viewModel.HeavyAggregateModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * 大图最热模块
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BestHotComponent(
    heavyDetailViewModel: HeavyAggregateModel,
    pagerState: PagerState,
    itemHeight: Dp,
    itemWidth: Dp,
    isMute: Boolean,
    isAutoPlay: Boolean,
    context: Context,
    detailPageEntityList: SnapshotStateList<HeavyDetailPageResponse.HeavyDetailPageEntity>
) {

    val hasMoreHotData = remember {
        heavyDetailViewModel.hasMoreHotData
    }


    val state = rememberUltraSwipeRefreshState()

    //下拉刷新
    LaunchedEffect(state.isRefreshing) {
        if (state.isRefreshing) {
            heavyDetailViewModel.inRefreshing.value = true
        }
    }

    //上拉加载
    LaunchedEffect(state.isLoading) {
        if (state.isLoading) {
            heavyDetailViewModel.inLoadMore.value = true
        }
    }

    LaunchedEffect(key1 = heavyDetailViewModel.inLoadMore.value, key2 = heavyDetailViewModel.inRefreshing.value) {
        snapshotFlow { Pair(heavyDetailViewModel.inLoadMore.value, heavyDetailViewModel.inRefreshing.value) }.distinctUntilChanged().collect {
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

        Box(modifier = Modifier.fillMaxSize()) {
            VerticalPager(
                state = pagerState,
                contentPadding = PaddingValues(
                    start = 16.dp, end = 16.dp, bottom = 16.dp
                ),
                pageSize = PageSize.Fixed(itemHeight),
            ) { index ->
                //没有更多数据,不减一的原因为，detailPageEntityList的数据为真实数据，但是没有数据后index被动态减1了
                if (index == detailPageEntityList.size && !hasMoreHotData.value) {
                    NoMoreHintComponent()
                } else {
                    HeavyAggregateLargerListItem(
                        heavyDetailViewModel = heavyDetailViewModel,
                        index = index,
                        itemWidth = itemWidth,
                        context = context,
                        state = pagerState,
                        isMute = isMute,
                        isAutoPlay = isAutoPlay,
                        detailPageEntityList = detailPageEntityList
                    )
                }
            }
        }
    }
}


/**
 * 大图最新
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BestNewComponent(
    heavyDetailViewModel: HeavyAggregateModel,
    pagerState: PagerState,
    itemHeight: Dp,
    itemWidth: Dp,
    isMute: Boolean,
    isAutoPlay: Boolean,
    context: Context,
    detailPageEntityList: SnapshotStateList<HeavyDetailPageResponse.HeavyDetailPageEntity>,
) {

    val hasBeforeData = remember {
        heavyDetailViewModel.hasBeforeData
    }

    val saveAfterCategoryList = remember {
        heavyDetailViewModel.saveAfterCategoryList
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

    LaunchedEffect(key1 = nestedScrollSource) {
        /* 监听列表滚动状态，当列表处于停滞时并且在第一条则触发机制 */
        snapshotFlow { nestedScrollSource }
            .map { null == it && heavyDetailViewModel.isNeedPreData.value }
            .distinctUntilChanged()
            .filter { it }
            .collect {
                if (saveAfterCategoryList.size > 0) {
                    val updateChoosePosition = heavyDetailViewModel.nowChooseRealTimeIndexPosition.intValue
                    heavyDetailViewModel.detailPageEntityList.addAll(0, saveAfterCategoryList)
                    pagerState.scrollToPage(updateChoosePosition + saveAfterCategoryList.size)
                    saveAfterCategoryList.clear()
                    heavyDetailViewModel.updateIsNeedPreData(false)
                }
            }
    }

    Box {
        //最新
        VerticalPager(
            modifier = Modifier
                .nestedScroll(nestedScrollConnection),
            state = pagerState,
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp
            ),
            pageSize = PageSize.Fixed(itemHeight),
        ) { index ->
            if (index == detailPageEntityList.size && !hasBeforeData.value) {
                //最后一条
                NoMoreHintComponent()
            } else {
                HeavyAggregateLargerListItem(
                    heavyDetailViewModel,
                    index,
                    itemWidth,
                    context,
                    state = pagerState,
                    isMute = isMute,
                    isAutoPlay = isAutoPlay,
                    detailPageEntityList = detailPageEntityList
                )
            }
        }
    }
}



