package com.sisyphe.user

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.component.LegoActionBar
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.framework.dialog.RealNameAuthorizationDialog
import com.sisyphe.framework.event.RealNameAuthorizationEvent
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.getRealNameAuthorizationProtocol
import com.sisyphe.user.viewModel.LocalUserViewModel
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

@Route(path = Router.ActivityScope.realNameAuthorizationForCompose, name = "实名认证Compose")
@AndroidEntryPoint
class RealNameAuthorizationActivity : AppCompatActivity() {

    private val userViewModel: LocalUserViewModel by viewModels()

    @Autowired(name = CommonConstant.BundleKey.REAL_NAME_AUTHORIZATION)
    @JvmField
    var isRealNameAuthorization: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)

        systemBarAppearance {
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
            statusBarColor(android.graphics.Color.WHITE)
            navigationBarColor(android.graphics.Color.parseColor("#F5F5F5"))
        }

        setContent {
            MaterialTheme {
                Surface() {
                    Scaffold(
                        topBar = {
                            LegoActionBar(navigationIconRes = R.drawable.lib_framework_ic_back_dark, title = "账号实名认证", navigationClick = {
                                onBackPressed()
                            })
                        },
                    ) {
                        MainBody(
                            modifier = Modifier
                                .padding(it)
                                .fillMaxSize(),
                            userViewModel = userViewModel
                        )
                    }
                }
            }
        }

        userViewModel.updateRealNameAuthorization(isRealNameAuthorization)

        userViewModel.checkRealNameAuthorizationForCompose()
    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    @Composable
    private fun MainBody(modifier: Modifier = Modifier, userViewModel: LocalUserViewModel = viewModel()) {
        val checkRealNameAuthorizationOfLiveData = userViewModel.checkRealNameAuthorizationOfLiveData.observeAsState()

        val authorizationStatus = userViewModel.hasRealNameAuthorization.observeAsState(false)

        Column(
            modifier = modifier.background(color = Color(0xFFFAFAFA)), horizontalAlignment = Alignment.CenterHorizontally
        ) {
            //tips
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(color = Color(0xFFFBF5EF), shape = RoundedCornerShape(4.dp))
                        .border(
                            width = (0.5).dp, color = Color(0xFFD7A462), shape = RoundedCornerShape(4.dp)
                        )
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.lib_user_logout_account_assets_ico_waring),
                        contentDescription = null,
                        modifier = Modifier.padding(start = 8.dp, top = 8.dp),
                    )
                    Text(
                        text = "西西弗APP的账号实名认证主要用于您在平台上使用阅读卡、礼品卡的相关功能。我们将采取严格的信息保护措施，确保您的个人信息安全。",
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = Color(0xFFD98D23),
                        fontWeight = FontWeight.Normal,
                        modifier = Modifier.padding(start = 4.dp, end = 8.dp, top = 6.dp, bottom = 8.dp)
                    )
                }
            }
            if (authorizationStatus.value) {
                //个人信息
                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        Modifier.background(color = Color(0xFFFFFFFF))
                    ) {
                        ItemView(
                            modifier = Modifier,
                            itemKey = "实名方式",
                            isDivider = true
                        ) {
                            Text(text = "${checkRealNameAuthorizationOfLiveData.value?.response?.data?.method?.alias}")
                        }
                        ItemView(
                            modifier = Modifier, itemKey = "实名人姓名", isDivider = true
                        ) {
                            Text(text = "${checkRealNameAuthorizationOfLiveData.value?.response?.data?.realName}")
                        }
                        ItemView(
                            modifier = Modifier, itemKey = "实名人证件号", isDivider = false
                        ) {
                            Text(text = "${checkRealNameAuthorizationOfLiveData.value?.response?.data?.authCode}")
                        }
                    }
                }

                //功能跳转
                Box(
                    modifier = Modifier.padding(
                        start = 0.dp, end = 0.dp, top = 12.dp, bottom = 0.dp
                    )
                ) {
                    Column(
                        Modifier.background(color = Color(0xFFFFFFFF))
                    ) {
                        ItemView(
                            modifier = Modifier
                                .clickable {
                                    RealNameAuthorizationDialog(RealNameAuthorizationDialog.RealNameAuthorizationShowType.UPDATE).open(supportFragmentManager)
                                }, itemKey = "更新实名认证信息", isDivider = true
                        ) {
                            Image(painter = painterResource(id = R.drawable.lib_user_arrow_right_black), contentDescription = null)
                        }
                        ItemView(
                            modifier = Modifier
                                .clickable {
                                    ARouter.getInstance().build(Router.ActivityScope.realNameAuthorizationDeleteConfirmActivity).navigation()
                                }, itemKey = "删除实名认证信息", isDivider = false
                        ) {
                            Image(painter = painterResource(id = R.drawable.lib_user_arrow_right_black), contentDescription = null)
                        }
                    }
                }
            } else {
                //实名跳转
                ItemView(
                    modifier = Modifier
                        .clickable {
                            RealNameAuthorizationDialog(RealNameAuthorizationDialog.RealNameAuthorizationShowType.CREATE).open(supportFragmentManager)
                        }, itemKey = "添加实名认证信息", isDivider = false
                ) {
                    Image(painter = painterResource(id = R.drawable.lib_user_arrow_right_black), contentDescription = null)
                }
            }

            //协议功能
            Box(
                modifier = Modifier.padding(
                    start = 0.dp, end = 0.dp, top = 16.dp, bottom = 0.dp
                )
            ) {
                Text(
                    text = "《西西弗APP实名须知》",
                    fontSize = 12.sp,
                    color = Color(0xFFD7A462),
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.clickable {
                        ARouter.getInstance().build(Router.ActivityScope.websiteAct).withString(CommonConstant.BundleKey.TITLE, "西西弗APP实名须知")
                            .withString(CommonConstant.BundleKey.TURN_URL, getRealNameAuthorizationProtocol()).navigation()
                    })
            }

        }
    }

    @Composable
    private fun ItemView(modifier: Modifier = Modifier, itemKey: String, isDivider: Boolean, content: @Composable BoxScope.() -> Unit = {}) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .height(64.dp)
                .background(Color(0xFFFFFFFF)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = itemKey,
                fontSize = 14.sp,
                color = Color(0xFF000000),
                fontWeight = FontWeight.Normal,
                modifier = Modifier.padding(start = 16.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(end = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                content.invoke(this)
            }
        }
        if (isDivider) {
            Divider(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.5.dp)
                    .padding(horizontal = 16.dp), color = Color(0xFFF0F0F0)
            )
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: RealNameAuthorizationEvent) {
        when (event.eventType) {
            RealNameAuthorizationEvent.RealNameAuthorizationEventType.CREATE -> {
                userViewModel.updateRealNameAuthorization(true)
                userViewModel.checkRealNameAuthorizationForCompose()
            }

            RealNameAuthorizationEvent.RealNameAuthorizationEventType.UPDATE -> {
                userViewModel.updateRealNameAuthorization(true)
                userViewModel.checkRealNameAuthorizationForCompose()
            }

            RealNameAuthorizationEvent.RealNameAuthorizationEventType.QUERY -> {
                //不做处理
            }

            RealNameAuthorizationEvent.RealNameAuthorizationEventType.DELETE -> {
                userViewModel.updateRealNameAuthorization(false)
                userViewModel.checkRealNameAuthorizationForCompose()
            }
        }
    }

}