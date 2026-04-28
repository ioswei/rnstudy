package com.sisyphe.mobile.activity.ai.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_body_02_400
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_2
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_xs
import com.sisyphe.mobile.activity.ai.data.AiMessageData
import com.sisyphe.mobile.activity.ai.viewModel.AiMessageViewModel

/**
 * 系统异常
 */
@Composable
fun AiExceptionCompose(
    aiMessageDataItem: AiMessageData,
    aiMessageViewModel: AiMessageViewModel = viewModel()
) {
    var exceptionMessage = aiMessageDataItem.message.value
    Row(
        modifier = Modifier
            .background(
                color =
                Color.White,
                shape = RoundedCornerShape(
                    topStart =
                    0.dp,

                    topEnd =
                    8.dp,
                    bottomStart = 8.dp,
                    bottomEnd = 8.dp
                )
            )
            .then(
                Modifier
                    .border(
                        width = 1.dp,
                        color = lego_design_color_line_gray_2,
                        shape = RoundedCornerShape(
                            topStart = 0.dp,
                            topEnd = 8.dp,
                            bottomStart = 8.dp,
                            bottomEnd = 8.dp
                        )
                    )
            )
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }) {
                if (exceptionMessage.isBlank()) {
                    aiMessageViewModel.retrySendMessage()
                }
            }
            .padding(
                horizontal = lego_design_spacing_m,
                vertical = lego_design_spacing_xs
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {

        if (exceptionMessage.isBlank()) {
            exceptionMessage = "系统异常"
        }
        LegoText(
            text = exceptionMessage,
            attribute = lego_design_body_02_400,
            color = lego_design_color_text_icon_black_2,
        )

        if (exceptionMessage == "系统异常") {
            Icon(
                imageVector = Lego.Default.Refresh(),
                "刷新",
                tint = lego_design_color_text_icon_brand_primary,
                modifier = Modifier
                    .padding(start = lego_design_spacing_xs)
                    .width(16.dp)
                    .height(16.dp)
            )
        }
    }
}

