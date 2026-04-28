package com.sisyphe.user

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.lego.LegoCountDown
import com.lego.component.LegoActionBar
import com.lego.rememberLegoCountDownState
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.poseidon.Poseidon
import com.sisyphe.authorization.Authorization
import com.sisyphe.authorization.PhoneAreaCode
import com.sisyphe.login.event.LoginAgainEvent
import com.sisyphe.login.event.ModifyPhoneSuccessToCloseCheckOriginPhoneEvent
import com.sisyphe.login.event.UpdateUserInfoEvent
import com.sisyphe.login.util.LoginInvalidInterceptor
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.user.viewModel.LocalAuthorizationViewModel
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

@Route(path = Router.ActivityScope.modifyPhoneForCompose, name = "修改手机号页面")
class ModifyPhoneActivity : ComponentActivity() {

    private val authorizationViewModel: LocalAuthorizationViewModel by viewModels()

    /**
     * 原手机号校验码
     */
    @Autowired(name = CommonConstant.BundleKey.CODE)
    @JvmField
    var signCode: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        EventBus.getDefault().register(this)
        ARouter.getInstance().inject(this)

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

                        BottomSheetDialog(authorizationViewModel = authorizationViewModel)
                    }
                }
            }
        }

        authorizationViewModel.updatePhoneAreaCodeForModifyPhone()
        signCode?.let {
            authorizationViewModel.insertOriginPhoneSignCode(it)
        } ?: {
            toast("验证码不正确")
            onBackPressed()
        }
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
    private fun MainBody(modifier: Modifier = Modifier, authorizationViewModel: LocalAuthorizationViewModel) {
        val sendMessageForNewPhoneRequest by authorizationViewModel.sendMessageForNewPhoneRequest
        val modifyPhoneRequest by authorizationViewModel.modifyPhoneRequest
        val sendMessageForNewPhoneOfLiveData by authorizationViewModel.sendMessageForNewPhoneOfLiveData.observeAsState()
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
                enabled = true,
                leadingIcon = {
                    Column {
                        Row {
                            Text(
                                text = sendMessageForNewPhoneRequest.phoneAreaCodeForShow,
                                color = Color(0xFF046626),
                                fontSize = 14.sp,
                                maxLines = 1,
                                modifier = Modifier
                                    .padding(end = 12.dp)
                                    .clickable {
                                        authorizationViewModel.setModifyPhoneSheetVisible(true)
                                    }
                            )
                            Divider(
                                modifier = Modifier
                                    .width(1.dp)
                                    .wrapContentHeight(),
                                color = Color(0xFFF0F0F0)
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 54.dp)
                    .padding(horizontal = 24.dp),
                textStyle = TextStyle(fontSize = 14.sp),
                value = sendMessageForNewPhoneRequest.phone,
                onValueChange = {
                    if (it.length in 0..11) {
                        authorizationViewModel.updatePhone(it.trim())
                    }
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
                    when (sendMessageForNewPhoneOfLiveData) {
                        is RemoteWrapResponse.Error -> {
                            toast(sendMessageForNewPhoneOfLiveData?.errorResponse?.errorMessage)

                            val code = sendMessageForNewPhoneOfLiveData?.errorResponse?.errorType
                            if (code == 401 || code == 403) {
                                LoginInvalidInterceptor.invalidLoginInterceptorDeal(String.format("%d", code))
                            }

                            Text(
                                text = "发送验证码",
                                color = if (sendMessageForNewPhoneRequest.phone.isNotEmpty()) {
                                    Color(0xFFD6A65E)
                                } else {
                                    Color(0x99D6A65E)
                                },
                                fontSize = 14.sp,
                                maxLines = 1,
                                modifier = Modifier.clickable(enabled = sendMessageForNewPhoneRequest.phone.isNotEmpty()) {
                                    authorizationViewModel.sendMessageForNewPhoneForCompose(sendMessageForNewPhoneRequest)
                                }
                            )
                        }

                        is RemoteWrapResponse.Success -> {
                            LegoCountDown(
                                state = countDownState,
                                placeholder = {
                                    Text(
                                        text = "重发验证码",
                                        color = if (sendMessageForNewPhoneRequest.phone.isNotEmpty()) {
                                            Color(0xFFD6A65E)
                                        } else {
                                            Color(0x99D6A65E)
                                        },
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        modifier = Modifier.clickable(enabled = sendMessageForNewPhoneRequest.phone.isNotEmpty()) {
                                            countDownState.resend()
                                            authorizationViewModel.sendMessageForNewPhoneForCompose(sendMessageForNewPhoneRequest)
                                        }
                                    )
                                }
                            ) {
                                Text(
                                    text = "${it}秒后重新发送",
                                    color = if (sendMessageForNewPhoneRequest.phone.isNotEmpty()) {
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
                                color = if (sendMessageForNewPhoneRequest.phone.isNotEmpty()) {
                                    Color(0xFFD6A65E)
                                } else {
                                    Color(0x99D6A65E)
                                },
                                fontSize = 14.sp,
                                maxLines = 1,
                                modifier = Modifier.clickable(enabled = sendMessageForNewPhoneRequest.phone.isNotEmpty()) {
                                    authorizationViewModel.sendMessageForNewPhoneForCompose(sendMessageForNewPhoneRequest)
                                }
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                value = modifyPhoneRequest.verificationCode,
                onValueChange = {
                    if (it.trim().length in 0..6) {
                        authorizationViewModel.updateVerifyCodeForModifyPhone(it.trim())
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
                        authorizationViewModel.modifyPhone(modifyPhoneRequest).observe(this@ModifyPhoneActivity) { response ->
                            when (response) {
                                is RemoteWrapResponse.Error -> {
                                    toast(response.errorResponse?.errorMessage)

                                    val code = response.errorResponse?.errorType
                                    if (code == 401 || code == 403) {
                                        LoginInvalidInterceptor.invalidLoginInterceptorDeal(String.format("%d", code))
                                    }
                                }

                                is RemoteWrapResponse.Success -> {
                                    toast("修改成功")

//                                    EventBus.getDefault().post(UpdateUserInfoEvent(modifyPhoneRequest.phoneAreaCode, modifyPhoneRequest.phone))
                                    EventBus.getDefault().post(UpdateUserInfoEvent(sendMessageForNewPhoneRequest.phoneAreaCodeForShow, modifyPhoneRequest.phone))
                                    updateLocalPhoneInfo(areaCode2Enum(modifyPhoneRequest.phoneAreaCode), modifyPhoneRequest.phone)

                                    EventBus.getDefault().post(ModifyPhoneSuccessToCloseCheckOriginPhoneEvent())

                                    onBackPressed()
                                }
                            }
                        }
                    },
                    enabled = 6 == modifyPhoneRequest.verificationCode.length,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF046626),
                        disabledContainerColor = Color(0x99046626)
                    ),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(text = "确认修改", fontSize = 16.sp, color = Color.White)
                }
            }
        }
    }

    private fun areaCode2Enum(areaCode: String): PhoneAreaCode {
        return when (areaCode) {
            "0086" -> {
                PhoneAreaCode.MAINLAND
            }

            "0852" -> {
                PhoneAreaCode.HK
            }

            "0853" -> {
                PhoneAreaCode.MACAO
            }

            "0886" -> {
                PhoneAreaCode.TAIWAN
            }

            else -> {
                PhoneAreaCode.MAINLAND
            }
        }
    }

    private fun updateLocalPhoneInfo(areaCode: PhoneAreaCode, phoneNum: String) {
        //更新登录用户信息中的手机区号和手机号码
        val userInfo = Authorization.userInfo
        userInfo.phoneAreaCode = areaCode
        userInfo.phone = phoneNum
        Authorization.userInfo = userInfo
        //更新登录手机号码和区号
        Poseidon.putString(CommonConstant.SpKey.LOGIN_AREA_CODE, areaCode.alias)
        Poseidon.putString(CommonConstant.SpKey.LOGIN_PHONE, phoneNum)
    }

    /**
     * 区号选择器
     */
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun BottomSheetDialog(authorizationViewModel: LocalAuthorizationViewModel) {
        val modifyPhoneSheetVisible by authorizationViewModel.modifyPhoneSheetVisible
        val sheetState = rememberModalBottomSheetState()

        if (modifyPhoneSheetVisible) {
            ModalBottomSheet(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                containerColor = Color.White,
                onDismissRequest = { authorizationViewModel.setModifyPhoneSheetVisible(false) },
                sheetState = sheetState,
                dragHandle = {
                    Text(
                        text = "请选择地区",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        textAlign = TextAlign.Center,
                        fontSize = 16.sp,
                        color = Color(0xFF333333)
                    )
                }
            ) {
                AreaItem(titleArea = "中国大陆", titleAreaCode = "+86", sheetState = sheetState) {
                    authorizationViewModel.updatePhoneAreaCodeForModifyPhone(PhoneAreaCode.MAINLAND)
                }
                AreaItem(titleArea = "中国香港", titleAreaCode = "+852", sheetState = sheetState) {
                    authorizationViewModel.updatePhoneAreaCodeForModifyPhone(PhoneAreaCode.HK)
                }
                AreaItem(titleArea = "中国澳门", titleAreaCode = "+853", sheetState = sheetState) {
                    authorizationViewModel.updatePhoneAreaCodeForModifyPhone(PhoneAreaCode.MACAO)
                }
                AreaItem(titleArea = "中国台湾", titleAreaCode = "+886", sheetState = sheetState) {
                    authorizationViewModel.updatePhoneAreaCodeForModifyPhone(PhoneAreaCode.TAIWAN)
                }
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(32.dp)
                )
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun ColumnScope.AreaItem(titleArea: String, titleAreaCode: String, sheetState: SheetState, click: (String) -> Unit = {}) {
        val coroutineScope = rememberCoroutineScope()
        val sendMessageForNewPhoneRequest by authorizationViewModel.sendMessageForNewPhoneRequest

        Text(
            text = "$titleArea\u0020$titleAreaCode\u0020",
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp)
                .align(Alignment.CenterHorizontally)
                .clickable {
                    coroutineScope
                        .launch { sheetState.hide() }
                        .invokeOnCompletion {
                            if (!sheetState.isVisible) {
                                authorizationViewModel.setModifyPhoneSheetVisible(false)
                            }
                        }
                    click(titleAreaCode)
                },
            textAlign = TextAlign.Center,
            color = if (titleAreaCode == sendMessageForNewPhoneRequest.phoneAreaCodeForShow) {
                Color(0xFF333333)
            } else {
                Color(0xFF999999)
            }
        )
    }
}