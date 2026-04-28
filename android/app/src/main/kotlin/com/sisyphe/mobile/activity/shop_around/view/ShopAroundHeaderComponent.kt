package com.sisyphe.mobile.activity.shop_around.view

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_brand_tertiary
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_title_03_500
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.clickTrack
import com.sisyphe.framework.utils.VibratorUtils
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundDetailViewModel
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * 商详头部tabbar
 */
@Composable
fun ShopAroundHeaderTabBarComponent(
    shopAroundDetailViewModel: ShopAroundDetailViewModel = viewModel(),
    onNavigationClick: () -> Unit = {},
    onCollectClick: (isCollect: Boolean) -> Unit = {}
) {

    val localTopHeadData = remember {
        shopAroundDetailViewModel.localTopHeadData
    }

    val pageScrollOffsetHeightPercent by remember { shopAroundDetailViewModel.verticalOffsetP }
    Log.d("ShopAroundHeaderTabBarComponent", "ShopAroundHeaderTabBarComponent=$pageScrollOffsetHeightPercent")


    val alpha = if (pageScrollOffsetHeightPercent <= 0.5f) {
        pageScrollOffsetHeightPercent / 0.5f  // 将0-0.3映射到0-1
    } else {
        1f
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp)
            .background(
                color = Color.White.copy(alpha = alpha),
            ),
        contentAlignment = Alignment.CenterStart
    ) {

        Box(
            modifier = Modifier
                .height(44.dp)
                .align(Alignment.BottomStart)
                .fillMaxWidth(),
            contentAlignment = Alignment.CenterStart
        ) {
            Icon(
                imageVector = Lego.Default.ArrowLeft(),
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier
                    .clickableNoInteraction {
                        onNavigationClick.invoke()
                    }
                    .padding(start = lego_design_spacing_m)
            )

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                LegoText(
                    "商品详情", attribute = lego_design_title_03_500, color = Color.Black
                )
            }
        }

        val context = LocalContext.current

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .align(Alignment.BottomStart)
                .padding(end = lego_design_spacing_m), contentAlignment = Alignment.CenterEnd
        ) {


            Icon(
                imageVector =
                if (!localTopHeadData.value.collected.value) {
                    Lego.Line.Save()
                } else {
                    Lego.Filled.Save()
                },
                contentDescription = null,
                tint = if (!localTopHeadData.value.collected.value) {
                    lego_design_color_text_icon_black_1
                } else {
                    lego_design_color_text_icon_brand_tertiary
                },
                modifier = Modifier
                    .size(24.dp)
                    .clickableNoInteraction {
                        VibratorUtils.showSoftVibrator(context)
                        clickTrack {
                            buildJsonObject {
                                put("Page", "逛店商品详情页")
                                put("Component", "逛店商品详情页—点击收藏")
                            }
                        }

                        if (LoginJumpUtils.isLoginJump(context, true)) {
                            onCollectClick.invoke(!localTopHeadData.value.collected.value)
                            localTopHeadData.value.collected.value = !localTopHeadData.value.collected.value

                            if (localTopHeadData.value.collected.value) {
                                Toast
                                    .makeText(context, "收藏成功", Toast.LENGTH_SHORT)
                                    .show()
                            } else {
                                Toast
                                    .makeText(context, "取消收藏成功", Toast.LENGTH_SHORT)
                                    .show()
                            }
                        }
                    }
            )
        }
    }
}
