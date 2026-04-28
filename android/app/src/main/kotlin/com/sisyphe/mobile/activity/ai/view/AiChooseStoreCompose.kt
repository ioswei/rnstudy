package com.sisyphe.mobile.activity.ai.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_body_03_400
import com.lego.design.lego_design_color_background_brand_primary_1
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_title_03_500
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.framework.clickTrack
import com.sisyphe.gaea.pojo.mirror.request.AiLBSResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.ai.viewModel.AiIntentViewModel
import com.sisyphe.mobile.activity.ai.viewModel.AiMessageViewModel
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.Locale


/**
 * 选择门店
 */

@Composable
fun AiChooseStoreCompose(
    showSheetCustom: MutableState<Boolean>,
    aiIntentViewModel: AiIntentViewModel = viewModel(),
    aiMessageViewModel: AiMessageViewModel = viewModel()
) {
    val storeList = remember { aiIntentViewModel.storeList }
    val configuration = LocalConfiguration.current
    val columnHeight = configuration.screenHeightDp * 0.8
    var selectedStoreIndex by remember { aiIntentViewModel.selectedStoreIndex }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(columnHeight.dp)
            .background(
                color = Color(0xffF7F7F7),
                shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
            )
            .padding(start = lego_design_spacing_m, end = lego_design_spacing_m)
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp), contentAlignment = Alignment.CenterEnd
        ) {

            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                LegoText(
                    text = "选择书店",
                    attribute = lego_design_title_03_500,
                    color = lego_design_color_text_icon_black_1
                )
            }

            Icon(
                imageVector = Lego.Default.CloseRegular(),
                contentDescription = "关闭",
                modifier = Modifier
                    .size(24.dp)
                    .clickable {
                        showSheetCustom.value = false
                    },
                tint = lego_design_color_text_icon_black_1
            )
        }

        LazyColumn(
            modifier = Modifier
                .background(color = Color(0xffF7F7F7), shape = RoundedCornerShape(8.dp))

        ) {

            //智能推荐
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(86.dp)
                        .background(
                            color = Color.White,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickableNoInteraction {
                            aiMessageViewModel.stationCode = if (storeList.size > 1) {
                                storeList[1].stationCode
                            } else if (storeList.size > 0) {
                                storeList[0].stationCode
                            } else {
                                ""
                            }

                            aiMessageViewModel.stationName = if (storeList.size > 1) {
                                storeList[1].showName
                            } else if (storeList.size > 0) {
                                storeList[0].showName
                            } else {
                                ""
                            }

                            aiIntentViewModel.updateSelectedStoreIndex(-1)
                            showSheetCustom.value = false
                        }
                        .padding(start = lego_design_spacing_s, end = lego_design_spacing_s),
                    verticalArrangement = Arrangement.Center
                ) {

                    val gradientColors = listOf(
                        Color(0xff0BAC44), // 红色
                        Color(0xffE84241), // 紫色
                    )

                    Row {
                        Image(
                            painter = painterResource(R.drawable.ic_ai_actionbar_logo),
                            "",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))

                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickableNoInteraction {
                            selectedStoreIndex = -1
                        }) {

                            GradientText(
                                text = "智能推荐",
                                gradientColors = gradientColors,
                                style = TextStyle(fontSize = 12.sp)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Box(
                                modifier = Modifier
                                    .background(
                                        lego_design_color_background_brand_primary_1,
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                    .padding(start = lego_design_spacing_xxs, end = lego_design_spacing_xxs)
                            ) {

                                LegoText(
                                    if (storeList.size > 1) {
                                        storeList[1].showName
                                    } else if (storeList.size > 0) {
                                        storeList[0].showName
                                    } else {
                                        ""
                                    },
                                    attribute = lego_design_label_03_400,
                                    color = lego_design_color_text_icon_brand_primary
                                )
                            }
                        }
                    }

                    Row(modifier = Modifier.padding(top = 6.dp)) {

                        LegoText(
                            "小西会识别附近门店，有店时优先推荐店内好书，若无门店则推荐线上商城，让你随时畅享阅读",
                            attribute = lego_design_body_03_400,
                            color = lego_design_color_text_icon_black_4,
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(modifier = Modifier.width(lego_design_spacing_m))


                        if (selectedStoreIndex == -1) {
                            Image(
                                painter = painterResource(R.drawable.ic_ai_choose_store_tag),
                                "选择当前门店",
                                modifier = Modifier
                                    .width(20.dp)
                                    .height(20.dp)
                            )
                        }
                    }
                }
            }


            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(lego_design_spacing_s)
                        .background(Color(0xffF7F7F7))
                )
            }

            item {
                Column(
                    modifier = Modifier
                        .background(Color.White, shape = RoundedCornerShape(8.dp))
                        .padding(start = lego_design_spacing_s, end = lego_design_spacing_s)
                ) {
                    storeList.forEachIndexed { index, aiLBSEntity ->
                        AiChooseStoreComposeItem(
                            aiLBSEntity = aiLBSEntity,
                            index = index,
                            modifier = Modifier
                                .clickable {
                                    aiMessageViewModel.stationCode = aiLBSEntity.stationCode
                                    aiMessageViewModel.stationName = aiLBSEntity.showName
                                    aiIntentViewModel.updateSelectedStoreIndex(index)
                                    showSheetCustom.value = false
                                    clickTrack {
                                        buildJsonObject {
                                            put("Page", "AI助手")
                                            put("Component", "AI助手_顶部切换门店")
                                        }
                                    }
                                }
                        )
                    }
                }
            }
        }
    }
}

/**
 * item
 */
@Composable
fun AiChooseStoreComposeItem(
    modifier: Modifier = Modifier,
    index: Int,
    aiLBSEntity: AiLBSResponse.AiLBSEntity,
    aiIntentViewModel: AiIntentViewModel = viewModel()
) {

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp),
        contentAlignment = Alignment.BottomCenter
    ) {

        Row(
            modifier = modifier
                .fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xs)
        ) {
            val selectedStoreIndex by remember { aiIntentViewModel.selectedStoreIndex }

            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                ) {
                    LegoText(
                        text = aiLBSEntity.showName,
                        attribute = lego_design_label_02_400,
                        color = lego_design_color_text_icon_black_1,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(weight = 1f, fill = false)
                    )
                }

                Row {
                    val distance = remember { aiLBSEntity.distance }
                    if (0.0 < distance) {
                        val distanceStr = remember {
                            if (1.0 > distance) {
                                String.format(Locale.CHINA, "%dm", (distance * 1000).toInt())
                            } else {
                                String.format(Locale.CHINA, "%.2fkm", distance)
                            }
                        }
                        LegoText(
                            text = "距您\u0020$distanceStr\u0020·\u0020",
                            attribute = lego_design_label_03_400,
                            color = lego_design_color_text_icon_black_4
                        )
                    }

                    if (aiLBSEntity.addressDetail.isNotBlank()) {
                        LegoText(
                            text = aiLBSEntity.addressDetail,
                            attribute = lego_design_label_03_400,
                            color = lego_design_color_text_icon_black_4,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (index == selectedStoreIndex) {
                Image(painter = painterResource(R.drawable.ic_ai_choose_store_tag), "选择当前门店")
            }
        }


        if (index == 0) {
            //线上商城
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color(0xfff0f0f0))
            )
        }
    }
}


@Composable
fun GradientText(
    text: String,
    gradientColors: List<Color>,
    style: TextStyle = TextStyle.Default
) {
    val brush = Brush.horizontalGradient(colors = gradientColors)

    val textMeasurer = rememberTextMeasurer()

    val textLayoutResult = textMeasurer.measure(text, style)

    Box(
        modifier = Modifier
            .wrapContentSize()
            .drawWithContent {
                drawIntoCanvas {
                    withTransform({
                        translate(top = 0f, left = 0f)
                    }) {
                        drawText(
                            textLayoutResult = textLayoutResult,
                            brush = brush,
                            topLeft = Offset.Zero
                        )
                    }
                }
            }
    ) {
        Text(
            text = text,
            style = style,
            modifier = Modifier
        )
    }
}


@Preview
@Composable
fun AiChooseStoreComposePreview() {
    val isShow = remember { mutableStateOf(true) }
    AiChooseStoreCompose(isShow)
}
