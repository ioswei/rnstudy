package com.sisyphe.mobile.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import com.lego.basic.LegoImage
import com.lego.design.lego_design_spacing_xxs

import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.utils.jumpNewAction
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Composable
fun TileComponent(
    modifier: Modifier = Modifier,
    heavyViewModel: HeavyViewModel,
) {
    heavyViewModel.tileListTag.observeAsState()

    val tileList = remember { heavyViewModel.tileList }

    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xxs),
        contentPadding = PaddingValues(horizontal = lego_design_spacing_xxs)
    ) {
        itemsIndexed(tileList) { index, tileEntity ->
            LegoImage(
                model = tileEntity.patchImage,
                contentScale = ContentScale.Fit,
                modifier = Modifier
//                    .fillMaxHeight()
                    .aspectRatio(97f / 40f)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        trackLambda("MainPageMajorReleaseAreaStickerButtonClick") {
                            buildJsonObject {
                                put("JumpType", tileEntity.linkType)
                                put("JumpCode", tileEntity.skipValue)
                                put("JumpName", tileEntity.skipName)
                                put("DisplaySortNo", index + 1)
                            }
                        }

                        jumpNewAction(
                            linkType = tileEntity.linkType,
                            skipValue = tileEntity.skipValue,
                            subSkipValue = tileEntity.subSkipValue,
                            subSkipType = tileEntity.subSkipType.toString(),
                            skipName = tileEntity.skipName,
                            sourceName = "首页"
                        )
                    }
            )

            LaunchedEffect(key1 = tileEntity) {
                trackLambda("MainPageMajorReleaseAreaStickerButtonView") {
                    buildJsonObject {
                        put("JumpType", tileEntity.linkType)
                        put("JumpCode", tileEntity.skipValue)
                        put("JumpName", tileEntity.skipName)
                        put("DisplaySortNo", index + 1)
                    }
                }
            }
        }
    }
}