package com.sisyphe.mobile.activity.shop_around.view

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoResizeImage
import com.lego.design.lego_design_spacing_xxs
import com.sisyphe.framework.clickTrack
import com.sisyphe.framework.jumpShopAroundGoodsDetails
import com.sisyphe.framework.utils.jumpNewAction
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundHomeViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * 逛店主页的banner
 */
@Composable
fun ShopAroundMainBanner(
    state: LazyListState = rememberLazyListState(),
    shopAroundHomeViewModel: ShopAroundHomeViewModel = viewModel()
) {

    val bannerEntityList = remember { shopAroundHomeViewModel.bannerList }

    var bannerIndicator by remember { mutableStateOf(0) }

    var bannerAutoPlay by remember { mutableStateOf(true) }

    if (bannerEntityList.isNotEmpty()) {


        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, start = 16.dp, end = 16.dp)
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
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp)), // 设置圆角,
                    contentAlignment = Alignment.Center
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onPress = {
                                        bannerAutoPlay = false
                                        tryAwaitRelease()
                                        bannerAutoPlay = true
                                    }
                                )
                            },
                        pageSpacing = 16.dp
                    ) {
                        bannerIndicator = (it % itemCount)
                        val targetIndex = it % itemCount
                        if (targetIndex in 0..bannerEntityList.lastIndex) {
                            val bannerEntity = bannerEntityList[targetIndex]
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()

                                    .aspectRatio(358 / 143f)
                                    .clickable(
                                        indication = null,
                                        interactionSource = remember { MutableInteractionSource() }) {

                                        clickTrack {
                                            buildJsonObject {
                                                put("Page", "逛店模式主页")
                                                put("Component", "逛店模式主页—广告")
                                                put("SortNo", targetIndex)
                                                put("EntityType", bannerEntity.linkType)
                                                put("EntityName", bannerEntity.skipName)
                                                put("EntityCode", bannerEntity.skipValue)
                                                put("JumpType", bannerEntity.linkType)
                                                put("JumpName", bannerEntity.skipName)
                                                put("JumpCode", bannerEntity.skipValue)
                                            }
                                        }

                                        if (bannerEntity.linkType == "STORE_GOOD_DETAIL") {
                                            jumpShopAroundGoodsDetails(
                                                spuCode = bannerEntity.skipValue,
                                                stationCode = shopAroundHomeViewModel.stationCode.value,
                                                from = "逛店模式主页",
                                                sourceComponent = "逛店模式主页—广告"
                                            )

                                        } else {
                                            jumpNewAction(
                                                linkType = bannerEntity.linkType,
                                                skipValue = bannerEntity.skipValue,
                                                subSkipValue = bannerEntity.subSkipValue,
                                                subSkipType = bannerEntity.subSkipType,
                                                skipName = bannerEntity.skipName,
                                            )
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                LegoResizeImage(
                                    model = bannerEntity.imgUrl,
                                    placeholder = painterResource(id = R.mipmap.lib_framework_card_pld),
                                    error = painterResource(id = R.mipmap.lib_framework_card_pld),
                                    contentScale = ContentScale.FillBounds,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(color = Color.Transparent)
                                        .clip(shape = RoundedCornerShape(8.dp)),
                                    resize = with(LocalConfiguration.current) {
                                        screenWidthDp.dp
                                    },
                                    quality = 70
                                )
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
                        delay(1000)
                        try {
                            ensureActive()
                            while (bannerAutoPlay) {
                                launch {
                                    pagerState.animateScrollToPage(
                                        page = (pagerState.currentPage + 1) % pagerState.pageCount,
                                        animationSpec = tween(
                                            durationMillis = 1500,
                                            easing = LinearOutSlowInEasing
                                        )
                                    )
                                }
                                delay(2500)
                            }
                        } finally {
                            /* 暂停滑动时将Pager滑动到下一个位置 */
                            launch {
                                pagerState.animateScrollToPage(
                                    page = (pagerState.currentPage + 1) % pagerState.pageCount,
                                    animationSpec = tween(
                                        durationMillis = 1500,
                                        easing = LinearOutSlowInEasing
                                    )
                                )
                            }
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(358 / 143f)
                        .background(Color.Gray, shape = RoundedCornerShape(8.dp))
                )
            }
        }

        LaunchedEffect(Unit) {
            state.scrollToItem(index = 0)
        }
    }


}