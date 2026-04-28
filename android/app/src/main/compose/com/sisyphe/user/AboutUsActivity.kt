package com.sisyphe.user

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.PreferenceViewModel
import com.lego.basic.LegoText
import com.lego.component.LegoActionBar
import com.lego.design.Lego
import com.lego.design.lego_design_color_background_brand_tertiary_6
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_2
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_xl
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.sisyphe.framework.IPreferenceInterface
import com.sisyphe.framework.actualWidth
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.getCommunityConvention
import com.sisyphe.toolkit.getFilingProtocol
import com.sisyphe.toolkit.getLogoutProtocol
import com.sisyphe.toolkit.getPersonSdk
import com.sisyphe.toolkit.getThirdSdk
import com.sisyphe.toolkit.getUserPrivacy
import com.sisyphe.toolkit.getUserProtocol
import com.sisyphe.toolkit.toast
import com.sisyphe.toolkit.versionCode
import com.sisyphe.toolkit.versionName
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.Locale
import javax.inject.Inject


@Route(path = Router.ActivityScope.aboutUsForCompose, name = "关于我们Compose")
@AndroidEntryPoint
class AboutUsActivity : AppCompatActivity() {

    private val mapList by lazy {
        linkedMapOf(
            "用户协议" to "",
            "隐私政策" to "",
            "第三方共享信息清单" to "",
            "收集个人信息清单" to "",
            "账号注销须知" to "",
            "社区公约" to "",
            "公司证照" to "",
            "检查更新" to versionName(inBuildVersion = true),
        )
    }

    private val preferenceViewModel: PreferenceViewModel by viewModels()

    @Inject
    lateinit var preferenceInterface: IPreferenceInterface

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        statusBarLightMode()
        setStatusBarColor(android.R.color.white)

        setContent {
            MaterialTheme {
                Scaffold(
                    topBar = {
                        LegoActionBar(
                            title = "关于我们",
                            navigationImageVector = Lego.Default.ArrowLeft(),
                            navigationClick = { finish() },
                        )
                    },
                    bottomBar = {
                        BottomBar()
                    },
                    containerColor = Color(0xFFF0F0F0),
                ) {
                    MainBody(
                        preferenceViewModel = preferenceViewModel,
                        dataList = mapList,
                        modifier = Modifier.padding(it)
                    ) { key ->
                        when (key) {
                            "用户协议" -> {
                                //WebsiteActivity 页面跳转(用户协议)
                                ARouter.getInstance().build(Router.ActivityScope.websiteAct)
                                    .withString(CommonConstant.BundleKey.TITLE, "西西弗APP用户协议")
                                    .withString(CommonConstant.BundleKey.TURN_URL, getUserProtocol())
                                    .navigation()
                            }

                            "隐私政策" -> {
                                //WebsiteActivity 页面跳转(隐私政策)
                                ARouter.getInstance().build(Router.ActivityScope.websiteAct)
                                    .withString(CommonConstant.BundleKey.TITLE, "西西弗APP隐私政策")
                                    .withString(CommonConstant.BundleKey.TURN_URL, getUserPrivacy())
                                    .navigation()
                            }

                            "第三方共享信息清单" -> {
                                //WebsiteActivity 页面跳转(第三方共享信息清单)
                                ARouter.getInstance().build(Router.ActivityScope.websiteAct)
                                    .withString(CommonConstant.BundleKey.TITLE, "第三方共享信息清单")
                                    .withString(CommonConstant.BundleKey.TURN_URL, getThirdSdk())
                                    .navigation()
                            }

                            "收集个人信息清单" -> {
                                //WebsiteActivity 页面跳转(收集个人信息清单)
                                ARouter.getInstance().build(Router.ActivityScope.websiteAct)
                                    .withString(CommonConstant.BundleKey.TITLE, "收集个人信息清单")
                                    .withString(CommonConstant.BundleKey.TURN_URL, getPersonSdk())
                                    .navigation()
                            }

                            "账号注销须知" -> {
                                //WebsiteActivity 页面跳转(账号注销)
                                ARouter.getInstance()
                                    .build(Router.ActivityScope.logoutProtocol)
                                    .withString(CommonConstant.BundleKey.HYBRID_TITLE, "西西弗APP账号注销须知")
                                    .withString(CommonConstant.BundleKey.HYBRID_URL, getLogoutProtocol())
                                    .navigation()
                            }

                            "社区公约" -> {
                                ARouter.getInstance().build(Router.ActivityScope.websiteAct)
                                    .withString(CommonConstant.BundleKey.TITLE, "社区公约")
                                    .withString(CommonConstant.BundleKey.TURN_URL, getCommunityConvention())
                                    .navigation()
                            }

                            "公司证照" -> {
                                //公司证照
                                ARouter.getInstance().build(Router.ActivityScope.licenseAct).navigation()
                            }

                            "检查更新" -> {
                                val response = preferenceViewModel.checkUpdateOfLiveData.value
                                if (null != response) {
                                    preferenceInterface.extractVersionUpdate(this, response, IPreferenceInterface.VersionUpdateType.MANUAL_UPDATE) { isNew ->
                                        if (isNew) {
                                            toast("当前已是最新版本！")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        preferenceViewModel.checkUpdateForCompose(versionName(), CommonConstant.PLATFORM_ANDROID)
    }

    @Composable
    private fun MainBody(
        modifier: Modifier = Modifier,
        preferenceViewModel: PreferenceViewModel = viewModel(),
        dataList: Map<String, String> = mapOf(),
        onClickListener: (key: String) -> Unit = {}
    ) {
        val checkUpdateState = preferenceViewModel.checkUpdateOfLiveData.observeAsState()
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            content = {
                item {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = lego_design_spacing_xl),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.lib_standard_ic_about_logo),
                            contentDescription = null,
                            modifier = Modifier
                                .width(98.dp.actualWidth())
                                .aspectRatio(1f),
                        )
                    }
                }
                dataList.forEach { (title, value) ->
                    item {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .padding(bottom = 0.5.dp)
                                .clickable {
                                    onClickListener(title)
                                }
                                .background(color = Color.White)
                                .padding(horizontal = lego_design_spacing_m),
                        ) {
                            LegoText(
                                text = title,
                                attribute = lego_design_label_02_400,
                                color = lego_design_color_text_icon_black_1,
                            )

                            if (value.isNotEmpty()) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xxs),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val response = checkUpdateState.value?.response
                                    if ((response?.data?.innerVersionNo ?: 0) > versionCode()) {
                                        Box(
                                            modifier = Modifier
                                                .size(lego_design_spacing_xs)
                                                .background(color = lego_design_color_background_brand_tertiary_6, shape = CircleShape),
                                        )
                                    }
                                    LegoText(
                                        text = value,
                                        attribute = lego_design_label_02_400,
                                        color = lego_design_color_text_icon_black_2
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = Lego.Default.ArrowRight(),
                                    contentDescription = null,
                                    tint = lego_design_color_text_icon_black_2,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            },
        )
    }

    @Composable
    private fun BottomBar() {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(lego_design_spacing_xxs),
            modifier = Modifier
                .padding(bottom = lego_design_spacing_m)
                .fillMaxWidth()
                .background(color = Color(0xFFF0F0F0))
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clickable {
                        ARouter
                            .getInstance()
                            .build(Router.ActivityScope.websiteAct)
                            .withString(CommonConstant.BundleKey.TITLE, "ICP/IP地址/域名信息备案管理系统")
                            .withString(CommonConstant.BundleKey.TURN_URL, getFilingProtocol())
                            .navigation()
                    },
            ) {
                LegoText(
                    text = "ICP备案号：渝ICP备20001350号-2A",
                    attribute = lego_design_label_03_400,
                    color = lego_design_color_text_icon_black_3
                )

                Icon(
                    imageVector = Lego.Default.ArrowRight(),
                    contentDescription = null,
                    tint = lego_design_color_text_icon_black_3,
                    modifier = Modifier.size(12.dp)
                )
            }

            var lastYear by remember { mutableStateOf("") }

            AnimatedVisibility(
                visible = lastYear.isNotEmpty(),
                enter = fadeIn(),
            ) {
                LegoText(
                    text = lastYear,
                    attribute = lego_design_label_03_400,
                    color = lego_design_color_text_icon_black_3
                )
            }

            LegoText(
                text = "重庆西西弗网络有限公司\u0020版权所有",
                attribute = lego_design_label_03_400,
                color = lego_design_color_text_icon_black_3
            )

            LaunchedEffect(Unit) {
                lastYear = String.format(Locale.CHINA, "Copyright©2019-%s", SimpleDateFormat("yyyy", Locale.CHINA).format(System.currentTimeMillis()))
            }
        }
    }
}