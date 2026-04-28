package com.sisyphe.mobile.activity.shop_around.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lego.basic.LegoText
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_title_03_500
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundHeavyRecommendViewModel
import com.sisyphe.mobile.activity.view.LazyColumnDragAndDrop

/**
 * 拖拽view
 */
@Composable
fun ShopAroundDragView(
    shopAroundHeavyRecommendViewModel: ShopAroundHeavyRecommendViewModel,
    isClose: () -> Unit = {},

) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .padding(top = 195.dp)
            .background(color = Color(0xffF7F7F7), shape = RoundedCornerShape(12.dp))
    ) {

        Box(
            contentAlignment = Alignment.CenterEnd,
            modifier = Modifier
                .height(44.dp)
                .padding(end = lego_design_spacing_m, start = lego_design_spacing_m)
        ) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                LegoText("编辑分类", attribute = lego_design_title_03_500)
            }
            Image(painter = painterResource(R.drawable.close_regular), "", modifier = Modifier.clickableNoInteraction {
                isClose.invoke()
            })
        }
        LazyColumnDragAndDrop(shopAroundHeavyRecommendViewModel)
    }
}

