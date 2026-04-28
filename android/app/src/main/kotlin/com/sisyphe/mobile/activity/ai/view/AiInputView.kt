package com.sisyphe.mobile.activity.ai.view

import android.view.ViewTreeObserver
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.design.lego_design_color_background_gray_2
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_xxl
import com.sisyphe.framework.utils.VibratorUtils
import com.sisyphe.mobile.activity.ai.function.AiMessageItemWelcome
import com.sisyphe.mobile.activity.ai.stt.OnSpeakListener
import com.sisyphe.mobile.activity.ai.stt.SpeakToText
import com.sisyphe.mobile.activity.ai.viewModel.AiIntentViewModel
import com.sisyphe.mobile.activity.ai.viewModel.AiMessageViewModel

/**
 * 输入法页面
 */
@Composable
fun AiInputView(
    aiMessageViewModel: AiMessageViewModel = viewModel(),
    aiIntentViewModel: AiIntentViewModel = viewModel(),
) {

    val defaultQuestionList = remember {
        aiIntentViewModel.defaultQuestionItemList
    }

    val isShowWelcome = remember { aiMessageViewModel.isShowWelcome }

    val messageDataList = remember { aiMessageViewModel.messageDataList }

    Column(
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .wrapContentHeight()
            .background(
                color = lego_design_color_background_gray_2,
                shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
            ),
    ) {
        var dragOffset by remember { mutableStateOf(Offset.Zero) }
        //用户说话是否取消
        var isSpeakCancel by remember { mutableStateOf(true) }
        //开始语音说话
        var isRecordStart by remember { mutableStateOf(false) }
        //结束语音说话
        var isRecordEnd by remember { mutableStateOf(false) }
        //输入框类型 0 文案输入和语音 1 按住说话和键盘 2 松开发送 3 放手取消
        val inputType = remember { aiMessageViewModel.inputType }

//        //输入框上面的推荐样式
//        if (inputType.value == 0 || inputType.value == 1) {
//            AiInputSuggestView()
//        }

        if (defaultQuestionList.size > 0 && isShowWelcome.value && messageDataList.isEmpty()) {
            AiMessageItemWelcome()
        }

        val keyBordIsUnFocused = remember { mutableStateOf(true) }

        val context = LocalContext.current

        val animatedHeight by animateDpAsState(
            targetValue = if (keyBordIsUnFocused.value) {
                lego_design_spacing_m
            } else {
                lego_design_spacing_xxl
            }, animationSpec = tween(100), label = "键盘距离底部的距离"
        )

        Box(
            modifier = Modifier
                .padding(horizontal = lego_design_spacing_m)
                .padding(
                    bottom = animatedHeight
                )
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            isSpeakCancel = false
                            isRecordStart = true
                            inputType.value = 2

                            VibratorUtils.triggerHaptic(context, VibratorUtils.FeedbackLevel.MEDIUM)

                            //这个方法和onDragEnd不同时出发,手指直接抬起后触发
                            awaitRelease()
                            if (isRecordEnd) {
                                // Handle cancel recording
                                isSpeakCancel = true
                                inputType.value = 1
                            } else {
                                // Handle send recording
                                isSpeakCancel = false
                                inputType.value = 1
                            }
                            isRecordStart = false
                            isRecordEnd = false
                            dragOffset = Offset.Zero
                        }
                    )
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = {
                            isRecordStart = true
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            dragOffset += Offset(dragAmount.x, dragAmount.y)
                            if (dragOffset.y < -100) {
                                if (inputType.value != 3) {
                                    VibratorUtils.triggerHaptic(
                                        context,
                                        VibratorUtils.FeedbackLevel.MEDIUM
                                    )
                                    inputType.value = 3
                                }
                            } else {
                                if (inputType.value != 2) {
                                    VibratorUtils.triggerHaptic(
                                        context,
                                        VibratorUtils.FeedbackLevel.MEDIUM
                                    )
                                    inputType.value = 2
                                }
                            }
                            isRecordEnd = dragOffset.y < -100
                        },
                        onDragEnd = {
                            if (isRecordEnd) {
                                // Handle cancel recording
                                inputType.value = 1
                                isSpeakCancel = true
                            } else {
                                // Handle send recording
                                inputType.value = 1
                                isSpeakCancel = false
                            }
                            isRecordStart = false
                            isRecordEnd = false
                            dragOffset = Offset.Zero
                            VibratorUtils.triggerHaptic(context, VibratorUtils.FeedbackLevel.MEDIUM)
                        }
                    )
                }
        ) {
            if (inputType.value == 0 || inputType.value == 1) {
                AiInputViewNorm(inputType)
            } else {
                AiInputViewSpeak(inputType)
            }
        }

        val recognitionResult by remember {
            aiMessageViewModel.recognitionResult
        }

        /**
         * 发送用户语音
         */
        LaunchedEffect(recognitionResult) {
            if (!isRecordStart && !isSpeakCancel) {
                aiMessageViewModel.sendUserMessage(aiMessageViewModel.recognitionResult.value)
            }
        }

        /**
         * 录音事件监听
         */
        LaunchedEffect(isRecordStart) {
            if (isRecordStart) {
                SpeakToText.start()
            } else {
                SpeakToText.stop()
            }
        }

        LaunchedEffect(Unit) {
            SpeakToText.setOnSpeakListener(
                object : OnSpeakListener {
                    override fun onRecognition(recognitionResult: String) {
                        aiMessageViewModel.insertRecognitionResult(recognitionResult)
                    }

                    override fun onEnergy(energy: Float) {
                        super.onEnergy(energy)
                        aiMessageViewModel.updateRecognitionEnergy(energy)
                    }
                }
            )
        }

        val view = LocalView.current
        DisposableEffect(Unit) {
            val callback = ViewTreeObserver.OnPreDrawListener {
                val insets = ViewCompat.getRootWindowInsets(view)
                val imeVisible = insets?.isVisible(WindowInsetsCompat.Type.ime()) == true
                if (imeVisible != keyBordIsUnFocused.value) {
                    keyBordIsUnFocused.value = imeVisible
                }
                true
            }

            view.viewTreeObserver.addOnPreDrawListener(callback)

            onDispose {
                view.viewTreeObserver.removeOnPreDrawListener(callback)
            }
        }
    }
}