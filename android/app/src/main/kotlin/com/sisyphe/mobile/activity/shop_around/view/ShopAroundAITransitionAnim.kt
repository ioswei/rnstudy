package com.sisyphe.mobile.activity.shop_around.view

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.airbnb.lottie.LottieComposition
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieAnimatable
import com.lego.basic.shiftShadow
import com.lego.design.lego_design_shadow_l_ongray
import com.sisyphe.mobile.activity.shop_around.ShopAroundTinderViewPagerViewItem
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundAiRecommendationViewModel
import kotlinx.coroutines.delay


/**
 * 类似于瀑布流的动画 ，书本像瀑布一样
 */
@Composable
fun LazyLoadingAnim(composition: LottieComposition?, composition2: LottieComposition?) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color(0xff363837)), contentAlignment = Alignment.Center
    ) {
        val animation = rememberLottieAnimatable()

        val animation2 = rememberLottieAnimatable()

        LottieAnimation(
            composition = composition,
            progress = { animation.progress },
            modifier = Modifier
                .fillMaxSize()
        )
        LottieAnimation(
            composition = composition2,
            progress = { animation2.progress },
            modifier = Modifier
                .size(200.dp)
        )

        LaunchedEffect(composition2) {
            composition2?.let {
                animation2.animate(
                    composition = it,
                    iterations = LottieConstants.IterateForever
                )
            }
        }

        LaunchedEffect(composition) {
            composition?.let {
                animation.animate(
                    composition = it,
                    iterations = LottieConstants.IterateForever
                )
            }
        }
    }
}


/**
 * 叠加起来动画
 */
@Composable
fun LazyLoadingStackUp(shopAroundAiRecommendationViewModel: ShopAroundAiRecommendationViewModel = viewModel()) {

    val curatedRecommendList = remember {
        if (shopAroundAiRecommendationViewModel.curatedRecommendList.size > 0) {
            shopAroundAiRecommendationViewModel.curatedRecommendList
        } else {
            shopAroundAiRecommendationViewModel.childrenRecommendList
        }
    }

    val lists = curatedRecommendList.take(5)
    val reversedList = lists.reversed()

    val isShowTransitionLottieAnim = remember {
        shopAroundAiRecommendationViewModel.isShowTransitionLottieAnim
    }

    val coroutineScope = rememberCoroutineScope()

    val tranAnimDuration = 200
    val foldAnim = 200

    // 动画状态：展开或折叠
    var isExpanded by remember { mutableStateOf(true) }
    var isShowTransition by remember { mutableStateOf(false) }

    val transitionToTop by animateDpAsState(
        targetValue = if (isShowTransition) 0.dp else 200.dp, // 从底部(200.dp)移动到顶部(0.dp)
        animationSpec = tween(
            durationMillis = tranAnimDuration,
            easing = FastOutSlowInEasing
        ), label = "开始从底部到顶部动画"
    )


    Box(
        modifier = Modifier
            .fillMaxSize()
            .offset(y = transitionToTop) // 应用垂直位移
            .padding(top = 128.dp, start = 16.dp, end = 16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        // 绘制卡片
        reversedList.forEachIndexed { index, data ->

            // 折叠状态下的目标位置（叠加在一起）
            val collapsedOffset = 0.dp

            // 展开状态下的目标位置（垂直列表）
            val expandedOffset = ((200.dp) * index)

            // 动画控制的Y轴偏移量
            val offsetY by animateDpAsState(
                targetValue = if (isExpanded) expandedOffset else collapsedOffset,
                animationSpec = tween(
                    durationMillis = foldAnim,
                    easing = FastOutSlowInEasing
                ), label = "向上移动动画"
            )


            // 折叠状态下的目标位置（叠加在一起）
            val collapsedScale = 0.9f

            // 展开状态下的目标位置（垂直列表）
            val expandedScale = 1f
            val scale by animateFloatAsState(
                targetValue = if (isExpanded) expandedScale else collapsedScale,
                animationSpec = tween(
                    durationMillis = foldAnim,
                    easing = FastOutSlowInEasing
                ), label = "缩放动画"
            )

            val context = LocalContext.current

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = offsetY)
                    .graphicsLayer(
                        scaleX = scale, scaleY = scale,
                        transformOrigin = TransformOrigin(
                            pivotFractionX = 0.5f,  // 水平方向保持中心
                            pivotFractionY = 0f     // 垂直方向设置为顶部
                        )
                    )
                    .shiftShadow(
                        attribute = lego_design_shadow_l_ongray
                    )
                    .zIndex(index.toFloat())
            ) {

                AndroidView(
                    modifier = Modifier
                        .fillMaxWidth(),
                    factory = {
                        ShopAroundTinderViewPagerViewItem(context).apply {
                            update(
                                item = data,
                                lifecycleScope = coroutineScope,
                                stationCode = "",
                                isDisLike = { _, _ -> }) { _, _ ->
                            }
                        }
                    }
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        isShowTransition = true
    }


    /**
     * 0.3s 后开始折叠
     */
    LaunchedEffect(isShowTransitionLottieAnim.value) {
        if (!isShowTransitionLottieAnim.value) {
            delay(250)
            isExpanded = false
        }
    }


}

