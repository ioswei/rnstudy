package com.sisyphe.mobile.commodity

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_body_04_400
import com.lego.design.lego_design_color_text_icon_black_2
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.sisyphe.gaea.pojo.response.NearByShopResponse
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import java.util.Locale

/**
 * 商详页门店信息组件
 */
@Composable
fun CommodityMaterialStoreComponent(
    modifier: Modifier = Modifier,
    storeEntity: NearByShopResponse.NearByShopInfo,
    commodityMaterialViewModel: CommodityMaterialViewModel
) {
    Row(
        modifier = modifier
            .padding(top = lego_design_spacing_xs)
            .clickable(enabled = storeEntity.stock, indication = null, interactionSource = remember { MutableInteractionSource() }) {
                ARouter
                    .getInstance()
                    .build(Router.ActivityScope.indoorMapShowActivity)
                    .withString(CommonConstant.BundleKey.STATION_CODE, storeEntity.stationCode)
                    .withString(CommonConstant.BundleKey.SPU_CODE, commodityMaterialViewModel.spuCode.value)
                    .withBoolean(CommonConstant.BundleKey.COME_FROM_INFO, true)
                    .navigation()
            },
        horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_m),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .clickable {
                    commodityMaterialViewModel.syncStoreLatAndLng(
                        storeName = storeEntity.showName,
                        distance = storeEntity.distance,
                        bLatitude = storeEntity.blatitude,
                        bLongitude = storeEntity.blongitude,
                        gLatitude = storeEntity.glatitude,
                        gLongitude = storeEntity.glongitude
                    )

                    commodityMaterialViewModel.showNavigationDialog()
                },
        ) {
            LegoText(
                text = storeEntity.showName,
                attribute = lego_design_label_03_400,
                color = lego_design_color_text_icon_black_2,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                modifier = Modifier.weight(1f, fill = false)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xxs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LegoText(
                    text = if (0.0 == storeEntity.distance) {
                        ""
                    } else if (0.0 < storeEntity.distance && storeEntity.distance < 1.0) {
                        String.format(Locale.CHINA, "·距您\u202F%.0fm", storeEntity.distance * 1000)
                    } else {
                        String.format(Locale.CHINA, "·距您\u202F%.1fkm", storeEntity.distance)
                    },
                    attribute = lego_design_label_03_400,
                    color = lego_design_color_text_icon_black_2,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Icon(
                    imageVector = Lego.Default.ArrowRight(),
                    contentDescription = null,
                    tint = lego_design_color_text_icon_black_4,
                    modifier = Modifier.size(12.dp)
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xxs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (storeEntity.stock) ImageVector.vectorResource(id = R.drawable.ic_location) else Lego.Default.NoStock(),
                contentDescription = null,
                modifier = Modifier
                    .size(12.dp)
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
    }
}