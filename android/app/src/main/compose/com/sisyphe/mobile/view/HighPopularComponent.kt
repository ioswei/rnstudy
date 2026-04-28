package com.sisyphe.mobile.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.king.ultraswiperefresh.NestedScrollMode
import com.king.ultraswiperefresh.UltraSwipeRefresh
import com.king.ultraswiperefresh.rememberUltraSwipeRefreshState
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
import com.sisyphe.gaea.pojo.response.PagerEntityRequest
import com.sisyphe.mobile.R
import com.sisyphe.mobile.viewModel.IndexViewModel

/**
 * 超高人气
 */
@Composable
fun HighPopularComponent(
    modifier: Modifier = Modifier,
    indexViewModel: IndexViewModel = viewModel()
) {
    val isHighPopularListCanLoadMore by remember { indexViewModel.isHighPopularListCanLoadMore }
    val isHighPopularListRefreshing by remember { indexViewModel.isHighPopularListRefreshing }
    val isHighPopularListLoading by remember { indexViewModel.isHighPopularListLoading }
    val refreshLayoutState = rememberUltraSwipeRefreshState()

    indexViewModel.highPopularListTag.observeAsState()
    val highPopularList = remember { indexViewModel.highPopularList }

    UltraSwipeRefresh(
        state = refreshLayoutState,
        onRefresh = {
            indexViewModel.isHighPopularListRefreshing.value = true

            indexViewModel.resetHighPopularPageNum()
            indexViewModel.doGetHighPopularListForCompose(PagerEntityRequest(pageNum = indexViewModel.highPopularPageNum))
        },
        onLoadMore = {
            indexViewModel.isHighPopularListLoading.value = true

            indexViewModel.doGetHighPopularListForCompose(PagerEntityRequest(pageNum = indexViewModel.highPopularPageNum))
        },
        headerIndicator = { SisypheRefreshComponent() },
        footerIndicator = { SisypheRefreshComponent() },
        headerScrollMode = NestedScrollMode.Translate,
        footerScrollMode = NestedScrollMode.Translate,
        refreshEnabled = true,
        loadMoreEnabled = isHighPopularListCanLoadMore,
        modifier = modifier
            .fillMaxSize()
            .background(color = Color.White)
    ) {
        if (highPopularList.isNotEmpty()) {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(lego_design_spacing_s),
                contentPadding = PaddingValues(
                    start = lego_design_spacing_m,
                    end = lego_design_spacing_m,
                    top = lego_design_spacing_s,
                    bottom = if (isHighPopularListCanLoadMore) lego_design_spacing_s else lego_design_spacing_xxl
                ),
                modifier = Modifier.fillMaxSize()
            ) {
                items(highPopularList) {
                    AggregateItemComponent(indexPagerEntity = it)
                }

                item {
                    if (!isHighPopularListCanLoadMore) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .padding(top = lego_design_spacing_xxl - lego_design_spacing_s)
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
        } else {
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
    }

    LaunchedEffect(Unit) {
        indexViewModel.doGetHighPopularListForCompose(PagerEntityRequest(pageNum = indexViewModel.highPopularPageNum))
    }

    //刷新状态控制
    LaunchedEffect(isHighPopularListRefreshing) {
        refreshLayoutState.isRefreshing = isHighPopularListRefreshing
    }

    //加载更多状态控制
    LaunchedEffect(isHighPopularListLoading) {
        refreshLayoutState.isLoading = isHighPopularListLoading
    }
}