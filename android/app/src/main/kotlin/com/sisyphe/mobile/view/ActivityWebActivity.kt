package com.sisyphe.mobile.view

import android.Manifest
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.FocusCardViewViewModel
import com.gaea.viewModel.MarketViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ReadViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.gaea.viewModel.UserViewModel
import com.gyf.immersionbar.ImmersionBar
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.poseidon.Poseidon
import com.sisyphe.CalendarEntity
import com.sisyphe.authorization.Authorization
import com.sisyphe.authorization.retrofit.AuthorizationViewModel
import com.sisyphe.framework.IMarketDialogGlue
import com.sisyphe.framework.IMirrorDialogGlue
import com.sisyphe.framework.IOneKeyAddCartDialogGlue
import com.sisyphe.framework.IPreferenceInterface
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.dialog.PermissionDescriptionDialog
import com.sisyphe.framework.dialog.PermissionDescriptionDialogHelper
import com.sisyphe.framework.event.LoginUserSuccessEvent
import com.sisyphe.framework.event.ShareSuccessEvent
import com.sisyphe.framework.utils.onBackPressed
import com.sisyphe.framework.view.hybrid.SisypheX5WebView
import com.sisyphe.login.event.LoginBindPhoneEvent
import com.sisyphe.login.event.LoginInfoEvent
import com.sisyphe.login.event.LoginResultEvent
import com.sisyphe.market.dialog.UploadImageDialog
import com.sisyphe.market.home.view.grid.CalendarReminderUtils
import com.sisyphe.mobile.tool.AndroidBug5497Workaround
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.getMarketingTool
import com.sisyphe.toolkit.getMarketingToolShare
import com.sisyphe.toolkit.getPrinceWeb
import com.sisyphe.toolkit.versionName
import com.sisyphe.ui.ThirdPartEvent
import com.sisyphe.webview.api.SISWeb
import com.sisyphe.webview.x5.webview.DefaultSISX5WebView
import com.tencent.smtt.export.external.interfaces.IX5WebChromeClient
import com.troy.Trojan
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import org.json.JSONObject
import java.net.URI
import java.text.SimpleDateFormat
import java.util.Locale
import javax.inject.Inject

@Route(path = Router.ActivityScope.activityWebActivity, name = "活动链接")
@AndroidEntryPoint
class ActivityWebActivity : AppCompatActivity() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private val authorizationViewModel: AuthorizationViewModel by viewModels()

    private val focusCardViewModel: FocusCardViewViewModel by viewModels()

    private val userViewModel: UserViewModel by viewModels()

    private val readViewModel: ReadViewModel by viewModels()

    val productViewModel: ProductViewModel by viewModels()

    val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    private val marketViewModel: MarketViewModel by viewModels()

    @Inject
    lateinit var mPreferenceInterface: IPreferenceInterface

    @Autowired(name = Glue.productDetailDialog)
    lateinit var skuBottomSheetGlue: IProductDetailDialogGlue

    @Autowired(name = Glue.oneKeyAddCartDialog)
    lateinit var oneClickAddCartDialogGlue: IOneKeyAddCartDialogGlue

    @Autowired(name = Glue.mirrorDialogGlue)
    lateinit var mirrorDialogGlue: IMirrorDialogGlue

    @Autowired(name = Glue.medalDetailDialogGlue)
    lateinit var marketDialogGlue: IMarketDialogGlue

    private var from: String? = ""

    @Autowired(name = CommonConstant.BundleKey.COME_FROM_INFO)
    @JvmField
    var scene: CommonConstant.Scene? = CommonConstant.Scene.ACTIVITY_LINK

    @Autowired(name = CommonConstant.BundleKey.HYBRID_URL)
    @JvmField
    var url: String = ""

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_ID)
    @JvmField
    var id: String = ""

    @Autowired(name = CommonConstant.BundleKey.SOURCE_NAME)
    @JvmField
    var previousSourceName: String? = null

    lateinit var webView: SisypheX5WebView

    lateinit var jsBridge: com.sisyphe.mobile.MarketingJsBridge

    private lateinit var videoView: FrameLayout

    private var mCustomView: View? = null

    private var mCallback: IX5WebChromeClient.CustomViewCallback? = null

    private var isFullPlay = false

    private var mRemindTimeStamp = ""

    var canBack = true

    /**
     *  活动日历添加可配置
     */
    private var mCalendarEntity: CalendarEntity? = null

    private var refreshTag = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        from = Poseidon.getString(CommonConstant.SpKey.PRINCE_GIO_FROM_KEY, "")
        // 沉浸式
        ImmersionBar.with(this@ActivityWebActivity)
            .statusBarDarkFont(true)
            .init()

        ARouter.getInstance().inject(this)

        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }

        onBackPressed {
            if (isFullPlay) {
                mCallback?.onCustomViewHidden()
                return@onBackPressed
            }
            checkActivityStack()
            if (canBack) {
                finish()
            } else {
                webView.evaluateJavascript("javascript:__register__native__api.onNavigationBack()") {}
            }
        }

        val x5WebView = SisypheX5WebView(this)
        webView = SISWeb.withX5(this)
            .setWebView(DefaultSISX5WebView(x5WebView))
            .setWebViewClient(x5WebView.webViewClient as SisypheX5WebView.SisypheWebViewClient)
            .setWebChromeClient(x5WebView.webChromeClient as SisypheX5WebView.SisypheWebChromeClient)
            .build().webViewHolder.webView as SisypheX5WebView

        jsBridge = com.sisyphe.mobile.MarketingJsBridgeImpl(
            activity = this@ActivityWebActivity,
            viewModel = authorizationViewModel,
            focusCardViewModel = focusCardViewModel,
            productViewModel = productViewModel,
            shoppingCartViewModel = shoppingCartViewModel,
            marketViewModel = marketViewModel,
            userViewModel = userViewModel,
            readViewModel = readViewModel,
            currentUrl = getLoadUrl(isNeedToken = false),
            scene = scene ?: CommonConstant.Scene.ACTIVITY_LINK,
            oneClickAddCartDialogGlue = oneClickAddCartDialogGlue,
            onInvokedCallbackListener = { functionType, functionName, functionParams ->
                when (functionType) {
                    com.sisyphe.mobile.MarketingJsBridgeImpl.FunctionType.NO_PARAMS -> {
                        lifecycleScope.launch(Dispatchers.IO) {
                            withContext(Dispatchers.Main) {
                                webView.evaluateJavascript("javascript:__register__native__api.${functionName}()") {}
                            }
                        }
                    }

                    com.sisyphe.mobile.MarketingJsBridgeImpl.FunctionType.GET_SOURCE_FROM -> {
                        lifecycleScope.launch(Dispatchers.IO) {
                            withContext(Dispatchers.Main) {
                                webView.evaluateJavascript("javascript:__register__native__api.${functionName}(\"${previousSourceName}\")") {}
                            }
                        }
                    }

                    com.sisyphe.mobile.MarketingJsBridgeImpl.FunctionType.GET_VERSION -> {
                        lifecycleScope.launch(Dispatchers.IO) {
                            withContext(Dispatchers.Main) {
                                webView.evaluateJavascript("javascript:__register__native__api.${functionName}(\"${versionName(inBuildVersion = false, splitSymbol = ".")}\")") {}
                            }
                        }
                    }

                    com.sisyphe.mobile.MarketingJsBridgeImpl.FunctionType.GET_LOCAL_POS -> {
                        lifecycleScope.launch(Dispatchers.IO) {
                            withContext(Dispatchers.Main) {
                                webView.evaluateJavascript("javascript:__register__native__api.${functionName}(\'$functionParams\')") {}
                            }
                        }
                    }

                    com.sisyphe.mobile.MarketingJsBridgeImpl.FunctionType.GET_CITY -> {
                        lifecycleScope.launch(Dispatchers.IO) {
                            withContext(Dispatchers.Main) {
                                webView.evaluateJavascript("javascript:__register__native__api.${functionName}(\'$functionParams\')") {}
                            }
                        }
                    }

                    com.sisyphe.mobile.MarketingJsBridgeImpl.FunctionType.GET_UUID -> {
                        lifecycleScope.launch(Dispatchers.IO) {
                            withContext(Dispatchers.Main) {
                                webView.evaluateJavascript("javascript:__register__native__api.${functionName}(\'$functionParams\')") {}
                            }
                        }
                    }

                    com.sisyphe.mobile.MarketingJsBridgeImpl.FunctionType.GENERAL_CONFIG -> {
                        lifecycleScope.launch(Dispatchers.IO) {
                            withContext(Dispatchers.Main) {
                                webView.evaluateJavascript("javascript:__register__native__api.${functionName}(\'$functionParams\')") {}
                            }
                        }
                    }

                    com.sisyphe.mobile.MarketingJsBridgeImpl.FunctionType.USER_INFO -> {
                        lifecycleScope.launch(Dispatchers.IO) {
                            withContext(Dispatchers.Main) {
                                webView.evaluateJavascript("javascript:__register__native__api.${functionName}(\'$functionParams\')") {}
                            }
                        }
                    }
                }
            },
            onActionBarVisibilityListener = {
                systemBarAppearance {
                    systemWindowFits(it)
                    statusBarColor(Color.WHITE)
                    statusBarIconAppearance(SystemBarIconAppearance.BLACK)
                }
            },
            onBackPressedCallbackListener = {
                finish()
            },
            onScreenShotCallbackListener = {
                if (!it) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            },
            onToggleNavigationBackListenStatus = {
                canBack = it
            },
            mirrorDialogGlue = mirrorDialogGlue,
            marketDialogGlue = marketDialogGlue,
            skuBottomSheetGlue = skuBottomSheetGlue,
            mFragmentManager = supportFragmentManager,
            addPhoneCalendar = {
                mRemindTimeStamp = ""
                mCalendarEntity = it
                joinPhoneCalendarConfig(mRemindTimeStamp, mCalendarEntity)
            },
            requestUploadImage = { maxInt ->
                if (LoginJumpUtils.isLoginJump(this, true)) {
                    //请求上传图片，相册或者相机
                    val functionName = "uploadPicture"
                    UploadImageDialog(
                        { content ->
                            lifecycleScope.launch(Dispatchers.IO) {
                                withContext(Dispatchers.Main) {
                                    webView.evaluateJavascript("javascript:__register__native__api.${functionName}(\'$content\')") {}
                                }
                            }
                        }, maxInt
                    ).open(supportFragmentManager)
                }
            }
        ).apply {
            sourceName = previousSourceName ?: ""
        }

        webView.apply {
            setJsInterface(jsBridge)
            setOnShowCustomView { view, callback ->
                if (null != mCustomView) {
                    callback?.onCustomViewHidden()
                    return@setOnShowCustomView
                }
                this@ActivityWebActivity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                mCustomView = view
                mCallback = callback
                videoView.addView(
                    mCustomView,
                    FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
                )
                videoView.visibility = View.VISIBLE
                isFullPlay = true
            }
            setOnHideCustomView {
                if (null == mCustomView) {
                    return@setOnHideCustomView
                }
                this@ActivityWebActivity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                videoView.visibility = View.GONE

                videoView.removeView(mCustomView)
                mCallback?.onCustomViewHidden()
                mCallback = null
                mCustomView = null
                isFullPlay = false
            }
        }

        videoView = FrameLayout(this)

        setContentView(
            FrameLayout(this).apply {
                addView(webView, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))
                addView(videoView, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))
            }
        )

        //此处目的为了适配h5键盘不弹出来问题
        AndroidBug5497Workaround.assistActivity(this)

        videoView.visibility = View.GONE

        webView.loadUrl(getLoadUrl())
    }

    @Suppress("unused")
    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        // 登录结果通知
        when (event) {
            is LoginResultEvent -> {
                // 登录成功,是否登录成功,0:成功，1：取消，-1：失败
                val resultCode = event.resultCode
                if (resultCode == 0) {
                    refreshTag = true
                }
            }

            is LoginInfoEvent -> {
                refreshTag = true
            }

            is LoginBindPhoneEvent -> {
                refreshTag = true
            }

            is ThirdPartEvent -> {
                // 登录成功,是否登录成功,0:成功，1：取消，-1：失败
                val resultCode = event.code
                if ("0" == resultCode) {
                    refreshTag = true
                }
            }

            is LoginUserSuccessEvent -> {
                refreshTag = true
                Handler(Looper.getMainLooper()).postDelayed({
                    webView.loadUrl(getLoadUrl())
                }, 500)
            }

            is ShareSuccessEvent -> {
                lifecycleScope.launch(Dispatchers.IO) {
                    withContext(Dispatchers.Main) {
                        webView.evaluateJavascript("javascript:__register__native__api.onGoodsShare()") {}
                    }
                }
            }
        }
    }

    private val sdf by lazy { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA) }

    private fun joinPhoneCalendarConfig(remindTimeStamp: String = "", calendarEntity: CalendarEntity?) {
        val checkSelfPermission = ActivityCompat.checkSelfPermission(this@ActivityWebActivity, Manifest.permission.WRITE_CALENDAR)
        val read = ActivityCompat.checkSelfPermission(this@ActivityWebActivity, Manifest.permission.READ_CALENDAR)
        if (PackageManager.PERMISSION_GRANTED == checkSelfPermission && PackageManager.PERMISSION_GRANTED == read) {
            if (remindTimeStamp.isNotEmpty()) {
                joinCalendar(remindTimeStamp)
            } else {
                dynamicJoinCalendar(calendarEntity)
            }
        } else {
            PermissionDescriptionDialogHelper.showPermissionDescription(
                fragmentManager = this@ActivityWebActivity.supportFragmentManager,
                permissionType = PermissionDescriptionDialog.CALENDAR_TYPE,
            ) { type ->
                if (type == 1) {
                    requestPermissions(
                        arrayOf(Manifest.permission.WRITE_CALENDAR, Manifest.permission.READ_CALENDAR),
                        CommonConstant.Permission.PERMISSION_REQUEST_CALENDAR_WRITE
                    )
                } else {
                    onRequestPermissionsResult(
                        CommonConstant.Permission.PERMISSION_REQUEST_CALENDAR_WRITE,
                        arrayOf(""),
                        IntArray(1).apply {
                            set(0, -1)
                        },
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (refreshTag) {
            refreshTag = false

            Handler(Looper.getMainLooper()).postDelayed({
                webView.loadUrl(getLoadUrl())
            }, 500)
        }
    }

    private fun joinCalendar(remindTimeStamp: String) {
        if (remindTimeStamp.isNotEmpty()) {
            lifecycleScope.launch {
                val mill = remindTimeStamp.toLong() * 1000
                CalendarReminderUtils.addCalendarEvent(
                    this@ActivityWebActivity,
                    "西西弗新品订阅提醒：《小王子》诞生80周年限定MINI纪念版开售",
                    "《小王子》诞生80周年限定MINI纪念版将于${sdf.format(mill)}开始抢购，敬请关注",
                    mill,
                    1,
                    null
                )
            }
        }
    }

    private fun dynamicJoinCalendar(calendarEntity: CalendarEntity?) {
        calendarEntity?.let {
            val remindTimeStamp = it.startTime.toString()
            val remindEndTimeStamp = it.endTime.toString()
            val previousMinutes = calendarEntity.alarmOffset / 60
            if (remindTimeStamp.isNotEmpty()) {
                lifecycleScope.launch {
                    val mill = remindTimeStamp.toLong() * 1000
                    val endMill = remindEndTimeStamp.toLong() * 1000
                    CalendarReminderUtils.addCalendarForActivityEvent(
                        this@ActivityWebActivity,
                        calendarEntity.title,
                        calendarEntity.description,
                        mill, endMill,
                        previousMinutes.toInt()
                    ) { type, calId ->
                        if (type == 0) {
                            Poseidon.putString(calendarEntity.id, calId)
                            addCalendarCallback(200)
                        } else {
                            addCalendarCallback(401)
                        }
                    }
                }
            }
        }
    }

    /**
     * 加入日历提醒回调
     * 200 success
     * 401 fail
     * 500 没权限
     */
    private fun addCalendarCallback(type: Int) {
        val jsonObject = JSONObject()
        jsonObject.put("code", type)
        val data = jsonObject.toString()
        lifecycleScope.launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                webView.evaluateJavascript("javascript:__register__native__api.${"addPhoneCalendar"}(\'$data\')") {}
            }
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (CommonConstant.Permission.PERMISSION_REQUEST_CALENDAR_WRITE == requestCode) {
            val checkSelfPermission = ActivityCompat.checkSelfPermission(this, Manifest.permission.WRITE_CALENDAR)
            val read = ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_CALENDAR)
            if (PackageManager.PERMISSION_GRANTED == checkSelfPermission
                && PackageManager.PERMISSION_GRANTED == read
            ) {
                joinPhoneCalendarConfig(mRemindTimeStamp, mCalendarEntity)
            }
        }
    }

    private fun checkActivityStack() {
        val ams = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        if (1 == ams.appTasks.size) {
            val tasks = ams.appTasks[0]
            val activitySize = tasks.taskInfo.numActivities
            if (1 == activitySize) {
                ARouter.getInstance().build(Router.ActivityScope.MAIN_ACTIVITY).navigation()
            }
        }
    }

    override fun onDestroy() {
        webView.destroy()
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
        super.onDestroy()
    }

    private fun getLoadUrl(isNeedToken: Boolean = true): String {
        var token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION, "")
        if (token.isEmpty()) {
            token = Authorization.token ?: ""
        }
        return when (scene ?: CommonConstant.Scene.ACTIVITY_LINK) {
            CommonConstant.Scene.PRINCE -> {
                getPrinceWeb(token = token, from = from)
            }

            CommonConstant.Scene.SEC_KILL -> {
                String.format("%s&token=%s&channel=%s", url, token, "app")
            }

            CommonConstant.Scene.SCIENCE_FICTION,
            CommonConstant.Scene.ACTIVITY_LINK -> {
                if (true == URI.create(url).query?.isNotEmpty()) {
                    String.format("%s&token=%s&channel=%s", url, token, "app").apply {
                        trojan.debug("getLoadUrl: $this")
                    }
                } else {
                    String.format("%s?token=%s&channel=%s", url, token, "app").apply {
                        trojan.debug("getLoadUrl: $this")
                    }
                }
            }

            CommonConstant.Scene.MARKETING_TOOL -> {
                if (isNeedToken) {
                    getMarketingTool(token = token, id = id)
                } else {
                    getMarketingToolShare(id = id)
                }
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        jsBridge.onShare(data)
    }

    interface OnWBShareListener {
        fun onShare(data: Intent?)
    }
}