package com.sisyphe.culture.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lego.component.LegoActionBar
import com.lego.design.Lego
import com.lego.design.lego_design_color_background_gray_1

@Composable
internal fun CultureInfoScaffold(
    modifier: Modifier = Modifier,
    bottomBar: @Composable (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier
                .fillMaxSize()
                .weight(1f)
                .background(color = lego_design_color_background_gray_1)
                .verticalScroll(rememberScrollState())
        ) {
            content()
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .background(color = Color.White),
            contentAlignment = Alignment.Center
        ) {
            bottomBar?.invoke()
        }
    }
}

@Composable
internal fun CultureInfoComponent(modifier: Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
    ) {
        LegoActionBar(
            title = "预填信息",
            backgroundColor = Color.Transparent,
            titleColor = Color.White,
            navigationScope = {
                Icon(
                    imageVector = Lego.Default.ArrowLeft(),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .fillMaxHeight()
                        .aspectRatio(1f)
                )
            }
        )
    }
}

@Preview
@Composable
private fun CultureInfoScaffoldPreview() {
    CultureInfoComponent(modifier = Modifier.fillMaxSize())
}