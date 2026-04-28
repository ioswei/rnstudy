package com.sisyphe.mobile.component

import android.util.Log
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.util.UnstableApi
import com.poseidon.Poseidon
import com.sisyphe.framework.bean.AutoVideoConfig
import com.sisyphe.mobile.viewModel.HeavyAggregateModel
import com.sisyphe.mobile.viewModel.isChooseNewYears
import com.sisyphe.toolkit.CommonConstant
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch


/**
 * 重磅详情，大卡片样式
 */
@androidx.annotation.OptIn(UnstableApi::class)
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HeavyAggregateLargerList(
    isShowSubTitle: MutableState<Boolean>,
    isPreLoadMore: (isPreLoadMore: Boolean) -> Unit,
    heavyDetailViewModel: HeavyAggregateModel = viewModel()
) {

    val context = LocalContext.current

    //数据
    val detailPageEntityList = remember {
        heavyDetailViewModel.detailPageEntityList
    }

    val isBestHot = remember {
        heavyDetailViewModel.isBestHot
    }

    val hasMoreHotData = remember {
        heavyDetailViewModel.hasMoreHotData
    }

    //视频，声音全部配置
    val configInfo = Poseidon.getObject(CommonConstant.GeneralConfig.CONFIG_VIDEO, AutoVideoConfig::class.java) ?: AutoVideoConfig()
    val isAutoPlay by remember { mutableStateOf("CLOSE" != configInfo.videoAutoPlayType) }
    val isMute by remember { mutableStateOf(configInfo.isMute) }


    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp

    //单个item的宽度
    val itemWidth = screenWidth - 32.dp
    //整个item高度(包含了底部的16.dp算的百分比)
    val itemHeight = itemWidth * 1.4f + 10.dp

    val hasBeforeData = remember {
        heavyDetailViewModel.hasBeforeData
    }

    val pagerState = rememberPagerState(initialPage = 0) {
        if (isBestHot.value) {
            if (!hasMoreHotData.value) {
                detailPageEntityList.size + 1
            } else {
                detailPageEntityList.size
            }
        } else {
            if (!hasBeforeData.value) {
                detailPageEntityList.size + 1
            } else {
                detailPageEntityList.size
            }
        }
    }

    val isScrollToPosition = remember {
        heavyDetailViewModel.isScrollToPosition
    }

    //滚动位置监听
    LaunchedEffect(isScrollToPosition.value) {
        if (isScrollToPosition.value) {
            pagerState.scrollToPage(heavyDetailViewModel.nowChooseIndexPosition)
            isScrollToPosition.value = false
        }
    }

    val isChooseSmallImage = remember {
        heavyDetailViewModel.isChooseSmallImage
    }

    //切换switch 后告知position,实现位置同步
    LaunchedEffect(key1 = isChooseSmallImage.value) {
        snapshotFlow {
            isChooseSmallImage.value
        }.distinctUntilChanged().collectLatest {
            if (it) {
                heavyDetailViewModel.updateChooseIndexPosition(pagerState.currentPage)
            }
        }
    }


    /**
     * 滑动监听
     * 1:置顶逻辑判断
     * 2：视频选中的播放和暂停播放
     * 3：数据预加载
     * 4：顶部动画逻辑
     * 5：年份的展示
     */
    LaunchedEffect(key1 = pagerState) {
        var lastPage = pagerState.currentPage
        var lastPageOffset = pagerState.currentPageOffsetFraction

        // 是否置顶逻辑显示
        launch {
            snapshotFlow { pagerState.layoutInfo.visiblePagesInfo }
                .map { visibleItems ->
                    // 生成一个列表，包含所有可见的项目索引
                    visibleItems.map { it.index }
                }
                .collect { visibleItemIndices ->
                    //最新 item不可见便显示置顶功能
                    if (!isBestHot.value) {
                        var isShow = true
                        // 在这里处理可见项的索引
                        visibleItemIndices.forEach { index ->
                            if (detailPageEntityList.size > index) {
                                if (detailPageEntityList[index].releaseCalendarId == heavyDetailViewModel.closestTheDay) {
                                    isShow = false
                                }
                            } else if (detailPageEntityList.size == 0) {
                                isShow = false
                            }
                        }
                        heavyDetailViewModel.isShowBackTopBottom.value = isShow
                    } else {
                        //最热 item滑动2页后显示最热功能
                        val currentPage = pagerState.currentPage
                        heavyDetailViewModel.isShowBackTopBottom.value = currentPage > 2
                    }
                }
        }

        //数据预加载，subTitle 显示隐藏
        launch {
            snapshotFlow { Pair(pagerState.currentPage, pagerState.currentPageOffsetFraction) }
                .collect { (currentPage, currentPageOffset) ->

                    if (heavyDetailViewModel.nowChooseRealTimeIndexPosition.intValue != currentPage) {
                        heavyDetailViewModel.nowChooseRealTimeIndexPosition.intValue = currentPage
                    }

                    //subTitle设置最后一个显示隐藏
                    val nowChooseType = heavyDetailViewModel.isBestHot.value
                    if (nowChooseType) {
                        val hasMoreData = heavyDetailViewModel.hasMoreHotData.value
                        heavyDetailViewModel.canAnimExecuteSubTitle.value =
                            !(!hasMoreData && currentPage == heavyDetailViewModel.detailPageEntityList.size)
                    } else {
                        val hasMoreData = heavyDetailViewModel.hasBeforeData.value
                        heavyDetailViewModel.canAnimExecuteSubTitle.value =
                            !(!hasMoreData && currentPage == heavyDetailViewModel.detailPageEntityList.size)
                    }

                    //最新页面数据预加载
                    if (!isBestHot.value) {
                        if (currentPage != lastPage) {
                            // 当前页面接近底部时预加载下一页数据
                            if (currentPage >= detailPageEntityList.size - 3) {
                                Log.d("snapshotFlow", "加载 true")
                                isPreLoadMore(true)
                            }
                            // 当前页面接近顶部时预加载上一页数据
                            if (currentPage in 0..2) {
                                Log.d("snapshotFlow", "加载 false")
                                isPreLoadMore(false)
                            }
                        }
                    }


                    //subTitle显示动画
                    if (currentPage == lastPage) {
                        if (heavyDetailViewModel.canAnimExecuteSubTitle.value) {
                            if (currentPageOffset > lastPageOffset) {
                                // 向下滑动  0.01误差值
                                if (currentPageOffset - lastPageOffset > 0.01) {
                                    isShowSubTitle.value = false
                                }
                            } else if (currentPageOffset < lastPageOffset) {
                                // 向上滑动
                                if (lastPageOffset - currentPageOffset > 0.01) {
                                    isShowSubTitle.value = true
                                }
                            }
                        }
                    } else if (currentPage > lastPage) {
                        if (detailPageEntityList.size > currentPage) {
                            // 已经滑动到下一页
                            Log.d("snapshotFlow", "已经滑动到下一页")
                            isChooseNewYears(
                                heavyDetailViewModel = heavyDetailViewModel,
                                releaseDate = detailPageEntityList[currentPage].releaseDate,
                                currentIndex = currentPage,
                            )
                        }
                    } else {
                        if (detailPageEntityList.size > currentPage) {
                            // 已经滑动到上一页
                            Log.d("snapshotFlow", "已经滑动到上一页")
                            isChooseNewYears(
                                heavyDetailViewModel = heavyDetailViewModel,
                                releaseDate = detailPageEntityList[currentPage].releaseDate,
                                currentIndex = currentPage,
                            )
                        }
                    }
                    lastPage = currentPage
                    lastPageOffset = currentPageOffset
                }
        }
    }

    if (isBestHot.value) {
        //最热
        BestHotComponent(
            heavyDetailViewModel = heavyDetailViewModel,
            pagerState = pagerState,
            itemHeight = itemHeight,
            itemWidth = itemWidth,
            isMute = isMute,
            isAutoPlay = isAutoPlay,
            context = context,
            detailPageEntityList = detailPageEntityList
        )
    } else {
        //最新
        BestNewComponent(
            isMute = isMute,
            isAutoPlay = isAutoPlay,
            context = context,
            heavyDetailViewModel = heavyDetailViewModel,
            pagerState = pagerState,
            itemHeight = itemHeight,
            itemWidth = itemWidth,
            detailPageEntityList = detailPageEntityList
        )
    }
}



