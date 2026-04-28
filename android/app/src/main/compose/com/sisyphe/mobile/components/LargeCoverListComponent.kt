package com.sisyphe.mobile.components

import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoResizeImage
import com.lego.basic.LegoText
import com.lego.button.LegoTextButton
import com.lego.button.LegoTextButtonSize
import com.lego.design.Lego
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xxl
import com.lego.design.lego_design_title_serif_02_600
import com.sisyphe.framework.actualWidth
import com.sisyphe.framework.jump.HeavySelectTab
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.gaea.pojo.response.SpecialLargeModuleEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.viewModel.IndexViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.troy.Trojan
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

private val trojan by lazy { Trojan.getFactory(Trojan::class.java) }

/**
 * 大图列表组件
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LargeCoverListComponent(
    modifier: Modifier = Modifier,
    indexViewModel: IndexViewModel,
    cardType: String,
    title: String,
    onRefresh: (index: Int, cardType: String, title: String, specialLargeEntityList: List<SpecialLargeModuleEntity.SpecialLargeEntity>) -> Unit
) {
//    val specialLargeTitle by indexViewModel.specialLargeTitle.observeAsState(initial = "")
    val specialLargeEntityList by indexViewModel.specialLargeEntityList.observeAsState(initial = hashMapOf())
//    val specialLargeType by indexViewModel.specialLargeType.observeAsState(initial = "")
    val specialLargeType = cardType
    val listIndex by indexViewModel.specialLargeIndex.observeAsState(initial = hashMapOf(specialLargeType to 0))

    val itemWidth = 334.dp.actualWidth()

    Column(modifier = modifier) {
        if (title.isNotEmpty()) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = lego_design_spacing_m)
                    .padding(top = lego_design_spacing_xxl, bottom = lego_design_spacing_s)
            ) {
                LegoText(
                    text = title,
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
                        .withParcelable(CommonConstant.BundleKey.SELECT_TAB, HeavySelectTab.ExclusiveSpecial)
                        .navigation()
                }
            }
        }

        val specialLargeEntityDataList = specialLargeEntityList[specialLargeType]

        if (true == specialLargeEntityDataList?.isNotEmpty()) {
            val pagerState = rememberPagerState(initialPage = listIndex?.get(specialLargeType) ?: 0) {
                specialLargeEntityDataList.size
            }

            LaunchedEffect(key1 = pagerState.currentPage) {
                indexViewModel.updateSpecialLargeIndex(pagerState.currentPage, specialLargeType)

                onRefresh(pagerState.currentPage, specialLargeType, title, specialLargeEntityDataList)
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth(),
                pageSpacing = 14.dp,
                contentPadding = PaddingValues(
                    start = if (0 == pagerState.currentPage) lego_design_spacing_m else 14.dp,
                    end = if (specialLargeEntityDataList.lastIndex == pagerState.currentPage) lego_design_spacing_m else 0.dp
                ),
                flingBehavior = PagerDefaults.flingBehavior(
                    state = pagerState,
                    snapAnimationSpec = spring(stiffness = 5000f)
                ),
                beyondViewportPageCount = 2,
                pageSize = PageSize.Fixed(itemWidth),
            ) {
                val specialLargeEntity = specialLargeEntityDataList[it]

                LargeCoverItemComponent(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(2f)
                        .clip(RoundedCornerShape(4.dp)),
                    specialLargeEntity = specialLargeEntity,
                    specialLargeType = specialLargeType,
                    index = it
                )

                when (specialLargeType) {
                    "HIGH_POPULARITY_BIG_CARD" -> {
                        /* 超高人气 */
                        LaunchedEffect(key1 = specialLargeEntity) {
                            trackLambda("MainPagePopularAreaGreaterGoodsCardView") {
                                buildJsonObject {
                                    put("JumpType", specialLargeEntity.linkType)
                                    put("JumpCode", specialLargeEntity.skipValue)
                                    put("JumpName", specialLargeEntity.skipName)
                                    put("DisplaySortNo", it + 1)
                                }
                            }
                        }
                    }

                    "EXCLUSIVE_BIG_CARD" -> {
                        /* 独家专享 */
                        LaunchedEffect(key1 = specialLargeEntity) {
                            trackLambda("MainPageExclusiveAreaGreaterGoodsCardView") {
                                buildJsonObject {
                                    put("JumpType", specialLargeEntity.linkType)
                                    put("JumpCode", specialLargeEntity.skipValue)
                                    put("JumpName", specialLargeEntity.skipName)
                                    put("DisplaySortNo", it + 1)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LargeCoverItemComponent(
    modifier: Modifier = Modifier,
    specialLargeEntity: SpecialLargeModuleEntity.SpecialLargeEntity,
    specialLargeType: String,
    index: Int
) {
    val coverWidth = 334.dp.actualWidth()

    Column(
        modifier = modifier
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                jumpNewAction(
                    linkType = specialLargeEntity.linkType,
                    skipName = specialLargeEntity.skipName,
                    skipValue = specialLargeEntity.skipValue,
                    subSkipType = specialLargeEntity.subSkipType.toString(),
                    subSkipValue = specialLargeEntity.subSkipValue,
                )

                when (specialLargeType) {
                    "HIGH_POPULARITY_BIG_CARD" -> {
                        /* 超高人气 */
                        trackLambda("MainPagePopularAreaGreaterGoodsCardClick") {
                            buildJsonObject {
                                put("JumpType", specialLargeEntity.linkType)
                                put("JumpCode", specialLargeEntity.skipValue)
                                put("JumpName", specialLargeEntity.skipName)
                                put("DisplaySortNo", index + 1)
                            }
                        }
                    }

                    "EXCLUSIVE_BIG_CARD" -> {
                        /* 独家专享 */
                        trackLambda("MainPageExclusiveAreaGreaterGoodsCardClick") {
                            buildJsonObject {
                                put("JumpType", specialLargeEntity.linkType)
                                put("JumpCode", specialLargeEntity.skipValue)
                                put("JumpName", specialLargeEntity.skipName)
                                put("DisplaySortNo", index + 1)
                            }
                        }
                    }
                }
            }
    ) {
        LegoResizeImage(
            model = specialLargeEntity.imgUrl,
            modifier = Modifier
                .width(coverWidth)
                .aspectRatio(2f)
                .clip(RoundedCornerShape(4.dp)),
            contentScale = ContentScale.FillBounds,
            resize = coverWidth,
            quality = 70,
            error = painterResource(id = R.mipmap.lib_framework_card_pld),
            placeholder = painterResource(id = R.mipmap.lib_framework_card_pld)
        )
    }
}