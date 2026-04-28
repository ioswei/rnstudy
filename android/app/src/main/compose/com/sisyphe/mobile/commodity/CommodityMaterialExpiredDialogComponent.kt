package com.sisyphe.mobile.commodity

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_spacing_m
import com.sisyphe.mobile.R

@Composable
fun CommodityMaterialExpiredDialogComponent(
    modifier: Modifier = Modifier,
    onFinishListener: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        val density = LocalDensity.current
        val statusBarHeight = with(density) { WindowInsets.systemBars.getTop(density).toDp() }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp + statusBarHeight)
                .background(color = Color.White)
                .zIndex(0.1f),
            contentAlignment = Alignment.BottomStart
        ) {
            IconButton(
                onClick = {
                    onFinishListener()
                },
            ) {
                Icon(
                    imageVector = Lego.Default.ArrowLeft(),
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(24.dp),
                )
            }
        }

        Column(
            modifier = modifier
                .fillMaxSize()
                .background(color = Color(0xFFFAFAFA)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.mipmap.lib_market_activity_product_detail_ic_invalid),
                contentDescription = null
            )

            LegoText(
                text = "商品已失效",
                attribute = lego_design_label_02_400,
                color = lego_design_color_text_icon_black_4,
                modifier = Modifier.padding(top = lego_design_spacing_m)
            )
        }
    }
}