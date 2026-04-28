package com.sisyphe.gauge.selector

import android.view.animation.Animation
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.airbnb.lottie.LottieAnimationView
import com.sisyphe.gauge.selector.viewmodel.GaugeSelectorNewViewModel


/**
 * 规格里面的全局加载框，和外面的模态加载框不是同一个
 */
@Composable
fun GaugeGlobalDialog(gaugeSelectorViewModel: GaugeSelectorNewViewModel = viewModel()) {

    val isShowLoadDialog = remember {
        gaugeSelectorViewModel.isShowLoadDialog
    }

    val context = LocalContext.current

    if (isShowLoadDialog.value) {
        //全局dialog
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x05000000))
                .clickable(enabled = false) {

                },
            contentAlignment = Alignment.Center

        ) {

            Box(
                modifier = Modifier
                    .width(72.dp)
                    .height(72.dp)
                    .background(Color(0x80000000), shape = RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                AndroidView(
                    factory = {
                        LottieAnimationView(context).apply {
                            setAnimation("book_flipping_white.json")
                            repeatCount = Animation.INFINITE
                        }
                    },
                    modifier = Modifier
                        .width(50.dp)
                        .height(50.dp),
                    update = {
                        it.playAnimation()
                    }
                )
            }
        }
    }

}