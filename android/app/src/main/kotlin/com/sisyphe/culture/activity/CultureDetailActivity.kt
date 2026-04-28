package com.sisyphe.culture.activity

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.Color
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.LeadingMarginSpan
import android.view.KeyEvent
import android.view.View
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
import androidx.core.app.ActivityCompat
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.ethanhua.skeleton.ViewSkeletonScreen
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.CommentsViewModel
import com.gaea.viewModel.CultureViewModel
import com.gaea.viewModel.FocusCardViewViewModel
import com.gaea.viewModel.MirrorDetailViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.SearchViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.pocket.doraemon.statusBarHeight
import com.poseidon.Poseidon
import com.sisyphe.CalendarEntity
import com.sisyphe.CalendarReminderUtils
import com.sisyphe.mobile.R
import com.sisyphe.culture.activity.jsBridge.JsIntegration
import com.sisyphe.culture.adapter.entity.VipsEntity
import com.sisyphe.mobile.databinding.LibCultureActivityCultureDetailBinding
import com.sisyphe.culture.dialog.CultureSubscribeNoticeDialog
import com.sisyphe.culture.dialog.QuestionBottomSheetDialog
import com.sisyphe.culture.event.RefreshCultureBottomRegistrationEvent
import com.sisyphe.culture.event.CultureApplySucceedDetailEvent
import com.sisyphe.culture.event.CulturePreFilledInformationEvent
import com.sisyphe.culture.event.RefreshCultureDetailEvent
import com.sisyphe.culture.event.RefreshSessionEvent
import com.sisyphe.framework.Cache
import com.sisyphe.framework.IOneKeyAddCartDialogGlue
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.event.BookDetailWebViewHeightChangeEvent
import com.sisyphe.framework.event.EventType
import com.sisyphe.framework.event.MyCultureListEvent
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.location
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarDarkModeFullScreen
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.utils.MapUtils
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.SisypheBottomSheetDialog
import com.sisyphe.framework.view.hybrid.SisypheX5WebView
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.gaea.pojo.request.GetOneLevelCommentPageRequest
import com.sisyphe.gaea.pojo.request.StationDistanceRequest
import com.sisyphe.gaea.pojo.response.CultureAddressDetailResponse
import com.sisyphe.gaea.pojo.response.CultureDetailResponse
import com.sisyphe.gaea.pojo.response.CultureDetailResponse.ApplyStatus
import com.sisyphe.gaea.pojo.response.CultureGetPreFilledRequest
import com.sisyphe.gaea.pojo.response.CultureShareResponse
import com.sisyphe.login.event.LoginExceptionInterceptorEvent
import com.sisyphe.login.event.LoginResultEvent
import com.sisyphe.framework.networkAvailable
import com.sisyphe.share.ShareNaviBarDialog
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.skeleton.SkeletonUtil
import com.sisyphe.framework.trackLambda
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.alphaColor
import com.sisyphe.toolkit.computeTextLen
import com.sisyphe.toolkit.convert
import com.sisyphe.toolkit.convertToTimestamp
import com.sisyphe.toolkit.getCultureProtocol
import com.sisyphe.toolkit.pick
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import com.sisyphe.toolkit.urlDecode
import com.sisyphe.webview.api.SISWeb
import com.sisyphe.webview.x5.webclient.DefaultSISX5WebChromeClient
import com.sisyphe.webview.x5.webclient.DefaultSISX5WebViewClient
import com.sisyphe.webview.x5.webview.DefaultSISX5WebView
import com.tencent.smtt.sdk.WebView
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.util.Locale
import kotlin.math.roundToInt


@AndroidEntryPoint
@Route(path = Router.ActivityScope.cultureDetail, name = "文化活动详情页")
class CultureDetailActivity : AppCompatActivity() {

    private lateinit var binding: LibCultureActivityCultureDetailBinding

    private val cultureViewModel: CultureViewModel by viewModels()

    private val mirrorDetailViewModel: MirrorDetailViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    private val focusCardViewViewModel: FocusCardViewViewModel by viewModels()

    private val commentsViewModel: CommentsViewModel by viewModels()

    private val productViewModel: ProductViewModel by viewModels()

    private val searchViewModel: SearchViewModel by viewModels()

    @Autowired(name = Glue.productDetailDialog)
    lateinit var skuBottomSheetGlue: IProductDetailDialogGlue

    @Autowired(name = CommonConstant.BundleKey.ACTIVITY_ID)
    lateinit var activityId: String

    @Autowired(name = Glue.oneKeyAddCartDialog)
    lateinit var oneKeyAddCartDialogGlue: IOneKeyAddCartDialogGlue

    @Autowired(name = CommonConstant.BundleKey.SOURCE_FROM)
    lateinit var mSourceFrom: String

    /**
     * 标记该活动是否已经收藏
     */
    private var isCollect = false

    /**
     * 标记该活动是否已经报名
     */
    private var isApplySuccess = false

    /**
     * 是否订阅
     */
    private var isSubscribe = false

    /**
     * 是否填写了报名人
     */
    private var isExistPreApplyInfo = false

    private var addressEntity: CultureAddressDetailResponse.CultureAddressDetailBean? = null

    private var storeEntity: StoreInfoEntity? = null

    private var cultureInfoBean: CultureDetailResponse.CultureInfoBean? = null

    private var skeleton: ViewSkeletonScreen? = null

    private var distanceContent = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibCultureActivityCultureDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.transparent)
        statusBarDarkModeFullScreen()

        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)

        skeleton =
            SkeletonUtil.show(binding.libCultureActivityCultureDetailSkeleton, R.layout.lib_skeleton_activity_culture_detail)
        binding.libCultureActivityCultureDetailShareContainer.apply {
            isEnabled = false
            setRepeatClickListener {
                requestCultureShareData {
                    ShareNaviBarDialog(getCultureDetailShareObject(it), true, this@CultureDetailActivity) {}.open()
                }
            }
        }

        binding.libCultureActivityCultureDetailActionBar.apply {
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, 44.roundPx() + statusBarHeight())
        }

        binding.libCultureActivityCultureDetailNavBack.setOnClickListener {
            exitActivity()
        }

        binding.libCultureActivityCultureDetailAddressView.setOnNaviClickListener {

            cultureInfoBean?.baseInfo?.stationCode?.let {
                mirrorDetailViewModel.getStoreInfo(it).observe(this) { storeInfoEntity ->
                    storeEntity = storeInfoEntity.response?.data
                    val mStoreEntity = storeEntity
                    if (null != mStoreEntity) {
                        SisypheBottomSheetDialog(
                            t = Unit,
                            layoutRes = R.layout.lib_culture_dialog_culture_detail_navi
                        ) { _, view, dialog ->
                            view.findViewById<TextView>(R.id.lib_culture_dialog_culture_detail_navi_amap).setOnClickListener {
                                openAMapNavi(
                                    showName = mStoreEntity.addressDetail,
                                    latitude = addressEntity?.gaoDeAddress?.latitude?.toString() ?: "",
                                    longitude = addressEntity?.gaoDeAddress?.longitude?.toString() ?: ""
                                )
                                dialog.dismiss()
                            }
                            view.findViewById<TextView>(R.id.lib_culture_dialog_culture_detail_navi_baidu).setOnClickListener {
                                openBaiduNavi(
                                    showName = mStoreEntity.addressDetail,
                                    latitude = addressEntity?.baiDuAddress?.latitude?.toString() ?: "",
                                    longitude = addressEntity?.baiDuAddress?.longitude?.toString() ?: ""
                                )
                                dialog.dismiss()
                            }

                            val lineBottom = view.findViewById<View>(R.id.lib_culture_dialog_culture_detail_cut_line_bottom)
                            val storeButton = view.findViewById<TextView>(R.id.lib_culture_dialog_culture_detail_navi_store)
                            if (null != addressEntity) {
                                lineBottom.visibility = View.VISIBLE
                                storeButton.visibility = View.VISIBLE
                            } else {
                                lineBottom.visibility = View.GONE
                                storeButton.visibility = View.GONE
                            }
                            addressEntity?.let { addressEntity ->
                                view.findViewById<View>(R.id.lib_culture_dialog_culture_detail_navi_store).setOnClickListener {
                                    val mirrorType = mStoreEntity.mirrorType
                                    val stationType = mStoreEntity.stationType

                                    when (mirrorType) {
                                        StoreInfoEntity.MirrorType.DEFAULT -> {
                                            ARouter
                                                .getInstance()
                                                .build(Router.ActivityScope.mirrorStoreHome)
                                                .withString(
                                                    CommonConstant.BundleKey.STATION_CODE,
                                                    addressEntity.relateStationCode
                                                )
                                                .withSerializable(CommonConstant.BundleKey.STORE_CURRENT_TYPE, stationType)
                                                .navigation()
                                        }

                                        StoreInfoEntity.MirrorType.TRAVEL -> {
                                            ARouter
                                                .getInstance()
                                                .build(Router.ActivityScope.travelStoreHome)
                                                .withString(
                                                    CommonConstant.BundleKey.STATION_CODE,
                                                    addressEntity.relateStationCode
                                                )
                                                .navigation()
                                        }

                                        StoreInfoEntity.MirrorType.WINWILL -> {
                                            ARouter
                                                .getInstance()
                                                .build(Router.ActivityScope.winWillStoreHome)
                                                .withString(
                                                    CommonConstant.BundleKey.STATION_CODE,
                                                    addressEntity.relateStationCode
                                                )
                                                .navigation()
                                        }
                                    }
                                    dialog.dismiss()
                                }
                            }
                        }.open(supportFragmentManager)
                    } else {
                        val mCultureInfoBean = cultureInfoBean
                        if (null != mCultureInfoBean) {
                            SisypheBottomSheetDialog(
                                t = Unit,
                                layoutRes = R.layout.lib_culture_dialog_culture_detail_navi
                            ) { _, view, dialog ->
                                view.findViewById<TextView>(R.id.lib_culture_dialog_culture_detail_navi_amap).setOnClickListener {
                                    openAMapNavi(
                                        showName = mCultureInfoBean.baseInfo.addressDetail,
                                        latitude = addressEntity?.gaoDeAddress?.latitude?.toString() ?: "",
                                        longitude = addressEntity?.gaoDeAddress?.longitude?.toString() ?: ""
                                    )
                                    dialog.dismiss()
                                }
                                view.findViewById<TextView>(R.id.lib_culture_dialog_culture_detail_navi_baidu)
                                    .setOnClickListener {
                                        openBaiduNavi(
                                            showName = mCultureInfoBean.baseInfo.addressDetail,
                                            latitude = addressEntity?.baiDuAddress?.latitude?.toString() ?: "",
                                            longitude = addressEntity?.baiDuAddress?.longitude?.toString() ?: ""
                                        )
                                        dialog.dismiss()
                                    }

                                view.findViewById<View>(R.id.lib_culture_dialog_culture_detail_cut_line_bottom).visibility =
                                    View.GONE
                                view.findViewById<TextView>(R.id.lib_culture_dialog_culture_detail_navi_store).visibility =
                                    View.GONE
                            }.open(supportFragmentManager)
                        }
                    }
                }
            }
        }

        binding.libCultureActivityCultureDetailCollectButtonContainer.setRepeatClickListener {
            LoginJumpUtils.isLoginJump(this) {
                if (this.isCollect) {
                    cultureViewModel.doCancelCollect(activityId).observe(this) { response ->
                        when (response) {
                            is RemoteWrapResponse.Error -> {
                                toast(response.errorResponse?.errorMessage)
                            }

                            is RemoteWrapResponse.Success -> {
                                response.response?.apply {
                                    this@CultureDetailActivity.isCollect = false
                                    binding.libCultureActivityCultureDetailCollectButton.setImageResource(R.drawable.save_line)

                                    if (alpha in 0.0..0.5) {
                                        binding.libCultureActivityCultureDetailCollectButton.setColorFilter(Color.WHITE)
                                    } else {
                                        binding.libCultureActivityCultureDetailCollectButton.setColorFilter(Color.BLACK)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    cultureViewModel.doCollect(activityId).observe(this) { response ->
                        when (response) {
                            is RemoteWrapResponse.Error -> {
                                toast(response.errorResponse?.errorMessage)
                            }

                            is RemoteWrapResponse.Success -> {
                                response.response?.apply {
                                    this@CultureDetailActivity.isCollect = true

                                    binding.libCultureActivityCultureDetailCollectButton.setImageResource(R.drawable.save_filled)
                                    binding.libCultureActivityCultureDetailCollectButton.setColorFilter(Color.parseColor("#C50000"))
                                }
                            }
                        }
                    }
                }
            }
        }

        binding.libCultureActivityCultureDetailProductModule.setOneKeyPurchaseClick { productList ->
            val productSpuCodeList = productList.pick { it.spuCode }
            oneKeyAddCartDialogGlue.open(
                fm = supportFragmentManager,
                productSpuCodeList = productSpuCodeList,
                comeFromType = IOneKeyAddCartDialogGlue.ComeFromType.CULTURE
            )
        }

        binding.libCultureActivityCultureDetailCommentView.setClickBlock {
            goCommentDetail()
        }

        initWebView()

//        initFailed()

        monitorScroll()

        doRequest(activityId)
    }

    private var alpha = 0.0

    private fun monitorScroll() {
        binding.libCultureActivityCultureDetailBody.setOnScrollChangeListener { _, _, scrollY, _, _ ->
            val maxHeight = 223.px() - 44.px() - statusBarHeight()
            alpha = (scrollY.toDouble() / maxHeight).coerceIn(0.0..1.0)
            binding.libCultureActivityCultureDetailActionBar.setBackgroundColor(alphaColor(Color.WHITE, alpha))

            when (alpha) {
                in 0.0..0.5 -> {
                    binding.libCultureActivityCultureDetailNavBack.setColorFilter(Color.WHITE)
                    binding.libCultureActivityCultureDetailNavBack.setBackgroundResource(R.drawable.lib_culture_activity_culture_detail_ic_circle_shape)

                    binding.libCultureActivityCultureDetailShare.setColorFilter(Color.WHITE)
                    binding.libCultureActivityCultureDetailShareContainer.setBackgroundResource(R.drawable.lib_culture_activity_culture_detail_ic_circle_shape)

                    if (this.isCollect) {
                        binding.libCultureActivityCultureDetailCollectButton.setImageResource(R.drawable.save_filled)
                        binding.libCultureActivityCultureDetailCollectButton.setColorFilter(Color.parseColor("#C50000"))
                    } else {
                        binding.libCultureActivityCultureDetailCollectButton.setImageResource(R.drawable.save_line)
                        binding.libCultureActivityCultureDetailCollectButton.setColorFilter(Color.WHITE)
                    }

                    binding.libCultureActivityCultureDetailCollectButtonContainer.setBackgroundResource(R.drawable.lib_culture_activity_culture_detail_ic_circle_shape)

                    setStatusBarColor(android.R.color.transparent)
                    statusBarDarkModeFullScreen()
                }

                in .5..1.0 -> {
                    binding.libCultureActivityCultureDetailNavBack.setColorFilter(Color.BLACK)
                    binding.libCultureActivityCultureDetailNavBack.setBackgroundResource(android.R.color.transparent)

                    binding.libCultureActivityCultureDetailShare.setColorFilter(Color.BLACK)
                    binding.libCultureActivityCultureDetailShareContainer.setBackgroundResource(android.R.color.transparent)

                    if (this.isCollect) {
                        binding.libCultureActivityCultureDetailCollectButton.setImageResource(R.drawable.save_filled)
                        binding.libCultureActivityCultureDetailCollectButton.setColorFilter(Color.parseColor("#C50000"))
                    } else {
                        binding.libCultureActivityCultureDetailCollectButton.setImageResource(R.drawable.save_line)
                        binding.libCultureActivityCultureDetailCollectButton.setColorFilter(Color.BLACK)
                    }
                    binding.libCultureActivityCultureDetailCollectButtonContainer.setBackgroundResource(android.R.color.transparent)

                    setStatusBarColor(android.R.color.transparent)
                    statusBarLightModeFullScreen()
                }
            }
            binding.libCultureActivityCultureDetailTitle.setTextColor(alphaColor(Color.BLACK, alpha))
        }
    }

    /**
     * 检测是否可以报名
     */
    private fun checkIfRegistrationIsPossible(baseInfo: CultureDetailResponse.CultureInfoBean.BaseInfo) {
        LoginJumpUtils.isLoginJump(this) {
            if (!baseInfo.enableNeedAnswer) {
                cultureViewModel.applyConfirmDetail(activityId).observe(this) { response ->
                    when (response) {
                        is RemoteWrapResponse.Error -> {
                            if (401 == response.errorResponse?.errorType) {
                                EventBus.getDefault().post(LoginExceptionInterceptorEvent())
                            } else {
                                toast("名额已满，暂不支持报名")

                                if (response.errorResponse?.errorType == 400106) {
                                    EventBus.getDefault().post(RefreshCultureBottomRegistrationEvent())
                                }

//                            EventBus.getDefault().post(RefreshCultureDetailEvent())
//                            EventBus.getDefault().post(RefreshCultureBottomRegistrationEvent())
                            }
                        }

                        is RemoteWrapResponse.Success -> {
                            doApplyLogic(baseInfo)
                        }
                    }
                }
            } else {
                /* 需要答题，开启答题弹窗 */
                cultureViewModel.getQuestionList(CultureGetPreFilledRequest(activityId))
                    .observe(this) { questionResponse ->
                        when (questionResponse) {
                            is RemoteWrapResponse.Error -> {
                                toast(questionResponse.errorResponse?.errorMessage)
                            }

                            is RemoteWrapResponse.Success -> {
                                questionResponse.response?.data.apply {
                                    if (true == this?.isNotEmpty()) {
                                        QuestionBottomSheetDialog(questionList = this, activityId = activityId) {
                                            /* 答题通过，执行报名逻辑 */
                                            doApplyLogic(baseInfo)
                                        }.open(supportFragmentManager)
                                    } else {
                                        toast(questionResponse.response?.message)
                                    }
                                }
                            }
                        }
                    }
            }
        }
    }

    /**
     * 执行报名逻辑
     */
    private fun doApplyLogic(baseInfo: CultureDetailResponse.CultureInfoBean.BaseInfo) {
        if (true == cultureInfoBean?.existPreApplyInfo) {
            /*  已预填报名人信息，直接报名  */
            cultureViewModel.requestApplyRightNow(CultureGetPreFilledRequest(activityId = activityId))
                .observe(this) { applyResponse ->
                    when (applyResponse) {
                        is RemoteWrapResponse.Error -> {
                            toast(applyResponse.errorResponse?.errorMessage)
                            if (applyResponse.errorResponse?.errorType == 400106) {
                                EventBus.getDefault().post(RefreshCultureBottomRegistrationEvent())
                            }
                        }

                        is RemoteWrapResponse.Success -> {
                            ARouter.getInstance().build(Router.ActivityScope.cultureApplySuccess)
                                .withString(CommonConstant.BundleKey.ACTIVITY_ID, activityId)
                                .withBoolean(CommonConstant.BundleKey.SOURCE_FROM, true)
                                .navigation()

                            EventBus.getDefault().post(
                                MyCultureListEvent(
                                    EventType.CANCEL_CULTURE,
                                    mutableMapOf("id" to activityId, "isCancel" to false)
                                )
                            )
//                            EventBus.getDefault().post(RefreshCultureDetailEvent())

                            //直接修改顶部状态，不在重新请求数据
                            isApplySuccess = true
                            cultureInfoBean?.let {
                                binding.libCultureActivityCultureDetailBottomBarComponent.apply {
                                    insert(it, isApplySuccess, activityId)
                                }
                            }
                            binding.libCultureActivityCultureDetailPreFilledComponent.visibility = View.GONE
                        }
                    }
                }
        } else {
            /*  未预填报名人信息，跳转预填报名人信息页面填写  */
            ARouter
                .getInstance()
                .build(Router.ActivityScope.cultureApplicantInfoActivity)
                .withString(CommonConstant.BundleKey.ACTIVITY_ID, activityId)
                .withParcelable(CommonConstant.BundleKey.DATA, baseInfo)
                .withBoolean(CommonConstant.BundleKey.IS_REAL_NAME_APPLY, cultureInfoBean?.baseInfo?.isRealNameApply ?: false)
                .withString(CommonConstant.BundleKey.DISTANCE_CONTENT, distanceContent)
                .withSerializable(
                    CommonConstant.BundleKey.CULTURE_INFO_SCENE,
                    CultureInfoApplyActivity.CultureInfoScene.FILLED_INFO
                )
                .navigation()
        }
    }


    override fun onResume() {
        super.onResume()
        getCommentInfo()
//        requestCultureDetail(activityId = activityId)
    }

    private fun openAMapNavi(showName: String, latitude: String, longitude: String) {
        if (MapUtils.isAvilible(context = this, packageName = "com.autonavi.minimap")) {
            MapUtils.goToNaviMap(
                context = this,
                sourceApplication = packageName,
                dname = showName,
                lat = latitude,
                lon = longitude,
                dev = "0",
                style = "0"
            )
        } else {
            toast("请安装导航")
        }
    }

    private fun openBaiduNavi(showName: String, latitude: String, longitude: String) {
        if (MapUtils.isAvilible(context = this, packageName = "com.baidu.BaiduMap")) {
            MapUtils.goToBaiduMap(
                context = this,
                destination = showName,
                coord_type = "bd09ll",
                src = packageName,
                location = "${latitude},${longitude}"
            )
        } else {
            toast("请安装导航")
        }
    }

    private fun requestCultureShareData(block: (CultureShareResponse.ShareBean) -> Unit) {
        cultureViewModel.share(activityId).observe(this) {
            val response = it.response
            if (null != response) {
                val shareBean = response.data
                block(shareBean)
            } else {
                val failureResponse = it.errorResponse
                toast(failureResponse?.errorMessage)
            }
        }
    }

    /**
     * 将 WebView 放入 Web 容器
     */
    private fun wrapWebContainer() {
        SISWeb.withX5(this)
            .setWebView(DefaultSISX5WebView(this.webView))
            .setWebViewClient(this.webView?.webViewClient as DefaultSISX5WebViewClient)
            .setWebChromeClient(this.webView?.webChromeClient as DefaultSISX5WebChromeClient)
            .build().webViewHolder.webView as WebView
    }

    private var webView: SisypheX5WebView? = null

    private fun initWebView() {
        binding.libCultureActivityCultureDetailWebView.setContent {
            AndroidView(
                modifier = Modifier
                    .fillMaxSize(),
                factory = { context ->
                    SisypheX5WebView(context)
                }
            ) { webView ->
                this.webView = webView
                wrapWebContainer()
                webView.setJsInterface(
                    JsIntegration(
                        context = this@CultureDetailActivity,
                        shoppingCartViewModel = shoppingCartViewModel,
                        productViewModel = productViewModel,
                        skuBottomSheetGlue = skuBottomSheetGlue,
                        supportFragmentManager = supportFragmentManager
                    )
                )
            }
        }
    }

//    private fun initFailed() {
//        binding.libCultureActivityCultureDetailFailedView.setFailedDataTips("网络连接不顺畅，请检查网络")
//        binding.libCultureActivityCultureDetailFailedView.setFailedType(FailedView.FAILED_NET)
//        binding.libCultureActivityCultureDetailFailedView.setRefreshShow(true)
//        binding.libCultureActivityCultureDetailFailedView.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
//            override fun onRefresh() {
//                doRequest(activityId)
//            }
//        })
//    }


    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(any: Any) {
        when (any) {
            is BookDetailWebViewHeightChangeEvent<*> -> {
                binding.libCultureActivityCultureDetailWebView.apply {
                    layoutParams =
                        LayoutParams(0, (any.height * Resources.getSystem().displayMetrics.density).roundToInt()).apply {
                            startToStart = LayoutParams.PARENT_ID
                            endToEnd = LayoutParams.PARENT_ID
                            topToBottom = R.id.lib_culture_activity_culture_detail_web_view_title

                            setMargins(0, 12.roundPx(), 0, 0)
                        }
                }
            }

            is RefreshSessionEvent -> {
                val newActivityId = any.activityId
                this.activityId = newActivityId
                val isScrollToTop = any.isScrollToTop

                if (this@CultureDetailActivity.activityId != newActivityId) {
                    this@CultureDetailActivity.activityId = newActivityId
                    if (isScrollToTop) {
                        binding.libCultureActivityCultureDetailBody.smoothScrollTo(0, 0)
                    }
                    doRequest(newActivityId)
                }
            }

            is RefreshCultureDetailEvent -> {
                if (this.networkAvailable()) {
                    binding.libCultureActivityCultureDetailFailedView.visibility = View.GONE
                    doRequest(activityId)
                } else {
                    binding.libCultureActivityCultureDetailFailedView.visibility = View.VISIBLE
                    binding.libCultureActivityCultureDetailShareContainer.visibility = View.GONE
                    binding.libCultureActivityCultureDetailCollectButtonContainer.visibility = View.GONE
                }
            }

            is LoginResultEvent -> {
                if (0 == any.resultCode) {
                    if (this.networkAvailable()) {
                        binding.libCultureActivityCultureDetailFailedView.visibility = View.GONE
                        doRequest(activityId)
                    } else {
                        binding.libCultureActivityCultureDetailFailedView.visibility = View.VISIBLE
                        binding.libCultureActivityCultureDetailShareContainer.visibility = View.GONE
                        binding.libCultureActivityCultureDetailCollectButtonContainer.visibility = View.GONE
                    }
                }
            }


            //取消报名刷新底部按钮逻辑
            is RefreshCultureBottomRegistrationEvent -> {
                requestIsApplyForCulture(cultureInfoBean)
            }

            is CultureApplySucceedDetailEvent -> {
                //直接修改顶部状态，不在重新请求数据
                isApplySuccess = true
                cultureInfoBean?.let {
                    binding.libCultureActivityCultureDetailBottomBarComponent.apply {
                        insert(it, isApplySuccess, activityId)
                    }
                }
            }

            is LoginExceptionInterceptorEvent -> {
                ARouter.getInstance().build(Router.ActivityScope.loginTips).navigation()
                Cache.userInfo = null
            }

            //已预填信息
            is CulturePreFilledInformationEvent -> {
                cultureInfoBean?.let {
                    it.existPreApplyInfo = true
                    binding.libCultureActivityCultureDetailPreFilledComponent.insert(
                        cultureInfoBean = it,
                        activityId = activityId,
                    )
                }
            }

        }
    }

    private fun setBottomOnCancel() {
        binding.libCultureActivityCultureDetailBody.layoutParams = LayoutParams(0, 0).apply {
            leftToLeft = LayoutParams.PARENT_ID
            topToTop = LayoutParams.PARENT_ID
            rightToRight = LayoutParams.PARENT_ID
            bottomToTop = R.id.lib_culture_activity_culture_detail_cancel_tips_view
        }
    }

    private fun setBottomOnNormal() {
        binding.libCultureActivityCultureDetailBody.layoutParams = LayoutParams(0, 0).apply {
            leftToLeft = LayoutParams.PARENT_ID
            topToTop = LayoutParams.PARENT_ID
            rightToRight = LayoutParams.PARENT_ID
            bottomToTop = R.id.lib_culture_activity_culture_detail_footer
        }
    }

    private fun doRequest(activityId: String) {
        if (LoginJumpUtils.isLoginJump(this, false)) {
            requestUserBehavior(activityId = activityId)
        } else {
            requestCultureDetail(activityId = activityId)
        }

//        requestStoreInfoForCulture(activityId = activityId)
    }

    /**
     * 请求文化活动详情
     */
    private fun requestCultureDetail(activityId: String) {
        cultureViewModel.cultureDetail(activityId).observe(this) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {
                    val failureResponse = response.errorResponse?.errorMessage
                    toast(failureResponse)
                }

                is RemoteWrapResponse.Success -> {
                    cultureInfoBean = response.response?.data

                    val mCultureInfoBean = cultureInfoBean
                    if (null != mCultureInfoBean) {
                        loadData(cultureInfoBean = mCultureInfoBean)
                    }
                }
            }

            skeleton?.hide()
            skeleton = null
            binding.libCultureActivityCultureDetailShareContainer.apply {
                isEnabled = true
            }
        }
    }

    /**
     * 请求该文化活动所在门店信息
     */
    private fun requestStoreInfoForCulture(activityId: String) {
        cultureViewModel.cultureAddressDetail(activityId).observe(this) {
            val response = it.response
            if (null != response) {
                val stationCode = response.data.relateStationCode
                if ("" != stationCode) {
                    addressEntity = response.data
                    mirrorDetailViewModel.getStoreInfo(stationCode).observe(this) { storeInfoEntity ->
                        storeEntity = storeInfoEntity.response?.data
                    }
                } else {
                    storeEntity = null
                }
            } else {
                toast(it.errorResponse?.errorMessage)
            }
        }
    }


    private fun requestUserBehavior(activityId: String) {
        if (LoginJumpUtils.isLoginJump(this, false)) {
            cultureViewModel.getActivityDetailDnyInfo(CultureGetPreFilledRequest(activityId = activityId))
                .observe(this) { response ->
                    when (response) {
                        is RemoteWrapResponse.Error -> {}
                        is RemoteWrapResponse.Success -> {
                            response.response?.data?.let {

                                val userBehaviorInfo = it.userBehaviorInfo

                                if (userBehaviorInfo.collected) {
                                    binding.libCultureActivityCultureDetailCollectButton.setImageResource(R.drawable.save_filled)
                                    binding.libCultureActivityCultureDetailCollectButton.setColorFilter(Color.parseColor("#C50000"))
                                } else {
                                    if (alpha in 0.0..0.5) {
                                        binding.libCultureActivityCultureDetailCollectButton.setImageResource(R.drawable.save_line)
                                        binding.libCultureActivityCultureDetailCollectButton.setColorFilter(Color.WHITE)
                                    } else {
                                        binding.libCultureActivityCultureDetailCollectButton.setImageResource(R.drawable.save_line)
                                        binding.libCultureActivityCultureDetailCollectButton.setColorFilter(Color.BLACK)
                                    }
                                }
                                this.isApplySuccess = userBehaviorInfo.applied
                                this.isSubscribe = userBehaviorInfo.subscribe
                                this.isExistPreApplyInfo = userBehaviorInfo.existPreApplyInfo
                                requestCultureDetail(activityId = activityId)


                            }
                        }
                    }
                }
        }
    }

    /**
     * 刷新底部按钮状态
     */
    private fun requestIsApplyForCulture(cultureInfoBean: CultureDetailResponse.CultureInfoBean? = null) {
        cultureViewModel.getActivityDetailDnyInfo(CultureGetPreFilledRequest(activityId))
            .observe(this) { activityDetailDynInfoResponse ->
                val response = activityDetailDynInfoResponse.response
                if (null != response) {
                    cultureInfoBean?.let {
                        binding.libCultureActivityCultureDetailBottomBarComponent.apply {
                            isApplySuccess = false
                            cultureInfoBean.baseInfo.activityStatus = response.data.activityDynInfo.activityStatus
                            cultureInfoBean.baseInfo.applyStatus = response.data.activityDynInfo.applyStatus
                            insert(cultureInfoBean, isApplySuccess, activityId)
                        }
                    }
                }
            }
    }

    /**
     * @param isApply 是否报名
     */
    private fun loadData(cultureInfoBean: CultureDetailResponse.CultureInfoBean) {
        cultureInfoBean.subscribe = isSubscribe
        cultureInfoBean.existPreApplyInfo = isExistPreApplyInfo
        trackLambda("ActivityPageView") {
            buildJsonObject {
                put("CulturalActivityType", cultureInfoBean.baseInfo.typeAttr)
                put("CulturalActivityCode", activityId)
                put("CulturalActivityName", cultureInfoBean.baseInfo.activityName)
            }
        }

        binding.libCultureActivityCultureDetailShareContainer.visibility = View.VISIBLE
        binding.libCultureActivityCultureDetailCollectButtonContainer.visibility = View.VISIBLE
        binding.libCultureActivityCultureDetailFailedView.visibility = View.GONE

        val baseInfo = cultureInfoBean.baseInfo

        binding.libCultureActivityCultureDetailCoverImage.loadSrcImage(
            url = baseInfo.headImg,
            errorResource = R.mipmap.lib_culture_ic_culture_detail_header_bg,
            placeResource = R.mipmap.lib_culture_ic_culture_detail_header_bg
        )

        binding.libCultureActivityCultureDetailTitleView.insert(baseInfo.areaCity, baseInfo.activityName)

        binding.libCultureActivityCultureDetailTime.text = String.format(
            Locale.CHINA,
            "%s - %s",
            baseInfo.activityStartTime.convert("yyyy.MM.dd （EE） HH:mm"),
            baseInfo.activityEndTime.convert("HH:mm")
        )

        with(binding.libCultureActivityCultureDetailSessionContainer) {
            val tourActivity = cultureInfoBean.tourActivityInfo
            val sessionList = tourActivity.activityInfoList
            if (sessionList.isNotEmpty()) {
                this.visibility = View.VISIBLE
            } else {
                this.visibility = View.GONE
            }

            setOnSessionListClick {
                this@CultureDetailActivity.activityId = it.activityId
                doRequest(this@CultureDetailActivity.activityId)

                getCommentInfo()
            }

            sessionList.map { it.type = tourActivity.renderingStyleEnum }

            insert(activityId, sessionList, tourActivity.tourActivityId)
        }

        cultureInfoBean.activityReviewInfo.apply {
            if (null != this) {
                binding.libCultureActivityCultureDetailPhotoReview.insert(this)
                binding.libCultureActivityCultureDetailPhotoReviewComponent.visibility = View.VISIBLE
            } else {
                binding.libCultureActivityCultureDetailPhotoReviewComponent.visibility = View.GONE
            }
        }

        cultureInfoBean.activityReviewInfo?.articleReviewInfo.apply {
            if (null != this) {
                binding.libCultureActivityCultureDetailArticleReview.setData(this)
                binding.libCultureActivityCultureDetailArticleReviewComponent.visibility = View.VISIBLE
            } else {
                binding.libCultureActivityCultureDetailArticleReviewComponent.visibility = View.GONE
            }
        }

        if (cultureInfoBean.activityGuestSortList.isNotEmpty()) {
            binding.libCultureActivityCultureDetailAuthorModule.visibility = View.VISIBLE
        } else {
            binding.libCultureActivityCultureDetailAuthorModule.visibility = View.GONE
        }

        val vipsList = append(cultureInfoBean)
        if (vipsList.isNotEmpty()) {
            binding.libCultureActivityCultureDetailAuthorModule.insert(vipsList)
            binding.libCultureActivityCultureDetailAuthorModule.visibility = View.VISIBLE
        } else {
            binding.libCultureActivityCultureDetailAuthorModule.visibility = View.GONE
        }

        this.webView?.loadUrl(baseInfo.activityContentUrl)

        binding.libCultureActivityCultureDetailRuleContent.text = baseInfo.applyInstructions

        binding.libCultureActivityCultureDetailRuleLink.setRepeatClickListener {
            ARouter
                .getInstance()
                .build(Router.ActivityScope.websiteAct)
                .withString(CommonConstant.BundleKey.TITLE, "西西弗文化活动用户协议")
                .withString(CommonConstant.BundleKey.TURN_URL, getCultureProtocol())
                .navigation()
        }

        if (isApplySuccess) {
            binding.libCultureActivityCultureDetailPreFilledComponent.insert(
                cultureInfoBean = cultureInfoBean,
                activityId = activityId,
            )
            binding.libCultureActivityCultureDetailPreFilledComponent.visibility = View.GONE
        } else {
            when (cultureInfoBean.baseInfo.applyStatus) {
                ApplyStatus.OVER, ApplyStatus.PEOPLE_FULL -> {
                    binding.libCultureActivityCultureDetailPreFilledComponent.visibility = View.GONE
                }

                ApplyStatus.IN_PROGRESS -> {
                    /* 报名开始后，如果没有预填报名人信息则隐藏该入口 */
                    if (true == cultureInfoBean.existPreApplyInfo) {
                        binding.libCultureActivityCultureDetailPreFilledComponent.insert(
                            cultureInfoBean = cultureInfoBean,
                            activityId = activityId,
                        )
                        binding.libCultureActivityCultureDetailPreFilledComponent.visibility = View.VISIBLE
                    } else {
                        binding.libCultureActivityCultureDetailPreFilledComponent.visibility = View.GONE
                    }
                }

                ApplyStatus.NOT_START -> {
                    cultureInfoBean.existPreApplyInfo.apply {
                        if (null != this) {
                            binding.libCultureActivityCultureDetailPreFilledComponent.insert(
                                cultureInfoBean = cultureInfoBean,
                                activityId = activityId,
                            )
                            binding.libCultureActivityCultureDetailPreFilledComponent.visibility = View.VISIBLE
                        } else {
                            binding.libCultureActivityCultureDetailPreFilledComponent.visibility = View.GONE
                        }
                    }
                }
            }
        }

        binding.libCultureActivityCultureDetailAddressView.insert(baseInfo)

        val stationCode = baseInfo.stationCode
        requestDistance(stationCode)


        when (baseInfo.publishStatus) {
            CultureDetailResponse.PublishStatus.NOT_RELEASE, CultureDetailResponse.PublishStatus.CANCEL_RELEASE -> {
                setBottomOnCancel()
                binding.libCultureActivityCultureDetailCancelTipsView.visibility = View.VISIBLE
                binding.libCultureActivityCultureDetailFailedView.visibility = View.GONE
                binding.libCultureActivityCultureDetailShareContainer.visibility = View.GONE
                binding.libCultureActivityCultureDetailCollectButtonContainer.visibility = View.GONE
                binding.libCultureActivityCultureDetailFooter.visibility = View.GONE

                setStatusBarColor(android.R.color.transparent)
                statusBarDarkModeFullScreen()
            }

            CultureDetailResponse.PublishStatus.DELETED -> {
                setBottomOnNormal()
                binding.libCultureActivityCultureDetailCancelTipsView.visibility = View.GONE
                binding.libCultureActivityCultureDetailFailedView.visibility = View.VISIBLE
                binding.libCultureActivityCultureDetailShareContainer.visibility = View.GONE
                binding.libCultureActivityCultureDetailCollectButtonContainer.visibility = View.GONE
                binding.libCultureActivityCultureDetailFailedView.setFailedDataTips("该活动已删除，先看看别的吧")
                binding.libCultureActivityCultureDetailFailedView.setFailedType(FailedView.FAILED_DATA)
                binding.libCultureActivityCultureDetailFooter.visibility = View.VISIBLE

                setStatusBarColor(android.R.color.transparent)
                statusBarLightModeFullScreen()
            }

            CultureDetailResponse.PublishStatus.RELEASED -> {
                setBottomOnNormal()
                binding.libCultureActivityCultureDetailCancelTipsView.visibility = View.GONE
                binding.libCultureActivityCultureDetailFailedView.visibility = View.GONE
                binding.libCultureActivityCultureDetailShareContainer.visibility = View.VISIBLE
                binding.libCultureActivityCultureDetailCollectButtonContainer.visibility = View.VISIBLE
                binding.libCultureActivityCultureDetailFooter.visibility = View.VISIBLE

                binding.libCultureActivityCultureDetailBottomBarComponent.apply {
                    insert(cultureInfoBean, isApplySuccess, activityId)

                    updateSubscribeStatus(cultureInfoBean.subscribe)

                    setOnRefreshLogic { isCountdown ->
                        if (isCountdown) {//倒计时结束，则直接修改按钮状态
                            binding.libCultureActivityCultureDetailBottomBarComponent.apply {
                                cultureInfoBean.baseInfo.applyStatus = ApplyStatus.IN_PROGRESS
                                insert(cultureInfoBean, isApplySuccess, activityId)
                            }
                        }
//                        doRequest(activityId)
                        //倒计时结束后，不在刷新当前页面，而是直接显示立即报名

                    }

                    setOnApplyLogic {
                        checkIfRegistrationIsPossible(cultureInfoBean.baseInfo)
                    }

                    setOnRemindLogic {
                        checkWriteCalendarPermission {
                            toggleRemindStatus(true)
                        }
                    }
                }

                setStatusBarColor(android.R.color.transparent)
                statusBarDarkModeFullScreen()
            }
        }

        //通过合并文化活动getCultureProductList方法合并过来
        val guestWorksList = cultureInfoBean.guestWorksList
        guestWorksList.apply {
            binding.libCultureActivityCultureDetailProductModule.insert(this)

            if (this.isNotEmpty()) {
                binding.libCultureActivityCultureDetailProductModule.visibility = View.VISIBLE
            } else {
                binding.libCultureActivityCultureDetailProductModule.visibility = View.GONE
            }
        }
    }

    private val write = Manifest.permission.WRITE_CALENDAR
    private val read = Manifest.permission.READ_CALENDAR

    private val launcher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        toggleRemindStatus(true == it[write] && true == it[read])
    }

    /**
     * 检测是否有写入日历的权限并申请
     */
    private fun checkWriteCalendarPermission(block: () -> Unit) {
        if (PackageManager.PERMISSION_GRANTED == checkSelfPermission(write) && PackageManager.PERMISSION_GRANTED == checkSelfPermission(
                read
            )
        ) {
            block()
        } else {
            launcher.launch(arrayOf(write, read))
        }
    }

    /**
     * 切换订阅状态
     */
    private fun toggleRemindStatus(canWriteToCalendar: Boolean) {
        cultureViewModel.toggleSubscribeStatus(CultureGetPreFilledRequest(activityId)).observe(this) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    response.response?.data.apply {
                        if (true == this) {
                            binding.libCultureActivityCultureDetailBottomBarComponent.updateSubscribeStatus(true)

                            addToCalendar(canWriteToCalendar)
                        }
                    }
                }
            }
        }
    }

    /**
     * 将订阅事件添加到日历
     */
    private fun addToCalendar(canWriteToCalendar: Boolean) {
        cultureInfoBean?.baseInfo?.apply {
            joinPhoneCalendarConfig(
                calendarEntity = CalendarEntity(
                    title = activityName,
                    startTime = applyStartTime.convertToTimestamp(),
                    endTime = applyEndTime.convertToTimestamp(),
                    description = "活动报名将于${applyStartTime}在西西弗App开始报名，敬请关注",
                    alarmOffset = 5
                ),
                canWriteToCalendar = canWriteToCalendar
            )
        }
    }

    /**
     * 添加到日历
     */
    private fun joinPhoneCalendarConfig(calendarEntity: CalendarEntity?, canWriteToCalendar: Boolean) {
        if (canWriteToCalendar) {
            dynamicJoinCalendar(calendarEntity)
        }

        CultureSubscribeNoticeDialog(canWriteToCalendar).open(supportFragmentManager)
    }

    private fun dynamicJoinCalendar(calendarEntity: CalendarEntity?) {
        calendarEntity?.let {
            val remindTimeStamp = it.startTime.toString()
            val remindEndTimeStamp = it.endTime.toString()
            val previousMinutes = calendarEntity.alarmOffset
            if (remindTimeStamp.isNotEmpty()) {
                lifecycleScope.launch {
                    val mill = remindTimeStamp.toLong()
                    val endMill = remindEndTimeStamp.toLong()
                    CalendarReminderUtils.addCalendarForActivityEvent(
                        this@CultureDetailActivity,
                        calendarEntity.title,
                        calendarEntity.description,
                        mill,
                        mill,
                        previousMinutes.toInt()
                    ) { type, calId ->
                        if (type == 0) {
                            Poseidon.putString(calendarEntity.id, calId)
                        }
                    }
                }
            }
        }
    }

    /**
     * 根据后台返回的顺序重新组装嘉宾数据
     */
    private fun append(cultureInfoBean: CultureDetailResponse.CultureInfoBean): ArrayList<VipsEntity> {
        val arrayList = arrayListOf<VipsEntity>()

        val authorList = cultureInfoBean.authorInfoList
        val guestList = cultureInfoBean.guestInfoList
        val authorAndGuestSortList = cultureInfoBean.activityGuestSortList
        authorAndGuestSortList.forEach { sortBean ->
            when (sortBean.type) {
                1 -> {
                    if (authorList.isNotEmpty()) {
                        val targetAuthorBean = authorList.find { it.authorCode == sortBean.refId }
                        if (null != targetAuthorBean) {
                            arrayList.add(
                                VipsEntity(
                                    id = targetAuthorBean.authorCode,
                                    vipName = targetAuthorBean.authorName,
                                    description = targetAuthorBean.description,
                                    imgUrl = targetAuthorBean.imgUrl,
                                    vipType = VipsEntity.VipType.VIP_AUTHOR,
                                )
                            )
                        }
                    }
                }

                2 -> {
                    if (guestList.isNotEmpty()) {
                        val targetGuestBean = guestList.find { it.guestId == sortBean.refId }
                        if (null != targetGuestBean) {
                            arrayList.add(
                                VipsEntity(
                                    vipName = targetGuestBean.guestName,
                                    description = targetGuestBean.description,
                                    imgUrl = targetGuestBean.imgUrl,
                                    vipType = VipsEntity.VipType.VIP_GUEST,
                                )
                            )
                        }
                    }
                }
            }
        }
        return arrayList
    }

    private fun requestDistance(stationCode: String) {
        if (stationCode.isNotEmpty()) {
            if (PackageManager.PERMISSION_GRANTED == ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            ) {
                location { aMapLocation ->
                    searchViewModel.stationDistance(
                        StationDistanceRequest(
                            stationCode = stationCode,
                            glongitude = aMapLocation.longitude.toString(),
                            glatitude = aMapLocation.latitude.toString()
                        )
                    ).observe(this) { response ->
                        when (response) {
                            is RemoteWrapResponse.Error -> {}

                            is RemoteWrapResponse.Success -> {
                                response.response?.let {
                                    val distance = try {
                                        it.data.toDouble()
                                    } catch (e: Exception) {
                                        0.0
                                    }

                                    distanceContent = String.format(
                                        "距您%s\u0020·\u0020",
                                        if (distance < 1) "${distance * 1000}m" else "${
                                            String.format(
                                                Locale.CHINA,
                                                "%.1f",
                                                distance
                                            )
                                        }km"
                                    )
                                    binding.libCultureActivityCultureDetailAddressView.insert(distanceContent)

//                                    binding.libCultureActivityCultureDetailShowDistance.text =
//                                        String.format("距您%s\u0020·\u0020", if (distance < 1) "${distance * 1000}m" else "${String.format(Locale.CHINA, "%.1f", distance)}km")

                                    binding.libCultureActivityCultureDetailPreFilledComponent.updateDistanceContent(
                                        distanceContent
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // 获取评论列表成功
    private var getCommentListOk = false

    // 获取评论数量成功
    private var getCommentNumOk = false

    // 评论列表
    private var commentList = mutableListOf<CommentEntity>()

    // 评论数量
    private var commentNum = 0

    /**
     * 获取评论信息
     */
    private fun getCommentInfo() {
        if (!Poseidon.getBoolean(CommonConstant.SpKey.NETWORK_DELAY_ACTIVITY_IS_START, false)) {
            getCommentListOk = false
            getCommentNumOk = false
            getCultureComment()
            getCultureCommentCount()
        }
    }

    /**
     * 获取评论信息成功
     */
    private fun getCommentOk() {
        if (getCommentListOk && getCommentNumOk) {
            binding.libCultureActivityCultureDetailCommentList.visibility = View.VISIBLE
            binding.libCultureActivityCultureDetailCommentView.setData(commentNum, commentList)
        }
    }

    /**
     * 获取详情显示评论内容
     */
    private fun getCultureComment() {
        commentList.clear()
        val params = GetOneLevelCommentPageRequest(
            refId = activityId,
            refType = 5,
            pageNum = 1,
            pageSize = 3,
            type = "1"
        )
        commentsViewModel.getOneLevelCommentPage(params).observe(this) {
            getCommentListOk = true
            it.response?.let { response ->
                commentList.addAll(response.data.records)
            }
            getCommentOk()
        }
    }

    /**
     * 获取评论数量
     */
    private fun getCultureCommentCount() {
        focusCardViewViewModel.getAppMainCommentCount(5, activityId).observe(this) {
            getCommentNumOk = true
            it.response?.let { response ->
                commentNum = response.data.toInt()

                binding.libCultureActivityCultureDetailBottomBarComponent.updateCommentCount(commentNum)
            }
            getCommentOk()
        }
    }

    /**
     * 进入评论详情
     */
    private fun goCommentDetail() {
        ARouter.getInstance().build(Router.ActivityScope.allCommentsX)
            .withString(CommonConstant.BundleKey.CATEGORY_ID, activityId)
            .withInt(CommonConstant.BundleKey.COMMENT_REFTYPE, 5)
            .navigation()
    }

    private fun getCultureDetailShareObject(shareBean: CultureShareResponse.ShareBean): ShareObject {
        //处理分享链接
        val title = shareBean.activityName
        val formatTitle = String.format(
            "%s %s丨%s",
            shareBean.activityStartTime.convert("MM/dd"),
            shareBean.areaCity,
            title
        )
        val desc = shareBean.activityDescription
        val time = String.format(
            "%s - %s", shareBean.activityStartTime.convert("yyyy.MM.dd HH:mm"),
            shareBean.activityEndTime.convert("HH:mm")
        )
        val address = shareBean.addressDetail
        val coverUrl = shareBean.placardImg
        var shareUrl = shareBean.h5Url

        if ("" != shareUrl) {
            shareUrl = shareUrl.urlDecode()
        }
        val linkObject = ShareObject.LinkObject(
            wechatTitle = formatTitle,
            momentsTitle = formatTitle,
            weiboTitle = formatTitle,
            desc = desc,
            linkUrl = shareUrl,
            coverUrl = coverUrl
        )

        val normalObject = ShareObject.NormalObject(
            title = formatTitle,
            desc = desc,
            coverUrl = coverUrl,
            bitmaps = null,
            imageUrls = null,
            authorPress = null,
            posterType = ShareEnum.PosterType.MARKETING
        )

        val marketingObject = ShareObject.MarketingObject(
            title = title,
            subTitle = desc,
            coverUrl = coverUrl,
            time = time,
            address = address,
            shareUrl = shareUrl,
            posterType = ShareEnum.PosterType.MARKETING
        )

        val cultureDetailObject = ShareObject.CultureDetailObject(
            type = 0,
            activityId = activityId,
            title = formatTitle,
            description = desc,
            avatarUrl = coverUrl,
        )

        val personalLetterObj =
            ShareObject.PersonalLetterObject(type = ShareObject.MessageType.Culture, cultureDetailObject = cultureDetailObject)

        return ShareObject(
            stype = ShareEnum.SourceType.CULTURE_DETAIL,
            qrUrl = shareUrl,
            linkUrl = shareUrl,
            normalObject = normalObject,
            marketingObject = marketingObject,
            commentObject = null,
            userObject = null,
            linkObject = linkObject,
            personalLetterObject = personalLetterObj,
        )
    }

    /**
     * 首行缩进的SpannableString
     *
     * @param label 标签信息
     * @param labelView 标签View
     * @param description 描述信息
     */
    private fun getSpannableString(label: String, labelView: TextView, description: String): SpannableString {
        val spannableString = SpannableString(description)
        val marginSpanSize = (labelView.computeTextLen(label) + 24f.roundPx()).let {
            if (it < 84f.roundPx()) {
                it.toInt() + 5f.roundPx()
            } else {
                84f.roundPx() + 5f.roundPx()
            }
        } //文字宽度+ 背景padding4dp+间隔2dp
        val leadingMarginSpan: LeadingMarginSpan = LeadingMarginSpan.Standard(marginSpanSize, 0) //仅首行缩进
        spannableString.setSpan(leadingMarginSpan, 0, description.length, Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
        return spannableString
    }


    private fun exitActivity() {
        if (this::mSourceFrom.isInitialized && mSourceFrom == "ExternalInjectImpl") {
            ARouter.getInstance()
                .build(Router.ActivityScope.MAIN_ACTIVITY)
                .navigation()
        } else {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            exitActivity()
        }
        return false
    }
}