package com.sisyphe.user

import android.os.Bundle
import android.widget.Toast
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.lego.LegoCountDown
import com.lego.component.LegoActionBar
import com.lego.rememberLegoCountDownState
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.authorization.SmsCode
import com.sisyphe.authorization.api.IGeettestApi
import com.sisyphe.authorization.impl.GeettestApiImpl
import com.sisyphe.authorization.retrofit.request.GeettestParams
import com.sisyphe.login.event.LoginAgainEvent
import com.sisyphe.login.util.GeetestUtils
import com.sisyphe.login.util.LoginInvalidInterceptor
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.user.viewModel.LocalAuthorizationViewModel
import com.troy.Trojan
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import org.json.JSONObject

@Route(path = Router.ActivityScope.MODIFY_PASSWORD_FOR_COMPOSE, name = "修改密码")
class ModifyPasswordActivity : ComponentActivity(), GeetestUtils.GeettestAPIListener, GeetestUtils.SimpleRequest2PassGeettestListener, IGeettestApi by GeettestApiImpl() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private val authorizationViewModel: LocalAuthorizationViewModel by viewModels()

    private val geetestUtils by lazy { GeetestUtils() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        EventBus.getDefault().register(this)
        geetestUtilsInit()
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
    fun onEvent(event: LoginAgainEvent) {
        onBackPressed()
    }

    @Composable
    private fun MainBody(modifier: Modifier = Modifier, authorizationViewModel: LocalAuthorizationViewModel = viewModel()) {
        val sendMessageRequest = authorizationViewModel.sendMessageRequest.value
        val modifyPasswordRequest by authorizationViewModel.modifyPasswordRequest
        var passwordAgain by remember { mutableStateOf("") }
        var passwordVisible by remember { mutableStateOf(false) }
        var passwordAgainVisible by remember { mutableStateOf(false) }
        val sendMessageResponse by authorizationViewModel.sendMessageOfLiveData.observeAsState()
        val countDownState = rememberLegoCountDownState()

        Column(modifier = modifier.fillMaxWidth()) {
            Text(
                text = "修改密码",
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
                trailingIcon = {
                    Text(
                        text = "修改手机号",
                        color = Color(0xFFD6A65E),
                        fontSize = 14.sp,
                        maxLines = 1,
                        modifier = Modifier.clickable(enabled = sendMessageRequest.phone.isNotEmpty()) {
//                            startActivity(Intent(this@ModifyPasswordActivity, UpdatePhoneActivity::class.java))
                            ARouter.getInstance().build(Router.ActivityScope.checkOriginPhoneForCompose).navigation()
                        }
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 54.dp)
                    .padding(horizontal = 24.dp),
                textStyle = TextStyle(fontSize = 14.sp),
                value = sendMessageRequest.phone,
                onValueChange = {},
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
                    Icon(
                        imageVector = if (passwordVisible) {
                            ImageVector.vectorResource(id = R.drawable.lib_login_model_editor_password_show)
                        } else {
                            ImageVector.vectorResource(id = R.drawable.lib_login_model_editor_password_hide)
                        },
                        contentDescription = null,
                        modifier = Modifier
                            .size(16.dp)
                            .clickable {
                                passwordVisible = !passwordVisible
                            }
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                value = modifyPasswordRequest.password,
                onValueChange = {
                    if (it.length in 0..24) {
                        authorizationViewModel.updatePassword(it.trim())
                    }
                },
                placeholder = {
                    Text(
                        text = "请输入密码（6-24位）",
                        color = Color(0xFFCACACA),
                        fontSize = 14.sp
                    )
                },
                visualTransformation = if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = Color.Transparent,
                    focusedContainerColor = Color.Transparent,
                    unfocusedIndicatorColor = Color(0xFFF0F0F0),
                    focusedIndicatorColor = Color(0xFF046626),
                    cursorColor = Color(0xFF046626)
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next
                ),
                singleLine = true
            )

            TextField(
                trailingIcon = {
                    Icon(
                        imageVector = if (passwordAgainVisible) {
                            ImageVector.vectorResource(id = R.drawable.lib_login_model_editor_password_show)
                        } else {
                            ImageVector.vectorResource(id = R.drawable.lib_login_model_editor_password_hide)
                        },
                        contentDescription = null,
                        modifier = Modifier
                            .size(16.dp)
                            .clickable {
                                passwordAgainVisible = !passwordAgainVisible
                            }
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                value = passwordAgain,
                onValueChange = {
                    if (it.length in 0..24) {
                        passwordAgain = it.trim()
                    }
                },
                placeholder = {
                    Text(
                        text = "请再次输入密码（6-24位）",
                        color = Color(0xFFCACACA),
                        fontSize = 14.sp
                    )
                },
                visualTransformation = if (passwordAgainVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = Color.Transparent,
                    focusedContainerColor = Color.Transparent,
                    unfocusedIndicatorColor = Color(0xFFF0F0F0),
                    focusedIndicatorColor = Color(0xFF046626),
                    cursorColor = Color(0xFF046626)
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                singleLine = true
            )

            TextField(
                trailingIcon = {
                    when (sendMessageResponse) {
                        is RemoteWrapResponse.Error -> {
                            toast(sendMessageResponse?.errorResponse?.errorMessage)

                            val code = sendMessageResponse?.errorResponse?.errorType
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
//                                modifier = Modifier.clickable(enabled = sendMessageRequest.phone.isNotEmpty()) {
                                modifier = Modifier.clickable {
//                                    authorizationViewModel.sendMessageForCompose(authorizationViewModel.sendMessageRequest.value)
                                    showGeetest(SmsCode.MODIFY_PASSWORD)
                                }
                            )
                        }

                        is RemoteWrapResponse.Success -> {
                            toast("发送验证码成功")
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
//                                            authorizationViewModel.sendMessageForCompose(authorizationViewModel.sendMessageRequest.value)
                                            showGeetest(SmsCode.MODIFY_PASSWORD)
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
//                                    authorizationViewModel.sendMessageForCompose(authorizationViewModel.sendMessageRequest.value)
                                    showGeetest(SmsCode.MODIFY_PASSWORD)
                                }
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                value = modifyPasswordRequest.verificationCode,
                onValueChange = {
                    if (it.length in 0..6) {
                        authorizationViewModel.updateVerifyCodeForModifyPassword(it.trim())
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
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions {
                    if (modifyPasswordRequest.password == passwordAgain) {
                        authorizationViewModel.modifyPassword(authorizationViewModel.modifyPasswordRequest.value).observe(this@ModifyPasswordActivity) { response ->
                            when (response) {
                                is RemoteWrapResponse.Error -> {
                                    toast(response.errorResponse?.errorMessage)

                                    val code = response.errorResponse?.errorType
                                    if (code == 401 || code == 403) {
                                        LoginInvalidInterceptor.invalidLoginInterceptorDeal(String.format("%d", code))
                                    }
                                }

                                is RemoteWrapResponse.Success -> {
                                    toast("修改密码成功")
                                    EventBus.getDefault().post(LoginAgainEvent())
                                }
                            }
                        }
                    } else {
                        toast("两次密码不一致")
                    }
                },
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
                        if (modifyPasswordRequest.password == passwordAgain) {
                            authorizationViewModel.modifyPassword(authorizationViewModel.modifyPasswordRequest.value).observe(this@ModifyPasswordActivity) { response ->
                                when (response) {
                                    is RemoteWrapResponse.Error -> {
                                        toast(response.errorResponse?.errorMessage)

                                        val code = response.errorResponse?.errorType
                                        if (code == 401 || code == 403) {
                                            LoginInvalidInterceptor.invalidLoginInterceptorDeal(String.format("%d", code))
                                        }
                                    }

                                    is RemoteWrapResponse.Success -> {
                                        toast("修改密码成功")
                                        EventBus.getDefault().post(LoginAgainEvent())
                                    }
                                }
                            }
                        } else {
                            toast("两次密码不一致")
                        }
                    },
                    enabled = modifyPasswordRequest.password.length in 6..24 && passwordAgain.length in 6..24 && 6 == modifyPasswordRequest.verificationCode.length,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (modifyPasswordRequest.password.length in 6..24 && passwordAgain.length in 6..24 && 6 == modifyPasswordRequest.verificationCode.length) {
                            Color(0xFF046626)
                        } else {
                            Color(0x99046626)
                        }
                    ),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(text = "确认修改", fontSize = 16.sp, color = Color.White)
                }
            }
        }
    }

    @Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
    @Composable
    fun Preview() {
        MainBody(modifier = Modifier.fillMaxSize())
    }

    private fun sendCodeMessage(challenge: String, seccode: String, validate: String) {
        authorizationViewModel.sendMessageForCompose(authorizationViewModel.sendMessageRequest.value.apply {
            validateTwiceRequest = GeettestParams(
                scene = geetestUtils.geettestType?.code ?: "",
                clientType = "APP",
                challenge = challenge,
                seccode = seccode,
                validate = validate
            )
        })
    }

    //请求极验参数
    private fun doRequestGeettestParams() {
        geettestParams(
            CommonConstant.GeettestValue.DEVICE_TYPE, CommonConstant.GeettestValue.REQUEST_TYPE, geetestUtils.geettestType?.code ?: "",
            success = {
                val jsonStr: String = Json.encodeToString(it)
                trojan.debug("Geettest api1 params:$jsonStr")
                JSONObject(jsonStr).apply {
                    geetestUtils.gt3ConfigBean?.api1Json = this
                    geetestUtils.gt3GeetestUtils?.getGeetest()
                }

            },
            failure = { code, msg ->
                Toast.makeText(this.applicationContext, msg, Toast.LENGTH_SHORT).show()
                geetestUtils.gt3GeetestUtils?.showFailedDialog()
            })
    }


    /**
     * 初始化极体验（在每次请求时初始化，防止业务类型混乱）
     */
    private fun geetestUtilsInit() {
        geetestUtils.geetestInit(this, this)
    }

    /**
     * 显示处理极验
     */
    private fun showGeetest(gettestType: SmsCode) {
        //场景类型
        geetestUtils.setDealType(gettestType)
        //显示极验证
        GeetestUtils.requestGeetestShow(geetestUtils, this)
    }

    override fun getAPI1Params() {
        doRequestGeettestParams()
    }

    override fun getAPI2Params(challenge: String, seccode: String, validate: String) {
        sendCodeMessage(
            challenge = challenge,
            seccode = seccode,
            validate = validate
        )
    }

    override fun requestLogic2PassGeettest() {
        sendCodeMessage(
            challenge = "",
            seccode = "",
            validate = ""
        )
    }
}