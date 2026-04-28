package com.sisyphe.mobile.activity.ai.view

import android.util.Log
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeightIn
import androidx.compose.foundation.layout.requiredWidthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieAnimatable
import com.airbnb.lottie.compose.rememberLottieComposition
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_4
import com.sisyphe.mobile.activity.ai.data.AiMessageData
import com.sisyphe.mobile.activity.ai.data.ResponseState

/**
 * 加载框
 */
@Composable
fun AiMessageItemLoading(aiMessageDataItem: AiMessageData, content: @Composable () -> Unit) {
    val composition by rememberLottieComposition(LottieCompositionSpec.Asset("ai_loading.json"))
    val animation = rememberLottieAnimatable()

    LaunchedEffect(composition) {
        composition?.let {
            animation.animate(
                composition = it,
                iterations = LottieConstants.IterateForever // 无限循环
            )
        }
    }

    Log.d("targetState","aiMessageDataItem.state.value= "+aiMessageDataItem.state.value)
    Crossfade(targetState = aiMessageDataItem.state.value, label = "") { state ->
        when (state) {
            ResponseState.LOADING -> {
                Box(
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier
                        .requiredWidthIn(min = 196.dp)
                        .requiredHeightIn(min = 40.dp)
                        .background(
                            color = Color.White,
                            shape = RoundedCornerShape(
                                topStart = if (aiMessageDataItem.isGpt) 0.dp else 8.dp,
                                bottomEnd = if (aiMessageDataItem.isGpt) 8.dp else 0.dp,
                                topEnd = 8.dp,
                                bottomStart = 8.dp
                            )
                        )
                        .border(
                            width = 1.dp,
                            shape = RoundedCornerShape(
                                topStart = 0.dp,
                                bottomEnd = 8.dp,
                                topEnd = 8.dp,
                                bottomStart = 8.dp
                            ),
                            color = lego_design_color_line_gray_2
                        )
                ) {
                    Row {
                        LottieAnimation(
                            composition = composition,
                            progress = animation.progress,
                            modifier = Modifier
                                .padding(start = 12.dp)
                                .align(Alignment.CenterVertically)
                                .width(24.dp)
                                .height(24.dp)
                        )
                        Text(
                            text = "正在加载中，请稍等…",
                            style = TextStyle(
                                fontSize = 14.sp,
                                lineHeight = 24.sp,
                                fontWeight = FontWeight(400),
                                color = lego_design_color_text_icon_black_4,
                            ),
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }

            ResponseState.RESPONDING -> {
                if(aiMessageDataItem.message.value.isNotBlank()||aiMessageDataItem.thoughtData.value.isNotBlank()){
                    content.invoke()
                }else{
                    Box(
                        contentAlignment = Alignment.CenterStart,
                        modifier = Modifier
                            .requiredWidthIn(min = 196.dp)
                            .requiredHeightIn(min = 40.dp)
                            .background(
                                color = Color.White,
                                shape = RoundedCornerShape(
                                    topStart = if (aiMessageDataItem.isGpt) 0.dp else 8.dp,
                                    bottomEnd = if (aiMessageDataItem.isGpt) 8.dp else 0.dp,
                                    topEnd = 8.dp,
                                    bottomStart = 8.dp
                                )
                            )
                            .border(
                                width = 1.dp,
                                shape = RoundedCornerShape(
                                    topStart = 0.dp,
                                    bottomEnd = 8.dp,
                                    topEnd = 8.dp,
                                    bottomStart = 8.dp
                                ),
                                color = lego_design_color_line_gray_2
                            )
                    ) {
                        Row {
                            LottieAnimation(
                                composition = composition,
                                progress = animation.progress,
                                modifier = Modifier
                                    .padding(start = 12.dp)
                                    .align(Alignment.CenterVertically)
                                    .width(24.dp)
                                    .height(24.dp)
                            )
                            Text(
                                text = "正在加载中，请稍等…",
                                style = TextStyle(
                                    fontSize = 14.sp,
                                    lineHeight = 24.sp,
                                    fontWeight = FontWeight(400),
                                    color = lego_design_color_text_icon_black_4,
                                ),
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
//                if (aiMessageDataItem.message.value.isBlank()) {
//                    Box(
//                        contentAlignment = Alignment.CenterStart,
//                        modifier = Modifier
//                            .requiredWidthIn(min = 196.dp)
//                            .requiredHeightIn(min = 40.dp)
//                            .background(
//                                color = Color.White,
//                                shape = RoundedCornerShape(
//                                    topStart = if (aiMessageDataItem.isGpt) 0.dp else 8.dp,
//                                    bottomEnd = if (aiMessageDataItem.isGpt) 8.dp else 0.dp,
//                                    topEnd = 8.dp,
//                                    bottomStart = 8.dp
//                                )
//                            )
//                            .border(
//                                width = 1.dp,
//                                shape = RoundedCornerShape(
//                                    topStart = 0.dp,
//                                    bottomEnd = 8.dp,
//                                    topEnd = 8.dp,
//                                    bottomStart = 8.dp
//                                ),
//                                color = lego_design_color_line_gray_2
//                            )
//                    ) {
//                        Row {
//                            LottieAnimation(
//                                composition = composition,
//                                progress = animation.progress,
//                                modifier = Modifier
//                                    .padding(start = 12.dp)
//                                    .align(Alignment.CenterVertically)
//                                    .width(24.dp)
//                                    .height(24.dp)
//                            )
//                            Text(
//                                text = "正在加载中，请稍等…",
//                                style = TextStyle(
//                                    fontSize = 14.sp,
//                                    lineHeight = 24.sp,
//                                    fontWeight = FontWeight(400),
//                                    color = lego_design_color_text_icon_black_4,
//                                ),
//                                modifier = Modifier.padding(8.dp)
//                            )
//                        }
//                    }
//                } else {
//                    content.invoke()
//                }
            }

            ResponseState.FAILED -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(8.dp)
                ) {
                    Text(
                        text = "加载失败",
                        color = Color.Red,
                        fontSize = 16.sp,
                    )
                }
            }

            ResponseState.IDLE -> {
                content.invoke()
            }
        }
    }
}