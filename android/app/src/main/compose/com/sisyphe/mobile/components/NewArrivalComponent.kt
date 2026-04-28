package com.sisyphe.mobile.components

import android.annotation.SuppressLint
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoResizeAutoFillImage
import com.lego.basic.LegoText
import com.lego.basic.shiftShadow
import com.lego.button.LegoTextButton
import com.lego.button.LegoTextButtonSize
import com.lego.design.Lego
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_2
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_white_2
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_shadow_home_book_ongray
import com.lego.design.lego_design_spacing_l
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxxs
import com.lego.design.lego_design_title_05_400
import com.lego.design.lego_design_title_serif_02_600
import com.sisyphe.framework.actualWidth
import com.sisyphe.framework.jump.HeavySelectTab
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.utils.GuideLongClickComponent
import com.sisyphe.framework.utils.JumpSimilarityUtil
import com.sisyphe.gaea.pojo.response.NewArrivalBookModuleEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.view.ComingSoonDetailsSelectTab
import com.sisyphe.mobile.view.NewBooksSelectTab
import com.sisyphe.mobile.viewModel.IndexViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.math.abs

@Composable
internal fun NewArrivalComponent(
    newArrivalBookModuleEntity: NewArrivalBookModuleEntity,
    modifier: Modifier = Modifier,
    onRefresh: (index: Int, cardType: String) -> Unit
) {
    val indexViewModel: IndexViewModel = viewModel(
        key = "newArrival_${newArrivalBookModuleEntity.cardType}",
//        viewModelStoreOwner = viewModelStoreOwner
    )

    indexViewModel.updateNewArrivalBookTitle(newArrivalBookModuleEntity.title)
    indexViewModel.appendNewArrivalBookList(newArrivalBookModuleEntity.cardType, newArrivalBookModuleEntity.newArrivalBookEntity)
    indexViewModel.updateNewArrivalBookCardType(newArrivalBookModuleEntity.cardType)
    indexViewModel.updateNewArrivalBookIndex(newArrivalBookModuleEntity.index, newArrivalBookModuleEntity.cardType)

    val newArrivalTitle by indexViewModel.newArrivalBookTitle.observeAsState(initial = "")
    val newArrivalCardType by indexViewModel.newArrivalBookCardType.observeAsState(initial = "")
    val newArrivalList by indexViewModel.newArrivalBookList.observeAsState(initial = arrayListOf())

    Column(modifier = modifier) {
        if (newArrivalTitle.isNotEmpty()) {
            Spacer(modifier = Modifier.height(32.dp))
        }

        //此处处理页长按引导显示逻辑
//        guideComposeUtil(newArrivalCardType).setScrollListening(
//            view = LocalView.current,
//            indexViewModel = indexViewModel,
//            cartType = newArrivalCardType
//        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = lego_design_spacing_m),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            if (newArrivalTitle.isNotEmpty()) {
                LegoText(
                    text = newArrivalTitle,
                    attribute = lego_design_title_serif_02_600,
                    color = lego_design_color_text_icon_black_1,
                    modifier = Modifier.weight(1f),
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.Bottom)
                        .weight(1f), contentAlignment = Alignment.CenterEnd
                ) {
                    LegoTextButton(
                        size = LegoTextButtonSize.SIZE_M,
                        contentStr = "更多",
                        color = lego_design_color_text_icon_black_3,
                        iconToContentMargin = 0.dp,
                        iconRight = {
                            Icon(
                                imageVector = Lego.Default.ChevronRight(),
                                contentDescription = null,
                                tint = it
                            )
                        },
                    ) {
                        when (newArrivalCardType) {
                            "EXQUISITE_BIG_CARD" -> {
                                /* 精选新书 */
                                trackLambda("MainPageSelectAreaMoreButtonClick")

                                ARouter.getInstance().build(Router.ActivityScope.heavyAggregateActivity)
                                    .withParcelable(CommonConstant.BundleKey.SELECT_TAB, HeavySelectTab.NewBooks)
                                    .withString(CommonConstant.BundleKey.SELECT_TAB_SECOND, NewBooksSelectTab.EditorChoice.name)
                                    .navigation()
                            }

                            "SOON_UP_BIG_CARD" -> {
                                /* 即将上架 */
                                trackLambda("MainPageComingSoonAreaMoreButtonClick")

                                ARouter.getInstance().build(Router.ActivityScope.heavyAggregateActivity)
                                    .withParcelable(CommonConstant.BundleKey.SELECT_TAB, HeavySelectTab.ComingSoon)
                                    .withString(CommonConstant.BundleKey.SELECT_TAB_SECOND, ComingSoonDetailsSelectTab.EditorChoice.name)
                                    .navigation()
                            }
                        }

                    }
                }
            }
        }

        Column {
            if (newArrivalList.isNotEmpty()) {
                val listIndex by indexViewModel.newArrivalBookIndex.observeAsState(initial = hashMapOf(newArrivalCardType to 0))

                val itemWidth = 334.dp.actualWidth()

                val pagerState = rememberPagerState(initialPage = listIndex?.get(newArrivalCardType) ?: 0) {
                    newArrivalList.size
                }

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier,
                    pageSpacing = 14.dp,
                    contentPadding = PaddingValues(
                        start = if (0 == pagerState.currentPage) lego_design_spacing_m else 14.dp,
                        end = if (newArrivalList?.lastIndex == pagerState.currentPage) lego_design_spacing_m else 0.dp,
                        top = lego_design_spacing_m
                    ),
                    flingBehavior = PagerDefaults.flingBehavior(
                        state = pagerState,
                        snapAnimationSpec = spring(stiffness = 5000f)
                    ),
                    beyondViewportPageCount = 2,
                    pageSize = PageSize.Fixed(itemWidth),
                ) {
                    val newArrivalBookEntity = newArrivalList?.getOrNull(it)
                    newArrivalBookEntity?.let { bean ->
                        NewArrivalItemComponent(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.25f)
                                .clip(RoundedCornerShape(4.dp)),
                            newArrivalBookEntity = bean,
                            newArrivalType = newArrivalCardType,
                            index = it,
                            indexViewModel = indexViewModel,
                        )
                    }

                    when (newArrivalCardType) {
                        "EXQUISITE_BIG_CARD" -> {/* 精选新书 */
                            LaunchedEffect(key1 = newArrivalBookEntity) {
                                trackLambda("MainPageSelectAreaGreaterGoodsCardView") {
                                    buildJsonObject {
                                        put("GoodsSpuCode", newArrivalBookEntity?.spuCode)
                                        put("GoodsSpuName", newArrivalBookEntity?.bookName)
                                        put("DisplaySortNo", it + 1)
                                    }
                                }
                            }
                        }

                        "SOON_UP_BIG_CARD" -> {/* 即将上架 */
                            LaunchedEffect(key1 = newArrivalBookEntity) {
                                trackLambda("MainPageComingSoonAreaGreaterGoodsCardView") {
                                    buildJsonObject {
                                        put("GoodsSpuCode", newArrivalBookEntity?.spuCode)
                                        put("GoodsSpuName", newArrivalBookEntity?.bookName)
                                        put("DisplaySortNo", it + 1)
                                    }
                                }
                            }
                        }
                    }
                }

                LaunchedEffect(key1 = pagerState.currentPage) {
                    indexViewModel.updateNewArrivalBookIndex(pagerState.currentPage, newArrivalCardType)

                    onRefresh(pagerState.currentPage, newArrivalCardType)
                }
            } else {
                if (newArrivalTitle.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(lego_design_spacing_l))
                }
            }
        }

        Spacer(modifier = Modifier.height(lego_design_spacing_l))
    }
}

@SuppressLint("UnusedContentLambdaTargetStateParameter")
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NewArrivalItemComponent(
    modifier: Modifier = Modifier,
    newArrivalBookEntity: NewArrivalBookModuleEntity.NewArrivalBookEntity,
    newArrivalType: String,
    index: Int,
    indexViewModel: IndexViewModel,
) {
    val coverWidth = 120.dp.actualWidth()

    val themeColor = try {
        if (newArrivalBookEntity.themeColor.isNotEmpty()) {
            Color(newArrivalBookEntity.themeColor.toColorInt())
        } else {
            Color.White
        }
    } catch (e: Exception) {
        Color.White
    }
    Box {
        Column(modifier = modifier
            .background(
                color = themeColor, shape = RoundedCornerShape(4.dp)
            )
            .padding(lego_design_spacing_s)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                clickLogic(newArrivalBookEntity = newArrivalBookEntity, newArrivalType = newArrivalType, index = index)
            }
        ) {

            Row(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .width(coverWidth)
                        .aspectRatio(.67f)
                ) {
                    GuideLongClickComponent { view, context ->
                        LegoResizeAutoFillImage(
                            model = newArrivalBookEntity.coverUrl,
                            error = painterResource(id = R.mipmap.lib_framework_ic_book_right_angle_default),
                            placeholder = painterResource(id = R.mipmap.lib_framework_ic_book_right_angle_default),
                            resize = coverWidth,
                            quality = 70,
                            modifier = Modifier
                                .width(coverWidth)
                                .aspectRatio(.67f)
                                .shiftShadow(
                                    attribute = lego_design_shadow_home_book_ongray
                                )
                                .background(color = Color.White)
                                .combinedClickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onLongClick = {
                                    // 处理长按事件
                                    if (newArrivalBookEntity.spuType == 1 || newArrivalBookEntity.spuType == 4) {
                                        JumpSimilarityUtil.vibratorCompose(
                                            context = context,
                                            animationView = view,
                                            sharedElement = view,
                                            spuCode = newArrivalBookEntity.spuCode,
                                            appShowName = newArrivalBookEntity.bookName,
                                            imageUrl = newArrivalBookEntity.coverUrl
                                        )
                                    }
                                }) {
                                    clickLogic(newArrivalBookEntity = newArrivalBookEntity, newArrivalType = newArrivalType, index = index)
                                }
                        )
                    }
                }

                Spacer(modifier = Modifier.width(lego_design_spacing_s))

                Column(modifier = Modifier.weight(1f)) {
                    // 标题
                    LegoText(
                        text = newArrivalBookEntity.bookName,
                        attribute = lego_design_title_serif_02_600,
                        color = if (1 == newArrivalBookEntity.textColor) Color.White else Color.Black,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(lego_design_spacing_xs))

                    // 作者
                    LegoText(
                        text = newArrivalBookEntity.authorName,
                        attribute = lego_design_label_03_400,
                        color = if (1 == newArrivalBookEntity.textColor) lego_design_color_text_icon_white_2 else lego_design_color_text_icon_black_3,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(lego_design_spacing_xxxs))

                    // 出版社
                    LegoText(
                        text = newArrivalBookEntity.publishing,
                        attribute = lego_design_label_03_400,
                        color = if (1 == newArrivalBookEntity.textColor) lego_design_color_text_icon_white_2 else lego_design_color_text_icon_black_3,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(lego_design_spacing_xs))

                    // 标签
                    LimitedFlowRow(
                        maxLines = 3,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        // 出版公司标签
                        if (newArrivalBookEntity.publishCompany.isNotEmpty()) {
                            Box(
                                modifier = Modifier.background(
                                    color = Color(0x66000000), shape = RoundedCornerShape(4.dp)
                                ), contentAlignment = Alignment.Center
                            ) {
                                LegoText(
                                    text = newArrivalBookEntity.publishCompany,
                                    attribute = lego_design_label_03_400,
                                    color = lego_design_color_text_icon_white_2,
                                    modifier = Modifier.padding(horizontal = lego_design_spacing_xs),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // 分类标签
                        if (newArrivalBookEntity.categoryFlagList.isNotEmpty()) {
                            newArrivalBookEntity.categoryFlagList.forEach {
                                Box(
                                    modifier = Modifier.background(
                                        color = Color(0xB2FFFFFF), shape = RoundedCornerShape(4.dp)
                                    ), contentAlignment = Alignment.Center
                                ) {
                                    LegoText(
                                        text = it.categoryName,
                                        attribute = lego_design_label_03_400,
                                        color = lego_design_color_text_icon_black_2,
                                        modifier = Modifier.padding(horizontal = lego_design_spacing_xs)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(lego_design_spacing_s))

            // 推荐语
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(
                        color = Color(0xB2FFFFFF), shape = RoundedCornerShape(4.dp)
                    ), contentAlignment = Alignment.Center
            ) {
                LegoText(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    text = newArrivalBookEntity.recommendContent,
                    attribute = lego_design_title_05_400,
                    color = lego_design_color_text_icon_black_1,
                    overflow = TextOverflow.Ellipsis,
                    minLines = 2,
                    maxLines = 2,
                    textAlign = TextAlign.Left,
                )
            }
        }

//        GuideComposeTwo(indexViewModel = indexViewModel, cartType = newArrivalType, itemIndex = index)
    }
}

fun clickLogic(
    newArrivalBookEntity: NewArrivalBookModuleEntity.NewArrivalBookEntity,
    newArrivalType: String,
    index: Int,
) {
    jumpGoodsDetails(spuCode = newArrivalBookEntity.spuCode)

    when (newArrivalType) {
        "EXQUISITE_BIG_CARD" -> {/* 精选新书 */
            trackLambda("MainPageSelectAreaGreaterGoodsCardClick") {
                buildJsonObject {
                    put("GoodsSpuCode", newArrivalBookEntity.spuCode)
                    put("GoodsSpuName", newArrivalBookEntity.bookName)
                    put("DisplaySortNo", index + 1)
                }
            }
        }

        "SOON_UP_BIG_CARD" -> {/* 即将上架 */
            trackLambda("MainPageComingSoonAreaGreaterGoodsCardClick") {
                buildJsonObject {
                    put("GoodsSpuCode", newArrivalBookEntity.spuCode)
                    put("GoodsSpuName", newArrivalBookEntity.bookName)
                    put("DisplaySortNo", index + 1)
                }
            }
        }
    }
}

@Composable
fun LimitedFlowRow(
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
                        placeable.placeRelative(currentXOffset - 4.dp.roundToPx(), yOffset)
                    } else {
                        placeable.placeRelative(currentXOffset - 2.dp.roundToPx(), yOffset)
                    }

                    currentXOffset += placeable.width + gap
                }
                yOffset += rowHeight + verticalArrangement.spacing.roundToPx() + 1.dp.roundToPx()
            }
        }
    }
}