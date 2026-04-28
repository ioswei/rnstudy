package com.sisyphe.user

import android.os.Bundle
import android.text.TextUtils
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.lego.LegoCountDown
import com.lego.component.LegoActionBar
import com.lego.rememberLegoCountDownState
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.authorization.retrofit.request.AuthorizationBaseRequest
import com.sisyphe.login.event.LoginAgainEvent
import com.sisyphe.login.event.ModifyPhoneSuccessToCloseCheckOriginPhoneEvent
import com.sisyphe.login.util.LoginInvalidInterceptor
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.user.viewModel.LocalAuthorizationViewModel
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

@Route(path = Router.ActivityScope.checkOriginPhoneForCompose, name = "校验原手机号页面")
class CheckOriginPhoneActivity : ComponentActivity() {

    private val authorizationViewModel: LocalAuthorizationViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        EventBus.getDefault().register(this)
        systemBarAppearance {
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
            statusBarColor(android.graphics.Color.WHITE)
            navigationBarColor(android.graphics.Color.WHITE)
        }
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(background = Color.White)) {
                Surface(contentColor = Color.White) {
                    Scaffold(
                        topBar = {
                            LegoActionBar(
                                navigationIconRes = R.drawable.lib_framework_ic_back_dark,
                                navigationClick = { onBackPressed() }
                            )
                        }
                    ) {
                        MainBody(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(it),
                            authorizationViewModel = authorizationViewModel
                        )
                    }
                }
            }
        }

        authorizationViewModel.updatePhoneAreaCode()
        authorizationViewModel.updatePhone()
    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any) {
        when (event) {
            is LoginAgainEvent -> {
                onBackPressed()
            }

            is ModifyPhoneSuccessToCloseCheckOriginPhoneEvent -> {
                onBackPressed()
            }
        }
    }

    @Composable
    private fun MainBody(modifier: Modifier = Modifier, authorizationViewModel: LocalAuthorizationViewModel) {
        val sendMessageRequest = authorizationViewModel.sendMessageRequest.value
        val sendMessageForOriginPhone by authorizationViewModel.sendMessageForOriginPhoneOfLiveData.observeAsState()
        val checkMessageForOriginRequest by authorizationViewModel.checkMessageForOriginRequest
        val countDownState = rememberLegoCountDownState()

        Column(modifier = modifier.fillMaxWidth()) {
            Text(
                text = "修改手机号",
                color = Color(0xD9000000),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 24.dp, top = 30.dp)
            )

            TextField(
                enabled = false,
                leadingIcon = {
                    Row {
                        Text(
                            text = sendMessageRequest.phoneAreaCodeForShow,
                            color = Color(0xFF046626),
                            fontSize = 14.sp,
                            maxLines = 1,
                            modifier = Modifier
                                .padding(end = 12.dp)
                        )
                        Divider(
                            modifier = Modifier
                                .width(1.dp)
                                .wrapContentHeight(),
                            color = Color(0xFFF0F0F0)
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 54.dp)
                    .padding(horizontal = 24.dp),
                textStyle = TextStyle(fontSize = 14.sp),
                value = dealPhone2AddStar(StringBuilder(sendMessageRequest.phone)),
                onValueChange = {
                },
                placeholder = {
                    Text(
                        text = "请输入手机号码",
                        color = Color(0xFFCACACA),
                        fontSize = 14.sp
                    )
                },
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = Color.Transparent,
                    focusedContainerColor = Color.Transparent,
                    unfocusedIndicatorColor = Color(0xFFF0F0F0),
                    focusedIndicatorColor = Color(0xFF046626),
                    cursorColor = Color(0xFF046626),
                    disabledContainerColor = Color.Transparent,
                    disabledIndicatorColor = Color(0xFFF0F0F0),
                    disabledTextColor = Color(0xFFCACACA)
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
                singleLine = true
            )

            TextField(
                trailingIcon = {
                    when (sendMessageForOriginPhone) {
                        is RemoteWrapResponse.Error -> {
                            toast(sendMessageForOriginPhone?.errorResponse?.errorMessage)

                            val code = sendMessageForOriginPhone?.errorResponse?.errorType
                            if (code == 401 || code == 403) {
                                LoginInvalidInterceptor.invalidLoginInterceptorDeal(String.format("%d", code))
                            }

                            Text(
                                text = "发送验证码",
                                color = if (sendMessageRequest.phone.isNotEmpty()) {
                                    Color(0xFFD6A65E)
                                } else {
                                    Color(0x99D6A65E)
                                },
                                fontSize = 14.sp,
                                maxLines = 1,
                                modifier = Modifier.clickable(enabled = sendMessageRequest.phone.isNotEmpty()) {
                                    authorizationViewModel.sendMessageForOriginPhoneForCompose(AuthorizationBaseRequest())
                                }
                            )
                        }

                        is RemoteWrapResponse.Success -> {
                            LegoCountDown(
                                state = countDownState,
                                placeholder = {
                                    Text(
                                        text = "重发验证码",
                                        color = if (sendMessageRequest.phone.isNotEmpty()) {
                                            Color(0xFFD6A65E)
                                        } else {
                                            Color(0x99D6A65E)
                                        },
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        modifier = Modifier.clickable(enabled = sendMessageRequest.phone.isNotEmpty()) {
                                            countDownState.resend()
                                            authorizationViewModel.sendMessageForOriginPhoneForCompose(AuthorizationBaseRequest())
                                        }
                                    )
                                }
                            ) {
                                Text(
                                    text = "${it}秒后重新发送",
                                    color = if (sendMessageRequest.phone.isNotEmpty()) {
                                        Color(0xFFD6A65E)
                                    } else {
                                        Color(0x99D6A65E)
                                    },
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                )
                            }
                        }

                        else -> {
                            Text(
                                text = "发送验证码",
                                color = if (sendMessageRequest.phone.isNotEmpty()) {
                                    Color(0xFFD6A65E)
                                } else {
                                    Color(0x99D6A65E)
                                },
                                fontSize = 14.sp,
                                maxLines = 1,
                                modifier = Modifier.clickable(enabled = sendMessageRequest.phone.isNotEmpty()) {
                                    authorizationViewModel.sendMessageForOriginPhoneForCompose(AuthorizationBaseRequest())
                                }
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                value = checkMessageForOriginRequest.verificationCode,
                onValueChange = {
                    if (it.length in 0..6) {
                        authorizationViewModel.updateVerifyCodeForCheckOriginPhone(it.trim())
                    }
                },
                placeholder = {
                    Text(
                        text = "请输入验证码",
                        color = Color(0xFFCACACA),
                        fontSize = 14.sp
                    )
                },
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = Color.Transparent,
                    focusedContainerColor = Color.Transparent,
                    unfocusedIndicatorColor = Color(0xFFF0F0F0),
                    focusedIndicatorColor = Color(0xFF046626),
                    cursorColor = Color(0xFF046626)
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                singleLine = true
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(top = 24.dp)
            ) {
                Button(
                    onClick = {
                        authorizationViewModel.checkMessageForOrigin(checkMessageForOriginRequest).observe(this@CheckOriginPhoneActivity) { response ->
                            when (response) {
                                is RemoteWrapResponse.Error -> {
                                    toast(response.errorResponse?.errorMessage)

                                    val code = response.errorResponse?.errorType
                                    if (code == 401 || code == 403) {
                                        LoginInvalidInterceptor.invalidLoginInterceptorDeal(String.format("%d", code))
                                    }
                                }

                                is RemoteWrapResponse.Success -> {
                                    ARouter.getInstance().build(Router.ActivityScope.modifyPhoneForCompose)
                                        .withString(CommonConstant.BundleKey.CODE, response.response?.data)
                                        .navigation()
                                }
                            }
                        }
                    },
                    enabled = 6 == checkMessageForOriginRequest.verificationCode.length,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (6 == checkMessageForOriginRequest.verificationCode.length) {
                            Color(0xFF046626)
                        } else {
                            Color(0x99046626)
                        }
                    ),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(text = "下一步", fontSize = 16.sp, color = Color.White)
                }
            }
        }
    }

    /**
     * 处理手机号隐私（星号代替中间4位数）
     */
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
}