package com.sisyphe.framework

import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pocket.doraemon.screenHeight
import com.pocket.doraemon.screenWidth
import java.math.BigDecimal


/**
 * 分辨率因子
 */
const val pixelRatio = 0.5

fun dealLowResolution(): BigDecimal {
    val width = screenWidth
    val height = screenHeight
    return BigDecimal(width).divide(BigDecimal(height), 2, BigDecimal.ROUND_HALF_UP)
}

@Composable
fun Dp.actualWidth(): Dp {
    val screenWidth = LocalConfiguration.current.screenWidthDp

    val itemWidth by remember {
        derivedStateOf {
            (this.value / 390) * screenWidth
        }
    }

    return itemWidth.dp
}