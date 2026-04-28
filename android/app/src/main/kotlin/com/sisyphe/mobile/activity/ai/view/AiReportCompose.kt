package com.sisyphe.mobile.activity.ai.view

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_color_background_brand_primary_6
import com.lego.design.lego_design_color_line_brand_primary
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_5
import com.lego.design.lego_design_label_01_500
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_label_02_500
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxl
import com.sisyphe.mobile.activity.ai.viewModel.AiIntentViewModel


/**
 * ai举报页面
 */

@Composable
fun AiReportCompose(
    showSheetCustom: MutableState<Boolean>,
    aiIntentViewModel: AiIntentViewModel = viewModel()
) {

    /**
     * 当前选择的的举报类型
     */
    val nowChooseType = remember {
        aiIntentViewModel.isReportType
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .background(
                color = Color.White,
                shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
            )
            .padding(start = lego_design_spacing_m, end = lego_design_spacing_m)
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            contentAlignment = Alignment.CenterEnd
        ) {

            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                LegoText("举报")
            }

            Icon(imageVector = Lego.Default.CloseRegular(), "关闭", modifier = Modifier.clickable {
                showSheetCustom.value = false

            })
        }

        Row {

            Row(
                modifier = Modifier
                    .weight(1f)
                    .border(
                        width = 1.dp,
                        color = if (nowChooseType.value == 1) {
                            lego_design_color_line_brand_primary
                        } else {
                            Color(0xffF0F0F0)
                        },
                        shape = RoundedCornerShape(4.dp)
                    )
                    .background(color = Color.White, shape = RoundedCornerShape(4.dp))
                    .padding(lego_design_spacing_xs)
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }) {
                        nowChooseType.value = 1
                    },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {

                LegoText(
                    "淫秽色情", attribute = lego_design_label_02_500,
                    color = if (nowChooseType.value == 1) {
                        lego_design_color_line_brand_primary
                    } else {
                        lego_design_color_text_icon_black_1
                    },
                )
            }

            Spacer(modifier = Modifier.width(lego_design_spacing_s))

            Row(
                modifier = Modifier
                    .weight(1f)
                    .border(
                        width = 1.dp,
                        color = if (nowChooseType.value == 2) {
                            lego_design_color_line_brand_primary
                        } else {
                            Color(0xffF0F0F0)
                        },
                        shape = RoundedCornerShape(4.dp)
                    )
                    .background(color = Color.White, shape = RoundedCornerShape(4.dp))
                    .padding(lego_design_spacing_xs)
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }) {
                        nowChooseType.value = 2
                    },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {

                LegoText(
                    "营销广告", attribute = lego_design_label_02_500,
                    color = if (nowChooseType.value == 2) {
                        lego_design_color_line_brand_primary
                    } else {
                        lego_design_color_text_icon_black_1
                    },
                )
            }

            Spacer(modifier = Modifier.width(lego_design_spacing_s))

            Row(
                modifier = Modifier
                    .weight(1f)
                    .border(
                        width = 1.dp,
                        color = if (nowChooseType.value == 3) {
                            lego_design_color_line_brand_primary
                        } else {
                            Color(0xffF0F0F0)
                        },
                        shape = RoundedCornerShape(4.dp)
                    )
                    .background(color = Color.White, shape = RoundedCornerShape(4.dp))
                    .padding(lego_design_spacing_xs)
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }) {
                        nowChooseType.value = 3
                    },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {

                LegoText(
                    "恶意谩骂", attribute = lego_design_label_02_500,
                    color = if (nowChooseType.value == 3) {
                        lego_design_color_line_brand_primary
                    } else {
                        lego_design_color_text_icon_black_1
                    },
                )
            }
        }

        Row(modifier = Modifier.padding(top = lego_design_spacing_m)) {

            Row(
                modifier = Modifier
                    .weight(1f)
                    .border(
                        width = 1.dp,
                        color = if (nowChooseType.value == 4) {
                            lego_design_color_line_brand_primary
                        } else {
                            Color(0xffF0F0F0)
                        },
                        shape = RoundedCornerShape(4.dp)
                    )
                    .background(color = Color.White, shape = RoundedCornerShape(4.dp))
                    .padding(lego_design_spacing_xs)
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }) {
                        nowChooseType.value = 4
                    },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {

                LegoText(
                    "违法信息", attribute = lego_design_label_02_500,
                    color = if (nowChooseType.value == 4) {
                        lego_design_color_line_brand_primary
                    } else {
                        lego_design_color_text_icon_black_1
                    },
                )
            }

            Spacer(modifier = Modifier.width(lego_design_spacing_s))


            Row(
                modifier = Modifier
                    .weight(1f)
                    .border(
                        width = 1.dp,
                        color = if (nowChooseType.value == 5) {
                            lego_design_color_line_brand_primary
                        } else {
                            Color(0xffF0F0F0)
                        },
                        shape = RoundedCornerShape(4.dp)
                    )
                    .background(color = Color.White, shape = RoundedCornerShape(4.dp))
                    .padding(lego_design_spacing_xs)
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }) {
                        nowChooseType.value = 5
                    },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {

                LegoText(
                    "虚假谣言", attribute = lego_design_label_02_500,
                    color = if (nowChooseType.value == 5) {
                        lego_design_color_line_brand_primary
                    } else {
                        lego_design_color_text_icon_black_1
                    },
                )
            }

            Spacer(modifier = Modifier.width(lego_design_spacing_s))

            Row(
                modifier = Modifier
                    .weight(1f)
                    .border(
                        width = 1.dp,
                        color = if (nowChooseType.value == 6) {
                            lego_design_color_line_brand_primary
                        } else {
                            Color(0xffF0F0F0)
                        },
                        shape = RoundedCornerShape(4.dp)
                    )
                    .background(color = Color.White, shape = RoundedCornerShape(4.dp))
                    .padding(lego_design_spacing_xs)
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }) {
                        nowChooseType.value = 6
                    },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegoText(
                    "其他", attribute = lego_design_label_02_500,
                    color = if (nowChooseType.value == 6) {
                        lego_design_color_line_brand_primary
                    } else {
                        lego_design_color_text_icon_black_1
                    },
                )
            }
        }

        if (nowChooseType.value == 6) {
            AiReportReasonCompose()
        }

        val context = LocalContext.current

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = lego_design_spacing_m, bottom = lego_design_spacing_xxl)
                .height(40.dp)
                .background(
                    color =
                    if (nowChooseType.value == 0) {
                        Color.Gray
                    } else {
                        lego_design_color_background_brand_primary_6
                    },

                    shape = RoundedCornerShape(4.dp)
                )
                .clickable {
                    if (nowChooseType.value != 0) {
                        aiIntentViewModel.isShowBottomSheet.value = false
                        aiIntentViewModel.cleanReportMessage()
                        Toast
                            .makeText(context, "举报成功，感谢你的举报", Toast.LENGTH_SHORT)
                            .show()
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            LegoText("提交", attribute = lego_design_label_01_500, color = Color.White)
        }

    }

}

/**
 * 举报原因
 */
@Composable
fun AiReportReasonCompose(aiIntentViewModel: AiIntentViewModel = viewModel()) {
    var userMessage by remember { aiIntentViewModel.reportMessage }
    Column(
        modifier = Modifier
            .imePadding()
            .padding(top = lego_design_spacing_m)
            .height(112.dp)
    ) {
        LegoText("举报原因（选填）", attribute = lego_design_label_02_400)
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(
                    start = lego_design_spacing_s,
                    top = lego_design_spacing_s,
                    bottom = lego_design_spacing_s
                )
        ) {
            BasicTextField(
                modifier = Modifier
                    .fillMaxWidth(),

                value = userMessage,

                onValueChange = {
                    userMessage = it
                },

                textStyle = TextStyle(
                    fontSize = 16.sp,
                    color = Color.Black
                ),

                keyboardOptions = KeyboardOptions.Default.copy(
                    imeAction = ImeAction.Send
                ),

                keyboardActions = KeyboardActions(
                    onSend = {

                    }
                ),
            )

            if (userMessage.isEmpty()) {
                LegoText(
                    "请输入",
                    attribute = lego_design_label_02_400,
                    modifier = Modifier.fillMaxWidth(),
                    color = lego_design_color_text_icon_black_5
                )
            }
        }
    }
}


@Preview
@Composable
fun AiReportComposePreview() {
    val isShow = remember { mutableStateOf(true) }
    AiReportCompose(isShow)
}
