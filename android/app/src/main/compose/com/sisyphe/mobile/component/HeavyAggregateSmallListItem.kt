package com.sisyphe.mobile.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lego.basic.LegoImage
import com.lego.basic.LegoText
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_white_3
import com.lego.design.lego_design_label_04_400
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxxs
import com.lego.design.lego_design_title_serif_03_600
import com.lego.design.lego_design_title_serif_05_400
import com.sisyphe.gaea.pojo.response.HeavyDetailPageResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.viewModel.formatDate
import com.sisyphe.mobile.viewModel.intoDetail

/**
 * 小图item
 */
@Composable
fun HeavyAggregateSmallListItem(heavyDetailPageEntity: HeavyDetailPageResponse.HeavyDetailPageEntity) {

    Box(
        modifier = Modifier.clickable {
            intoDetail(heavyDetailPageEntity)
        },
    ) {

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top
        ) {
            LegoImage(
                error = painterResource(id = R.mipmap.lib_framework_ic_book_right_angle_default),
                placeholder = painterResource(id = R.mipmap.lib_framework_ic_book_right_angle_default),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.918f)
                    .clip(shape = RoundedCornerShape(8.dp)),
                contentScale = ContentScale.FillBounds,
                model = heavyDetailPageEntity.imageUrl,
            )
        }

        //播放按钮
        if (heavyDetailPageEntity.videoUrl.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .padding(top = 74.dp)
                    .fillMaxWidth()
            ) {
                LegoImage(
                    model = R.drawable.layout_heavy_complete_view_ic_play,
                    modifier = Modifier
                        .size(40.dp)
                        .align(Alignment.Center)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .height(80.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent, // 起始颜色
                                    hexToColor(heavyDetailPageEntity.backgroundColor)// 结束颜色
                                )
                            )
                        )
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .height(50.dp)
                        .background(
                            hexToColor(heavyDetailPageEntity.backgroundColor),
                            shape = RoundedCornerShape(
                                topStart = 0.dp,
                                topEnd = 0.dp,
                                bottomStart = 8.dp,
                                bottomEnd = 8.dp
                            )
                        )
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 8.dp, end = 8.dp)
            ) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 3.dp)
                        .height(30.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    LegoText(
                        text = heavyDetailPageEntity.title,
                        maxLines = 1,
                        attribute = lego_design_title_serif_03_600,
                        overflow = TextOverflow.Ellipsis,
                        color = if (heavyDetailPageEntity.textColor == 1) {
                            Color.White
                        } else {
                            Color.Black
                        },
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .padding(bottom = lego_design_spacing_xs),
                    verticalArrangement = Arrangement.Center

                ) {
                    //标签
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(18.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (heavyDetailPageEntity.saleTagList.isNotEmpty()) {
                            HeavyDetailSingleRow {
                                heavyDetailPageEntity.saleTagList.forEach {
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                color = if (1 == heavyDetailPageEntity.textColor) Color(
                                                    0x1AFFFFFF
                                                ) else Color(0x1A000000),
                                                shape = RoundedCornerShape(4.dp)
                                            )
                                    ) {
                                        LegoText(
                                            text = it,
                                            attribute = lego_design_label_04_400,
                                            color = if (1 == heavyDetailPageEntity.textColor) lego_design_color_text_icon_white_3 else lego_design_color_text_icon_black_3,
                                            modifier = Modifier
                                                .padding(
                                                    horizontal = lego_design_spacing_xxxs,
                                                    vertical = lego_design_spacing_xxxs
                                                )
                                                .align(Alignment.CenterStart)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row {
                        val releaseDate = heavyDetailPageEntity.releaseDate
                        val data = if (releaseDate.endsWith("99")) {
                            //没有发售日期
                            formatDate(releaseDate.replace("99", "01"), true)
                        } else {
                            formatDate(releaseDate, false)
                        }
                        LegoText(
                            modifier = Modifier
                                .width(0.dp)
                                .weight(1f),
                            text = data,
                            maxLines = 1,
                            attribute = lego_design_title_serif_05_400,
                            overflow = TextOverflow.Ellipsis,
                            color = if (heavyDetailPageEntity.textColor == 1) {
                                Color.White
                            } else {
                                Color.Black
                            },
                        )

                        LegoText(
                            text = heavyDetailPageEntity.wantedNum.toString() + "人想要",
                            maxLines = 1,
                            attribute = lego_design_title_serif_05_400,
                            overflow = TextOverflow.Ellipsis,
                            color = if (heavyDetailPageEntity.textColor == 1) {
                                Color.White
                            } else {
                                Color.Black
                            },
                        )
                    }
                }
            }
        }
    }
}