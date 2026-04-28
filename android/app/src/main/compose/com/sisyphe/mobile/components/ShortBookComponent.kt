package com.sisyphe.mobile.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoResizeAutoFillImage
import com.lego.basic.LegoResizeImage
import com.lego.basic.LegoText
import com.lego.basic.dpToPx
import com.lego.basic.shiftShadow
import com.lego.button.LegoTextButton
import com.lego.button.LegoTextButtonSize
import com.lego.design.Lego
import com.lego.design.lego_design_color_background_brand_primary_7
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_label_04_400
import com.lego.design.lego_design_label_05_400
import com.lego.design.lego_design_label_06_400
import com.lego.design.lego_design_shadow_home_book_onwhite
import com.lego.design.lego_design_spacing_l
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xl
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxl
import com.lego.design.lego_design_spacing_xxxs
import com.lego.design.lego_design_title_serif_02_600
import com.lego.design.lego_design_title_serif_04_600
import com.sisyphe.framework.jump.HeavySelectTab
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.utils.GuideLongClickComponent
import com.sisyphe.framework.utils.JumpSimilarityUtil
import com.sisyphe.gaea.pojo.response.LabelType
import com.sisyphe.gaea.pojo.response.SpecialShortModuleEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.viewModel.IndexViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

// 分组商品数
private const val groupItemCount = 6

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun ShortBooksComponent(indexViewModel: IndexViewModel, guideIndexViewModel: IndexViewModel) {
    val shortBookModuleTitle by remember { indexViewModel.shortBookModuleTitle }
    val shortBookModuleList = remember { indexViewModel.shortBookModuleList }
    val shortBookModuleType by remember { indexViewModel.shortBookModuleType }

    Column(modifier = Modifier.wrapContentSize()) {
        if (shortBookModuleTitle.isNotEmpty()) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = lego_design_spacing_m)
                    .padding(top = lego_design_spacing_xxl, bottom = lego_design_spacing_s)
            ) {
                LegoText(
                    text = shortBookModuleTitle,
                    attribute = lego_design_title_serif_02_600,
                    color = lego_design_color_text_icon_black_1,
                )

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
                    ARouter.getInstance().build(Router.ActivityScope.heavyAggregateActivity)
                        .withParcelable(CommonConstant.BundleKey.SELECT_TAB, HeavySelectTab.HighPopular)
                        .navigation()
                }
            }
        }

        val screenWidthDp = LocalConfiguration.current.screenWidthDp
        val itemWidth by remember { derivedStateOf { (((screenWidthDp * (1f / 3.9f)) + 16f) * 3f).dp } }
        val scrollLazyStata = rememberLazyListState()

        // 图书列表
        LazyRow(
            modifier = Modifier
                .fillMaxWidth(),
            state = scrollLazyStata,
            flingBehavior = PagerLazyRowFlingBehavior(
                state = scrollLazyStata,
                maxWidth = (itemWidth).dpToPx().toInt(),
                childNum = shortBookModuleList.size
            )
        ) {
            itemsIndexed(shortBookModuleList) { pageIndex, goodsList ->
                if (goodsList.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .zIndex(-(pageIndex + 1).toFloat())
                    ) {
                        Row {
                            repeat((goodsList.size / 2) + (goodsList.size % 2)) { position ->
                                Column {
                                    val index = position * 2

                                    if (index in 0 until goodsList.size) {
                                        ShortBooksItem(index = index, goodsEntity = goodsList[index])

                                        Spacer(modifier = Modifier.height(lego_design_spacing_xl))

                                        ShortBooksItem(index = index, goodsEntity = goodsList[index + 1])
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
        }
    }
}

@ExperimentalFoundationApi
@Composable
private fun ShortBooksItem(index: Int, goodsEntity: SpecialShortModuleEntity.SpecialShortEntity) {
    val screenWidthDp = LocalConfiguration.current.screenWidthDp

    val itemWidth by remember { derivedStateOf { (screenWidthDp * (1f / 3.9f)).dp } }
    val labelStyle = if (
        goodsEntity.labelType == LabelType.SELL_WELL_INFO
    ) {
        LabelStyle.ORANGE
    } else {
        LabelStyle.GREEN
    }

    Column(
        modifier = Modifier
            .wrapContentSize()
            .padding(start = lego_design_spacing_m)
    ) {
        Row {
            Box(
                modifier = Modifier
                    .width(itemWidth)
                    .background(Color.White)
                    .height(itemWidth * (1f / 0.67f))
            ) {
                GuideLongClickComponent { view, context ->
                    when (goodsEntity.spuType) {
                        1 -> {
                            LegoResizeImage(
                                model = goodsEntity.coverUrl,
                                error = painterResource(id = R.mipmap.lib_framework_ic_book_right_angle_default),
                                placeholder = painterResource(id = R.mipmap.lib_framework_ic_book_right_angle_default),
                                contentScale = ContentScale.Crop,
                                resize = itemWidth,
                                quality = 70,
                                modifier = Modifier
                                    .shiftShadow(attribute = lego_design_shadow_home_book_onwhite)
                                    .fillMaxWidth()
                                    .background(color = Color.White)
                                    .combinedClickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onLongClick = {
                                            if (1 == goodsEntity.spuType || 4 == goodsEntity.spuType) {
                                                JumpSimilarityUtil.vibratorCompose(
                                                    context = context,
                                                    animationView = view,
                                                    sharedElement = view,
                                                    spuCode = goodsEntity.spuCode,
                                                    appShowName = goodsEntity.productName,
                                                    imageUrl = goodsEntity.coverUrl
                                                )
                                            }
                                        },
                                        onClick = {
                                            jumpGoodsDetails(spuCode = goodsEntity.spuCode)

                                            /* 超高人气 */
                                            trackLambda("MainPagePopularAreaSmallerGoodsCardClick") {
                                                buildJsonObject {
                                                    put("GoodsSpuCode", goodsEntity.spuCode)
                                                    put("GoodsSpuName", goodsEntity.productName)
                                                    put("DisplaySortNo", index + 1)
                                                }
                                            }
                                        }
                                    )
                            )
                        }

                        else -> {
                            LegoResizeAutoFillImage(
                                model = goodsEntity.coverUrl,
                                error = painterResource(id = R.mipmap.lib_framework_ic_book_right_angle_default),
                                placeholder = painterResource(id = R.mipmap.lib_framework_ic_book_right_angle_default),
                                resize = itemWidth,
                                quality = 70,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(.67f)
                                    .shiftShadow(attribute = lego_design_shadow_home_book_onwhite)
                                    .background(color = Color.White)
                                    .combinedClickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onLongClick = {
                                            if (1 == goodsEntity.spuType || 4 == goodsEntity.spuType) {
                                                JumpSimilarityUtil.vibratorCompose(
                                                    context = context,
                                                    animationView = view,
                                                    sharedElement = view,
                                                    spuCode = goodsEntity.spuCode,
                                                    appShowName = goodsEntity.productName,
                                                    imageUrl = goodsEntity.coverUrl
                                                )
                                            }
                                        },
                                        onClick = {
                                            jumpGoodsDetails(spuCode = goodsEntity.spuCode)
                                        }
                                    )
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(lego_design_spacing_xs))
        Column(
            modifier = Modifier.height(38.dp)
        ) {
            LegoText(
                text = goodsEntity.productName,
                attribute = lego_design_title_serif_04_600,
                modifier = Modifier
                    .widthIn(max = itemWidth)
                    .height(lego_design_spacing_l),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (goodsEntity.description.isNotEmpty() && goodsEntity.label.isEmpty()) {
                Spacer(modifier = Modifier.height(lego_design_spacing_xxxs))
                LegoText(
                    text = goodsEntity.description,
                    style = TextStyle(color = lego_design_color_text_icon_black_4),
                    attribute = if (goodsEntity.description.length < 7) lego_design_label_04_400 else lego_design_label_05_400,
                    modifier = Modifier.widthIn(max = (itemWidth + lego_design_spacing_m)),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (goodsEntity.label.isNotEmpty()) {
                Spacer(modifier = Modifier.height(lego_design_spacing_xxxs))
                Box(
                    modifier = Modifier
                        .widthIn(max = (itemWidth + lego_design_spacing_m))
                        .height(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LegoText(
                        text = goodsEntity.label,
                        modifier = Modifier.padding(start = 1.dp, end = 1.dp),
                        maxLines = 1,
                        attribute = if (goodsEntity.label.length < 7) lego_design_label_04_400 else lego_design_label_06_400,
                        color = if (labelStyle == LabelStyle.GREEN) {
                            lego_design_color_background_brand_primary_7
                        } else {
                            Color(0xFFB07214)
                        }
                    )
                }
            }
        }
    }

    SideEffect {
        trackLambda("MainPagePopularAreaSmallerGoodsCardView") {
            buildJsonObject {
                put("GoodsSpuCode", goodsEntity.spuCode)
                put("GoodsSpuName", goodsEntity.productName)
                put("DisplaySortNo", index + 1)
            }
        }
    }
}