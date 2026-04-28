package com.sisyphe.mobile.activity.ai

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.google.gson.Gson
import com.lego.design.lego_design_color_background_gray_2
import com.poseidon.Poseidon
import com.sisyphe.ai.dialog.AiOtherStoreListDialogComponent
import com.sisyphe.framework.setNavigatorBarColor
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.viewTrack
import com.sisyphe.gaea.pojo.mirror.request.AiRequestHistoryDetailResponse.AiRequestHistoryDetailItem
import com.sisyphe.login.event.LoginResultEvent
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.ai.event.CloseAiConversationEvent
import com.sisyphe.mobile.activity.ai.function.AiMessageItemLogo
import com.sisyphe.mobile.activity.ai.stt.SpeakToText
import com.sisyphe.mobile.activity.ai.view.ALocationAlertCompose
import com.sisyphe.mobile.activity.ai.view.AiActionBarCompose
import com.sisyphe.mobile.activity.ai.view.AiBottomSheetCompose
import com.sisyphe.mobile.activity.ai.view.AiChatCoverCompose
import com.sisyphe.mobile.activity.ai.view.AiChatScreenCompose
import com.sisyphe.mobile.activity.ai.view.AiChooseStoreCompose
import com.sisyphe.mobile.activity.ai.view.AiReportCompose
import com.sisyphe.mobile.activity.ai.view.AiScrollToBottomCompose
import com.sisyphe.mobile.activity.ai.view.AlertDialogCompose
import com.sisyphe.mobile.activity.ai.viewModel.AiIntentViewModel
import com.sisyphe.mobile.activity.ai.viewModel.AiMessageViewModel
import com.sisyphe.mobile.commodity.CommodityMaterialNavigationDialogComponent
import com.sisyphe.mobile.commodity.CommodityMaterialViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.util.UUID

/**
 * ai 聊天界面
 */
@Route(path = Router.ActivityScope.aiConversationActivity, name = "聊天界面")
class AiConversationActivity : AppCompatActivity() {

    private val uuid by lazy { UUID.randomUUID().toString() }

    @Autowired(name = CommonConstant.BundleKey.SHOW_AI_HISTORY)
    @JvmField
    var showHistory: Boolean = false

    @Autowired(name = CommonConstant.BundleKey.AI_HISTORY_DATA)
    @JvmField
    var historyDetail: String = ""


    private lateinit var aiLocationManage: AiLocationManage

    private val aiMessageViewModel: AiMessageViewModel by viewModels()

    private val aiIntentViewModel: AiIntentViewModel by viewModels()

    private val commodityMaterialViewModel: CommodityMaterialViewModel by viewModels()

    private val launcher by lazy {
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                SpeakToText.grantPermission()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewTrack {
            buildJsonObject {
                put("Page", "AI助手")
            }
        }

        statusBarLightModeFullScreen()
        setStatusBarColor(android.R.color.transparent)
        setNavigatorBarColor(R.color.color_f5f5f5)

        aiMessageViewModel.initDefaultData(application)
        EventBus.getDefault().register(this)
        ARouter.getInstance().inject(this)

        aiLocationManage = AiLocationManage(aiIntentViewModel, aiMessageViewModel, this)
        aiLocationManage.initPermissionLauncherListener()

        //历史记录恢复
        if (showHistory) {
            val aiRequestHistoryDetailList = Gson().fromJson(historyDetail, Array<AiRequestHistoryDetailItem>::class.java).toList()
            aiMessageViewModel.getHistoryData(aiRequestHistoryDetailList)
        } else {
            val isShowKeyboard = Poseidon.getBoolean(CommonConstant.SpKey.AI_IS_SHOW_KEYBOARD, true)
            aiIntentViewModel.isOpenKeyBord.value = isShowKeyboard
        }


        setContent {
            aiIntentViewModel.aiLocationCityTag.observeAsState()

            val showSheetCustom = remember {
                aiIntentViewModel.isShowBottomSheet
            }

            val isHideStartLocationAlert = remember {
                aiMessageViewModel.isHideStartLocationAlert
            }

            val isShowWelcome = remember { aiMessageViewModel.isShowWelcome }

            val isLocationSuccess by remember { aiIntentViewModel.isLocationSuccess }

            Box(
                modifier = Modifier
                    .background(color = lego_design_color_background_gray_2)
            ) {

                //背景色
                Image(
                    painter = painterResource(R.mipmap.ic_ai_background_top),
                    contentDescription = "背景色",
                    modifier = Modifier.fillMaxWidth(),
                    contentScale = ContentScale.FillWidth
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 40.dp)
                ) {
                    //主架构
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                    ) {
                        AiActionBarCompose(
                            onClickOpenLocationPermission = {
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
                                            this@AiConversationActivity.packageName,
                                            null
                                        )
                                    })
                                }
                            },
                            onClickNewConversation = {
                                recreateConversation()
                            },
                            onClickHistory = {
                                ARouter
                                    .getInstance()
                                    .build(Router.ActivityScope.aiMessageHistoryActivity)
                                    .withString(CommonConstant.BundleKey.UUID, uuid)
                                    .navigation()
                            }
                        )

                        AiChatScreenCompose()

                        AlertDialogCompose()
                    }


                }

                //lego页面
                if (isShowWelcome.value) {
                    AiMessageItemLogo()
                }


                //定位提示
                if (!isLocationSuccess && !Poseidon.getBoolean(
                        CommonConstant.SpKey.HAS_SHOW_LOCATION_ALERT,
                        false
                    ) && !isHideStartLocationAlert.value
                ) {
                    ALocationAlertCompose()
                }


                //滑动到底部view
                AiScrollToBottomCompose()

                //底部弹出BottomSheet
                AiBottomSheetCompose(showSheetCustom) {
                    if (aiIntentViewModel.isShowBottomSheetType.value == 0) {
                        AiChooseStoreCompose(showSheetCustom)
                    } else {
                        AiReportCompose(showSheetCustom)
                    }
                }

                //全局item删除弹出层
                AiChatCoverCompose()
            }

            val onNavigationDialogVisible by remember { commodityMaterialViewModel.onNavigationDialogVisible }
            if (onNavigationDialogVisible) {
                CommodityMaterialNavigationDialogComponent(
                    activity = this,
                    commodityMaterialViewModel = commodityMaterialViewModel,
                )
            }

            val isOtherStoreListDialogVisible by remember { aiIntentViewModel.isOtherStoreListDialogVisible }
            if (isOtherStoreListDialogVisible) {
                AiOtherStoreListDialogComponent(
                    aiIntentViewModel = aiIntentViewModel,
                    commodityMaterialViewModel = commodityMaterialViewModel,
                )
            }

            val isShowMemberShipCode = remember { aiIntentViewModel.isShowMemberShipCode }
            LaunchedEffect(isShowMemberShipCode.value) {
                if (isShowMemberShipCode.value) {
                    window.setFlags(
                        android.view.WindowManager.LayoutParams.FLAG_SECURE,
                        android.view.WindowManager.LayoutParams.FLAG_SECURE
                    )
                } else {
                    window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
                }
            }
        }

        initSTTSDK(launcher)
    }

    /**
     * 重新创建一个会话。退出前先取标题
     */
    private fun recreateConversation() {
        finish()
        ARouter.getInstance()
            .build(Router.ActivityScope.aiConversationActivity)
            .navigation()
    }

    private var count = 3

    /**
     * 拉取语音转文字 sdk token
     */
    private fun initSTTSDK(permissionLauncher: ActivityResultLauncher<String>) {
        requestSTTToken {
            SpeakToText.getInstance(application, permissionLauncher) {
                if (count > 0) {
                    count--
                    initSTTSDK(permissionLauncher)
                } else {
                    count = 3
                }
            }
        }
    }

    /**
     * 请求语音转文字 sdk token
     */
    private fun requestSTTToken(success: () -> Unit = {}) {
        aiIntentViewModel.getNuiToken().observe(this) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    response.response?.data?.apply {
                        Poseidon.putString(CommonConstant.SpKey.STT_TOKEN, this.token)
                        Poseidon.putLong(
                            CommonConstant.SpKey.STT_EXPIRED_TIME,
                            this.expireTime * 1000L
                        )
                    }
                    success()
                }
            }
        }
    }


    @Subscribe(threadMode = ThreadMode.MAIN)
    @Suppress("Unused")
    fun onEvent(event: Any?) {
        when (event) {
            is CloseAiConversationEvent -> {
                if (event.uuid == this.uuid) {
                    finish()
                }
            }

            //登录成功，开启新的页面
            is LoginResultEvent -> {
                val resultCode: Int = event.resultCode
                if (resultCode == 0) {
                    //登录成功，开启新的页面
                    val intent = intent
                    finish()
                    startActivity(intent)

                }
            }
        }
    }


    override fun onResume() {
        super.onResume()
        val hasPermission = aiLocationManage.hasPermission()
        if (hasPermission && !aiIntentViewModel.hasGetLocationPermission.value) {
            aiLocationManage.requestAiLocation()
        }
    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        SpeakToText.release()
        super.onDestroy()
    }
}