package com.sisyphe.mobile.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.design.lego_design_color_background_gray_2

@Composable
internal fun OverlayComponent(
    firstScreenViewModel: FirstScreenViewModel = viewModel(),
    lazyGridState: LazyGridState
) {
    val maxOffset by with(LocalDensity.current) {
        remember {
            derivedStateOf {
                80.dp.roundToPx()
            }
        }
    }
    var componentOffsetPercent by remember { mutableFloatStateOf(0f) }
    var targetIndex by remember { mutableIntStateOf(0) }

    val backgroundColor by remember { firstScreenViewModel.backgroundColor }
    val screenWidth = with(LocalConfiguration.current) { remember { screenWidthDp.dp } }
    val screenHeight = with(LocalConfiguration.current) { remember { screenHeightDp.dp } }
    Box(
        modifier = Modifier
            .width(screenWidth)
            .height(screenHeight)
            .background(
                brush = Brush.verticalGradient(
                    0f to backgroundColor.copy(alpha = if (0 == targetIndex) (1f - componentOffsetPercent) else 0f),
                    .4f to Color.White.copy(alpha = if (0 == targetIndex) (1f - componentOffsetPercent) else 0f),
                    1f to lego_design_color_background_gray_2,
                )
            )
    )

    LaunchedEffect(key1 = lazyGridState) {
        snapshotFlow { lazyGridState.firstVisibleItemScrollOffset }
            .collect { offset ->
                componentOffsetPercent = if (offset in 0..maxOffset) {
                    (offset / maxOffset.toFloat()).coerceIn(0f..1f)
                } else {
                    1f
                }
            }
    }

    LaunchedEffect(key1 = lazyGridState) {
        snapshotFlow { lazyGridState.firstVisibleItemIndex }
            .collect { index ->
                targetIndex = index
            }
    }
}