package com.sisyphe.mobile.activity.ai.view

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.design.lego_design_body_02_400
import com.lego.design.lego_design_color_line_brand_primary
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_xs
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.mobile.activity.ai.viewModel.AiMessageViewModel


/**
 * 单个消息父容器
 * view
 */
@Composable
fun AiMessageItemLogin(
    aiMessageViewModel: AiMessageViewModel = viewModel()
) {
    val showLoginAnim by remember {
        aiMessageViewModel.showLoginAnim
    }

    val borderColor by animateColorAsState(
        targetValue = if (showLoginAnim) lego_design_color_line_brand_primary else lego_design_color_line_gray_2,
        animationSpec = tween(durationMillis = 500), label = ""
    )

    Column(
        modifier = Modifier
            .background(
                color = Color.White,
                shape = RoundedCornerShape(
                    topStart = 0.dp,
                    topEnd = 8.dp,
                    bottomStart = 8.dp,
                    bottomEnd = 8.dp
                )
            )
            .border(
                width = 1.dp,
                shape = RoundedCornerShape(
                    topStart = 0.dp, topEnd = 8.dp, bottomStart = 8.dp, bottomEnd = 8.dp
                ), color = borderColor
            )
            .padding(
                start = lego_design_spacing_m,
                end = lego_design_spacing_m,
                top = lego_design_spacing_xs,
                bottom = lego_design_spacing_m
            )
    ) {

        LegoText(
            "亲爱的西西弗用户，你还没有登录，登录后，小西会更好的服务你",
            attribute = lego_design_body_02_400
        )

        val context = LocalContext.current
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp)
                .height(32.dp)
                .border(
                    width = 1.dp, shape = RoundedCornerShape(4.dp),
                    color = lego_design_color_text_icon_brand_primary
                )
                .clickable {
                    LoginJumpUtils.isLoginJump(context, true)
                },
            contentAlignment = Alignment.Center
        ) {
            LegoText(
                "点击登录",
                attribute = lego_design_label_02_400,
                color = lego_design_color_text_icon_brand_primary
            )
        }
    }
}

@Preview
@Composable
fun AiMessageItemLoginPreview() {
    AiMessageItemLogin()
}




