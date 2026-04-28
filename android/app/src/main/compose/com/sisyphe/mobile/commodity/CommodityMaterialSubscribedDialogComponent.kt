package com.sisyphe.mobile.commodity

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.lego.basic.LegoText
import com.lego.design.lego_design_body_02_400
import com.lego.design.lego_design_color_background_brand_primary_6
import com.lego.design.lego_design_color_background_gray_1
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_white_1
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_xl
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_title_02_500

@Composable
fun CommodityMaterialSubscribedDialogComponent(
    modifier: Modifier = Modifier,
    commodityMaterialViewModel: CommodityMaterialViewModel
) {
    Dialog(
        onDismissRequest = {
            commodityMaterialViewModel.hideOnCancelSubscribedDialog()
        },
        properties = DialogProperties()
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(color = Color.White, shape = RoundedCornerShape(8.dp))
                .padding(horizontal = lego_design_spacing_m, vertical = lego_design_spacing_m)
        ) {
            LegoText(
                text = "取消提醒",
                attribute = lego_design_title_02_500,
                color = lego_design_color_text_icon_black_1,
                modifier = Modifier.align(Alignment.Start)
            )

            LegoText(
                text = "取消后，将不接收预售开始提醒通知",
                attribute = lego_design_body_02_400,
                color = lego_design_color_text_icon_black_1,
                modifier = Modifier
                    .padding(top = lego_design_spacing_xxs)
                    .fillMaxWidth()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = lego_design_spacing_xl),
                horizontalArrangement = Arrangement.End
            ) {
                LegoText(
                    text = "取消",
                    attribute = lego_design_label_02_400,
                    color = lego_design_color_text_icon_black_1,
                    modifier = Modifier
                        .padding(end = lego_design_spacing_m)
                        .background(color = lego_design_color_background_gray_1, shape = RoundedCornerShape(4.dp))
                        .border(width = 1.dp, color = lego_design_color_line_gray_2, shape = RoundedCornerShape(4.dp))
                        .padding(horizontal = lego_design_spacing_m, vertical = lego_design_spacing_xs)
                        .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                            commodityMaterialViewModel.hideOnCancelSubscribedDialog()
                        }
                )

                LegoText(
                    text = "确认",
                    attribute = lego_design_label_02_400,
                    color = lego_design_color_text_icon_white_1,
                    modifier = Modifier
                        .background(color = lego_design_color_background_brand_primary_6, shape = RoundedCornerShape(4.dp))
                        .padding(horizontal = lego_design_spacing_m, vertical = lego_design_spacing_xs)
                        .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                            commodityMaterialViewModel.togglePreSaleRemindState()
                            commodityMaterialViewModel.hideOnCancelSubscribedDialog()
                        }
                )
            }
        }
    }
}