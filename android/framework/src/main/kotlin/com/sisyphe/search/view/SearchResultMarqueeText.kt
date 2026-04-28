package com.sisyphe.search.view

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.lego.basic.LegoText
import com.lego.design.lego_design_label_05_400
import kotlinx.coroutines.delay


/**
 * 搜索页面决策引导文案的动画效果
 */
@Composable
fun MarqueeText(texts: List<String>, switchDuration: Long = 5000) {

    if (texts.size > 1) {
        // 初始值为 0
        var selectPosition by remember { mutableIntStateOf(0) }

        LaunchedEffect(Unit) {
            while (true) {
                delay(switchDuration)
                if (selectPosition == texts.size - 1) {
                    selectPosition = 0
                } else if (selectPosition < texts.size) {
                    selectPosition++
                } else {
                    selectPosition--
                }
            }
        }

        AnimatedContent(
            targetState = selectPosition,
            transitionSpec = {
                if (targetState > initialState || targetState == 0) {
                    // 数字变大时，进入的数字从下往上变深划入，退出的数字从下往上变浅划出
                    (slideInVertically { height -> height } + fadeIn()).togetherWith(slideOutVertically { height -> -height } + fadeOut())
                } else {
                    // 数字变小时，进入的数字从上往下变深划入，退出的数字从上往下变浅划出
                    (slideInVertically { height -> -height } + fadeIn()).togetherWith(slideOutVertically { height -> height } + fadeOut())
                }
            }, label = ""
        ) { targetPosition ->
            LegoText(attribute = lego_design_label_05_400, text = texts[targetPosition], color = Color(0x99000000))
        }

    } else {
        if (texts.isNotEmpty()) {
            LegoText(attribute = lego_design_label_05_400, text = texts[0], color = Color(0x99000000))
        }
    }


}