package com.sisyphe.mobile.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import com.lego.basic.dpToPx
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xxs
import kotlin.math.roundToInt

/**
 * 单行 Row 超出部分不展示
 */
@Composable
 fun HeavyDetailSingleRow(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val space = lego_design_spacing_xxs.dpToPx().roundToInt()
    val spaceDivider = lego_design_spacing_s.dpToPx().roundToInt()

    Layout(
        modifier = modifier,
        content = content
    ) { measurableList, constraints ->
        val placeableList = measurableList.map { measurable ->
            measurable.measure(constraints)
        }

        layout(constraints.maxWidth, placeableList[0].height) {
            var xPosition = 0

            placeableList.forEach { placeable ->
                val maxWidth = constraints.maxWidth - spaceDivider - spaceDivider
                if (xPosition < maxWidth && (xPosition + placeable.width + space) < maxWidth) {
                    placeable.placeRelative(x = xPosition, y = 0)

                    xPosition += (placeable.width + space)
                } else {
                    return@layout
                }
            }
        }
    }
}
