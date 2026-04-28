package com.sisyphe.mobile.activity

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.FragmentContainerView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieAnimatable
import com.airbnb.lottie.compose.rememberLottieComposition
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.amap.api.location.AMapLocationClient
import com.bucket.Bucket
import com.bucket.BucketSpacer
import com.facebook.react.ReactFragment
import com.facebook.react.bridge.Arguments
import com.facebook.react.bridge.WritableMap
import com.facebook.react.modules.core.DefaultHardwareBackBtnHandler
import com.facebook.react.modules.core.DeviceEventManagerModule
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.CategoryViewModel
import com.gaea.viewModel.FocusCardViewViewModel
import com.gaea.viewModel.MarketViewModel
import com.gaea.viewModel.PreferenceViewModel
import com.gaea.viewModel.ReadViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.gaea.viewModel.UserViewModel
import com.gaea.viewModel.WorkManagerViewModel
import com.lego.basic.LegoText
import com.lego.basic.shiftShadow
import com.lego.design.Lego
import com.lego.design.LegoFontConfig
import com.lego.design.lego_design_color_text_icon_black_2
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_shadow_l_ongray
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.modifier.clickableNoInteraction
import com.poseidon.Poseidon
import com.sisyphe.NotificationPermissionUtils.checkNotificationPermission
import com.sisyphe.authorization.Authorization
import com.sisyphe.authorization.retrofit.AuthorizationViewModel
import com.sisyphe.authorization.retrofit.request.AuthorizationBaseRequest
import com.sisyphe.authorization.retrofit.response.convert
import com.sisyphe.config.SisypheConfig
import com.sisyphe.devtools.DevTools
import com.sisyphe.framework.Cache
import com.sisyphe.framework.IMirrorDialogGlue
import com.sisyphe.framework.IPreferenceInterface
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.NewUserAwardDialog
import com.sisyphe.framework.NewUserAwardSuccessDialog
import com.sisyphe.framework.clickTrack
import com.sisyphe.framework.dialog.RealNameAuthorizationDialog
import com.sisyphe.framework.event.ClearSearchHistoryEvent
import com.sisyphe.framework.event.ClickUnicornNavigatorItemSelfToRefreshShoppingCartEvent
import com.sisyphe.framework.event.CommonSwitchEvent
import com.sisyphe.framework.event.GrayscaleFilterEvent
import com.sisyphe.framework.event.IndexNavigationBarSwitchEvent
import com.sisyphe.framework.event.LoginOutEvent
import com.sisyphe.framework.event.LoginUserSuccessEvent
import com.sisyphe.framework.event.MainSwitchTabEvent
import com.sisyphe.framework.event.PrivacyAgreementToggleEvent
import com.sisyphe.framework.event.RealNameAuthorizationEvent
import com.sisyphe.framework.event.RefreshShoppingCartCountEvent
import com.sisyphe.framework.event.ReturnStoreEvent
import com.sisyphe.framework.event.SwitchType
import com.sisyphe.framework.event.UnicornNavigatorItemClickSelfEvent
import com.sisyphe.framework.inject.INotificationInject
import com.sisyphe.framework.manager.LocationManage
import com.sisyphe.framework.manager.LocationManage.LocationCallback
import com.sisyphe.framework.manager.MirrorAdManage
import com.sisyphe.framework.manager.ScreenAdManage
import com.sisyphe.framework.manager.YearJudgmentManage
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.utils.jumpNewAction
import com.sisyphe.gaea.pojo.request.SearchUploadRequest
import com.sisyphe.gaea.pojo.request.ShopAroundLocationRequest
import com.sisyphe.gaea.pojo.response.AdConfigResponse
import com.sisyphe.gaea.pojo.response.JumpClipboardEntity
import com.sisyphe.gaea.pojo.response.MirrorAdConfigResponse
import com.sisyphe.login.LoginUtils
import com.sisyphe.login.event.LoginExceptionInterceptorEvent
import com.sisyphe.login.event.LoginInfoEvent
import com.sisyphe.login.event.LoginResultEvent
import com.sisyphe.login.event.NoticeNewUserAwardDialogDismissEvent
import com.sisyphe.login.event.RnLoginOutEvent
import com.sisyphe.login.event.UserAwardCouponViewReInflateEvent
import com.sisyphe.login.util.LoginInvalidInterceptor
import com.sisyphe.market.fragment.MarketHomeFragment
import com.sisyphe.mirror.fragment.MirrorStoreIndexFragment
import com.sisyphe.mobile.DataSyncCenter
import com.sisyphe.mobile.MainApplication
import com.sisyphe.mobile.R
import com.sisyphe.mobile.SplashActivity
import com.sisyphe.mobile.activity.ext.Delegate
import com.sisyphe.mobile.activity.ext.IMainActivityDelegate
import com.sisyphe.mobile.activity.ext.MainActivityDelegate
import com.sisyphe.mobile.activity.shop_around.dialog.ShopAroundCloseAlert
import com.sisyphe.mobile.activity.shop_around.dialog.ShopAroundRequestLocationDialog
import com.sisyphe.mobile.activity.shop_around.dialog.ShopAroundRequestLocationDialog.OnClickListener
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundHomeViewModel
import com.sisyphe.mobile.activity.view.UnicornNavigatorView
import com.sisyphe.mobile.activity.view.UnicornNavigatorViewModel
import com.sisyphe.mobile.activity.viewModel.MainViewModel
import com.sisyphe.mobile.component.SplashComponent
import com.sisyphe.mobile.event.NotifyMessageEvent
import com.sisyphe.mobile.event.SystemTimeEvent
import com.sisyphe.mobile.fragment.MainFragment
import com.sisyphe.mobile.view.AdView
import com.sisyphe.order.fragment.ShoppingCartFragment
import com.sisyphe.scan.dialog.ScanISBNBottomSheetDialog
import com.sisyphe.search.storage.SearchAnimeHistoryDB
import com.sisyphe.search.storage.SearchChildrenHistoryDB
import com.sisyphe.search.storage.SearchHistoryDB
import com.sisyphe.search.storage.SearchStoreBookHistoryDB
import com.sisyphe.search.viewModel.SearchViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.TimeUtil
import com.sisyphe.toolkit.centerToast
import com.sisyphe.toolkit.getMacAddress
import com.sisyphe.toolkit.grayscaleFilter
import com.sisyphe.toolkit.jsonInit
import com.sisyphe.toolkit.removeGrayscaleFilter
import com.sisyphe.toolkit.timeStampToFormat
import com.sisyphe.toolkit.toast
import com.sisyphe.toolkit.trojan
import com.sisyphe.toolkit.urlDecode
import com.sisyphe.toolkit.versionName
import com.sisyphe.ui.OneKeyLoginUtils
import com.sisyphe.ui.ThirdPartUtils
import com.sisyphe.user.fragment.ValueCardFirstDialogFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.io.File
import javax.inject.Inject

/**
 * 新版首页
 *
 * @From 2.0.0
 */
@Route(path = Router.ActivityScope.MAIN_ACTIVITY)
@AndroidEntryPoint
class IndexActivity : AppCompatActivity(), DefaultHardwareBackBtnHandler, IMainActivityDelegate by MainActivityDelegate(),
    Delegate {

    /**
     * 标记来自闪屏页的唤醒
     */
    @Autowired(name = CommonConstant.BundleKey.SOURCE_FROM)
    @JvmField
    var sourceFrom: Boolean = false

    /**
     * 游客模式记录
     */
    @Autowired(name = CommonConstant.BundleKey.IS_FROM_TOURIST)
    @JvmField
    var mIsFromTourist: Boolean = false

    /**
     * 是否直接进入逛店模式
     */
    @Autowired(name = CommonConstant.BundleKey.isIntoShopAround)
    @JvmField
    var mIsIntoShopAround: Boolean = false

    @Autowired(name = CommonConstant.BundleKey.LONG_CLICK_APP_LOGO_TYPE)
    @JvmField
    var startType: Int = 0

    @Autowired(name = CommonConstant.BundleKey.AD_BEAN)
    @JvmField
    var mAssociatedWordEntity: AdConfigResponse.AssociatedWordEntity? = null

    private var scanDialog: ScanISBNBottomSheetDialog? = null

    private var lastCall = 0L

    private val focusCardViewViewModel: FocusCardViewViewModel by viewModels()

    private val shopAroundHomeViewModel: ShopAroundHomeViewModel by viewModels()

    private val userViewModel: UserViewModel by viewModels()

    @Inject
    lateinit var searchViewModel: SearchViewModel

    @Inject
    lateinit var preferenceInterface: IPreferenceInterface

    @Autowired(name = Glue.mirrorDialogGlue)
    lateinit var mirrorDialogGlue: IMirrorDialogGlue

    @Inject
    lateinit var notificationInject: INotificationInject

    private val marketViewModel: MarketViewModel by viewModels()

    private val searchNewViewModel: com.gaea.viewModel.SearchViewModel by viewModels()

    private val authorizationViewModel: AuthorizationViewModel by viewModels()

    private val preferenceViewModel: PreferenceViewModel by viewModels()

    private val categoryViewModel: CategoryViewModel by viewModels()

    private val workManagerViewModel: WorkManagerViewModel by viewModels()

    private val mainViewModel: MainViewModel by viewModels()

    private val unicornNavigatorViewModel: UnicornNavigatorViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    private val readViewModel: ReadViewModel by viewModels()

    private val mScreenAdManage by lazy { ScreenAdManage() }

    private var aiLocationManage: LocationManage = LocationManage(activity = this)

    private var mNowChoosePageIndex = 0

    private val searchHistoryDao by lazy {
        Room.databaseBuilder(applicationContext, SearchHistoryDB::class.java, SearchHistoryDB.databaseName)
            .fallbackToDestructiveMigration().build().dao()
    }

    private val searchChildrenHistoryDao by lazy {
        Room.databaseBuilder(applicationContext, SearchChildrenHistoryDB::class.java, SearchChildrenHistoryDB.databaseName)
            .fallbackToDestructiveMigration().build().dao()
    }

    private val searchAnimeHistoryDao by lazy {
        Room.databaseBuilder(applicationContext, SearchAnimeHistoryDB::class.java, SearchAnimeHistoryDB.databaseName)
            .fallbackToDestructiveMigration().build().dao()
    }

    private val searchStoreBookHistoryDao by lazy {
        Room.databaseBuilder(applicationContext, SearchStoreBookHistoryDB::class.java, SearchStoreBookHistoryDB.databaseName)
            .fallbackToDestructiveMigration().build().dao()
    }

    private fun getLaunchOptions() = Bundle().apply {
        Cache.userInfo.apply {
            val jsonString = Json.encodeToString(this)
            putString("user", jsonString)
        }
    }

    private val fragmentList by lazy {
        mutableStateListOf(
            ARouter.getInstance().build(Router.FragmentScope.MAIN_FRAGMENT)
                .withBoolean(CommonConstant.BundleKey.SOURCE_FROM, sourceFrom).navigation() as Fragment,
            ARouter.getInstance().build(Router.FragmentScope.marketIndexFragment).navigation() as Fragment,
            ARouter.getInstance().build(Router.FragmentScope.STORE_INDEX_FRAGMENT).navigation() as Fragment,
            ARouter.getInstance().build(Router.FragmentScope.shoppingCartFragment).navigation() as Fragment,
            ReactFragment.Builder()
                .setLaunchOptions(getLaunchOptions())
                .setComponentName("UserHome")
                .build()
        )
    }

    /**
     * 是否直接跳转我的卡包
     */
    @Autowired(name = CommonConstant.BundleKey.JUMP_MY_CARD_PACKAGES)
    @JvmField
    var isJumpMyCardPackages: Boolean = false

    /**
     * 监听当前页面是否处于前台
     */
    private var blockOnResume: (() -> Unit)? = null

    private val notificationPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        if (it) {
            notificationPermissionGranted()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)
        aiLocationManage.initPermissionLauncherListener()

        //找相似引导页初始化本次会话内此时未显示过
        Poseidon.putBoolean(CommonConstant.SpKey.GUIDE_SIMILARITY_OVER_SHOW, false)

        setStatusBarColor(android.R.color.transparent)
        statusBarLightModeFullScreen()

        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.WHITE

        mainViewModel.insertFragmentList(fragmentList)
        mainViewModel.updateCurrentTabIndex(0)

        /* 先清理堆栈 */
        supportFragmentManager.beginTransaction().apply {
            if (supportFragmentManager.fragments.isNotEmpty()) {
                supportFragmentManager.fragments.forEach { fragment ->
                    remove(fragment)
                }
                commit()
            }
        }
        /* 将导航置为初始位置 */
        unicornNavigatorViewModel.updateCurrentIndex(0)

        unicornNavigatorViewModel.storeVisitMode.value = aiLocationManage.storeVisitMode

        setContent {
            MainComponent(
                onAdvDismissListener = {

                    if (mIsIntoShopAround) {
                        jumpShopAround(true)
                    }
                    initAction()

                },
                onClickIntoShopAround = {
                    clickTrack {
                        buildJsonObject {
                            put("Page", "首页")
                            put("Component", "首页—逛店底导")
                        }
                    }
                    jumpShopAround(false, true)
                },
                onItemClickListener = { currentTabIndex, previousFragment, currentFragment ->
                    mNowChoosePageIndex = currentTabIndex
                    EventBus.getDefault().postSticky(IndexNavigationBarSwitchEvent(currentTabIndex))
                    when (currentTabIndex) {
                        0 -> {
                            if (Poseidon.getBoolean(CommonConstant.SpKey.SYSTEM_IS_GRAY_STYLE)) {
                                window.decorView.grayscaleFilter()
                            }

                            if (previousFragment != currentFragment) {
                                trackLambda("BottomNaviBarButtonClick") {
                                    buildJsonObject {
                                        put("ButtonName", "首页")
                                        put("CurrentPage", previousFragment.convertFragmentToName())
                                    }
                                }
                            }
                        }

                        1 -> {
                            removeGrayScaleFilter()

                            trackLambda("BottomNaviBarButtonClick") {
                                buildJsonObject {
                                    put("ButtonName", "商城")
                                    put("CurrentPage", previousFragment.convertFragmentToName())
                                }
                            }
                        }

                        2 -> {
                            removeGrayScaleFilter()

                            trackLambda("BottomNaviBarButtonClick") {
                                buildJsonObject {
                                    put("ButtonName", "门店")
                                    put("CurrentPage", previousFragment.convertFragmentToName())
                                }
                            }
                        }

                        3 -> {
                            /* 购物车还有其他入口，曝光事件不在此处处理 */
                            removeGrayScaleFilter()
                        }

                        4 -> {
                            notificationRnResume()
                            removeGrayScaleFilter()
                        }
                    }
                }
            )
        }

        val currentTime = System.currentTimeMillis()
        val adStartTime = mAssociatedWordEntity?.displayStartTime ?: "2025-01-01 13:54:18"
        val adEndTime = mAssociatedWordEntity?.displayEndTime ?: "2026-01-01 13:54:18"
        val adStartTimeMillis = YearJudgmentManage.stringToTimestamp(adStartTime)
        val adEndTimeMillis = YearJudgmentManage.stringToTimestamp(adEndTime)

        if (null != mAssociatedWordEntity && currentTime >= adStartTimeMillis && currentTime <= adEndTimeMillis) {
            mainViewModel.toggleShowWhich(showWhich = MainViewModel.ShowWhich.ADV)
            mAssociatedWordEntity?.let {
                mainViewModel.setAdEntity(it)
                Poseidon.clear(CommonConstant.BundleKey.AD_BEAN)
            }
        } else {

            if (mIsIntoShopAround) {
                jumpShopAround(true)
            }

            if (0 != startType) {
                /* 当 startType 为0时则表示正常启动，需要显示闪屏页 */
                mainViewModel.toggleShowWhich(showWhich = MainViewModel.ShowWhich.UNDEFINED)
            } else {
                mainViewModel.toggleShowWhich(showWhich = MainViewModel.ShowWhich.SPLASH)
            }
            initAction()
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (TimeUtil.isExitApp(applicationContext)) {
                    startActivity(Intent().apply {
                        action = Intent.ACTION_MAIN
                        addCategory(Intent.CATEGORY_HOME)
                    })
                }
            }
        })

        initSdk()

        if (Poseidon.getBoolean(CommonConstant.SpKey.SYSTEM_IS_GRAY_STYLE)) {
            window.decorView.grayscaleFilter()
        }

        //是否跳转卡包，有外部唤起
        if (isJumpMyCardPackages) {
            ARouter.getInstance().build(Router.ActivityScope.realNameForRn).navigation()
        }

        if (LoginJumpUtils.isLoginJump(this, false)) {
            readViewModel.queryFamilyCardGuide().observe(this) { response ->
                when (response) {
                    is RemoteWrapResponse.Error -> {}
                    is RemoteWrapResponse.Success -> {
                        val familyCardGuideBean = response.response?.data
                        val expirationTimeStamp = if (null == familyCardGuideBean?.expirationTimeStamp) {
                            0L
                        } else {
                            familyCardGuideBean.expirationTimeStamp
                        }

                        if (familyCardGuideBean != null && expirationTimeStamp > 0L) {
                            if (!Poseidon.getBoolean(CommonConstant.SpKey.RECENT_NEW_FAMILY_CARD, false)) {
                                mainViewModel.insertFamilyCardGuide(familyCardGuideBean)
                            }
                        }
                    }
                }
            }
        }

        checkNotificationPermission(notificationPermissionLauncher) {
            notificationPermissionGranted()
        }


        // 设置应用从后台返回的监听器
        (application as MainApplication).setOnAppForegroundListener(object :
            MainApplication.OnAppForegroundListener {
            override fun onAppForeground(isIntoBackground: Boolean) {
                Log.d("onAppForegroundListener", "isBackGround=$isIntoBackground")
                if (!isIntoBackground) {
                    val topActivityClassName = (application as MainApplication).getTopActivityClassName()
                    Log.d("onAppForegroundListener", "topActivityClassName=$topActivityClassName")
                    if (topActivityClassName == IndexActivity::class.java.name) {
//                        getSystemTime(focusCardViewViewModel,this@IndexActivity)
                        val lastIsForeground =
                            Poseidon.getBoolean(CommonConstant.SpKey.APP_IS_FOREGROUND, true)
                        if (!lastIsForeground) {
                            jumpShopAround(false)
                        }
                    }
                }
            }
        })
    }

    /**
     * 获取通知权限的后续处理
     */
    private fun notificationPermissionGranted() {
        DevTools.startDevToolsService(this)
    }

    private fun initAction() {
        checkVersionUpdate {
            initAMap()
            initAuthorization()
            getCategoryList()
        }
        enterUserCode()
        newUserAward()
        intoSearchNewActivity()
        requestMirrorAd()
    }

    /**
     * 请求开屏广告
     */
    private fun requestAdv() {
        mScreenAdManage.preRequestAdData(workManagerViewModel)
    }

    /**
     * SDK初始化
     */
    private fun initSdk() {
        Poseidon.putString(CommonConstant.ANDROID_ID, getMacAddress(this))
        initSplashSDK(this)
        initSDK2MainActivity(activity = this, preferenceViewModel = preferenceViewModel, singleSensorsDataRequest = true)

        collectBucket()
    }

    /**
     * 添加需要下载的资源
     */
    private fun collectBucket() {
        Bucket.collect(
            bucketSpacers = arrayListOf(
                BucketSpacer(
                    url = "https://fts.sisyphe.cn/resources/font/NotoSerifSC-Bold.otf",
                    bucketEnum = BucketSpacer.BucketEnum.FONT,
                    unique = "NotoSerifSC-Bold.otf"
                ),
                BucketSpacer(
                    url = "https://fts.sisyphe.cn/resources/font/NotoSerifSC-Medium.otf",
                    bucketEnum = BucketSpacer.BucketEnum.FONT,
                    unique = "NotoSerifSC-Medium.otf"
                ),
                BucketSpacer(
                    url = "https://fts.sisyphe.cn/resources/font/NotoSerifSC-Regular.otf",
                    bucketEnum = BucketSpacer.BucketEnum.FONT,
                    unique = "NotoSerifSC-Regular.otf"
                ),
            ),
            appcompatActivity = this
        )

        Bucket.extract(
            unique = "NotoSerifSC-Bold.otf",
            lifecycleOwner = this
        ) {
            if (true == it?.isNotEmpty() && File(it).exists() && File(it).isFile && 0 < File(it).length()) {
                Poseidon.putString(CommonConstant.SpKey.NotoSerifSC_Bold, it)
                LegoFontConfig.addLocalFont(
                    Font(
                        file = File(it),
//                        weight = FontWeight.Bold
                    )
                )
            }
        }

        Bucket.extract(
            unique = "NotoSerifSC-Medium.otf",
            lifecycleOwner = this
        ) {
            if (true == it?.isNotEmpty() && File(it).exists() && File(it).isFile && 0 < File(it).length()) {
                Poseidon.putString(CommonConstant.SpKey.NotoSerifSC_Medium, it)
                LegoFontConfig.addLocalFont(
                    Font(
                        file = File(it),
                    )
                )
            }
        }

        Bucket.extract(
            unique = "NotoSerifSC-Regular.otf",
            lifecycleOwner = this
        ) {
            if (true == it?.isNotEmpty() && File(it).exists() && File(it).isFile && 0 < File(it).length()) {
                Poseidon.putString(CommonConstant.SpKey.NotoSerifSC_Regular, it)
                LegoFontConfig.addLocalFont(
                    Font(
                        file = File(it),
                    )
                )
            }
        }
    }

    /**
     * 初始化高德地图
     */
    private fun initAMap() {
        AMapLocationClient.updatePrivacyShow(applicationContext, true, true)
        AMapLocationClient.updatePrivacyAgree(applicationContext, true)
    }

    /**
     * 初始化登录组件
     */
    private fun initAuthorization() {
        Authorization.init(SisypheConfig.USER_CENTER_TRAFFIC_ID, SisypheConfig.ENV, thirdPartBlock = {}, oneKeyBlock = {})

        Poseidon.putString(CommonConstant.SpKey.PRINCE_GIO_FROM_KEY, "")
        try {
            LoginUtils.init(this.application, SisypheConfig.DEBUG)
            ThirdPartUtils.init(this, SisypheConfig.DEBUG)
            OneKeyLoginUtils.init(this, SisypheConfig.DEBUG)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getCategoryList() {
        DataSyncCenter.init(this).apply {
            syncCategoryOfMarket(owner = this@IndexActivity, categoryViewModel = categoryViewModel)
            syncCategoryOfList(owner = this@IndexActivity, categoryViewModel = categoryViewModel)
        }
    }

    private fun enterUserCode() {
        if (startType == SplashActivity.LogoClickType.TYPE_CLICK_CODE.type) {
            ARouter.getInstance().build(Router.ActivityScope.userCode).navigation()
        }
    }

    private fun newUserAward() {
        marketViewModel.requestNewUserAward().observe(this@IndexActivity) { response ->
            response.response?.let {
                if (LoginJumpUtils.isLoginJump(this, false)) {
                    if (it.data.betweenActivityTime && it.data.userCanGet && !it.data.hadGet) {
                        val userCode = Cache.userInfo?.userCode
                        if (!Poseidon.getBoolean(userCode + CommonConstant.SpKey.NEW_USER_AWARD_RECEIVE_AWARD, false)) {
                            marketViewModel.doDistributeAward().observe(this) { response ->
                                Poseidon.getBoolean(CommonConstant.SpKey.NEW_USER_AWARD_SHOW_RECEIVE_SUCCESS, false)
                                Poseidon.putBoolean(userCode + CommonConstant.SpKey.NEW_USER_AWARD_RECEIVE_AWARD, true)
                                response.response?.let {} ?: response.errorResponse?.let { errorResponse ->
                                    centerToast(errorResponse.errorMessage)
                                }
                            }
                        }
                    }
                } else {
                    if (it.data.betweenActivityTime) {
                        var showCount = Poseidon.getInt(CommonConstant.SpKey.NEW_USER_AWARD_SHOW_COUNT, 0)
                        if (2 > showCount && Poseidon.getString(CommonConstant.SpKey.PHONE, "").isEmpty()) {
                            Poseidon.putInt(CommonConstant.SpKey.NEW_USER_AWARD_SHOW_COUNT, ++showCount)
                            NewUserAwardDialog(it.data.logoImage).open(supportFragmentManager)
                        }
                    }
                }
                showScan()
            } ?: response.errorResponse?.let {
                showScan()
            }
        }
    }

    /**
     * 跳转到搜索页面
     * 这里的逻辑来自长按图标搜索
     * 之前在SplashActivity进行处理
     * 现在加上广告后，逻辑后置
     */
    private fun intoSearchNewActivity() {
        if (startType == SplashActivity.LogoClickType.TYPE_CLICK_SEARCH.type) {
            ARouter.getInstance().build(Router.ActivityScope.searchNewActivity)
                .withString(CommonConstant.BundleKey.SEARCH_SHADING, "搜索")
                .withString(CommonConstant.BundleKey.SOURCE_FROM, "长按app图标").navigation()
        }
    }

    /**
     * 请求显示镜像店广告
     */
    private fun requestMirrorAd() {
        MirrorAdManage.getInstance().requestAdConfig(workManagerViewModel, object : MirrorAdManage.AdListener {
            override fun getAdCallback(bean: MirrorAdConfigResponse.MirrorAdEntity?) {
                if (bean == null) {
//                    unicornNavigatorBar?.setMirrorAdAlertStatus(false)
                    return
                }
                if (MirrorAdManage.getInstance().whetherNeedRequestAd(bean.id)) {
//                    unicornNavigatorBar?.setMirrorAdAlertStatus(true)
                }
            }
        })
    }

    /**
     * 展示扫一扫弹窗
     */
    private fun showScan() {
        if (startType == SplashActivity.LogoClickType.TYPE_CLICK_SCAN.type) {
            if (scanDialog == null) {
                scanDialog = ScanISBNBottomSheetDialog()
            }
            if (scanDialog?.isAdded == true) {
                if (scanDialog?.isVisible == false) {
                    scanDialog?.let {
                        supportFragmentManager.beginTransaction().remove(it).commit()
                    }
                    scanDialog?.show(
                        supportFragmentManager, ScanISBNBottomSheetDialog::class.simpleName
                    )
                }
            } else {
                scanDialog?.show(
                    supportFragmentManager, ScanISBNBottomSheetDialog::class.simpleName
                )
            }
        }
    }

    /**
     * 检测版本更新
     */
    private fun checkVersionUpdate(block: (isNew: Boolean) -> Unit) {
        preferenceViewModel.checkUpdate(versionName(), CommonConstant.PLATFORM_ANDROID).observe(this) {
            preferenceInterface.extractVersionUpdate(this, it, IPreferenceInterface.VersionUpdateType.AUTOMATIC_UPDATE, block)
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        requestAdv()

        val payload = intent.getStringExtra("payload")
        if (true == payload?.isNotEmpty()) {
            formatNotificationData(payload, intent)
        }
        notificationInject.inject(intent)

        registerJsBridge(this)

        // 首页初始化后，通用路由唤起
        val path = intent.getStringExtra("path")
        val query = intent.getBundleExtra("query")
        if (path != null) {
            ARouter.getInstance()
                .build(path)
                .with(query)
                .navigation()
        }

        if (LoginJumpUtils.isLoginJump(this, false)) {
            requestShoppingCartCount()
        }
    }


    private fun notificationRnResume() {
        val map = Arguments.createMap()
        map.putString("module", "UserHome")
        emitReactNativeEvent("onResume", map)
    }

    private fun requestShoppingCartCount() {
        shoppingCartViewModel.getShoppingCartNumber().observe(this) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    val shoppingCartCount = response.response?.data ?: 0
                    mainViewModel.updateShoppingCartCount(shoppingCartCount)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val payload = intent.getStringExtra("payload")
        if (!payload.isNullOrEmpty()) {
            formatNotificationData(payload, intent)
        }
        notificationInject.inject(intent)
        startType = intent.getIntExtra(CommonConstant.BundleKey.LONG_CLICK_APP_LOGO_TYPE, 0)
        showScan()
        enterUserCode()
        intoSearchNewActivity()

        when (intent.getStringExtra(CommonConstant.BundleKey.FRAGMENT_SCOPE)) {
            Router.FragmentScope.marketCulturalFragment -> {
                ARouter.getInstance().build(Router.ActivityScope.culturalMuseumActivity).navigation()
            }

            Router.FragmentScope.MAIN_FRAGMENT -> {
                mainViewModel.attachFragment(
                    position = 0,
                    fragmentManager = supportFragmentManager,
                    containerId = R.id.activity_main_container
                )
                mainViewModel.updateCurrentTabIndex(0)
                unicornNavigatorViewModel.updateCurrentIndex(0)
            }

            Router.FragmentScope.marketIndexFragment -> {
                mainViewModel.attachFragment(
                    position = 1,
                    fragmentManager = supportFragmentManager,
                    containerId = R.id.activity_main_container
                )
                mainViewModel.updateCurrentTabIndex(1)
                unicornNavigatorViewModel.updateCurrentIndex(1)
            }
        }
    }

    /**
     * 用于部分品牌手机不能使用payload来做渠道推送消息
     */
    private fun formatNotificationData(payload: String, mIntent: Intent) {
        val notifyMessageEvent = jsonInit().decodeFromString<NotifyMessageEvent>(payload)
        if (Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION).isNotEmpty()) {
            val linkType = notifyMessageEvent.linkType.toString()
            val url = notifyMessageEvent.url
            mIntent.putExtras(Bundle().apply {
                putString(CommonConstant.BundleKey.NOTIFICATION_URL, url)
                putString(CommonConstant.BundleKey.NOTIFICATION_TYPE, linkType)
            })
        }
    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    @Subscribe(threadMode = ThreadMode.MAIN, sticky = true)
    fun onEvent(event: Any?) {
        when (event) {
            // 401/403登录拦截提示框
            is LoginExceptionInterceptorEvent -> {
                // 给im发送登出广播
                val gap = System.currentTimeMillis() - lastCall
                if (gap > 1000) {
                    // 防止一秒内多次调用
                    lastCall = System.currentTimeMillis()
                    ARouter.getInstance().build(Router.ActivityScope.loginTips).navigation()
                    Cache.userInfo = null
                    Poseidon.putString(CommonConstant.SpKey.AUTHORIZATION, "")
                    emitReactNativeEvent("UserStateChanged", Arguments.createMap().apply {
                        putString("state", "expired")
                    })
                }
            }

            is LoginUserSuccessEvent -> {
                trackUserId()
            }

            // 登录结果通知
            is LoginResultEvent -> {
                // 是否登录成功，登录成功者取用户信息保存，并通知更新用户信息
                val resultCode: Int = event.resultCode
                if (resultCode == 0) {
                    if (!Poseidon.getBoolean(CommonConstant.SpKey.RECENT_NEW_COUPON, false)) {
                        Poseidon.putBoolean(CommonConstant.SpKey.RECENT_NEW_COUPON, true)
                    }

                    updateDeviceId(workManagerViewModel)

                    dealLoginInterceptor(true)

                    checkNewUserAward()

                    /* 登录成功后需要请求一次购物车数量，放心该方法处理了请求后续的刷新操作 */
                    requestShoppingCartCount()
                } else if (resultCode == 1) {
                    // 登录取消,不用比较，直接判断是否为401/403返回首页，否则不予处理R
                    dealLoginInterceptor(false)
                }
            }

            is SystemTimeEvent -> {
                // 刷新系统时间
                getSystemTime(focusCardViewViewModel, this)
            }

            is ClearSearchHistoryEvent -> {
                searchViewModel.clearSearchHistory(searchHistoryDao).observe(this) {}
                searchViewModel.clearChildrenSearchHistory(searchChildrenHistoryDao).observe(this) {}
            }

            //新账号第一次登录
            is LoginInfoEvent -> {
                if (!Poseidon.getBoolean(CommonConstant.SpKey.RECENT_NEW_COUPON, false)) {
                    Poseidon.putBoolean(CommonConstant.SpKey.RECENT_NEW_COUPON, true)
                }

                checkNewUserAward()
                dealLoginInterceptor(true)

                //跳转编辑用户信息
                ARouter.getInstance().build(Router.ActivityScope.userInfoRegisterAct)
                    .withInt(CommonConstant.BundleKey.NEW_USER_REGISTER_SOURCE, event.type).navigation()
            }

            is LoginOutEvent -> {
                clearUserId()

                Poseidon.putBoolean(CommonConstant.SpKey.RECENT_NEW_COUPON, true)
                Poseidon.clear(CommonConstant.SpKey.SHIPPING_ADDRESS)
                Poseidon.clear(CommonConstant.SpKey.SHIPPING_AREA)

                /* 退出登录后需要将购物车数量置为 0，以便隐藏导航栏上的购物车数量 */
                mainViewModel.updateShoppingCartCount(0)

                val params = Arguments.createMap().apply {
                    putString("state", "logout")
                }
                emitReactNativeEvent("UserStateChanged", params)

                mainViewModel.updateCurrentTabIndex(0)
                unicornNavigatorViewModel.updateCurrentIndex(0)

                /* 如果检测到退出登录则将Tab切换到首页 */
                mainViewModel.attachFragment(
                    position = 0,
                    fragmentManager = supportFragmentManager,
                    containerId = R.id.activity_main_container
                )
                mainViewModel.updateCurrentTabIndex(0)

                unicornNavigatorViewModel.updateCurrentIndex(0)
                Cache.userInfo = null
                Poseidon.putString(CommonConstant.SpKey.AUTHORIZATION, "")
            }

            is RefreshShoppingCartCountEvent -> {
                mainViewModel.updateShoppingCartCount(event.shoppingCartCount)
            }

            is PrivacyAgreementToggleEvent -> {
                /* 用户隐私协议切换事件 */
                initSDK2MainActivity(activity = this, preferenceViewModel = preferenceViewModel)
            }

            is GrayscaleFilterEvent -> {
                if (event.isGrayscaleFilter) {
                    window.decorView.grayscaleFilter()
                }
            }

            is RnLoginOutEvent -> {
                authorizationViewModel.logout(AuthorizationBaseRequest())
                Poseidon.putString(CommonConstant.SpKey.ORDER_SEARCH_HISTORY, "")
                EventBus.getDefault().post(ClearSearchHistoryEvent())
                EventBus.getDefault().post(LoginOutEvent())
                Poseidon.putString(CommonConstant.SpKey.AUTHORIZATION, "")
                Cache.userInfo = null
            }

            is ReturnStoreEvent -> {
                mainViewModel.attachFragment(
                    position = 1,
                    fragmentManager = supportFragmentManager,
                    containerId = R.id.activity_main_container
                )
                mainViewModel.updateCurrentTabIndex(1)
                unicornNavigatorViewModel.updateCurrentIndex(1)
            }

            is CommonSwitchEvent -> {
                if (event.switchType == SwitchType.FRAGMENT_BOOK_SHOP) {
                    //此处加延迟以及跳转到首页的原因为只有首页才能打开门店找书，但是有很多跳转入口
                    ARouter.getInstance().build(Router.ActivityScope.MAIN_ACTIVITY)
                        .withBoolean(CommonConstant.BundleKey.SOURCE_FROM, false).navigation()
                    Handler(Looper.getMainLooper()).postDelayed({
                        //切换到门店找书Fragment
                        mirrorDialogGlue.glue(
                            dialogType = IMirrorDialogGlue.DialogType.SELECT_STORE,
                            fm = supportFragmentManager,
                            configBean = IMirrorDialogGlue.ConfigBean(comeFromInfo = 3),
                            blockBean = IMirrorDialogGlue.BlockBean()
                        )
                    }, 500)
                } else if (event.switchType == SwitchType.DIALOG_REQUEST_ACT_CARD_PACKAGE) {
                    //我的卡包
                    jumpMyCardPackages()
                }
            }

            is MainSwitchTabEvent -> {
                val index = event.index
                mainViewModel.updateCurrentTabIndex(index)
                unicornNavigatorViewModel.updateCurrentIndex(index)
            }
        }
    }

    private fun dealLoginInterceptor(isLogin: Boolean) {
        if (isLogin) {
            // 获取用户信息
            requestUserInfo(LoginInvalidInterceptor.isDealLoginInterceptor())

            val observable = searchViewModel.getSearchHistory(searchHistoryDao)
            observable.observe(this@IndexActivity) {
                if (it.isNotEmpty()) {
                    val historyList: MutableList<SearchUploadRequest.DataBean> = mutableListOf()
                    it.forEach { searchHistoryEntity ->
                        historyList.add(
                            SearchUploadRequest.DataBean(
                                searchKey = searchHistoryEntity.keyword,
                                searchTime = timeStampToFormat(searchHistoryEntity.updateTime),
                                searchDiscoveryChannel = "1"
                            )
                        )
                    }
                    if (historyList.isNotEmpty()) {
                        val request5 = SearchUploadRequest(searchHistory = historyList)
                        searchNewViewModel.uploadSearch(request5).observe(this@IndexActivity) { response ->
                            response.response?.let {
                                searchViewModel.clearSearchHistory(searchHistoryDao).observe(this@IndexActivity) {}
                            }
                        }
                    }
                }
                observable.removeObservers(this@IndexActivity)
            }

            val observableChildren = searchViewModel.getChildrenSearchHistory(searchChildrenHistoryDao)
            observableChildren.observe(this@IndexActivity) {
                if (it.isNotEmpty()) {
                    val historyList: MutableList<SearchUploadRequest.DataBean> = mutableListOf()
                    it.forEach { searchHistoryEntity ->
                        historyList.add(
                            SearchUploadRequest.DataBean(
                                searchKey = searchHistoryEntity.keyword,
                                searchTime = timeStampToFormat(searchHistoryEntity.updateTime),
                                searchDiscoveryChannel = "2"
                            )
                        )
                    }
                    if (historyList.isNotEmpty()) {
                        val request5 = SearchUploadRequest(searchHistory = historyList)
                        searchNewViewModel.uploadSearch(request5).observe(this@IndexActivity) { response ->
                            response.response?.let {
                                searchViewModel.clearChildrenSearchHistory(searchChildrenHistoryDao)
                            }
                        }
                    }
                }
                observableChildren.removeObservers(this@IndexActivity)
            }

            val observableAnime = searchViewModel.getAnimeSearchHistory(searchAnimeHistoryDao)
            observableAnime.observe(this@IndexActivity) {
                if (it.isNotEmpty()) {
                    val historyList: MutableList<SearchUploadRequest.DataBean> = mutableListOf()
                    it.forEach { searchHistoryEntity ->
                        historyList.add(
                            SearchUploadRequest.DataBean(
                                searchKey = searchHistoryEntity.keyword,
                                searchTime = timeStampToFormat(searchHistoryEntity.updateTime),
                                searchDiscoveryChannel = "7"
                            )
                        )
                    }
                    if (historyList.isNotEmpty()) {
                        val request5 = SearchUploadRequest(searchHistory = historyList)
                        searchNewViewModel.uploadSearch(request5).observe(this@IndexActivity) { response ->
                            response.response?.let {
                                searchViewModel.clearChildrenSearchHistory(searchChildrenHistoryDao)
                            }
                        }
                    }
                }
                observableChildren.removeObservers(this@IndexActivity)
            }

            val observableStoreBook = searchViewModel.getStoreBookSearchHistory(searchStoreBookHistoryDao)
            observableStoreBook.observe(this@IndexActivity) {
                if (it.isNotEmpty()) {
                    val historyList: MutableList<SearchUploadRequest.DataBean> = mutableListOf()
                    it.forEach { searchHistoryEntity ->
                        historyList.add(
                            SearchUploadRequest.DataBean(
                                searchKey = searchHistoryEntity.keyword,
                                searchTime = timeStampToFormat(searchHistoryEntity.updateTime),
                                searchDiscoveryChannel = "3"
                            )
                        )
                    }
                    if (historyList.isNotEmpty()) {
                        val request5 = SearchUploadRequest(searchHistory = historyList)
                        searchNewViewModel.uploadSearch(request5).observe(this@IndexActivity) { response ->
                            response.response?.let {
                                searchViewModel.clearStoreBookSearchHistory(
                                    searchStoreBookHistoryDao
                                ).observe(this@IndexActivity) {}
                            }
                        }
                    }
                }
                observableChildren.removeObservers(this@IndexActivity)
            }
        } else if (LoginInvalidInterceptor.isDealLoginInterceptor()) {
            // 取消登录或者登录失败回到首页
            LoginInvalidInterceptor.clearLoginInterceptorCode()

            ARouter.getInstance()
                .build(Router.ActivityScope.MAIN_ACTIVITY)
                .withBoolean(CommonConstant.BundleKey.SOURCE_FROM, false)
                .navigation()
        }
    }

    /**
     * 检测用户是否有优惠券
     */
    private fun checkNewUserAward() {
        marketViewModel.requestNewUserAward().observe(this) { response ->
            response.response?.let {
                val userCode = Cache.userInfo?.userCode

                if (Poseidon.getBoolean(CommonConstant.SpKey.NEW_USER_AWARD_SHOW_RECEIVE_SUCCESS, false)) {/* 从特定入口进入 */
                    if (!Poseidon.getBoolean(userCode + CommonConstant.SpKey.NEW_USER_AWARD_RECEIVE_AWARD, false)) {
                        Poseidon.putBoolean(userCode + CommonConstant.SpKey.NEW_USER_AWARD_RECEIVE_AWARD, true)/* 用户未领过券 */
                        marketViewModel.doDistributeAward().observe(this) { response ->
                            response.response?.let {
                                NewUserAwardSuccessDialog().apply {
                                    setOnSureClickListener {
                                        ARouter.getInstance().build(Router.ActivityScope.couponListActivity)
                                            .withString(CommonConstant.BundleKey.MEMBERCODE, Cache.userInfo?.userCode)
                                            .navigation()
                                    }
                                }.open(supportFragmentManager)
                            } ?: response.errorResponse?.let {
                                centerToast(it.errorMessage)
                            }
                        }
                    }
                } else {
                    /* 从普通入口进入 */
                    if (!Poseidon.getBoolean(userCode + CommonConstant.SpKey.NEW_USER_AWARD_RECEIVE_AWARD, false)) {
                        Poseidon.putBoolean(userCode + CommonConstant.SpKey.NEW_USER_AWARD_RECEIVE_AWARD, true)/* 用户未领过券 */
                        marketViewModel.doDistributeAward().observe(this) { response ->
                            response.response?.let {
                                EventBus.getDefault().post(UserAwardCouponViewReInflateEvent())
                            } ?: response.errorResponse?.let {}
                        }
                    }
                }

                EventBus.getDefault().post(NoticeNewUserAwardDialogDismissEvent())
            } ?: response.errorResponse?.let {
                toast(it.errorMessage)
            }
        }
    }

    private fun requestUserInfo(isInterceptor: Boolean) {
        // 限制频繁请求用户数据（限制时间为30s）
        authorizationViewModel.queryUserInfo(AuthorizationBaseRequest()).observeForever { response ->
            /* 使用observeForever而没有使用observe是因为，当前页面不显示的时候，不会即时回调，要返回到该页面在回调 */
            response.response?.let {
                val currentUserCode = it.data.userCode
                val historyUserCode = Poseidon.getString(CommonConstant.SpKey.USER_CODE, "")
                if (isInterceptor && historyUserCode != currentUserCode) {
                    // 401/403授权异常并且登录的非同一个账户，清除栈
                    EventBus.getDefault().post(MainSwitchTabEvent(0))
                    ARouter.getInstance().build(Router.ActivityScope.MAIN_ACTIVITY).navigation()
                } // 非授权异常或者登录的是同一个账户，停留在登录前的页面
                LoginInvalidInterceptor.clearLoginInterceptorCode() // 清理401/403拦截数据
                Cache.userInfo = it.data.convert()
                EventBus.getDefault().post(LoginUserSuccessEvent())

                // 登录成功，通知RN
                val params = Arguments.createMap().apply {
                    putString("state", "login")
                    Cache.userInfo.apply {
                        val jsonString = Json.encodeToString(this)
                        putString("user", jsonString)
                    }
                }
                emitReactNativeEvent("UserStateChanged", params)

            } ?: response.errorResponse?.let {
                val code = it.errorType
                if (code == 401 || code == 403) {
                    LoginInvalidInterceptor.invalidLoginInterceptorDeal(String.format("%d", code))
                    Poseidon.putString(CommonConstant.SpKey.ORDER_SEARCH_HISTORY, "")
                    EventBus.getDefault().post(ClearSearchHistoryEvent())
                    EventBus.getDefault().post(LoginOutEvent())
                    Poseidon.putString(CommonConstant.SpKey.AUTHORIZATION, "")
                    Cache.userInfo = null
                } else {
                    toast(it.errorMessage)
                }
            }
        }
    }

    /**
     * 移除灰度滤镜
     */
    private fun removeGrayScaleFilter() {
        if (Poseidon.getBoolean(CommonConstant.SpKey.SYSTEM_IS_GRAY_STYLE)) {
            window.decorView.removeGrayscaleFilter()
        }
    }

    private fun jumpMyCardPackages() {
        if (LoginJumpUtils.isLoginJump(this, false)) {
            allowJumpValueCard()
        }
    }

    /**
     * 判断是否允许跳转储值卡
     */
    private fun allowJumpValueCard() {
        userViewModel.getValueCardRecordInfo().observe(this) {
            if (it.errorResponse?.errorType == 401 || it.errorResponse?.errorType == 403) {
                //不处理
            } else if (it.response == null) {
                val isAllow = Poseidon.getBoolean(CommonConstant.SpKey.IS_VALUE_CARD_ALLOW)
                if (isAllow) {
                    valueCardAuthorization()
                } else {
                    showValueCardDialog()
                }
            } else {
                if (it.response?.data == false) {
                    showValueCardDialog()
                } else {
                    valueCardAuthorization()
                }
            }
        }
    }

    private fun showValueCardDialog() {
        val dialog = ValueCardFirstDialogFragment.instance()
        dialog.show(supportFragmentManager, object : ValueCardFirstDialogFragment.OnDialogListener {
            override fun onSure() {
                userViewModel.getValueCardReport().observe(this@IndexActivity) {
                    it.response?.let {
                        Poseidon.putBoolean(CommonConstant.SpKey.IS_VALUE_CARD_ALLOW, true)
                    }
                }
                valueCardAuthorization()
            }

            override fun onCancel() {
                finish()
            }

        })
    }

    /***
     * 储值卡实名认证
     */
    private fun valueCardAuthorization() {
        if (!Poseidon.getBoolean(CommonConstant.SpKey.SYSTEM_IS_ENABLEREALNAMEAUTHN)) {
            jumpValueCard()
            return
        }

        if (Cache.userInfo?.realNameAuth == true) {
            jumpValueCard()
        } else {
            //当前页面处于前台是才能调用
            RealNameAuthorizationDialog(
                RealNameAuthorizationDialog.RealNameAuthorizationShowType.CREATE,
                block = {
                    if (it == RealNameAuthorizationEvent.RealNameAuthorizationEventType.CREATE) {
                        valueCardAuthorization()
                    }
                },
                dissmissBlock = {
                    finish()
                }
            ).open(supportFragmentManager)
        }
    }

    /**
     * 跳转储值卡
     */
    private fun jumpValueCard() {
        userViewModel.getValueCardSwitch().observeForever {
            ARouter.getInstance().build(Router.ActivityScope.cardPackages).withFlags(1)
                .withBoolean(CommonConstant.BundleKey.SWITCH_SHOW, it.response?.data == true).navigation()
//            finish()
        }
    }

    private fun Fragment?.convertFragmentToName(): String = when (this) {
        is MainFragment -> "首页"
        is MarketHomeFragment -> "商城"
        is MirrorStoreIndexFragment -> "门店"
        is ShoppingCartFragment -> "购物车"
        else -> "我的"
    }

    override fun onResume() {
//        mainViewModel.isGaussian.value = false
        if (mNowChoosePageIndex == 4) {
            notificationRnResume()
        }

        blockOnResume?.invoke()
        super.onResume()
        this.window.decorView.post {
            try {
                val data = getClipboardData()
                if (data.isNotEmpty()) {
                    val decodeData = data.urlDecode()
                    val jumpEntity = jsonInit().decodeFromString<JumpClipboardEntity>(decodeData)
                    val linkType = jumpEntity.data?.linkType
                    linkType?.let { jumpNewAction(it, jumpEntity.data?.skipValue) }
                }
            } catch (ignore: Exception) {
            }
        }
    }

    override fun getClipboardData(): String {
        val clipboardManager = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clipData = clipboardManager.primaryClip
        val item = clipData?.getItemAt(0)
        val copyText = item?.text.toString()
        if (copyText.isNotEmpty()) {
            //清理
            clipboardManager.setPrimaryClip(ClipData.newPlainText("", ""))
        }
        return copyText
    }

    /**
     * 暂时不需要实现，主要用于我的fragment，修复报错问题
     */
    override fun invokeDefaultOnBackPressed() {

    }

    private fun emitReactNativeEvent(eventName: String, params: WritableMap) {
        val mainApplication = application as MainApplication
        mainApplication.reactNativeHost.reactInstanceManager?.currentReactContext?.getJSModule(
            DeviceEventManagerModule.RCTDeviceEventEmitter::class.java
        )?.emit(eventName, params)
    }

    /**
     * 进入逛店详情
     */
    private fun jumpShopAround(hasRequestDistance: Boolean = false, isUserAutoClick: Boolean = false) {

        if (!isUserAutoClick) {
            //如果关闭自动进入逛店，则不进入
            val isAutoIntoShopDetail = Poseidon.getBoolean(CommonConstant.SpKey.IS_AUTO_INTO_SHOP_AROUND_DETAIL, true)
            if (!isAutoIntoShopDetail) {
                return
            }
        }

        aiLocationManage.setLocationCallback(object : LocationCallback {
            override fun isLocationSuccess(isLocation: Boolean, data: LocationManage.AiLocationCity) {
                Log.d("jumpShopAround", "isLocationSuccess  =$isLocation")

                var locationCityData = data
                if (!isLocation) {
                    locationCityData = aiLocationManage.lastLocationData
                }

                if (hasRequestDistance) {
                    intoShopAroundDetail(locationCityData, isUserAutoClick)
                } else {
                    shopAroundHomeViewModel.doGetLocationMode(
                        ShopAroundLocationRequest(
                            glatitude = locationCityData.latitude.toString(),
                            glongitude = locationCityData.longitude.toString()
//                            glatitude = "33",
//                            glongitude = "67"
                        )
                    ).observe(this@IndexActivity) {
                        it.response?.let {
                            Log.d("jumpShopAround", "response Success")
                            val storeVisitMode = it.data.storeVisitMode
                            aiLocationManage.storeVisitMode = storeVisitMode
                            when (storeVisitMode) {
                                "ENTER" -> {
                                    //进入逛店
                                    intoShopAroundDetail(locationCityData, isUserAutoClick)
                                }

                                "OPTIONAL" -> {
                                    //线上逛店+ai ，不自动进入
                                }

                                else -> {
                                    if (unicornNavigatorViewModel.storeVisitMode.value != "NONE") {
                                        //您所在地附近暂时没有门店哦，即将切换AI模式.
                                        ShopAroundCloseAlert.showIfNotOpen(supportFragmentManager,
                                            object : ShopAroundCloseAlert.OnClickListener {
                                                override fun click() {
                                                    unicornNavigatorViewModel.storeVisitMode.value = "NONE"
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        })
        if (aiLocationManage.hasPermission()) {
            aiLocationManage.requestAiLocation()
        } else {
            if (isUserAutoClick) {
                ShopAroundRequestLocationDialog().open(fragmentManager = supportFragmentManager, onClickListener = object :
                    OnClickListener {
                    override fun isOpenCallback(isOpen: Boolean) {
                        if (isOpen) {
                            if (!Poseidon.getBoolean(
                                    CommonConstant.SpKey.HAS_SHOW_LOCATION_ALERT,
                                    false
                                )
                            ) {
                                Poseidon.putBoolean(
                                    CommonConstant.SpKey.HAS_SHOW_LOCATION_ALERT,
                                    true
                                )
                                aiLocationManage.requestAiLocation()
                            } else {
                                startActivity(Intent().apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    action = "android.settings.APPLICATION_DETAILS_SETTINGS"
                                    data = Uri.fromParts(
                                        "package",
                                        this@IndexActivity.packageName,
                                        null
                                    )
                                })
                            }
                        }
                    }
                })
            }
        }
    }

    private fun intoShopAroundDetail(data: LocationManage.AiLocationCity, isUserAutoClick: Boolean) {
        ARouter
            .getInstance()
            .build(Router.ActivityScope.storeAroundActivity)
            .withParcelable(CommonConstant.BundleKey.SHOP_AROUND_LOCATION_DATA, data)
            .withBoolean(CommonConstant.BundleKey.SHOP_AROUND_IS_AUTO_INTO, !isUserAutoClick)
            .navigation()
    }
}

@Composable
private fun MainComponent(
    mainViewModel: MainViewModel = viewModel(),
    unicornNavigatorViewModel: UnicornNavigatorViewModel = viewModel(),
    onClickIntoShopAround: () -> Unit,
    onAdvDismissListener: () -> Unit,
    onItemClickListener: (Int, Fragment?, Fragment?) -> Unit
) {
    val currentTabIndex by remember { mainViewModel.currentTabIndex }
    val context = LocalContext.current
    val previousFragment by remember { mainViewModel.previousFragment }
    val currentFragment by remember { mainViewModel.currentFragment }
    var doubleClickCount by remember { mutableIntStateOf(0) }
    val storeVisitMode = remember {
        unicornNavigatorViewModel.storeVisitMode
    }

    Box {
        var unicornNavigatorHeight by remember { mutableStateOf(0.dp) }
        val density = LocalDensity.current

        Box(modifier = Modifier) {
            var isBetaUser by remember { mutableStateOf(false) }

            val padding = if (isBetaUser) unicornNavigatorHeight - 14.dp else unicornNavigatorHeight

            /* Fragment 容器 */
            AndroidView(
                factory = { context ->
                    FragmentContainerView(context).apply {
                        id = R.id.activity_main_container
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = if (0.dp >= padding) 0.dp else padding)
                    .background(color = Color.White),
            )

            LaunchedEffect(Unit) {
                isBetaUser = Poseidon.getBoolean(CommonConstant.SpKey.IS_AI_BETA_USER, false)
            }

            /* 底部导航栏 */
            UnicornNavigatorView(
                onItemClickListener = { isClickSelf, currentTabIndex ->
                    trojan.debug("isClickSelf: $isClickSelf -> currentTabIndex: $currentTabIndex")

                    mainViewModel.updateCurrentTabIndex(currentTabIndex)

                    if (isClickSelf) {
                        EventBus.getDefault().post(ClickUnicornNavigatorItemSelfToRefreshShoppingCartEvent())
                        if (doubleClickCount in 0 until 1) {
                            doubleClickCount++
                        } else {
                            doubleClickCount = 0
                            EventBus.getDefault().post(UnicornNavigatorItemClickSelfEvent(currentTabIndex = currentTabIndex))
                        }
                    }
                },
                onClickAi = {
                    if (storeVisitMode.value == "NONE") {
                        ARouter
                            .getInstance()
                            .build(Router.ActivityScope.aiConversationActivity)
                            .navigation()

                        clickTrack {
                            buildJsonObject {
                                put("Component", "底导AI助手")
                            }
                        }
                    } else {
                        onClickIntoShopAround.invoke()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .onGloballyPositioned {
                        unicornNavigatorHeight = with(density) {
                            val height = it.size.height.toDp() - 3.dp
                            if (0.dp >= height) {
                                0.dp
                            } else {
                                height
                            }
                        }
                    }
            )
        }

        /* 亲情卡提示 */
        val familyCardGuideBean by remember { mainViewModel.familyCardGuideBean }
        val familyCardGuideCountDownTime by remember { mainViewModel.familyCardGuideCountDownTime }

        familyCardGuideBean?.let {
            Column(
                modifier = Modifier
                    .padding(bottom = unicornNavigatorHeight, end = 16.dp)
                    .width(310.dp)
                    .aspectRatio(310f / 42f)
                    .align(Alignment.BottomEnd)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .shadow(
                            elevation = 10.dp,
                            shape = RoundedCornerShape(4.dp),
                            clip = true,
                            spotColor = Color(0x10000000),
                            ambientColor = Color(0x10000000)
                        )
                        .background(color = Color.White)
                        .padding(horizontal = lego_design_spacing_xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LegoText(
                        text = "收到\u0020${it.num}\u0020张西西弗亲情卡\u0020请在\u0020${familyCardGuideCountDownTime}\u0020内领取",
                        attribute = lego_design_label_03_400,
                        color = lego_design_color_text_icon_black_2,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )

                    Icon(
                        imageVector = Lego.Default.CloseRegular(),
                        contentDescription = null,
                        tint = lego_design_color_text_icon_black_3,
                        modifier = Modifier
                            .padding(start = lego_design_spacing_xxs)
                            .width(16.dp)
                            .aspectRatio(1f)
                            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                                Poseidon.putBoolean(CommonConstant.SpKey.RECENT_NEW_FAMILY_CARD, true)
                                mainViewModel.insertFamilyCardGuide(null)
                            }
                    )
                }
                Image(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_main_rectangle_to_down),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(end = lego_design_spacing_s)
                        .width(16.dp)
                        .height(8.dp)
                        .align(Alignment.End)
                )
            }

            LaunchedEffect(Unit) {
                while (true) {
                    delay(1000)
                    mainViewModel.getDayHourMinuteSecond()
                }
            }
        }

        val currentIndex = remember {
            unicornNavigatorViewModel.currentIndex
        }

        if (currentIndex.value != 4 && storeVisitMode.value != "NONE") {
            //显示Ai入口
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomEnd) {
                val composition by rememberLottieComposition(LottieCompositionSpec.Asset("ai_tab_bar_icon.json"))
                val animation = rememberLottieAnimatable()
                Box(
                    modifier = Modifier
                        .padding(bottom = 108.dp)
                        .width(54.dp)
                        .height(50.dp)
                        .shiftShadow(attribute = lego_design_shadow_l_ongray)
                        .background(
                            Color(0xE6FFFFFF),
                            shape = RoundedCornerShape(topStart = 48.dp, bottomStart = 48.dp)
                        )
                   ,
                    contentAlignment = Alignment.CenterStart
                ) {
                    LottieAnimation(
                        composition = composition,
                        progress = { animation.progress },
                        modifier = Modifier
                            .padding(start = lego_design_spacing_xs)
                            .size(32.dp)
                            .clickableNoInteraction {
                                ARouter
                                    .getInstance()
                                    .build(Router.ActivityScope.aiConversationActivity)
                                    .navigation()

                                clickTrack {
                                    when (currentIndex.value) {
                                        0 -> {
                                            buildJsonObject {
                                                put("Page", "首页")
                                                put("Component", "首页—AI悬浮")
                                            }
                                        }

                                        1 -> {
                                            buildJsonObject {
                                                put("Page", "首页")
                                                put("Component", "商城—AI悬浮")
                                            }
                                        }

                                        2 -> {
                                            buildJsonObject {
                                                put("Page", "首页")
                                                put("Component", "逛店—AI悬浮")
                                            }
                                        }

                                        else -> {
                                            buildJsonObject {
                                                put("Page", "首页")
                                                put("Component", "购物车—AI悬浮")
                                            }
                                        }
                                    }
                                }
                            }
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
            }
        }


        val isShowAdvOrSplash by remember { mainViewModel.isShowAdvOrSplash }

        when (isShowAdvOrSplash) {
            MainViewModel.ShowWhich.ADV -> {
                /* 开屏广告 */
                val mAssociatedWordEntity by remember { mainViewModel.mAssociatedWordEntity }

                AnimatedVisibility(null != mAssociatedWordEntity) {
                    mAssociatedWordEntity?.let {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { context ->
                                AdView(context).apply {
                                    setViewData(it, object : AdView.AdViewListener {
                                        override fun dismiss() {

                                            onAdvDismissListener()
                                            mainViewModel.setAdEntity(null)
                                        }
                                    })
                                }
                            }
                        )
                    }
                }
            }

            MainViewModel.ShowWhich.SPLASH -> {
                /* 闪屏动画 */
                var isSplashVisible by remember { mutableStateOf(true) }
                val alpha by animateFloatAsState(
                    targetValue = if (isSplashVisible) 1f else 0f,
                    label = "",
                    animationSpec = tween(durationMillis = 1000)
                )

                Box(modifier = Modifier.alpha(alpha)) {
                    SplashComponent()
                }

                LaunchedEffect(Unit) {
                    delay(1000)
                    isSplashVisible = false
                }
            }

            MainViewModel.ShowWhich.UNDEFINED -> {}
        }
    }

    /* 模拟双击效果，双击间隔 300ms */
    LaunchedEffect(doubleClickCount) {
        if (1 == doubleClickCount) {
            launch {
                delay(300)
                doubleClickCount = 0
            }
        }
    }

    LaunchedEffect(currentTabIndex) {
        if (context is FragmentActivity) {
            mainViewModel.attachFragment(
                position = currentTabIndex,
                fragmentManager = context.supportFragmentManager,
                containerId = R.id.activity_main_container
            )
        }

        onItemClickListener(currentTabIndex, previousFragment, currentFragment)
    }
}

