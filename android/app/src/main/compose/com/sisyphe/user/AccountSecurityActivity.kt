package com.sisyphe.user

import android.os.Bundle
import android.text.TextUtils
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.component.LegoActionBar
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.poseidon.Poseidon
import com.sisyphe.framework.Cache
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.event.RealNameAuthorizationEvent
import com.sisyphe.framework.view.showNormalDialog
import com.sisyphe.login.event.LoginAgainEvent
import com.sisyphe.login.event.UpdateUserInfoEvent
import com.sisyphe.login.widget.LoginBindPhoneNotifyDialog
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.ui.ThirdPartEvent
import com.sisyphe.user.event.CloseHelperRouteActivityEvent
import com.sisyphe.user.viewModel.LocalUserViewModel
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

@Route(path = Router.ActivityScope.accountSecurityForCompose, name = "账号安全")
@AndroidEntryPoint
class AccountSecurityActivity : AppCompatActivity() {

    private val userViewModel: LocalUserViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        EventBus.getDefault().register(this)

        systemBarAppearance {
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
            statusBarColor(android.graphics.Color.WHITE)
            navigationBarColor(android.graphics.Color.parseColor("#FFF5F5F5"))
        }

        setContent {
            MaterialTheme {
                Surface(color = Color(0xFFF5F5F5)) {
                    Scaffold(
                        containerColor = Color(0xFFF5F5F5),
                        topBar = {
                            LegoActionBar(
                                title = "账号安全",
                                navigationIconRes = R.drawable.lib_framework_ic_back_dark,
                                navigationClick = {
                                    onBackPressed()
                                },
                                backgroundColor = Color.White
                            )
                        }
                    ) {
                        MainBody(modifier = Modifier.padding(it))
                    }
                }
            }
        }

        userViewModel.updateAccountSecurityInfo()
    }

    override fun onResume() {
        super.onResume()
        userViewModel.updateLoginStatus()
        userViewModel.refreshAccountSecurityInto()
    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    @Composable
    private fun MainBody(modifier: Modifier = Modifier, userViewModel: LocalUserViewModel = viewModel()) {
        val accountSecurityInfo by userViewModel.accountSecurityLiveData.observeAsState()

        Column(modifier = modifier.fillMaxWidth()) {
            TitleView("实名认证")
            ItemView(title = "账号实名认证", value = if (true == accountSecurityInfo?.realNameAuth) "已认证" else "未实名",
                valueFontColor = if (true == accountSecurityInfo?.realNameAuth) Color(0xFF333333) else Color(0xFFC1C1C1),
                modifier = Modifier
                    .clickable {
                        ARouter.getInstance().build(Router.ActivityScope.realNameAuthorizationForCompose)
                            .withBoolean(CommonConstant.BundleKey.REAL_NAME_AUTHORIZATION, Cache.userInfo?.realNameAuth ?: false)
                            .navigation()
                    }
            )
            TitleView("账号")
            if (true == accountSecurityInfo?.hasPassword) {
                ItemView(
                    title = "修改密码",
                    value = "已设置",
                    valueFontColor = Color(0xFF333333),
                    modifier = Modifier
                        .clickable {
                            ARouter.getInstance().build(Router.ActivityScope.MODIFY_PASSWORD_FOR_COMPOSE).navigation()
                        },
                    divider = true
                )
            }
            ItemView(
                title = "修改手机号",
                value = String.format(
                    "%s\u0020%s",
                    accountSecurityInfo?.phoneAreaCode?.alias,
                    dealPhone2AddStar(StringBuilder(accountSecurityInfo?.phone ?: ""))
                ),
                modifier = Modifier
                    .clickable {
                        ARouter.getInstance().build(Router.ActivityScope.checkOriginPhoneForCompose).navigation()
                    },
                divider = true,
            )
            ItemView(title = "绑定微信", value = if (true == accountSecurityInfo?.hasThirdPart) "已绑定" else "去绑定",
                valueFontColor = if (true == accountSecurityInfo?.hasThirdPart) Color(0xFF333333) else Color(0xFFC1C1C1),
                modifier = Modifier
                    .clickable {
                        if (true == accountSecurityInfo?.hasThirdPart) {
                            showNormalDialog(contentStr = "是否确认解绑微信？", cancelStr = "取消", confirmStr = "解绑", mFragmentManager = supportFragmentManager) {
                                if (it) {
                                    userViewModel.unbindWechat { msg ->
                                        toast(msg)
                                    }
                                }
                            }
                        } else {
                            userViewModel.bindWechat {
                                toast(it)
                            }
                        }
                    })

            val loginStatus by userViewModel.loginStatus.observeAsState()
            if (true == loginStatus) {
                TitleView("安全")

                ItemView(
                    title = "注销账号",
                    modifier = Modifier
                        .clickable {
                            val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION, "")
                            if (token.isNotEmpty()) {
                                userViewModel.requestLogoutStatus().observe(this@AccountSecurityActivity) {
                                    val response = it.response
                                    //申请状态(1-等待处理中;2-通过;3-不通过;4-撤回;),可用值:WAIT_PROCESS,PASS,NOT_PASS,CANCEL
                                    when (response?.data?.applyStatus) {
                                        "WAIT_PROCESS" -> {
                                            ARouter.getInstance()
                                                .build(Router.ActivityScope.logoutAccount2Successfully)
                                                .navigation()
                                        }

                                        "PASS" -> {
                                            ARouter.getInstance()
                                                .build(Router.ActivityScope.logoutAccount2Successfully)
                                                .withBoolean(CommonConstant.BundleKey.IS_LOGOUTED, true)
                                                .navigation()
                                        }

                                        "NOT_PASS" -> {
                                            ARouter.getInstance()
                                                .build(Router.ActivityScope.logoutAccount2Assets)
                                                .withBoolean(CommonConstant.BundleKey.IS_REJECTED, true)
                                                .navigation()
                                        }

                                        "CANCEL" -> {
                                            ARouter.getInstance()
                                                .build(Router.ActivityScope.logoutAccount2Assets)
                                                .navigation()
                                        }

                                        else -> {
                                            ARouter.getInstance()
                                                .build(Router.ActivityScope.logoutAccount2Assets)
                                                .navigation()
                                        }
                                    }
                                }
                            } else {
                                LoginJumpUtils.oneKeyLogin(this@AccountSecurityActivity)
                            }
                        })
            }
        }
    }

    @Composable
    private fun TitleView(title: String) {
        Box(
            modifier = Modifier
                .height(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                color = Color(0xFF666666),
                fontSize = 14.sp,
                modifier = Modifier
                    .padding(start = 16.dp),
                textAlign = TextAlign.Center
            )
        }
    }

    private fun dealPhone2AddStar(phoneNum: StringBuilder): String {
        if (TextUtils.isEmpty(phoneNum)) {
            return ""
        }
        val len = phoneNum.length
        if (len > 4) {
            val bigDecimal = BigDecimal(len)
            val divisor = BigDecimal(4)
            // 使用四舍五入模式，保留两位小数，注意模式HALF_UP
            val mc = MathContext(0, RoundingMode.HALF_UP)
            val startIndex = bigDecimal.divide(divisor, mc).toDouble().toInt() + 1
            val endIndex = startIndex + 4
            phoneNum.replace(startIndex, endIndex, "****")
        }
        return phoneNum.toString()
    }

    @Composable
    private fun ItemView(
        modifier: Modifier = Modifier,
        title: String,
        value: String = "",
        valueFontColor: Color = Color(0xFF333333),
        divider: Boolean = false
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(color = Color.White)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    color = Color.Black,
                    modifier = Modifier
                        .padding(start = 16.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (value.isNotEmpty()) {
                        Text(
                            text = value,
                            fontSize = 14.sp,
                            color = valueFontColor,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }
                    Image(
                        painter = painterResource(id = R.drawable.lib_framework_ic_svg_arrow_right_999999),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(color = Color.Black)
                    )
                }
            }

            if (divider) {
                Divider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .padding(horizontal = 16.dp),
                    color = Color(0xFFF5F5F5)
                )
            }
        }
    }

    @Preview(showBackground = true)
    @Composable
    fun Preview() {
        MainBody(modifier = Modifier.background(color = Color(0xFFF5F5F5)))
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        when (event) {
            is ThirdPartEvent -> {
                when (event.code) {
                    CommonConstant.LoginErrorCode.BANDED_WX_ERROR -> {
                        LoginBindPhoneNotifyDialog.show(context = this, desc = "该微信号已绑定其他账号")
                    }

                    "200" -> {
                        userViewModel.updateWechatBindingStatue(true)
                        toast("绑定成功")
                    }

                    else -> {
                        toast(event.message)
                    }
                }
            }

            is LoginAgainEvent -> {
                onBackPressed()
            }

            is UpdateUserInfoEvent -> {
                event.areaCode?.let { userViewModel.updatePhoneAreaCode(it) }
                event.phoneNum?.let { userViewModel.updateUserPhoneNumber(it) }
            }

            is CloseHelperRouteActivityEvent -> {
                onBackPressed()
            }

            is RealNameAuthorizationEvent -> {
                when (event.eventType) {
                    RealNameAuthorizationEvent.RealNameAuthorizationEventType.CREATE -> {
                        userViewModel.updateRealNameAuthorizationStatus()
                    }

                    RealNameAuthorizationEvent.RealNameAuthorizationEventType.DELETE -> {
                        userViewModel.updateRealNameAuthorizationStatus()
                    }

                    else -> {

                    }
                }
            }
        }
    }

}