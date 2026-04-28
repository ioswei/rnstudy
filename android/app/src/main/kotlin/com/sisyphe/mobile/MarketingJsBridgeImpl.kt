package com.sisyphe.mobile

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.os.Parcelable
import android.text.TextUtils
import android.webkit.JavascriptInterface
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationManagerCompat
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.alibaba.android.arouter.launcher.ARouter
import com.amap.api.location.AMapLocation
import com.amap.api.location.AMapLocationClient
import com.gaea.viewModel.FocusCardViewViewModel
import com.gaea.viewModel.MarketViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ReadViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.gaea.viewModel.UserViewModel
import com.poseidon.Poseidon
import com.shield.Shield
import com.sina.weibo.sdk.common.UiError
import com.sina.weibo.sdk.share.WbShareCallback
import com.sisyphe.CalendarEntity
import com.sisyphe.authorization.response.UserInfoResponse
import com.sisyphe.authorization.retrofit.AuthorizationViewModel
import com.sisyphe.comments.dialog.CommentMoreDialog
import com.sisyphe.framework.BaseDialog
import com.sisyphe.framework.Cache
import com.sisyphe.framework.IMarketDialogGlue
import com.sisyphe.framework.IMirrorDialogGlue
import com.sisyphe.framework.IOneKeyAddCartDialogGlue
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.bean.AutoVideoConfig
import com.sisyphe.framework.event.AddShoppingCartEvent
import com.sisyphe.framework.event.ClearSearchHistoryEvent
import com.sisyphe.framework.event.HeavyGroupWantedStatusToggleEvent
import com.sisyphe.framework.event.ShoppingCartOfNewAddEvent
import com.sisyphe.framework.event.WantedStatusToggleEntity
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.location
import com.sisyphe.framework.utils.MapUtils
import com.sisyphe.framework.utils.PermissionUtil
import com.sisyphe.framework.utils.jumpNewAction
import com.sisyphe.gaea.entity.BookExtractCommentEntity
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.gaea.entity.ProductGroupRequest
import com.sisyphe.gaea.entity.SkuEntity
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.market.dialog.GoodsPreferentialDialog
import com.sisyphe.market.home.view.grid.CalendarReminderUtils
import com.sisyphe.market.jsBridge.JsToBlockbusterDetailShare
import com.sisyphe.market.jsBridge.JsToScienceFiction
import com.sisyphe.market.jsBridge.JsToShareComment
import com.sisyphe.market.jsBridge.JsToShareDm01QA
import com.sisyphe.market.jsBridge.JsToShareDm01ReservationDetail
import com.sisyphe.market.jsBridge.JsToShareLinkWechat
import com.sisyphe.market.jsBridge.JsToSingleShare
import com.sisyphe.mobile.jsBridge.JsToShare
import com.sisyphe.mobile.jsBridge.JsToShareBookPark
import com.sisyphe.mobile.jsBridge.JsToShareMaterialMedal
import com.sisyphe.mobile.jsBridge.JsToShowMyMedal
import com.sisyphe.share.utils.ShareUtils
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.convert
import com.sisyphe.toolkit.jsonInit
import com.sisyphe.toolkit.toast
import com.sisyphe.toolkit.urlDecode
import com.sisyphe.toolkit.webToLink
import com.troy.Trojan
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.greenrobot.eventbus.EventBus
import org.json.JSONObject
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Locale


class MarketingJsBridgeImpl(
    var activity: AppCompatActivity,
    var viewModel: AuthorizationViewModel? = null,
    var focusCardViewModel: FocusCardViewViewModel? = null,
    var productViewModel: ProductViewModel? = null,
    var shoppingCartViewModel: ShoppingCartViewModel? = null,
    var marketViewModel: MarketViewModel? = null,
    var userViewModel: UserViewModel? = null,
    var readViewModel: ReadViewModel? = null,
    var currentUrl: String,
    var scene: CommonConstant.Scene,
    var oneClickAddCartDialogGlue: IOneKeyAddCartDialogGlue? = null,
    var onInvokedCallbackListener: (functionType: FunctionType, functionName: String, functionParams: String?) -> Unit = { _, _, _ -> },
    var onActionBarVisibilityListener: (Boolean) -> Unit = {},
    var onBackPressedCallbackListener: () -> Unit = {},
    var onScreenShotCallbackListener: (Boolean) -> Unit = {},
    var onToggleNavigationBackListenStatus: (Boolean) -> Unit = {},
    var mirrorDialogGlue: IMirrorDialogGlue? = null,
    var marketDialogGlue: IMarketDialogGlue? = null,
    var skuBottomSheetGlue: IProductDetailDialogGlue? = null,
    var mFragmentManager: FragmentManager? = null,
    var addPhoneCalendar: (CalendarEntity) -> Unit = {},
    var requestUploadImage: (Int) -> Unit = {},
) : MarketingJsBridge, CoroutineScope by MainScope(), DefaultLifecycleObserver {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private lateinit var resultHandler: ActivityResultLauncher<String>

    private lateinit var mCallPermissionListener: CallPermissionListener

    override fun onCreate(owner: LifecycleOwner) {
        super.onCreate(owner)
        resultHandler =
            activity.registerForActivityResult(ActivityResultContracts.RequestPermission()) {
                if (it) {
                    activity.location { aMapLocation ->
                        mCallPermissionListener.onCallPermission(true, aMapLocation)
                    }
                } else {
                    mCallPermissionListener.onCallPermission(false, null)
                }
            }
    }

    init {
        activity.lifecycle.addObserver(this)
    }

    enum class FunctionType {
        NO_PARAMS, GET_SOURCE_FROM, GET_VERSION, GET_LOCAL_POS, GET_CITY, GENERAL_CONFIG, USER_INFO, GET_UUID
    }

    var sourceName: String = ""


    /**
     * 暂时都统一走这个方法
     * 后续好解耦优化
     */
    @JavascriptInterface
    fun invokeNativeApi(tag: String?, content: String?) {
        //上传图片
        if (tag == "uploadPicture") {
            launch(Dispatchers.IO) {
                if (true == content?.isNotEmpty()) {
                    val jsonObject = content.urlDecode()
                    val jsonMedia = JSONObject(jsonObject)
                    val maxCount = jsonMedia.optInt("maxCount")
                    withContext(Dispatchers.Main) {
                        requestUploadImage.invoke(maxCount)
                    }
                }
            }
        }
    }


    /**
     * 关闭Activity
     * 需要添加可空参数，否则js无法调取
     */
    @JavascriptInterface
    fun toFinish(emptyParams: String?) {
        launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                onBackPressedCallbackListener()
            }
        }
    }

    /**
     * 跳转作者详情
     */
    @JavascriptInterface
    fun authorDetails(content: String?) {
        launch(Dispatchers.IO) {
            if (true == content?.isNotEmpty()) {
                val jsonObject = content.urlDecode()
                val jsonMedia = JSONObject(jsonObject)
                val authorCode = jsonMedia.optString("authorCode")
                withContext(Dispatchers.Main) {
                    if (authorCode.isNotEmpty()) {
                        ARouter.getInstance()
                            .build(Router.ActivityScope.authorDetail)
                            .withString(CommonConstant.BundleKey.AUTHOR_CODE, authorCode)
                            .navigation()
                    }
                }
            }
        }
    }

    @JavascriptInterface
    fun pressGoodsList(content: String?) {
        if (true == content?.isNotEmpty()) {
            launch(Dispatchers.IO) {
                val jsonObject = JSONObject(content.urlDecode())
                val pressName = jsonObject.optString("pressName")
                withContext(Dispatchers.Main) {
                    if (pressName.isNotEmpty()) {
                        // 跳转出版社列表
                        ARouter.getInstance().build(Router.ActivityScope.pressProductActivity)
                            .withString(CommonConstant.BundleKey.SEARCH_PRESS_NAME, pressName)
                            .withString(
                                CommonConstant.BundleKey.SEARCH_PRESS_SEARCH_NAME,
                                pressName
                            )
                            .withString(CommonConstant.BundleKey.SEARCH_PRESS_SEARCH_TYPE, "出版社")
                            .navigation()
                    }
                }
            }
        }
    }

    /**
     * 跳转购物车
     * 需要添加可空参数，否则js无法调取
     */
    @JavascriptInterface
    fun toShoppingCart(emptyParams: String?) {
        ARouter.getInstance().build(Router.ActivityScope.shoppingCart).navigation()
    }

    /**
     * 登录失效，重新登录
     * 需要添加可空参数，否则js无法调取
     */
    @JavascriptInterface
    fun toLogin(emptyParams: String?) {
        loginOut()
    }

    /**
     * 屏蔽截屏功能
     */
    @JavascriptInterface
    fun onUserCaptureScreen(content: String?) {
        launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                onScreenShotCallbackListener(false)
            }
        }
    }

    /**
     * 解除屏蔽截屏功能
     */
    @JavascriptInterface
    fun offUserCaptureScreen(content: String?) {
        launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                onScreenShotCallbackListener(true)
            }
        }
    }

    /**
     * 打开系统设置
     */
    @JavascriptInterface
    fun openSystemSettings(content: String?) {
        launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                PermissionUtil.gotoPermissionSettings(
                    activity, true, PermissionUtil.PermissionType.PERMISSION
                )
            }
        }
    }

    /**
     * 提供给H5调用获取页面来源的公共方法
     */
    @JavascriptInterface
    fun getFromPage(content: String?) {
        launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                onInvokedCallbackListener(FunctionType.GET_SOURCE_FROM, "getFromPage", null)
            }
        }
    }

    /**
     * 提供给H5调用获取版本号的公共方法
     */
    @JavascriptInterface
    fun getVersion(content: String?) {
        launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                onInvokedCallbackListener(FunctionType.GET_VERSION, "getVersion", null)
            }
        }
    }


    /**
     * 提供给H5调用获取uuid方法
     */
    @JavascriptInterface
    fun getDeviceUUid(content: String?) {
        launch(Dispatchers.IO) {
            val enCodeUuid =
                URLEncoder.encode(Poseidon.getString(CommonConstant.ANDROID_ID), "Utf-8")
            withContext(Dispatchers.Main) {
                onInvokedCallbackListener(FunctionType.GET_UUID, "getDeviceUUid", enCodeUuid)
            }
        }
    }

    /**
     * 设置 ActionBar 是否显示
     */
    @JavascriptInterface
    fun showNavigation(content: String?) {
        launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                onActionBarVisibilityListener(false)
            }
        }
    }

    /**
     * 分享
     */
    @JavascriptInterface
    fun toShare(content: String?) {
        JsToShare(activity, onInvokedCallbackListener, scene, currentUrl).getJsParams(content)
    }


    /**
     * 盗墓笔记分数分享
     */
    @JavascriptInterface
    fun shareDm01QA(content: String?) {
        JsToShareDm01QA(activity, currentUrl).getJsParams(content)
    }

    /**
     * 盗墓笔记预约分享
     */
    @JavascriptInterface
    fun shareDm01ReservationDetail(content: String?) {
        JsToShareDm01ReservationDetail(activity, currentUrl).getJsParams(content)
    }


    /**
     * 商品关注按钮切换事件
     */
    @JavascriptInterface
    fun onSaleCalendarWanted(content: String?) {
        if (true == content?.isNotEmpty()) {
            val decodeContent = content.urlDecode()
            val wantedStatusToggleEntity =
                jsonInit().decodeFromString<WantedStatusToggleEntity>(decodeContent)
            launch(Dispatchers.IO) {
                withContext(Dispatchers.Main) {
                    EventBus.getDefault()
                        .post(HeavyGroupWantedStatusToggleEvent(wantedStatusToggleEntity))
                }
            }
        }
    }

    /**
     * 科幻月分享
     */
    @JavascriptInterface
    fun toScienceFiction(content: String?) {
        JsToScienceFiction(activity, currentUrl).getJsParams(content)
    }


    /**
     * 2.0重磅活动分享
     */
    @JavascriptInterface
    fun toBlockbusterDetailShare(content: String?) {
        JsToBlockbusterDetailShare(activity, currentUrl).getJsParams(content)
    }


    @JavascriptInterface
    fun getUserBaseInfo(content: String?) {
        launch(Dispatchers.IO) {
            val userInfo = Cache.userInfo
            val intactUserInfo = Poseidon.getString(CommonConstant.APP_LOGIN_USER_INFO)
            withContext(Dispatchers.Main) {
                if (null != userInfo) {
                    if (intactUserInfo.isNotEmpty()) {
                        onInvokedCallbackListener.invoke(
                            FunctionType.USER_INFO,
                            "getUserBaseInfo",
                            intactUserInfo
                        )
                    } else {
                        onInvokedCallbackListener.invoke(
                            FunctionType.USER_INFO,
                            "getUserBaseInfo",
                            Json.encodeToString(UserInfoResponse.serializer(), userInfo)
                        )
                    }
                } else {
                    onInvokedCallbackListener.invoke(
                        FunctionType.USER_INFO,
                        "getUserBaseInfo",
                        null
                    )
                }
            }
        }
    }


    @JavascriptInterface
    fun addCart(content: String?) {
        launch(Dispatchers.IO) {
            if (true == content?.isNotEmpty()) {
                val jsonObject = JSONObject(content.urlDecode())
                if (TextUtils.isEmpty(Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION))) {
                    withContext(Dispatchers.Main) {
                        LoginJumpUtils.oneKeyLogin(activity)
                    }
                    // ARouter.getInstance().build(LoginRouter.login).navigation()
                } else {
                    try {
                        val spuCode = jsonObject.optString("spuCode")
                        val skuCode = jsonObject.optString("skuCode")
                        withContext(Dispatchers.Main) {
//                            skuBottomSheetGlue?.glue(
//                                dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
//                                spuCode = spuCode,
//                                sourceName = "文章页",
//                                fm = activity.supportFragmentManager
//                            ) {
//                                setSkuCode(skuCode)
//                                productViewModel?.let { setProductViewModel(it) }
//                                shoppingCartViewModel?.let { setShoppingCartViewModel(it) }
//                                setOnAddShoppingCartListener { aBoolean, count ->
//                                    if (aBoolean) {
//                                        EventBus.getDefault().post(AddShoppingCartEvent())
//                                        EventBus.getDefault().post(ShoppingCartOfNewAddEvent(true))
//                                        activity.toast("已加入购物车")
//                                    } else {
//                                        activity.toast("加入购物车失败")
//                                    }
//                                }
//                            }
                            GaugeSelectorDialog().open(
                                activity.supportFragmentManager,
                                spuCode = spuCode,
                                skuCode = skuCode,
                                usageChannel = "CART",
                                onAddShoppingCartListener = object :
                                    OnAddShoppingCartListenerCallback {
                                    override fun onAddShoppingCartListener(
                                        isSuccess: Boolean,
                                        count: Int
                                    ) {
                                        if (isSuccess) {
                                            EventBus.getDefault().post(AddShoppingCartEvent())
                                            EventBus.getDefault()
                                                .post(ShoppingCartOfNewAddEvent(true))
                                            activity.toast("已加入购物车")
                                        } else {
                                            activity.toast("加入购物车失败")
                                        }
                                    }
                                }
                            )

                        }
                    } catch (e: Exception) {
                    }
                }
            }
        }
    }

    /**
     * 好书公园出版社分享
     */
    @JavascriptInterface
    fun toShareBookPark(content: String?) {
        JsToShareBookPark(activity, currentUrl, scene, onInvokedCallbackListener).getJsParams(
            content
        )
    }

    /**
     * 跳转优惠券
     */
    @JavascriptInterface
    fun toCoupon(content: String?) {
        launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                ARouter.getInstance().build(Router.ActivityScope.couponListActivity)
                    .navigation()
            }
        }
    }


    /**
     * 显示我的勋章
     */
    @JavascriptInterface
    fun toShowMyMedal(content: String?) {
        JsToShowMyMedal(activity, marketDialogGlue, onInvokedCallbackListener).getJsParams(content)
    }


    /**
     * 分享实物勋章
     */
    @JavascriptInterface
    fun toShareMaterialMedal(content: String?) {
        JsToShareMaterialMedal(activity, onInvokedCallbackListener).getJsParams(content)
    }

    /**
     * 单条直接分享
     */
    @JavascriptInterface
    fun toSingleShare(content: String?) {
        JsToSingleShare(activity, readViewModel).getJsParams(content)
    }


    /**
     * 跳转商品详情
     */
    @JavascriptInterface
    fun toDetail(content: String?) {
        if (true == content?.isNotEmpty()) {
            val decodeContent = content.urlDecode()
            JSONObject(decodeContent).apply {
                var spuType = optString("spuType")
                val isShowShare = optBoolean("isShowShare", false)
                val spuCode = optString("spuCode")
                if (spuType.isEmpty()) spuType = "1"

                jumpGoodsDetails(
                    spuCode = spuCode,
                    sourceFrom = sourceName,
                    isShowShare = isShowShare
                )
            }
        }
    }

    /**
     * 跳转文章详情
     */
    @JavascriptInterface
    fun articleToDetail(content: String?) {
        launch(Dispatchers.IO) {
            if (true == content?.isNotEmpty()) {
                val jsonObject = JSONObject(content.urlDecode())
                try {
                    val style = jsonObject.optString("style") ?: ""
                    val status = jsonObject.optString("status") ?: ""
                    val articleId = jsonObject.optString("articleId") ?: ""
                    val spuCode = jsonObject.optString("spuCode") ?: ""

                    withContext(Dispatchers.Main) {
                        if (style == "") {
                            jumpGoodsDetails(spuCode = spuCode, sourceFrom = "文章页")
                        } else {
                            when (status) {
                                //已发布
                                "4" -> {
                                    withContext(Dispatchers.Main) {
                                        ARouter.getInstance()
                                            .build(Router.ActivityScope.bookListDetail)
                                            .withString(
                                                CommonConstant.BundleKey.PRODUCT_SOURCE_FROM,
                                                "文章页"
                                            )
                                            .withString(CommonConstant.Args.ARTICLE_ID, articleId)
                                            .navigation()
                                    }
                                }

                                else -> {

                                }
                            }
                        }
                    }
                } catch (ignore: Exception) {
                }
            }
        }
    }

    /**
     * 链接跳转
     */
    @JavascriptInterface
    fun toLink(content: String?) {
        if (true == content?.isNotEmpty()) {
            val jsonObject = JSONObject(content.urlDecode())
            webToLink(jsonObject)
        }
    }

    /**
     * 2.0 添加到日历
     */
    @JavascriptInterface
    fun addPhoneCalendar(date: String?) {
        if (true == date?.isNotEmpty()) {
            val decodeContent = date.urlDecode()
            val calendarEntity = jsonInit().decodeFromString<CalendarEntity>(decodeContent)
            addPhoneCalendar.invoke(calendarEntity)
        }
    }


    /**
     * 2.0 取消日历提醒
     */
    @JavascriptInterface
    fun cancelPhoneCalendar(date: String?) {
        if (true == date?.isNotEmpty()) {
            val jsonObject = JSONObject(date.urlDecode())
            val id = jsonObject.getString("id")
            val key = Poseidon.getString(id)
            CalendarReminderUtils.deleteCalendarEvent(activity, key)
        }
    }

    /**
     * 加盐验签
     */
    @JavascriptInterface
    fun apiParamsSalt(content: String?) {
        if (true == content?.isNotEmpty()) {
            launch(Dispatchers.IO) {
                val decodeContent = content.urlDecode()
                trojan.debug("加盐入参: $decodeContent")
                val salt = jsonInit().decodeFromString<Salt>(decodeContent)
                val systemTimestamp = System.currentTimeMillis() + Poseidon.getLong(
                    CommonConstant.SpKey.SYSTEM_TIME_DURING_LOCAL_TIME,
                    0L
                )
                val signSalt = Shield.salt(
                    timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA).format(
                        systemTimestamp
                    ),
                    params = salt.params,
                    environment = salt.environment,
                    bodyType = salt.bodyType,
                    uppercase = true
                )

                val signSaltResult = signSalt.copy(params = "")

                val saltJson = Json.encodeToString<com.shield.Salt>(signSaltResult)

                trojan.debug("加盐出参: $saltJson")

                withContext(Dispatchers.Main) {
                    onInvokedCallbackListener(
                        FunctionType.GENERAL_CONFIG, "apiParamsSalt", saltJson
                    )
                }
            }
        }
    }

    @Serializable
    data class ResultSalt(
        val appId: String,
        val appSecret: String,
        val timestamp: String,
        val nonce: String,
        val salt: String,
    )

    @Serializable
    data class Salt(
        val params: String = "",
        val environment: Shield.Environment = Shield.Environment.RELEASE,
        val bodyType: Shield.BodyType = Shield.BodyType.URL_QUERY,
        val uppercase: Boolean = true,
    )

    /**
     * 一键加购
     */
    @JavascriptInterface
    fun addCartList(content: String?) {
        if (true == content?.isNotEmpty()) {
            launch(Dispatchers.IO) {
                val productSpuCodeList = ArrayList<String>()
                val jsonObject = JSONObject(content.urlDecode())
                val jsonArr = jsonObject.optJSONArray("spuCodeList")
                for (i in 0 until (jsonArr?.length() ?: 0)) {
                    val spuCode = jsonArr?.optString(i)
                    spuCode?.let { productSpuCodeList.add(it) }
                }
                withContext(Dispatchers.Main) {
                    if (productSpuCodeList.size > 0) {
                        oneKeyPurchase(productSpuCodeList)
                    }
                }
            }
        }
    }

    /**
     * 跳转我的积分
     */
    @JavascriptInterface
    fun toTntegral(emptyParams: String?) {
        launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                ARouter.getInstance().build(Router.ActivityScope.vipIntegral).navigation()
            }
        }
    }

    /**
     * 跳转收银台
     */
    @JavascriptInterface
    fun openPay(content: String?) {
        if (true == content?.isNotEmpty()) {
            launch(Dispatchers.IO) {
                val jsonObject = JSONObject(content.urlDecode())
                val payOrderCode = jsonObject.optString("orderCode")
                val payTime = jsonObject.optLong("payTime")
                val payMoney = jsonObject.optString("payMoney")
                val payIntegral = jsonObject.optString("payIntegral")
                val tradeModel = jsonObject.optString("tradeModel")
                val orderType = jsonObject.optString("orderType")
                withContext(Dispatchers.Main) {
                    ARouter.getInstance().build(Router.ActivityScope.orderPayCashierAct)
                        .withString(CommonConstant.BundleKey.PRE_PAY_CODE, payOrderCode)
                        .withLong(CommonConstant.BundleKey.PRE_PAY_TIME, payTime)
                        .withString(CommonConstant.BundleKey.PRE_PAY_MONEY, payMoney)
                        .withString(CommonConstant.BundleKey.ORDER_TRADE_MODEL, tradeModel)
                        .withString(CommonConstant.BundleKey.PRE_PAY_INTEGRAL, payIntegral)
                        .withString(CommonConstant.BundleKey.PRE_PAY_ORDER_TYPE, orderType)
                        .navigation()
                }
            }
        }
    }

    @JavascriptInterface
    fun linkWithType(content: String?) {
        if (true == content?.isNotEmpty()) {
            launch(Dispatchers.IO) {
                val jsonObject = JSONObject(content.urlDecode())
                val linkType = jsonObject.optString("linkType")
                val skipValue = jsonObject.optString("skipValue")
                val skipName = jsonObject.optString("skipName")
                val subSkipType = jsonObject.optString("subSkipType")
                val subSkipValue = jsonObject.optString("subSkipValue")
                withContext(Dispatchers.Main) {
                    jumpNewAction(
                        linkType = linkType,
                        skipValue = skipValue,
                        subSkipValue = subSkipValue,
                        subSkipType = subSkipType,
                        skipName = skipName,
                        context = activity,
                    )
                }
            }
        }
    }

    /**
     * 公共跳转-关闭当前页
     */
    @JavascriptInterface
    fun linkWithTypeClearTask(content: String?) {
        if (true == content?.isNotEmpty()) {
            launch(Dispatchers.IO) {
                val jsonObject = JSONObject(content.urlDecode())
                val linkType = jsonObject.optString("linkType")
                val skipValue = jsonObject.optString("skipValue")
                val skipName = jsonObject.optString("skipName")
                val subSkipType = jsonObject.optString("subSkipType")
                val subSkipValue = jsonObject.optString("subSkipValue")
                withContext(Dispatchers.Main) {
                    jumpNewAction(
                        linkType = linkType,
                        skipValue = skipValue,
                        subSkipValue = subSkipValue,
                        subSkipType = subSkipType,
                        skipName = skipName,
                        sourceName = "",
                        context = activity
                    ) {

                    }

                    activity.onBackPressedDispatcher.onBackPressed()
                }
            }
        }
    }


    /**
     * 跳转商城首页
     * 一级页面
     */
    @JavascriptInterface
    fun toMall(content: String?) {
        launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                ARouter.getInstance().build(Router.ActivityScope.MAIN_ACTIVITY)
                    .withInt(CommonConstant.BundleKey.POSITION, 2)
                    .withString(
                        CommonConstant.BundleKey.FRAGMENT_SCOPE,
                        Router.FragmentScope.marketIndexFragment
                    )
                    .navigation()
            }
        }
    }

    /**
     * 判断顶层 Activity 是否是自己
     */
    @Throws(NoSuchFieldException::class, IllegalAccessException::class)
    private fun checkTopStackIsSelf() {
        val clazz = activity::class.java
        try {
            val activityStack = clazz.getDeclaredField("activityStack")
            activityStack.isAccessible = true
            try {
                val field = activityStack.get(activity)
                if (field is ArrayList<*>?) {
                    if (true == field?.isNotEmpty()) {
                        val targetActivity = field.last()
                        if (targetActivity is Activity) {
                            LoginJumpUtils.oneKeyLogin(targetActivity)
                        }
                    }
                }
            } catch (ignore: IllegalAccessException) {

            }
        } catch (ignore: NoSuchFieldException) {

        }
    }

    /**
     * 跳转主首页
     * 一级页面
     */
    @JavascriptInterface
    fun toIndex(content: String?) {
        launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                ARouter.getInstance().build(Router.ActivityScope.MAIN_ACTIVITY)
                    .withInt(CommonConstant.BundleKey.POSITION, 0)
                    .withString(
                        CommonConstant.BundleKey.FRAGMENT_SCOPE,
                        Router.FragmentScope.MAIN_FRAGMENT
                    )
                    .navigation()
            }
        }
    }

    /**
     * web点击-toast提示
     */
    @JavascriptInterface
    fun bookToastMessage(content: String?) {
        if (true == content?.isNotEmpty()) {
            launch(Dispatchers.IO) {
                val jsonObject = content.urlDecode()
                withContext(Dispatchers.Main) {
                    activity.toast(String.format("%s", jsonObject))
                }
            }
        }
    }

    /**
     * 跳转内容详情页
     */
    @JavascriptInterface
    fun toRead423Detail(content: String?) {
        if (true == content?.isNotEmpty()) {
            launch(Dispatchers.IO) {
                val jsonObject = JSONObject(content.urlDecode())
                val reviewType = jsonObject.optString("reviewType")
                val reviewId = jsonObject.optString("id")
                withContext(Dispatchers.Main) {
                    ARouter.getInstance().build(Router.ActivityScope.bookExtractActivity)
                        .withString(CommonConstant.BundleKey.CATEGORY_ID, reviewId)
                        .withString(CommonConstant.BundleKey.COMMENT_SOURCE_FROM, sourceName)
                        .withInt(
                            CommonConstant.BundleKey.COMMENT_REFTYPE,
                            if (reviewType == "4") 10 else 11
                        )
                        .navigation()
                }
            }
        }
    }

    /**
     * 获取经纬度信息
     */
    @JavascriptInterface
    fun getCurrentPosition(content: String?) {
        //处理地理位置信息
        launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                dealLocalPos()
            }
        }
    }

    /**
     * 获取城市信息
     */
    @JavascriptInterface
    fun openSelectCityModal(content: String?) {
        if (true == content?.isNotEmpty()) {
            launch(Dispatchers.IO) {
                withContext(Dispatchers.Main) {
                    //调起城市弹窗
                    openSelectCityDialog(content)
                }
            }
        }
    }

    /**
     * 获取门店信息
     */
    @JavascriptInterface
    fun openSelectStoreModal(content: String?) {
        if (true == content?.isNotEmpty()) {
            launch(Dispatchers.IO) {
                withContext(Dispatchers.Main) {
                    //调起城市弹窗
                    openSelectStoreDialog(content)
                }
            }
        }
    }

    /**
     * 跳转地图
     */
    @JavascriptInterface
    fun openMapsActionSheet(content: String?) {
        if (true == content?.isNotEmpty()) {
            launch(Dispatchers.IO) {
                val jsonObject = JSONObject(content.urlDecode())
                val showName = jsonObject.optString("showName")
                val latitude = jsonObject.optDouble("lat")
                val longitude = jsonObject.optDouble("lng")
                val blatitude = jsonObject.optDouble("blat")
                val blongitude = jsonObject.optDouble("blng")
                withContext(Dispatchers.Main) {
                    jumpMap(
                        showName,
                        latitude.toString(),
                        longitude.toString(),
                        blatitude.toString(),
                        blongitude.toString()
                    )
                }
            }
        }
    }

    /**
     * 获取通用配置信息
     */
    @JavascriptInterface
    fun getAppConfig(content: String?) {
        //处理地理位置信息
        launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                getGeneralSettingConfig()
            }
        }
    }

    /**
     * 退出登录
     */
    private fun loginOut() {
        Poseidon.putString(CommonConstant.SpKey.ORDER_SEARCH_HISTORY, "")
        EventBus.getDefault().post(ClearSearchHistoryEvent())
        Poseidon.putString(CommonConstant.SpKey.AUTHORIZATION, "")
        Cache.userInfo = null
        LoginJumpUtils.oneKeyLogin(activity)
    }


    /**
     * 禁用返回
     */
    @JavascriptInterface
    fun onNavigationBack(content: String?) {
        launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                onToggleNavigationBackListenStatus(false)
            }
        }
    }

    /**
     * 打开返回
     */
    @JavascriptInterface
    fun offNavigationBack(content: String?) {
        if (true == content?.isNotEmpty()) {
            launch(Dispatchers.IO) {
                withContext(Dispatchers.Main) {
                    onToggleNavigationBackListenStatus(true)
                }
            }
        }
    }

    /**
     * 检查是否有组合商品
     */
    private fun checkIsHaveComboProduct(
        skuCode: String,
        spuCode: String,
        block: (Boolean) -> Unit
    ) {
        marketViewModel?.getProductGroupList(
            ProductGroupRequest(
                skuCode = skuCode,
                spuCode = spuCode
            )
        )?.observe(activity) { response ->
            response?.response?.let {
                block(it.data.isNotEmpty())
            } ?: response?.errorResponse?.let {
                block(false)
            }
        }
    }

    /**
     * 普通商品-加入购物车
     */
    @JavascriptInterface
    fun addCartWithGroup(content: String?) {
        if (LoginJumpUtils.isLoginJump(context = activity, true) && !content.isNullOrEmpty()) {
            launch(Dispatchers.IO) {
                try {
                    val jsonObject = JSONObject(content.urlDecode())
                    val spuCode = jsonObject.optString("spuCode")
                    val skuCode = jsonObject.optString("skuCode")
                    withContext(Dispatchers.Main) {
                        checkIsHaveComboProduct(skuCode = skuCode, spuCode = spuCode) {
                            mFragmentManager?.let { it1 ->
//                                skuBottomSheetGlue?.glue(
//                                    dialogEntrance = if (it) {
//                                        IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART_WITH_COMBO
//                                    } else {
//                                        IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART
//                                    },
//                                    spuCode = spuCode,
//                                    sourceName = "Web自定义页面",
//                                    fm = it1
//                                ) {
//                                    productViewModel?.let { it2 -> setProductViewModel(it2) }
//                                    shoppingCartViewModel?.let { it2 -> setShoppingCartViewModel(it2) }
//                                    setOnAddShoppingCartListener { aBoolean, count ->
//                                        if (aBoolean) {
//                                            EventBus.getDefault().post(AddShoppingCartEvent())
//                                            EventBus.getDefault()
//                                                .post(ShoppingCartOfNewAddEvent(true))
//                                            activity.toast("已加入购物车")
//                                            onInvokedCallbackListener.invoke(
//                                                FunctionType.GET_LOCAL_POS,
//                                                "addCartWithGroup",
//                                                "true"
//                                            )
//                                        } else {
//                                            activity.toast("加入购物车失败")
//                                            onInvokedCallbackListener.invoke(
//                                                FunctionType.GET_LOCAL_POS,
//                                                "addCartWithGroup",
//                                                "false"
//                                            )
//                                        }
//                                    }
//                                }


                                GaugeSelectorDialog().open(
                                    it1,
                                    spuCode = spuCode,
                                    usageChannel = "CART",
                                    onAddShoppingCartListener = object :
                                        OnAddShoppingCartListenerCallback {
                                        override fun onAddShoppingCartListener(
                                            isSuccess: Boolean,
                                            count: Int
                                        ) {
                                            if (isSuccess) {
                                                EventBus.getDefault().post(AddShoppingCartEvent())
                                                EventBus.getDefault()
                                                    .post(ShoppingCartOfNewAddEvent(true))
                                                activity.toast("已加入购物车")
                                                onInvokedCallbackListener.invoke(
                                                    FunctionType.GET_LOCAL_POS,
                                                    "addCartWithGroup",
                                                    "true"
                                                )
                                            } else {
                                                activity.toast("加入购物车失败")
                                                onInvokedCallbackListener.invoke(
                                                    FunctionType.GET_LOCAL_POS,
                                                    "addCartWithGroup",
                                                    "false"
                                                )
                                            }
                                        }
                                    }
                                )
                            }
                        }

                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    /**
     * 普通商品-立即购买
     */
    @JavascriptInterface
    fun buyNow(content: String?) {
        if (LoginJumpUtils.isLoginJump(context = activity, true) && !content.isNullOrEmpty()) {
            launch(Dispatchers.IO) {
                try {
                    val jsonObject = JSONObject(content.urlDecode())
                    val spuCode = jsonObject.optString("spuCode")
                    val skuCode = jsonObject.optString("skuCode")
                    // 入口渠道
                    val sourcePage = jsonObject.optString("sourcePage")
                    val bigDataParams = jsonObject.optJSONObject("bigDataParams")
                    var id: String? = null
                    if (bigDataParams != null) {
                        id = bigDataParams.optString("id")
                    }
                    withContext(Dispatchers.Main) {
                        mFragmentManager?.let { it1 ->
//                            skuBottomSheetGlue?.glue(
//                                dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PURCHASE,
//                                spuCode = spuCode,
//                                sourceName = if (sourcePage == "sale-calendar") "重磅发售商品页" else "Web自定义页面",
//                                fm = it1
//                            ) {
//                                productViewModel?.let { it2 -> setProductViewModel(it2) }
//                                shoppingCartViewModel?.let { it2 -> setShoppingCartViewModel(it2) }
//                                id?.let { setMajorReleaseId(it) }
//                            }

                            GaugeSelectorDialog().open(
                                it1,
                                spuCode = spuCode,
                                usageChannel = "BUY_NOW",
                            )
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    /**
     * 新用户-立即购买+加入购物
     */
    @JavascriptInterface
    fun addCartWithNewUser(content: String?) {
        if (LoginJumpUtils.isLoginJump(context = activity, true) && !content.isNullOrEmpty()) {
            launch(Dispatchers.IO) {
                try {
                    val jsonObject = JSONObject(content.urlDecode())
                    val spuCode = jsonObject.optString("spuCode")
                    // all为立即购买+加入购物, buyNow为 只有立即购买。
                    val btnType = jsonObject.optString("btnType")
                    withContext(Dispatchers.Main) {
                        mFragmentManager?.let { it1 ->
                            skuBottomSheetGlue?.glue(
                                dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_NEWCOMER_ZONE,
                                spuCode = spuCode,
                                sourceName = "Web自定义页面",
                                fm = it1
                            ) {
                                productViewModel?.let { it2 -> setProductViewModel(it2) }
                                shoppingCartViewModel?.let { it2 -> setShoppingCartViewModel(it2) }
                            }
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    /**
     * 打开优惠弹窗
     */
    @JavascriptInterface
    fun goodsActivities(content: String?) {
        if (LoginJumpUtils.isLoginJump(context = activity, true) && !content.isNullOrEmpty()) {
            launch(Dispatchers.IO) {
                try {
                    val jsonStr = content.urlDecode()
                    val goodsActivitiesBase =
                        jsonInit().decodeFromString<GoodsActivitiesBase>(jsonStr)
                    withContext(Dispatchers.Main) {
                        mFragmentManager?.let {
                            val dialog = GoodsPreferentialDialog()
                            val data = Bundle()
                            data.putParcelableArrayList(
                                "entities",
                                goodsActivitiesBase.goodsActivityDTOS.convert()
                            )
                            data.putParcelableArrayList(
                                "skuList",
                                goodsActivitiesBase.skus.convert()
                            )
                            data.putString("comeFrom", "Heavy")
                            dialog.arguments = data
                            dialog.show(it, "GoodsPreferentialDialog")
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    /**
     * 重磅单条评论分享
     */
    @JavascriptInterface
    fun toShareComment(content: String?) {
        JsToShareComment(activity, mFragmentManager).getJsParams(content)
    }

    /**
     * 分享到微信
     */
    @JavascriptInterface
    fun onShareToWeixin(content: String?) {
        JsToShareLinkWechat(activity, mFragmentManager).getJsParams(content)
    }

    @Serializable
    @Parcelize
    data class GoodsActivitiesBase(
        val skus: MutableList<SkuEntity> = arrayListOf(),
        val goodsActivityDTOS: MutableList<GoodsActivityEntity> = arrayListOf(),
    ) : Parcelable

    /**
     * 打开评论操作
     */
    @JavascriptInterface
    fun openCommentOptions(content: String?) {
        if (true == content?.isNotEmpty()) {
            launch(Dispatchers.IO) {
                val jsonStr = content.urlDecode()
                try {
                    val bookExtractCommentEntity =
                        Json.decodeFromString(BookExtractCommentEntity.serializer(), jsonStr)
                    withContext(Dispatchers.Main) {
                        val moreDialog = CommentMoreDialog(activity)
                        val data = Bundle()
                        data.putParcelable("bookExtractCommentEntity", bookExtractCommentEntity)
                        moreDialog.backOff = object : BaseDialog.BackOff {
                            override fun callback(data: Bundle?) {
                                when (data?.getString("index")) {
                                    "3" -> { // 删除成功
                                    }
                                }
                            }
                        }
                        moreDialog.arguments = data
                        mFragmentManager?.let { moreDialog.show(it, "CommentMoreDialog") }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    /**
     * 一键加购弹窗处理
     */
    private fun oneKeyPurchase(productSpuCodeList: ArrayList<String>) {
        LoginJumpUtils.isLoginJump(activity) {
            oneClickAddCartDialogGlue?.open(
                fm = activity.supportFragmentManager,
                productSpuCodeList = productSpuCodeList,
                comeFromType = IOneKeyAddCartDialogGlue.ComeFromType.CUSTOM_PAGE
            )
        }
    }

    /**
     * 向H5提供通用配置
     */
    private fun getGeneralSettingConfig() {
        launch(Dispatchers.IO) {
            val content =
                Json.encodeToString(GeneralSettingConfigWeb.serializer(), getGeneralConfig())
            withContext(Dispatchers.Main) {
                onInvokedCallbackListener(
                    FunctionType.GENERAL_CONFIG, "getAppConfig", content
                )
            }
        }
    }

    /**
     * 获取通用配置和网络状态信息
     * videoAutoPlayType: 'ALL' | 'WIFI' | 'CLOSE'
     * networkType: 'wifi' | 'cellular' | 'no'
     */
    private fun getGeneralConfig(): GeneralSettingConfigWeb {
        val connectivityManager =
            activity.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork
        val networkCapabilities = connectivityManager.getNetworkCapabilities(network)

        val networkType = if (networkCapabilities == null) {
            "no"
        } else if (networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
            "cellular"
        } else if (networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
            "wifi"
        } else {
            "no"
        }

        val configInfo = Poseidon.getObject(
            CommonConstant.GeneralConfig.CONFIG_VIDEO,
            AutoVideoConfig::class.java
        )
        return GeneralSettingConfigWeb(
            videoAutoPlayType = configInfo?.videoAutoPlayType ?: "ALL",
            isMute = configInfo?.isMute ?: true,
            networkType = networkType,
            notificationRole = isNotificationPermissionEnabled()
        )
    }

    /**
     * 判断系统是否有通知权限
     */
    private fun isNotificationPermissionEnabled(): Boolean {
        return NotificationManagerCompat.from(activity).areNotificationsEnabled()
    }

    /**
     * 处理位置信息
     */
    private fun dealLocalPos() {
        checkPermission { isGrant, aMapLocation ->
            if (isGrant) {
                val latitude = aMapLocation?.latitude ?: 0.0
                val longitude = aMapLocation?.longitude ?: 0.0
                val cityName = aMapLocation?.city ?: ""
                val cityCode = aMapLocation?.cityCode ?: ""
                val adCode = aMapLocation?.adCode ?: ""

                //有权限(返回H5端信息：{"code":200,data:{lat:$latitude,lng:$longitude}})
                launch(Dispatchers.IO) {
                    val content =
                        "{\"code\": 200,\"data\": {\"lat\": $latitude,\"lng\": $longitude,\"cityName\":\"$cityName\",\"cityCode\":\"$cityCode\",\"adCode\":\"$adCode\"}}"
                    withContext(Dispatchers.Main) {
                        onInvokedCallbackListener(
                            FunctionType.GET_LOCAL_POS, "getCurrentPosition", content
                        )
                    }
                }
            } else {
                //无权限(返回H5端信息：{code:401})
                launch(Dispatchers.IO) {
                    val content = "{\"code\": 401}"
                    withContext(Dispatchers.Main) {
                        onInvokedCallbackListener(
                            FunctionType.GET_LOCAL_POS, "getCurrentPosition", content
                        )
                    }
                }
            }
        }
    }

    /**
     * 检查本地设备位置权限
     */
    private fun checkPermission(block: (Boolean, AMapLocation?) -> Unit) {
        AMapLocationClient.updatePrivacyShow(activity.applicationContext, true, true)
        AMapLocationClient.updatePrivacyAgree(activity.applicationContext, true)
        //检查权限
        if (PackageManager.PERMISSION_GRANTED == ActivityCompat.checkSelfPermission(
                activity,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        ) {
            //有权限
            activity.location {
                block.invoke(true, it)
            }
        } else {
            // 无权限（用户未拒绝）
            if (::resultHandler.isInitialized) {
                mCallPermissionListener = object : CallPermissionListener {
                    override fun onCallPermission(isGrant: Boolean, aMapLocation: AMapLocation?) {
                        //申请权限回调（包括：同意、拒绝）
                        block.invoke(isGrant, aMapLocation)
                    }

                }
                //申请权限
                resultHandler.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }
    }

    /**
     * 跳转地图
     * @param showName 地址名称
     * @param latitude 纬度
     * @param longitude 经度
     * @param blatitude 纬度(百度)
     * @param blongitude 经度(百度)
     */
    private fun jumpMap(
        showName: String, latitude: String, longitude: String, blatitude: String, blongitude: String
    ) {
        MapUtils.showMaps2Jump(
            activity, showName, latitude, longitude, blatitude, blongitude
        )
    }

    /**
     * 打开选择门店弹窗
     */
    private fun openSelectStoreDialog(jsData: String?) {
        mirrorDialogGlue?.glue(
            dialogType = IMirrorDialogGlue.DialogType.SELECT_STORE,
            fm = activity.supportFragmentManager,
            configBean = IMirrorDialogGlue.ConfigBean(comeFromInfo = 6, jsData = jsData),
            blockBean = IMirrorDialogGlue.BlockBean(storeCallback = {
                if (it.storeInfoEntity != null) {
                    val stationCode = it.storeInfoEntity?.stationCode
                    launch(Dispatchers.IO) {
                        val content =
                            "{\"code\": 200,\"data\": {\"stationCode\": \"$stationCode\"}}"
                        withContext(Dispatchers.Main) {
                            onInvokedCallbackListener(
                                FunctionType.GET_CITY, "openSelectStoreModal", content
                            )
                        }
                    }
                }
            })
        )
    }

    /**
     * 打开选择门店弹窗
     */
    private fun openSelectCityDialog(jsData: String?) {
        mirrorDialogGlue?.glue(
            dialogType = IMirrorDialogGlue.DialogType.SELECT_STORE,
            fm = activity.supportFragmentManager,
            configBean = IMirrorDialogGlue.ConfigBean(comeFromInfo = 5, jsData = jsData),
            blockBean = IMirrorDialogGlue.BlockBean(cityCallback = {
                val cityBean = it.cityBean
                if (null != cityBean) {
                    val latitude = cityBean.latitude
                    val longitude = cityBean.longitude
                    val cityCode = cityBean.cityAddress
                    val cityName = cityBean.cityAddressName
                    launch(Dispatchers.IO) {
                        val content =
                            "{\"code\": 200,\"data\": {\"lat\": $latitude,\"lng\": $longitude,\"cityName\":\"$cityName\",\"cityCode\":\"$cityCode\"}}"//URLEncoder.encode("{\"code\": 200,\"data\": {\"lat\": $latitude,\"lng\": $longitude}}", "UTF-8")
                        withContext(Dispatchers.Main) {
                            onInvokedCallbackListener(
                                FunctionType.GET_CITY, "openSelectCityModal", content
                            )
                        }
                    }
                } else {
                    launch(Dispatchers.IO) {
                        val content =
                            "{\"code\": 500}}"//URLEncoder.encode("{\"code\": 500}}", "UTF-8")
                        withContext(Dispatchers.Main) {
                            onInvokedCallbackListener(
                                FunctionType.GET_CITY, "openSelectCityModal", content
                            )
                        }
                    }
                }
            })
        )
    }

    interface CallPermissionListener {
        fun onCallPermission(isGrant: Boolean, aMapLocation: AMapLocation?)
    }

    override fun onShare(data: Intent?) {
        ShareUtils.weiboShareResult(activity, data, object : WbShareCallback {
            override fun onComplete() {
                onInvokedCallbackListener.invoke(FunctionType.NO_PARAMS, "toShare", null)
            }

            override fun onError(p0: UiError?) {
                trojan.warn("onError: ${p0?.errorMessage}")
            }

            override fun onCancel() {
                trojan.warn("onCancel")
            }
        })
    }


    @Serializable
    @Parcelize
    data class GeneralSettingConfigWeb(
        var videoAutoPlayType: String,
        var isMute: Boolean,
        var networkType: String,
        var notificationRole: Boolean
    ) : Parcelable
}