package com.sisyphe.mobile.components

import android.app.Application
import android.content.Context
import android.os.Vibrator
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.NdexGroupViewModel
import com.lego.basic.LegoResizeImage
import com.lego.basic.LegoText
import com.lego.button.LegoTextButton
import com.lego.button.LegoTextButtonSize
import com.lego.design.Lego
import com.lego.design.lego_design_color_background_gray_4
import com.lego.design.lego_design_color_line_gray_1
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_brand_tertiary
import com.lego.design.lego_design_color_text_icon_white_3
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_label_04_400
import com.lego.design.lego_design_label_06_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxxs
import com.lego.design.lego_design_title_serif_02_600
import com.lego.design.lego_design_title_serif_03_600
import com.lt.compose_views.refresh_layout.RefreshContentStateEnum
import com.lt.compose_views.refresh_layout.RefreshLayout
import com.lt.compose_views.refresh_layout.rememberRefreshLayoutState
import com.lt.compose_views.util.ComposePosition
import com.poseidon.Poseidon
import com.sisyphe.framework.CountDownComponent
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.actualWidth
import com.sisyphe.framework.jump.HeavySelectTab
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.gaea.pojo.response.HeavyProductListResponse
import com.sisyphe.gaea.pojo.response.TileInfo
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.ui.util.getHeavyDetail
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Composable
fun HeavyComponent(
    modifier: Modifier = Modifier,
    viewModelStoreOwner: ViewModelStoreOwner,
    heavyViewModel: HeavyViewModel = viewModel(),
    onHighlightStateChangeListener: (id: Int) -> Unit = { _ -> },
    onWantedStateChangeListener: (id: Int, wanted: Boolean, wantedNumber: Int) -> Unit = { _, _, _ -> }
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .padding(top = lego_design_spacing_s)
                .fillMaxWidth()
                .height(36.dp)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(modifier = Modifier.fillMaxHeight()) {
                LegoText(
                    text = "重磅推荐",
                    attribute = lego_design_title_serif_02_600,
                    color = lego_design_color_text_icon_black_1,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                )
            }

            TileComponent(
                heavyViewModel = heavyViewModel,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )

            Box(modifier = Modifier.fillMaxHeight()) {
                LegoTextButton(
                    contentStr = "更多",
                    size = LegoTextButtonSize.SIZE_M,
                    color = lego_design_color_text_icon_black_3,
                    iconRight = { Icon(imageVector = Lego.Default.ChevronRight(), contentDescription = null, tint = lego_design_color_text_icon_black_3) },
                    modifier = Modifier.align(Alignment.BottomEnd),
                ) {
                    trackLambda("MainPageMajorReleaseAreaReleaseCalendarButtonClick")
                    ARouter.getInstance().build(Router.ActivityScope.heavyAggregateActivity)
                        .withParcelable(CommonConstant.BundleKey.SELECT_TAB, HeavySelectTab.Heavy)
                        .navigation()
                }
            }

            LaunchedEffect(Unit) {
                heavyViewModel.doGetTileForCompose()
            }
        }

        val heavyList = remember { heavyViewModel.heavyList }
        val highlightIndex by remember { heavyViewModel.highlight }
        val context = LocalContext.current

        val lazyRowListState = rememberLazyListState(initialFirstVisibleItemIndex = highlightIndex)

        val refreshLayoutState = rememberRefreshLayoutState {
            this.setRefreshState(RefreshContentStateEnum.Stop)

            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            vibrator.vibrate(100)

            trackLambda("MainPageMajorReleaseAreaReleaseCalendarButtonClick")
            ARouter.getInstance().build(Router.ActivityScope.heavyAggregateActivity)
                .withParcelable(CommonConstant.BundleKey.SELECT_TAB, HeavySelectTab.Heavy)
                .navigation()
        }

        RefreshLayout(
            refreshContentThreshold = 54.dp,
            refreshContent = {
                Row(
                    modifier = Modifier
                        .width(154.dp)
                        .fillMaxHeight()
                        .padding(top = 36.dp),
                ) {
                    Image(
                        painter = painterResource(R.mipmap.ic_refresh_right),
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier
                            .width(54.dp)
                            .fillMaxHeight()
                    )
                    Box(
                        modifier = Modifier
                            .width(100.dp)
                            .fillMaxHeight()
                            .background(color = lego_design_color_background_gray_4)
                    )
                }
            },
            composePosition = ComposePosition.End,
            refreshLayoutState = refreshLayoutState,
            modifier = Modifier.fillMaxWidth()
        ) {
            LazyRow(
                state = lazyRowListState,
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_s),
                contentPadding = PaddingValues(horizontal = lego_design_spacing_m),
                flingBehavior = rememberSnapFlingBehavior(
                    lazyListState = lazyRowListState,
                    snapPosition = SnapPosition.Start
                )
            ) {
                itemsIndexed(items = heavyList) { index, heavyItem ->
                    HeavyCardComponent(
                        viewModelStoreOwner = viewModelStoreOwner,
                        index = index,
                        heavyProductListEntity = heavyItem,
                        onWantedStateChangeListener = onWantedStateChangeListener
                    )
                }
            }
        }

        LaunchedEffect(highlightIndex) {
            snapshotFlow { highlightIndex }
                .collect { page ->
                    lazyRowListState.scrollToItem(page)
//                    lazyRowListState.animateScrollToItem(page)
                }
        }

        LaunchedEffect(lazyRowListState.firstVisibleItemIndex) {
            snapshotFlow { lazyRowListState.firstVisibleItemIndex }
                .collect { page ->
                    onHighlightStateChangeListener(heavyList[page].goods[0].releaseCalendarId)
                }
        }
    }
}


@Composable
private fun HeavyCardComponent(
    viewModelStoreOwner: ViewModelStoreOwner,
    index: Int,
    heavyProductListEntity: HeavyProductListResponse.HeavyProductListEntity,
    onWantedStateChangeListener: (id: Int, wanted: Boolean, wantedNumber: Int) -> Unit = { _, _, _ -> }
) {
    Column(
        modifier = Modifier
            .width(200.dp.actualWidth())
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                trackLambda("MainPageMajorReleaseAreaGoodsCardClick") {
                    buildJsonObject {
                        put("MajorReleaseId", heavyProductListEntity.goods[0].releaseCalendarId)
                        put("DisplaySortNo", (index + 1))
                    }
                }
                val diffServiceLocalTimeMillis = System.currentTimeMillis() - Poseidon.getLong(CommonConstant.SpKey.SYSTEM_TIME_DURING_LOCAL_TIME, 0L)
                if (
                    heavyProductListEntity.goods[0].cardLinkType == 2
                    && heavyProductListEntity.goods[0].cardLinkStartTimeStamp < diffServiceLocalTimeMillis
                    && heavyProductListEntity.goods[0].cardLinkEndTimeStamp > diffServiceLocalTimeMillis
                ) {
                    //走通用跳转逻辑
                    jumpNewAction(
                        linkType = heavyProductListEntity.goods[0].linkType,
                        skipName = heavyProductListEntity.goods[0].skipName,
                        skipValue = heavyProductListEntity.goods[0].skipValue,
                        subSkipType = heavyProductListEntity.goods[0].subSkipType,
                        subSkipValue = heavyProductListEntity.goods[0].subSkipValue
                    )
                } else {
                    //重磅详情
                    ARouter
                        .getInstance()
                        .build(Router.ActivityScope.activityWebActivity)
                        .withSerializable(CommonConstant.BundleKey.COME_FROM_INFO, CommonConstant.Scene.ACTIVITY_LINK)
                        .withString(CommonConstant.BundleKey.HYBRID_URL, getHeavyDetail(heavyProductListEntity.goods[0].releaseCalendarId))
                        .navigation()
                }
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = lego_design_spacing_xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (heavyProductListEntity.goods[0].enableCountdown) {
                val saleTimestamp = heavyProductListEntity.goods[0].saleTimeStamp
                val systemTimestamp = System.currentTimeMillis() + Poseidon.getLong(CommonConstant.SpKey.SYSTEM_TIME_DURING_LOCAL_TIME, 0L)
                val differenceTime = saleTimestamp - systemTimestamp
                var isCountDownVisible by remember { mutableStateOf(true) }

                if (0L == saleTimestamp || 0L >= differenceTime && isCountDownVisible) {
                    LegoText(
                        text = heavyProductListEntity.goods[0].showDateTime,
                        attribute = lego_design_label_03_400,
                        color = lego_design_color_text_icon_black_3
                    )
                } else {
                    if (isCountDownVisible) {
                        CountDownComponent(
                            viewModelStoreOwner = viewModelStoreOwner,
                            id = heavyProductListEntity.goods[0].releaseCalendarId,
                            differenceTime = differenceTime
                        ) {
                            isCountDownVisible = false
                        }
                    } else {
                        LegoText(
                            text = "今天",
                            attribute = lego_design_label_03_400,
                            color = lego_design_color_text_icon_black_3
                        )
                    }
                }
            } else {
                LegoText(
                    text = heavyProductListEntity.goods[0].showDateTime,
                    attribute = lego_design_label_03_400,
                    color = lego_design_color_text_icon_black_3
                )
            }

            HorizontalDivider(
                modifier = Modifier
                    .padding(start = lego_design_spacing_xs),
                thickness = .5.dp,
                color = lego_design_color_line_gray_1
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(200f / 284f)
                .clip(RoundedCornerShape(8.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(200f / 220f)
                    .align(Alignment.TopCenter),
                contentAlignment = Alignment.Center
            ) {
                LegoResizeImage(
                    model = heavyProductListEntity.goods[0].homeImageUrl,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                    placeholder = painterResource(R.mipmap.ic_media_control_placeholder),
                    error = painterResource(R.mipmap.ic_media_control_placeholder),
                    resize = 200.dp.actualWidth()
                )

                if (heavyProductListEntity.goods[0].homeVideoUrl.isNotEmpty()) {
                    Image(imageVector = ImageVector.vectorResource(R.drawable.layout_heavy_adapter_view_ic_play), contentDescription = null)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .aspectRatio(200f / 104f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(200f / 40f)
                        .background(
                            brush = Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0f),
                                    Color(android.graphics.Color.parseColor(heavyProductListEntity.goods[0].homeBackgroundColor)),
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(200f / 64f)
                        .background(color = Color(android.graphics.Color.parseColor(heavyProductListEntity.goods[0].homeBackgroundColor)))
                        .padding(horizontal = lego_design_spacing_s),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xs)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(lego_design_spacing_xxxs)
                    ) {
                        LegoText(
                            text = heavyProductListEntity.goods[0].homeTitle,
                            attribute = lego_design_title_serif_03_600,
                            color = if (1 == heavyProductListEntity.goods[0].homeTextColor) Color.White else lego_design_color_text_icon_black_1,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        LegoText(
                            text = heavyProductListEntity.goods[0].homeSubTitle,
                            attribute = lego_design_label_04_400,
                            color = if (1 == heavyProductListEntity.goods[0].homeTextColor) lego_design_color_text_icon_white_3 else lego_design_color_text_icon_black_3,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(40.dp.actualWidth())
                            .aspectRatio(40f / 24f)
                    ) {
                        WantedButtonComponent(
                            isLight = 1 == heavyProductListEntity.goods[0].homeTextColor,
                            isWanted = heavyProductListEntity.goods[0].wanted,
                            wantNum = heavyProductListEntity.goods[0].wantedNum,
                            onWantedStateChangeListener = { wanted, wantedNumber ->
                                onWantedStateChangeListener(heavyProductListEntity.goods[0].releaseCalendarId, wanted, wantedNumber)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WantedButtonComponent(
    isLight: Boolean = false,
    isWanted: Boolean = false,
    wantNum: Int = 0,
    modifier: Modifier = Modifier,
    onWantedStateChangeListener: (wanted: Boolean, wantedNumber: Int) -> Unit = { _, _ -> }
) {
    var isWantedInternal by remember { mutableStateOf(isWanted) }
    var wantNumInternal by remember { mutableIntStateOf(wantNum) }
    val context = LocalContext.current

    Box(
        modifier = modifier
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                LoginJumpUtils.isLoginJump(context) {
                    if (isWantedInternal) {
                        wantNumInternal -= 1
                    } else {
                        wantNumInternal += 1
                    }
                    isWantedInternal = !isWantedInternal

                    onWantedStateChangeListener(isWantedInternal, wantNumInternal)
                }
            }
    ) {
        if (isWantedInternal) {
            Icon(
                imageVector = if (0 < wantNumInternal) ImageVector.vectorResource(R.drawable.gap_like_filled) else ImageVector.vectorResource(R.drawable.like_filled),
                contentDescription = null,
                modifier = Modifier.size(24.dp.actualWidth()),
                tint = lego_design_color_text_icon_brand_tertiary
            )

//            val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.heavy_want_dark))
//            val progress by animateLottieCompositionAsState(composition = composition, iterations = 1, isPlaying = true)
//
//            LottieAnimation(
//                composition = composition, progress = { progress }, modifier = Modifier.size(24.dp)
//            )
        } else {
            Icon(
                imageVector = if (0 < wantNumInternal) ImageVector.vectorResource(R.drawable.gap_like_line) else ImageVector.vectorResource(R.drawable.like_line),
                contentDescription = null,
                modifier = Modifier.size(24.dp.actualWidth()),
                tint = if (isLight) Color.White else Color.Black
            )

//            val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.heavy_want_dark))
//            val progress by animateLottieCompositionAsState(composition = composition, iterations = 1, isPlaying = true)
//
//            LottieAnimation(
//                composition = composition, progress = { progress }, modifier = Modifier.size(24.dp)
//            )
        }

        if (0 < wantNumInternal) {
            LegoText(
                text = if (wantNumInternal in 1..9999) wantNumInternal.toString() else "9999+",
                attribute = lego_design_label_06_400,
                color = if (isWantedInternal) lego_design_color_text_icon_brand_tertiary else if (isLight) Color.White else Color.Black,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(
                        x = when (wantNumInternal) {
                            in 1..9 -> (2).dp
                            in 10..99 -> (8).dp
                            in 100..999 -> (14).dp
                            in 1000..9999 -> (16).dp
                            else -> (10).dp
                        },
                        y = (0).dp
                    )
            )
        }
    }
}

class HeavyViewModel(application: Application) : NdexGroupViewModel(application) {

    val tileListTag = MediatorLiveData<ArrayList<TileInfo.TileEntity>>().apply {
        addSource(doGetTileOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    val tileList = response.response?.data
                    if (true == tileList?.isNotEmpty()) {
                        updateTileList(tileList)
                    }
                }
            }
        }
    }

    val tileList = mutableStateListOf<TileInfo.TileEntity>()

    private fun updateTileList(arrayList: List<TileInfo.TileEntity>) {
        this.tileList.clear()
        this.tileList.addAll(arrayList)
    }

    val highlight = mutableIntStateOf(0)

    fun updateHighlight(index: Int) {
        this.highlight.intValue = index
    }

    private fun calculateHighlight() {
        val highlightIndex = heavyList.indexOfLast { it.highlight }
        if (-1 == highlightIndex) {
            this.highlight.intValue = 0
        } else {
            this.highlight.intValue = highlightIndex
        }
    }

    val heavyList = mutableStateListOf<HeavyProductListResponse.HeavyProductListEntity>()

    fun insertHeavyList(heavyList: List<HeavyProductListResponse.HeavyProductListEntity>) {
        this.heavyList.clear()
        this.heavyList.addAll(heavyList)

        calculateHighlight()
    }
}