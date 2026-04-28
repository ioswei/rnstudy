package com.sisyphe.mobile.activity.ai.view

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.basic.dpToPx
import com.lego.basic.pxToDp
import com.lego.design.Lego
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.ai.viewModel.AiIntentViewModel
import com.sisyphe.mobile.activity.ai.viewModel.AiMessageViewModel

/**
 * 覆盖物图层
 */
@SuppressLint("ServiceCast")
@Composable
fun AiChatCoverCompose(
    aiIntentViewModel: AiIntentViewModel = viewModel(),
    aiMessageViewModel: AiMessageViewModel = viewModel()
) {
    val isShowAlertView by remember {
        aiIntentViewModel.isShowChatCoverCompose
    }

    val context = LocalContext.current

    val configuration = LocalConfiguration.current
    // 获取当前密度
    val density = LocalDensity.current.density

    // 获取屏幕宽度（以 dp 为单位）
    val screenWidthDp = configuration.screenWidthDp
    // 转换为 px
    val screenWidthPx = (screenWidthDp * density).toInt()

    if (isShowAlertView.isShowChatCoverCompose.value) {
        val positionY = isShowAlertView.positionY.toInt() - (78.dp).dpToPx()
        val positionX = isShowAlertView.positionX.toInt() - (84.dp).dpToPx()
        val differenceValue = (screenWidthPx - isShowAlertView.positionX.toInt()).pxToDp()

        Popup(
            offset = IntOffset(
                positionX.toInt(),
                positionY.toInt()
            ),
            properties = PopupProperties(dismissOnClickOutside = true)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .height(78.dp)
                    .width(168.dp)
            ) {
                Row(
                    horizontalArrangement =
                    Arrangement.Center,
                    modifier = Modifier
                        .background(
                            color = Color(0xff222222),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(
                            start = lego_design_spacing_m,
                            end = lego_design_spacing_m,
                            top = lego_design_spacing_s,
                            bottom = lego_design_spacing_s
                        ),
                ) {
                    Column(modifier = Modifier
                        .clickable(indication = null,
                            interactionSource = remember { MutableInteractionSource() }) {
                            val cm: android.content.ClipboardManager =
                                context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                            val data =
                                aiMessageViewModel.messageDataList[isShowAlertView.position.value]
                            val mClipData = ClipData.newPlainText("Label", data.message.value)
                            cm.setPrimaryClip(mClipData)
                            isShowAlertView.isShowChatCoverCompose.value = false
                            Toast
                                .makeText(
                                    context.applicationContext,
                                    "复制成功",
                                    Toast.LENGTH_SHORT
                                )
                                .show()
                        }
                        .padding(end = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Lego.Default.Copy(),
                            contentDescription = "复制",
                            modifier = Modifier
                                .width(20.dp)
                                .height(20.dp),
                            tint = Color.White
                        )
                        LegoText("复制", attribute = lego_design_label_03_400, color = Color.White)
                    }

                    if (isShowAlertView.isGpt) {
                        Column(
                            modifier = Modifier
                                .clickable {
                                    aiIntentViewModel.isShowBottomSheetType.value = 1
                                    isShowAlertView.isShowChatCoverCompose.value = false
                                    aiIntentViewModel.isShowBottomSheet.value = true
                                }
                                .padding(end = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            Icon(
                                imageVector = Lego.Default.Report(),
                                contentDescription = "举报",
                                modifier = Modifier
                                    .width(20.dp)
                                    .height(20.dp),
                                tint = Color.White
                            )
                            LegoText(
                                "举报",
                                attribute = lego_design_label_03_400,
                                color = Color.White
                            )
                        }
                    }
                    Column(modifier = Modifier
                        .clickable(indication = null,
                            interactionSource = remember { MutableInteractionSource() }) {
                            isShowAlertView.isShowChatCoverCompose.value = false
                            val position = isShowAlertView.position.value
                            aiMessageViewModel.deleteMessage(position)
                        }, horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Lego.Line.Trash(),
                            contentDescription = "删除",
                            modifier = Modifier
                                .width(20.dp)
                                .height(20.dp),
                            tint = Color.White
                        )
                        LegoText("删除", attribute = lego_design_label_03_400, color = Color.White)
                    }
                }


                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (differenceValue > 100.dp) {
                        Alignment.Center
                    } else {
                        Alignment.CenterEnd
                    }
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_ai_polygon),
                        "三角形",
                        modifier = Modifier
                            .padding(
                                end = if (differenceValue > 100.dp) {
                                    0.dp
                                } else {
                                    40.dp
                                }
                            )
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun AiChatCoverComposePreview() {
    AiChatCoverCompose()
}