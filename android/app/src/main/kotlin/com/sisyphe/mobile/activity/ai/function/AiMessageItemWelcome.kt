package com.sisyphe.mobile.activity.ai.function

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.design.lego_design_body_02_400
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.sisyphe.framework.clickTrack
import com.sisyphe.gaea.pojo.response.AiDynamicQuestionResponse
import com.sisyphe.mobile.activity.ai.viewModel.AiIntentViewModel
import com.sisyphe.mobile.activity.ai.viewModel.AiMessageViewModel
import kotlinx.coroutines.delay
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * 欢迎页面
 */
@Composable
fun AiMessageItemWelcome(
    aiIntentViewModel: AiIntentViewModel = viewModel()
) {

    val defaultQuestionList = remember {
        aiIntentViewModel.defaultQuestionItemList
    }

    if (defaultQuestionList.size > 0) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = lego_design_spacing_m),
            horizontalAlignment = Alignment.Start
        ) {

            val listSize = defaultQuestionList.size
            defaultQuestionList.forEachIndexed { index, item ->
                key(item.problem) {
                    AnimatedAiMessageItemWelcomeItem(
                        item = item,
                        delayMillis = 150 * (listSize - index),  // Adjust the delay as needed
                        index = index
                    )
                }

            }
        }

        var isPolling by remember { mutableStateOf(true) }

        LaunchedEffect(isPolling) {
            while (isPolling) {
                delay(5000)
                aiIntentViewModel.updateDefaultQuestionItemList()
            }
        }

        DisposableEffect(Unit) {
            onDispose {
                isPolling = false
            }
        }
    }

}


/**
 * 欢迎页添加动画
 */
@Composable
fun AnimatedAiMessageItemWelcomeItem(
    item: AiDynamicQuestionResponse.DefaultQuestionItem,
    delayMillis: Int,
    index: Int
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(key1 = Unit) {
        delay(delayMillis.toLong())
        visible = true
    }

    val initialValue = 0.9f - index * 0.05f
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(durationMillis = 500)) +
                        scaleIn(
                            initialScale = initialValue, // 初始缩放比例（轻微拉伸）
                            animationSpec = spring(
                                dampingRatio = 0.5f, // 阻尼比，控制弹性
                                stiffness = 200f // 刚度，控制动画速度
                            )
                        ),
    ) {
        AiMessageItemWelcomeItem(item = item, index = index)
    }
}


/**
 * 消息item
 */
@Composable
fun AiMessageItemWelcomeItem(
    item: AiDynamicQuestionResponse.DefaultQuestionItem,
    index: Int,
    aiMessageViewModel: AiMessageViewModel = viewModel(),
    aiIntentViewModel: AiIntentViewModel = viewModel()
) {

    Box(modifier = Modifier.padding(bottom = lego_design_spacing_s, end = lego_design_spacing_m)) {
        Row(
            modifier = Modifier
                .heightIn(min = 40.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    aiMessageViewModel.sendUserMessage(item.problem)
                    if (aiIntentViewModel.comeFrom.value != "AI") {
                        if(aiIntentViewModel.comeFrom.value=="STORE_VISIT_HOME"){
                            clickTrack {
                                buildJsonObject {
                                    put("Page", "逛店模式主页")
                                    put("Component", "逛店模式主页—AI输入框—引导问题")
                                }
                            }
                        }
                        clickTrack {
                            buildJsonObject {
                                put("Page", "逛店商品详情页")
                                put("Component", "逛店商品详情页—向小西问更多—引导问题")
                            }
                        }
                    } else {
                        clickTrack {
                            buildJsonObject {
                                put("Page", "AI助手")
                                put("Component", "AI助手_顶部引导词")
                                put("SortNo", (index + 1).toString())
                                put("EntityName", item.problem)
                            }
                        }
                    }
                }
                .background(color = Color.White, shape = RoundedCornerShape(20.dp))
                .border(
                    width = 1.dp, color = lego_design_color_line_gray_2, RoundedCornerShape(20.dp)
                )
                .padding(
                    start = lego_design_spacing_s,
                    end = lego_design_spacing_s,
                    top = lego_design_spacing_xs,
                    bottom = lego_design_spacing_xs
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegoText(item.problem, attribute = lego_design_body_02_400)
        }
    }
}


@Preview
@Composable
fun AiMessageItemWelcomePreview() {
    AiMessageItemWelcome()
}


