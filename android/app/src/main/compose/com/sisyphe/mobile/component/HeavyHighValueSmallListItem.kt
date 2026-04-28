package com.sisyphe.mobile.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoImage
import com.lego.basic.LegoText
import com.lego.design.lego_design_body_03_400
import com.lego.design.lego_design_label_05_400
import com.lego.design.lego_design_title_serif_03_600
import com.sisyphe.gaea.pojo.response.HeavyHighValueResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.viewModel.HeavyHighValueModel


/**
 * 小图item
 */
@Composable
fun HeavyHighValueSmallListItem(
    heavyDetailPageEntity: HeavyHighValueResponse.HeavyHighValueEntity,
    index: Int,
    heavyDetailViewModel: HeavyHighValueModel = viewModel()
) {

    Box(
        modifier = Modifier
            .clickable {
                heavyDetailViewModel.intoHighValueDetail(
                    heavyDetailPageEntity,
                    index
                )
            }
            .border(0.5.dp, color = Color(0xfff0f0f0), RoundedCornerShape(8.dp)),
    ) {

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top
        ) {
            LegoImage(
                error = painterResource(id = R.mipmap.lib_framework_pld_category),
                placeholder = painterResource(id = R.mipmap.lib_framework_pld_category),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.918f)
                    .clip(shape = RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop,
                model = heavyDetailPageEntity.imgUrl,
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

            //背景绘制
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
                                    hexToColor(heavyDetailPageEntity.cardBackgroundColor)// 结束颜色
                                )
                            )
                        )
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .height(50.dp)
                        .background(
                            hexToColor(heavyDetailPageEntity.cardBackgroundColor),
                            shape = RoundedCornerShape(
                                topStart = 0.dp,
                                topEnd = 0.dp,
                                bottomStart = 8.dp,
                                bottomEnd = 8.dp
                            )
                        )
                )
            }


            //内容绘制
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 8.dp, end = 8.dp, bottom = 8.dp)
            ) {


                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(),
                    verticalArrangement = Arrangement.Center

                ) {

                    LegoText(
                        text = heavyDetailPageEntity.spuName,
                        maxLines = 1,
                        attribute = lego_design_title_serif_03_600,
                        overflow = TextOverflow.Ellipsis,
                        color = if (heavyDetailPageEntity.cardTextColor == 1) {
                            Color.White
                        } else {
                            Color.Black
                        },
                    )

                    if (heavyDetailPageEntity.authorName.isNotBlank()) {
                        LegoText(
                            heavyDetailPageEntity.authorName,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            attribute = lego_design_label_05_400,
                            color = if (heavyDetailPageEntity.cardTextColor == 1) {
                                Color(0x99FFFFFF)
                            } else {
                                Color(0x99000000)
                            },
                        )
                    }


                    if (heavyDetailPageEntity.label.isNotBlank()) {
                        LegoText(
                            heavyDetailPageEntity.label,
                            attribute = lego_design_body_03_400,
                            color = if (heavyDetailPageEntity.cardTextColor == 1) {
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