package com.sisyphe.mobile.activity.shop_around.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lego.basic.LegoText
import com.lego.design.lego_design_body_03_400
import com.sisyphe.mobile.R

@Composable
fun ShopAroundNoData(modifier: Modifier) {

    Column(modifier = modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {


        Image(
            painter = painterResource(R.mipmap.lib_framework_v2_no_data),
            "",
            modifier = Modifier
                .padding(top = 113.dp)
                .size(130.dp),
            contentScale = ContentScale.FillWidth
        )

        LegoText("暂无内容，先看看别的吧", attribute = lego_design_body_03_400, modifier = Modifier.padding(top = 16.dp))

    }
}