package com.sisyphe.mobile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import com.lego.basic.LegoImage
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xxs

import com.sisyphe.gaea.pojo.response.KingKongInfo
import com.sisyphe.mobile.viewModel.IndexViewModel
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.utils.jumpNewAction
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * 金刚区组件
 */
@Composable
internal fun KingKongComponent(
    indexViewModel: IndexViewModel,
) {
    val kingKongEntityList by indexViewModel.kingKongEntityList.observeAsState(initial = arrayListOf())
    if (kingKongEntityList.isNotEmpty()) {
        val itemWidth = with(LocalConfiguration.current) {
            (screenWidthDp.dp - lego_design_spacing_m * 2 - lego_design_spacing_s * 4) / kingKongEntityList.size
        }

        Column {
            Spacer(modifier = Modifier.height(lego_design_spacing_s))

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = lego_design_spacing_m),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                kingKongEntityList.forEachIndexed { index, kingKongConfigEntity ->
                    item {
                        Box(modifier = Modifier.weight(1f)) {
                            KingKongItem(
                                modifier = Modifier
                                    .requiredWidth(itemWidth)
                                    .aspectRatio(1f),
                                index = index,
                                kingKongConfigEntity = kingKongConfigEntity,
                            ) {
                                jumpNewAction(
                                    linkType = kingKongConfigEntity.linkType,
                                    skipValue = kingKongConfigEntity.skipValue,
                                    skipName = kingKongConfigEntity.skipName,
                                )

                                if ("FIXED_TYPE" == kingKongConfigEntity.linkType) {
                                    trackLambda("MainPageShardAreaButtonClick") {
                                        buildJsonObject {
                                            put("ButtonName", kingKongConfigEntity.name)
                                            put("JumpType", kingKongConfigEntity.subSkipType)
                                            put("JumpCode", kingKongConfigEntity.skipValue)
                                            put("JumpName", kingKongConfigEntity.skipName)
                                            put("DisplaySortNo", "${index + 1}")
                                        }
                                    }
                                } else {
                                    trackLambda("MainPageShardAreaButtonClick") {
                                        buildJsonObject {
                                            put("ButtonName", kingKongConfigEntity.name)
                                            put("JumpType", kingKongConfigEntity.subSkipType)
                                            put("JumpCode", kingKongConfigEntity.linkType)
                                            put("JumpName", kingKongConfigEntity.skipName)
                                            put("DisplaySortNo", "${index + 1}")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (index in 0 until kingKongEntityList.size - 1) {
                        item {
                            Spacer(modifier = Modifier.width(lego_design_spacing_s))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(lego_design_spacing_xxs))
        }
    }
}

/**
 * 金刚区单个 Item 组件
 */
@Composable
private fun KingKongItem(
    modifier: Modifier = Modifier,
    kingKongConfigEntity: KingKongInfo.KingKongEntity,
    index: Int,
    onClick: () -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                onClick()
            },
    ) {
        LegoImage(
            model = kingKongConfigEntity.imgUrl,
            modifier = Modifier
                .fillMaxSize(),
//            error = painterResource(id = R.mipmap.ic_king_kong_default),
//            placeholder = painterResource(id = R.mipmap.ic_king_kong_default),
            contentScale = ContentScale.Fit
        )

        if (kingKongConfigEntity.floatingRed) {
            Box(
                modifier = Modifier
                    .padding(top = 7.dp, end = 8.5.dp)
                    .size(6.dp)
                    .align(Alignment.TopEnd)
                    .background(color = Color(0xFFC50000), shape = CircleShape)
            )
        }
    }

    LaunchedEffect(key1 = kingKongConfigEntity) {
        trackLambda("MainPageShardAreaButtonView") {
            buildJsonObject {
                put("ButtonName", kingKongConfigEntity.name)
                put("JumpType", kingKongConfigEntity.linkType)
                put("JumpCode", kingKongConfigEntity.skipValue)
                put("JumpName", kingKongConfigEntity.skipName)
                put("DisplaySortNo", index + 1)
            }
        }
    }
}