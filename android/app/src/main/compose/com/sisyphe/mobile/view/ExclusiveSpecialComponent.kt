package com.sisyphe.mobile.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.king.ultraswiperefresh.rememberUltraSwipeRefreshState
import com.lego.LegoTabBar
import com.lego.TabBarType
import com.lego.basic.LegoText
import com.lego.design.lego_design_body_03_400
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_color_text_icon_black_5
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xxl
import com.lego.design.lego_design_spacing_xxs
import com.sisyphe.framework.actualWidth
import com.sisyphe.framework.view.ComposeRefreshNew
import com.sisyphe.mobile.R
import com.sisyphe.mobile.viewModel.HeavyAggregateExclusiveModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

/**
 * 独家专享
 */
@Composable
fun ExclusiveSpecialComponent(
    heavyAggregateExclusiveModel: HeavyAggregateExclusiveModel = viewModel(),
) {

    heavyAggregateExclusiveModel.tabBarTag.observeAsState()
    heavyAggregateExclusiveModel.smallCardTag.observeAsState()
    heavyAggregateExclusiveModel.bigCardTag.observeAsState()

    val nowChooseIndex = remember {
        heavyAggregateExclusiveModel.nowChooseTabIndex
    }

    val exclusiveSmallList = remember {
        heavyAggregateExclusiveModel.exclusiveSmallList
    }

    val exclusiveBigList = remember {
        heavyAggregateExclusiveModel.exclusiveBigList
    }

    val nowRequestTabDataHasDone = remember {
        heavyAggregateExclusiveModel.nowRequestTabDataHasDone
    }

    val lastChooseTabIndex = remember { heavyAggregateExclusiveModel.lastChooseTabIndex }

    val state = rememberUltraSwipeRefreshState()
    val listState = rememberLazyListState()

    //标题栏显示或隐藏
    val isShowSubTitle = remember { mutableStateOf(true) }
    var lastScrollPosition = remember { 0 }
    var lastScrollOffset = remember { 0 }

    LaunchedEffect(key1 = listState) {
        launch {
            snapshotFlow {
                Pair(
                    listState.firstVisibleItemIndex,
                    listState.firstVisibleItemScrollOffset
                )
            }.collect { (index, offset) ->
                //标题的显示隐藏
                val isScrollingDown =
                    index > lastScrollPosition || (index == lastScrollPosition && offset > lastScrollOffset)

                if (lastScrollPosition == 0 && offset == 0 && index != 0) {
                    isShowSubTitle.value = true
                } else {
                    isShowSubTitle.value = !isScrollingDown
                }

                lastScrollPosition = index
                lastScrollOffset = offset
            }
        }
    }

    //主列表
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color.White)
            .padding(top = 8.dp)
    ) {

        AnimatedVisibility(
            visible = isShowSubTitle.value
        ) {
            val title = remember { heavyAggregateExclusiveModel.topTitleList }
            LegoTabBar(chooseIndex = nowChooseIndex,
                tabBarList = title,
                tabBarType = TabBarType.LEVEL_TAG,
                startPadding = lego_design_spacing_m,
                itemClick = { position ->
                    nowChooseIndex.intValue = position
                })
        }

        val hasRequestSmallData = remember {
            heavyAggregateExclusiveModel.hasRequestSmallData
        }

        val hasRequestBigData = remember {
            heavyAggregateExclusiveModel.hasRequestBigData
        }

        val hasMoreData = remember {
            heavyAggregateExclusiveModel.hasMoreData
        }


        //全部无数据
        if (nowChooseIndex.intValue == 0 && heavyAggregateExclusiveModel.exclusiveBigList.size == 0 && exclusiveSmallList.size == 0 && hasRequestSmallData.value) {
            ExclusiveSpecialComponentNoData()
            //编辑推荐无数据
        } else if (nowChooseIndex.intValue == 1 && heavyAggregateExclusiveModel.exclusiveBigList.size == 0 && hasRequestBigData.value) {
            ExclusiveSpecialComponentNoData()
            //其他无数据
        } else if (heavyAggregateExclusiveModel.exclusiveSmallList.size == 0 && nowChooseIndex.intValue != 0 && nowChooseIndex.intValue != 1 && hasRequestSmallData.value) {
            ExclusiveSpecialComponentNoData()
            //正常显示
        } else {
            ComposeRefreshNew(
                modifier = Modifier.fillMaxHeight(),
                state = state,
                onRefresh = {
                    state.isRefreshing = true
                    heavyAggregateExclusiveModel.cleanData()
                    heavyAggregateExclusiveModel.requestData(nowChooseIndex.value)
                },
                onLoadMore = {
                    state.isLoading = true
                    heavyAggregateExclusiveModel.requestData(nowChooseIndex.value)
                },
                loadMoreEnabled = hasMoreData.value,
            ) {


                LazyColumn(
                    modifier = Modifier.fillMaxHeight(),
                    state = listState,
                ) {

                    //全部轮训banner
                    if (nowChooseIndex.intValue == 0) {
                        item {
                            ExclusiveSpecialBannerComponent()
                        }
                    }

                    //编辑推荐 ，显示全大图
                    if (nowChooseIndex.intValue == 1) {
                        items(exclusiveBigList.size) { index ->
                            ExclusiveSpecialBannerItemComponent(exclusiveBigList[index])
                        }
                    } else {
                        items(exclusiveSmallList.size) { index ->
                            ExclusiveSpecialItemComponent(exclusiveSmallList[index])
                        }
                    }

                    item {
                        if (!hasMoreData.value) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .padding(
                                        top = lego_design_spacing_xxl - lego_design_spacing_s,
                                        bottom = 20.dp
                                    )
                                    .fillMaxWidth()
                            ) {
                                LegoText(
                                    text = "-\u0020到底了\u0020-",
                                    attribute = lego_design_body_03_400,
                                    color = lego_design_color_text_icon_black_5,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }


            }
        }


        //请求顶部标题
        LaunchedEffect(Unit) {
            if (!nowRequestTabDataHasDone.value) {
                heavyAggregateExclusiveModel.doGetExclusiveSpecialTabListForCompose()
            }
        }


        //请求当前页面数据
        LaunchedEffect(key1 = nowRequestTabDataHasDone.value, key2 = nowChooseIndex.intValue) {
            snapshotFlow {
                Pair(
                    nowRequestTabDataHasDone.value,
                    nowChooseIndex.intValue
                )
            }.distinctUntilChanged().collect {
                if (it.first) {
                    if (lastChooseTabIndex.value != it.second) {
                        heavyAggregateExclusiveModel.cleanData()
                        lastChooseTabIndex.value = it.second
                        heavyAggregateExclusiveModel.requestData(it.second)
                    }
                }
            }
        }


        //刷新完成数据监听
        LaunchedEffect(
            key1 = heavyAggregateExclusiveModel.inExclusiveSpecialLoadMore.value,
            key2 = heavyAggregateExclusiveModel.inExclusiveSpecialRefreshing.value
        ) {
            snapshotFlow {
                Pair(
                    heavyAggregateExclusiveModel.inExclusiveSpecialLoadMore.value,
                    heavyAggregateExclusiveModel.inExclusiveSpecialRefreshing.value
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


        //下拉刷新
        LaunchedEffect(state.isRefreshing) {
            if (state.isRefreshing) {
                heavyAggregateExclusiveModel.inExclusiveSpecialRefreshing.value = true
            }
        }

        //上拉加载
        LaunchedEffect(state.isLoading) {
            if (state.isLoading) {
                heavyAggregateExclusiveModel.inExclusiveSpecialLoadMore.value = true
            }
        }
    }
}

@Composable
fun ExclusiveSpecialComponentNoData() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(lego_design_spacing_xxs),
        modifier = Modifier
            .fillMaxSize()
    ) {
        Image(
            painter = painterResource(R.mipmap.lib_framework_v2_no_data),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .padding(top = 200.dp)
                .width(130.dp.actualWidth())
        )

        LegoText(
            modifier = Modifier.padding(top = lego_design_spacing_s),
            attribute = lego_design_label_02_400,
            color = lego_design_color_text_icon_black_4,
            textAlign = TextAlign.Center,
            text = "暂无内容，先看看别的吧"
        )
    }
}