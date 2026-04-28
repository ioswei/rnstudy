package com.sisyphe.mobile

import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.ShortcutManager
import android.os.Bundle
import android.os.CountDownTimer
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.ActivityOptionsCompat
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.FocusCardViewViewModel
import com.gaea.viewModel.PreferenceViewModel
import com.gaea.viewModel.ReadViewModel
import com.gaea.viewModel.WorkManagerViewModel
import com.poseidon.Poseidon
import com.sensorsdata.analytics.android.sdk.SensorsDataAPI
import com.sisyphe.authorization.Authorization
import com.sisyphe.config.SisypheConfig
import com.sisyphe.framework.Cache
import com.sisyphe.framework.IPreferenceInterface
import com.sisyphe.framework.manager.LocationManage
import com.sisyphe.framework.manager.LocationManage.LocationCallback
import com.sisyphe.framework.manager.ScreenAdManage
import com.sisyphe.gaea.pojo.request.ShopAroundLocationRequest
import com.sisyphe.gaea.pojo.response.AdConfigResponse
import com.sisyphe.gaea.pojo.response.ProtocolUpdateResponseX
import com.sisyphe.login.LoginUtils
import com.sisyphe.mobile.activity.IndexActivity
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundHomeViewModel
import com.sisyphe.mobile.component.SplashComponent
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.versionName
import com.sisyphe.ui.OneKeyLoginUtils
import com.sisyphe.ui.ThirdPartUtils
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject


@SuppressLint("CustomSplashScreen")
@AndroidEntryPoint
class SplashActivity : AppCompatActivity() {

    private val preferenceViewModel: PreferenceViewModel by viewModels()

    private val focusCardViewViewModel: FocusCardViewViewModel by viewModels()

    private val workManagerViewModel: WorkManagerViewModel by viewModels()

    private val shopAroundHomeViewModel: ShopAroundHomeViewModel by viewModels()

    private val readViewModel: ReadViewModel by viewModels()

    private var aiLocationManage: LocationManage = LocationManage(activity = this)

    @Inject
    lateinit var preferenceInterface: IPreferenceInterface

    private val mScreenAdManage by lazy { ScreenAdManage() }

    /**
     * 倒计时是否结束
     */
    private var isCountDownDone = false

    /**
     * 是否触发了进入主页
     */
    private var isIntoMain = false


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                lightScrim = android.graphics.Color.TRANSPARENT,
                darkScrim = android.graphics.Color.TRANSPARENT,
                detectDarkMode = { true }),
        )
        aiLocationManage.initPermissionLauncherListener()
        setContent {
            SplashComponent()
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        Poseidon.putString(CommonConstant.EXTRA_VERSION_NAME, versionName())

        //切勿删除，用于标记镜像店（问闻书店）热门主题是否可以被允许更换分页数据（每次允许展示不同的10条）
        Poseidon.putBoolean(CommonConstant.SpKey.ALLOW_SWTICH_TEN_HOT_THEME, true)

        // 网络延迟请求时间
        Poseidon.putLong(CommonConstant.SpKey.NETWORK_DELAY_TIME, 0L)
        Poseidon.putBoolean(CommonConstant.SpKey.NETWORK_DELAY_ACTIVITY_IS_START, false)

        val shortcutManager = getSystemService(ShortcutManager::class.java)
        shortcutManager.removeAllDynamicShortcuts()

        dealRequest()

        Initializer.init(this.application)
    }

    private fun dealRequest() {


        //用户协议更新
        val protocolUpdateDeferred = lifecycleScope.async { preferenceViewModel.protocolUpdateWithoutSchedule() }
        protocolUpdateDeferred.start()
        //同步处理
        lifecycleScope.launch(Dispatchers.IO) {
            val protocolResponse = protocolUpdateDeferred.await()
            withContext(Dispatchers.Main) {
                //异步处理（时间，显示模式，活动配置）
                SplashPreRequest.preRequest(
                    workManagerViewModel = workManagerViewModel,
                    readViewModel = readViewModel,
                    focusCardViewViewModel = focusCardViewViewModel
                )
                //处理协议
                Poseidon.putObject(
                    CommonConstant.SpKey.RECENT_PROTOCOL_DATA,
                    protocolResponse.response ?: ProtocolUpdateResponseX(data = ProtocolUpdateResponseX.DataBean())
                )
                preferenceInterface.extractProtocolUpdate(this@SplashActivity, true, protocolResponse, block = { isAgree ->
                    if (isAgree) {
                        SensorsDataAPI.sharedInstance().profileSet("Adsource", Cache.userInfo?.userCode)
                        SensorsDataAPI.sharedInstance().profileSet("Adsource", Cache.userInfo?.userCode)
                        //接口执行完后
                        skip()
                    } else {
                        //不同意协议（游客模式）
                        intoTouristActivity()
                        finish()
                    }
                })
            }
        }
    }

    private fun skip() {
        if ((intent == null) || !(intent.getBooleanExtra(CommonConstant.BundleKey.LONG_CLICK_APP_LOGO, false))) {
            jumpPage()
        } else {
            when (val type = intent.getIntExtra(CommonConstant.BundleKey.LONG_CLICK_APP_LOGO_TYPE, 0)) {
                LogoClickType.TYPE_CLICK_SEARCH.type -> {
                    holdDownDesktopIcon(type)
                }

                LogoClickType.TYPE_CLICK_SCAN.type -> {
                    holdDownDesktopIcon(type)
                }

                LogoClickType.TYPE_CLICK_CODE.type -> {
                    initAuthorization()
                    holdDownDesktopIcon(type)
                }

                else -> jumpPage()
            }
            finish()
        }
    }

    /**
     * 桌面图标长按入口
     * type 1搜图书 2扫一扫 3会员码
     */
    private fun holdDownDesktopIcon(type: Int) {
        ARouter.getInstance()
            .build(Router.ActivityScope.MAIN_ACTIVITY)
            .withInt(CommonConstant.BundleKey.LONG_CLICK_APP_LOGO_TYPE, type)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
            .navigation()
    }

    /**
     * 初始化登录组件
     */
    private fun initAuthorization() {
        Authorization.init(
            SisypheConfig.USER_CENTER_TRAFFIC_ID,
            SisypheConfig.ENV,
            thirdPartBlock = {},
            oneKeyBlock = {}
        )
        Poseidon.putString(CommonConstant.SpKey.PRINCE_GIO_FROM_KEY, "")
        try {
            LoginUtils.init(this.application, SisypheConfig.DEBUG)
            ThirdPartUtils.init(this, SisypheConfig.DEBUG)
            OneKeyLoginUtils.init(this, SisypheConfig.DEBUG)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * 跳转逻辑，有广告跳转广告，无广告直接进首页
     */
    private fun jumpPage() {
        //如果有权限，3s内请求定位数据
        val isGetLocationPermission = aiLocationManage.checkLocationPermissionStatus()
        //门店逛店定位优先级
        if (isGetLocationPermission == LocationManage.LocationPermissionStatus.WHILE_IN_USE||isGetLocationPermission == LocationManage.LocationPermissionStatus.ALWAYS_ALLOW) {
            startCountDown()
            aiLocationManage.setLocationCallback(object : LocationCallback {
                override fun isLocationSuccess(isLocation: Boolean, data: LocationManage.AiLocationCity) {
                    shopAroundHomeViewModel.doGetLocationMode(
                        ShopAroundLocationRequest(
                            glatitude = data.latitude.toString(),
                            glongitude = data.longitude.toString()
                        )
                    ).observe(this@SplashActivity) {
                        it.response?.let {
                            if (!isCountDownDone) {
                                isIntoMain = true
                                val storeVisitMode = it.data.storeVisitMode
                                aiLocationManage.storeVisitMode = storeVisitMode
                                when (storeVisitMode) {
                                    "ENTER" -> {
                                        //进入逛店
                                        getShowAdOrMain(true)
                                    }

                                    "OPTIONAL" -> {
                                        //线上逛店+ai
                                        getShowAdOrMain()

                                    }

                                    else -> {
                                        //显示ai
                                        getShowAdOrMain()
                                    }
                                }
                            }

                        }
                    }
                }
            })


            aiLocationManage.requestAiLocation()

            //请求门店位置
        } else {
            getShowAdOrMain()
        }
    }


    private fun getShowAdOrMain(isIntoShopAround: Boolean = false) {
        isIntoMain = true
        if (!mScreenAdManage.whetherNeedRequestAd()) {
            intoMainActivity(isIntoShopAround)
            return
        }
        val adBean = Poseidon.getObject(CommonConstant.BundleKey.AD_BEAN, AdConfigResponse.AssociatedWordEntity::class.java)
        if (adBean != null && adBean.operationPositionPatternUrl.isNotEmpty()) {
            intoAdActivity(adBean, isIntoShopAround)
        } else {
            intoMainActivity(isIntoShopAround)
        }
    }


    /**
     * 跳转到广告页面
     */
    private fun intoAdActivity(bean: AdConfigResponse.AssociatedWordEntity?, isIntoShopAround: Boolean = false) {
        ARouter.getInstance()
            .build(Router.ActivityScope.MAIN_ACTIVITY)
            .withParcelable(CommonConstant.BundleKey.AD_BEAN, bean)
            .withTransition(0, 0) // 取消动画
            .withBoolean(CommonConstant.BundleKey.isIntoShopAround, isIntoShopAround)
            .navigation()
    }

    /**
     * 游客模式
     */
    private fun intoTouristActivity() {
        val intent = Intent(this, TouristActivity::class.java)
        startActivity(intent)
    }

    /**
     * 进入主界面
     */
    private fun intoMainActivity(isIntoShopAround: Boolean = false) {
        val intent = Intent(this, IndexActivity::class.java).apply {
            putExtra(CommonConstant.BundleKey.SOURCE_FROM, true)
            putExtra(CommonConstant.BundleKey.isIntoShopAround, isIntoShopAround)
        }

        val options = ActivityOptionsCompat.makeCustomAnimation(this, R.anim.fragment_fade_in, R.anim.fragment_fade_out)
        ActivityCompat.startActivity(this, intent, options.toBundle())
        this.finish()
    }

    enum class LogoClickType(val type: Int, val value: String) {
        TYPE_CLICK_SEARCH(1, "搜图书"),
        TYPE_CLICK_SCAN(2, "扫一扫"),
        TYPE_CLICK_CODE(3, "会员码"),
    }


    /**
     * 开启倒计时
     */
    private fun startCountDown() {
        // 定义倒计时的总时长（毫秒）和每次计数的间隔（毫秒）
        val totalTime = 3000L // 60 秒
        val interval = 1000L // 1 秒

        object : CountDownTimer(totalTime, interval) {
            override fun onTick(millisUntilFinished: Long) {
            }

            override fun onFinish() {
                // 倒计时结束时的操作
                isCountDownDone = true
                if (!isIntoMain) {
                    getShowAdOrMain()
                }
            }
        }.start()
    }
}