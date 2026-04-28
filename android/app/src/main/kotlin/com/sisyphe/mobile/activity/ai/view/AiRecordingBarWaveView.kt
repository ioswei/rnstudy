package com.sisyphe.mobile.activity.ai.view

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 音频输入动画
 */
@Composable
fun AiRecordingBarWaveView(volumeLevels: List<Dp>, inputType: MutableState<Int>) {
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment =Alignment.CenterVertically ,
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (inputType.value == 2) {
                    Color(0xff378B54)
                } else {
                    Color(0xffE91331)
                }, shape = RoundedCornerShape(8.dp)
            )
            .height(46.dp),
    ) {
        volumeLevels.forEach { halfHeight ->
            val animatedHeight by animateDpAsState(targetValue = halfHeight, animationSpec = tween(100),
                label = ""
            )
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(animatedHeight * 2) // 从中心向上下延展
                    .padding(start = 2.dp, end = 2.dp)
                    .background(
                        Color.White, RoundedCornerShape(2.dp)
                    )
                    .clip(MaterialTheme.shapes.small)
            )
        }
    }
}