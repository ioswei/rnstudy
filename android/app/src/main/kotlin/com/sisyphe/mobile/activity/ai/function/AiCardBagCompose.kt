package com.sisyphe.mobile.activity.ai.function

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoText
import com.lego.design.lego_design_body_02_400
import com.lego.design.lego_design_color_background_gray_2
import com.lego.design.lego_design_color_line_brand_primary
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_2
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_title_03_500
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.ai.data.AiMessageData
import com.sisyphe.mobile.activity.ai.viewModel.AiMessageViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router


/**
 * 我的卡包
 */
@Composable
fun AiCardBagCompose(
    aiMessageDataItem: AiMessageData,
    aiMessageViewModel: AiMessageViewModel = viewModel()
) {

    var size by remember { mutableStateOf(IntSize(0, 0)) }
    aiMessageViewModel.userBasicInfoTag.observeAsState()

    val userBasicInfo = remember { aiMessageDataItem.userBasicEntity }

    if (userBasicInfo.value != null) {

        userBasicInfo.value?.balance?.let {
            if (it > 0.0) {
                Box(modifier = Modifier.clickableNoInteraction {
                    ARouter
                        .getInstance()
                        .build(Router.ActivityScope.cardPackages)
                        .withFlags(1)
                        .navigation()
                }) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(painter = painterResource(R.drawable.ic_ai_integral_bg), "页面背景")
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                brush = Brush.linearGradient(
                                    colors = arrayListOf(
                                        Color.White,
                                        Color(0xFFEDFDF2),
                                    ),
                                    start = Offset(0f, size.height.toFloat()),
                                    end = Offset(size.width.toFloat(), 0f)
                                )
                            )
                            .onGloballyPositioned {
                                size = it.size
                            }
                            .border(
                                width = 1.dp,
                                color = lego_design_color_background_gray_2,
                            )
                            .padding(
                                top = lego_design_spacing_s,
                                bottom = lego_design_spacing_m,
                                start = lego_design_spacing_m,
                                end = lego_design_spacing_m
                            )

                    ) {

                        LegoText(
                            "我的卡包余额",
                            attribute = lego_design_title_03_500,
                            color = lego_design_color_text_icon_black_1
                        )

                        Spacer(modifier = Modifier.height(35.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            LegoText(
                                "总余额",
                                attribute = lego_design_label_03_400,
                                color = lego_design_color_text_icon_brand_primary,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )

                            if (userBasicInfo.value != null) {
                                val balance = userBasicInfo.value?.balance.toString()
                                Text(
                                    balance,
                                    fontSize = 32.sp,
                                    color = lego_design_color_line_brand_primary,
                                    modifier = Modifier.padding(start = lego_design_spacing_xs)
                                )
                            }

                            LegoText(
                                "元",
                                attribute = lego_design_label_03_400,
                                color = lego_design_color_text_icon_brand_primary,
                                modifier = Modifier.padding(
                                    bottom = 2.dp,
                                    start = lego_design_spacing_xs
                                )
                            )
                        }


                        Spacer(modifier = Modifier.height(35.dp))

                        Row {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(32.dp)
                                    .border(
                                        1.dp, color = lego_design_color_background_gray_2,
                                        shape = RoundedCornerShape(5.dp)
                                    )
                                    .clickable {
                                        ARouter
                                            .getInstance()
                                            .build(Router.ActivityScope.cardPackages)
                                            .withFlags(1)
                                            .navigation()

                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                LegoText("查看卡包", attribute = lego_design_label_02_400)
                            }

                            Spacer(modifier = Modifier.width(lego_design_spacing_s))

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(32.dp)
                                    .border(
                                        1.dp, color = lego_design_color_background_gray_2,
                                        shape = RoundedCornerShape(5.dp)
                                    )
                                    .clickable {
                                        ARouter
                                            .getInstance()
                                            .build(Router.ActivityScope.cardPackages)
                                            .withBoolean(
                                                CommonConstant.BundleKey.IS_CLICK_NEW_CARD_BUTTON,
                                                true
                                            )
                                            .withFlags(1)
                                            .navigation()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                LegoText("绑定新卡", attribute = lego_design_label_02_400)
                            }
                        }
                    }
                }
            } else {

                Box(
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .background(
                            color = Color.White,
                            shape = RoundedCornerShape(
                                topStart = 0.dp,
                                topEnd = 8.dp,
                                bottomStart = 8.dp,
                                bottomEnd = 8.dp
                            )
                        )
                        .border(
                            width = 1.dp,
                            shape = RoundedCornerShape(
                                topEnd = 8.dp,
                                bottomStart = 8.dp,
                                bottomEnd = 8.dp
                            ),
                            color = lego_design_color_line_gray_2
                        )
                        .padding(
                            horizontal = lego_design_spacing_m,
                            vertical = lego_design_spacing_xs
                        )
                ) {
                    LegoText(
                        text = "你暂时还没有余额哦",
                        attribute = lego_design_body_02_400,
                        color = lego_design_color_text_icon_black_2
                    )
                }

            }

        }


    }





    if (aiMessageDataItem.userBasicEntity.value == null) {
        aiMessageViewModel.getUserBasicInfoForCompose(aiMessageDataItem.itemIndex.toString())
    }

}

