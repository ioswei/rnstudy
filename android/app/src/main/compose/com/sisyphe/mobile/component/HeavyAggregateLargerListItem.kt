package com.sisyphe.mobile.component

import android.content.Context
import android.util.Log
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.lego.basic.LegoText
import com.lego.basic.shiftShadow
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_white_3
import com.lego.design.lego_design_label_02_500
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_shadow_s_onwhite
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_xxxs
import com.lego.design.lego_design_title_serif_01_600
import com.poseidon.Poseidon
import com.sisyphe.gaea.pojo.request.HeavyProductToggleWantedRequest
import com.sisyphe.gaea.pojo.response.HeavyDetailPageResponse
import com.sisyphe.market.view.HeavyDetailCountDownView
import com.sisyphe.market.view.HeavyDetailWantButtonView
import com.sisyphe.market.view.HeavyWantButtonEntity
import com.sisyphe.mobile.view.HeavyAggregateVideoNewComponent
import com.sisyphe.mobile.viewModel.HeavyAggregateModel
import com.sisyphe.mobile.viewModel.formatDate
import com.sisyphe.mobile.viewModel.intoDetail
import com.sisyphe.toolkit.CommonConstant

/**
 * 大图item
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HeavyAggregateLargerListItem(
    heavyDetailViewModel: HeavyAggregateModel,
    index: Int,
    itemWidth: Dp,
    context: Context,
    state: PagerState,
    isMute: Boolean,
    isAutoPlay: Boolean,

    detailPageEntityList: SnapshotStateList<HeavyDetailPageResponse.HeavyDetailPageEntity>
) {
    val heavyDetailPageEntity = detailPageEntityList[index]
    //视频高度
    val videoHeight = itemWidth * 1.1f
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 16.dp)
            .clickable {
                intoDetail(heavyDetailPageEntity)
            }
    ) {

        //封面、视频
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(videoHeight)
        ) {
            //背景，视频或者图片
            HeavyAggregateVideoNewComponent(
                state = state,
                heavyProductEntity = heavyDetailPageEntity,
                index = index,
                isMute = isMute,
                isAutoPlay = isAutoPlay,
                heavyAggregateModel = heavyDetailViewModel
            )

            //渐变色
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .height(72.dp)
                    .background(
                        shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                hexToColor(heavyDetailPageEntity.backgroundColor),
                            )
                        )
                    )
            )


            val systemTimestamp = System.currentTimeMillis() + Poseidon.getLong(
                CommonConstant.SpKey.SYSTEM_TIME_DURING_LOCAL_TIME,
                0L
            )

            //需要展示顶部栏
            Row(
                modifier = Modifier
                    .height(52.dp)
                    .fillMaxWidth()
                    .shiftShadow(attribute = lego_design_shadow_s_onwhite)
                    .background(
                        shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                hexToColor(heavyDetailPageEntity.backgroundColor),//  起始颜色,
                                Color.Transparent, // 结束颜色
                            )
                        )
                    )
                    .padding(start = lego_design_spacing_m, end = lego_design_spacing_m),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val releaseDate = heavyDetailPageEntity.releaseDate
                var data = if (releaseDate.endsWith("99")) {
                    //没有发售日期
                    formatDate(releaseDate.replace("99", "01"), true)
                } else {
                    formatDate(releaseDate, false)
                }

                //有倒计时的情况也不显示发售日期
                val releaseTimeStamp = heavyDetailPageEntity.releaseTimeStamp
                val isShowCountDown = releaseTimeStamp > systemTimestamp && releaseTimeStamp != 0L
                if (isShowCountDown && heavyDetailPageEntity.enableCountdown) {
                    data = ""
                }

                LegoText(
                    text = data,
                    attribute = lego_design_label_02_500,
                    color = if (heavyDetailPageEntity.textColor == 1) {
                        Color.White
                    } else {
                        Color.Black
                    }, modifier = Modifier
                        .width(0.dp)
                        .weight(1f)
                        .height(18.dp)
                )

                val heavyDetailCountDownView = HeavyDetailCountDownView(context)
                if (isShowCountDown && heavyDetailPageEntity.enableCountdown) {
                    //距发售倒计时
                    AndroidView(modifier = Modifier.fillMaxWidth(), factory = {
                        heavyDetailCountDownView
                    }, update = {
                        it.insert(heavyDetailPageEntity)
                    })
                }

                DisposableEffect(Unit) {
                    onDispose {
                        heavyDetailCountDownView.destroy()
                    }
                }
            }
        }

        //底部文案
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    shape = RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp),
                    color = hexToColor(heavyDetailPageEntity.backgroundColor)
                )
                .padding(bottom = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(
                        start = lego_design_spacing_m,
                        end = lego_design_spacing_m
                    )
            ) {
                Column(
                    modifier = Modifier
                        .width(0.dp)
                        .weight(1f)
                ) {

                    //标题
                    LegoText(
                        text = heavyDetailPageEntity.title,
                        color = if (heavyDetailPageEntity.textColor == 1) {
                            Color.White
                        } else {
                            Color.Black
                        },
                        attribute = lego_design_title_serif_01_600
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    //副标题
                    LegoText(
                        text = heavyDetailPageEntity.subTitle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = if (heavyDetailPageEntity.textColor == 1) {
                            Color.White
                        } else {
                            Color.Black
                        },
                        attribute = lego_design_label_03_400
                    )


                    Spacer(modifier = Modifier.height(4.dp))

                    //标签
                    Box(
                        modifier = Modifier
                            .height(20.dp)
                    ) {
                        if (heavyDetailPageEntity.saleTagList.isNotEmpty()) {
                            HeavyDetailSingleRow(modifier = Modifier.align(Alignment.CenterStart)) {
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
                                            attribute = lego_design_label_03_400,
                                            color = if (1 == heavyDetailPageEntity.textColor) lego_design_color_text_icon_white_3 else lego_design_color_text_icon_black_3,
                                            modifier = Modifier.padding(
                                                horizontal = lego_design_spacing_xxxs,
                                                vertical = lego_design_spacing_xxxs
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                //点赞功能
                AndroidView(
                    factory = {
                        HeavyDetailWantButtonView(context)
                    },
                    modifier = Modifier.padding(top = 20.dp),
                    update = {
                        it.updateHeavyWantButtonEntity(
                            HeavyWantButtonEntity(
                                heavyDetailPageEntity.releaseCalendarId,
                                heavyDetailPageEntity.wantedNum,
                                heavyDetailPageEntity.currentUserWanted,
                                heavyDetailPageEntity.textColor
                            )
                        )
                        it.setOnWantButtonClick { heavyWantButtonEntity ->
                            //本地数据替换
                            heavyDetailPageEntity.wantedNum = heavyWantButtonEntity.wantNumber
                            heavyDetailPageEntity.currentUserWanted = heavyWantButtonEntity.isWant
                            //上传点赞数据
                            heavyDetailViewModel.doToggleHeavyProductWanted(
                                HeavyProductToggleWantedRequest(
                                    heavyDetailPageEntity.releaseCalendarId,
                                    heavyWantButtonEntity.isWant
                                )
                            )
                        }
                    },
                )
            }
        }
    }
}