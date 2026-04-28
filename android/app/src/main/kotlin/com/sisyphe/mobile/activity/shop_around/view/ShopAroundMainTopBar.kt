package com.sisyphe.mobile.activity.shop_around.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_color_text_icon_white_3
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_title_04_500
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.framework.clickTrack
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundHomeViewModel
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Composable
fun ShopAroundMainTopBar(shopAroundHomeViewModel: ShopAroundHomeViewModel = viewModel(), isClosePage: () -> Unit) {

    val stationName = remember {
        shopAroundHomeViewModel.stationName
    }

    val stationAddress = remember {
        shopAroundHomeViewModel.stationAddress
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = lego_design_spacing_m, end = lego_design_spacing_m)
            .height(40.dp),
    ) {

        Image(
            painter = painterResource(R.drawable.shop_around_location_top),
            "", modifier = Modifier.padding(bottom = 1.dp)
                .size(32.dp)
                .align(Alignment.CenterVertically)
        )

        Spacer(modifier = Modifier.width(lego_design_spacing_xs))


        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickableNoInteraction {
                clickTrack {
                    buildJsonObject {
                        put("Page", "逛店模式主页")
                        put("Component", "逛店模式主页—门店选择器")
                    }
                }
                shopAroundHomeViewModel.isClickChooseStore.value = true
            }) {
                LegoText(
                    stationName.value, attribute = lego_design_title_04_500, color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Lego.Default.ChevronDown(),
                    contentDescription = "logo",
                    tint = lego_design_color_text_icon_white_3,
                    modifier = Modifier
                        .padding(start = lego_design_spacing_xxs)
                        .size(16.dp),
                )
            }

            LegoText(
                stationAddress.value, attribute = lego_design_label_03_400, color = Color(0x99FFFFFF),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(modifier = Modifier.width(lego_design_spacing_s))

        Box(
            modifier = Modifier
                .width(72.dp)
                .height(32.dp)
                .background(
                    color = Color(0x4DFFFFFF),
                    shape = RoundedCornerShape(4.dp)
                )
                .align(Alignment.CenterVertically)
                .clickableNoInteraction {
                    isClosePage.invoke()
                },
            contentAlignment = Alignment.Center

        ) {
            LegoText("退出逛店", attribute = lego_design_label_02_400, color = lego_design_color_text_icon_white_3)
        }

    }
}