package com.sisyphe.mobile.component

import android.app.Application
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.AnimeViewModel
import com.lego.basic.LegoImage
import com.lego.basic.LegoResizeImage
import com.lego.basic.LegoText
import com.lego.basic.dpToPx
import com.lego.design.Lego
import com.lego.design.lego_design_color_line_gray_1
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_white_1
import com.lego.design.lego_design_label_05_500
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xl
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.sisyphe.framework.actualWidth
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.gaea.pojo.response.ActivityBannerModule
import com.sisyphe.gaea.pojo.response.AnimeCategoryModule
import com.sisyphe.gaea.pojo.response.BannerEntity
import com.sisyphe.gaea.pojo.response.BannerModule
import com.sisyphe.gaea.pojo.response.IpBannerModule
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.jsonInit
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.serialization.json.decodeFromJsonElement

@Composable
internal fun FirstScreenComponent(firstScreenViewModel: FirstScreenViewModel = viewModel()) {
    Column(modifier = Modifier.fillMaxWidth()) {
        val animeDetailEntityList = remember { firstScreenViewModel.animeDetailEntityList }
        var ipBannerSize by remember { mutableIntStateOf(0) }

        animeDetailEntityList.forEach {
            when (it.cardID) {
                30001 -> {
                    /* 分类栏 */
                    Spacer(modifier = Modifier.height(lego_design_spacing_s))
                    CategoryComponent(categoryList = it.categoryList, categoryCode = it.ext)
                }

                30002 -> {
                    /* Banner */
                    Spacer(modifier = Modifier.height(lego_design_spacing_s))
                    BannerComponent(bannerEntityList = it.bannerList)
                }

                30003 -> {
                    /* IP 楼层 */
                    Spacer(modifier = Modifier.height(lego_design_spacing_s))
                    IpBannerComponent(ipBannerList = it.ipBannerList)
                    if (4 < ipBannerSize) {
                        Spacer(modifier = Modifier.height(lego_design_spacing_xs))
                        IpBannerIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                    }
                }

                30004 -> {
                    /* 活动楼层 */
                    Spacer(modifier = Modifier.height(lego_design_spacing_s))
                    ActivityBannerComponent(activityFloorList = it.activityBannerList)

                    if (ipBannerSize in 0..4) {
                        Spacer(modifier = Modifier.height(lego_design_spacing_xl - lego_design_spacing_xs))
                    } else {
                        Spacer(modifier = Modifier.height(lego_design_spacing_xxs))
                    }
                }
            }
        }

        SideEffect {
            ipBannerSize = animeDetailEntityList.find { it.ipBannerList.isNotEmpty() }?.ipBannerList?.size ?: 0
        }
    }
}

@Composable
private fun IpBannerIndicator(
    modifier: Modifier = Modifier,
    firstScreenViewModel: FirstScreenViewModel = viewModel(),
) {
    val scrollOffset by remember { firstScreenViewModel.scrollOffset }

    Box(
        modifier = modifier
            .width(36.dp)
            .height(4.dp)
            .background(color = lego_design_color_line_gray_2, shape = CircleShape)
    ) {
        Canvas(
            modifier = Modifier
                .width(12.dp)
                .height(4.dp)
        ) {
            drawRoundRect(
                color = lego_design_color_line_gray_1,
                topLeft = Offset.Zero.copy(x = scrollOffset * (36.dp - 12.dp).toPx()),
                size = Size.Zero.copy(width = 12.dp.toPx(), height = 4.dp.toPx()),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
        }
    }
}

@Composable
private fun CategoryComponent(
    firstScreenViewModel: FirstScreenViewModel = viewModel(),
    categoryList: List<BannerEntity>,
    categoryCode: String?
) {
    firstScreenViewModel.backgroundColor

    val itemWidth = 66.dp.actualWidth()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
    ) {
        LazyRow(
            modifier = Modifier
                .weight(1f)
                .align(Alignment.CenterVertically)
        ) {
            itemsIndexed(categoryList) { _, item ->
                Box(
                    modifier = Modifier
                        .padding(start = lego_design_spacing_s)
                        .width(itemWidth)
                        .aspectRatio(66.dp / 36.dp)
                        .background(color = Color.White, shape = RoundedCornerShape(8.dp))
                        .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                            jumpNewAction(
                                linkType = item.linkType,
                                skipValue = item.skipValue,
                                subSkipValue = item.subSkipValue,
                                subSkipType = "${item.subSkipType}",
                                skipName = item.skipName,
                                sourceName = "动漫馆",
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    LegoResizeImage(
                        model = item.imgUrl,
                        modifier = Modifier
                            .fillMaxSize()
                            .aspectRatio(66f / 36f)
                            .clip(RoundedCornerShape(8.dp)),
                        resize = 66.dp,
                        quality = 70,
                        contentScale = ContentScale.FillBounds,
                        placeholder = painterResource(id = R.drawable.lib_market_ic_anime_category_default),
                        error = painterResource(id = R.drawable.lib_market_ic_anime_category_default),
                    )
                }
            }
        }

        Column(modifier = Modifier
            .fillMaxHeight()
            .padding(horizontal = lego_design_spacing_s)
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                if (null != categoryCode) {
                    ARouter
                        .getInstance()
                        .build(Router.ActivityScope.allCategorys)
                        .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_CODE, categoryCode)
                        .withBoolean(CommonConstant.BundleKey.IS_CALLBACK, false)
                        .withBoolean(CommonConstant.BundleKey.DEAL_POINT, false)
                        .navigation()
                }
            }
        ) {
            Icon(
                imageVector = Lego.Default.Hamburger(),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = Color.White
            )

            LegoText(
                text = "全部",
                attribute = lego_design_label_05_500,
                color = lego_design_color_text_icon_white_1,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(24.dp)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BannerComponent(firstScreenViewModel: FirstScreenViewModel = viewModel(), bannerEntityList: List<BannerEntity>) {
    val bannerIndicator by remember { firstScreenViewModel.bannerIndicator }

    if (bannerEntityList.isNotEmpty()) {
        val itemCount = bannerEntityList.size
        val doubleItemCount = if (1 < itemCount) {
            itemCount shl 10
        } else {
            itemCount
        }

        val pagerState = rememberPagerState(initialPage = bannerIndicator) { doubleItemCount }

        val bannerAutoPlay by remember { firstScreenViewModel.bannerAutoPlay }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2.5f),
            contentAlignment = Alignment.Center
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                    },
                contentPadding = PaddingValues(horizontal = lego_design_spacing_s),
                pageSpacing = lego_design_spacing_s
            ) {
                firstScreenViewModel.updateBannerIndicator(it % itemCount)
                val bannerEntity = bannerEntityList[it % itemCount]

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                            jumpNewAction(
                                linkType = bannerEntity.linkType,
                                skipValue = bannerEntity.skipValue,
                                subSkipValue = bannerEntity.subSkipValue,
                                subSkipType = "${bannerEntity.subSkipType}",
                                skipName = bannerEntity.skipName,
                                sourceName = "动漫馆",
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    LegoResizeImage(
                        model = bannerEntity.imgUrl,
                        placeholder = painterResource(id = R.drawable.lib_framework_banner_white_pld_rectangle),
                        error = painterResource(id = R.drawable.lib_framework_banner_white_pld_rectangle),
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(color = Color.Transparent)
                            .clip(shape = RoundedCornerShape(8.dp)),
                        resize = with(LocalConfiguration.current) {
                            screenWidthDp.dp
                        },
                        quality = 70,
                    )
                }

                LaunchedEffect(key1 = it) {
                    /* 曝光埋点 */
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
                ensureActive()
                try {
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

@Composable
private fun IpBannerComponent(
    firstScreenViewModel: FirstScreenViewModel = viewModel(),
    ipBannerList: List<BannerEntity>,
) {
    val itemWidth = with(LocalConfiguration.current) {
        remember {
            (screenWidthDp.dp - lego_design_spacing_xs * 3 - lego_design_spacing_s * 2) / 4
        }
    }

    val totalWidth = with(LocalConfiguration.current) {
        (ipBannerList.size * itemWidth + lego_design_spacing_xs * 3 + lego_design_spacing_s * 2 - screenWidthDp.dp).dpToPx()
    }

    val ipBannerIndex by remember { firstScreenViewModel.ipBannerIndex }

    val lazyListState = rememberLazyListState(initialFirstVisibleItemIndex = ipBannerIndex)

    LazyRow(
        state = lazyListState,
        contentPadding = PaddingValues(horizontal = lego_design_spacing_s),
        horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xs),
        modifier = Modifier
            .fillMaxWidth()
    ) {
        itemsIndexed(ipBannerList) { _, item ->
            LegoResizeImage(
                model = item.imgUrl,
                modifier = Modifier
                    .width(itemWidth)
                    .aspectRatio(86f / 146f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                        jumpNewAction(
                            linkType = item.linkType,
                            skipValue = item.skipValue,
                            subSkipValue = item.subSkipValue,
                            subSkipType = "${item.subSkipType}",
                            skipName = item.skipName,
                            sourceName = "动漫馆",
                        )
                    },
                error = painterResource(id = R.drawable.lib_market_ic_anime_ip_banner_default),
                placeholder = painterResource(id = R.drawable.lib_market_ic_anime_ip_banner_default),
                resize = itemWidth,
                quality = 70,
                contentScale = ContentScale.FillBounds
            )
        }
    }

    LaunchedEffect(key1 = lazyListState) {
        snapshotFlow {
            lazyListState.firstVisibleItemIndex * (lazyListState.layoutInfo.visibleItemsInfo.firstOrNull()?.size ?: 0) + lazyListState.firstVisibleItemScrollOffset
        }.distinctUntilChanged()
            .collect { offset ->
                firstScreenViewModel.updateScrollOffset((offset / totalWidth).coerceIn(0.0f, 1.0f))
            }
    }

    LaunchedEffect(key1 = lazyListState) {
        snapshotFlow { lazyListState.firstVisibleItemIndex }
            .collect { index ->
                firstScreenViewModel.updateIpBannerIndex(index)
            }
    }
}

@Composable
private fun ActivityBannerComponent(firstScreenViewModel: FirstScreenViewModel = viewModel(), activityFloorList: List<BannerEntity>) {
    val itemWidth = with(LocalConfiguration.current) {
        remember { (screenWidthDp.dp - lego_design_spacing_xs * 2 - lego_design_spacing_s * 2) / 3 }
    }

    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = lego_design_spacing_s),
        horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xs)
    ) {
        itemsIndexed(activityFloorList) { index, item ->
            Box(
                modifier = Modifier
                    .width(itemWidth)
                    .aspectRatio(116f / 58f)
                    .background(color = Color(0x80B7F4F4), shape = RoundedCornerShape(8.dp))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        if (index == activityFloorList.lastIndex) {
                            ARouter
                                .getInstance()
                                .build(Router.ActivityScope.animeDoingsActivity)
                                .navigation()
                        } else {
                            jumpNewAction(
                                linkType = item.linkType,
                                skipValue = item.skipValue,
                                subSkipValue = item.subSkipValue,
                                subSkipType = "${item.subSkipType}",
                                skipName = item.skipName,
                                sourceName = "动漫馆",
                            )
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                LegoImage(
                    model = item.imgUrl,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(8.dp)),
                    placeholder = painterResource(id = R.drawable.lib_market_ic_anime_activity_banner_default),
                    error = painterResource(id = R.drawable.lib_market_ic_anime_activity_banner_default),
                    contentScale = ContentScale.FillBounds
                )
            }
        }
    }
}

internal class FirstScreenViewModel(application: Application) : AnimeViewModel(application) {
    val animeDetailEntityList = mutableStateListOf<AnimeDetailEntity>()
    var inRefreshing = mutableStateOf(false)

    val tag = MediatorLiveData<Unit>().apply {
        addSource(doGetAnimeDetailOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    response.response?.let {
                        it.data.apply {
                            updateBackgroundColor(this.properties.topBackgroundColor)

                            animeDetailEntityList.clear()

                            this.cartList.forEach { animeCardModule ->
                                when (val cardID = animeCardModule.cardID) {
                                    30001 -> {
                                        animeCardModule.info?.let { jsonElement ->
                                            val animeCategoryModule = jsonInit().decodeFromJsonElement<AnimeCategoryModule>(jsonElement)
                                            animeDetailEntityList.add(
                                                AnimeDetailEntity(
                                                    cardID = cardID,
                                                    categoryList = animeCategoryModule.categoryList,
                                                    ext = animeCategoryModule.animeCategoryCode
                                                )
                                            )
                                        }
                                    }

                                    30002 -> {
                                        animeCardModule.info?.let { jsonElement ->
                                            val bannerEntity = jsonInit().decodeFromJsonElement<BannerModule>(jsonElement)
                                            animeDetailEntityList.add(
                                                AnimeDetailEntity(
                                                    cardID = cardID,
                                                    bannerList = bannerEntity.bannerList
                                                )
                                            )
                                        }
                                    }

                                    30003 -> {
                                        animeCardModule.info?.let { jsonElement ->
                                            val ipBannerEntity = jsonInit().decodeFromJsonElement<IpBannerModule>(jsonElement)
                                            animeDetailEntityList.add(
                                                AnimeDetailEntity(
                                                    cardID = cardID,
                                                    ipBannerList = ipBannerEntity.ipFloorList
                                                )
                                            )
                                        }
                                    }

                                    30004 -> {
                                        animeCardModule.info?.let { jsonElement ->
                                            val activityBannerEntity = jsonInit().decodeFromJsonElement<ActivityBannerModule>(jsonElement)
                                            animeDetailEntityList.add(
                                                AnimeDetailEntity(
                                                    cardID = cardID,
                                                    activityBannerList = activityBannerEntity.activityFloorList
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            toggleRefreshing(false)
        }
    }

    fun toggleRefreshing(inRefreshing: Boolean) {
        this.inRefreshing.value = inRefreshing
    }

    val backgroundColor = mutableStateOf(Color(0xFFFFFFFF))

    private fun updateBackgroundColor(color: String) {
        try {
            this.backgroundColor.value = Color(android.graphics.Color.parseColor(color))
        } catch (e: Exception) {
            this.backgroundColor.value = Color(android.graphics.Color.parseColor("#FFFFFF"))
        }
    }

    val bannerIndicator = mutableIntStateOf(0)

    fun updateBannerIndicator(bannerIndicator: Int) {
        this.bannerIndicator.intValue = bannerIndicator
    }

    val bannerAutoPlay = mutableStateOf(true)

    fun setBannerAutoPlay(bannerAutoPlay: Boolean) {
        if (this.bannerAutoPlay.value != bannerAutoPlay) {
            this.bannerAutoPlay.value = bannerAutoPlay
        }
    }

    val scrollOffset = mutableFloatStateOf(0f)

    fun updateScrollOffset(scrollOffset: Float) {
        this.scrollOffset.floatValue = scrollOffset
    }

    var ipBannerIndex = mutableIntStateOf(0)

    fun updateIpBannerIndex(ipBannerIndex: Int) {
        this.ipBannerIndex.intValue = ipBannerIndex
    }
}

internal data class AnimeDetailEntity(
    val cardID: Int = 0,
    val categoryList: List<BannerEntity> = arrayListOf(),
    val bannerList: List<BannerEntity> = arrayListOf(),
    val ipBannerList: List<BannerEntity> = arrayListOf(),
    val activityBannerList: List<BannerEntity> = arrayListOf(),
    val ext: String? = null,
)