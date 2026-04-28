package com.sisyphe.mobile.view

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lego.basic.dpToPx
import com.lego.design.lego_design_color_background_gray_3
import com.sisyphe.mobile.R

/**
 * 重磅详情switchBar
 */
@Composable
fun HeavySwitchBar(
    width: Dp, height: Dp, padding: Dp = 1.dp,
    switchIsOpen: Boolean = true,
    block: (switchIsOpen: Boolean) -> Unit = { _ ->
    }
) {
    val interactionSource = remember { MutableInteractionSource() }
    val widthFloat = width.dpToPx()
    val heightFloat = height.dpToPx()
    // 指示器高度
    val indicationHeightSize = height - padding * 2
    //指示器宽度
    val indicationWidthSize = width / 2f
    //指示器打开情况下距离左边距离
    val openLeft = (width - padding - indicationWidthSize).dpToPx()
    //开关状态
    var isOpen by remember { mutableStateOf(switchIsOpen) }
    val paddingStart by animateFloatAsState(targetValue = if (isOpen) openLeft else padding.dpToPx(), label = "左右滑动动画")
    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .background(
                lego_design_color_background_gray_3,
                shape = RoundedCornerShape(height)
            )
    ) {
        Canvas(modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = interactionSource,
                indication = null, // 不显示点击效果
            ) {
                isOpen = !isOpen
                block(isOpen)
            }) {

            //背景
            drawRoundRect(
                color = Color(0xFFF7F7F7),
                topLeft = Offset.Zero,
                size = Size(widthFloat, heightFloat),
                cornerRadius = CornerRadius(heightFloat, heightFloat)
            )
        }
        val startPadding = (paddingStart / LocalDensity.current.density).dp

        //指示器
        Box(
            modifier = Modifier
                .padding(start = startPadding, top = padding, bottom = padding)
                .fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .width(indicationWidthSize)
                    .height(indicationHeightSize)
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }

        //图标
        Row(
            modifier = Modifier
                .padding()
                .fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Image(
                painter = painterResource(id = R.drawable.lib_market_activity_small_heavy_item),
                contentDescription = "小图模式",
                modifier = Modifier
                    .width(0.dp)
                    .weight(1f)
            )

            Image(
                painter = painterResource(id = R.drawable.lib_market_activity_large_heavy_item),
                contentDescription = "大图模式",
                modifier = Modifier
                    .width(0.dp)
                    .weight(1f)
            )
        }
    }
}