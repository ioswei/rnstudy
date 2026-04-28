package com.sisyphe.mobile.component

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.AnimeViewModel
import com.lego.basic.LegoResizeImage
import com.lego.basic.LegoText
import com.lego.basic.dpToPx
import com.lego.basic.shiftShadow
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_label_05_400
import com.lego.design.lego_design_shadow_s_onwhite
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxxs
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.gaea.pojo.response.AnimeFeedListResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.AnimeLocalViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * 动漫馆活动页
 * hitBottom 滑动触底回调
 * feedHeader gild头部
 */
@Composable
internal fun AnimeFeedList(
    feedViewModel: FeedViewModel = viewModel(),
    animeLocalViewModel: AnimeLocalViewModel = viewModel(),
    firstScreenViewModel: FirstScreenViewModel = viewModel(),
    lazyGridState: LazyGridState,
    hitBottom: suspend () -> Unit,
    feedHeader: @Composable () -> Unit
) {
    val categoryList = remember { feedViewModel.categoryList }

    //内边距
    val paddingStart = 12.dp
    //item 间距
    val paddingSpan = 8.dp
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp

    //单个item的宽度
    val itemWidth = (screenWidth - paddingStart - paddingStart - paddingSpan) / 2
    //单个item的高度
    val itemHeight = itemWidth * 1.31f
    //单个item底部背景色颜色高度
    val itemCardBottomColorHeight = itemHeight - itemWidth
    //单个大卡片宽度
    val itemBigWidth = screenWidth - paddingStart - paddingStart
    //单个大卡片高度
    val itemBigHeight = itemBigWidth * 0.4f

    //计算是左边还是右边值
    var virtualLocation = 0
    val maxHeight = 100.dp.dpToPx()
    var currentIndex by remember { mutableIntStateOf(0) }

    //单个item小卡片高度 56为文案大小，20为上下间距之和
    val itemLittleCoverHeight = itemHeight - 56.dp - 20.dp
    val itemLittleCoverWidth = itemLittleCoverHeight * 0.66f

    LaunchedEffect(key1 = lazyGridState) {
        snapshotFlow { lazyGridState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .collect { index ->
                currentIndex = index
                animeLocalViewModel.updateScrollIndex(index)
            }
    }

    LaunchedEffect(key1 = lazyGridState) {
        snapshotFlow { lazyGridState.firstVisibleItemScrollOffset }
            .distinctUntilChanged()
            .collect { offset ->
                if (0 == currentIndex) {
                    animeLocalViewModel.updateScrollOffset(offset)
                } else {
                    animeLocalViewModel.updateScrollOffset(maxHeight.roundToInt())
                }
            }
    }

    val statusBarHeight = WindowInsets.systemBars.asPaddingValues().calculateTopPadding()

    val density = LocalDensity.current
    LaunchedEffect(key1 = lazyGridState) {
        snapshotFlow { lazyGridState.firstVisibleItemIndex to with(density) { lazyGridState.firstVisibleItemScrollOffset.toDp() } }
            .collect { (index, offset) ->
                if (0 == index) {
                    if (offset in 0.dp..180.dp - statusBarHeight - 44.dp) {
                        firstScreenViewModel.setBannerAutoPlay(true)
                    } else {
                        firstScreenViewModel.setBannerAutoPlay(false)
                    }
                } else {
                    firstScreenViewModel.setBannerAutoPlay(false)
                }
            }
    }

    if (categoryList.isNotEmpty()) {
        LazyVerticalGrid(
            horizontalArrangement = Arrangement.spacedBy(paddingSpan),
            verticalArrangement = Arrangement.spacedBy(paddingSpan),
            state = lazyGridState,
            columns = GridCells.Fixed(2),
            content = {
                //header
                item(
                    span = {
                        GridItemSpan(maxLineSpan)
                    }
                ) {
                    feedHeader.invoke()
                }

                if (categoryList.size == 1 && categoryList[0].type == 88) {
                    return@LazyVerticalGrid
                }

                categoryList.let {
                    it.forEachIndexed { _, data ->

                        // 显示一行一个,广告
                        if (data.type == 2) {
                            //永远保证下一个item是偶数
                            if (virtualLocation % 2 != 0) {
                                virtualLocation += 1
                            }
                            item(span = {
                                GridItemSpan(maxLineSpan)
                            }) {
                                Box(
                                    modifier = Modifier
                                        .height(itemBigHeight)
                                        .padding(start = paddingStart, end = paddingStart)
                                        .shiftShadow(attribute = lego_design_shadow_s_onwhite)
                                        .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                                            jumpAction(data.adv.title, data.adv.linkType, data.adv.skipValue, data.adv.subSkipType, data.adv.subSkipValue)
                                        }
                                ) {
                                    LegoResizeImage(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(shape = RoundedCornerShape(8.dp)),
                                        contentScale = ContentScale.FillBounds,
                                        model = data.adv.imgUrl,
                                        error = painterResource(id = R.drawable.lib_framework_banner_white_pld_rectangle),
                                        placeholder = painterResource(id = R.drawable.lib_framework_banner_white_pld_rectangle),
                                        resize = with(LocalConfiguration.current) {
                                            screenWidthDp.dp
                                        },
                                        quality = 70,
                                    )
                                }
                            }
                        } else {

                            //item
                            virtualLocation += 1
                            val isRight = virtualLocation % 2 == 0

                            //显示一行显示2个
                            item(span = {
                                GridItemSpan(1)
                            }) {
                                Box(
                                    modifier = Modifier
                                        .height(itemHeight)
                                        .shiftShadow(attribute = lego_design_shadow_s_onwhite)
                                        .padding(
                                            start = if (isRight) {
                                                0.dp
                                            } else {
                                                paddingStart
                                            },
                                            end = if (isRight) {
                                                paddingStart
                                            } else {
                                                0.dp
                                            },
                                        )
                                        .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                                            jumpGoodsDetails(spuCode = data.productInfo.spuCode)
                                        }
                                        .background(
                                            color =
                                            if (data.productInfo.imgType == 1) {
                                                Color.Transparent
                                            } else {
                                                hexToColor(data.productInfo.backgroundColor)
                                            },
                                            shape = RoundedCornerShape(8.dp)
                                        ),
                                    contentAlignment = Alignment.BottomStart
                                ) {

                                    //动漫封面图,全屏显示
                                    if (data.productInfo.imgType == 1) {
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            verticalArrangement = Arrangement.Top
                                        ) {
                                            LegoResizeImage(
                                                error = painterResource(id = R.drawable.lib_framework_ic_stationery_cartoon_ract_default),
                                                placeholder = painterResource(id = R.drawable.lib_framework_ic_stationery_cartoon_ract_default),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .aspectRatio(1f)
                                                    .clip(shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)),
                                                contentScale = ContentScale.FillBounds,
                                                model = data.productInfo.imgUrl,
                                                resize = with(LocalConfiguration.current) {
                                                    screenWidthDp.dp
                                                },
                                                quality = 70,
                                            )
                                        }
//
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(itemCardBottomColorHeight)
                                        ) {


                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .height(itemCardBottomColorHeight)
                                                    .background(
                                                        hexToColor(data.productInfo.backgroundColor),
                                                        shape = RoundedCornerShape(
                                                            topStart = 0.dp,
                                                            topEnd = 0.dp,
                                                            bottomStart = 8.dp,
                                                            bottomEnd = 8.dp
                                                        )
                                                    )
                                            )
                                        }
                                    } else {
                                        //商品封面图,居中显示
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                //设置高度和宽度相同，和asp一样
                                                .aspectRatio(1f)
                                                .align(Alignment.TopStart)
                                        ) {
                                            LegoResizeImage(
                                                modifier = Modifier
                                                    .height(itemLittleCoverHeight)
                                                    .width(itemLittleCoverWidth)
                                                    //设置高度和宽度相同，和asp一样
                                                    .align(Alignment.Center),
                                                resize = with(LocalConfiguration.current) {
                                                    screenWidthDp.dp
                                                },
                                                error = painterResource(id = R.drawable.lib_framework_ic_stationery_cartoon_default),
                                                placeholder = painterResource(id = R.drawable.lib_framework_ic_stationery_cartoon_default),
                                                quality = 70,
                                                contentScale = ContentScale.Fit,
                                                model = data.productInfo.imgUrl,
                                            )
                                        }
                                    }


                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(itemCardBottomColorHeight),
                                        contentAlignment = Alignment.Center

                                    ) {
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            LegoText(
                                                text = data.productInfo.spuName,
                                                color = hexToColor(data.productInfo.frontColor),
                                                maxLines = 1,
                                                minLines = 1,
                                                attribute = lego_design_label_02_400,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier
                                                    .padding(
                                                        start = lego_design_spacing_xs,
                                                        end = lego_design_spacing_xs,
                                                    )
                                                    //为了能够从上到下排列
                                                    .fillMaxWidth(),
                                            )

                                            val categoryLeveName: MutableList<String> = ArrayList()
                                            if (data.productInfo.frontCategoryLevel2Name.isNotEmpty()) {
                                                categoryLeveName.add(data.productInfo.frontCategoryLevel2Name)
                                            }
                                            if (data.productInfo.frontCategoryLevel3Name.isNotEmpty()) {
                                                categoryLeveName.add(data.productInfo.frontCategoryLevel3Name)
                                            }

                                            Spacer(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(4.dp)
                                            )
                                            //标签  如果是商品图，则标签都是蓝色
                                            Box(
                                                modifier = Modifier
                                                    .padding(
                                                        start = lego_design_spacing_xs,
                                                        end = lego_design_spacing_xs,
                                                    )
                                                    .height(14.dp)
                                            ) {
                                                AnimFeedLimitedFlowRow(
                                                    maxLines = 1,
                                                ) {
                                                    categoryLeveName.forEach {
                                                        Box(
                                                            modifier = Modifier
                                                                .background(
                                                                    shape = RoundedCornerShape(lego_design_spacing_xxxs),
                                                                    color = if (data.productInfo.imgType != 1) {
                                                                        Color(0x1A0B9DD8)
                                                                    } else {
                                                                        //如果文字是白色，这是白色，或者黑色就是黑色
                                                                        if (data.productInfo.frontColor == "#000000") {
                                                                            Color(0x99FFFFFF)
                                                                        } else {
                                                                            Color(0x1AFFFFFF)
                                                                        }
                                                                    }
                                                                )
                                                                .padding(start = 1.dp, end = 1.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            LegoText(
                                                                text = it,
                                                                attribute = lego_design_label_05_400,
                                                                color = if (data.productInfo.imgType != 1) {
                                                                    Color(0xFF0B9DD8)
                                                                } else {
                                                                    if (data.productInfo.frontColor == "#000000") {
                                                                        Color(0xCC000000)
                                                                    } else {
                                                                        Color(0xB3FFFFFF)
                                                                    }
                                                                }
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item(
                    span = {
                        GridItemSpan(maxLineSpan)
                    }
                ) {
                    if (feedViewModel.hasNextPage.value) {
                        if (feedViewModel.inRequesting.value) {
                            Box(
                                modifier = Modifier
                                    .padding(vertical = lego_design_spacing_xs)
                                    .fillMaxWidth()
                                    .height(50.dp),
                            ) {
                                val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.book_flipping_green))
                                val progress by animateLottieCompositionAsState(
                                    composition = composition,
                                    iterations = LottieConstants.IterateForever,
                                    isPlaying = true
                                )
                                LottieAnimation(
                                    composition = composition,
                                    progress = { progress },
                                    modifier = Modifier
                                        .size(42.dp)
                                        .align(Alignment.TopCenter)
                                )
                            }
                        }

                        LaunchedEffect(key1 = true) {
                            hitBottom.invoke()
                        }
                    }
                }
            }
        )
    }
}

/**
 * feed数据返回
 */
internal class FeedViewModel(application: Application) : AnimeViewModel(application) {
    val tag = MediatorLiveData<Unit>().apply {
        addSource(doGetAnimeFeedListOfLiveData) { response ->
            consumeFirstEnterTag()
            when (response) {
                is RemoteWrapResponse.Error -> {
                    val categoryList: List<AnimeFeedListResponse.FeedRecordsEntity> = listOf(
                        AnimeFeedListResponse.FeedRecordsEntity(type = 88)
                    )
                    updateCategoryList(categoryList)
                }

                is RemoteWrapResponse.Success -> {
                    response.response?.data?.let {
                        if (nowChooseIndex.intValue == 1 && it.size == 0) {
                            val categoryList: List<AnimeFeedListResponse.FeedRecordsEntity> = listOf(
                                AnimeFeedListResponse.FeedRecordsEntity(type = 88)
                            )
                            updateCategoryList(categoryList)
                            return@let
                        }

                        updateHasNextPage(it.hasNextPage)
                        if (nowChooseIndex.intValue == 1) {
                            inRequesting.value = false
                            updateCategoryList(it.records)
                        } else {
                            viewModelScope.launch(Dispatchers.IO) {
                                delay(500)
                                inRequesting.value = false

                                withContext(Dispatchers.Main) {
                                    appendCategoryList(it.records)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    var categoryList = SnapshotStateList<AnimeFeedListResponse.FeedRecordsEntity>()

    var isFirstEnter = mutableStateOf(true)

    private fun consumeFirstEnterTag() {
        isFirstEnter.value = false
    }

    /**
     * 全部更新数据
     */
    private fun updateCategoryList(categoryList: List<AnimeFeedListResponse.FeedRecordsEntity>) {
        val current = this.categoryList
        categoryList.toMutableList().forEach {
            current.add(it)
        }
        this.categoryList = current
    }


    fun clearCategoryList() {
        this.categoryList.clear()
    }

    /**
     * 叠加数据
     */
    private fun appendCategoryList(categoryList: List<AnimeFeedListResponse.FeedRecordsEntity>) {
        this.categoryList.addAll(categoryList.toMutableStateList())
    }

    /**
     * 当前选中的页数
     */
    var nowChooseIndex = mutableIntStateOf(1)

    fun resetChooseIndex() {
        this.nowChooseIndex.intValue = 1
    }

    fun updateChooseIndex() {
        this.nowChooseIndex.intValue += 1
    }

    /**
     * 当前是否正在请求中
     */
    var inRequesting = mutableStateOf(true)

    fun updateRequesting(isRequest: Boolean) {
        this.inRequesting.value = isRequest
    }

    /**
     * 是否还有下一页数据
     */
    var hasNextPage = mutableStateOf(true)

    private fun updateHasNextPage(hasNext: Boolean) {
        this.hasNextPage.value = hasNext
    }

}

/**
 * 跳转到其他页面
 */
fun jumpAction(title: String, linkType: String, skipValue: String, subSkipType: String, subSkipValue: String) {
    jumpNewAction(
        sourceName = title,
        linkType = linkType,
        skipValue = skipValue,
        subSkipType = subSkipType,
        subSkipValue = subSkipValue
    )
}


/**
 * 16进制转成compose支持的颜色
 */
fun hexToColor(hex: String): Color {
    if (hex.isEmpty()) {
        return Color.Black
    }
    return Color(android.graphics.Color.parseColor(hex))
}

@Composable
fun AnimFeedLimitedFlowRow(
    modifier: Modifier = Modifier,
    maxLines: Int,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable () -> Unit
) {
    SubcomposeLayout(modifier = modifier.wrapContentHeight()) { constraints ->
        val placeableList = subcompose("content", content).map { measurable ->
            measurable.measure(constraints)
        }

        val rowWidths = mutableListOf<Int>()
        val rowHeights = mutableListOf<Int>()
        val rowItems = mutableListOf<MutableList<Placeable>>()

        var currentRowItems = mutableListOf<Placeable>()
        var currentRowWidth = 0
        var currentRowHeight = 0

        placeableList.forEach { placeable ->
            if (currentRowWidth + placeable.width > constraints.maxWidth) {
                rowHeights.add(currentRowHeight)
                rowWidths.add(currentRowWidth)
                rowItems.add(currentRowItems)

                currentRowItems = mutableListOf(placeable)
                currentRowWidth = placeable.width
                currentRowHeight = placeable.height
            } else {
                currentRowItems.add(placeable)
                currentRowWidth += placeable.width
                currentRowHeight = maxOf(currentRowHeight, placeable.height)
            }
        }

        if (currentRowWidth > 0) {
            rowItems.add(currentRowItems)
            rowWidths.add(currentRowWidth)
            rowHeights.add(currentRowHeight)
        }

        val limitedRowHeights = rowHeights.take(maxLines)
        val totalHeight = limitedRowHeights.sum() + (abs(limitedRowHeights.size - 1)) * verticalArrangement.spacing.roundToPx()

        layout(constraints.maxWidth, totalHeight) {
            var yOffset = 0

            for (i in rowItems.indices) {
                if (i >= maxLines) break
                val rowWidth = rowWidths[i]
                val rowHeight = rowHeights[i]
                val items = rowItems[i]
                val xOffset = when (horizontalArrangement) {
                    Arrangement.Start -> 0
                    Arrangement.End -> constraints.maxWidth - rowWidth
                    Arrangement.Center -> (constraints.maxWidth - rowWidth) / 2
                    Arrangement.SpaceBetween -> 0
                    Arrangement.SpaceAround -> (constraints.maxWidth - rowWidth) / (items.size * 2)
                    Arrangement.SpaceEvenly -> (constraints.maxWidth - rowWidth) / (items.size + 1)
                    else -> horizontalArrangement.spacing.roundToPx()
                }

                var currentXOffset = xOffset
                val gap = when (horizontalArrangement) {
                    Arrangement.SpaceBetween -> if (items.size > 1) (constraints.maxWidth - rowWidth) / (items.size - 1) else 0
                    Arrangement.SpaceAround -> (constraints.maxWidth - rowWidth) / items.size
                    Arrangement.SpaceEvenly -> (constraints.maxWidth - rowWidth) / (items.size + 1)
                    else -> horizontalArrangement.spacing.roundToPx()
                }

                items.forEachIndexed { index, placeable ->
                    if (0 == index) {
                        placeable.placeRelative(currentXOffset, yOffset)
                    } else {
                        placeable.placeRelative(currentXOffset + 2.dp.roundToPx(), yOffset)
                    }

                    currentXOffset += placeable.width + gap
                }
                yOffset += rowHeight + verticalArrangement.spacing.roundToPx() + 1.dp.roundToPx()
            }
        }
    }
}