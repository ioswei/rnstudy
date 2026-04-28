package com.sisyphe.mobile.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lego.basic.LegoImage
import com.sisyphe.mobile.R

@Composable
fun SplashComponent(modifier: Modifier = Modifier) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color(0xFF046626)),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedVisibility(true) {
            LegoImage(
                model = R.drawable.ic_splash_logo,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .padding(top = 160.dp)
                    .width(130.dp)
                    .aspectRatio(540f / 222f)
                    .align(Alignment.TopCenter)
            )
        }
    }
}

@Preview
@Composable
private fun SplashComponentPreview() {
    SplashComponent()
}