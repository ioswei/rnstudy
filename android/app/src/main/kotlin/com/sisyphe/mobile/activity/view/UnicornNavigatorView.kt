package com.sisyphe.mobile.activity.view

import android.util.Log
import android.widget.Toast
import androidx.annotation.IntRange
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidthIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieAnimatable
import com.airbnb.lottie.compose.rememberLottieComposition
import com.lego.basic.LegoText
import com.lego.basic.shiftShadow
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_color_text_icon_brand_tertiary
import com.lego.design.lego_design_label_04_400
import com.lego.design.lego_design_label_05_400
import com.lego.design.lego_design_shadow_s_ongray
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_spacing_xxxs
import com.lego.modifier.clickableNoInteraction
import com.poseidon.Poseidon
import com.sisyphe.config.SisypheConfig
import com.sisyphe.devtools.DevTools
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.actualWidth
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.viewModel.MainViewModel
import com.sisyphe.toolkit.CommonConstant
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun UnicornNavigatorView(
    modifier: Modifier = Modifier,
    onItemClickListener: (isClickSelf: Boolean, Int) -> Unit,
    onClickAi: () -> Unit,
    unicornNavigatorViewModel: UnicornNavigatorViewModel = viewModel(),
    mainViewModel: MainViewModel = viewModel()
) {
    val currentIndex by remember { unicornNavigatorViewModel.currentIndex }
    val iconList = remember { unicornNavigatorViewModel.iconList }
    val clickCount by remember { unicornNavigatorViewModel.clickCount }
    val shoppingCartCount by remember { mainViewModel.shoppingCartCount }
    val context = LocalContext.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(color = Color.Transparent)
    ) {
        var isBetaUser by remember { mutableStateOf(false) }

        val storeVisitMode = remember {
            unicornNavigatorViewModel.storeVisitMode
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            if (isBetaUser || storeVisitMode.value != "NONE") {
                Image(
                    painter = painterResource(R.mipmap.ic_unicorn_navigator),
                    contentDescription = null,
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier
                        .fillMaxWidth()
                )
            }

            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .then(
                        if (!isBetaUser) {
                            Modifier
                                .shiftShadow(
                                    attribute = lego_design_shadow_s_ongray.copy(offsetY = (-4).dp)
                                )
                                .background(color = Color.White)
                                .padding(top = lego_design_spacing_xs, bottom = lego_design_spacing_xxs)
                        } else {
                            Modifier
                        }
                    )
                    .padding(bottom = lego_design_spacing_xxs)
            ) {
                iconList.forEachIndexed { index, (icon, iconFocus, name) ->
                    if (2 == index) {
                        Spacer(modifier = Modifier.weight(1f))
                    } else {
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clickableNoInteraction {
                                        if (3 == index) {
                                            LoginJumpUtils.isLoginJump(context) {
                                                onItemClickListener(index == currentIndex, index)
                                                unicornNavigatorViewModel.updateCurrentIndex(index)
                                            }
                                        } else {
                                            onItemClickListener(index == currentIndex, index)
                                            unicornNavigatorViewModel.updateCurrentIndex(index)
                                        }

                                        if (SisypheConfig.DEBUG) {
                                            if (4 == index) {
                                                if (!Poseidon.getBoolean("openDevToolsNotice", false)) {
                                                    Poseidon.putBoolean("openDevToolsNotice", true)
                                                    Toast
                                                        .makeText(
                                                            context,
                                                            "点我5次进入开发者菜单",
                                                            Toast.LENGTH_LONG
                                                        )
                                                        .show()
                                                }

                                                unicornNavigatorViewModel.increaseCount()
                                                if (5 == clickCount) {
                                                    unicornNavigatorViewModel.resetCount()
                                                    DevTools.openDevBox(context)
                                                }
                                            } else {
                                                unicornNavigatorViewModel.resetCount()
                                            }
                                        }
                                    },
                            ) {
                                var sizeOfWidth by remember { mutableStateOf(0.dp) }
                                val density = LocalDensity.current

                                val scale = remember { Animatable(1f) }

                                LaunchedEffect(currentIndex) {
                                    if (index == currentIndex) {
                                        scale.animateTo(
                                            targetValue = .8f,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioHighBouncy,
                                                stiffness = Spring.StiffnessHigh
                                            )
                                        )
                                        scale.animateTo(
                                            targetValue = 1f,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioHighBouncy,
                                                stiffness = Spring.StiffnessHigh
                                            )
                                        )
                                    }
                                }

                                Crossfade(targetState = currentIndex, label = "") { targetIndex ->
                                    Image(
                                        imageVector = ImageVector.vectorResource(id = if (index == targetIndex) iconFocus else icon),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .padding(horizontal = 16.dp)
                                            .size(28.dp.actualWidth())
                                            .aspectRatio(1f)
                                            .scale(scale.value)
                                            .onGloballyPositioned {
                                                with(density) {
                                                    sizeOfWidth = it.size.width.toDp()
                                                }
                                            }
                                    )
                                }

                                LegoText(
                                    text = name,
                                    attribute = lego_design_label_05_400,
                                    color = if (index == currentIndex) lego_design_color_text_icon_brand_primary else lego_design_color_text_icon_black_3,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .width(sizeOfWidth * 2)
                                        .padding(top = 2.dp)
                                )
                            }

                            if (3 == index && 0 < shoppingCartCount) {
                                LegoText(
                                    text = if (shoppingCartCount in 1..99) "$shoppingCartCount" else "99+",
                                    attribute = lego_design_label_04_400,
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .offset(x = (-16).dp, y = (-2).dp)
                                        .requiredWidthIn(min = 16.dp)
                                        .background(
                                            color = lego_design_color_text_icon_brand_tertiary,
                                            shape = CircleShape
                                        )
                                        .height(16.dp)
                                        .align(Alignment.TopEnd)
                                        .padding(horizontal = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }


        if (isBetaUser && storeVisitMode.value == "NONE") {
            val composition by rememberLottieComposition(LottieCompositionSpec.Asset("ai_tab_bar_icon.json"))
            val animation = rememberLottieAnimatable()

            Column(
                verticalArrangement = Arrangement.spacedBy(lego_design_spacing_xxxs),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 8.dp)
                    .clickableNoInteraction {
                        onClickAi.invoke()
                    }
            ) {

                LottieAnimation(
                    composition = composition,
                    progress = { animation.progress },
                    modifier = Modifier
                        .size(40.dp)
                        .align(Alignment.CenterHorizontally)
                )


                LegoText(
                    text = "AI助手",
                    attribute = lego_design_label_05_400,
                    color = lego_design_color_text_icon_black_3,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                )
            }

            LaunchedEffect(composition) {
                composition?.let {
                    animation.animate(
                        composition = it,
                        iterations = LottieConstants.IterateForever
                    )
                }
            }
        } else if (storeVisitMode.value != "NONE") {

            var isPressed by remember { mutableStateOf(false) }
//            var isClicked by remember { mutableStateOf(false) }
            var nowClickIsPressed by remember { mutableStateOf(true) }

            // 定义动画
            val pressScale by animateFloatAsState(
                targetValue = if (isPressed) 0.8f else 1f,
                animationSpec = when {
                    isPressed -> tween(durationMillis = 100) // 按压动画时长0.1s
//                    isClicked -> tween(durationMillis = 200) // 点击动画时长0.2s
                    else -> tween(durationMillis = 200)
                },
                label = "scaleAnimation"
            )

            val pressGray by animateFloatAsState(
                targetValue = if (isPressed) 0.5f else 0f,
                animationSpec = tween(durationMillis = 100),
                label = "grayAnimation"
            )

//            val clickGray by animateFloatAsState(
//                targetValue = if (isClicked) 0.5f else 0f,
//                animationSpec = tween(durationMillis = 200),
//                label = "grayAnimation"
//            )

            val scope = rememberCoroutineScope()

            Column(
                verticalArrangement = Arrangement.spacedBy(lego_design_spacing_xxxs),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 8.dp)
//                    .clickableNoInteraction {
//                        onClickAi.invoke()
//                    }
            ) {


                Box(modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(40.dp)
                    .graphicsLayer {
                        scaleX = pressScale
                        scaleY = pressScale
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = { press ->
                                Log.d("onTap", "onPress")
                                isPressed = true
                                tryAwaitRelease()
                                scope.launch {
                                    delay(100)
                                    isPressed = false
                                    delay(100)
                                    onClickAi.invoke()
                                }
                                Log.d("onTap", "onPress2")
                            },
//                            onTap = {
//                                Log.d("onTap","onTap")
//                                // 点击动画
//                                isClicked = true
//                                scope.launch {
//                                    delay(200)
//                                    isClicked = false
//                                }
//                            }
                        )
                    }
                ) {
                    Image(
                        painter = painterResource(R.drawable.shop_around_home_logo_icon), "", modifier = Modifier
                            .size(40.dp)
                    )

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .alpha(
                                pressGray
//                                if (nowClickIsPressed) {
//                                    clickGray
//                                } else {
//                                    pressGray
//                                }
                            )
                            .background(color = Color(0xFFCDCCCC), shape = RoundedCornerShape(40.dp))
                    )

                }

                LegoText(
                    text = "逛店",
                    attribute = lego_design_label_05_400,
                    color = lego_design_color_text_icon_black_3,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                )
            }
        }
        LaunchedEffect(Unit) {
            isBetaUser = Poseidon.getBoolean(CommonConstant.SpKey.IS_AI_BETA_USER, false)
        }
    }
}

@Preview
@Composable
private fun UnicornNavigatorViewPreview() {
    UnicornNavigatorView(
        modifier = Modifier
            .fillMaxWidth(),
        onClickAi = {},
        onItemClickListener = { _, _ -> }
    )
}

data class UnicornNavigatorItem(
    val icon: Int,
    val iconFocus: Int,
    val name: String
)

class UnicornNavigatorViewModel : ViewModel() {

    val iconList = mutableStateListOf(
        UnicornNavigatorItem(
            icon = R.drawable.ic_unicorn_navigation_home,
            iconFocus = R.drawable.ic_unicorn_navigation_home_focus,
            name = "首页"
        ),

        UnicornNavigatorItem(
            icon = R.drawable.ic_unicorn_navigation_market,
            iconFocus = R.drawable.ic_unicorn_navigation_market_focus,
            name = "商城"
        ),

        UnicornNavigatorItem(
            icon = R.drawable.ic_unicorn_navigation_store,
            iconFocus = R.drawable.ic_unicorn_navigation_store_focus,
            name = "门店"
        ),

        UnicornNavigatorItem(
            icon = R.drawable.ic_unicorn_navigation_shopping_cart,
            iconFocus = R.drawable.ic_unicorn_navigation_shopping_cart_focus,
            name = "购物车"
        ),

        UnicornNavigatorItem(
            icon = R.drawable.ic_unicorn_navigation_mine,
            iconFocus = R.drawable.ic_unicorn_navigation_mine_focus,
            name = "我的"
        ),
    )

    //逛店模式,可用值:ENTER,NONE,OPTIONAL
    var storeVisitMode = mutableStateOf("")

    val currentIndex = mutableIntStateOf(0)

    fun updateCurrentIndex(@IntRange(from = 0L, to = 4L) index: Int) {
        if (index in 0..iconList.lastIndex && index != currentIndex.intValue) {
            this.currentIndex.intValue = index
        }
    }

    val clickCount = mutableIntStateOf(0)

    fun increaseCount() {
        clickCount.intValue++
    }

    fun resetCount() {
        clickCount.intValue = 0
    }

}