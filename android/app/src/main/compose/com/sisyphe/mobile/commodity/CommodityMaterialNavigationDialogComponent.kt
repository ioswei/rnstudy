package com.sisyphe.mobile.commodity

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import com.lego.basic.LegoText
import com.lego.design.lego_design_body_04_500
import com.lego.design.lego_design_color_background_gray_1
import com.lego.design.lego_design_color_background_gray_4
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_label_03_500
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxl
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_title_03_500

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommodityMaterialNavigationDialogComponent(
    modifier: Modifier = Modifier,
    activity: AppCompatActivity,
    commodityMaterialViewModel: CommodityMaterialViewModel
) {
    val storeName by remember { commodityMaterialViewModel.storeName }
    val distance by remember { commodityMaterialViewModel.distance }
    val storeBLatAndLng by remember { commodityMaterialViewModel.storeBLatAndLng }
    val storeGLatAndLng by remember { commodityMaterialViewModel.storeGLatAndLng }

    ModalBottomSheet(
        shape = RoundedCornerShape(12.dp),
        onDismissRequest = {
            commodityMaterialViewModel.hideNavigationDialog()
        },
        dragHandle = {
            Column(
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .background(color = Color.White, shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                    .padding(horizontal = lego_design_spacing_m)
            ) {
                Box(
                    modifier = Modifier
                        .width(36.dp)
                        .height(5.dp)
                        .background(color = lego_design_color_background_gray_4, shape = CircleShape)
                )

                LegoText(
                    text = "导航到\u0020${storeName}",
                    attribute = lego_design_label_03_500,
                    color = lego_design_color_text_icon_black_1,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                )
            }
        },
        modifier = modifier
            .fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(color = Color.White)
                .padding(top = lego_design_spacing_m, bottom = lego_design_spacing_xxl),
            verticalArrangement = Arrangement.spacedBy(lego_design_spacing_xs),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            /* 高德导航 */
            ConstraintLayout(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp)
                    .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                        val naviType = when (calculateNavigationType(distance)) {
                            NaviType.WALKING -> {
                                3
                            }

                            NaviType.BIKING -> {
                                4
                            }

                            NaviType.TRANSIT -> {
                                2
                            }

                            NaviType.DRIVING -> {
                                1
                            }
                        }

                        /* style 1：驾车； 2：公交； 3：步行； 4： 骑行 */
                        val uri = Uri.parse("androidamap://navi?sourceApplication=西西弗&lat=${storeGLatAndLng.first}&lon=${storeGLatAndLng.second}&dev=0&style=$naviType")
                        val intent = Intent(Intent.ACTION_VIEW, uri)
                        intent.setPackage("com.autonavi.minimap")
                        try {
                            activity.startActivity(intent)
                            commodityMaterialViewModel.hideNavigationDialog()
                        } catch (e: ActivityNotFoundException) {
                            commodityMaterialViewModel.showToast(
                                message = "未安装高德地图",
                                toastType = CommodityMaterialViewModel.ToastType.FAILURE,
                            )
                        }
                    },
            ) {
                val (textLeft, textRight) = createRefs()

                LegoText(
                    text = "高德地图",
                    attribute = lego_design_title_03_500,
                    color = lego_design_color_text_icon_black_1,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .constrainAs(textLeft) {
                            start.linkTo(parent.start)
                            top.linkTo(parent.top)
                            end.linkTo(parent.end)
                            bottom.linkTo(parent.bottom)
                        }
                )

                val amapSoftAvailable by remember { commodityMaterialViewModel.amapSoftAvailable }
                if (!amapSoftAvailable) {
                    LegoText(
                        text = "（未安装）",
                        attribute = lego_design_body_04_500,
                        color = lego_design_color_text_icon_black_3.copy(alpha = .4f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .padding(start = lego_design_spacing_xxs)
                            .constrainAs(textRight) {
                                start.linkTo(textLeft.end)
                                top.linkTo(parent.top)
                                bottom.linkTo(parent.bottom)
                            }
                    )
                }
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = lego_design_color_background_gray_1,
                modifier = Modifier.padding(horizontal = lego_design_spacing_m)
            )

            /* 百度导航 */
            ConstraintLayout(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp)
                    .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                        val naviType = when (calculateNavigationType(distance)) {
                            NaviType.WALKING -> {
                                "walking"
                            }

                            NaviType.BIKING -> {
                                "riding"
                            }

                            NaviType.TRANSIT -> {
                                "transit"
                            }

                            NaviType.DRIVING -> {
                                "driving"
                            }
                        }

                        /* mode driving：驾车； transit：公交； walking：步行； riding： 骑行 */
                        val uri = Uri.parse("baidumap://map/direction?destination=name:$storeName|latlng:${storeBLatAndLng.first},${storeBLatAndLng.second}&mode=$naviType")
                        val intent = Intent(Intent.ACTION_VIEW, uri)
                        intent.setPackage("com.baidu.BaiduMap")
                        try {
                            activity.startActivity(intent)
                            commodityMaterialViewModel.hideNavigationDialog()
                        } catch (e: ActivityNotFoundException) {
                            commodityMaterialViewModel.showToast(
                                message = "未安装百度地图",
                                toastType = CommodityMaterialViewModel.ToastType.FAILURE,
                            )
                        }
                    },
            ) {
                val (textLeft, textRight) = createRefs()

                LegoText(
                    text = "百度地图",
                    attribute = lego_design_title_03_500,
                    color = lego_design_color_text_icon_black_1,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .constrainAs(textLeft) {
                            start.linkTo(parent.start)
                            top.linkTo(parent.top)
                            end.linkTo(parent.end)
                            bottom.linkTo(parent.bottom)
                        }
                )

                val baiduSoftAvailable by remember { commodityMaterialViewModel.baiduSoftAvailable }
                if (!baiduSoftAvailable) {
                    LegoText(
                        text = "（未安装）",
                        attribute = lego_design_body_04_500,
                        color = lego_design_color_text_icon_black_3.copy(alpha = .4f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .padding(start = lego_design_spacing_xxs)
                            .constrainAs(textRight) {
                                start.linkTo(textLeft.end)
                                top.linkTo(parent.top)
                                bottom.linkTo(parent.bottom)
                            }
                    )
                }
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = lego_design_color_background_gray_1,
                modifier = Modifier.padding(horizontal = lego_design_spacing_m)
            )

            /* 腾讯导航 */
            ConstraintLayout(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp)
                    .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                        val naviType = when (calculateNavigationType(distance)) {
                            NaviType.WALKING -> {
                                "walk"
                            }

                            NaviType.BIKING -> {
                                "bike"
                            }

                            NaviType.TRANSIT -> {
                                "bus"
                            }

                            NaviType.DRIVING -> {
                                "drive"
                            }
                        }

                        /* type drive：驾车； bus：公交； walk：步行； bike： 骑行 */
                        val uri =
                            Uri.parse("qqmap://map/routeplan?type=$naviType&to=$storeName&tocoord=${storeGLatAndLng.first},${storeGLatAndLng.second}&policy=0&referer=OB4BZ-D4W3U-B7VVO-4PJWW-6TKDJ-WPB77")
                        val intent = Intent(Intent.ACTION_VIEW, uri)
                        intent.setPackage("com.tencent.map")
                        try {
                            activity.startActivity(intent)
                            commodityMaterialViewModel.hideNavigationDialog()
                        } catch (e: ActivityNotFoundException) {
                            commodityMaterialViewModel.showToast(
                                message = "未安装腾讯地图",
                                toastType = CommodityMaterialViewModel.ToastType.FAILURE,
                            )
                        }
                    },
            ) {
                val (textLeft, textRight) = createRefs()

                LegoText(
                    text = "腾讯地图",
                    attribute = lego_design_title_03_500,
                    color = lego_design_color_text_icon_black_1,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .constrainAs(textLeft) {
                            start.linkTo(parent.start)
                            top.linkTo(parent.top)
                            end.linkTo(parent.end)
                            bottom.linkTo(parent.bottom)
                        }
                )

                val tencentSoftAvailable by remember { commodityMaterialViewModel.tencentSoftAvailable }
                if (!tencentSoftAvailable) {
                    LegoText(
                        text = "（未安装）",
                        attribute = lego_design_body_04_500,
                        color = lego_design_color_text_icon_black_3.copy(alpha = .4f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .padding(start = lego_design_spacing_xxs)
                            .constrainAs(textRight) {
                                start.linkTo(textLeft.end)
                                top.linkTo(parent.top)
                                bottom.linkTo(parent.bottom)
                            }
                    )
                }
            }
        }

        LaunchedEffect(Unit) {
            commodityMaterialViewModel.checkNavigationSoftIsAvailable()
        }
    }
}

/**
 * 根据当前位置距离目的地的距离选择合适的导航方式
 */
private fun calculateNavigationType(distance: Double): NaviType {
    when {
        distance in 0.0..1.0 -> {
            return NaviType.WALKING
        }

        distance in 1.0..3.0 -> {
            return NaviType.BIKING
        }

        distance in 3.0..8.0 -> {
            return NaviType.TRANSIT
        }

        8.0 <= distance -> {
            return NaviType.DRIVING
        }

        else -> {
            return NaviType.DRIVING
        }
    }
}

private enum class NaviType {
    /**
     * 驾车
     */
    DRIVING,

    /**
     * 公共交通
     */
    TRANSIT,

    /**
     * 步行
     */
    WALKING,

    /**
     * 骑行
     */
    BIKING
}