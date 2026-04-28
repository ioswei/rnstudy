package com.sisyphe.mobile.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lego.basic.LegoResizeAutoFillImage
import com.lego.basic.LegoText
import com.lego.basic.shiftShadow
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_white_2
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_shadow_home_book_ongray
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxxs
import com.lego.design.lego_design_title_05_400
import com.lego.design.lego_design_title_serif_02_600
import com.sisyphe.framework.actualWidth
import com.sisyphe.mobile.R
import kotlin.math.abs


/**
 * 即将上架item
 * 和首页ui一样 NewArrivalItemComponent
 */
@Composable
fun ComingSoonDetailsListItem() {
    val coverWidth = 120.dp.actualWidth()

    Column {
        Row(modifier = Modifier.fillMaxWidth()) {
            LegoResizeAutoFillImage(
                model = "",
                modifier = Modifier
                    .width(coverWidth)
                    .aspectRatio(.67f)
                    .shiftShadow(
                        attribute = lego_design_shadow_home_book_ongray
                    )
                    .background(color = Color.White),
                error = painterResource(id = R.mipmap.lib_framework_ic_book_right_angle_default),
                placeholder = painterResource(id = R.mipmap.lib_framework_ic_book_right_angle_default),
                resize = coverWidth,
                quality = 70,
            )

            Spacer(modifier = Modifier.width(lego_design_spacing_s))

            Column(modifier = Modifier.weight(1f)) {
                LegoText(
                    text = "书本名",
                    attribute = lego_design_title_serif_02_600,
                    color = Color.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(lego_design_spacing_xs))

                LegoText(
                    text = "authorName",
                    attribute = lego_design_label_03_400,
                    color = lego_design_color_text_icon_white_2,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(lego_design_spacing_xxxs))

                LegoText(
                    text = "publishing",
                    attribute = lego_design_label_03_400,
                    color = lego_design_color_text_icon_white_2
                )

                Spacer(modifier = Modifier.height(lego_design_spacing_xs))

                LimitedFlowRow(
                    maxLines = 2,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {

                    for (i in 1..5) {
                        Box(
                            modifier = Modifier
                                .background(
                                    color = Color(0x66000000),
                                    shape = RoundedCornerShape(4.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            LegoText(
                                text = "标提测试",
                                attribute = lego_design_label_03_400,
                                color = lego_design_color_text_icon_white_2,
                                modifier = Modifier
                                    .padding(horizontal = lego_design_spacing_xs)
                            )
                        }
                    }


//                if (newArrivalBookEntity.publishCompany.isNotEmpty()) {
//                    Box(
//                        modifier = Modifier
//                            .background(
//                                color = Color(0x66000000),
//                                shape = RoundedCornerShape(4.dp)
//                            ),
//                        contentAlignment = Alignment.Center
//                    ) {
//                        LegoText(
//                            text = newArrivalBookEntity.publishCompany,
//                            attribute = lego_design_label_03_400,
//                            color = lego_design_color_text_icon_white_2,
//                            modifier = Modifier
//                                .padding(horizontal = lego_design_spacing_xs)
//                        )
//                    }
//                }
//
//                if (newArrivalBookEntity.categoryFlagList.isNotEmpty()) {
//                    newArrivalBookEntity.categoryFlagList.forEach {
//                        Box(
//                            modifier = Modifier
//                                .background(
//                                    color = Color(0xB2FFFFFF),
//                                    shape = RoundedCornerShape(4.dp)
//                                ),
//                            contentAlignment = Alignment.Center
//                        ) {
//                            LegoText(
//                                text = it.categoryName,
//                                attribute = lego_design_label_03_400,
//                                color = lego_design_color_text_icon_black_2,
//                                modifier = Modifier
//                                    .padding(horizontal = lego_design_spacing_xs)
//                            )
//                        }
//                    }
//                }
                }
            }
        }
        Spacer(modifier = Modifier.height(lego_design_spacing_s))


        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(
                    color = Color(0xB2FFFFFF),
                    shape = RoundedCornerShape(4.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            LegoText(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                text = "测试",
                attribute = lego_design_title_05_400,
                color = lego_design_color_text_icon_black_1,
                overflow = TextOverflow.Ellipsis,
                maxLines = 2,
                textAlign = TextAlign.Left,
            )
        }
    }



}


@Composable
fun LimitedFlowRow(
    modifier: Modifier = Modifier,
    maxLines: Int,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable () -> Unit
) {
    SubcomposeLayout(modifier = modifier.wrapContentHeight()) { constraints ->
        val placeableList = subcompose("content", content).map { measurable ->
            measurable.measure(constraints)
        }

        val rowWidths = mutableListOf<Int>()
        val rowHeights = mutableListOf<Int>()
        val rowItems = mutableListOf<MutableList<Placeable>>()

        var currentRowItems = mutableListOf<Placeable>()
        var currentRowWidth = 0
        var currentRowHeight = 0

        placeableList.forEach { placeable ->
            if (currentRowWidth + placeable.width > constraints.maxWidth) {
                rowHeights.add(currentRowHeight)
                rowWidths.add(currentRowWidth)
                rowItems.add(currentRowItems)

                currentRowItems = mutableListOf(placeable)
                currentRowWidth = placeable.width
                currentRowHeight = placeable.height
            } else {
                currentRowItems.add(placeable)
                currentRowWidth += placeable.width
                currentRowHeight = maxOf(currentRowHeight, placeable.height)
            }
        }

        if (currentRowWidth > 0) {
            rowItems.add(currentRowItems)
            rowWidths.add(currentRowWidth)
            rowHeights.add(currentRowHeight)
        }

        val limitedRowHeights = rowHeights.take(maxLines)
        val totalHeight = limitedRowHeights.sum() + (abs(limitedRowHeights.size - 1)) * verticalArrangement.spacing.roundToPx()

        layout(constraints.maxWidth, totalHeight) {
            var yOffset = 0

            for (i in rowItems.indices) {
                if (i >= maxLines) break
                val rowWidth = rowWidths[i]
                val rowHeight = rowHeights[i]
                val items = rowItems[i]
                val xOffset = when (horizontalArrangement) {
                    Arrangement.Start -> 0
                    Arrangement.End -> constraints.maxWidth - rowWidth
                    Arrangement.Center -> (constraints.maxWidth - rowWidth) / 2
                    Arrangement.SpaceBetween -> 0
                    Arrangement.SpaceAround -> (constraints.maxWidth - rowWidth) / (items.size * 2)
                    Arrangement.SpaceEvenly -> (constraints.maxWidth - rowWidth) / (items.size + 1)
                    else -> horizontalArrangement.spacing.roundToPx()
                }

                var currentXOffset = xOffset
                val gap = when (horizontalArrangement) {
                    Arrangement.SpaceBetween -> if (items.size > 1) (constraints.maxWidth - rowWidth) / (items.size - 1) else 0
                    Arrangement.SpaceAround -> (constraints.maxWidth - rowWidth) / items.size
                    Arrangement.SpaceEvenly -> (constraints.maxWidth - rowWidth) / (items.size + 1)
                    else -> horizontalArrangement.spacing.roundToPx()
                }

                items.forEachIndexed { index, placeable ->
                    if (0 == index) {
                        placeable.placeRelative(currentXOffset - 4.dp.roundToPx(), yOffset)
                    } else {
                        placeable.placeRelative(currentXOffset - 2.dp.roundToPx(), yOffset)
                    }

                    currentXOffset += placeable.width + gap
                }
                yOffset += rowHeight + verticalArrangement.spacing.roundToPx() + 1.dp.roundToPx()
            }
        }
    }
}
