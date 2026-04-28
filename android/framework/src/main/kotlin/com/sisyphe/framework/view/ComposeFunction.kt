package com.sisyphe.framework.view

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.king.ultraswiperefresh.NestedScrollMode
import com.king.ultraswiperefresh.UltraSwipeRefresh
import com.king.ultraswiperefresh.UltraSwipeRefreshState
import com.king.ultraswiperefresh.indicator.lottie.LottieRefreshFooter
import com.king.ultraswiperefresh.indicator.lottie.LottieRefreshHeader
import com.king.ultraswiperefresh.theme.UltraSwipeRefreshTheme
import com.lego.basic.LegoText
import com.lego.design.lego_design_body_03_400
import com.lego.design.lego_design_color_text_icon_black_5
import com.lego.design.lego_design_spacing_xxl
import com.lego.design.lego_design_spacing_xxs
import com.loren.component.view.composesmartrefresh.SmartSwipeRefresh
import com.loren.component.view.composesmartrefresh.SmartSwipeRefreshState
import com.sisyphe.framework.R


/**
 * compose刷新
 *
 * 创建状态如下：
 * val refreshState = rememberUltraSwipeRefreshState()
 * 设置刷新如下：
 * refreshState.isLoading = false
 * refreshState.isRefreshing = false
 * 设置是否禁用如下：
 * refreshState.refreshEnabled = true
 * refreshState.loadMoreEnabled = true
 */
@Composable
fun ComposeRefreshNew(
    modifier: Modifier = Modifier,
    state: UltraSwipeRefreshState,
    onRefresh: (() -> Unit)? = null,
    onLoadMore: (() -> Unit)? = null,
    refreshEnabled: Boolean = UltraSwipeRefreshTheme.config.refreshEnabled,
    loadMoreEnabled: Boolean = UltraSwipeRefreshTheme.config.loadMoreEnabled,
    headerIndicator: @Composable ((UltraSwipeRefreshState) -> Unit) = { ComposeRefreshHeaderNew(it) },
    footerIndicator: @Composable ((UltraSwipeRefreshState) -> Unit) = { ComposeRefreshFooterNew(it) },
    content: @Composable () -> Unit
) {
    UltraSwipeRefresh(
        state = state,
        onRefresh = {
            state.isRefreshing = true
            onRefresh?.invoke()
        },
        onLoadMore = {
            state.isLoading = true
            onLoadMore?.invoke()
        },
        headerScrollMode = NestedScrollMode.Translate,
        footerScrollMode = NestedScrollMode.Translate,
        refreshEnabled = refreshEnabled,
        loadMoreEnabled = loadMoreEnabled,
        modifier = Modifier
            .background(color = Color.White)
            .then(modifier),
        headerIndicator = headerIndicator,
        footerIndicator = footerIndicator,
        content = content,
    )
}

@SuppressLint("UnrememberedMutableState")
@Composable
private fun ComposeRefreshHeaderNew(state: UltraSwipeRefreshState) {
    LottieRefreshHeader(
        state = state,
        spec = LottieCompositionSpec.RawRes(R.raw.book_flipping_green),
        modifier = Modifier
            .width(45.dp)
            .height(45.dp)
    )
}


@SuppressLint("UnrememberedMutableState")
@Composable
private fun ComposeRefreshFooterNew(state: UltraSwipeRefreshState) {
    LottieRefreshFooter(
        state = state,
        spec = LottieCompositionSpec.RawRes(R.raw.book_flipping_green),
        modifier = Modifier
            .width(45.dp)
            .height(45.dp)
    )
}

/**
 * compose刷新（暂时保留，后期删除）
 *
 * 创建状态如下：
 * val refreshState = rememberSmartSwipeRefreshState()
 * 设置刷新完成如下：
 * refreshState.loadMoreFlag = SmartSwipeStateFlag.SUCCESS
 * refreshState.refreshFlag = SmartSwipeStateFlag.SUCCESS
 */
@Composable
fun ComposeRefresh(
    modifier: Modifier = Modifier,
    state: SmartSwipeRefreshState,
    onRefresh: (suspend () -> Unit)? = null,
    onLoadMore: (suspend () -> Unit)? = null,
    headerIndicator: @Composable (() -> Unit)? = { ComposeRefreshHeader() },
    footerIndicator: @Composable (() -> Unit)? = { ComposeRefreshFooter() },
    contentScrollState: ScrollableState? = null,
    content: @Composable () -> Unit
) {
    SmartSwipeRefresh(
        modifier,
        state,
        onRefresh,
        onLoadMore,
        headerIndicator,
        footerIndicator,
        contentScrollState,
        content
    )
}

@SuppressLint("UnrememberedMutableState")
@Composable
private fun ComposeRefreshHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.book_flipping_green))
        val progress by animateLottieCompositionAsState(
            composition = composition, iterations = LottieConstants.IterateForever, isPlaying = true
        )
        LottieAnimation(
            composition = composition, progress = { progress }, modifier = Modifier.size(48.dp)
        )
    }
}


@SuppressLint("UnrememberedMutableState")
@Composable
private fun ComposeRefreshFooter() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.book_flipping_green))
        val progress by animateLottieCompositionAsState(
            composition = composition, iterations = LottieConstants.IterateForever, isPlaying = true
        )
        LottieAnimation(
            composition = composition, progress = { progress }, modifier = Modifier.size(48.dp)
        )
    }
}

/**
 * 没有更多数据的"到底了"展示
 */
@Composable
fun NoMoreHintComponent(
    modifier: Modifier = Modifier,
    text: String = "到底了"
) {
    Box(
        modifier = modifier.then(Modifier.fillMaxWidth())
    ) {
        Row(
            modifier = Modifier
                .wrapContentWidth()
                .wrapContentHeight()
                .padding(top = lego_design_spacing_xxl, bottom = lego_design_spacing_xxl)
                .align(Alignment.Center),
        ) {
            Spacer(
                modifier = Modifier
                    .width(4.dp)
                    .height(1.dp)
                    .background(lego_design_color_text_icon_black_5)
                    .align(Alignment.CenterVertically)
            )

            LegoText(
                text = text, attribute = lego_design_body_03_400,
                color = lego_design_color_text_icon_black_5,
                modifier = Modifier.padding(start = lego_design_spacing_xxs, end = lego_design_spacing_xxs)
            )

            Spacer(
                modifier = Modifier
                    .width(4.dp)
                    .height(1.dp)
                    .background(lego_design_color_text_icon_black_5)
                    .align(Alignment.CenterVertically)
            )
        }
    }
}