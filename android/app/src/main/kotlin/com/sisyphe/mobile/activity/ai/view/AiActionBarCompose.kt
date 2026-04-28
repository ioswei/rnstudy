package com.sisyphe.mobile.activity.ai.view

import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.Icon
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.toSize
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_2
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_label_05_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_spacing_xxxs
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.gaea.pojo.mirror.request.AiLBSRequest
import com.sisyphe.gaea.pojo.mirror.request.AiLBSResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.ai.viewModel.AiIntentViewModel
import com.sisyphe.mobile.activity.ai.viewModel.AiMessageViewModel


/**
 * ai 聊天顶部定位actionbar
 */
@Composable
fun AiActionBarCompose(
    aiMessageViewModel: AiMessageViewModel = viewModel(),
    aiIntentViewModel: AiIntentViewModel = viewModel(),
    onClickOpenLocationPermission: () -> Unit = {},
    onClickNewConversation: () -> Unit = {},
    onClickHistory: () -> Unit = {},
) {
    val context = LocalContext.current
    val isShowWelcome = remember {
        aiMessageViewModel.isShowWelcome
    }

    val animatedTopTitleSize by animateFloatAsState(
        targetValue = if (isShowWelcome.value) 0f else 14f,
        animationSpec = tween(500), label = "小西助手"
    )
    val animatedBottomTitleSize by animateFloatAsState(
        targetValue = if (isShowWelcome.value) 14f else 12f,
        animationSpec = tween(500), label = "定位信息"
    )
    val logoSize by animateDpAsState(
        targetValue = if (isShowWelcome.value) 0.dp else 32.dp,
        animationSpec = tween(500), label = "logo大小变化"
    )


    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xs),
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .padding(horizontal = lego_design_spacing_m, vertical = lego_design_spacing_xxxs),
    ) {
        Icon(
            imageVector = Lego.Default.CloseRegular(),
            contentDescription = "关闭当前页面",
            modifier = Modifier
                .clickableNoInteraction {
                    (context as? AppCompatActivity)?.finish()
                },
        )

        Image(
            painter = painterResource(R.drawable.ic_ai_actionbar_logo),
            contentDescription = "logo",
            modifier = Modifier.size(logoSize)
        )

        val isLocationSuccess by remember { aiIntentViewModel.isLocationSuccess }

        var locationViewSize by remember { mutableStateOf(androidx.compose.ui.geometry.Size.Zero) }
        var locationViewPosition by remember { mutableStateOf(Offset.Zero) }


        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = "西西弗AI助手小西",
                color = lego_design_color_text_icon_black_1,
                fontSize = animatedTopTitleSize.sp,
                fontWeight = FontWeight(500)
            )

            Spacer(modifier = Modifier.height(2.dp))

            if (isLocationSuccess) {
                val storeList = remember { aiIntentViewModel.storeList }
                if (storeList.isNotEmpty()) {
                    var nearestStore by remember { mutableStateOf<AiLBSResponse.AiLBSEntity?>(null) }
                    val selectedStoreIndex by remember { aiIntentViewModel.selectedStoreIndex }

                    nearestStore?.apply {
                        aiMessageViewModel.stationCode = stationCode
                        aiMessageViewModel.stationName = showName
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickableNoInteraction {
                                    aiIntentViewModel.isShowBottomSheetType.value = 0
                                    aiIntentViewModel.isShowBottomSheet.value = true
                                }
                        ) {
                            Text(
                                text = showName,
                                color = lego_design_color_text_icon_black_2,
                                maxLines = 1,
                                fontSize = animatedBottomTitleSize.sp,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(weight = 1f, fill = false),
                            )
                            Icon(
                                imageVector = Lego.Default.ChevronDown(),
                                contentDescription = "logo",
                                modifier = Modifier
                                    .padding(start = lego_design_spacing_xxs)
                                    .size(12.dp),
                            )
                        }
                    }

                    LaunchedEffect(selectedStoreIndex) {
                        if (storeList.isNotEmpty()) {
                            nearestStore = if (selectedStoreIndex != -1) {
                                storeList.find { it.isSelected } ?: storeList.first()
                            } else {
                                aiIntentViewModel.recommendAiLBSEntity
                            }
                        }
                    }
                } else {
                    LegoText(
                        text = "定位中...",
                        attribute = lego_design_label_03_400,
                        color = lego_design_color_text_icon_black_2
                    )
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xxxs),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(lego_design_spacing_xxxs)
                    ) {
                        val anchorWidth by remember { mutableStateOf(0.dp) }

                        LegoText(
                            text = "授权位置，发现附近西西弗",
                            attribute = if (isShowWelcome.value) {
                                lego_design_label_02_400
                            } else {
                                lego_design_label_05_400
                            },
                            color = lego_design_color_text_icon_black_2,
                        )

                        Canvas(
                            modifier = Modifier
                                .width(anchorWidth)
                                .height(.5f.dp)
                        ) {
                            drawLine(
                                color = lego_design_color_text_icon_black_2,
                                start = Offset(0f, 0f),
                                end = Offset(size.width, .5f),
                                strokeWidth = 1f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 8f)
                            )
                        }
                    }

                    LegoText(
                        text = "开启定位",
                        attribute = if (isShowWelcome.value) {
                            lego_design_label_02_400
                        } else {
                            lego_design_label_05_400
                        },
                        color = lego_design_color_text_icon_brand_primary,
                        modifier = Modifier
                            .clickable {
                                onClickOpenLocationPermission()
                            }
                            .onGloballyPositioned { coordinates ->
                                // 获取 Composable 在屏幕中的位置和大小
                                locationViewPosition = coordinates.localToWindow(Offset.Zero)
                                locationViewSize = coordinates.size.toSize()
                                aiIntentViewModel.startLocationViewPositionX.value =
                                    locationViewPosition.x + locationViewSize.width / 2
                            }
                    )
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_m)
        ) {
            val messageDataList = remember { aiMessageViewModel.messageDataList }
            AnimatedVisibility(
                visible = messageDataList.count() > 1,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_ai_new_commeny),
                    contentDescription = "创建新消息",
                    modifier = Modifier
                        .width(24.dp)
                        .height(24.dp)
                        .clickableNoInteraction {
                            onClickNewConversation()
                        }
                )
            }

            AnimatedVisibility(
                visible = true,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {

                Image(
                    painter = painterResource(R.drawable.ai_history_default),
                    contentDescription = "历史记录",
                    modifier = Modifier
                        .width(24.dp)
                        .height(24.dp)
                        .clickableNoInteraction {
                            onClickHistory()
                        }
                )
            }
        }

        LaunchedEffect(isLocationSuccess) {
            if (isLocationSuccess) {
                val latitude = aiIntentViewModel.aiLocationCity.value?.latitude ?: 0.0
                val longitude = aiIntentViewModel.aiLocationCity.value?.longitude ?: 0.0
                if (0.0 < latitude && 0.0 < longitude) {
                    aiIntentViewModel.requestLBSInfoForCompose(AiLBSRequest(gLatitude = latitude, gLongitude = longitude))
                }
            }
        }
    }
}