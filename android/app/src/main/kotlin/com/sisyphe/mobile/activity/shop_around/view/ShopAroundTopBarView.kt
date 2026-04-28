package com.sisyphe.mobile.activity.shop_around.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_title_03_500
import com.lego.modifier.clickableNoInteraction

@Composable
fun ShopAroundTopBar(
    title: String = "",
    isBlackTheme: Boolean = false,
    clickLeft: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp),
        contentAlignment = Alignment.CenterStart
    ) {

        Icon(
            imageVector = Lego.Default.ArrowLeft(),
            contentDescription = null,
            tint = if (isBlackTheme) {
                Color.Black
            } else {
                Color.White
            },
            modifier = Modifier
                .clickableNoInteraction {
                    clickLeft.invoke()
                }
                .padding(start = lego_design_spacing_m)
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            LegoText(
                title, attribute = lego_design_title_03_500, color = if (isBlackTheme) {
                    Color.Black
                } else {
                    Color.White
                }
            )
        }
    }
}