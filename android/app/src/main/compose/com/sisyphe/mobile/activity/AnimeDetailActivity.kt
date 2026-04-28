package com.sisyphe.mobile.activity

import android.app.Application
import android.os.Bundle
import android.view.ViewGroup
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidthIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.AnimeViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.lego.basic.LegoText
import com.lego.basic.dpToPx
import com.lego.design.Lego
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_white_1
import com.lego.design.lego_design_label_04_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_title_02_500
import com.sisyphe.blur.widget.DynamicBlurView
import com.sisyphe.framework.LoginJumpUtils

import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarDarkModeFullScreen
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.view.blur.BlurAlgorithm2FastBlur
import com.sisyphe.gaea.pojo.request.AnimDetailRequest
import com.sisyphe.gaea.pojo.request.SearchShadingRequest
import com.sisyphe.mobile.component.AnimeBodyComponent
import com.sisyphe.mobile.component.FeedViewModel
import com.sisyphe.mobile.component.FirstScreenViewModel
import com.sisyphe.mobile.component.SearchLocalViewModel
import com.sisyphe.scan.dialog.ScanISBNBottomSheetDialog
import com.sisyphe.framework.trackLambda
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@Route(path = Router.ActivityScope.animeDetailActivity, name = "动漫馆首页")
@AndroidEntryPoint
class AnimeDetailActivity : AppCompatActivity() {

    private val firstScreenViewModel: FirstScreenViewModel by viewModels()
    private val feedViewModel: FeedViewModel by viewModels()
    private val shoppingCartViewModel: ShoppingCartLocalViewModel by viewModels()
    private val searchLocalViewModel: SearchLocalViewModel by viewModels()
    private val animeLocalViewModel: AnimeLocalViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setStatusBarColor(android.R.color.transparent)
        statusBarDarkModeFullScreen()

        trackLambda("ACGNStorePageView")

        setContent {
            MaterialTheme {
                val statusBarHeight = WindowInsets.systemBars.asPaddingValues().calculateTopPadding()
                val lazyGridState = rememberLazyGridState()
                val coroutineScope = rememberCoroutineScope()

                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    TopBar(activity = this@AnimeDetailActivity, statusBarHeight = statusBarHeight)
                    AnimeBodyComponent(modifier = Modifier.fillMaxSize(), lazyGridState = lazyGridState) {
                        ScanISBNBottomSheetDialog().showNow(supportFragmentManager, ScanISBNBottomSheetDialog::class.simpleName)
                    }

                    val scrollIndex by remember { animeLocalViewModel.scrollIndex }

                    AnimatedVisibility(
                        visible = 0 < scrollIndex,
                        modifier = Modifier
                            .padding(end = 24.dp, bottom = 24.dp)
                            .size(40.dp)
                            .align(Alignment.BottomEnd),
                        enter = slideInVertically(initialOffsetY = { height ->
                            height * 2
                        }),
                        exit = slideOutVertically { height ->
                            height * 2
                        }
                    ) {
                        Box(
                            modifier = Modifier
                                .background(color = Color.White, shape = CircleShape)
                                .border(width = 1.dp, color = lego_design_color_line_gray_2, shape = CircleShape)
                                .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                                    coroutineScope.launch {
                                        lazyGridState.animateScrollToItem(0)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Lego.Default.ToUp(),
                                contentDescription = null,
                                tint = lego_design_color_text_icon_black_3
                            )
                        }
                    }
                }
            }
        }

    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        firstScreenViewModel.doGetAnimeDetailForCompose()
        feedViewModel.updateRequesting(true)
        feedViewModel.doGetAnimeFeedListForCompose(AnimDetailRequest(1))
        searchLocalViewModel.getShadingByChannelForCompose(SearchShadingRequest(searchShadingChannel = "6"))

        if (LoginJumpUtils.isLoginJump(this, false)) {
            shoppingCartViewModel.getShoppingCartNumberForCompose()
        }
    }

}

@Composable
private fun TopBar(
    activity: AnimeDetailActivity,
    statusBarHeight: Dp,
    animeLocalViewModel: AnimeLocalViewModel = viewModel(),
    firstScreenViewModel: FirstScreenViewModel = viewModel(),
    searchLocalViewModel: SearchLocalViewModel = viewModel(),
    shoppingCartLocalViewModel: ShoppingCartLocalViewModel = viewModel(),
) {
    /* 最大滚动阈值，用于渐变状态栏 */
    val maxScrollableHeight = 40.dp.dpToPx()
    /* 最大滚动阈值，用于渐变搜索框和搜索按钮 */
    val scrollOffset by remember { animeLocalViewModel.scrollOffset }
    var percent by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(key1 = scrollOffset) {
        percent = (scrollOffset / maxScrollableHeight).coerceIn(0f..1f)

        if (percent in 0.0f..0.5f) {
            activity.setStatusBarColor(android.R.color.transparent)
            activity.statusBarDarkModeFullScreen()
        } else {
            activity.setStatusBarColor(android.R.color.transparent)
            activity.statusBarLightModeFullScreen()
        }
    }

    val contrastColor by animateColorAsState(
        targetValue = if (1f == percent) Color.Black else lego_design_color_text_icon_white_1,
        label = "",
        animationSpec = tween(durationMillis = 150, easing = FastOutLinearInEasing)
    )

    shoppingCartLocalViewModel.shoppingCartNumberTag.observeAsState()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(statusBarHeight + 44.dp)
            .zIndex(1f)
            .background(color = Color.White.copy(alpha = if (percent in 0f..0.9f) percent else 0.9f)),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = lego_design_spacing_m)
                .fillMaxWidth()
                .height(44.dp),
        ) {
            Icon(
                imageVector = Lego.Default.ArrowLeft(),
                contentDescription = null,
                tint = contrastColor,
                modifier = Modifier
                    .width(24.dp)
                    .aspectRatio(1f)
                    .clickable {
                        activity.finish()
                    }
                    .align(Alignment.CenterStart)
            )

            LegoText(
                text = "动漫馆",
                modifier = Modifier.align(Alignment.Center),
                attribute = lego_design_title_02_500,
                color = contrastColor
            )

            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .align(Alignment.CenterEnd),
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Lego.Default.Search(),
                    contentDescription = null,
                    tint = contrastColor,
                    modifier = Modifier
                        .width(24.dp)
                        .aspectRatio(1f)
                        .align(Alignment.CenterVertically)
                        .alpha(percent)
                        .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                            val currentWheel by searchLocalViewModel.currentWheel
                            ARouter
                                .getInstance()
                                .build(Router.ActivityScope.searchChildrenActivity)
                                .withString(CommonConstant.BundleKey.SEARCH_SHADING, currentWheel)
                                .withString(CommonConstant.BundleKey.SOURCE_FROM_ROUTER, Router.ActivityScope.animeDetailActivity)
                                .withString(CommonConstant.BundleKey.SOURCE_FROM, "动漫馆页")
                                .navigation()
                        }
                )
                Spacer(modifier = Modifier.width(lego_design_spacing_m))

                val shoppingCartNumber by remember { shoppingCartLocalViewModel.shoppingCartNumber }

                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .aspectRatio(1f)
                        .align(Alignment.CenterVertically)
                        .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                            ARouter
                                .getInstance()
                                .build(Router.ActivityScope.shoppingCart)
                                .navigation()
                        }
                ) {
                    Icon(
                        imageVector = Lego.Default.ShoppingCart(),
                        contentDescription = null,
                        tint = contrastColor,
                        modifier = Modifier
                            .fillMaxSize()
                    )

                    if (0 < shoppingCartNumber) {
                        LegoText(
                            text = if (shoppingCartNumber in 1..99) "$shoppingCartNumber" else "99+",
                            attribute = lego_design_label_04_400,
                            color = lego_design_color_text_icon_white_1,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .requiredWidthIn(min = lego_design_spacing_m)
                                .height(lego_design_spacing_m)
                                .offset(x = 16.dp, y = (-8).dp)
                                .background(color = Color.Red, shape = RoundedCornerShape(8.dp))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BlurCompose(height: Dp) {
    val view = LocalView.current
    AndroidView(
        modifier = Modifier
            .fillMaxWidth()
            .height(height),
        factory = { context ->
            DynamicBlurView(context).apply {
                setBlurEnabled(true)
                setBlurRadius(20f)
                setupWith(view as ViewGroup, BlurAlgorithm2FastBlur())
            }
        }
    )
}

internal class AnimeLocalViewModel(application: Application) : AnimeViewModel(application) {

    val scrollOffset = mutableIntStateOf(0)

    fun updateScrollOffset(scrollOffset: Int) {
        this.scrollOffset.intValue = scrollOffset
    }

    val scrollIndex = mutableIntStateOf(0)

    fun updateScrollIndex(scrollIndex: Int) {
        this.scrollIndex.intValue = scrollIndex
    }

    var isLoading = mutableStateOf(true)

    fun toggleLoadingStatus(isLoading: Boolean) {
        if (this.isLoading.value == isLoading) {
            this.isLoading.value = isLoading
        }
    }
}

internal class ShoppingCartLocalViewModel(application: Application) : ShoppingCartViewModel(application) {

    val shoppingCartNumberTag = MediatorLiveData<Unit>().apply {
        addSource(getShoppingCartNumberOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}

                is RemoteWrapResponse.Success -> {
                    response.response?.data?.let {
                        updateShoppingCartNumber(it.toInt())
                    }
                }
            }
        }
    }

    val shoppingCartNumber = mutableIntStateOf(0)

    private fun updateShoppingCartNumber(shoppingCartNumber: Int) {
        this.shoppingCartNumber.intValue = shoppingCartNumber
    }
}