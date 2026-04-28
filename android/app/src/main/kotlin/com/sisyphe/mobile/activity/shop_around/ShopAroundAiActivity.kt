package com.sisyphe.mobile.activity.shop_around

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_color_background_gray_2
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_title_04_500
import com.lego.modifier.clickableNoInteraction
import com.poseidon.Poseidon
import com.sisyphe.ai.dialog.AiOtherStoreListDialogComponent
import com.sisyphe.framework.setNavigatorBarColor
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarDarkModeFullScreen
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.login.event.LoginResultEvent
import com.sisyphe.mobile.R
import com.sisyphe.mobile.activity.ai.AiLocationManage
import com.sisyphe.mobile.activity.ai.stt.SpeakToText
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
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

/**
 * 逛店主页
 */
@Route(path = Router.ActivityScope.storeAroundAiActivity, name = "Ai")
@AndroidEntryPoint
class ShopAroundAiActivity : AppCompatActivity() {

    @Autowired(name = CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM_SPU_CODE)
    @JvmField
    var spuCode: String = ""

    @Autowired(name = CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM_STATION_NAME)
    @JvmField
    var stationName: String = ""

    //0 来自首页  1 来自逛店详情
    @Autowired(name = CommonConstant.BundleKey.SHOP_AROUND_DETAIL_FROM)
    @JvmField
    var comeFrom: Int = 0

    @Autowired(name = CommonConstant.BundleKey.SHOP_AROUND_DETAIL_FROM_BOOK_NAME)
    @JvmField
    var bookName: String = ""

    @Autowired(name = CommonConstant.BundleKey.SHOP_AROUND_HEAVY_FROM_STATION_CODE)
    @JvmField
    var stationCode: String  = ""


    private val launcher by lazy {
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                SpeakToText.grantPermission()
            }
        }
    }

    private lateinit var aiLocationManage: AiLocationManage

    private val aiMessageViewModel: AiMessageViewModel by viewModels()

    private val aiIntentViewModel: AiIntentViewModel by viewModels()

    private val commodityMaterialViewModel: CommodityMaterialViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        setStatusBarColor(android.R.color.transparent)
        setNavigatorBarColor(R.color.color_f5f5f5)
        ARouter.getInstance().inject(this)

        EventBus.getDefault().register(this)

        if (comeFrom == 1) {
            statusBarLightModeFullScreen()
        } else {
            statusBarDarkModeFullScreen()
        }

        aiMessageViewModel.initDefaultData(application)
        if (comeFrom == 1) {
            aiIntentViewModel.isShowInputHint = "这本书更多的问题都可以问我"
        }
        aiIntentViewModel.comeFromShopAroundSpuCode = spuCode
        aiMessageViewModel.comeFromShopAroundSpuCode = spuCode
        val comeFromName = if (comeFrom == 0) {
            "STORE_VISIT_HOME"
        } else {
            "STORE_VISIT_DETAIL"
        }
        aiIntentViewModel.comeFrom.value = comeFromName
        aiMessageViewModel.comeFrom.value = comeFromName
        aiMessageViewModel.stationName = stationName
        aiMessageViewModel.stationCode = stationCode
        aiLocationManage = AiLocationManage(aiIntentViewModel, aiMessageViewModel, this)
        aiLocationManage.initPermissionLauncherListener()

        setContent {
            val showSheetCustom = remember {
                aiIntentViewModel.isShowBottomSheet
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color = Color(0x80000000))
                    .padding(top = 44.dp)
                    .background(color = lego_design_color_background_gray_2, shape = RoundedCornerShape(8.dp))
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

                ) {
                    //主架构
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                    ) {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp, start = lego_design_spacing_m, end = lego_design_spacing_m),
                            contentAlignment = Alignment.CenterStart
                        ) {

                            Icon(
                                imageVector = Lego.Default.CloseRegular(),
                                contentDescription = "关闭当前页面",
                                modifier = Modifier
                                    .clickableNoInteraction {
                                        finish()
                                    }
                                    .size(24.dp),
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_ai_actionbar_logo),
                                    "",
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(lego_design_spacing_xs))
                                LegoText("西西弗AI助手小西", attribute = lego_design_title_04_500)
                            }

                        }

                        AiChatScreenCompose()

                        AlertDialogCompose()
                    }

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