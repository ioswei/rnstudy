package com.sisyphe.market.activity

import android.os.Bundle
import android.util.Log
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.CacheWrapResponse
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.SearchViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.king.ultraswiperefresh.NestedScrollMode
import com.king.ultraswiperefresh.UltraSwipeRefresh
import com.king.ultraswiperefresh.rememberUltraSwipeRefreshState
import com.lego.basic.LegoToast
import com.lego.basic.LegoToastContentComponent
import com.lego.basic.ToastValue
import com.lego.basic.rememberLegoToastState
import com.lego.basic.shiftShadow
import com.lego.design.Lego
import com.lego.design.lego_design_color_background_gray_2
import com.lego.design.lego_design_color_background_white
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_error
import com.lego.design.lego_design_color_text_icon_success
import com.lego.design.lego_design_shadow_s_ongray
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.event.RefreshShoppingCartCountEvent
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarDarkModeFullScreen
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.viewTrack
import com.sisyphe.gaea.pojo.request.SearchShadingRequest
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.market.children.ChildrenBookBanner
import com.sisyphe.market.children.ChildrenBookCategoryTabContent
import com.sisyphe.market.children.ChildrenBookHeader
import com.sisyphe.market.children.ChildrenBookTileContent
import com.sisyphe.market.children.ChildrenBookTopBar
import com.sisyphe.market.children.ChildrenFeedContent
import com.sisyphe.market.viewModel.ChildrenBookViewModel
import com.sisyphe.mobile.R
import com.sisyphe.mobile.view.SisypheRefreshComponent
import com.sisyphe.read.event.AddShoppingCartSuccessEvent
import com.sisyphe.scan.dialog.ScanISBNBottomSheetDialog
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

/**
 * 童书馆
 */
@Route(path = Router.ActivityScope.CHILDREN_BOOK_ACTIVITY, name = "童书馆")
@AndroidEntryPoint
class ChildrenBookActivity : AppCompatActivity() {

    private val childrenBookViewModel: ChildrenBookViewModel by viewModels()
    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()
    private val searchViewModel: SearchViewModel by viewModels()
    private val productViewModel: ProductViewModel by viewModels()

    @Autowired(name = Glue.productDetailDialog)
    lateinit var productDetailDialogGlue: IProductDetailDialogGlue

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)

        setStatusBarColor(android.R.color.transparent)

        setContent {
            val actionBarAlpha by remember { childrenBookViewModel.actionBarAlpha }
            if (.5f < actionBarAlpha) {
                statusBarLightModeFullScreen()
            } else {
                val topConfigEntity by remember { childrenBookViewModel.topConfigEntity }
                when (topConfigEntity?.fontColor) {
                    1 -> {
                        statusBarDarkModeFullScreen()
                    }

                    2 -> {
                        statusBarLightModeFullScreen()
                    }

                    else -> {
                        statusBarLightModeFullScreen()
                    }
                }
            }

            MaterialTheme {
                val indicatorScrollOffset by remember { childrenBookViewModel.indicatorScrollOffset }
                val density = LocalDensity.current
                val isToastVisible by remember { childrenBookViewModel.isToastVisible }
                val isAddShoppingCartSuccess by remember { childrenBookViewModel.isAddShoppingCartSuccess }
                val legoToastState = rememberLegoToastState(initialValue = ToastValue.GONE)
                val statusBarHeight = with(density) { WindowInsets.statusBars.getTop(density).toDp() }

                LegoToast(
                    toastContent = {
                        LegoToastContentComponent(
                            prefix = {
                                Icon(
                                    imageVector = if (isAddShoppingCartSuccess) Lego.Filled.CheckCircle() else Lego.Filled.CloseCircle(),
                                    contentDescription = null,
                                    tint = if (isAddShoppingCartSuccess) lego_design_color_text_icon_success else lego_design_color_text_icon_error,
                                )
                            },
                            context = if (isAddShoppingCartSuccess) "加入购物车成功" else "加入购物车失败"
                        )
                    },
                    toastState = legoToastState,
                    modifier = Modifier
                        .padding(top = statusBarHeight + 44.dp + 12.dp)
                ) {
                    ChildrenBookScreenScaffold(
                        topBar = {
                            ChildrenBookTopBar {
                                finish()
                            }
                        },
                        header = {
                            ChildrenBookHeader {
                                ScanISBNBottomSheetDialog().showNow(supportFragmentManager, ScanISBNBottomSheetDialog::class.simpleName)
                            }
//                            Spacer(modifier = Modifier.height(with(density) { indicatorScrollOffset.toDp() }))
                            ChildrenBookBanner()
                            ChildrenBookTileContent()
                            ChildrenBookCategoryTabContent()
                        },
                    ) {
                        ChildrenFeedContent {
//                            productDetailDialogGlue.glue(
//                                dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
//                                spuCode = it.spuCode,
//                                fm = supportFragmentManager,
//                                sourceName = "童书馆"
//                            ) {
//                                setSpuCode(it.spuCode)
//                                setProductViewModel(productViewModel)
//                                setShoppingCartViewModel(shoppingCartViewModel)
//                                setIsGift(false)
//
//                                setOnAddShoppingCartListener { aBoolean, count ->
//                                    if (aBoolean) {
//                                        EventBus.getDefault().post(RefreshShoppingCartCountEvent(count))
//                                    }
//
//                                    childrenBookViewModel.isAddShoppingCartSuccess.value = aBoolean
//                                    childrenBookViewModel.isToastVisible.value = aBoolean
//                                }
//                            }

                            GaugeSelectorDialog().open(
                                supportFragmentManager,
                                spuCode = it.spuCode,
                                usageChannel = "CART",
                                onAddShoppingCartListener = object :
                                    OnAddShoppingCartListenerCallback {
                                    override fun onAddShoppingCartListener(
                                        isSuccess: Boolean,
                                        count: Int
                                    ) {
                                        if(isSuccess){
                                            EventBus.getDefault().post(RefreshShoppingCartCountEvent(count))
                                        }
                                        childrenBookViewModel.isAddShoppingCartSuccess.value = isSuccess
                                        childrenBookViewModel.isToastVisible.value = isSuccess
                                    }
                                }
                            )

                        }
                    }
                }

                LaunchedEffect(isToastVisible) {
                    if (isToastVisible) {
                        legoToastState.show()

                        launch {
                            delay(1500L)
                            childrenBookViewModel.isToastVisible.value = false
                        }
                    }
                }
            }
        }

        viewTrack {
            buildJsonObject {
                put("Page", "童书馆")
            }
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        childrenBookViewModel.getChildrenBookIndexForCompose()

        if (LoginJumpUtils.isLoginJump(this, false)) {
            shoppingCartViewModel.getShoppingCartNumber().observe(this) { response ->
                when (response) {
                    is RemoteWrapResponse.Error -> {}
                    is RemoteWrapResponse.Success -> {
                        response.response?.data?.apply {
                            childrenBookViewModel.shoppingCartNumber.value = this
                        }
                    }
                }
            }
        }

        searchViewModel.getShadingByChannel(SearchShadingRequest(searchShadingChannel = "3")).observe(this) { response ->
            when (response) {
                is CacheWrapResponse.Error -> {}
                is CacheWrapResponse.Cache -> {
                    response.cacheResponse?.data?.apply {
                        childrenBookViewModel.insertRecommendWordList(this)
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(any: Any) {
        when (any) {
            is RefreshShoppingCartCountEvent -> {
                childrenBookViewModel.shoppingCartNumber.value = any.shoppingCartCount
            }

            is AddShoppingCartSuccessEvent -> {
                childrenBookViewModel.shoppingCartNumber.value = any.number
            }
        }
    }
}

/**
 * 脚手架
 */
@Composable
private fun ChildrenBookScreenScaffold(
    modifier: Modifier = Modifier,
    childrenBookViewModel: ChildrenBookViewModel = viewModel(),
    topBar: @Composable BoxScope.() -> Unit = {},
    header: @Composable ColumnScope.() -> Unit = {},
    feedContent: @Composable () -> Unit = {},
) {
    childrenBookViewModel.getChildrenBookIndexTag.observeAsState()

    val isShowDefault by remember { childrenBookViewModel.isShowDefault }

    Box(modifier = modifier.fillMaxSize()) {
        val scrollState = rememberScrollState()
        val nestedScrollConnection = remember {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    val deltaY = available.y

                    return if (deltaY < 0) {
                        val consumedY = scrollState.dispatchRawDelta(-deltaY)
                        Offset(0f, -consumedY)
                    } else {
                        Offset.Zero
                    }
                }

                override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                    val deltaY = available.y

                    return if (deltaY > 0) {
                        val consumedY = scrollState.dispatchRawDelta(deltaY)
                        Offset(0f, -consumedY)
                    } else {
                        Offset.Zero
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .zIndex(.1f)
        ) {
            topBar()
        }

        if (isShowDefault) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color = Color.White)
                    .zIndex(1f)
            ) {
                Image(
                    painter = painterResource(R.mipmap.ic_children_book_default),
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        val topConfigEntity by remember { childrenBookViewModel.topConfigEntity }
        val refreshLayoutState = rememberUltraSwipeRefreshState()
        val inRefreshing by remember { childrenBookViewModel.inRefreshing }

        UltraSwipeRefresh(
            state = refreshLayoutState,
            onRefresh = {
                childrenBookViewModel.inRefreshing.value = true
                childrenBookViewModel.getChildrenBookIndexForCompose()
            },
            onLoadMore = {},
            headerMaxOffsetRate = 3f,
            headerIndicator = {
                Box(
                    contentAlignment = Alignment.BottomCenter,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(45.dp * 2.5f)
                ) {
                    SisypheRefreshComponent(
                        isDark = 1 == topConfigEntity?.fontColor,
                    )
                }
            },
            headerScrollMode = NestedScrollMode.FixedContent,
            footerScrollMode = NestedScrollMode.Translate,
            refreshEnabled = true,
            loadMoreEnabled = false,
            modifier = Modifier
                .fillMaxSize()
                .background(color = lego_design_color_background_gray_2)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(state = scrollState)
                    .nestedScroll(nestedScrollConnection)
            ) {
                val themeColor by remember { childrenBookViewModel.themeColor }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(color = themeColor)
                ) {
                    header()
                }

                val configuration = LocalConfiguration.current
                val density = LocalDensity.current
                val statusBarHeight = with(density) { WindowInsets.statusBars.getTop(density).toDp() }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(
                            height = if (3.0 > density.density) {
                                configuration.screenHeightDp.dp - (statusBarHeight + 44.dp)
                            } else {
                                configuration.screenHeightDp.dp - (statusBarHeight + 44.dp) + 2.5.dp * density.density
                            }
                        )
                ) {
                    feedContent()
                }
            }
        }

        LaunchedEffect(inRefreshing) {
            refreshLayoutState.isRefreshing = inRefreshing
        }

        LaunchedEffect(refreshLayoutState.headerState) {
            Log.d("TAG", "headerState: ${refreshLayoutState.headerState}")
            childrenBookViewModel.refreshState.value = refreshLayoutState.headerState
//            childrenBookViewModel.indicatorScrollOffset.value = refreshLayoutState.indicatorOffset
//            childrenBookViewModel.indicatorScrollOffsetScale.value = (refreshLayoutState.indicatorOffset / 550f).coerceIn(0f, .4f)
        }

        val isStick by remember { childrenBookViewModel.isStick }

        AnimatedVisibility(
            visible = isStick,
            enter = fadeIn() + slideInVertically { it },
            exit = slideOutVertically { it * 2 } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
        ) {
            IconButton(
                onClick = {
                    childrenBookViewModel.isScrollToTop.value = true
                },
                modifier = Modifier
                    .padding(end = 24.dp, bottom = 48.dp)
                    .size(40.dp)
                    .shiftShadow(cornersRadius = 20.dp, attribute = lego_design_shadow_s_ongray)
                    .border(
                        width = 1.dp,
                        color = lego_design_color_line_gray_2,
                        shape = CircleShape
                    )
                    .background(color = lego_design_color_background_white, shape = CircleShape)
                    .clip(CircleShape)
            ) {
                Icon(
                    imageVector = Lego.Default.ToUp(),
                    contentDescription = null,
                    tint = lego_design_color_text_icon_black_3,
                    modifier = Modifier
                        .size(24.dp)
                )
            }
        }

        LaunchedEffect(scrollState.value) {
            childrenBookViewModel.updateScrollOffset(scrollState.value)
        }

        /* 滚动到吸顶 */
        val isScrollToStick by remember { childrenBookViewModel.isScrollToStick }
        val offsetTop by remember { childrenBookViewModel.offsetTop }
        val initOffsetTop by remember { childrenBookViewModel.initOffsetTop }

        LaunchedEffect(isScrollToStick) {
            if (isScrollToStick) {
                try {
                    scrollState.animateScrollTo(initOffsetTop.toInt(), animationSpec = tween(durationMillis = 500))
                } catch (ignore: CancellationException) {
                    /* 此处捕获异常是因为 compose 的滚动会被手指中断，此时该函数不会往下执行，导致 isScrollToStick 不会被重置为 false，就会导致吸顶失效 */
                } finally {
                    childrenBookViewModel.isScrollToStick.value = false
                    childrenBookViewModel.actionBarAlpha.value = 1f
                }
            }
        }

        /* 滚动到顶部 */
        val isScrollToTop by remember { childrenBookViewModel.isScrollToTop }
        LaunchedEffect(isScrollToTop) {
            if (isScrollToTop) {
                try {
                    scrollState.animateScrollTo(0, animationSpec = tween(durationMillis = 500))
                } catch (ignore: CancellationException) {
                } finally {
                    childrenBookViewModel.isScrollToTop.value = false
                }
            }
        }
    }
}