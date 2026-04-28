package com.sisyphe.ai.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_color_background_gray_1
import com.lego.design.lego_design_color_background_gray_3
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_label_05_400
import com.lego.design.lego_design_spacing_l
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxl
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_spacing_xxxs
import com.lego.design.lego_design_title_03_500
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.pojo.mirror.request.AiMirrorListRequest
import com.sisyphe.gaea.pojo.response.NearByShopResponse
import com.sisyphe.mobile.activity.ai.viewModel.AiIntentViewModel
import com.sisyphe.mobile.commodity.CommodityMaterialStoreDialogComponent
import com.sisyphe.mobile.commodity.CommodityMaterialViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

/**
 * 其他门店列表弹窗
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiOtherStoreListDialogComponent(
    modifier: Modifier = Modifier,
    commodityMaterialViewModel: CommodityMaterialViewModel,
    aiIntentViewModel: AiIntentViewModel = viewModel()
) {
//    aiIntentViewModel.requestMirrorStoreListForComposeTag.observeAsState()

    ModalBottomSheet(
        shape = RoundedCornerShape(12.dp),
        onDismissRequest = {
            aiIntentViewModel.hideOtherStoreListDialog()
        },
        dragHandle = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .background(color = lego_design_color_background_gray_1, shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
            ) {
                LegoText(
                    text = "更多门店",
                    attribute = lego_design_title_03_500,
                    color = lego_design_color_text_icon_black_1,
                    modifier = Modifier.align(Alignment.Center)
                )

                IconButton(
                    onClick = {
                        aiIntentViewModel.hideOtherStoreListDialog()
                    },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                ) {
                    Icon(
                        imageVector = Lego.Default.CloseRegular(),
                        contentDescription = null,
                        tint = lego_design_color_text_icon_black_1,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        },
        modifier = modifier
            .fillMaxWidth()
    ) {
        val otherStoreList = remember { aiIntentViewModel.otherStoreList }

        if (otherStoreList.isNotEmpty()) {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(lego_design_spacing_xs),
                contentPadding = PaddingValues(bottom = lego_design_spacing_m),
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.8f)
                    .background(color = lego_design_color_background_gray_1)
            ) {
                items(otherStoreList) {
                    if (it.isOnlineStation) {
                        OnLineStoreComponent(
                            spuCode = aiIntentViewModel.targetProductSpuCode.value,
                            storeEntity = it,
                            modifier = Modifier
                        )
                    } else {
                        CommodityMaterialStoreDialogComponent(
                            storeEntity = it,
                            commodityMaterialViewModel = commodityMaterialViewModel,
                            modifier = Modifier
                                .padding(horizontal = lego_design_spacing_xs)
                                .background(color = Color.White, shape = RoundedCornerShape(8.dp))
                                .padding(horizontal = lego_design_spacing_s)
                                .padding(top = lego_design_spacing_s - lego_design_spacing_xs, bottom = lego_design_spacing_s)
                        )
                    }
                }
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(lego_design_spacing_l),
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(.8f)
                    .background(color = lego_design_color_background_gray_1)
                    .padding(top = lego_design_spacing_xxl * 2.5f)
            ) {
                CircularProgressIndicator(
                    color = lego_design_color_text_icon_brand_primary,
                    strokeWidth = 3.dp,
                    modifier = Modifier
                        .size(48.dp)
                )
                LegoText(
                    text = "正在加载数据",
                    attribute = lego_design_title_03_500,
                    color = lego_design_color_text_icon_black_3
                )
            }
        }

//        LaunchedEffect(Unit) {
//            aiIntentViewModel.requestMirrorStoreListForCompose(
//                AiMirrorListRequest(
//                    provinceAddressName = commodityMaterialViewModel.cityInfo.value.first,
//                    cityAddressName = commodityMaterialViewModel.cityInfo.value.second,
//                    spuCode = aiIntentViewModel.targetProductSpuCode.value,
//                    gLatitude = aiIntentViewModel.aiLocationCity.value?.latitude ?: 0.0,
//                    gLongitude = aiIntentViewModel.aiLocationCity.value?.longitude ?: 0.0,
//                )
//            )
//        }
    }
}

/**
 * 线上商城组件
 */
@Composable
private fun OnLineStoreComponent(
    modifier: Modifier = Modifier,
    spuCode: String,
    storeEntity: NearByShopResponse.NearByShopInfo,
) {
    Box(
        modifier = modifier
            .padding(horizontal = lego_design_spacing_xs)
            .background(
                brush = Brush.linearGradient(
                    colors = arrayListOf(
                        Color(0xFFE9FCEF),
                        Color.White,
                    )
                ),
                shape = RoundedCornerShape(4.dp)
            )
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_m),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(lego_design_spacing_s)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(lego_design_spacing_xxs),
                modifier = Modifier.weight(1f)
            ) {
                LegoText(
                    text = storeEntity.showName,
                    attribute = lego_design_label_02_400,
                    color = lego_design_color_text_icon_black_1,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                LegoText(
                    text = storeEntity.addressDetail,
                    attribute = lego_design_label_03_400,
                    color = lego_design_color_text_icon_black_4,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xxs),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable {
                    jumpGoodsDetails(
                        spuCode = spuCode,
                        sourceFrom = "AI助手",
                        storeCode = storeEntity.stationCode
                    )
                }
            ) {
                LegoText(
                    text = "查看详情",
                    attribute = lego_design_label_03_400,
                    color = lego_design_color_text_icon_black_3,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Icon(
                    imageVector = Lego.Default.ChevronRight(),
                    contentDescription = null,
                    tint = lego_design_color_text_icon_black_3,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        if (!storeEntity.stock) {
            LegoText(
                text = "暂无现货",
                attribute = lego_design_label_05_400,
                color = lego_design_color_text_icon_black_3,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .drawBehind {
                        val cornerSize = 4.dp.toPx()
                        val path = Path().apply {
                            moveTo(size.width, size.height)
                            lineTo(cornerSize, size.height)
                            quadraticTo(0f, size.height, 0f, size.height - cornerSize)
                            lineTo(0f, cornerSize)
                            quadraticTo(0f, 0f, -cornerSize, 0f)
                            lineTo(size.width - cornerSize, 0f)
                            quadraticTo(size.width, 0f, size.width, cornerSize)
                            close()
                        }

                        drawPath(path = path, color = lego_design_color_background_gray_3)
                    }
                    .padding(horizontal = lego_design_spacing_xxs, vertical = lego_design_spacing_xxxs)
            )
        }
    }
}