package com.sisyphe.mobile.activity.shop_around.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.TabRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.basic.dpToPx
import com.lego.basic.pxToDp
import com.lego.design.lego_design_color_line_brand_primary
import com.lego.design.lego_design_label_01_400
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundAiRecommendationViewModel

@Composable
fun ShopAroundTabBar(
    durationMillis: MutableState<Int> = mutableIntStateOf(250),
    chooseIndex: MutableState<Int>,
    tabBarList: MutableList<String>, itemClick: (nowClick: Int) -> Unit,
    shopAroundAiRecommendationViewModel: ShopAroundAiRecommendationViewModel = viewModel()
) {

    val isShowTabBar = remember {
        shopAroundAiRecommendationViewModel.isShowTabBar
    }

    val interactionSource = remember { MutableInteractionSource() }

    if (chooseIndex.value < 4) {
        val itemHeight = 2.dp.dpToPx()
        val indicatorWidth = 12.dp.dpToPx()

        AnimatedVisibility(
            visible = isShowTabBar.value,
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut() + slideOutVertically()
        ) {

            TabRow(
                selectedTabIndex = chooseIndex.value,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                indicator = {
                    //当前选择的position
                    val tabPosition = it[chooseIndex.value]
                    val itemConner = 3.dp.dpToPx()
                    //按钮x的位置
                    val left = tabPosition.left.dpToPx()
                    val end = tabPosition.right.dpToPx()
                    val canvasPaddingStart = (end - left) / 2 - indicatorWidth / 2
                    val offset = Offset(left, 0f)

                    //记录动画效果
                    val paddingStart by animateOffsetAsState(
                        targetValue = offset,
                        animationSpec = offsetDefaultSpring(durationMillis.value),
                        label = ""
                    )
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = canvasPaddingStart
                                    .toInt()
                                    .pxToDp(), top = 32.dp
                            )
                    ) {
                        //绘制圆矩形
                        drawRoundRect(
                            color = lego_design_color_line_brand_primary,
                            topLeft = paddingStart,
                            size = Size(indicatorWidth, itemHeight),
                            cornerRadius = CornerRadius(itemConner, itemConner)
                        )
                    }
                },
                containerColor = Color.Transparent,
                contentColor = Color.Transparent,
                divider = {
                    //取消底部下划线
                }
            ) {
                tabBarList.forEachIndexed { index, title ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp),
                        contentAlignment = Alignment.Center // 在Box中居中内容
                    ) {
                        LegoText(
                            text = title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null, // 不显示点击效果
                                ) {
                                    chooseIndex.value = index
                                    itemClick.invoke(index)
                                },
                            textAlign = TextAlign.Center,
                            color = if (chooseIndex.value == index) {
                                Color.White
                            } else {
                                Color(0x99FFFFFF)
                            },
                            attribute = lego_design_label_01_400,
                        )
                    }
                }
            }
        }

    }
}

//指示器动画时长
private fun offsetDefaultSpring(duration: Int): AnimationSpec<Offset> = tween(
    //滚动时间
    durationMillis = duration,
    easing = FastOutSlowInEasing
)