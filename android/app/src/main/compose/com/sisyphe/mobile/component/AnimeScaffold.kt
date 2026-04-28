package com.sisyphe.mobile.component

import LegoRefreshLayout
import LegoRefreshLayoutState
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.lego.basic.LegoImage
import com.lego.design.lego_design_color_background_gray_2
import com.sisyphe.gaea.pojo.request.AnimDetailRequest
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.AnimeLocalViewModel
import kotlinx.coroutines.launch
import rememberLegoRefreshLayoutState

/**
 * @param overlay
 * @param content
 */
@Composable
internal fun AnimeScaffold(
    modifier: Modifier = Modifier,
    firstScreenViewModel: FirstScreenViewModel = viewModel(),
    feedViewModel: FeedViewModel = viewModel(),
    animeLocalViewModel: AnimeLocalViewModel = viewModel(),
    refresh: suspend (LegoRefreshLayoutState) -> Unit,
    overlay: @Composable () -> Unit,
    content: @Composable (Float) -> Unit,
) {
    var refreshProgress by remember { mutableFloatStateOf(0f) }
    Box(modifier = modifier.background(color = lego_design_color_background_gray_2)) {
        val legoRefreshState = rememberLegoRefreshLayoutState {
            refreshProgress = it
        }
        val coroutineScope = rememberCoroutineScope()
        val statusBarHeight = WindowInsets.systemBars.asPaddingValues().calculateTopPadding()
        val inRefreshing by remember { firstScreenViewModel.inRefreshing }

        LaunchedEffect(key1 = inRefreshing) {
            if (!inRefreshing) {
                legoRefreshState.finishRefresh()
            }
        }

        overlay()
        LegoRefreshLayout(
            state = legoRefreshState,
            onRefresh = {
                firstScreenViewModel.toggleRefreshing(true)
                coroutineScope.launch {
                    refresh(legoRefreshState)
                }
            },
            headerIndicator = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(statusBarHeight + 44.dp),
                )
            },
            onLoad = {

            },
            footerIndicator = {

            }
        ) {
            val feedList = remember { feedViewModel.categoryList }
            val isFirstEnter by remember { feedViewModel.isFirstEnter }
            if (feedList.isNotEmpty()) {
                animeLocalViewModel.toggleLoadingStatus(false)
                content(refreshProgress)
            } else {
                animeLocalViewModel.toggleLoadingStatus(true)
                if (isFirstEnter) {
                    Box(
                        modifier = Modifier
                            .padding(top = statusBarHeight + 44.dp + 12.dp)
                            .fillMaxSize()
                            .background(color = Color.White)
                    ) {
                        LegoImage(
                            model = R.mipmap.lib_market_ic_anime_default,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.FillBounds
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun AnimeBodyComponent(
    modifier: Modifier = Modifier,
    firstScreenViewModel: FirstScreenViewModel = viewModel(),
    feedViewModel: FeedViewModel = viewModel(),
    lazyGridState: LazyGridState,
    onScanClickListener: () -> Unit
) {
    firstScreenViewModel.tag.observeAsState()
    feedViewModel.tag.observeAsState()

    val inRefreshing by remember { firstScreenViewModel.inRefreshing }
    val inLoadingMore by remember { feedViewModel.inRequesting }

    AnimeScaffold(
        modifier = modifier,
        overlay = {
            OverlayComponent(lazyGridState = lazyGridState)
        },
        refresh = {
            /* 下拉刷新时重置IpBanner的滚动位置和指示器的偏移量，防止数据和指示器错位 */
            firstScreenViewModel.updateScrollOffset(0f)
            firstScreenViewModel.updateIpBannerIndex(0)

            firstScreenViewModel.doGetAnimeDetailForCompose()
            feedViewModel.clearCategoryList()
            feedViewModel.updateRequesting(true)
            feedViewModel.resetChooseIndex()
            feedViewModel.doGetAnimeFeedListForCompose(AnimDetailRequest(feedViewModel.nowChooseIndex.intValue))
        },
        content = { refreshProgress ->
            AnimeFeedList(
                lazyGridState = lazyGridState,
                hitBottom = {
                    //加载更多
                    if (!inLoadingMore) {
                        feedViewModel.updateChooseIndex()
                        feedViewModel.updateRequesting(true)
                        feedViewModel.doGetAnimeFeedListForCompose(AnimDetailRequest(feedViewModel.nowChooseIndex.intValue))
                    }
                }
            ) {
                Column {
                    val statusBarHeight = WindowInsets.systemBars.asPaddingValues().calculateTopPadding()
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(statusBarHeight + 44.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.book_flipping_white))
                        val progress by animateLottieCompositionAsState(
                            composition = composition,
                            iterations = LottieConstants.IterateForever,
                            isPlaying = true
                        )
                        Column {
                            AnimatedVisibility(
                                visible = refreshProgress in .3f..1f || inRefreshing,
                                enter = fadeIn(animationSpec = tween(durationMillis = 500)),
                                exit = fadeOut(animationSpec = tween(durationMillis = 500))
                            ) {
                                LottieAnimation(
                                    composition = composition,
                                    progress = { progress },
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                        }
                    }

                    SearchBarComponent(onScanClickListener = onScanClickListener)
                    FirstScreenComponent()
                }
            }
        },
    )
}