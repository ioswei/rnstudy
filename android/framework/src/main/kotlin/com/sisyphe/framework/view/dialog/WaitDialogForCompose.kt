package com.sisyphe.framework.view.dialog

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.lego.modifier.clickableNoInteraction

@Composable
fun WaitDialogForCompose() {

    Box(
        modifier = Modifier
            .fillMaxSize().clickableNoInteraction {
            },
        contentAlignment = Alignment.Center

    ) {
        AndroidView(
            modifier = Modifier
                .fillMaxSize(),
            factory = { context ->
                WaitingDialogAndroidView(context)
            }
        )
    }
}