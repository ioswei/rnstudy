package com.sisyphe.mobile.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lego.basic.LegoText
import com.lego.design.lego_design_label_03_300
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_title_serif_01_600
import com.sisyphe.gaea.pojo.response.HeavyHighValueResponse
import com.sisyphe.mobile.view.HeavyHighValueVideoNewComponent
import com.sisyphe.mobile.viewModel.HeavyHighValueModel

/**
 * 大图item
 */
@Composable
fun HeavyHighValueLargerListItem(
    heavyHighValueModel: HeavyHighValueModel,
    index: Int,
    itemWidth: Dp,
    state: PagerState,
    isMute: Boolean,
    isAutoPlay: Boolean,
    detailPageEntityList: SnapshotStateList<HeavyHighValueResponse.HeavyHighValueEntity>
) {
    val heavyDetailPageEntity = detailPageEntityList[index]
    //视频高度
    val bottomHeight = itemWidth / 4f
    val composeHeight = itemWidth + bottomHeight
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(composeHeight)
            .padding(bottom = 16.dp)
            .clickable {
                heavyHighValueModel.intoHighValueDetail(heavyDetailPageEntity, index)
            }
    ) {

        //封面、视频
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(itemWidth)
        ) {
            //背景，视频或者图片
            HeavyHighValueVideoNewComponent(
                state = state,
                heavyProductEntity = heavyDetailPageEntity,
                index = index,
                isMute = isMute,
                isAutoPlay = isAutoPlay,
                heavyAggregateModel = heavyHighValueModel
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomStart)
        ) {
            //渐变色
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(65.dp)
                    .background(
                        shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                hexToColor(heavyDetailPageEntity.cardBackgroundColor),
                            )
                        )
                    )
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(bottomHeight)
                    .background(
                        shape = RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp),
                        color = hexToColor(heavyDetailPageEntity.cardBackgroundColor)
                    )
            )
        }


        //底部文案
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .align(Alignment.BottomStart)
                .padding(bottom = 12.dp, start = 16.dp, end = 16.dp),
            contentAlignment = Alignment.Center
        ) {

            Column(modifier = Modifier.fillMaxWidth()) {

                //标题
                LegoText(
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    text = heavyDetailPageEntity.spuName,
                    color = if (heavyDetailPageEntity.cardTextColor == 1) {
                        Color.White
                    } else {
                        Color.Black
                    },
                    attribute = lego_design_title_serif_01_600,
                    modifier = Modifier
                        .padding(end = 16.dp)
                )


                Spacer(modifier = Modifier.height(4.dp))

                if (heavyDetailPageEntity.authorName.isNotBlank() || heavyDetailPageEntity.pressName.isNotBlank()) {

                    val author =
                        if (heavyDetailPageEntity.authorName.isNotBlank() && heavyDetailPageEntity.pressName.isNotBlank()) {
                            heavyDetailPageEntity.authorName + " | " + heavyDetailPageEntity.pressName
                        } else {
                            heavyDetailPageEntity.authorName + heavyDetailPageEntity.pressName
                        }

                    //副标题
                    LegoText(
                        text = author,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = if (heavyDetailPageEntity.cardTextColor == 1) {
                            Color(0x99FFFFFF)
                        } else {
                            Color(0x99000000)
                        },
                        attribute = lego_design_label_03_300
                    )
                }

                if (heavyDetailPageEntity.recommendText.isNotBlank()) {
                    LegoText(
                        text = heavyDetailPageEntity.recommendText,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        color = if (heavyDetailPageEntity.cardTextColor == 1) {
                            Color.White
                        } else {
                            Color.Black
                        },
                        attribute = lego_design_label_03_400,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
            }
        }
    }
}