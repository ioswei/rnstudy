package com.sisyphe.mobile.activity

import android.os.Bundle
import android.util.Log
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.CategoryViewModel
import com.lego.LegoDialogBox
import com.lego.LegoSkeleton
import com.lego.LegoTabBar
import com.lego.TabBarType
import com.lego.basic.LegoText
import com.lego.basic.dpToPx
import com.lego.basic.pxToDp
import com.lego.design.Lego
import com.lego.design.lego_design_color_line_brand_primary
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_label_06_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.rememberLegoDialogBoxState
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.jump.HeavySelectTab
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.utils.VibratorUtils
import com.sisyphe.mobile.component.HeavyCalendarComponent
import com.sisyphe.mobile.view.ComingSoonDetailsView
import com.sisyphe.mobile.view.ComingSoonDetailsViewModel
import com.sisyphe.mobile.view.ExclusiveSpecialComponent
import com.sisyphe.mobile.view.HeavyAggregateView
import com.sisyphe.mobile.view.HeavyHighValueView
import com.sisyphe.mobile.view.HighPopularComponent
import com.sisyphe.mobile.view.SelectedNewBooks
import com.sisyphe.mobile.view.SelectedNewBooksViewModel
import com.sisyphe.mobile.viewModel.HeavyAggregateModel
import com.sisyphe.mobile.viewModel.HeavyCalendarViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.getBlockbusterSubscriptions
import com.sisyphe.toolkit.px
import com.troy.Trojan
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay


/**
 * 重磅聚合页面
 */
@Route(path = Router.ActivityScope.heavyAggregateActivity, name = "重磅详情页面")
@AndroidEntryPoint
class HeavyAggregateActivity : AppCompatActivity() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    @Autowired(name = CommonConstant.BundleKey.SELECT_TAB)
    @JvmField
    var selectTab: HeavySelectTab = HeavySelectTab.Heavy

    @Autowired(name = CommonConstant.BundleKey.SELECT_TAB_SECOND)
    @JvmField
    var selectTabSecond: String? = null

    private val heavyAggregateViewModel: HeavyAggregateModel by viewModels()

    private val categoryViewModel: CategoryViewModel by viewModels()

    private val selectedNewBooksViewModel: SelectedNewBooksViewModel by viewModels()

    private val comingSoonDetailsViewModel: ComingSoonDetailsViewModel by viewModels()

    private val heavyCalendarViewModel: HeavyCalendarViewModel by viewModels()

    private var mTabBarList = mutableListOf(
        "重磅",
        "高值珍藏",
        "超高人气",
        "独家专享",
        "精选新书",
        "即将上架"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ARouter.getInstance().inject(this)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()

        selectedNewBooksViewModel.heavyDetailViewModel = heavyAggregateViewModel
        selectedNewBooksViewModel.heavyAggregateViewModel = heavyAggregateViewModel
        selectedNewBooksViewModel.categoryViewModel = categoryViewModel

        comingSoonDetailsViewModel.heavyDetailViewModel = heavyAggregateViewModel
        comingSoonDetailsViewModel.heavyAggregateViewModel = heavyAggregateViewModel
        comingSoonDetailsViewModel.categoryViewModel = categoryViewModel

        setContent {
            //选择位置
            val chooseIndex = remember {
                mutableIntStateOf(
                    when (selectTab) {
                        HeavySelectTab.Heavy -> 0
                        HeavySelectTab.HeightValue -> 1
                        HeavySelectTab.HighPopular -> 2
                        HeavySelectTab.ExclusiveSpecial -> 3
                        HeavySelectTab.NewBooks -> 4
                        HeavySelectTab.ComingSoon -> 5

                    }
                )
            }

            //tabBar标题栏数据
            val pagerState = rememberPagerState(initialPage = 0) {
                mTabBarList.size
            }

            Scaffold(
                topBar = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .background(Color.White),
                    ) {

                        Spacer(modifier = Modifier.width(lego_design_spacing_m))

                        Icon(
                            imageVector = Lego.Default.ArrowLeft(),
                            contentDescription = null,
                            modifier = Modifier
                                .size(24.dp)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    finish()
                                },
                            tint = lego_design_color_text_icon_black_1
                        )

                        Spacer(modifier = Modifier.width(lego_design_spacing_s))

                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .wrapContentWidth()
                                .weight(1f)
                                .padding(0.dp, 2.dp, 0.dp, 2.dp)
                        ) {
                            CustomTabBar(
                                chooseIndex = chooseIndex,
                                pagerState = pagerState,
                                mTabBarList = mTabBarList
                            ) { index ->
                                chooseIndex.intValue = index
                            }
                        }

                        // 震动
                        DisposableEffect(chooseIndex.intValue) {
                            onDispose {
                                VibratorUtils.vibrator(this@HeavyAggregateActivity, 50L, 10)
                            }
                        }

                        if (chooseIndex.intValue == 0) {
                            Column(
                                modifier = Modifier
                                    .wrapContentHeight()
                                    .wrapContentWidth()
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        if (LoginJumpUtils.isLoginJump(
                                                this@HeavyAggregateActivity,
                                                true
                                            )
                                        ) {
                                            ARouter
                                                .getInstance()
                                                .build(Router.ActivityScope.activityWebActivity)
                                                .withSerializable(
                                                    CommonConstant.BundleKey.COME_FROM_INFO,
                                                    CommonConstant.Scene.ACTIVITY_LINK
                                                )
                                                .withString(
                                                    CommonConstant.BundleKey.HYBRID_URL,
                                                    getBlockbusterSubscriptions()
                                                )
                                                .navigation()
                                        }
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Lego.Default.ActivitiesTime(),
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = lego_design_color_text_icon_black_3
                                )
                                LegoText(
                                    text = "我的订阅",
                                    attribute = lego_design_label_06_400,
                                    color = lego_design_color_text_icon_black_3
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(lego_design_spacing_m))
                    }
                },
            ) {
                heavyAggregateViewModel.tag.observeAsState()


                //左右架构
                HorizontalPager(
                    state = pagerState,
                    userScrollEnabled = true,
                    beyondViewportPageCount = mTabBarList.size,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = it.calculateTopPadding()),
                ) { pageIndex ->
                    when (pageIndex) {
                        0 -> {
                            //重磅详情
                            HeavyAggregateView()
                        }

                        1 -> {
                            //高值珍藏
                            HeavyHighValueView()
                        }

                        2 -> {
                            /* 超高人气 */
                            HighPopularComponent()
                        }

                        3 -> {
                            /* 独家专享 */
                            ExclusiveSpecialComponent()
                        }

                        4 -> {
                            //精选新书
                            SelectedNewBooks(selectTabSecond)
                        }

                        5 -> {
                            //即将出版
                            ComingSoonDetailsView(selectTabSecond)
                        }

                        else -> {}
                    }
                }

                val hasGetData by remember {
                    heavyAggregateViewModel.hasGetData
                }

                //首次收到数据回调,骨架屏屏幕显示
                if (!hasGetData) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        LegoSkeleton(modifier = Modifier.fillMaxSize())
                    }
                }
            }

            val heavyCalendarVisible by remember { heavyCalendarViewModel.heavyCalendarVisible }

            if (heavyCalendarVisible) {
                LegoDialogBox(
                    state = rememberLegoDialogBoxState(
                        visible = true,
                        dismissOnBackPress = false,
                        dismissOnClickOutside = true
                    )
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        HeavyCalendarComponent(
                            modifier = Modifier
                                .padding(horizontal = lego_design_spacing_m)
                                .fillMaxWidth()
                                .aspectRatio(358f / 540f)
                                .background(color = Color.White, shape = RoundedCornerShape(12.dp))
                                .align(Alignment.Center),
                            onDismissClickBlock = {
                                heavyAggregateViewModel.isShowingCalendar.value = false
                            }
                        ) {
                            it.extraData.value?.let { releaseData ->
                                heavyAggregateViewModel.setCalendarData(
                                    HeavyAggregateModel.ClickCalendarData(
                                        releaseDate = releaseData.releaseDate,
                                        calendarId = releaseData.releaseCalendarId
                                    )
                                )
                            }
                            trojan.debug("heavyCalendar: $it")
                        }

                        val isClickEmptyCalendar by remember { heavyCalendarViewModel.isClickEmptyCalendar }

                        AnimatedVisibility(
                            modifier = Modifier.align(Alignment.TopCenter),
                            visible = isClickEmptyCalendar,
                            enter = slideInVertically(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            ) { fullHeight ->
                                -fullHeight
                            },
                            exit = slideOutVertically(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            ) { fullHeight ->
                                -fullHeight * 2
                            }
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = lego_design_spacing_m)
                                    .height(36.dp)
                                    .background(color = Color.White, shape = CircleShape)
                                    .padding(
                                        start = lego_design_spacing_xs,
                                        end = lego_design_spacing_m
                                    )
                                    .padding(vertical = lego_design_spacing_xs)
                                    .align(Alignment.Center),
                            ) {
                                Row(modifier = Modifier.align(Alignment.Center)) {
                                    Icon(
                                        imageVector = Lego.Filled.Info(),
                                        contentDescription = null,
                                        tint = lego_design_color_text_icon_brand_primary,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .align(Alignment.CenterVertically)
                                    )

                                    Spacer(modifier = Modifier.width(lego_design_spacing_xs))

                                    LegoText(
                                        text = "当日暂无重磅发售哦～",
                                        attribute = lego_design_label_02_400,
                                        color = lego_design_color_text_icon_black_1,
                                        modifier = Modifier.align(Alignment.CenterVertically)
                                    )
                                }
                            }
                        }

                        LaunchedEffect(key1 = isClickEmptyCalendar) {
                            if (isClickEmptyCalendar) {
                                delay(1500)
                                heavyCalendarViewModel.closeToast()
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        heavyAggregateViewModel.doGetHeavyDetailCategoryListForCompose()
    }
}

class HeavyAggregateUIState {
    var scrollProgress by mutableFloatStateOf(0f)
    var chooseIndex by mutableIntStateOf(0)
    var isClickChooseIndex = true
    val nextIndex: Int
        get() {
            return if (scrollProgress > 0) chooseIndex + 1 else chooseIndex - 1
        }
}

@Composable
fun CustomTabBar(
    chooseIndex: MutableState<Int>,
    mTabBarList: MutableList<String>,
    pagerState: PagerState? = null,
    itemClick: (clickPosition: Int) -> Unit = { _ -> }
) {
    val uiState by remember { mutableStateOf(HeavyAggregateUIState()) }
    var currentViewWidth by remember { mutableFloatStateOf(0f) }
    var currentViewLeft by remember { mutableFloatStateOf(0f) }
    uiState.chooseIndex = chooseIndex.value
    pagerState?.let {
        DisposableEffect(pagerState.currentPageOffsetFraction) {
            onDispose {
                chooseIndex.value = pagerState.currentPage
                uiState.scrollProgress = pagerState.currentPageOffsetFraction
            }
        }
        //tabBar 点击事件
        LaunchedEffect(chooseIndex.value) {
            pagerState.scrollToPage(chooseIndex.value)
            itemClick.invoke(chooseIndex.value)
            Log.e("TAG", "value: ")
        }
    }

    LegoTabBar(
        chooseIndex = chooseIndex,
        tabBarList = mTabBarList,
        startPadding = 0.dp,
        tabBarType = TabBarType.LEVEL_CUSTOM,
        itemClick = {},
        indicator = {
            val indicatorWidth = 12.dp.dpToPx()
            val itemHeight = 2.dp.dpToPx()

            //当前选择的position
            var tabPosition = it[chooseIndex.value]
            val itemConner = 3.dp.dpToPx()
            //按钮x的位置
            var left = tabPosition.left.dpToPx()
            var right = tabPosition.right.dpToPx()
            var width: Float
            val canvasPaddingStart = (right - left) / 2 - indicatorWidth / 2
            val offset = Offset(left, 0f)

            //记录动画效果-点击
            val paddingStartClick by animateOffsetAsState(
                targetValue = offset,
                animationSpec = offsetDefaultSpring(),
                label = ""
            )

            //记录动画效果-滚动
            var paddingStartScroll by remember { mutableFloatStateOf(left) }
            DisposableEffect(key1 = uiState.scrollProgress, key2 = currentViewWidth) {
                onDispose {
                    uiState.isClickChooseIndex = false
                    tabPosition = it[chooseIndex.value]
                    left = tabPosition.left.value.px()
                    right = tabPosition.right.value.px()
                    width = tabPosition.width.value.px()
                    paddingStartScroll = if (uiState.scrollProgress == 0f) {
                        /* 处理临界值，当临界的时候left、width这些指有偏差，所以使用currentViewLeft、currentViewWidth自己测量的值 */
                        (currentViewLeft + (currentViewWidth * uiState.scrollProgress))
                    } else {
                        (left + (width * uiState.scrollProgress))
                    }
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = canvasPaddingStart
                            .toInt()
                            .pxToDp(), top = 34.dp
                    )
            ) {
                //绘制圆矩形
                drawRoundRect(
                    color = lego_design_color_line_brand_primary,
                    topLeft = if (uiState.isClickChooseIndex) paddingStartClick else Offset(
                        paddingStartScroll,
                        0f
                    ),
                    size = Size(indicatorWidth, itemHeight),
                    cornerRadius = CornerRadius(itemConner, itemConner)
                )
            }
        }
    ) {
        val interactionSource = remember { MutableInteractionSource() }
        mTabBarList.forEachIndexed { index, title ->
            Box(
                modifier = Modifier
                    .onGloballyPositioned { coordinates ->
                        if (index == chooseIndex.value) {
                            currentViewLeft = coordinates.positionInParent().x
                            currentViewWidth = coordinates.size.width.toFloat()
                        }
                    }
                    .wrapContentWidth()
                    .height(40.dp)
                    .padding(
                        start = 8.dp,
                        end = 8.dp,
                    ),
                contentAlignment = Alignment.Center // 在Box中居中内容
            ) {
                Text(
                    text = title,
                    modifier = Modifier
                        .wrapContentWidth()
                        .background(Color.Transparent)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null, // 不显示点击效果
                        ) {
                            uiState.isClickChooseIndex = true
                            itemClick.invoke(index)
                        },
                    color = if (chooseIndex.value == index) {
                        lego_design_color_text_icon_black_1
                    } else {
                        lego_design_color_text_icon_black_3
                    },
                    textAlign = TextAlign.Center,
                    fontSize = getIndexSize(index, chooseIndex.value, 16f, 20f, uiState).sp,
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight(
                        getIndexSize(
                            index,
                            chooseIndex.value,
                            400f,
                            500f,
                            uiState
                        ).toInt()
                    ),
                    lineHeight = getIndexSize(index, chooseIndex.value, 22f, 28f, uiState).sp,
                )
            }
        }
    }
}

private fun getIndexSize(
    index: Int,
    currentIndex: Int,
    normalSize: Float,
    bigSize: Float,
    uiState: HeavyAggregateUIState
): Float {
    // 例子：uiState.scrollProgress: 从0->0.5（chooseIndex.value：0切换1）-0.5->0
    val changeSize = bigSize - normalSize
    return when (index) {
        currentIndex -> {
            if (uiState.scrollProgress > 0) {
                (normalSize + (changeSize * (1f - uiState.scrollProgress)))
            } else {
                (normalSize + (changeSize * (1f + uiState.scrollProgress)))
            }
        }

        uiState.nextIndex -> {
            if (uiState.scrollProgress > 0) {
                (normalSize + (changeSize * uiState.scrollProgress))
            } else {
                (normalSize + (changeSize - (changeSize * (1f + uiState.scrollProgress))))
            }
        }

        else -> {
            normalSize
        }
    }
}

//指示器动画时长
private fun offsetDefaultSpring(): AnimationSpec<Offset> = tween(
    //滚动时间
    durationMillis = 250,
    easing = FastOutSlowInEasing
)