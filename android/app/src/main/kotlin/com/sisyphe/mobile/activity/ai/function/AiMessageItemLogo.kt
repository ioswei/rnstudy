package com.sisyphe.mobile.activity.ai.function

import android.util.Log
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lego.basic.LegoText
import com.lego.basic.pxToDp
import com.lego.design.lego_design_body_02_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_title_02_500
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.dp
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * logo 页面
 */
@Composable
fun AiMessageItemLogo(
) {

    val configure = LocalConfiguration.current
    val screenHeightDp = configure.screenHeightDp
    //60 表示logo 的一半  80表示actionbar
    val targetHeight = (screenHeightDp / 2) - 65.dp()
    val density = LocalDensity.current

    val statusBarHeight = WindowInsets.statusBars.getTop(LocalDensity.current)
    val isKeyboardShowTopSpace = statusBarHeight.pxToDp() + 44.dp + 25.dp

    //键盘状态监听
    val imeInsets = WindowInsets.ime
    val isKeyboardVisible = remember {
        mutableStateOf(true)
    }

    LaunchedEffect(imeInsets) {
        snapshotFlow { imeInsets.getBottom(density) }
            .distinctUntilChanged() // 去重：只在值发生变化时触发
            .collect { bottom ->
                val threshold = 50 // 设置一个阈值，例如50像素
                val isKeyboardVisibleNow = bottom > threshold
                if (isKeyboardVisible.value != isKeyboardVisibleNow) {
                    isKeyboardVisible.value = isKeyboardVisibleNow
                    Log.d("aa", "Keyboard visibility changed: ${isKeyboardVisible.value}")
                }
            }
    }

    val offsetY: Dp = if (isKeyboardVisible.value) isKeyboardShowTopSpace else (targetHeight).dp
    val size: Dp = if (isKeyboardVisible.value) 56.dp else 70.dp

    // 使用 animateDpAsState 实现动画
    val animatedOffset by animateDpAsState(
        targetValue = offsetY,
        animationSpec = tween(durationMillis = 100), label = ""
    )

    val logoAnimSize by animateDpAsState(
        targetValue = size,
        animationSpec = tween(durationMillis = 100), label = ""
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .offset(y = animatedOffset)
            .height(131.dp)
            .padding(start = lego_design_spacing_m),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Image(
            painter = painterResource(R.drawable.ic_ai_actionbar_logo),
            "",
            modifier = Modifier.size(logoAnimSize)
        )

        Spacer(modifier = Modifier.height(13.dp))

        LegoText(
            "我是西西弗AI助手 小西",
            attribute = lego_design_title_02_500,
            color = Color(0xE6000000)
        )

        LegoText(
            "需要图书推荐或门店找书？快来问我吧～",
            attribute = lego_design_body_02_400,
            color = Color(0x66000000)
        )
    }
}





