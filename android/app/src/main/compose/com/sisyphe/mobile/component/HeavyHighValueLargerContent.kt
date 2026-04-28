package com.sisyphe.mobile.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.king.ultraswiperefresh.rememberUltraSwipeRefreshState
import com.sisyphe.framework.view.ComposeRefreshNew
import com.sisyphe.framework.view.NoMoreHintComponent
import com.sisyphe.gaea.pojo.response.HeavyHighValueResponse
import com.sisyphe.mobile.viewModel.HeavyHighValueModel
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * 大图最热模块
 */
@Composable
fun BestHotHighValueComponent(
    heavyDetailViewModel: HeavyHighValueModel,
    pagerState: PagerState,
    itemWidth: Dp,
    isMute: Boolean,
    isAutoPlay: Boolean,
    detailPageEntityList: SnapshotStateList<HeavyHighValueResponse.HeavyHighValueEntity>
) {
    val bottomHeight = itemWidth / 4f
    val composeHeight = itemWidth + bottomHeight
    val hasMoreHotData = remember {
        heavyDetailViewModel.hasMoreData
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
                pageSize = PageSize.Fixed(composeHeight),
            ) { index ->
                //没有更多数据,不减一的原因为，detailPageEntityList的数据为真实数据，但是没有数据后index被动态减1了
                if (index == detailPageEntityList.size && !hasMoreHotData.value) {
                    NoMoreHintComponent()
                } else {
                    HeavyHighValueLargerListItem(
                        heavyHighValueModel = heavyDetailViewModel,
                        index = index,
                        itemWidth = itemWidth,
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






