package com.sisyphe.market.children

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ScrollableTabRow
import androidx.compose.material.TabRowDefaults
import androidx.compose.material.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Tab
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.launcher.ARouter
import com.king.ultraswiperefresh.NestedScrollMode
import com.king.ultraswiperefresh.UltraSwipeHeaderState
import com.king.ultraswiperefresh.UltraSwipeRefresh
import com.king.ultraswiperefresh.rememberUltraSwipeRefreshState
import com.lego.LegoSearchBox
import com.lego.LegoSearchBoxEventType
import com.lego.LegoSearchBoxType
import com.lego.LegoSearchColors
import com.lego.LegoTabBar
import com.lego.TabBarType
import com.lego.basic.LegoImage
import com.lego.basic.LegoPriceText
import com.lego.basic.LegoResizeImage
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_color_background_brand_primary_2
import com.lego.design.lego_design_color_background_gray_2
import com.lego.design.lego_design_color_background_gray_4
import com.lego.design.lego_design_color_background_white
import com.lego.design.lego_design_color_line_brand_primary
import com.lego.design.lego_design_color_line_brand_tertiary
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_2
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_color_text_icon_brand_tertiary
import com.lego.design.lego_design_color_text_icon_white_1
import com.lego.design.lego_design_label_01_400
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_label_02_500
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_label_05_400
import com.lego.design.lego_design_price_04_600
import com.lego.design.lego_design_price_05_400
import com.lego.design.lego_design_price_05_600
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xl
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_spacing_xxxs
import com.lego.design.lego_design_title_01_500
import com.lego.design.lego_design_title_03_500
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.clickTrack
import com.sisyphe.framework.utils.jumpNewAction
import com.sisyphe.gaea.entity.LinkEnums
import com.sisyphe.gaea.entity.childrens.ChildrenProductListRequest
import com.sisyphe.gaea.entity.childrens.ChildrenProductListResponse
import com.sisyphe.market.viewModel.ChildrenBookFeedListViewModel
import com.sisyphe.market.viewModel.ChildrenBookViewModel
import com.sisyphe.market.viewModel.FeedListPagerState
import com.sisyphe.mobile.R
import com.sisyphe.mobile.view.SisypheRefreshComponent
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * 童书馆ActionBar
 */
@Composable
fun ChildrenBookTopBar(
    modifier: Modifier = Modifier,
    childrenBookViewModel: ChildrenBookViewModel = viewModel(),
    onNavClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        val actionBarAlpha by remember { childrenBookViewModel.actionBarAlpha }
        val density = LocalDensity.current
        val statusBarHeight = with(density) { WindowInsets.statusBars.getTop(density).toDp() }

        ConstraintLayout(
            modifier = modifier
                .fillMaxWidth()
                .height(statusBarHeight + 44.dp)
                .background(color = Color.White.copy(alpha = actionBarAlpha))
        ) {
            val topConfigEntity by remember { childrenBookViewModel.topConfigEntity }

            val (leftButton, centerTitle, rightSearchButton, rightShoppingCartButton) = createRefs()
            IconButton(
                onClick = { onNavClick() },
                modifier = Modifier
                    .width(44.dp)
                    .aspectRatio(1f)
                    .constrainAs(leftButton) {
                        start.linkTo(parent.start)
                        bottom.linkTo(parent.bottom)
                    }
            ) {
                Icon(
                    imageVector = Lego.Default.ArrowLeft(),
                    contentDescription = null,
                    tint = if (.5f < actionBarAlpha) {
                        lego_design_color_text_icon_black_1
                    } else {
                        when (topConfigEntity?.fontColor) {
                            1 -> {
                                lego_design_color_text_icon_white_1
                            }

                            2 -> {
                                lego_design_color_text_icon_black_1
                            }

                            else -> {
                                lego_design_color_text_icon_black_1
                            }
                        }
                    },
                    modifier = Modifier
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .height(44.dp)
                    .constrainAs(centerTitle) {
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        bottom.linkTo(parent.bottom)
                    }
            ) {
                LegoText(
                    text = "童书馆",
                    attribute = lego_design_title_03_500,
                    color = if (.5f < actionBarAlpha) {
                        lego_design_color_text_icon_black_1
                    } else {
                        when (topConfigEntity?.fontColor) {
                            1 -> {
                                lego_design_color_text_icon_white_1
                            }

                            2 -> {
                                lego_design_color_text_icon_black_1
                            }

                            else -> {
                                lego_design_color_text_icon_black_1
                            }
                        }
                    },
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                )
            }

            if (.5f < actionBarAlpha) {
                IconButton(
                    onClick = {
                        ARouter.getInstance()
                            .build(Router.ActivityScope.searchChildrenActivity)
                            .withString(CommonConstant.BundleKey.SEARCH_SHADING, childrenBookViewModel.currentRecommendWord.value)
                            .withString(CommonConstant.BundleKey.SOURCE_FROM, "少儿馆页")
                            .navigation()
                    },
                    modifier = Modifier
                        .width(44.dp)
                        .aspectRatio(1f)
                        .constrainAs(rightSearchButton) {
                            end.linkTo(rightShoppingCartButton.start)
                            bottom.linkTo(parent.bottom)
                        }
                ) {
                    Icon(
                        imageVector = Lego.Default.Search(),
                        contentDescription = null,
                        tint = lego_design_color_text_icon_black_1,
                        modifier = Modifier
                    )
                }
            }

            BadgedBox(
                badge = {
                    val shoppingCartNumber by remember { childrenBookViewModel.shoppingCartNumber }
                    if (0 < shoppingCartNumber) {
                        Badge(
                            containerColor = lego_design_color_line_brand_tertiary,
                            contentColor = Color.White,
                            modifier = Modifier
                                .widthIn(min = 16.dp)
                                .height(16.dp)
                                .offset(x = (-4).dp, y = 8.dp)
                                .border(width = 1.dp, color = Color.White, shape = CircleShape)
                        ) {
                            LegoText(
                                text = if (shoppingCartNumber in 1..99) "$shoppingCartNumber" else "99+",
                                attribute = lego_design_label_03_400,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                            )
                        }
                    }
                },
                modifier = Modifier
                    .padding(end = lego_design_spacing_m)
                    .constrainAs(rightShoppingCartButton) {
                        end.linkTo(parent.end)
                        bottom.linkTo(parent.bottom)
                    }
            ) {
                val context = LocalContext.current
                IconButton(
                    onClick = {
                        LoginJumpUtils.isLoginJump(context) {
                            ARouter
                                .getInstance()
                                .build(Router.ActivityScope.shoppingCart)
                                .navigation()
                        }
                    },
                    modifier = Modifier
                        .width(44.dp)
                        .aspectRatio(1f)
                ) {
                    Icon(
                        imageVector = Lego.Default.ShoppingCart(),
                        contentDescription = null,
                        tint = if (.5f < actionBarAlpha) {
                            lego_design_color_text_icon_black_1
                        } else {
                            when (topConfigEntity?.fontColor) {
                                1 -> {
                                    lego_design_color_text_icon_white_1
                                }

                                2 -> {
                                    lego_design_color_text_icon_black_1
                                }

                                else -> {
                                    lego_design_color_text_icon_black_1
                                }
                            }
                        },
                        modifier = Modifier
                    )
                }
            }
        }

        val scrollOffset by remember { childrenBookViewModel.scrollOffset }
        val configuration = LocalConfiguration.current

        LaunchedEffect(scrollOffset) {
            val height = with(density) { configuration.screenWidthDp.dp.toPx() * 9 / 16 }
            if (scrollOffset.toFloat() in 0f..height) {
                childrenBookViewModel.actionBarAlpha.value = (scrollOffset / (height / 2 - with(density) { (statusBarHeight + 44.dp).toPx() })).coerceIn(0f, 1f)
            }
        }

        val offsetTop by remember { childrenBookViewModel.offsetTop }
        LaunchedEffect(offsetTop) {
            childrenBookViewModel.stick(with(density) { (statusBarHeight + 44.dp).toPx() } >= offsetTop)
        }
    }
}

/**
 * 童书馆头部
 */
@Composable
fun ChildrenBookHeader(
    modifier: Modifier = Modifier,
    childrenBookViewModel: ChildrenBookViewModel = viewModel(),
    onScanClick: () -> Unit
) {
    val topConfigEntity by remember { childrenBookViewModel.topConfigEntity }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
    ) {
//        val indicatorScrollOffsetScale by remember { childrenBookViewModel.indicatorScrollOffsetScale }

        LegoImage(
            model = topConfigEntity?.imgUrl,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .fillMaxSize()
                .background(color = lego_design_color_background_gray_4)
//                .scale(scale = 1f + indicatorScrollOffsetScale)
        )

        val density = LocalDensity.current
        val refreshState by remember { childrenBookViewModel.refreshState }
        if (UltraSwipeHeaderState.PullDownToRefresh == refreshState) {
            val recommendWordList = remember { childrenBookViewModel.recommendWordList }
            val statusBarHeight = with(density) { WindowInsets.statusBars.getTop(density).toDp() }

            LegoSearchBox(
                eventType = LegoSearchBoxEventType.Click,
                marquees = recommendWordList,
                onChange = { searchKey, _ ->
                    childrenBookViewModel.currentRecommendWord.value = searchKey
                },
                iconLeft = {
                    Icon(
                        imageVector = Lego.Default.Search(),
                        contentDescription = null,
                        tint = lego_design_color_text_icon_black_4,
                        modifier = Modifier.size(16.dp)
                    )
                },
                iconRight = {
                    Icon(
                        imageVector = Lego.Default.Scan(),
                        contentDescription = null,
                        tint = lego_design_color_text_icon_black_2,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable {
                                onScanClick()
                            }
                    )
                },
                contentFontColors = LegoSearchColors().copy(lego_design_color_text_icon_black_4),
                modifier = Modifier
                    .padding(top = (statusBarHeight + 44.dp) + lego_design_spacing_xs)
                    .padding(horizontal = lego_design_spacing_s)
                    .fillMaxWidth()
                    .height(32.dp)
                    .background(color = Color.White.copy(alpha = .7f), shape = CircleShape)
                    .padding(horizontal = lego_design_spacing_s)
            ) { event, searchKey ->
                when (event) {
                    LegoSearchBoxType.GoSearch -> {}
                    LegoSearchBoxType.Search -> {
                        ARouter
                            .getInstance()
                            .build(Router.ActivityScope.searchChildrenActivity)
                            .withString(CommonConstant.BundleKey.SEARCH_SHADING, searchKey)
                            .withString(CommonConstant.BundleKey.SOURCE_FROM, "少儿馆页")
                            .withString(CommonConstant.BundleKey.SOURCE_FROM_ROUTER, Router.ActivityScope.CHILDREN_BOOK_ACTIVITY)
                            .navigation()

                        clickTrack {
                            buildJsonObject {
                                put("Page", "童书馆")
                                put("Component", "童书馆_搜索框")
                            }
                        }
                    }

                    LegoSearchBoxType.Scan -> {}
                }
            }
        }

        val indicatorScrollOffset by remember { childrenBookViewModel.indicatorScrollOffset }
        val themeColor by remember { childrenBookViewModel.themeColor }

        val configuration = LocalConfiguration.current
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .offset(y = with(density) { indicatorScrollOffset.toDp() })
                .align(Alignment.BottomCenter)
                .shadow(
                    elevation = 8.dp,
                    ambientColor = Color.hsl(0f, 0f, 0f, .2f),
                    spotColor = Color.hsl(0f, 0f, 0f, .2f),
                )
                .drawBehind {
                    /* 画圆弧 */
                    drawPath(path = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(0f, 32.dp.toPx())
                        lineTo(configuration.screenWidthDp.dp.toPx(), 32.dp.toPx())
                        lineTo(configuration.screenWidthDp.dp.toPx(), 0f)
                        quadraticTo(configuration.screenWidthDp.dp.toPx() / 2, 32.dp.toPx(), 0f, 0f)
                        close()
                    }, color = themeColor)
                }
        )
    }
}

/**
 * Banner
 */
@Composable
fun ChildrenBookBanner(
    modifier: Modifier = Modifier,
    childrenBookViewModel: ChildrenBookViewModel = viewModel(),
) {
    val bannerList = remember { childrenBookViewModel.childrenBannerList }
    val bannerIndicator by remember { childrenBookViewModel.bannerIndicator }

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        if (bannerList.isNotEmpty()) {
            val itemCount = bannerList.size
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
                                    childrenBookViewModel.bannerAutoPlay.value = false
                                    tryAwaitRelease()
                                    childrenBookViewModel.bannerAutoPlay.value = true
                                }
                            )
                        }
                ) {
                    childrenBookViewModel.updateBannerIndicator(it % itemCount)
                    val targetIndex = it % itemCount
                    if (targetIndex in 0..bannerList.lastIndex) {
                        val bannerEntity = bannerList[targetIndex]
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable {
                                    jumpNewAction(
                                        linkType = bannerEntity.linkType,
                                        skipValue = bannerEntity.skipValue,
                                        subSkipValue = bannerEntity.subSkipValue,
                                        subSkipType = bannerEntity.subSkipType,
                                        skipName = bannerEntity.skipName,
                                        sourceName = "童书馆",
                                        sourceNameComponent = "童书馆_顶部广告"
                                    )

                                    clickTrack {
                                        buildJsonObject {
                                            put("Page", "童书馆")
                                            put("Component", "童书馆_顶部广告")
                                            put("SortNo", "${targetIndex + 1}")
                                            put("EntityType", bannerEntity.linkType)
                                            put("EntityName", bannerEntity.skipName)
                                            put("EntityCode", bannerEntity.skipValue)
                                            put("JumpType", bannerEntity.linkType)
                                            put("JumpName", bannerEntity.skipName)
                                            put("JumpCode", bannerEntity.skipValue)
                                        }
                                    }
                                },
                        ) {
                            LegoResizeImage(
                                model = bannerEntity.imgUrl,
                                contentScale = ContentScale.FillBounds,
                                error = painterResource(R.drawable.lib_market_ic_anime_activity_banner_default),
                                placeholder = painterResource(R.drawable.lib_market_ic_anime_activity_banner_default),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(color = Color.Transparent)
                                    .padding(horizontal = lego_design_spacing_s)
                                    .aspectRatio(2.5f)
                                    .clip(shape = RoundedCornerShape(12.dp)),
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

            val bannerAutoPlay by remember { childrenBookViewModel.bannerAutoPlay }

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

/**
 * 瓷片
 */
@Composable
fun ChildrenBookTileContent(
    modifier: Modifier = Modifier,
    childrenBookViewModel: ChildrenBookViewModel = viewModel(),
) {
    val childrenTileList = remember { childrenBookViewModel.childrenTileList }

    if (childrenTileList.isNotEmpty()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(lego_design_spacing_xs),
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = lego_design_spacing_s)
                .padding(top = lego_design_spacing_m, bottom = lego_design_spacing_m)
        ) {
            when (childrenTileList.size) {
                in 1..4 -> {
                    childrenTileList.chunked(2).forEachIndexed { index, childrenGroupList ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xs),
                            modifier = Modifier
                        ) {
                            childrenGroupList.forEachIndexed { secondIndex, childrenTileEntity ->
                                LegoImage(
                                    model = childrenTileEntity.imageUrl,
                                    contentScale = ContentScale.FillWidth,
                                    error = painterResource(R.mipmap.lib_framework_card_pld),
                                    placeholder = painterResource(R.mipmap.lib_framework_card_pld),
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(180f / 80f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            jumpNewAction(
                                                linkType = childrenTileEntity.linkType,
                                                skipName = childrenTileEntity.skipName,
                                                skipValue = childrenTileEntity.skipValue,
                                                subSkipType = childrenTileEntity.subSkipType,
                                                subSkipValue = childrenTileEntity.subSkipValue,
                                                sourceName = "童书馆",
                                                sourceNameComponent = "童书馆_瓷片区"
                                            )

                                            val targetIndex = if (0 == index) {
                                                if (0 == secondIndex) {
                                                    0
                                                } else {
                                                    1
                                                }
                                            } else {
                                                if (0 == secondIndex) {
                                                    2
                                                } else {
                                                    3
                                                }
                                            }
                                            clickTrack {
                                                buildJsonObject {
                                                    put("Page", "童书馆")
                                                    put("Component", "童书馆_瓷片区")
                                                    put("SortNo", "${targetIndex + 1}")
                                                    put("EntityType", childrenTileEntity.linkType)
                                                    put("EntityName", childrenTileEntity.skipName)
                                                    put("EntityCode", childrenTileEntity.skipValue)
                                                    put("JumpType", childrenTileEntity.linkType)
                                                    put("JumpName", childrenTileEntity.skipName)
                                                    put("JumpCode", childrenTileEntity.skipValue)
                                                }
                                            }
                                        }
                                )
                            }
                        }
                    }
                }

                in 5..8 -> {
                    childrenTileList.take(4).chunked(2).forEachIndexed { index, childrenGroupList ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xs),
                            modifier = Modifier
                        ) {
                            childrenGroupList.forEachIndexed { secondIndex, childrenTileEntity ->
                                LegoImage(
                                    model = childrenTileEntity.imageUrl,
                                    contentScale = ContentScale.FillWidth,
                                    error = painterResource(R.drawable.lib_market_ic_anime_activity_banner_default),
                                    placeholder = painterResource(R.drawable.lib_market_ic_anime_activity_banner_default),
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(180f / 80f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            jumpNewAction(
                                                linkType = childrenTileEntity.linkType,
                                                skipName = childrenTileEntity.skipName,
                                                skipValue = childrenTileEntity.skipValue,
                                                subSkipType = childrenTileEntity.subSkipType,
                                                subSkipValue = childrenTileEntity.subSkipValue,
                                                sourceName = "童书馆",
                                                sourceNameComponent = "童书馆_瓷片区"
                                            )

                                            val targetIndex = if (0 == index) {
                                                if (0 == secondIndex) {
                                                    0
                                                } else {
                                                    1
                                                }
                                            } else {
                                                if (0 == secondIndex) {
                                                    2
                                                } else {
                                                    3
                                                }
                                            }
                                            clickTrack {
                                                buildJsonObject {
                                                    put("Page", "童书馆")
                                                    put("Component", "童书馆_瓷片区")
                                                    put("SortNo", "${targetIndex + 1}")
                                                    put("EntityType", childrenTileEntity.linkType)
                                                    put("EntityName", childrenTileEntity.skipName)
                                                    put("EntityCode", childrenTileEntity.skipValue)
                                                    put("JumpType", childrenTileEntity.linkType)
                                                    put("JumpName", childrenTileEntity.skipName)
                                                    put("JumpCode", childrenTileEntity.skipValue)
                                                }
                                            }
                                        }
                                )
                            }
                        }
                    }

                    childrenTileList.drop(4).take(4).chunked(4).forEachIndexed { index, childrenGroupList ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xs),
                            modifier = Modifier
                        ) {
                            childrenGroupList.forEach { childrenTileEntity ->
                                LegoImage(
                                    model = childrenTileEntity.imageUrl,
                                    contentScale = ContentScale.FillWidth,
                                    error = painterResource(R.drawable.lib_framework_ic_stationery_cartoon_ract_default),
                                    placeholder = painterResource(R.drawable.lib_framework_ic_stationery_cartoon_ract_default),
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(86f / 80f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            jumpNewAction(
                                                linkType = childrenTileEntity.linkType,
                                                skipName = childrenTileEntity.skipName,
                                                skipValue = childrenTileEntity.skipValue,
                                                subSkipType = childrenTileEntity.subSkipType,
                                                subSkipValue = childrenTileEntity.subSkipValue,
                                                sourceName = "童书馆",
                                                sourceNameComponent = "童书馆_瓷片区"
                                            )

                                            clickTrack {
                                                buildJsonObject {
                                                    put("Page", "童书馆")
                                                    put("Component", "童书馆_瓷片区")
                                                    put("SortNo", "${index + 5}")
                                                    put("EntityType", childrenTileEntity.linkType)
                                                    put("EntityName", childrenTileEntity.skipName)
                                                    put("EntityCode", childrenTileEntity.skipValue)
                                                    put("JumpType", childrenTileEntity.linkType)
                                                    put("JumpName", childrenTileEntity.skipName)
                                                    put("JumpCode", childrenTileEntity.skipValue)
                                                }
                                            }
                                        }
                                )
                            }
                        }
                    }
                }
            }
        }
    } else {
        Spacer(modifier = modifier.height(lego_design_spacing_m))
    }
}

/**
 * 分类 TabLayout
 */
@Composable
fun ChildrenBookCategoryTabContent(
    modifier: Modifier = Modifier,
    childrenBookViewModel: ChildrenBookViewModel = viewModel(),
) {
    val childrenCategoryList = remember { childrenBookViewModel.childrenCategoryList }

    if (childrenCategoryList.isNotEmpty()) {
        val categorySelectIndex by remember { childrenBookViewModel.categorySelectIndex }
        val isStick by remember { childrenBookViewModel.isStick }

        ScrollableTabRow(
            selectedTabIndex = categorySelectIndex,
            contentColor = lego_design_color_line_brand_primary,
            backgroundColor = if (isStick) lego_design_color_background_white else lego_design_color_background_gray_2,
            edgePadding = lego_design_spacing_xxs,
            indicator = {
                Box(
                    Modifier
                        .tabIndicatorOffset(it[categorySelectIndex])
                        .height(2.dp)
                        .padding(horizontal = 42.dp)
                        .background(lego_design_color_line_brand_primary, shape = CircleShape)
                )
            },
            divider = {
                TabRowDefaults.Divider(thickness = 0.dp, color = Color.Transparent)
            },
            modifier = modifier
                .fillMaxWidth()
                .height(40.dp)
                .clip(RoundedCornerShape(topStart = if (isStick) 0.dp else 12.dp, topEnd = if (isStick) 0.dp else 12.dp))
                .background(
                    color = if (isStick) lego_design_color_background_white else lego_design_color_line_gray_2,
                    shape = RoundedCornerShape(topStart = if (isStick) 0.dp else 12.dp, topEnd = if (isStick) 0.dp else 12.dp)
                )
                .onGloballyPositioned { layoutCoordinates ->
                    childrenBookViewModel.updateOffsetTop(layoutCoordinates.positionInWindow().y)
                }
        ) {
            val coroutineScope = rememberCoroutineScope()
            childrenCategoryList.forEachIndexed { index, childrenCategoryEntity ->
                Tab(
                    selected = index == categorySelectIndex,
                    onClick = {
                        coroutineScope.launch {
                            childrenBookViewModel.updateCategorySelectIndex(index)
                            childrenBookViewModel.updateHorizontalPagerSelectIndex(index)
                            childrenBookViewModel.isScrollToStick.value = true
                        }

                        clickTrack {
                            buildJsonObject {
                                put("Page", "童书馆")
                                put("Component", "童书馆_分类栏")
                                put("SortNo", "${index + 1}")
                                put("EntityName", childrenCategoryEntity.categoryName)
                            }
                        }
                    },
                    modifier = Modifier
                        .padding(horizontal = lego_design_spacing_xs)
                ) {
                    LegoText(
                        text = childrenCategoryEntity.categoryName,
                        attribute = if (index == categorySelectIndex) lego_design_title_01_500 else lego_design_label_01_400.copy(lineHeight = 28.sp),
                        color = if (index == categorySelectIndex) lego_design_color_text_icon_black_1 else lego_design_color_text_icon_black_3,
                    )
                }
            }
        }
    }
}

/**
 * 二级分类 TabLayout
 */
@Composable
private fun ChildrenBookSecondCategoryTabContent(
    modifier: Modifier = Modifier,
    childrenBookFeedListViewModel: ChildrenBookFeedListViewModel,
) {
    val secondCategoryList = remember { childrenBookFeedListViewModel.secondCategoryList }

    if (secondCategoryList.isNotEmpty()) {
        val secondCategoryIndex = remember { childrenBookFeedListViewModel.secondCategoryIndex }

        Box(
            modifier = modifier
                .padding(top = lego_design_spacing_xs, bottom = lego_design_spacing_s)
                .padding(start = lego_design_spacing_s)
        ) {
            LegoTabBar(
                chooseIndex = secondCategoryIndex,
                tabBarList = secondCategoryList.map { it.categoryName }.toMutableList(),
                tabBarType = TabBarType.LEVEL_CUSTOM,
                startPadding = 0.dp,
                endPadding = 0.dp,
                indicator = {}
            ) {
                secondCategoryList.forEachIndexed { index, secondCategoryEntity ->
                    LegoText(
                        text = secondCategoryEntity.categoryName,
                        attribute = if (index == secondCategoryIndex.value) lego_design_label_02_500 else lego_design_label_02_400,
                        color = if (index == secondCategoryIndex.value) lego_design_color_line_brand_primary else lego_design_color_text_icon_black_3,
                        modifier = Modifier
                            .padding(end = lego_design_spacing_s)
                            .height(28.dp)
                            .clickable {
                                /* 切换分类时需要将分页初始化 */
                                childrenBookFeedListViewModel.pageNum.value = 1
                                /* 切换分类时需要将列表数据清空 */
                                childrenBookFeedListViewModel.childrenProductList.clear()

                                childrenBookFeedListViewModel.secondCategoryIndex.value = index
                                childrenBookFeedListViewModel.secondCategoryCode.value = secondCategoryList[index].categoryCode

                                childrenBookFeedListViewModel.pagerLoadingState.value = FeedListPagerState.LOADING
                                childrenBookFeedListViewModel.getChildrenBookProductListForCompose(
                                    ChildrenProductListRequest(
                                        pageNum = childrenBookFeedListViewModel.pageNum.value,
                                        categoryCode = if ("-1" == secondCategoryList[index].categoryCode) childrenBookFeedListViewModel.categoryCode.value else secondCategoryList[index].categoryCode
                                    )
                                )

                                clickTrack {
                                    buildJsonObject {
                                        put("Page", "童书馆")
                                        put("Component", "童书馆_分类栏")
                                        put("SortNo", "${index + 1}")
                                        put("EntityName", secondCategoryList[index].categoryName)
                                    }
                                }
                            }
                            .background(
                                color = if (index == secondCategoryIndex.value) lego_design_color_background_brand_primary_2 else lego_design_color_background_white,
                                shape = RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = lego_design_spacing_s, vertical = lego_design_spacing_xxs)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChildrenBookFeedList(
    modifier: Modifier = Modifier,
    childrenBookFeedListViewModel: ChildrenBookFeedListViewModel,
    childrenBookViewModel: ChildrenBookViewModel = viewModel(),
    onShoppingCartClick: (ChildrenProductListResponse.ChildrenProductEntity) -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        val childrenProductList = remember { childrenBookFeedListViewModel.childrenProductList }
        if (childrenProductList.isNotEmpty()) {
            val isLastPage by remember { childrenBookFeedListViewModel.isLastPage }
            val inLoading by remember { childrenBookFeedListViewModel.inLoading }

            val refreshLayoutState = rememberUltraSwipeRefreshState()

            UltraSwipeRefresh(
                state = refreshLayoutState,
                onRefresh = {},
                onLoadMore = {
                    childrenBookFeedListViewModel.toggleLoadingState(true)

                    childrenBookFeedListViewModel.getChildrenBookProductListForCompose(
                        ChildrenProductListRequest(
                            pageNum = childrenBookFeedListViewModel.pageNum.value,
                            categoryCode = if ("-1" == childrenBookFeedListViewModel.secondCategoryCode.value) childrenBookFeedListViewModel.categoryCode.value else childrenBookFeedListViewModel.secondCategoryCode.value
                        )
                    )
                },
                footerIndicator = { SisypheRefreshComponent() },
                headerScrollMode = NestedScrollMode.Translate,
                footerScrollMode = NestedScrollMode.Translate,
                refreshEnabled = false,
                loadMoreEnabled = !isLastPage,
                modifier = Modifier
                    .fillMaxSize()
                    .background(color = lego_design_color_background_gray_2)
            ) {
                val gridState = rememberLazyStaggeredGridState()
                LazyVerticalStaggeredGrid(
                    state = gridState,
                    columns = StaggeredGridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xs),
                    verticalItemSpacing = lego_design_spacing_xs,
                    contentPadding = PaddingValues(start = lego_design_spacing_s, end = lego_design_spacing_s, bottom = lego_design_spacing_xs + lego_design_spacing_s),
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    itemsIndexed(childrenProductList) { index, childrenProductEntity ->
                        ChildrenProductItemComponent(
                            index = index,
                            childrenProductEntity = childrenProductEntity
                        ) {
                            onShoppingCartClick(it)
                        }
                    }

                    item(span = StaggeredGridItemSpan.FullLine) {
                        if (isLastPage) {
                            LegoText(
                                text = "-\u0020到底了\u0020-",
                                attribute = lego_design_label_03_400,
                                color = lego_design_color_text_icon_black_3,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(top = lego_design_spacing_m)
                            )
                        }
                    }
                }

                val isScrollToTop by remember { childrenBookViewModel.isScrollToTop }
                LaunchedEffect(isScrollToTop) {
                    if (isScrollToTop) {
                        try {
                            gridState.animateScrollToItem(0)
                        } catch (ignore: CancellationException) {
                        } finally {
                        }
                    }
                }
            }

            LaunchedEffect(inLoading) {
                refreshLayoutState.isLoading = inLoading
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.TopCenter)
                    .background(color = Color.White)
            ) {
                Image(
                    painter = painterResource(id = com.sisyphe.framework.R.mipmap.lib_framework_v2_no_data),
                    contentDescription = null,
                    contentScale = ContentScale.Inside,
                    modifier = Modifier
                        .padding(top = lego_design_spacing_xl * 2)
                        .fillMaxWidth(),
                )
                LegoText(
                    text = "暂无内容，先看看别的吧",
                    attribute = lego_design_label_03_400,
                    color = lego_design_color_text_icon_black_4,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = lego_design_spacing_s)
                )
            }
        }
    }
}

/**
 * 童书馆Feed流容器
 */
@Composable
fun ChildrenFeedContent(
    modifier: Modifier = Modifier,
    childrenBookViewModel: ChildrenBookViewModel = viewModel(),
    onShoppingCartClick: (ChildrenProductListResponse.ChildrenProductEntity) -> Unit
) {
    val childrenCategoryList = remember { childrenBookViewModel.childrenCategoryList }
    if (childrenCategoryList.isNotEmpty()) {
        val horizontalPagerIndex by remember { childrenBookViewModel.horizontalPagerSelectIndex }
        val categorySelectIndex by remember { childrenBookViewModel.categorySelectIndex }
        val pagerState = rememberPagerState { childrenCategoryList.size }
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 0,
            snapPosition = SnapPosition.Center,
            modifier = modifier
                .fillMaxSize()
                .background(color = lego_design_color_background_gray_2)
        ) {
            val categoryEntity = childrenCategoryList[it]
            val childrenFeedListViewModel: ChildrenBookFeedListViewModel = viewModel(key = categoryEntity.categoryCode)
            childrenFeedListViewModel.getChildrenBookProductListTag.observeAsState()

            childrenFeedListViewModel.categoryCode.value = categoryEntity.categoryCode
            childrenFeedListViewModel.insertSecondCategoryList(categoryEntity.childList)

            val pagerLoadingState by remember { childrenFeedListViewModel.pagerLoadingState }

            Column(modifier = Modifier.fillMaxSize()) {
                ChildrenBookSecondCategoryTabContent(childrenBookFeedListViewModel = childrenFeedListViewModel)
                Box(modifier = Modifier.fillMaxSize()) {
                    when (pagerLoadingState) {
                        FeedListPagerState.IDLE -> {
                            LegoText(
                                text = "骨架图",
                                attribute = lego_design_title_01_500,
                                color = lego_design_color_text_icon_black_1,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }

                        FeedListPagerState.LOADING -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(color = Color.White)
                                    .align(Alignment.TopCenter)
                            ) {
                                SisypheRefreshComponent(
                                    modifier = Modifier
                                        .fillMaxHeight(.35f)
                                        .align(alignment = Alignment.CenterHorizontally)
                                )
                            }
                        }

                        FeedListPagerState.LOAD_SUCCESS,
                        FeedListPagerState.LOAD_FAILURE -> {
                            ChildrenBookFeedList(childrenBookFeedListViewModel = childrenFeedListViewModel) { childrenProductEntity ->
                                onShoppingCartClick(childrenProductEntity)
                            }
                        }
                    }
                }
            }

            LaunchedEffect(Unit) {
                /* 进入组合时检测到该页面还没请求过数据则开始请求 */
                if (FeedListPagerState.IDLE == pagerLoadingState) {
                    childrenFeedListViewModel.pagerLoadingState.value = FeedListPagerState.LOADING
                    childrenFeedListViewModel.getChildrenBookProductListForCompose(
                        ChildrenProductListRequest(
                            pageNum = 1,
                            categoryCode = categoryEntity.categoryCode
                        )
                    )
                }
            }

            val inRefreshing by remember { childrenBookViewModel.inRefreshing }
            LaunchedEffect(inRefreshing) {
                if (inRefreshing) {
                    /* 检测到外部刷新时，内部则将分页重置并进行刷新 */
                    childrenFeedListViewModel.pageNum.value = 1
                    childrenFeedListViewModel.childrenProductList.clear()

                    childrenFeedListViewModel.getChildrenBookProductListForCompose(
                        ChildrenProductListRequest(
                            pageNum = 1,
                            categoryCode = categoryEntity.categoryCode
                        )
                    )
                }
            }
        }

        LaunchedEffect(pagerState.currentPage) {
            if (pagerState.currentPage != categorySelectIndex) {
                pagerState.animateScrollToPage(pagerState.currentPage)
                childrenBookViewModel.updateCategorySelectIndex(pagerState.currentPage)
            }
        }

        LaunchedEffect(horizontalPagerIndex) {
            pagerState.animateScrollToPage(horizontalPagerIndex)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChildrenProductItemComponent(
    modifier: Modifier = Modifier,
    index: Int,
    childrenProductEntity: ChildrenProductListResponse.ChildrenProductEntity,
    onShoppingCartClick: (ChildrenProductListResponse.ChildrenProductEntity) -> Unit
) {
    Column(
        modifier = modifier
            .background(color = Color.White, shape = RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .clickable {
                ARouter
                    .getInstance()
                    .build(Router.ActivityScope.COMMODITY_MATERIAL_ACTIVITY)
                    .withString(CommonConstant.BundleKey.SPU_CODE, childrenProductEntity.spuCode)
                    .withString(CommonConstant.BundleKey.SOURCE_FROM, "童书馆")
                    .withString(CommonConstant.BundleKey.SOURCE_FROM_COMPONENT, "童书馆_分类卡片瀑布流")
                    .navigation()

                clickTrack {
                    buildJsonObject {
                        put("Page", "童书馆")
                        put("Component", "童书馆_商品卡片瀑布流")
                        put("SortNo", "${index + 1}")
                        put("EntityType", "商品SPU")
                        put("EntityName", childrenProductEntity.title)
                        put("EntityCode", childrenProductEntity.spuCode)
                        put("JumpType", "商品SPU")
                        put("JumpName", childrenProductEntity.title)
                        put("JumpCode", childrenProductEntity.spuCode)
                    }
                }
            }
    ) {
        val firstImage = childrenProductEntity.appDetailFirstImage
        val coverImage = childrenProductEntity.appImage

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .background(color = if (childrenProductEntity.hasVideo) lego_design_color_text_icon_black_1 else lego_design_color_background_white)
        ) {
            if (firstImage.isNotEmpty()) {
                LegoImage(
                    model = firstImage,
                    contentScale = ContentScale.FillWidth,
                    error = painterResource(R.drawable.lib_framework_ic_stationery_cartoon_ract_default),
                    placeholder = painterResource(R.drawable.lib_framework_ic_stationery_cartoon_ract_default),
                    modifier = Modifier.aspectRatio(1f)
                )
            } else {
                LegoImage(
                    model = coverImage,
                    error = painterResource(R.mipmap.lib_framework_ic_default_one),
                    placeholder = painterResource(R.mipmap.lib_framework_ic_default_one),
                    modifier = Modifier
                        .padding(horizontal = 40.dp, vertical = 20.dp)
                        .aspectRatio(2f / 3f)
                        .background(color = Color.White)
                )
            }

            if (childrenProductEntity.hasVideo) {
                Image(
                    painter = painterResource(R.drawable.ic_play_circle_nomal),
                    contentDescription = null,
                    modifier = Modifier
                        .size(40.dp)
                        .align(Alignment.Center)
                )
            }
        }

        HorizontalDivider(
            thickness = .5.dp,
            color = lego_design_color_line_gray_2
        )

        Column(
            modifier = Modifier
                .padding(top = lego_design_spacing_xs, bottom = lego_design_spacing_xxxs)
                .padding(horizontal = lego_design_spacing_xs)
                .fillMaxWidth()
        ) {
            if (childrenProductEntity.title.isNotEmpty()) {
                LegoText(
                    text = childrenProductEntity.title,
                    attribute = lego_design_label_02_500,
                    color = lego_design_color_text_icon_black_1,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (childrenProductEntity.recommendInfo.isNotEmpty()) {
                LegoText(
                    text = childrenProductEntity.recommendInfo,
                    attribute = lego_design_label_02_400,
                    color = lego_design_color_text_icon_black_3,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = lego_design_spacing_xxxs)
                )
            }

            if (childrenProductEntity.marketingTagList.isNotEmpty()) {
                FlowRow(
                    maxLines = 1,
                    horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xxs),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = lego_design_spacing_xxxs),
                ) {
                    if (childrenProductEntity.presale) {
                        LegoText(
                            text = "预售",
                            attribute = lego_design_label_05_400,
                            color = lego_design_color_text_icon_white_1,
                            modifier = Modifier
                                .background(color = lego_design_color_text_icon_brand_tertiary, shape = RoundedCornerShape(2.dp))
                                .padding(horizontal = lego_design_spacing_xxs)
                        )
                    }
                    childrenProductEntity.marketingTagList.forEach { marketingTag ->
                        LegoText(
                            text = marketingTag,
                            attribute = lego_design_label_05_400,
                            color = lego_design_color_text_icon_brand_tertiary,
                            modifier = Modifier
                                .border(width = .5.dp, color = lego_design_color_line_brand_tertiary, shape = RoundedCornerShape(2.dp))
                                .padding(horizontal = lego_design_spacing_xxxs)
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(top = lego_design_spacing_xxxs)
                    .fillMaxWidth()
                    .height(32.dp)
            ) {
                LegoPriceText(
                    price = childrenProductEntity.price,
                    symbolAttribute = lego_design_price_05_400.copy(fontWeight = FontWeight.Bold),
                    integerAttribute = lego_design_price_04_600.copy(fontWeight = FontWeight.Bold),
                    decimalAttribute = lego_design_price_05_600.copy(fontWeight = FontWeight.Bold),
                    color = lego_design_color_text_icon_brand_tertiary,
                )

                val context = LocalContext.current
                IconButton(
                    onClick = {
                        LoginJumpUtils.isLoginJump(context) {
                            onShoppingCartClick(childrenProductEntity)
                        }
                    },
                    modifier = Modifier
                        .fillMaxHeight()
                        .aspectRatio(1f, true)
                ) {
                    Icon(
                        imageVector = Lego.Default.ShoppingCart(),
                        contentDescription = null,
                        tint = lego_design_color_line_brand_primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}