package com.sisyphe.mobile.activity.shop_around.view

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.sisyphe.mobile.R
import kotlin.math.roundToInt

//@Composable
//fun TinderCardStack() {
//    // 模拟无限卡片数据（实际项目可以用ViewModel+分页加载）
//    val allCards = remember {
//        mutableStateListOf(
//            CardData(1, R.drawable.card1),
//            CardData(2, R.drawable.ic_ai_send),
//            CardData(3, R.drawable.ic_ai_pause_gpt_message),
//            CardData(4, R.drawable.ic_s_code),
//            CardData(4, R.drawable.vip),
//        )
//    }
//
//    // 当前显示的卡片索引
//    var currentIndex by remember { mutableStateOf(0) }
//    // 被移除的卡片（用于右滑恢复）
//    val removedCards = remember { mutableStateListOf<CardData>() }
//
//    Box(
//        modifier = Modifier
//            .fillMaxSize()
//            .padding(16.dp),
//        contentAlignment = Alignment.Center
//    ) {
//        // 显示最多3张卡片（当前+后面2张）
//        val visibleCards = allCards.subList(
//            currentIndex,
//            minOf(currentIndex + 3, allCards.size)
//        )
//
//        visibleCards.forEachIndexed { index, card ->
//            val isTopCard = index == 0
//
//            SwipeableCard(
//                card = card,
//                isTopCard = isTopCard,
//                onSwipeLeft = {
//                    removedCards.add(card) // 记录移除的卡片
//                    currentIndex++ // 切换到下一张
//                },
//                onSwipeRight = {
//                    if (removedCards.isNotEmpty()) {
//                        // 从左侧滑回最后一张移除的卡片
//                        allCards.add(currentIndex, removedCards.removeLast())
//                        currentIndex = maxOf(0, currentIndex - 1) // 回退索引
//                    }
//                }
//            )
//        }
//    }
//}





@Composable
fun TinderCardStack() {
    // 模拟无限卡片数据
    val allCards = remember {
        mutableStateListOf(
            CardData(1, R.drawable.ic_s_code),
            CardData(2, R.drawable.ic_ai_send),
            CardData(3, R.drawable.ic_ai_pause_gpt_message),
            CardData(4, R.drawable.ic_s_code),
            CardData(4, R.drawable.vip),
            // 可以无限添加...
        )
    }

    var currentIndex by remember { mutableStateOf(0) }
    val removedCards = remember { mutableStateListOf<CardData>() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        // 仅显示当前卡片 + 后2张（最多3张）
        val visibleCards = allCards.subList(
            currentIndex,
            minOf(currentIndex + 3, allCards.size)
        )

        visibleCards.reversed().forEachIndexed { index, card ->
            val isTopCard = index == visibleCards.lastIndex
            SwipeableCard(
                card = card,
                isTopCard = isTopCard,
                onSwipeLeft = {
                    removedCards.add(card)
                    currentIndex++
                },
                onSwipeRight = {
                    if (removedCards.isNotEmpty()) {
                        allCards.add(currentIndex, removedCards.removeLast())
                        currentIndex = maxOf(0, currentIndex - 1)
                    }
                }
            )
        }
    }
}
@Composable
fun SwipeableCard(
    card: CardData,
    isTopCard: Boolean,
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit
) {
    var offsetX by remember { mutableStateOf(0f) }
    var rotation by remember { mutableStateOf(0f) }
    val scale by animateFloatAsState(
        targetValue = if (isTopCard) 1f else 0.9f,
        animationSpec = tween(200)
    )

    // 动画控制
    val animatedOffsetX by animateFloatAsState(
        targetValue = offsetX,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "swipe_animation"
    )

    Box(
        modifier = Modifier
            .offset { IntOffset(animatedOffsetX.roundToInt(), 0) }
            .graphicsLayer {
                rotationZ = rotation
                scaleX = scale
                scaleY = scale
            }
            .pointerInput(isTopCard) {
                if (!isTopCard) return@pointerInput

                detectDragGestures(
                    onDrag = { _, dragAmount ->
                        offsetX += dragAmount.x
                        rotation = offsetX * 0.05f // 拖拽时轻微旋转
                    },
                    onDragEnd = {
                        when {
                            offsetX > 200f -> { // 右滑恢复
                                offsetX = 0f
                                rotation = 0f
                                onSwipeRight()
                            }
                            offsetX < -200f -> { // 左滑移除
                                offsetX = -1000f
                                onSwipeLeft()
                            }
                            else -> { // 回弹
                                offsetX = 0f
                                rotation = 0f
                            }
                        }
                    }
                )
            }
    ) {
        Image(
            painter = painterResource(card.image),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}

data class CardData(
    val id: Int,
    @DrawableRes val image: Int,
    val name: String = "Card $id"
)