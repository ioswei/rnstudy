package com.sisyphe.mobile.activity.ai.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.design.lego_design_body_03_400
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_spacing_s
import com.lego.modifier.clickableNoInteraction
import com.poseidon.Poseidon
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.ai.viewModel.AiIntentViewModel
import com.sisyphe.mobile.activity.ai.viewModel.AiMessageViewModel
import com.sisyphe.toolkit.CommonConstant

/**
 * ai 定位提示
 */
@Preview
@Composable
fun ALocationAlertCompose(
    aiIntentViewModel: AiIntentViewModel = viewModel(),
    aiMessageViewModel: AiMessageViewModel = viewModel()
) {

    val startLocationViewPositionX = remember {
        aiIntentViewModel.startLocationViewPositionX
    }

    val density = LocalDensity.current

    Column(
        modifier = Modifier
            .fillMaxWidth(),
    ) {

        val start = with(density) { startLocationViewPositionX.value.toDp() }

        if (start > 8.dp) {
            Box(
                modifier = Modifier
                    .padding(start = start - 8.dp, top = 70.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    painter = painterResource(R.drawable.ai_location_alert_arrow),
                    "",
                    tint = Color.White,
                    modifier = Modifier
                        .width(16.dp)
                        .height(8.dp)

                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp)
                    .background(Color.White, shape = RoundedCornerShape(8.dp))
                    .padding(
                        start = lego_design_spacing_s,
                        end = lego_design_spacing_s,
                        top = 10.dp,
                        bottom = 10.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {

                LegoText(
                    "小西会识别附近门店，在你靠近或逛店时优先推荐店内图书 让你畅享逛店体验",
                    attribute = lego_design_body_03_400,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(lego_design_spacing_s))

                Box(
                    modifier = Modifier
                        .border(
                            1.dp,
                            color = lego_design_color_text_icon_brand_primary,
                            shape = RoundedCornerShape(2.dp)
                        )
                        .width(72.dp)
                        .height(24.dp)
                        .clickableNoInteraction {
                            Poseidon.putBoolean(
                                CommonConstant.SpKey.HAS_SHOW_LOCATION_ALERT,
                                true
                            )
                            aiMessageViewModel.isHideStartLocationAlert.value = true
                        },
                    contentAlignment = Alignment.Center
                ) {
                    LegoText(
                        "我知道了",
                        color = lego_design_color_text_icon_brand_primary,
                        attribute = lego_design_label_03_400
                    )
                }
            }
        }
    }
}