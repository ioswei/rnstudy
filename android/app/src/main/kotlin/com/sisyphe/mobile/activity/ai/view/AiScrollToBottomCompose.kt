package com.sisyphe.mobile.activity.ai.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.ai.viewModel.AiIntentViewModel
import com.sisyphe.mobile.activity.ai.viewModel.AiMessageViewModel
import kotlin.math.pow

@Composable
fun AiScrollToBottomCompose(
    aiIntentViewModel: AiIntentViewModel = viewModel(),
    aiMessageViewModel: AiMessageViewModel = viewModel(),
) {
    val isScrollToBottom = remember { aiIntentViewModel.isScrollToBottom }

    //返回到底部按钮
    AnimatedVisibility(
        visible = isScrollToBottom.value,
        enter = slideInVertically(
            initialOffsetY = { 200 },
            animationSpec = tween(
                durationMillis = 300,
                easing = { fraction ->
                    (fraction.toDouble().pow(2.0) * (3.0 - 2.0 * fraction)).toFloat()
                }
            )
        ) + fadeIn(animationSpec = tween(durationMillis = 300)),
        exit = slideOutVertically(
            targetOffsetY = { 200 },
            animationSpec = tween(
                durationMillis = 300,
                easing = { fraction ->
                    (fraction.toDouble().pow(2.0) * (3.0 - 2.0 * fraction)).toFloat()
                }
            )
        ) + fadeOut(animationSpec = tween(durationMillis = 500))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 160.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Image(painter = painterResource(R.drawable.ic_ai_back_to_bottom), "滑动到底部",
                modifier = Modifier.clickableNoInteraction {
                    aiIntentViewModel.isUserClickScrollToBottom.value = true
                    aiMessageViewModel.updateToBottom(true)
                })
        }
    }
}