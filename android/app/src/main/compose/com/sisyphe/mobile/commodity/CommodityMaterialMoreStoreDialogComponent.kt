package com.sisyphe.mobile.commodity

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_body_04_400
import com.lego.design.lego_design_color_background_gray_1
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_spacing_xxxs
import com.lego.design.lego_design_title_03_500
import com.sisyphe.gaea.pojo.response.NearByShopResponse
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import java.util.Locale

/**
 * 售后权益弹窗
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommodityMaterialMoreStoreDialogComponent(
    modifier: Modifier = Modifier,
    commodityMaterialViewModel: CommodityMaterialViewModel
) {
    ModalBottomSheet(
        shape = RoundedCornerShape(12.dp),
        onDismissRequest = {
            commodityMaterialViewModel.hideMoreStoreDialog()
        },
        dragHandle = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .background(
                        color = lego_design_color_background_gray_1,
                        shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                    )
                    .padding(horizontal = lego_design_spacing_m)
            ) {
                LegoText(
                    text = "附近门店",
                    attribute = lego_design_title_03_500,
                    color = lego_design_color_text_icon_black_1,
                    modifier = Modifier.align(Alignment.Center)
                )

                IconButton(
                    onClick = {
                        commodityMaterialViewModel.hideMoreStoreDialog()
                    },
                    modifier = Modifier
                        .size(24.dp)
                        .align(Alignment.CenterEnd)
                ) {
                    Icon(
                        imageVector = Lego.Default.CloseRegular(),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxSize()
                    )
                }
            }
        },
        modifier = modifier
            .fillMaxWidth()
    ) {
        val storeList = remember { commodityMaterialViewModel.storeList }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.8f)
                .background(color = lego_design_color_background_gray_1),
            contentPadding = PaddingValues(bottom = lego_design_spacing_s),
            verticalArrangement = Arrangement.spacedBy(lego_design_spacing_xs)
        ) {
            items(storeList) { storeEntity ->
                CommodityMaterialStoreDialogComponent(
                    commodityMaterialViewModel = commodityMaterialViewModel,
                    storeEntity = storeEntity,
                    modifier = Modifier
                        .padding(horizontal = lego_design_spacing_xs)
                        .fillMaxWidth()
                        .background(color = Color.White, shape = RoundedCornerShape(4.dp))
                        .padding(lego_design_spacing_s)
                )
            }
        }
    }
}

/**
 * 更多门店弹窗门店信息组件
 */
@Composable
fun CommodityMaterialStoreDialogComponent(
    modifier: Modifier = Modifier,
    storeEntity: NearByShopResponse.NearByShopInfo,
    commodityMaterialViewModel: CommodityMaterialViewModel
) {
    Row(
        modifier = modifier
            .padding(top = lego_design_spacing_xs),
        horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_m),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(lego_design_spacing_xxs)
        ) {
            LegoText(
                text = storeEntity.showName,
                attribute = lego_design_label_02_400,
                color = lego_design_color_text_icon_black_1,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            LegoText(
                text = if (0.0 == storeEntity.distance) {
                    String.format(Locale.CHINA, "%s", storeEntity.addressDetail)
                } else if (0.0 < storeEntity.distance && storeEntity.distance < 1.0) {
                    String.format(
                        Locale.CHINA,
                        "距您\u202F%.0fm\u2009·\u2009%s",
                        storeEntity.distance * 1000,
                        storeEntity.addressDetail
                    )
                } else {
                    String.format(
                        Locale.CHINA,
                        "距您\u202F%.1fkm\u2009·\u2009%s",
                        storeEntity.distance,
                        storeEntity.addressDetail
                    )
                },
                attribute = lego_design_label_03_400,
                color = lego_design_color_text_icon_black_4,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(lego_design_spacing_xxxs),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.clickable(
                enabled = storeEntity.stock
            ) {
                ARouter.getInstance()
                    .build(Router.ActivityScope.indoorMapShowActivity)
                    .withString(CommonConstant.BundleKey.STATION_CODE, storeEntity.stationCode)
                    .withString(CommonConstant.BundleKey.SPU_CODE, commodityMaterialViewModel.spuCode.value)
                    .withBoolean(CommonConstant.BundleKey.COME_FROM_INFO, true)
                    .navigation()
            }
        ) {
            androidx.compose.material.Icon(
                imageVector = if (storeEntity.stock) ImageVector.vectorResource(id = R.drawable.ic_location) else Lego.Default.NoStock(),
                contentDescription = null,
                modifier = Modifier
                    .size(24.dp)
                    .background(color = lego_design_color_line_gray_2, shape = CircleShape)
                    .padding(3.5.dp)
            )

            val spuType by remember { commodityMaterialViewModel.spuType }

            LegoText(
                text = if (storeEntity.stock) {
                    if (1 == spuType) "店内图书位置" else "店内文创位置"
                } else {
                    "\u0020\u0020\u0020\u0020暂无现货\u0020\u0020\u0020\u0020"
                },
                attribute = lego_design_body_04_400,
                color = lego_design_color_text_icon_black_4
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(lego_design_spacing_xxxs),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.clickable {
                commodityMaterialViewModel.syncStoreLatAndLng(
                    storeName = storeEntity.showName,
                    distance = storeEntity.distance,
                    bLatitude = storeEntity.blatitude,
                    bLongitude = storeEntity.blongitude,
                    gLatitude = storeEntity.glatitude,
                    gLongitude = storeEntity.glongitude
                )

                commodityMaterialViewModel.showNavigationDialog()
            }
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_navigation),
                contentDescription = null,
                modifier = Modifier
                    .size(24.dp)
                    .background(color = lego_design_color_line_gray_2, shape = CircleShape)
                    .padding(3.5.dp)
            )

            LegoText(
                text = "导航",
                attribute = lego_design_body_04_400,
                color = lego_design_color_text_icon_black_4
            )
        }
    }
}