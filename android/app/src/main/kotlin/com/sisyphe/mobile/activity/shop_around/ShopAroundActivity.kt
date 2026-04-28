package com.sisyphe.mobile.activity.shop_around

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieAnimatable
import com.airbnb.lottie.compose.rememberLottieComposition
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.king.ultraswiperefresh.NestedScrollMode
import com.king.ultraswiperefresh.UltraSwipeRefresh
import com.king.ultraswiperefresh.rememberUltraSwipeRefreshState
import com.lego.basic.LegoImage
import com.lego.basic.LegoText
import com.lego.basic.shiftShadow
import com.lego.design.Lego
import com.lego.design.lego_design_color_line_white_3
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_label_01_400
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_label_04_400
import com.lego.design.lego_design_label_05_400
import com.lego.design.lego_design_shadow_s_onwhite
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_title_03_500
import com.lego.design.lego_design_title_serif_05_600
import com.lego.modifier.clickableNoInteraction
import com.poseidon.Poseidon
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.clickTrack
import com.sisyphe.framework.manager.LocationManage
import com.sisyphe.framework.setNavigatorBarColor
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarDarkModeFullScreen
import com.sisyphe.framework.viewTrack
import com.sisyphe.gaea.pojo.request.NearByShopRequest
import com.sisyphe.gaea.pojo.request.ShopAroundHomeRequest
import com.sisyphe.gaea.pojo.request.ShopAroundUninterestedRequest
import com.sisyphe.gaea.pojo.response.ShopAroundHomeResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.ai.view.AiBottomSheetCompose
import com.sisyphe.mobile.activity.shop_around.dialog.ShopAroundAutoIntoAlert
import com.sisyphe.mobile.activity.shop_around.view.ShopAroundChooseStoreCompose
import com.sisyphe.mobile.activity.shop_around.view.ShopAroundHeavyRecommendHead
import com.sisyphe.mobile.activity.shop_around.view.ShopAroundMainBanner
import com.sisyphe.mobile.activity.shop_around.view.ShopAroundMainFunction
import com.sisyphe.mobile.activity.shop_around.view.ShopAroundMainTopBar
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundHomeViewModel
import com.sisyphe.mobile.view.SisypheRefreshComponent
import com.sisyphe.read.utils.CalendarUtils
import com.sisyphe.scan.dialog.ScanISBNBottomSheetDialog
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * 逛店主页
 */
@AndroidEntryPoint
@Route(path = Router.ActivityScope.storeAroundActivity, name = "逛店主页")
class ShopAroundActivity : AppCompatActivity() {


    @Autowired(name = CommonConstant.BundleKey.SHOP_AROUND_LOCATION_DATA)
    @JvmField
    var aiLocationCity: LocationManage.AiLocationCity? = null

    @Autowired(name = CommonConstant.BundleKey.SHOP_AROUND_IS_AUTO_INTO)
    @JvmField
    var isAutoIntoShopAround: Boolean = true


    private var isShowStationCode = false


    private val shopAroundHomeViewModel: ShopAroundHomeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        overridePendingTransition(R.anim.shop_around_fade_in, android.R.anim.fade_out)

        statusBarDarkModeFullScreen()
        setStatusBarColor(android.R.color.transparent)
        setNavigatorBarColor(R.color.color_f5f5f5)
        ARouter.getInstance().inject(this)

        //如果当天
        val saveLastIntoTime = Poseidon.getLong(CommonConstant.SpKey.AUTO_INTO_SHOP_AROUND_DETAIL_TIME, 0)
        val isShowAutoAlert = Poseidon.getBoolean(CommonConstant.SpKey.IS_SHOW_AUTO_INTO_SHOP_AROUND_DETAIL_TIME_ALERT, true)
        if (isShowAutoAlert && isAutoIntoShopAround) {
            val nowTime = System.currentTimeMillis()
            val isSameDay = CalendarUtils.areTimestampsOnSameDay(saveLastIntoTime, nowTime)
            Log.d("storeAroundActivity", "isSameDay=$isSameDay")
            shopAroundHomeViewModel.isShowAutoIntoAlert.value = !isSameDay
        } else {
            shopAroundHomeViewModel.isShowAutoIntoAlert.value = false
        }

        aiLocationCity?.let {
            shopAroundHomeViewModel.locationCity = it
        }

        setContent {
            ShopAroundMainCompose()
        }
    }

    @Composable
    fun ShopAroundMainCompose(shopAroundHomeViewModel: ShopAroundHomeViewModel = viewModel()) {

        shopAroundHomeViewModel.doShopAroundHomePageListTag.observeAsState()
        shopAroundHomeViewModel.doGetNearbyStationListTag.observeAsState()
        //缓存ai_books_bg动画
        rememberLottieComposition(LottieCompositionSpec.Asset("AI_bg.json"))

        val isClickChooseStore = remember {
            shopAroundHomeViewModel.isClickChooseStore
        }

        val isShowWaitDialog = remember {
            shopAroundHomeViewModel.isShowWaitDialog
        }

        val isShowAutoIntoAlert = remember {
            shopAroundHomeViewModel.isShowAutoIntoAlert
        }

        val stationCode = remember {
            shopAroundHomeViewModel.stationCode
        }

        val refreshLayoutState = rememberUltraSwipeRefreshState()

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomCenter
        ) {

            val listState = rememberLazyListState()

            AccompanistBlur()

            Column(modifier = Modifier.padding(top = 44.dp)) {

                ShopAroundMainTopBar {
                    finish()
                }


                UltraSwipeRefresh(
                    state = refreshLayoutState,
                    onRefresh = {
                        isShowWaitDialog.value = true
                        shopAroundHomeViewModel.doShopAroundHomePageListForCompose(
                            ShopAroundHomeRequest(
                                stationCode = stationCode.value,
                                glongitude = aiLocationCity?.longitude.toString(),
                                glatitude = aiLocationCity?.latitude.toString(),
                            ),
                        )
                    },
                    onLoadMore = {},
                    headerIndicator = { SisypheRefreshComponent(isDark = true) },
                    footerIndicator = { SisypheRefreshComponent() },
                    headerScrollMode = NestedScrollMode.Translate,
                    footerScrollMode = NestedScrollMode.Translate,
                    refreshEnabled = true,
                    loadMoreEnabled = false,
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                    ) {

                        //Banner
                        item {
                            ShopAroundMainBanner(state = listState)
                        }

                        //重磅推荐  主推商品
                        item { HeavyShop() }

                        //独家专享 ai荐书，店内找书，扫码解书
                        item {
                            Exclusive()
                        }

                        //本店优惠
                        item { discountsShop() }

                        //其他item
                        item {
                            OtherFunction()
                        }
                    }
                }
            }

            //在店选书找书问AI
            ShopAskAi()

            //底部弹出BottomSheet
            AiBottomSheetCompose(isClickChooseStore) {
                ShopAroundChooseStoreCompose(isClickChooseStore)
            }


            //请求门店信息
            LaunchedEffect(Unit) {
                shopAroundHomeViewModel.doGetNearbyStationListForCompose(
                    NearByShopRequest(
                        glatitude = shopAroundHomeViewModel.locationCity.latitude,
                        glongitude = shopAroundHomeViewModel.locationCity.longitude
                    )
                )
            }

            //切换门店
            LaunchedEffect(stationCode.value) {
                if (stationCode.value.isNotBlank()) {
                    if (!isShowStationCode) {
                        viewTrack {
                            buildJsonObject {
                                put("Page", "逛店模式主页")
                                put("stationCode", stationCode.value)
                            }
                        }
                        isShowStationCode = true
                    }

                    isShowWaitDialog.value = true
                    shopAroundHomeViewModel.doShopAroundHomePageListForCompose(
                        ShopAroundHomeRequest(
                            stationCode = stationCode.value,
                            glongitude = aiLocationCity?.longitude.toString(),
                            glatitude = aiLocationCity?.latitude.toString(),
                        ),
                    )
                }
            }

            refreshLayoutState.isRefreshing = isShowWaitDialog.value
        }


        if (isShowAutoIntoAlert.value) {
            isShowAutoIntoAlert.value = false
            val system = System.currentTimeMillis()
            Poseidon.putLong(CommonConstant.SpKey.AUTO_INTO_SHOP_AROUND_DETAIL_TIME, system)
            ShopAroundAutoIntoAlert.showIfNotOpen(supportFragmentManager,
                object : ShopAroundAutoIntoAlert.OnClickListener {
                    override fun click() {
                    }
                }
            )
        }
    }

    @Composable
    fun AccompanistBlur() {
        Image(
            painter = painterResource(R.mipmap.shop_around_gs_bg), "页面高斯背景",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
    }

    /**
     * case memberCode =“会员码"
     * case rewardPoints =“积分"
     * case cards =“卡包"
     * case order ="订单"
     * case coupon =“优惠券
     * case logOn =“登录"
     * case flow =“物流 LOGISTICS"
     */
    @Composable
    fun OtherFunction(shopAroundHomeViewModel: ShopAroundHomeViewModel = viewModel()) {
        Box(
            modifier = Modifier
                .padding(
                    bottom = 108.dp, top = lego_design_spacing_s,
                    start = lego_design_spacing_m, end = lego_design_spacing_m
                )
                .height(180.dp)
        ) {
            ShopAroundMainFunction(supportFragmentManager, stationCode = shopAroundHomeViewModel.stationCode.value)
        }
    }

    /**
     * 独家专享
     */
    @Composable
    fun Exclusive() {

        Row(
            modifier = Modifier.padding(
                top = lego_design_spacing_s,
                start = lego_design_spacing_m,
                end = lego_design_spacing_m
            )
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xffFFF8D6), Color(0xffFFFDF5)),
                            start = Offset(0f, 0f),  // 渐变起点 (左上角)
                            end = Offset.Infinite  // 渐变终点 (无限延伸)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
            ) {
                Column(
                    modifier = Modifier
                        .clickableNoInteraction {

                            clickTrack {
                                buildJsonObject {
                                    put("Page", "逛店模式主页")
                                    put("Component", "逛店模式主页—独家推荐")
                                }
                            }

                            ARouter
                                .getInstance()
                                .build(Router.ActivityScope.shopAroundHeavyRecommendActivity)
                                .withInt(CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM, 1)
                                .withString(
                                    CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM_STATION_CODE,
                                    shopAroundHomeViewModel.stationCode.value
                                )
                                .navigation()
                        }
                        .padding(
                            start = lego_design_spacing_s,
                            end = lego_design_spacing_s,
                            top = lego_design_spacing_xs,
                            bottom = lego_design_spacing_xs
                        ), verticalArrangement = Arrangement.Center
                ) {
                    ExclusiveRecommendation()
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
            ) {
                aiRecommend()
            }
        }
    }


    /**
     * 独家专享
     */
    @SuppressLint("CoroutineCreationDuringComposition")
    @Composable
    fun ExclusiveRecommendation(shopAroundHomeViewModel: ShopAroundHomeViewModel = viewModel()) {
        val exclusiveRecommendList = remember {
            shopAroundHomeViewModel.exclusiveRecommendList
        }

        LegoText("独家专享", attribute = lego_design_title_03_500)

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            Row(
                modifier = Modifier
                    .fillMaxHeight(0.69f)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                if (exclusiveRecommendList.size >= 2) {
                    val backGround = remember {
                        exclusiveRecommendList[1].themeColor
                    }
                    val imgUrl = exclusiveRecommendList[1].appImageUrl
                    val scope = rememberCoroutineScope()
                    val type = exclusiveRecommendList[1].spuType
                    if (!(type == 1 || type == 4) && imgUrl.isNotBlank()) {
                        scope.launch {
                            val textureShader = TextureShader(application) {
                                Log.d("textureShader2", "color=$it")
                                backGround.value = it
                            }
                            textureShader.calculateThemeColor(imgUrl)
                        }
                    }

                    LegoImage(
                        model = imgUrl,
                        error = painterResource(
                            com.sisyphe.framework.R.mipmap.lib_framework_pld_product_article_corner
                        ),
                        placeholder = painterResource(
                            com.sisyphe.framework.R.mipmap.lib_framework_pld_product_article_corner
                        ),
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier
                            .fillMaxHeight()
                            .aspectRatio(2 / 3f)
                            .background(backGround.value)
                    )
                }

                if (exclusiveRecommendList.size >= 3) {

                    val backGround = remember {
                        exclusiveRecommendList[2].themeColor
                    }
                    val imgUrl = exclusiveRecommendList[2].appImageUrl
                    val scope = rememberCoroutineScope()
                    val type = exclusiveRecommendList[2].spuType
                    if (!(type == 1 || type == 4) && imgUrl.isNotBlank()) {
                        scope.launch {
                            val textureShader = TextureShader(application) {
                                backGround.value = it
                            }
                            textureShader.calculateThemeColor(imgUrl)
                        }
                    }
                    LegoImage(
                        model = imgUrl,
                        error = painterResource(
                            com.sisyphe.framework.R.mipmap.lib_framework_pld_product_article_corner
                        ),
                        placeholder = painterResource(
                            com.sisyphe.framework.R.mipmap.lib_framework_pld_product_article_corner
                        ),
                        modifier = Modifier
                            .fillMaxHeight()
                            .aspectRatio(2 / 3f)
                            .background(backGround.value),
                        contentScale = ContentScale.FillBounds,
                    )
                }
            }


            if (exclusiveRecommendList.size >= 1) {

                Box(
                    modifier = Modifier
                        .shiftShadow(attribute = lego_design_shadow_s_onwhite)
                        .fillMaxHeight(0.9f)
                        .aspectRatio(
                            2 / 3f
                        )
                ) {

                    val imgUrl = exclusiveRecommendList[0].appImageUrl
                    val backGround = remember {
                        exclusiveRecommendList[0].themeColor
                    }

                    val scope = rememberCoroutineScope()
                    val type = exclusiveRecommendList[0].spuType
                    if (!(type == 1 || type == 4) && imgUrl.isNotBlank()) {
                        scope.launch {
                            val textureShader = TextureShader(application) {
                                Log.d("textureShader", "color=$it")
                                backGround.value = it
                            }
                            textureShader.calculateThemeColor(imgUrl)
                        }
                    }

                    LegoImage(
                        model = imgUrl,
                        error = painterResource(
                            com.sisyphe.framework.R.mipmap.lib_framework_pld_product_article_corner
                        ),
                        placeholder = painterResource(
                            com.sisyphe.framework.R.mipmap.lib_framework_pld_product_article_corner
                        ),
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(backGround.value)
                    )
                }
            }
        }
    }


    /**
     * 重磅推荐和主推商品
     */
    @Composable
    fun HeavyShop(shopAroundHomeViewModel: ShopAroundHomeViewModel = viewModel()) {

        Row(
            modifier = Modifier.padding(
                top = lego_design_spacing_s,
                start = lego_design_spacing_m,
                end = lego_design_spacing_m
            )
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xffFFF9F5), Color(0xffFEE8D7)),
                            start = Offset(0f, 0f),  // 渐变起点 (左上角)
                            end = Offset.Infinite  // 渐变终点 (无限延伸)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .clickableNoInteraction {

                        clickTrack {
                            buildJsonObject {
                                put("Page", "逛店模式主页")
                                put("Component", "逛店模式主页—重磅推荐")
                            }
                        }

                        ARouter
                            .getInstance()
                            .build(Router.ActivityScope.shopAroundHeavyRecommendActivity)
                            .withString(
                                CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM_STATION_CODE,
                                shopAroundHomeViewModel.stationCode.value
                            )
                            .withInt(CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM, 0)
                            .navigation()
                    },
                contentAlignment = Alignment.TopStart
            ) {
                Column(
                    modifier = Modifier.padding(
                        start = lego_design_spacing_s,
                        end = lego_design_spacing_s,
                        top = lego_design_spacing_xs,
                        bottom = lego_design_spacing_xs
                    ),
                ) {
                    LegoText("重磅推荐", attribute = lego_design_title_03_500, color = Color(0xE6000000))
                    Spacer(modifier = Modifier.height(lego_design_spacing_xs))
                    ShopAroundHeavyRecommendHead(application)
                }
            }

            Spacer(modifier = Modifier.width(lego_design_spacing_s))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xffD6FFF7), Color(0xffF5FFFD)),
                            start = Offset(0f, 0f),  // 渐变起点 (左上角)
                            end = Offset.Infinite  // 渐变终点 (无限延伸)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.CenterStart
            ) {
                Column(modifier = Modifier
                    .fillMaxSize()
                    .clickableNoInteraction {

                        clickTrack {
                            buildJsonObject {
                                put("Page", "逛店模式主页")
                                put("Component", "逛店模式主页—主推商品")
                            }
                        }

                        ARouter
                            .getInstance()
                            .build(Router.ActivityScope.shopAroundHeavyRecommendActivity)
                            .withString(
                                CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM_STATION_CODE,
                                shopAroundHomeViewModel.stationCode.value
                            )
                            .withInt(CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM, 2)
                            .navigation()
                    }
                    .padding(
                        start = lego_design_spacing_s,
                        end = lego_design_spacing_s,
                        top = lego_design_spacing_xs,
                        bottom = lego_design_spacing_xs
                    )) {
                    LegoText("主推商品", attribute = lego_design_title_03_500, color = Color(0xE6000000))
                    Spacer(modifier = Modifier.height(6.dp))
                    MainCommodities()
                }
            }
        }
    }

    /**
     * 店内找书
     * 会员码
     * 扫码解书
     */
    @Composable
    fun aiRecommend(shopAroundHomeViewModel: ShopAroundHomeViewModel = viewModel()) {

        shopAroundHomeViewModel.getTagIsSelectedTag.observeAsState()

        val hasGetSelectedTagMutable = remember {
            shopAroundHomeViewModel.hasGetSelectedTagMutable

        }

        val context = LocalContext.current

        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.dp)
                    .weight(1f)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xffD3FFE2), Color(0xffFFEDED))
                        ), shape = RoundedCornerShape(8.dp)
                    )
                    .clickableNoInteraction {
                        if (shopAroundHomeViewModel.hasRequestData) {

                            clickTrack {
                                buildJsonObject {
                                    put("Page", "逛店模式主页")
                                    put("Component", "逛店模式主页—AI荐书")
                                }
                            }

                            if (LoginJumpUtils.isLoginJump(context = context, false)) {
                                shopAroundHomeViewModel.getTagIsSelectedForCompose(ShopAroundUninterestedRequest())
                            } else {
                                ARouter
                                    .getInstance()
                                    .build(Router.ActivityScope.shopAroundAiRecommendationActivity)
                                    .withString(
                                        CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM_STATION_CODE,
                                        shopAroundHomeViewModel.stationCode.value,
                                    )
                                    .withBoolean(
                                        CommonConstant.BundleKey.SHOP_AROUND_IS_NEED_SHOW_SETTING_PAGE,
                                        true
                                    )
                                    .navigation()
                            }
                        }
                    },
            ) {


                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxSize()
                ) {

//                    // 定义渐变颜色
//                    val gradientColors = listOf(
//                        Color(0xff0BAC44),
//                        Color(0xff0BAC44),
//                        Color(0xff0BAC44),
//                        Color(0xffE84241)
//                    )
//                    // 创建线性渐变
//                    val gradientBrush = Brush.linearGradient(
//                        colors = gradientColors
//                    )
                    Column(modifier = Modifier.padding(start = 12.dp)) {
//                        Text(
//                            "AI荐书",
//                            style = TextStyle(
//                                brush = gradientBrush,
//                                fontWeight = FontWeight.Bold
//                            ),
//                            fontSize = 14.sp,
//                        )

                        Image(
                            painter = painterResource(R.drawable.shop_around_ai_recommend_font),
                            "",
                            modifier = Modifier.height(20.dp)
                        )

                        LegoText(
                            "AI为你定制专属好书",
                            attribute = lego_design_label_04_400,
                            color = lego_design_color_text_icon_black_3
                        )
                    }


                    Image(
                        painter = painterResource(R.drawable.ic_ai_actionbar_logo),
                        "",
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .size(34.dp)
                    )

                }
            }

            Spacer(
                modifier = Modifier
                    .height(12.dp)
                    .background(Color.White)
            )

            Row {
                Box(
                    modifier = Modifier
                        .width(0.dp)
                        .weight(1f)
                        .aspectRatio(1f)
                        .background(Color(0x90ffffff), shape = RoundedCornerShape(8.dp))
                ) {
                    Image(
                        painter = painterResource(R.mipmap.shop_around_store_search_book),
                        "", modifier = Modifier.fillMaxSize()
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickableNoInteraction {

                                clickTrack {
                                    buildJsonObject {
                                        put("Page", "逛店模式主页")
                                        put("Component", "逛店模式主页—店内找书")
                                    }
                                }

                                ARouter
                                    .getInstance()
                                    .build(Router.ActivityScope.indoorMapSearchActivity)
                                    .withString(
                                        CommonConstant.BundleKey.STATION_CODE,
                                        shopAroundHomeViewModel.stationCode.value
                                    )
                                    .withString(
                                        CommonConstant.BundleKey.STATION_NAME,
                                        shopAroundHomeViewModel.stationName.value
                                    )
                                    .withBoolean(CommonConstant.BundleKey.CAN_SWITCH_STORE, false)
                                    .withBoolean(CommonConstant.BundleKey.ISFROMSHOPAROUND, true)
                                    .navigation()
                            },
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Icon(
                            imageVector = Lego.Default.Search(),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )

                        Spacer(modifier = Modifier.height(lego_design_spacing_xs))

                        LegoText(
                            "店内找书", attribute = lego_design_label_03_400, color = Color.White
                        )
                    }
                }

                Spacer(
                    modifier = Modifier
                        .width(12.dp)
                )

                Box(
                    modifier = Modifier
                        .width(0.dp)
                        .weight(1f)
                        .aspectRatio(1f)
                        .clickableNoInteraction {

                            clickTrack {
                                buildJsonObject {
                                    put("Page", "逛店模式主页")
                                    put("Component", "逛店模式主页—扫码解书")
                                }
                            }

                            val scanISBNBottomSheetDialog = ScanISBNBottomSheetDialog()
                            scanISBNBottomSheetDialog.setStationCode(stationCode = shopAroundHomeViewModel.stationCode.value)
                            scanISBNBottomSheetDialog.show(
                                supportFragmentManager, ScanISBNBottomSheetDialog::class.simpleName
                            )
                        }
                ) {

                    Image(painter = painterResource(R.drawable.shop_around_home_sweep_bg), "")

                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(R.drawable.shop_around_sweep),
                            "", modifier = Modifier.size(24.dp)
                        )

                        Spacer(modifier = Modifier.height(lego_design_spacing_xs))

                        LegoText("扫码解书", attribute = lego_design_label_03_400, color = Color.White)
                    }
                }
            }
        }

        LaunchedEffect(hasGetSelectedTagMutable.value) {
            if (hasGetSelectedTagMutable.value) {

                hasGetSelectedTagMutable.value = false
                ARouter
                    .getInstance()
                    .build(Router.ActivityScope.shopAroundAiRecommendationActivity)
                    .withString(
                        CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM_STATION_CODE,
                        shopAroundHomeViewModel.stationCode.value,
                    )
                    .withBoolean(
                        CommonConstant.BundleKey.SHOP_AROUND_IS_NEED_SHOW_SETTING_PAGE,
                        !shopAroundHomeViewModel.hasGetSelectedTag
                    )
                    .navigation()
            }

        }

    }

    /**
     * 本店优惠
     */
    @Composable
    fun discountsShop(shopAroundHomeViewModel: ShopAroundHomeViewModel = viewModel()) {
        val marketingActivityList = remember {
            shopAroundHomeViewModel.marketingActivityList
        }
        if (marketingActivityList.isNotEmpty()) {
            Column(modifier = Modifier
                .padding(top = lego_design_spacing_s, start = lego_design_spacing_m, end = lego_design_spacing_m)
                .background(color = Color(0x90ffffff), shape = RoundedCornerShape(8.dp))
                .padding(
                    start = lego_design_spacing_s,
                    end = lego_design_spacing_s,
                    top = lego_design_spacing_xs,
                )
                .clickableNoInteraction {

                    clickTrack {
                        buildJsonObject {
                            put("Page", "逛店模式主页")
                            put("Component", "逛店模式主页—本店优惠")
                        }
                    }

                    ARouter
                        .getInstance()
                        .build(Router.ActivityScope.shopAroundDiscountsActivity)
                        .withString(
                            CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM_STATION_CODE,
                            shopAroundHomeViewModel.stationCode.value
                        )
                        .navigation()
                }) {
                Row {
                    LegoText(
                        "本店优惠", attribute = lego_design_title_03_500,
                        modifier = Modifier.weight(1f), color = Color.White
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LegoText(
                            "查看更多", attribute = lego_design_label_03_400,
                            color = Color(0x99FFFFFF)
                        )

                        Spacer(modifier = Modifier.width(lego_design_spacing_xxs))


                        Icon(
                            imageVector = ImageVector.vectorResource(R.drawable.lib_account_ic_go_black),
                            contentDescription = "前进",
                            tint = Color(0x99FFFFFF),
                            modifier = Modifier
                                .size(12.dp)
                                .align(Alignment.CenterVertically)
                        )

                    }
                }
                marketingActivityList.forEachIndexed { index, marketingActivityEntity ->
                    Row(
                        modifier = Modifier.padding(bottom = lego_design_spacing_xs, top = lego_design_spacing_xs),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val marketingCategory = marketingActivityEntity.marketingCategory
                        Image(
                            painter = painterResource(
                                //充值优惠
                                when (marketingCategory) {
                                    "RECHARGE_DISCOUNT" -> {
                                        //充值优惠
                                        R.drawable.shop_around_tag_pay
                                    }

                                    "BOOK" -> {
                                        //图书
                                        R.drawable.shop_around_tag_book
                                    }

                                    "CHILDREN" -> {
                                        //少儿
                                        R.drawable.shop_around_tag_children
                                    }

                                    "CULTURAL_CREATION" -> {
                                        //文创
                                        R.drawable.shop_around_tag_culture
                                    }

                                    "CAFE" -> {
                                        //咖啡
                                        R.drawable.shop_around_tag_coffee
                                    }

                                    else -> {
                                        R.drawable.shop_around_tag_pay
                                    }
                                }
                            ),
                            "标签", modifier = Modifier
                                .width(27.dp)
                                .height(14.dp)
                        )

                        LegoText(
                            marketingActivityEntity.activityName,
                            attribute = lego_design_label_03_400,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = lego_design_spacing_xs),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Icon(
                            imageVector = ImageVector.vectorResource(R.drawable.lib_account_ic_go_black),
                            contentDescription = "前进",
                            tint = Color(0x99FFFFFF),
                            modifier = Modifier
                                .size(12.dp)
                                .align(Alignment.CenterVertically)
                        )
                    }

                    if (index != marketingActivityList.size - 1) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(0.5.dp)
                                .background(color = lego_design_color_line_white_3)
                        )
                    }
                }
            }
        } else {
            //骨架屏幕
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .padding(top = lego_design_spacing_s, start = lego_design_spacing_m, end = lego_design_spacing_m)
                    .background(color = Color(0x90ffffff), shape = RoundedCornerShape(8.dp))
            )
        }
    }


    /**
     * 门店找书问Ai
     */
    @Composable
    fun ShopAskAi(shopAroundHomeViewModel: ShopAroundHomeViewModel = viewModel()) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = Color(0x99000000)
                )
                .padding(bottom = 32.dp, top = 16.dp, start = lego_design_spacing_m, end = lego_design_spacing_m),
            contentAlignment = Alignment.BottomCenter
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(color = Color(0xffDFDFDF), shape = RoundedCornerShape(8.dp))
                    .border(
                        width = 2.dp,
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xff2FC563), Color(0xffEA4040))
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .clickableNoInteraction {
                        clickTrack {
                            buildJsonObject {
                                put("Page", "逛店模式主页")
                                put("Component", "逛店模式主页—AI输入框")
                            }
                        }
                        ARouter
                            .getInstance()
                            .build(Router.ActivityScope.storeAroundAiActivity)
                            .withString(
                                CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM_STATION_CODE,
                                shopAroundHomeViewModel.stationCode.value
                            )
                            .withString(
                                CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM_STATION_NAME,
                                shopAroundHomeViewModel.stationName.value
                            )
                            .navigation()
                    }
                    .padding(start = lego_design_spacing_m),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val composition by rememberLottieComposition(LottieCompositionSpec.Asset("ai_tab_bar_icon.json"))
                val animation = rememberLottieAnimatable()
                LottieAnimation(
                    composition = composition,
                    progress = { animation.progress },
                    modifier = Modifier
                        .padding(end = 12.dp)
                        .size(32.dp)
                )

                LegoText("在店选书找书问AI...", attribute = lego_design_label_01_400, modifier = Modifier.weight(1f))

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


        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .background(Color.Black)
        )

    }


    /**
     * 主推商品
     */
    @Composable
    fun MainCommodities(shopAroundHomeViewModel: ShopAroundHomeViewModel = viewModel()) {
        val mainPromotedList = remember {
            shopAroundHomeViewModel.mainPromotedList
        }
        if (mainPromotedList.size in 1..2) {
            val addCount = 3 - mainPromotedList.size
            repeat(addCount) {
                mainPromotedList.add(ShopAroundHomeResponse.ShopAroundHomeEntity.MainPromotedLocalEntity())
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
            mainPromotedList.forEach { item ->
                MainCommoditiesItem(item, modifier = Modifier.weight(1f))
            }
        }
    }

    /**
     * 主推商品item
     */
    @SuppressLint("CoroutineCreationDuringComposition")
    @Composable
    fun MainCommoditiesItem(data: ShopAroundHomeResponse.ShopAroundHomeEntity.MainPromotedLocalEntity, modifier: Modifier) {

        val backGround = remember {
            data.backGround
        }

        val imgUrl = data.appImageUrl
        val scope = rememberCoroutineScope()
        val type = data.spuType
        if (!(type == 1 || type == 4) && imgUrl.isNotBlank()) {
            scope.launch {
                val textureShader = TextureShader(application) {
                    backGround.value = it
                }
                textureShader.calculateThemeColor(imgUrl)
            }
        }

        Row(
            modifier = modifier
                .fillMaxWidth()
        ) {
            Box {
                Box(
                    modifier = Modifier
                        .aspectRatio(24 / 36f)
                        .fillMaxHeight()
                )
                LegoImage(
                    model = imgUrl,
                    error = painterResource(
                        com.sisyphe.framework.R.mipmap.lib_framework_pld_product_article_corner
                    ),
                    placeholder = painterResource(
                        com.sisyphe.framework.R.mipmap.lib_framework_pld_product_article_corner
                    ),
                    modifier = Modifier
                        .aspectRatio(24 / 36f)
                        .fillMaxHeight()
                        .background(color = backGround.value)
                )
            }

            Column(modifier = Modifier.padding(start = 8.dp), verticalArrangement = Arrangement.SpaceAround) {
                LegoText(
                    data.title,
                    attribute = lego_design_title_serif_05_600,
                    color = lego_design_color_text_icon_black_1,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                LegoText(
                    data.author,
                    attribute = lego_design_label_05_400,
                    color = lego_design_color_text_icon_black_4,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }


    @Preview
    @Composable
    fun ShopAroundActivityPreview() {
        ShopAroundMainCompose()
    }

}