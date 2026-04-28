package com.sisyphe.mobile.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import com.lego.basic.LegoResizeImage
import com.lego.design.lego_design_spacing_l
import com.lego.design.lego_design_spacing_m
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.mobile.viewModel.IndexViewModel
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Composable
fun InsertBannerAdvComponent(
    modifier: Modifier = Modifier,
    indexViewModel: IndexViewModel,
    cardType: String,
) {
    val insertBannerEntityList by indexViewModel.insertBannerEntityList.observeAsState(initial = hashMapOf())

    val screenWidthDp = LocalConfiguration.current.screenWidthDp.dp

    val itemWidth by remember {
        derivedStateOf {
            screenWidthDp - lego_design_spacing_m - lego_design_spacing_m
        }
    }

    if (insertBannerEntityList.isNotEmpty()) {
        Column(modifier = modifier.fillMaxWidth()) {
            if (true == insertBannerEntityList[cardType]?.isNotEmpty()) {
                Spacer(modifier = Modifier.height(lego_design_spacing_l))
            }

            LazyRow(modifier = Modifier.fillMaxWidth()) {
                item {
                    Spacer(modifier = Modifier.width(lego_design_spacing_m))
                }

                insertBannerEntityList.forEach { (tracker, bannerEntity) ->
                    if (tracker == cardType) {
                        itemsIndexed(bannerEntity) { index, insertBannerEntity ->
                            Box(
                                modifier = Modifier
                                    .width(itemWidth)
                                    .aspectRatio(7.55f)
                                    .clip(RoundedCornerShape(4.dp))
                                    .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                                        jumpNewAction(
                                            linkType = insertBannerEntity.linkType,
                                            skipName = insertBannerEntity.skipName,
                                            skipValue = insertBannerEntity.skipValue,
                                            subSkipType = insertBannerEntity.subSkipType.toString(),
                                            subSkipValue = insertBannerEntity.subSkipValue,
                                        )

                                        when (cardType) {
                                            "HIGH_POPULARITY_BANNER" -> {
                                                /* 超高人气 */
                                                trackLambda("MainPagePopularAreaAdCardClick") {
                                                    buildJsonObject {
                                                        put("JumpType", insertBannerEntity.linkType)
                                                        put("JumpCode", insertBannerEntity.skipValue)
                                                        put("JumpName", insertBannerEntity.skipName)
                                                    }
                                                }
                                            }

                                            "EXCLUSIVE_BANNER" -> {
                                                /* 独家专享 */
                                                trackLambda("MainPageExclusiveAreaAdCardClick") {
                                                    buildJsonObject {
                                                        put("JumpType", insertBannerEntity.linkType)
                                                        put("JumpCode", insertBannerEntity.skipValue)
                                                        put("JumpName", insertBannerEntity.skipName)
                                                    }
                                                }
                                            }

                                            "EXQUISITE_BANNER" -> {
                                                /* 精选新书 */
                                                trackLambda("MainPageSelectAreaAdCardClick") {
                                                    buildJsonObject {
                                                        put("JumpType", insertBannerEntity.linkType)
                                                        put("JumpCode", insertBannerEntity.skipValue)
                                                        put("JumpName", insertBannerEntity.skipName)
                                                    }
                                                }
                                            }

                                            "SOON_UP_BANNER" -> {
                                                /* 即将上架 */
                                                trackLambda("MainPageComingSoonAreaAdCardClick") {
                                                    buildJsonObject {
                                                        put("JumpType", insertBannerEntity.linkType)
                                                        put("JumpCode", insertBannerEntity.skipValue)
                                                        put("JumpName", insertBannerEntity.skipName)
                                                    }
                                                }
                                            }

                                            "SELL_WELL_RECOMMEND_BANNER" -> {
                                                /* 畅销推荐 */
                                                trackLambda("MainPageRecommendAreaAdCardClick") {
                                                    buildJsonObject {
                                                        put("JumpType", insertBannerEntity.linkType)
                                                        put("JumpCode", insertBannerEntity.skipValue)
                                                        put("JumpName", insertBannerEntity.skipName)
                                                    }
                                                }
                                            }
                                        }
                                    }
                            ) {
                                LegoResizeImage(
                                    model = insertBannerEntity.operationPositionPatternUrl,
                                    modifier = modifier
                                        .fillMaxSize(),
                                    contentScale = ContentScale.FillBounds,
                                    resize = itemWidth,
                                    quality = 70
                                )
                            }

                            when (cardType) {
                                "HIGH_POPULARITY_BANNER" -> {
                                    /* 超高人气 */
                                    LaunchedEffect(key1 = cardType) {
                                        trackLambda("MainPagePopularAreaAdCardView") {
                                            buildJsonObject {
                                                put("JumpType", insertBannerEntity.linkType)
                                                put("JumpCode", insertBannerEntity.skipValue)
                                                put("JumpName", insertBannerEntity.skipName)
                                            }
                                        }
                                    }
                                }

                                "EXCLUSIVE_BANNER" -> {
                                    /* 独家专享 */
                                    LaunchedEffect(key1 = cardType) {
                                        trackLambda("MainPageExclusiveAreaAdCardView") {
                                            buildJsonObject {
                                                put("JumpType", insertBannerEntity.linkType)
                                                put("JumpCode", insertBannerEntity.skipValue)
                                                put("JumpName", insertBannerEntity.skipName)
                                            }
                                        }
                                    }
                                }

                                "EXQUISITE_BANNER" -> {
                                    /* 精选新书 */
                                    LaunchedEffect(key1 = cardType) {
                                        trackLambda("MainPageSelectAreaAdCardView") {
                                            buildJsonObject {
                                                put("JumpType", insertBannerEntity.linkType)
                                                put("JumpCode", insertBannerEntity.skipValue)
                                                put("JumpName", insertBannerEntity.skipName)
                                            }
                                        }
                                    }
                                }

                                "SOON_UP_BANNER" -> {
                                    /* 即将上架 */
                                    LaunchedEffect(key1 = cardType) {
                                        trackLambda("MainPageComingSoonAreaAdCardView") {
                                            buildJsonObject {
                                                put("JumpType", insertBannerEntity.linkType)
                                                put("JumpCode", insertBannerEntity.skipValue)
                                                put("JumpName", insertBannerEntity.skipName)
                                            }
                                        }
                                    }
                                }

                                "SELL_WELL_RECOMMEND_BANNER" -> {
                                    /* 畅销推荐 */
                                    LaunchedEffect(key1 = cardType) {
                                        trackLambda("MainPageRecommendAreaAdCardView") {
                                            buildJsonObject {
                                                put("JumpType", insertBannerEntity.linkType)
                                                put("JumpCode", insertBannerEntity.skipValue)
                                                put("JumpName", insertBannerEntity.skipName)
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
            }
        }
    }
}