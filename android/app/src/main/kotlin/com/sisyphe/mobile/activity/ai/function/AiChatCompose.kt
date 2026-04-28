package com.sisyphe.mobile.activity.ai.function

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationEndReason
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.with
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieComposition
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoText
import com.lego.design.lego_design_body_02_400
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_2
import com.lego.design.lego_design_color_text_icon_white_1
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.sisyphe.framework.utils.VibratorUtils
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.ai.data.AiMessageData
import com.sisyphe.mobile.activity.ai.viewModel.AiIntentViewModel
import com.sisyphe.mobile.activity.ai.viewModel.AiMessageViewModel
import com.sisyphe.toolkit.Router
import dev.jeziellago.compose.markdowntext.MarkdownText


/**
 * ai对话核心类
 */
@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AiChatCompose(
    aiMessageDataItem: AiMessageData,
    isShowBackGround: Boolean = true,
    aiIntentViewModel: AiIntentViewModel = viewModel(),
    aiMessageViewModel: AiMessageViewModel = viewModel(),
) {
    val isShowAlertView by remember {
        aiIntentViewModel.isShowChatCoverCompose
    }

    val context = LocalContext.current

    Box(

        modifier = if (isShowBackGround) {
            Modifier
                .background(
                    color = if (aiMessageDataItem.isGpt) {
                        Color.White
                    } else {
                        Color(0xFF378B54)
                    },
                    shape = RoundedCornerShape(
                        topStart = if (aiMessageDataItem.isGpt) {
                            0.dp
                        } else {
                            8.dp
                        },
                        topEnd = if (aiMessageDataItem.isGpt) {
                            8.dp
                        } else {
                            0.dp
                        },
                        bottomStart = 8.dp,
                        bottomEnd = 8.dp
                    )
                )
                .then(
                    if (aiMessageDataItem.isGpt) {
                        Modifier
                            .border(
                                width = 1.dp,
                                color = lego_design_color_line_gray_2,
                                shape = RoundedCornerShape(
                                    topStart = 0.dp,
                                    topEnd = 8.dp,
                                    bottomStart = 8.dp,
                                    bottomEnd = 8.dp
                                )
                            )
                    } else {
                        Modifier
                    }
                )
        } else {
            Modifier
        }
    ) {
        var boxPosition by remember { mutableStateOf(Offset.Zero) }
        Column(
            modifier = Modifier
                .onGloballyPositioned { layoutCoordinates ->
                    // 获取 Box 在屏幕中的位置
                    boxPosition = layoutCoordinates.positionInWindow()
                }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            isShowAlertView.isShowChatCoverCompose.value = false
                            aiMessageViewModel.fingerOnTheScreen.value = true
                            aiIntentViewModel.isHideKeyBord.value = true
                        },
                        onLongPress = { offset ->
                            // 将局部触摸位置转换为全局位置
                            if (aiMessageViewModel.gptMessageIsDone.value) {
                                val popupPosition = boxPosition + offset
                                isShowAlertView.isShowChatCoverCompose.value = true
                                isShowAlertView.positionX = popupPosition.x
                                isShowAlertView.positionY = popupPosition.y
                                isShowAlertView.isGpt = aiMessageDataItem.isGpt
                                isShowAlertView.position =
                                    mutableStateOf(aiMessageDataItem.itemIndex)
                                isShowAlertView.originText = aiMessageDataItem.message.value
                                VibratorUtils.showSoftVibrator(context)
                            }
                        }
                    )
                }
        ) {
            val gtpMessage = aiMessageDataItem.message

            if (aiMessageDataItem.isGpt) {

                //思考消息
                if (aiMessageDataItem.lastIsThought.value != 2 || aiMessageDataItem.message.value.isBlank()) {
                    Row(
                        modifier = Modifier.padding(
                            top = lego_design_spacing_xs,
                            bottom = lego_design_spacing_xs,
                            start = lego_design_spacing_s,
                            end = lego_design_spacing_s
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LottieProgressControlExample(aiMessageDataItem.lastIsThought.value == 1, aiMessageDataItem)
                        Text(aiMessageDataItem.thoughtData.value, modifier = Modifier.padding(start = lego_design_spacing_xs))
                    }
                } else {

                    //普通回复消息
                    AnimatedContent(
                        targetState = gtpMessage,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(100)) with fadeOut(animationSpec = tween(100))
                        },
                        label = "",
                    ) { message ->
                        MarkdownText(
                            markdown = message.value.replace("---", "").processMarkdownMarkers(),
                            color = Color.Black,
                            fontSize = 14.sp,
                            lineHeight = 24.sp,
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .animateContentSize()
                                .padding(
                                    horizontal = lego_design_spacing_m,
                                    vertical = lego_design_spacing_xs
                                ),
                            onLinkClicked = { url ->
                                handleMarkdownUrl(url, context)
                            }
                        )
                    }
                }
            } else {
                LegoText(
                    text = gtpMessage.value,
                    attribute = lego_design_body_02_400,
                    color = if (aiMessageDataItem.isGpt) {
                        lego_design_color_text_icon_black_2
                    } else {
                        lego_design_color_text_icon_white_1
                    },
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .padding(
                            horizontal = lego_design_spacing_s,
                            vertical = lego_design_spacing_xs
                        )
                )
            }
        }
    }
}


/**
 * 左上角ai回复消息图标
 */
@Composable
fun LottieProgressControlExample(isPlaySecondPart: Boolean, aiMessageDataItem: AiMessageData) {

    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.ai_stage_loading))
    val progress = remember { Animatable(0f) }
    if (aiMessageDataItem.lastIsThought.value != 2) {
        LaunchedEffect(isPlaySecondPart) {
            if (isPlaySecondPart) {
                // 如果当前进度小于 0.66f，直接跳到 0.66f
                if (progress.value < 0.66f) {
                    progress.snapTo(0.66f)
                }
                // 播放从 0.66f 到 1f 的动画
                val endReason = progress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 1100)
                ).endReason
                // 动画播放完成后，确保停在最后一帧
                if (endReason == AnimationEndReason.Finished) {
                    aiMessageDataItem.lastIsThought.value = 2
                    progress.snapTo(1f) // 强制将进度设置为 1f
                }
            } else {
                // 如果 isPlaySecondPart 为 false，重置进度并开始循环动画
                progress.snapTo(0f)
                progress.animateTo(
                    targetValue = 0.6f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 2200),
                        repeatMode = RepeatMode.Restart // 重复模式为重新开始
                    )
                )
            }
        }
    } else {
        LaunchedEffect(Unit) {
            progress.snapTo(1f)
        }
    }

    // 使用 LottieAnimation 显示动画
    LottieAnimation(
        composition = composition,
        progress = progress.value, // 绑定到 Animatable 的进度
        modifier = Modifier.size(24.dp)
    )
}


fun handleMarkdownUrl(url: String, context: Context) {
    Log.d("AiChatCompose", "url :$url")
    if (url.contains("sisyphe://v1/newSearch")) {
        //TODO: 跳转到搜索页面
    } else if (url.contains("sisyphe://v1/framework/customerService")) {
        ARouter.getInstance().build(Router.ActivityScope.sobotChatActivity).navigation()
    } else if (url.contains("sisyphe")) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.e("AiChatCompose", "handleMarkdownUrl  e${e.message}")
        }
    }
}

fun String.processMarkdownMarkers(): String {
    val patterns = listOf(
        "**" to "**",  // 加粗
        "*" to "*",    // 斜体
        "[" to "]",    // 链接文本
        "(" to ")"     // 链接 URL (与方括号配合使用)
    )

    val states = mutableMapOf<String, Boolean>().apply {
        patterns.forEach { put(it.first, false) }
    }

    val result = StringBuilder()
    val buffer = StringBuilder()
    var i = 0

    while (i < this.length) {
        var matched = false

        for ((start, end) in patterns) {
            val startLength = start.length

            if (i <= this.length - startLength && this.regionMatches(i, start, 0, startLength)) {
                if (start == "[") {
                    val closingBracketIndex = this.indexOf(']', i)
                    if (closingBracketIndex != -1 && this.getOrNull(closingBracketIndex + 1) == '(') {
                        val closingParenIndex = this.indexOf(')', closingBracketIndex + 2)
                        if (closingParenIndex != -1) {
                            val displayText = this.substring(i + 1, closingBracketIndex)
                            val linkText =
                                this.substring(closingBracketIndex + 2, closingParenIndex)
                            result.append("[$displayText]($linkText)")
                            i = closingParenIndex + 1
                            matched = true
                            break
                        }
                    }
                } else {
                    states[start] = !(states[start] ?: false)
                    if (states[start] == false) {
                        result.append(start).append(buffer).append(end)
                        buffer.clear()
                    }
                }
                i += startLength
                matched = true
                break
            }
        }

        if (!matched) {
            if (states.values.any { it }) {
                buffer.append(this[i])
            } else {
                result.append(this[i])
            }
            i++
        }
    }

    if (buffer.isNotEmpty()) {
        result.append(buffer)
    }

    return result.toString()
}

