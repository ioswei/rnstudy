package com.sisyphe.mobile.activity.ai.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.lego.LegoDialogBox
import com.lego.modifier.clickableNoInteraction
import com.lego.rememberLegoDialogBoxState
import com.sisyphe.mobile.activity.ai.viewModel.AiIntentViewModel


/**
 * 全局加载框
 */
@Composable
fun AlertDialogCompose(
    aiIntentViewModel: AiIntentViewModel = viewModel()
) {
    val isShowAwaitDialog by remember { aiIntentViewModel.isShowAwaitDialog }

    if (isShowAwaitDialog) {
        LegoDialogBox(
            state = rememberLegoDialogBoxState(
                dimAmount = 0f,
                visible = true
            )
        ) {
            Box(
                contentAlignment = Alignment.TopCenter,
                modifier = Modifier
                    .clickableNoInteraction {
                        aiIntentViewModel.hideAwaitDialog()
                    }
                    .fillMaxSize()
                    .padding(top = 200.dp)
            ) {
                val composition by rememberLottieComposition(LottieCompositionSpec.Asset("ai_loading.json"))
                val progress by animateLottieCompositionAsState(
                    composition = composition, iterations = LottieConstants.IterateForever, isPlaying = true
                )
                LottieAnimation(
                    composition = composition,
                    progress = { progress },
                    modifier = Modifier
                        .size(48.dp)
                )
            }
        }
    }
}