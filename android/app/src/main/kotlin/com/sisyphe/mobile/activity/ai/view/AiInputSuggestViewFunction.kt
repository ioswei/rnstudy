package com.sisyphe.mobile.activity.ai.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_label_02_500
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.framework.clickTrack
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.ai.viewModel.AiIntentViewModel
import com.sisyphe.mobile.activity.ai.viewModel.AiMessageViewModel
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * 快捷功能
 * 节省流量，不发送Intent
 * 直接显示本地功能
 */
@Composable
fun AiInputSuggestViewFunction(
    aiMessageViewModel: AiMessageViewModel = viewModel(),
    aiIntentViewModel: AiIntentViewModel = viewModel(),
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(lego_design_spacing_s),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_s)
        ) {
            ItemComponent(
                title = "会员码",
                painter = painterResource(R.drawable.ic_ai_input_recommend_vip_code),
                modifier = Modifier.clickableNoInteraction {
                    aiMessageViewModel.getLocalFunction(arrayListOf("会员码"))
                    aiMessageViewModel.updateToBottom()
                    aiIntentViewModel.inputClickType.value = 0
                    clickTrack {
                        buildJsonObject {
                            put("Page", "AI助手")
                            put("Component", "AI助手_底部快捷功能")
                        }
                    }

                }
            )

            ItemComponent(
                title = "积分",
                painter = painterResource(R.drawable.ic_ai_input_recommend_points),
                modifier = Modifier.clickableNoInteraction {
                    aiMessageViewModel.getLocalFunction(arrayListOf("积分"))
                    aiMessageViewModel.updateToBottom()
                    aiIntentViewModel.inputClickType.value = 0
                    clickTrack {
                        buildJsonObject {
                            put("Page", "AI助手")
                            put("Component", "AI助手_底部快捷功能")
                        }
                    }
                }
            )

            ItemComponent(
                title = "卡包",
                painter = painterResource(R.drawable.ic_ai_input_recommend_card),
                modifier = Modifier.clickableNoInteraction {
                    aiMessageViewModel.getLocalFunction(arrayListOf("卡包"))
                    aiMessageViewModel.updateToBottom()
                    aiIntentViewModel.inputClickType.value = 0
                    clickTrack {
                        buildJsonObject {
                            put("Page", "AI助手")
                            put("Component", "AI助手_底部快捷功能")
                        }
                    }
                }
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_s)
        ) {
            ItemComponent(
                title = "订单",
                painter = painterResource(R.drawable.ic_ai_input_recommend_order),
                modifier = Modifier.clickableNoInteraction {
                    aiMessageViewModel.getLocalFunction(arrayListOf("订单"))
                    aiMessageViewModel.updateToBottom()
                    aiIntentViewModel.inputClickType.value = 0
                    clickTrack {
                        buildJsonObject {
                            put("Page", "AI助手")
                            put("Component", "AI助手_底部快捷功能")
                        }
                    }
                }
            )

            ItemComponent(
                title = "优惠券",
                painter = painterResource(R.drawable.ic_ai_input_recommend_coupon),
                modifier = Modifier.clickableNoInteraction {
                    aiMessageViewModel.getLocalFunction(arrayListOf("优惠券"))
                    aiMessageViewModel.updateToBottom()
                    aiIntentViewModel.inputClickType.value = 0
                    clickTrack {
                        buildJsonObject {
                            put("Page", "AI助手")
                            put("Component", "AI助手_底部快捷功能")
                        }
                    }
                }
            )

            Spacer(
                modifier = Modifier
                    .weight(1f)
            )
        }
    }
}

@Composable
private fun RowScope.ItemComponent(
    modifier: Modifier = Modifier,
    title: String,
    painter: Painter
) {
    Row(
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .weight(1f)
            .border(
                width = 1.dp,
                color = lego_design_color_line_gray_2,
                shape = RoundedCornerShape(4.dp)
            )
            .background(color = Color.White, shape = RoundedCornerShape(4.dp))
            .padding(horizontal = lego_design_spacing_s, vertical = lego_design_spacing_xs)
    ) {
        Image(
            painter = painter,
            contentDescription = title,
            modifier = Modifier
                .padding(end = lego_design_spacing_xs / 2)
                .width(20.dp)
                .height(20.dp)
        )
        LegoText(
            text = title,
            attribute = lego_design_label_02_500,
            color = lego_design_color_text_icon_black_1,
            modifier = Modifier.padding(start = lego_design_spacing_xs / 2)
        )
    }
}