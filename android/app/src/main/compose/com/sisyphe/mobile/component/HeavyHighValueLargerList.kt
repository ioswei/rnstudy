package com.sisyphe.mobile.component

import android.util.Log
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.util.UnstableApi
import com.poseidon.Poseidon
import com.sisyphe.framework.bean.AutoVideoConfig
import com.sisyphe.mobile.viewModel.HeavyHighValueModel
import com.sisyphe.toolkit.CommonConstant
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch


/**
 * 重磅详情，大卡片样式
 */
@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun HeavyHighValueLargerList(
    isShowSubTitle: MutableState<Boolean>,
    heavyDetailViewModel: HeavyHighValueModel = viewModel()
) {


    //数据
    val detailPageEntityList = remember {
        heavyDetailViewModel.detailPageEntityList
    }

    val hasMoreHotData = remember {
        heavyDetailViewModel.hasMoreData
    }

    //视频，声音全部配置
    val configInfo =
        Poseidon.getObject(CommonConstant.GeneralConfig.CONFIG_VIDEO, AutoVideoConfig::class.java)
            ?: AutoVideoConfig()
    val isAutoPlay by remember { mutableStateOf("CLOSE" != configInfo.videoAutoPlayType) }
    val isMute by remember { mutableStateOf(configInfo.isMute) }


    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp

    //单个item的宽度
    val itemWidth = screenWidth - 32.dp


    val pagerState = rememberPagerState(initialPage = 0) {
        if (!hasMoreHotData.value) {
            detailPageEntityList.size + 1
        } else {
            detailPageEntityList.size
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
                .collect {
                    //最热 item滑动2页后显示最热功能
                    val currentPage = pagerState.currentPage
                    heavyDetailViewModel.isShowBackTopBottom.value = currentPage > 2
                }
        }

        //subTitle 显示隐藏
        launch {
            snapshotFlow { Pair(pagerState.currentPage, pagerState.currentPageOffsetFraction) }
                .collect { (currentPage, currentPageOffset) ->

                    if (heavyDetailViewModel.nowChooseRealTimeIndexPosition.intValue != currentPage) {
                        heavyDetailViewModel.nowChooseRealTimeIndexPosition.intValue = currentPage
                    }

                    val hasMoreData = heavyDetailViewModel.hasMoreData.value
                    heavyDetailViewModel.canAnimExecuteSubTitle.value =
                        !(!hasMoreData && currentPage == heavyDetailViewModel.detailPageEntityList.size)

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
                        }
                    } else {
                        if (detailPageEntityList.size > currentPage) {
                            // 已经滑动到上一页
                            Log.d("snapshotFlow", "已经滑动到上一页")

                        }
                    }
                    lastPage = currentPage
                    lastPageOffset = currentPageOffset
                }
        }
    }

    BestHotHighValueComponent(
        heavyDetailViewModel = heavyDetailViewModel,
        pagerState = pagerState,
        itemWidth = itemWidth,
        isMute = isMute,
        isAutoPlay = isAutoPlay,
        detailPageEntityList = detailPageEntityList
    )

}



