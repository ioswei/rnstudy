package com.sisyphe.mobile.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.lego.basic.LegoResizeAutoFillImage
import com.lego.basic.LegoText
import com.lego.basic.dpToPx
import com.lego.basic.shiftShadow
import com.lego.design.lego_design_color_background_brand_primary_7
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_label_04_400
import com.lego.design.lego_design_label_05_400
import com.lego.design.lego_design_label_06_400
import com.lego.design.lego_design_shadow_home_book_onwhite
import com.lego.design.lego_design_spacing_l
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxxs
import com.lego.design.lego_design_title_serif_04_600
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.framework.actualWidth
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.utils.GuideLongClickComponent
import com.sisyphe.framework.utils.JumpSimilarityUtil
import com.sisyphe.gaea.pojo.response.LabelType
import com.sisyphe.gaea.pojo.response.SpecialShortModuleEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.viewModel.IndexViewModel
import com.sisyphe.toolkit.slice
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.math.roundToInt

/**
 * 小图列表组件
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ShortCoverListComponent(
    modifier: Modifier = Modifier,
    indexViewModel: IndexViewModel,
    guideIndexViewModel: IndexViewModel,
    onRefresh: (Int) -> Unit
) {
    val specialShortEntityList by indexViewModel.specialShortEntityList.observeAsState(initial = arrayListOf())
    val specialShortType by indexViewModel.specialShortType.observeAsState(initial = "")
    val listIndex by indexViewModel.specialShortIndex.observeAsState(initial = 0)

    val itemWidth = 100.dp.actualWidth()

    Column(modifier = modifier) {
        val lazyListState = rememberLazyListState(initialFirstVisibleItemIndex = listIndex)

        LaunchedEffect(key1 = lazyListState.firstVisibleItemIndex) {
            indexViewModel.updateSpecialShortIndex(lazyListState.firstVisibleItemIndex)

            onRefresh(lazyListState.firstVisibleItemIndex)
        }

        val inRequesting by indexViewModel.specialShortRequestFlagBit.observeAsState(initial = false)

        if (specialShortEntityList.isNotEmpty()) {
            val specialShortGroupEntityList = specialShortEntityList.slice(3)

            Spacer(modifier = Modifier.height(lego_design_spacing_l))

            Box(modifier = Modifier.fillMaxWidth()) {
                LazyRow(
                    modifier = Modifier,
                    state = lazyListState,
                    flingBehavior = PagerLazyRowFlingBehavior(
                        state = lazyListState,
                        maxWidth = (itemWidth * 3 + lego_design_spacing_m * 3).dpToPx().roundToInt(),
                        childNum = specialShortGroupEntityList.size
                    )
                ) {
                    itemsIndexed(specialShortGroupEntityList) { index, specialShortEntity ->
                        Box(modifier = Modifier.zIndex(-(index + 1).toFloat())) {
                            Row {
                                specialShortEntity.forEachIndexed { index2, specialShortEntity ->
                                    Spacer(modifier = Modifier.width(lego_design_spacing_m))

                                    Column(modifier = Modifier
                                        .width(itemWidth)
                                        .clickableNoInteraction {
                                            clickItem(specialShortEntity, specialShortType, index)
                                        }
                                    ) {
                                        GuideLongClickComponent { view, context ->
                                            LegoResizeAutoFillImage(
                                                model = specialShortEntity.coverUrl,
                                                error = painterResource(id = R.mipmap.lib_framework_ic_book_right_angle_default),
                                                placeholder = painterResource(id = R.mipmap.lib_framework_ic_book_right_angle_default),
                                                resize = itemWidth,
                                                quality = 70,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .aspectRatio(.67f)
                                                    .shiftShadow(
                                                        attribute = lego_design_shadow_home_book_onwhite
                                                    )
                                                    .background(color = Color.White)
                                                    .combinedClickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onLongClick = {
                                                        // 处理长按事件
                                                        if (specialShortEntity.spuType == 1 || specialShortEntity.spuType == 4) {
                                                            JumpSimilarityUtil.vibratorCompose(
                                                                context = context,
                                                                animationView = view,
                                                                sharedElement = view,
                                                                spuCode = specialShortEntity.spuCode,
                                                                appShowName = specialShortEntity.productName,
                                                                imageUrl = specialShortEntity.coverUrl
                                                            )
                                                        }
                                                    }) {
                                                        clickItem(specialShortEntity, specialShortType, index)
                                                    }
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(lego_design_spacing_xs))

                                        LegoText(
                                            text = specialShortEntity.productName,
                                            attribute = lego_design_title_serif_04_600,
                                            color = lego_design_color_text_icon_black_1,
                                            modifier = Modifier
                                                .widthIn(max = itemWidth),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        if (specialShortEntity.label.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(lego_design_spacing_xxxs))
                                            Box(
                                                modifier = Modifier
                                                    .height(18.dp)
                                                    .padding(horizontal = 2.dp, vertical = 1.dp)
                                                    .align(Alignment.Start),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                LegoText(
                                                    text = if (specialShortEntity.label.length in 0..9) specialShortEntity.label else specialShortEntity.label.substring(0..8),
                                                    attribute = if (specialShortEntity.label.length in 0..6) lego_design_label_04_400 else lego_design_label_06_400,
                                                    color = if (LabelType.SELL_WELL_INFO == specialShortEntity.labelType) Color(0xFFB07214) else lego_design_color_background_brand_primary_7,
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Clip,
                                                )
                                            }
                                        }

                                        if (specialShortEntity.description.isNotEmpty() && specialShortEntity.label.isEmpty()) {
                                            Spacer(modifier = Modifier.height(lego_design_spacing_xxxs))
                                            LegoText(
                                                text = if (specialShortEntity.description.length in 0..9) specialShortEntity.description else specialShortEntity.description.substring(0..8),
                                                attribute = if (specialShortEntity.label.length in 0..6) lego_design_label_04_400 else lego_design_label_05_400,
                                                color = lego_design_color_text_icon_black_4,
                                                modifier = Modifier
                                                    .align(Alignment.Start),
                                                textAlign = TextAlign.Center,
                                                maxLines = 1
                                            )
                                        }
                                    }

                                    LaunchedEffect(Unit) {
                                        when (specialShortType) {
                                            "HIGH_POPULARITY_SMALL_CARD" -> {
                                                trackLambda("MainPagePopularAreaSmallerGoodsCardView") {
                                                    buildJsonObject {
                                                        put("GoodsSpuCode", specialShortEntity.spuCode)
                                                        put("GoodsSpuName", specialShortEntity.productName)
                                                        put("DisplaySortNo", index + 1)
                                                    }
                                                }
                                            }

                                            "EXCLUSIVE_SMALL_CARD" -> {
                                                trackLambda("MainPageExclusiveAreaSmallerGoodsCardView") {
                                                    buildJsonObject {
                                                        put("GoodsSpuCode", specialShortEntity.spuCode)
                                                        put("GoodsSpuName", specialShortEntity.productName)
                                                        put("DisplaySortNo", index + 1)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.width(lego_design_spacing_m))
                    }

                    item {
                        LaunchedEffect(key1 = true) {
                            if (!inRequesting) {
                                indexViewModel.requestNextPageSpecialShortEntityList()
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun clickItem(
    specialShortEntity: SpecialShortModuleEntity.SpecialShortEntity,
    specialShortType: String,
    index: Int
) {
    jumpGoodsDetails(spuCode = specialShortEntity.spuCode)

    when (specialShortType) {
        "HIGH_POPULARITY_SMALL_CARD" -> {
            /* 超高人气 */
            trackLambda("MainPagePopularAreaSmallerGoodsCardClick") {
                buildJsonObject {
                    put("GoodsSpuCode", specialShortEntity.spuCode)
                    put("GoodsSpuName", specialShortEntity.productName)
                    put("DisplaySortNo", index + 1)
                }
            }
        }

        "EXCLUSIVE_SMALL_CARD" -> {
            /* 独家专享 */
            trackLambda("MainPageExclusiveAreaSmallerGoodsCardClick") {
                buildJsonObject {
                    put("GoodsSpuCode", specialShortEntity.spuCode)
                    put("GoodsSpuName", specialShortEntity.productName)
                    put("DisplaySortNo", index + 1)
                }
            }
        }
    }
}