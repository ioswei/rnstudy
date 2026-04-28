package com.sisyphe.mobile.component

import LegoRefreshLayout
import LegoRefreshLayoutState
import RefreshStatus
import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.lego.basic.LegoResizeImage
import com.lego.basic.LegoText
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xl
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_title_04_500
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.gaea.pojo.response.AnimeDoings
import com.sisyphe.mobile.R
import kotlinx.coroutines.launch
import rememberLegoRefreshLayoutState

/**
 * @param onRefresh 页面刷新
 * @param feedList 列表
 */
@SuppressLint("UnrememberedMutableState")
@Composable
internal fun AnimeDoingsPageScaffold(
    modifier: Modifier = Modifier,
    feedList: @Composable () -> Unit,
    onRefresh: suspend (LegoRefreshLayoutState) -> Unit = {},
) {
    Box(modifier = modifier.background(color = Color.White)) {
        var refreshProgress by remember {
            mutableFloatStateOf(0f)
        }
        val refreshState = rememberLegoRefreshLayoutState {
            //refreshProgress = it
        }
        val coroutineScope = rememberCoroutineScope()

        LegoRefreshLayout(
            state = refreshState,
            onRefresh = {
                coroutineScope.launch {
                    onRefresh(refreshState)
                }
            },
            headerIndicator = {
                //刷新动画

                refreshProgress = if (refreshState.refreshStatusState.value == RefreshStatus.Default) {
                    0f
                } else {
                    0.9f
                }
                Refresh(mutableFloatStateOf(refreshProgress))
            },
            onLoad = {

            },
            footerIndicator = {

            }
        ) {
            //列表内容
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                feedList()
            }
        }
    }
}

@Composable
internal fun AnimeDoingsPageBodyComponent(
    modifier: Modifier = Modifier,
    tab: DoingsType,
    animeDoingsViewModel: AnimeDoingsViewModel,
) {
    AnimeDoingsPageScaffold(
        modifier = modifier,
        feedList = {
            // 请写内容
            LazyColumn {
                itemsIndexed(if (tab == DoingsType.Doing) animeDoingsViewModel.doingList else animeDoingsViewModel.doneList) { index, animeDoings ->
                    // item内容
                    PageItem(itemIndex = index, animeItem = animeDoings)
                }

                //加载更多
                if (!animeDoingsViewModel.isDoingsNoLoadMore.value && tab == DoingsType.Doing) {
                    item {
                        LoadMore(tab = tab, animeDoingsViewModel = animeDoingsViewModel)
                    }
                } else if (!animeDoingsViewModel.isDoneNoLoadMore.value && tab == DoingsType.Done) {
                    item {
                        LoadMore(tab = tab, animeDoingsViewModel = animeDoingsViewModel)
                    }
                }
            }
        },
        onRefresh = {
            animeDoingsViewModel.refreshRequest(tab)
            animeDoingsViewModel.refreshState = it
        }
    )
}

@Composable
private fun Refresh(refreshProgress: MutableFloatState) {
    val statusBarHeight = WindowInsets.systemBars.asPaddingValues().calculateTopPadding()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(statusBarHeight + 44.dp), contentAlignment = Alignment.Center
    ) {
        val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.book_flipping_green))
        val progress by animateLottieCompositionAsState(
            composition = composition, iterations = LottieConstants.IterateForever, isPlaying = true
        )
        Column {
            AnimatedVisibility(
                visible = refreshProgress.floatValue in .3f..1f, enter = fadeIn(animationSpec = tween(durationMillis = 500)), exit = fadeOut(animationSpec = tween(durationMillis = 500))
            ) {
                LottieAnimation(
                    composition = composition, progress = { progress }, modifier = Modifier.size(48.dp)
                )
            }
        }
    }
}

@Composable
private fun LoadMore(
    tab: DoingsType,
    animeDoingsViewModel: AnimeDoingsViewModel,
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.book_flipping_green))
        val progress by animateLottieCompositionAsState(composition, iterations = LottieConstants.IterateForever)
        LottieAnimation(
            composition = composition, progress = { progress }, modifier = Modifier
                .size(48.dp)
                .align(Alignment.Center)
                .padding(bottom = 16.dp)
        )
    }

    LaunchedEffect(key1 = true) {
        if (!animeDoingsViewModel.isDoingsRequestRunning.value && tab == DoingsType.Doing) {
            animeDoingsViewModel.loadMoreRequest(DoingsType.Doing)
        } else if (!animeDoingsViewModel.isDoneRequestRunning.value && tab == DoingsType.Done) {
            animeDoingsViewModel.loadMoreRequest(DoingsType.Done)
        }
    }
}

@Composable
private fun PageItem(itemIndex: Int = 0, animeItem: AnimeDoings) {
    //item内容
    if (itemIndex == 0) {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(lego_design_spacing_s)
        )
    }
    Box(modifier = Modifier
        .padding(horizontal = 16.dp)
        .clickable {
            //跳转页面
            jumpNewAction(
                sourceName = "全部活动",
                linkType = animeItem.linkType,
                skipValue = animeItem.skipValue,
                subSkipValue = animeItem.subSkipValue,
                subSkipType = animeItem.subSkipType,
                skipName = animeItem.skipName
            )
        }) {
        Column {
            LegoResizeImage(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(358f / 202f)
                    .clip(RoundedCornerShape(8.dp)),
                model = animeItem.imgUrl,
                contentScale = ContentScale.FillBounds,
                placeholder = painterResource(id = R.mipmap.lib_framework_card_pld),
                error = painterResource(id = R.mipmap.lib_framework_card_pld),
                resize = with(LocalConfiguration.current) {
                    screenWidthDp.dp
                },
                quality = 70
            )
            Spacer(modifier = Modifier.height(lego_design_spacing_xs))
            LegoText(
                text = animeItem.title,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
                attribute = lego_design_title_04_500,
                color = lego_design_color_text_icon_black_1
            )
            Spacer(modifier = Modifier.height(lego_design_spacing_xxs))
            LegoText(
                text = animeItem.date, modifier = Modifier.fillMaxWidth(), attribute = lego_design_label_03_400, color = lego_design_color_text_icon_black_3
            )
        }
    }

    Spacer(
        modifier = Modifier
            .fillMaxWidth()
            .height(lego_design_spacing_xl)
    )
}

/**
 * state:状态 0 进行中 1 已结束
 * title:进行中 已结束
 *
 * Doing:进行中
 * Done:已结束
 */
enum class DoingsType(val state: Int, val title: String) {
    Doing(state = 0, title = "进行中"), Done(state = 1, title = "已结束")
}