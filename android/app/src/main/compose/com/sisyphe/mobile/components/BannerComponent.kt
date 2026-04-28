package com.sisyphe.mobile.components

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lego.basic.LegoResizeImage
import com.lego.design.lego_design_spacing_xxs

import com.sisyphe.gaea.entity.LinkEnums
import com.sisyphe.mobile.R
import com.sisyphe.mobile.viewModel.IndexViewModel
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.utils.jumpNewAction
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * Banner组件
 */
@Composable
fun BannerComponent(indexViewModel: IndexViewModel) {
    val bannerEntityList by indexViewModel.bannerEntityList.observeAsState(initial = arrayListOf())
    val bannerIndicator by indexViewModel.bannerIndicator.observeAsState(initial = 0)
    val bannerAutoPlay by indexViewModel.bannerAutoPlay.observeAsState(initial = true)

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Spacer(modifier = Modifier.height(lego_design_spacing_xxs))
        if (bannerEntityList.isNotEmpty()) {
            val itemCount = bannerEntityList.size
            val doubleItemCount = if (1 < itemCount) {
                itemCount shl 15
            } else {
                itemCount
            }

            val pagerState = rememberPagerState(initialPage = bannerIndicator) { doubleItemCount }

            Box(
                modifier = Modifier
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    indexViewModel.setBannerAutoPlay(false)
                                    tryAwaitRelease()
                                    indexViewModel.setBannerAutoPlay(true)
                                }
                            )
                        }
                ) {
                    indexViewModel.updateBannerIndicator(it % itemCount)
                    val targetIndex = it % itemCount
                    if (targetIndex in 0..bannerEntityList.lastIndex) {
                        val bannerEntity = bannerEntityList[targetIndex]
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                                    jumpNewAction(
                                        linkType = bannerEntity.linkType,
                                        skipValue = bannerEntity.skipValue,
                                        subSkipValue = bannerEntity.subSkipValue,
                                        subSkipType = bannerEntity.subSkipType.toString(),
                                        skipName = bannerEntity.skipName,
                                    )

                                    if ("FIXED_TYPE" == bannerEntity.linkType) {
                                        trackLambda("MainPageBannerCardClick") {
                                            buildJsonObject {
                                                put("ButtonName", bannerEntity.skipName)
                                                put("JumpType", bannerEntity.skipValue)
                                                put("JumpCode", bannerEntity.skipValue)
                                                put("JumpName", bannerEntity.skipName)
                                                put("DisplaySortNo", "${it % itemCount + 1}")
                                            }
                                        }
                                    } else {
                                        trackLambda("MainPageBannerCardClick") {
                                            buildJsonObject {
                                                put("ButtonName", bannerEntity.linkType)
                                                put("JumpType", bannerEntity.linkType)
                                                put("JumpCode", bannerEntity.skipValue)
                                                put("JumpName", bannerEntity.skipName)
                                                put("DisplaySortNo", "${it % itemCount + 1}")
                                            }
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            LegoResizeImage(
                                model = bannerEntity.operationPositionPatternUrl,
                                placeholder = painterResource(id = R.mipmap.lib_framework_card_pld),
                                error = painterResource(id = R.mipmap.lib_framework_card_pld),
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(color = Color.Transparent)
                                    .padding(horizontal = 16.dp)
                                    .aspectRatio(2.5f)
                                    .clip(shape = RoundedCornerShape(4.dp)),
                                resize = with(LocalConfiguration.current) {
                                    screenWidthDp.dp
                                },
                                quality = 70
                            )

                            if (LinkEnums.VIDEO_DETAIL.name == bannerEntity.linkType) {
                                Image(
                                    painter = painterResource(id = R.drawable.lib_framework_ic_video_player),
                                    contentDescription = null,
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                        }

                        LaunchedEffect(it) {
                            trackLambda("MainPageBannerCardView") {
                                buildJsonObject {
                                    put("JumpType", bannerEntity.linkType)
                                    put("JumpCode", bannerEntity.skipValue)
                                    put("JumpName", bannerEntity.skipName)
                                    put("DisplaySortNo", it + 1)
                                }
                            }
                        }
                    }
                }

                if (1 < itemCount) {
                    LazyRow(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        items(count = itemCount) { index ->
                            Spacer(modifier = Modifier.width(5.dp))
                            if (index == pagerState.currentPage % itemCount) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(shape = CircleShape)
                                        .background(color = Color.White)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(shape = CircleShape)
                                        .background(color = Color(0x80FFFFFF))
                                )
                            }
                            Spacer(modifier = Modifier.width(5.dp))
                        }
                    }
                }
            }

            /* 自动播放协程 */
            if (1 < itemCount) {
                LaunchedEffect(key1 = bannerAutoPlay) {
                    try {
                        ensureActive()
                        while (bannerAutoPlay) {
                            launch {
                                pagerState.animateScrollToPage(
                                    page = (pagerState.currentPage + 1) % pagerState.pageCount,
                                    animationSpec = tween(durationMillis = 1500, easing = LinearOutSlowInEasing)
                                )
                            }
                            delay(2500)
                        }
                    } finally {
                        /* 暂停滑动时将Pager滑动到下一个位置 */
                        launch {
                            pagerState.animateScrollToPage(
                                page = (pagerState.currentPage + 1) % pagerState.pageCount,
                                animationSpec = tween(durationMillis = 1500, easing = LinearOutSlowInEasing)
                            )
                        }
                    }
                }
            }
        }
    }
}