package com.sisyphe.mobile.view

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.sisyphe.framework.R

/**
 * 西西弗专用刷新组件
 */
@Composable
fun SisypheRefreshComponent(
    modifier: Modifier = Modifier,
    isDark: Boolean = false
) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(resId = if (isDark) R.raw.book_flipping_white else R.raw.book_flipping_green))
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever,
        isPlaying = true
    )
    LottieAnimation(
        composition = composition,
        progress = { progress },
        modifier = modifier
            .width(45.dp)
            .height(45.dp)
    )
}