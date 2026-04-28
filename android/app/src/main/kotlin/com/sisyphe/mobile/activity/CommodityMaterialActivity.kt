package com.sisyphe.mobile.activity

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Resources
import android.os.Bundle
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.OptIn
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.app.ActivityCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.util.UnstableApi
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.amap.api.location.AMapLocation
import com.amap.api.location.AMapLocationClient
import com.amap.api.location.AMapLocationClientOption
import com.amap.api.location.AMapLocationListener
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.lego.basic.LegoImage
import com.lego.basic.LegoToast
import com.lego.basic.LegoToastContentComponent
import com.lego.basic.ToastValue
import com.lego.basic.rememberLegoToastState
import com.lego.design.Lego
import com.lego.design.lego_design_color_background_gray_1
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_color_text_icon_error
import com.lego.design.lego_design_color_text_icon_success
import com.lego.design.lego_design_spacing_l
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_xs
import com.poseidon.Poseidon
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.ProductDetailDialogConfig
import com.sisyphe.framework.event.BookDetailWebViewHeightChangeEvent
import com.sisyphe.framework.event.LoginOutEvent
import com.sisyphe.framework.event.MoreSpecificationAddSucceedEvent
import com.sisyphe.framework.event.ProductPropertiesSwitchEvent
import com.sisyphe.framework.event.RefreshShoppingCartCountEvent
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.viewTrack
import com.sisyphe.gaea.entity.AuthorBean
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.PressEntity
import com.sisyphe.gaea.pojo.response.CommodityAdvEntity
import com.sisyphe.gaea.pojo.response.CommodityBannerEntity
import com.sisyphe.gaea.pojo.response.CommodityBasicEntity
import com.sisyphe.gaea.pojo.response.CommodityClassifyEntity
import com.sisyphe.gaea.pojo.response.CommodityDetailBaseRequest
import com.sisyphe.gaea.pojo.response.CommodityDetailRequest
import com.sisyphe.gaea.pojo.response.CommodityNameEntity
import com.sisyphe.gaea.pojo.response.CommodityPromiseEntity
import com.sisyphe.gaea.pojo.response.CommodityRankEntity
import com.sisyphe.gaea.pojo.response.CommodityRecommendEntity
import com.sisyphe.gaea.pojo.response.CommodityRichTextEntity
import com.sisyphe.gaea.pojo.response.CommoditySalePropertiesEntity
import com.sisyphe.gaea.pojo.response.CommodityStoreEntity
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.login.event.LoginInfoEvent
import com.sisyphe.login.event.LoginResultEvent
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.repository.LocationEntity
import com.sisyphe.mobile.commodity.CommodityMaterialAuthorDialogComponent
import com.sisyphe.mobile.commodity.CommodityMaterialBodyComponent
import com.sisyphe.mobile.commodity.CommodityMaterialErrorDialogComponent
import com.sisyphe.mobile.commodity.CommodityMaterialExpiredDialogComponent
import com.sisyphe.mobile.commodity.CommodityMaterialFooterComponent
import com.sisyphe.mobile.commodity.CommodityMaterialGrantedPermissionDialogComponent
import com.sisyphe.mobile.commodity.CommodityMaterialHeaderComponent
import com.sisyphe.mobile.commodity.CommodityMaterialLargeImageDialogComponent
import com.sisyphe.mobile.commodity.CommodityMaterialMoreStoreDialogComponent
import com.sisyphe.mobile.commodity.CommodityMaterialNavigationDialogComponent
import com.sisyphe.mobile.commodity.CommodityMaterialPressDialogComponent
import com.sisyphe.mobile.commodity.CommodityMaterialPromiseDialogComponent
import com.sisyphe.mobile.commodity.CommodityMaterialSubscribeDialogComponent
import com.sisyphe.mobile.commodity.CommodityMaterialSubscribedDialogComponent
import com.sisyphe.mobile.commodity.CommodityMaterialViewModel
import com.sisyphe.mobile.commodity.dialog.GiftSelectDialogComponent
import com.sisyphe.read.event.AddShoppingCartSuccessEvent
import com.sisyphe.share.ShareNaviBarDialog
import com.sisyphe.share.utils.ShareConverterUtil
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.jsonInit
import com.sisyphe.toolkit.pick
import com.sisyphe.toolkit.urlDecode
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.put
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.util.UUID
import kotlin.math.pow
import kotlin.math.roundToInt

@Route(path = Router.ActivityScope.COMMODITY_MATERIAL_ACTIVITY, name = "商品详情页（包含图书和文创）")
@AndroidEntryPoint
class
CommodityMaterialActivity : AppCompatActivity() {
    /**
     * 页面内部WebView高度记录
     */
    private var webViewHeight = 0

    @Autowired(name = Glue.productDetailDialog)
    @JvmField
    var propertiesDialogInterface: IProductDetailDialogGlue? = null

    private val uuid by lazy { UUID.randomUUID().toString() }

    @Autowired(name = CommonConstant.BundleKey.SPU_CODE)
    @JvmField
    var spuCode: String = ""

    @Autowired(name = CommonConstant.BundleKey.STATION_CODE)
    @JvmField
    var stationCode: String? = null

    @Autowired(name = CommonConstant.BundleKey.SOURCE_FROM)
    @JvmField
    var sourceFrom: String? = null

    @Autowired(name = CommonConstant.BundleKey.SOURCE_FROM_COMPONENT)
    @JvmField
    var sourceFromComponent: String? = null

    /**
     * 弹窗参数构建者
     */
    private var productConfigBuilder: ProductDetailDialogConfig.Builder.() -> Unit = {}

    private lateinit var commodityMaterialViewModel: CommodityMaterialViewModel

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    private val productViewModel: ProductViewModel by viewModels()

    private var isCanReceiveWebHeightEvent: Boolean = true

    private val locationPermissionLauncher by lazy {
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                commodityMaterialViewModel.toggleLocationPermission(true)
            } else {
                if (!ActivityCompat.shouldShowRequestPermissionRationale(
                        this,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    )
                ) {
                    commodityMaterialViewModel.showGrantPermissionDialog()
                }
            }
        }
    }

    private val locationEntity by lazy {
        Poseidon.getObject(CommonConstant.SpKey.LOCATION_ENTITY, LocationEntity::class.java)
    }

    /**
     * 定位客户端
     */
    private val locationClient by lazy {
        AMapLocationClient(applicationContext).apply {
            setLocationOption(AMapLocationClientOption().apply {
                locationMode = AMapLocationClientOption.AMapLocationMode.Hight_Accuracy
                isLocationCacheEnable = true
                isOnceLocation = true
                isSensorEnable = true
                interval = 10000
            })

            setLocationListener(locationListener)
        }
    }

    /**
     * 定位结果监听器
     */
    private val locationListener by lazy {
        AMapLocationListener { location ->
            when (location?.errorCode) {
                AMapLocation.LOCATION_SUCCESS -> {
                    commodityMaterialViewModel.syncLatAndLng(location.latitude, location.longitude)
                    Poseidon.putObject(
                        CommonConstant.SpKey.LOCATION_ENTITY,
                        LocationEntity(
                            latitude = location.latitude,
                            longitude = location.longitude,
                            timestamp = System.currentTimeMillis(),
                        )
                    )
                }

                AMapLocation.ERROR_CODE_FAILURE_LOCATION_PERMISSION -> {
                    commodityMaterialViewModel.hideStoreModuleVisible()
                }

                else -> {
                    commodityMaterialViewModel.syncLatAndLng(-1.0, -1.0)
                }
            }
        }
    }

    @OptIn(UnstableApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        statusBarLightModeFullScreen()

        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)

        commodityMaterialViewModel = ViewModelProvider(this)[CommodityMaterialViewModel::class.java]

        commodityMaterialViewModel.getConfigFromPreference()

        locationEntity?.apply {
            commodityMaterialViewModel.insertLocationEntity(this)
        }

        setContent {
            MaterialTheme {
                var isToastVisible by remember { commodityMaterialViewModel.isToastVisible }
                val legoToastState = rememberLegoToastState(
                    initialValue = ToastValue.GONE,
                )
                val toastMessage by remember { commodityMaterialViewModel.toastMessage }
                val toastType by remember { commodityMaterialViewModel.toastType }
                val toastPosition by remember { commodityMaterialViewModel.toastPosition }

                LegoToast(
                    toastContent = {
                        LegoToastContentComponent(
                            prefix = {
                                Icon(
                                    imageVector = when (toastType) {
                                        CommodityMaterialViewModel.ToastType.SUCCESS -> {
                                            Lego.Filled.CheckCircle()
                                        }

                                        CommodityMaterialViewModel.ToastType.FAILURE -> {
                                            Lego.Filled.CloseCircle()
                                        }

                                        CommodityMaterialViewModel.ToastType.NORMAL -> {
                                            Lego.Filled.Info()
                                        }
                                    },
                                    contentDescription = null,
                                    tint = when (toastType) {
                                        CommodityMaterialViewModel.ToastType.SUCCESS -> {
                                            lego_design_color_text_icon_success
                                        }

                                        CommodityMaterialViewModel.ToastType.FAILURE -> {
                                            lego_design_color_text_icon_error
                                        }

                                        CommodityMaterialViewModel.ToastType.NORMAL -> {
                                            lego_design_color_text_icon_brand_primary
                                        }
                                    }
                                )
                            },
                            context = toastMessage
                        )
                    },
                    toastAlign = toastPosition,
                    toastState = legoToastState,
                    modifier = Modifier
                        .padding(top = 44.dp + 12.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(color = lego_design_color_background_gray_1)
                        ) {
                            val isPPTModel by remember { commodityMaterialViewModel.isPPTModel }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            ) {
                                val density = LocalDensity.current
                                val statusBarHeight =
                                    with(density) { WindowInsets.systemBars.getTop(density).toDp() }
                                val pageScrollOffsetHeightPercent by remember { commodityMaterialViewModel.pageScrollOffsetHeightPercent }
                                val systemUiController = rememberSystemUiController()

                                /* 头部导航 */
                                CommodityMaterialHeaderComponent(
                                    modifier = Modifier
                                        .padding(top = statusBarHeight)
                                        .fillMaxWidth()
                                        .height(44.dp)
                                        .zIndex(.1F)
                                        .background(color = Color.White.copy(alpha = pageScrollOffsetHeightPercent)),
                                    commodityMaterialViewModel = commodityMaterialViewModel,
                                    onNavigationClick = {
                                        if (isPPTModel) {
                                            commodityMaterialViewModel.togglePPTModel()
                                        } else {
                                            finish()
                                        }
                                    },
                                    onShareClick = {
                                        doShare(
                                            GoodsEntity(
                                                spuShareTitle = commodityMaterialViewModel.shareEntity.value?.spuShareTitle
                                                    ?: "",
                                                spuShareSubTitle = commodityMaterialViewModel.shareEntity.value?.spuShareSubTitle
                                                    ?: "",
                                                spuShareImage = commodityMaterialViewModel.shareEntity.value?.spuShareImage
                                                    ?: "",
                                                spuPosterImage = commodityMaterialViewModel.shareEntity.value?.spuPosterImage
                                                    ?: "",
                                                appImgUrl = commodityMaterialViewModel.productImgUrl.value,
                                                h5ShareSkuCodeUrl = commodityMaterialViewModel.shareEntity.value?.h5Url.urlDecode(),
                                                spuCode = commodityMaterialViewModel.spuCode.value,
                                                spuType = commodityMaterialViewModel.spuType.intValue,
                                                authorAdapter = commodityMaterialViewModel.authorList.pick {
                                                    AuthorBean(
                                                        authorName = it.name,
                                                        authorCode = it.code
                                                    )
                                                },
                                                authorSpan = commodityMaterialViewModel.shareEntity.value?.author
                                                    ?: "",
                                                pressInfo = PressEntity(pressName = commodityMaterialViewModel.pressName.value),
                                                salePrice = commodityMaterialViewModel.minPrice.doubleValue,
                                            )
                                        )
                                    }
                                )

                                LaunchedEffect(pageScrollOffsetHeightPercent) {
                                    systemUiController.setStatusBarColor(
                                        color = Color.White.copy(alpha = pageScrollOffsetHeightPercent),
                                    )

                                    if (.8f < pageScrollOffsetHeightPercent) {
                                        commodityMaterialViewModel.pauseVideo()
                                    }
                                }

                                /* 中间内容 */
                                CommodityMaterialBodyComponent(
                                    commodityMaterialViewModel = commodityMaterialViewModel,
                                    modifier = Modifier.fillMaxSize(),
                                    onSwitchProperties = {
//                                        propertiesDialogInterface?.glue(
//                                            dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT,
//                                            spuCode = spuCode,
//                                            fm = supportFragmentManager,
//                                            sourceName = "商品详情页选择规格",
//                                            builder = productConfigBuilder
//                                        )

                                        if (LoginJumpUtils.isLoginJump(this@CommodityMaterialActivity, true)) {
                                            GaugeSelectorDialog().open(
                                                supportFragmentManager,
                                                spuCode = spuCode,
                                                skuCode = commodityMaterialViewModel.skuCode.value,
                                                usageChannel = "PRODUCT_DETAIL",
                                            )
                                        }

                                    },
                                    onGiftClick = { giftProductInfo ->
                                        commodityMaterialViewModel.syncGiftEntity(giftProductInfo)
                                        commodityMaterialViewModel.showGiftDialog()
                                    }
                                )
                            }

                            /* 底部操作按钮 */
                            if (!isPPTModel) {
                                CommodityMaterialFooterComponent(
                                    commodityMaterialViewModel = commodityMaterialViewModel,
                                    modifier = Modifier.fillMaxWidth(),
                                    onAddShoppingCartClick = {
//                                        propertiesDialogInterface?.glue(
//                                            dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART,
//                                            spuCode = spuCode,
//                                            fm = supportFragmentManager,
//                                            sourceName = "商品详情页加入购物车",
//                                            builder = productConfigBuilder
//                                        )

                                        GaugeSelectorDialog().open(
                                            supportFragmentManager,
                                            spuCode = spuCode,
                                            skuCode = commodityMaterialViewModel.skuCode.value,
                                            usageChannel = "CART",
                                        )

                                        viewTrack {
                                            buildJsonObject {
                                                put("Page", "商品详情页")
                                                put("Component", "商品详情页_加入购物车")
                                                if (true == sourceFrom?.isNotEmpty()) {
                                                    put("SourcePage", sourceFrom)
                                                }
                                                if (true == sourceFromComponent?.isNotEmpty()) {
                                                    put("SourceComponent", sourceFromComponent)
                                                }
                                                put("EntityType", "商品SPU")
                                                put(
                                                    "EntityName",
                                                    commodityMaterialViewModel.spuName.value
                                                )
                                                put("EntityCode", spuCode)
                                            }
                                        }
                                    },
                                    onPurchaseClick = {
//                                        propertiesDialogInterface?.glue(
//                                            dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PURCHASE,
//                                            spuCode = spuCode,
//                                            fm = supportFragmentManager,
//                                            sourceName = "商品详情页立即购买",
//                                            builder = productConfigBuilder
//                                        )

                                        GaugeSelectorDialog().open(
                                            supportFragmentManager,
                                            spuCode = spuCode,
                                            skuCode = commodityMaterialViewModel.skuCode.value,
                                            usageChannel = "BUY_NOW",
                                        )

                                        viewTrack {
                                            buildJsonObject {
                                                put("Page", "商品详情页")
                                                put("Component", "商品详情页_立即购买")
                                                if (true == sourceFrom?.isNotEmpty()) {
                                                    put("SourcePage", sourceFrom)
                                                }
                                                if (true == sourceFromComponent?.isNotEmpty()) {
                                                    put("SourceComponent", sourceFromComponent)
                                                }
                                                put("EntityType", "商品SPU")
                                                put(
                                                    "EntityName",
                                                    commodityMaterialViewModel.spuName.value
                                                )
                                                put("EntityCode", spuCode)
                                            }
                                        }
                                    }
                                )
                            }
                        }

                        /* 回到顶部按钮 */
                        val pageScrollOffsetHeight by remember { commodityMaterialViewModel.pageScrollOffsetHeight }
                        val density = LocalDensity.current
                        AnimatedVisibility(
                            visible = with(density) { 800.dp.toPx() } < pageScrollOffsetHeight,
                            enter = fadeIn(),
                            exit = fadeOut(),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(
                                    end = lego_design_spacing_l,
                                    bottom = 104.dp + lego_design_spacing_m
                                )
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(color = Color.White, shape = CircleShape)
                                    .border(
                                        width = 1.dp,
                                        color = lego_design_color_line_gray_2,
                                        shape = CircleShape
                                    )
                                    .clip(CircleShape)
                                    .clickable {
                                        commodityMaterialViewModel.doingScrollToTop()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Lego.Default.ToUp(),
                                    contentDescription = null,
                                    tint = lego_design_color_text_icon_black_3,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        val onLargeImageDialogVisible by remember { commodityMaterialViewModel.onLargeImageDialogVisible }
                        AnimatedVisibility(
                            visible = onLargeImageDialogVisible,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            CommodityMaterialLargeImageDialogComponent(
                                commodityMaterialViewModel = commodityMaterialViewModel,
                            )
                        }

                        /* 商品失效弹窗 */
                        val onExpiredDialogVisible by remember { commodityMaterialViewModel.onExpiredDialogVisible }
                        AnimatedVisibility(
                            visible = onExpiredDialogVisible,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            CommodityMaterialExpiredDialogComponent {
                                finish()
                            }
                        }

                        /* 请求失败弹窗 */
                        val onErrorDialogVisible by remember { commodityMaterialViewModel.onErrorDialogVisible }
                        AnimatedVisibility(
                            visible = onErrorDialogVisible,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            CommodityMaterialErrorDialogComponent(
                                onFinishListener = {
                                    finish()
                                },
                                onRetryListener = {
                                    refreshLayoutStruct()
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
                            isToastVisible = false
                        }
                    }
                }
            }

            val onAuthorDialogVisible by remember { commodityMaterialViewModel.onAuthorDialogVisible }
            if (onAuthorDialogVisible) {
                CommodityMaterialAuthorDialogComponent(
                    commodityMaterialViewModel = commodityMaterialViewModel,
                )
            }

            val onPressDialogVisible by remember { commodityMaterialViewModel.onPressDialogVisible }
            if (onPressDialogVisible) {
                CommodityMaterialPressDialogComponent(
                    activity = this,
                    commodityMaterialViewModel = commodityMaterialViewModel,
                )
            }

            val onPromiseDialogVisible by remember { commodityMaterialViewModel.onPromiseDialogVisible }
            if (onPromiseDialogVisible) {
                CommodityMaterialPromiseDialogComponent(
                    commodityMaterialViewModel = commodityMaterialViewModel,
                )
            }

            val onMoreStoreDialogVisible by remember { commodityMaterialViewModel.onMoreStoreDialogVisible }
            if (onMoreStoreDialogVisible) {
                CommodityMaterialMoreStoreDialogComponent(
                    commodityMaterialViewModel = commodityMaterialViewModel,
                )
            }

            val onNavigationDialogVisible by remember { commodityMaterialViewModel.onNavigationDialogVisible }
            if (onNavigationDialogVisible) {
                CommodityMaterialNavigationDialogComponent(
                    activity = this,
                    commodityMaterialViewModel = commodityMaterialViewModel,
                )
            }

            val onSubscribedDialogVisible by remember { commodityMaterialViewModel.onSubscribedDialogVisible }
            if (onSubscribedDialogVisible) {
                CommodityMaterialSubscribeDialogComponent(
                    commodityMaterialViewModel = commodityMaterialViewModel,
                )
            }

            val onCancelSubscribedDialogVisible by remember { commodityMaterialViewModel.onCancelSubscribedDialogVisible }
            if (onCancelSubscribedDialogVisible) {
                CommodityMaterialSubscribedDialogComponent(
                    commodityMaterialViewModel = commodityMaterialViewModel
                )
            }

            val onGrantPermissionDialogVisible by remember { commodityMaterialViewModel.onGrantPermissionDialogVisible }
            if (onGrantPermissionDialogVisible) {
                CommodityMaterialGrantedPermissionDialogComponent(
                    commodityMaterialViewModel = commodityMaterialViewModel,
                )
            }

            /* 赠品弹窗 */
            val isGiftDialogVisible by remember { commodityMaterialViewModel.isGiftDialogVisible }
            if (isGiftDialogVisible) {
                GiftSelectDialogComponent(
                    commodityMaterialViewModel = commodityMaterialViewModel,
                )
            }

            /* 加入购物车动画 */
            AddShoppingCartAnimatedBox(commodityMaterialViewModel = commodityMaterialViewModel)

            /* 骨架屏 */
            val isSkeletonVisible by remember { commodityMaterialViewModel.isSkeletonVisible }
            AnimatedVisibility(
                visible = isSkeletonVisible,
                enter = fadeIn(),
                exit = fadeOut(
                    animationSpec = tween(
                        durationMillis = 1000,
                        easing = LinearOutSlowInEasing
                    )
                )
            ) {
                Image(
                    painter = painterResource(R.mipmap.ic_commodity_material_skeleton),
                    contentScale = ContentScale.FillBounds,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(color = lego_design_color_background_gray_1)
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }) {}
                )

                val density = LocalDensity.current
                val statusBarHeight =
                    with(density) { WindowInsets.systemBars.getTop(density).toDp() }

                IconButton(
                    onClick = { finish() },
                    modifier = Modifier
                        .padding(start = lego_design_spacing_xs, top = statusBarHeight + 6.dp)
                        .background(color = Color.Black.copy(alpha = .6f), shape = CircleShape)
                        .width(36.dp)
                        .aspectRatio(1f)
                ) {
                    Image(
                        imageVector = Lego.Default.ArrowLeft(),
                        contentDescription = null,
                        modifier = Modifier,
                        contentScale = ContentScale.Crop,
                        colorFilter = ColorFilter.tint(Color.White)
                    )
                }
            }
        }

        commodityMaterialViewModel.initLocationPermissionLauncher(locationPermissionLauncher)
        commodityMaterialViewModel.initLocationClient(locationClient)

        onBackPressedDispatcher.addCallback(this) {
            if (commodityMaterialViewModel.isPPTModel.value) {
                commodityMaterialViewModel.togglePPTModel()
            } else if (commodityMaterialViewModel.onLargeImageDialogVisible.value) {
                commodityMaterialViewModel.hideOnLargeImageDialog()
            } else {
                finish()
            }
        }

        trackLambda("GoodsPageView") {
            buildJsonObject {
                put("GoodsSpuCode", spuCode)
            }
        }
    }

    override fun onRestart() {
        super.onRestart()
        trackLambda("GoodsPageView") {
            buildJsonObject {
                put("GoodsSpuCode", spuCode)
            }
        }
    }

    override fun onBackPressed() {
        if (commodityMaterialViewModel.isPPTModel.value) {
            commodityMaterialViewModel.togglePPTModel()
        } else if (commodityMaterialViewModel.onLargeImageDialogVisible.value) {
            commodityMaterialViewModel.hideOnLargeImageDialog()
        } else {
            super.onBackPressed()
        }
    }

    private fun doShare(goodsEntity: GoodsEntity) {
        ShareNaviBarDialog(
            ShareConverterUtil.productDetailDataConverter(this, goodsEntity, isNew = true),
            true,
            this
        ) {}.open()
    }

    private fun refreshLayoutStruct() {
        /* 刷新前检测下视频是否在播放，有则先停止 */
        commodityMaterialViewModel.stopVideo()

        requestCommodityDetail { selectedSkuCode ->
            productConfigBuilder = {
                setProductUUID(uuid)
                setSkuCode(selectedSkuCode)
                setSpuCode(spuCode)
                setProductViewModel(productViewModel)
                setShoppingCartViewModel(shoppingCartViewModel)
                setIsGift(false)

                setOnAddShoppingCartListener { aBoolean, count ->
                    if (aBoolean) {
                        commodityMaterialViewModel.playShoppingCartAnimation()
                        commodityMaterialViewModel.showToast(
                            message = "加入购物车成功",
                            toastType = CommodityMaterialViewModel.ToastType.SUCCESS
                        )
                        EventBus.getDefault().post(RefreshShoppingCartCountEvent(count))
                    } else {
                        commodityMaterialViewModel.showToast(
                            message = "加入购物车失败",
                            toastType = CommodityMaterialViewModel.ToastType.FAILURE
                        )
                    }
                }

                setOnSwitchPropertiesListener { skuEntity, _, _ ->
                    /* 更新本地 spuCode 后刷新主接口*/
                    this@CommodityMaterialActivity.spuCode = skuEntity.spuCode

                    commodityMaterialViewModel.syncSpuCode(skuEntity.spuCode)
                    commodityMaterialViewModel.syncSkuCode(skuEntity.skuCode)

                    /* 重置规格选择器构造者，防止受到旧参数影响 */
                    productConfigBuilder = {}

                    refreshLayoutStruct()
                }

                setOnCancelListener {

                }
            }
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        if (spuCode == "") {
            /* 如果 spuCode 为空则处理成商品已失效 */
            commodityMaterialViewModel.showOnExpiredDialog()
            commodityMaterialViewModel.closeSkeleton()
        } else {
            refreshLayoutStruct()

            lifecycleScope.launch(Dispatchers.IO) {
                delay(1000)

                withContext(Dispatchers.Main) {
                    if (LoginJumpUtils.isLoginJump(this@CommodityMaterialActivity, false)) {
                        requestShoppingCartCount()
                    }
                }
            }

            checkOnLocationPermissionBeGranted()
        }
    }

    override fun onPause() {
        isCanReceiveWebHeightEvent = false
        commodityMaterialViewModel.pauseVideo()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        isCanReceiveWebHeightEvent = true

    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        locationClient.unRegisterLocationListener(locationListener)
        locationClient.onDestroy()
        super.onDestroy()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    @Suppress("Unused")
    fun onEvent(any: Any) {
        when (any) {
            is RefreshShoppingCartCountEvent -> {
                commodityMaterialViewModel.syncShoppingCartCount(any.shoppingCartCount)
            }

            is AddShoppingCartSuccessEvent -> {
                commodityMaterialViewModel.showToast(
                    message = "加入购物车成功",
                    toastType = CommodityMaterialViewModel.ToastType.SUCCESS
                )
                commodityMaterialViewModel.syncShoppingCartCount(any.number)
            }

            is LoginOutEvent -> {
                commodityMaterialViewModel.syncLabelListState()
                commodityMaterialViewModel.toggleCollectStatus(false)
                commodityMaterialViewModel.toggleActionButtonToSubscribe(false)
            }

            is LoginInfoEvent -> {}

            is LoginResultEvent -> {
                if (0 == any.resultCode) {
                    requestRefresh()
                }
            }

            is ProductPropertiesSwitchEvent -> {
                /* 更新本地 spuCode 后刷新主接口*/
                this@CommodityMaterialActivity.spuCode = any.newSpuCode

                commodityMaterialViewModel.syncSpuCode(any.newSpuCode)
                commodityMaterialViewModel.syncSkuCode(any.newSkuCode)

                /* 重置规格选择器构造者，防止受到旧参数影响 */
                productConfigBuilder = {}

                refreshLayoutStruct()
            }

            is MoreSpecificationAddSucceedEvent -> {
                commodityMaterialViewModel.playShoppingCartAnimation()
                commodityMaterialViewModel.showToast(
                    message = "加入购物车成功",
                    toastType = CommodityMaterialViewModel.ToastType.SUCCESS
                )
                EventBus.getDefault().post(RefreshShoppingCartCountEvent(any.shoppingCardCount))
            }

            is BookDetailWebViewHeightChangeEvent<*> -> {
                if (isCanReceiveWebHeightEvent) {
                    val height =
                        (any.height * Resources.getSystem().displayMetrics.density).roundToInt()
                    commodityMaterialViewModel.updateWebViewHeight(height)
                    webViewHeight = height
                }
            }
        }
    }

    /**
     * 登录后请求刷新收藏状态和券状态
     */
    private fun requestRefresh() {
        if (LoginJumpUtils.isLoginJump(this, false)) {
            commodityMaterialViewModel.singletonsRefresh(
                CommodityDetailBaseRequest(
                    spuCode = spuCode,
                    skuCode = commodityMaterialViewModel.skuCode.value
                )
            ).observe(this) { response ->
                when (response) {
                    is RemoteWrapResponse.Error -> {}
                    is RemoteWrapResponse.Success -> {
                        val singletonsRefreshEntity = response.response?.data
                        singletonsRefreshEntity?.apply {
                            commodityMaterialViewModel.syncLabelListState(marketingLabelList)
                            commodityMaterialViewModel.toggleCollectStatus(userBehaviorInfo.collected)
                            commodityMaterialViewModel.toggleActionButtonToSubscribe(
                                userBehaviorInfo.presaleSubscribed
                            )
                        }
                    }
                }
            }
        }
    }

    /**
     * 请求商品详情结构化数据
     */
    private fun requestCommodityDetail(onSelectedSkuCode: (String) -> Unit) {
        commodityMaterialViewModel.getCommodityDetail(
            CommodityDetailRequest(
                stationCode = stationCode ?: "",
                spuCode = spuCode,
                skuCode = commodityMaterialViewModel.skuCode.value
            )
        ).observe(this) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {
                    if (300001 == response.errorResponse?.errorType) {
                        commodityMaterialViewModel.showOnExpiredDialog()
                        commodityMaterialViewModel.hideOnErrorDialog()
                    } else {
                        commodityMaterialViewModel.showOnErrorDialog()
                    }

                    commodityMaterialViewModel.closeSkeleton()
                }

                is RemoteWrapResponse.Success -> {
                    val commodityEntity = response.response?.data

                    commodityEntity?.spuInfo?.let {
                        commodityMaterialViewModel.syncSpuCode(it.spuCode)
                        commodityMaterialViewModel.syncSpuType(it.spuType)
                    }

                    commodityEntity?.shareInfo?.let {
                        commodityMaterialViewModel.syncShareEntity(it)
                    }

                    val cardList = commodityEntity?.cardList ?: arrayListOf()

                    val commodityStructListForCompose = arrayListOf<Any>()
                    cardList.forEach { commodityLayoutStruct ->
                        when (commodityLayoutStruct.cardID) {
                            40001 -> {
                                commodityLayoutStruct.info?.let {
                                    val commodityBannerEntity =
                                        jsonInit().decodeFromJsonElement<CommodityBannerEntity>(it)
                                    commodityStructListForCompose.add(commodityBannerEntity)

                                    commodityMaterialViewModel.syncProductImgUrl(
                                        commodityBannerEntity.appImageUrl
                                    )
                                }
                            }

                            40002 -> {
                                commodityLayoutStruct.info?.let {
                                    val commodityBasicEntity =
                                        jsonInit().decodeFromJsonElement<CommodityBasicEntity>(it)
                                    commodityStructListForCompose.add(commodityBasicEntity)
                                    commodityMaterialViewModel.syncPrice(
                                        commodityBasicEntity.productPrice.minSalePrice,
                                        commodityBasicEntity.productPrice.maxSalePrice
                                    )
                                }
                            }

                            40003 -> {
                                commodityLayoutStruct.info?.let {
                                    val commodityPromiseEntity =
                                        jsonInit().decodeFromJsonElement<CommodityPromiseEntity>(it)
                                    commodityStructListForCompose.add(commodityPromiseEntity)
                                }
                            }

                            40004 -> {
                                commodityLayoutStruct.info?.let {
                                    val commodityNameEntity =
                                        jsonInit().decodeFromJsonElement<CommodityNameEntity>(it)
                                    commodityStructListForCompose.add(commodityNameEntity)

                                    commodityMaterialViewModel.syncSpuName(commodityNameEntity.title)

                                    viewTrack {
                                        buildJsonObject {
                                            put("Page", "商品详情页")
                                            if (true == sourceFrom?.isNotEmpty()) {
                                                put("SourcePage", sourceFrom)
                                            }
                                            if (true == sourceFromComponent?.isNotEmpty()) {
                                                put("SourceComponent", sourceFromComponent)
                                            }
                                            put("EntityType", "商品SPU")
                                            put("EntityName", commodityNameEntity.title)
                                            put("EntityCode", spuCode)
                                        }
                                    }
                                }
                            }

                            40005 -> {
                                commodityLayoutStruct.info?.let {
                                    val commodityRankEntity =
                                        jsonInit().decodeFromJsonElement<CommodityRankEntity>(it)
                                    commodityStructListForCompose.add(commodityRankEntity)
                                }
                            }

                            40006 -> {
                                commodityLayoutStruct.info?.let {
                                    val commoditySalePropertiesEntity =
                                        jsonInit().decodeFromJsonElement<CommoditySalePropertiesEntity>(
                                            it
                                        )
                                    commodityStructListForCompose.add(commoditySalePropertiesEntity)

                                    val selectedSkuCode =
                                        commoditySalePropertiesEntity.skuInfo.checkedSkuCode
                                    commodityMaterialViewModel.syncSkuCode(selectedSkuCode)

                                    onSelectedSkuCode(selectedSkuCode)
                                }
                            }

                            40007 -> {
                                commodityStructListForCompose.add(CommodityStoreEntity())
                            }

                            40008 -> {
                                commodityLayoutStruct.info?.let {
                                    val commodityAdvEntity =
                                        jsonInit().decodeFromJsonElement<CommodityAdvEntity>(it)
                                    commodityStructListForCompose.add(commodityAdvEntity)
                                }
                            }

                            40009 -> {
                                commodityLayoutStruct.info?.let {
                                    val commodityRichTextEntity =
                                        jsonInit().decodeFromJsonElement<CommodityRichTextEntity>(it)
                                    commodityStructListForCompose.add(commodityRichTextEntity)
                                }
                            }

                            40010 -> {
                                commodityStructListForCompose.add(CommodityRecommendEntity())
                            }

                            40011 -> {
                                commodityLayoutStruct.info?.let {
                                    val commodityClassifyEntity =
                                        jsonInit().decodeFromJsonElement<CommodityClassifyEntity>(it)
                                    commodityStructListForCompose.add(commodityClassifyEntity)
                                }
                            }
                        }
                    }

                    commodityMaterialViewModel.syncCommodityStructList(commodityStructListForCompose)

                    val bottomInfo = commodityEntity?.bottomInfo
                    if (null != bottomInfo) {
                        commodityMaterialViewModel.syncCommodityBottomEntity(bottomInfo)
                    }

                    commodityMaterialViewModel.hideOnErrorDialog()
                    commodityMaterialViewModel.closeSkeleton()

                    requestLabelList()
                }
            }
        }
    }

    /**
     * 异步请求营销标签列表
     */
    private fun requestLabelList() {
        commodityMaterialViewModel.queryLabelList(
            CommodityDetailBaseRequest(
                spuCode = spuCode,
                skuCode = commodityMaterialViewModel.skuCode.value
            )
        ).observe(this) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    val commodityLabelList = response.response?.data
                    commodityMaterialViewModel.syncLabelList(
                        commodityLabelList?.labelList ?: arrayListOf()
                    )
                    commodityMaterialViewModel.syncGiftEntity(commodityLabelList?.giftProductInfo)
                }
            }
        }
    }

    /**
     * 请求购物车数量
     */
    private fun requestShoppingCartCount() {
        shoppingCartViewModel.getShoppingCartNumber().observe(this) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    val shoppingCartCount = response.response?.data
                    commodityMaterialViewModel.syncShoppingCartCount(shoppingCartCount ?: 0)
                }
            }
        }
    }

    /**
     * 检测是否有定位权限
     */
    private fun checkOnLocationPermissionBeGranted() {
        val result =
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
        commodityMaterialViewModel.toggleLocationPermission(PackageManager.PERMISSION_GRANTED == result)
    }
}

/**
 * 购物车动画盒子
 */
@Composable
private fun AddShoppingCartAnimatedBox(commodityMaterialViewModel: CommodityMaterialViewModel) {
    val isShoppingCartAnimationRunning by remember { commodityMaterialViewModel.isShoppingCartAnimationRunning }

    if (isShoppingCartAnimationRunning) {
        val coroutineScope = rememberCoroutineScope()
        val configuration = LocalConfiguration.current
        val density = LocalDensity.current
        val srcPosition by rememberUpdatedState(
            Offset(
                x = with(density) { (configuration.screenWidthDp.dp / 2 - 42.dp / 2).toPx() },
                y = with(density) { (configuration.screenHeightDp.dp / 3 - 42.dp / 2).toPx() },
            )
        )
        val destPosition by remember { commodityMaterialViewModel.shoppingCartPosition }
        val animateX = remember { Animatable(srcPosition.x) }

        // 计算抛物线系数 parabola
        val parabola = (destPosition.y - srcPosition.y) / (destPosition.x - srcPosition.x).pow(2)
        val animateY = parabola * (animateX.value - srcPosition.x).pow(2) + srcPosition.y

        val animateScale = remember { Animatable(1f) }

        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = animateX.value.toInt(),
                        y = animateY.toInt()
                    )
                }
                .size(42.dp)
                .scale(animateScale.value)
                .clip(CircleShape)
        ) {
            val productImageUrl by remember { commodityMaterialViewModel.productImgUrl }
            LegoImage(
                model = productImageUrl,
                modifier = Modifier
                    .fillMaxSize()
                    .background(color = lego_design_color_background_gray_1, shape = CircleShape)
                    .clip(CircleShape),
                contentScale = ContentScale.FillBounds
            )
        }

        LaunchedEffect(Unit) {
            coroutineScope.launch {
                val translateAnimate = launch {
                    animateX.animateTo(
                        targetValue = destPosition.x,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    )
                }

                val scaleAnimate = launch {
                    animateScale.animateTo(
                        targetValue = .5f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    )
                }

                translateAnimate.join()
                scaleAnimate.join()

                launch {
                    commodityMaterialViewModel.resetPlayShoppingCartAnimation()
                }.join()
            }
        }
    }
}