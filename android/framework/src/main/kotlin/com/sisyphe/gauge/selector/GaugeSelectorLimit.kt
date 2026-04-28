package com.sisyphe.gauge.selector

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_spacing_l
import com.lego.design.lego_design_spacing_xl
import com.lego.design.lego_design_spacing_xs
import com.sisyphe.framework.R
import com.sisyphe.gauge.selector.viewmodel.GaugeSelectorNewViewModel

/**
 * 规格选择器限购提示
 */
@Preview
@Composable
fun GaugeSelectorLimit(gaugeSelectorViewModel: GaugeSelectorNewViewModel = viewModel()) {

    val purchaseLimitInfo = remember {
        gaugeSelectorViewModel.purchaseLimitInfo
    }

    //有限购信息
    if (purchaseLimitInfo.value.limit.value > 0) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = lego_design_spacing_l),

            ) {

            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {

                Image(
                    painter = painterResource(R.drawable.gauge_limit_top_arrow), "",
                    modifier = Modifier.padding(end = 47.dp)
                )
                Row(
                    modifier = Modifier
                        .height(28.dp)
                        .background(Color(0xfff7f7f7), shape = RoundedCornerShape(4.dp)),
                    verticalAlignment = Alignment.CenterVertically

                ) {

                    Box(
                        modifier = Modifier
                            .width(24.dp)
                            .height(28.dp)
                            .background(
                                Color(0xFFFCF2F2),
                                shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(painter = painterResource(R.drawable.gauge_select_bg), "")
                    }

                    val limit = purchaseLimitInfo.value.limit
                    val purchased = purchaseLimitInfo.value.purchased

                    Spacer(modifier = Modifier.width(lego_design_spacing_xs))

                    LegoText("最多可购买", color = lego_design_color_text_icon_black_3)

                    LegoText(limit.value.toString(), color = Color(0xffC50000))

                    LegoText("件（已购买", color = lego_design_color_text_icon_black_3)

                    LegoText(
                        purchased.value.toString(), color =
                        if (purchased.value == 0) {
                            lego_design_color_text_icon_black_3
                        } else {
                            Color(0xffC50000)
                        }
                    )

                    LegoText("）", color = lego_design_color_text_icon_black_3)
                }

            }


        }
    } else {
        Spacer(modifier = Modifier.height(lego_design_spacing_xl))
    }


}

