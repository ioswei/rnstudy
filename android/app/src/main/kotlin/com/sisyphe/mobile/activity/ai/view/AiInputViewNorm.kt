package com.sisyphe.mobile.activity.ai.view

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_5
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_label_01_400
import com.lego.design.lego_design_label_01_500
import com.lego.design.lego_design_spacing_s
import com.sisyphe.framework.utils.VibratorUtils
import com.sisyphe.framework.utils.VibratorUtils.triggerHaptic
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.ai.viewModel.AiIntentViewModel
import com.sisyphe.mobile.activity.ai.viewModel.AiMessageViewModel
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * 标准输入框
 */
@Composable
fun AiInputViewNorm(
    inputType: MutableState<Int>,
    aiMessageViewModel: AiMessageViewModel = viewModel(),
    aiIntentViewModel: AiIntentViewModel = viewModel()
) {
    var userMessage by remember { mutableStateOf("") }
    val messageIsDone = remember { aiMessageViewModel.gptMessageIsDone }
    val isHideKeyBord = remember { aiIntentViewModel.isHideKeyBord }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    val isOpenKeyBord = remember { aiIntentViewModel.isOpenKeyBord }


    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .background(Color.White, shape = RoundedCornerShape(8.dp)),
            verticalAlignment = Alignment.Bottom
        ) {
            if (inputType.value == 0) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = lego_design_spacing_s)
                        .padding(vertical = lego_design_spacing_s)
                ) {
                    BasicTextField(
                        value = userMessage,
                        onValueChange = {
                            userMessage = it
                        },
                        textStyle = TextStyle(
                            fontSize = 16.sp,
                            color = Color.Black,
                            lineHeight = 26.sp
                        ),
                        keyboardOptions = KeyboardOptions.Default.copy(
                            imeAction = ImeAction.Send
                        ),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (userMessage.isNotBlank()) {
                                    aiMessageViewModel.sendUserMessage(userMessage)
                                    aiIntentViewModel.isHideKeyBord.value = true
                                    userMessage = ""
                                    aiMessageViewModel.updateToBottom()
                                }
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester),
                    )

                    if (userMessage.isEmpty()) {
                        LegoText(
                            aiIntentViewModel.isShowInputHint,
                            color = lego_design_color_text_icon_black_5,
                            attribute = lego_design_label_01_400,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }


            } else {
                Box(
                    modifier = Modifier.weight(1f).height(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LegoText(
                        "按住说话",
                        color = lego_design_color_text_icon_black_1,
                        attribute = lego_design_label_01_500
                    )
                }
            }

            Box(
                modifier = Modifier.height(48.dp),
                contentAlignment = Alignment.Center
            ) {

                val context = LocalContext.current
                IconButton(
                    onClick = {
                        if (userMessage.isNotEmpty()) {
                            if (userMessage.isNotBlank()) {
                                aiMessageViewModel.sendUserMessage(userMessage)
                                aiIntentViewModel.isHideKeyBord.value = true
                                userMessage = ""
                                aiMessageViewModel.updateToBottom()
                            }
                        } else {
                            if (inputType.value == 0) {
                                inputType.value = 1
                            } else {
                                inputType.value = 0
                            }
                        }
                        triggerHaptic(context, VibratorUtils.FeedbackLevel.MEDIUM)
                    },
                    modifier = Modifier
                        .padding(end = 12.dp)
                        .width(24.dp)
                        .height(24.dp),
                ) {

                    if (!messageIsDone.value) {
                        Image(painter = painterResource(R.drawable.ic_ai_pause_gpt_message),
                            "中断语音输入", modifier = Modifier.clickable(indication = null,
                                interactionSource = remember { MutableInteractionSource() }) {
                                aiMessageViewModel.pauseGpt()
                            })
                    } else {
                        Icon(
                            imageVector = if (userMessage.isNotEmpty()) {
                                ImageVector.vectorResource(id = R.drawable.ic_ai_send)
                            } else {
                                if (inputType.value == 0) {
                                    ImageVector.vectorResource(R.drawable.voice_default_ai)
                                } else {
                                    Lego.Default.Keyboard()
                                }
                            },
                            contentDescription = null,
                            tint = if (userMessage.isNotEmpty()) lego_design_color_text_icon_brand_primary else LocalContentColor.current
                        )
                    }
                }

            }


            //设置默认打开键盘
            LaunchedEffect(isOpenKeyBord.value) {
                try {
                    if (isOpenKeyBord.value) {
                        focusRequester.requestFocus()
                    }
                } catch (e: Exception) {
                    Log.d("exception", e.message.toString())
                }
            }
        }
    }

    //键盘的隐藏显示
    LaunchedEffect(isHideKeyBord.value) {
        snapshotFlow { isHideKeyBord.value }.distinctUntilChanged().collect {
            if (it) {
                focusManager.clearFocus(true)
                keyboardController?.hide()
                isHideKeyBord.value = false
            }
        }
    }
}