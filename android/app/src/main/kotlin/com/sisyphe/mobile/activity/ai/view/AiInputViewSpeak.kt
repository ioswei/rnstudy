package com.sisyphe.mobile.activity.ai.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lego.basic.LegoText
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_xs
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * 说话状态
 */
@Composable
fun AiInputViewSpeak(
    inputType: MutableState<Int>,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(modifier = Modifier.height(lego_design_spacing_m))
        LegoText(
            text = if (inputType.value == 2) {
                "松开发送，上滑取消"
            } else {
                "松手取消"
            },
            color = if (inputType.value == 2) {
                Color(0x66000000)
            } else {
                Color(0xffe91331)
            },
            modifier = Modifier,
            attribute = lego_design_label_03_400
        )

        Spacer(modifier = Modifier.height(lego_design_spacing_xs))

        var volumeLevels by remember {
            mutableStateOf(List(50) { 0.dp })
        }

        // 模拟音量数据变化
        LaunchedEffect(Unit) {
            while (true) {
                volumeLevels = List(50) { Random.nextInt(0, 8).dp }
                delay(100L)
            }
        }

        AiRecordingBarWaveView(volumeLevels = volumeLevels, inputType)

    }
}

@Preview
@Composable
private fun AiInputViewSpeakPreview() {
    val state = remember { mutableIntStateOf(2) }
    AiInputViewSpeak(
        state
    )
}
