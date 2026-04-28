package com.sisyphe.login

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.pocket.doraemon.statusBarHeight
import com.poseidon.Poseidon
import com.sisyphe.authorization.Authorization
import com.sisyphe.authorization.SmsCode
import com.sisyphe.authorization.api.IGeettestApi
import com.sisyphe.authorization.impl.GeettestApiImpl
import com.sisyphe.authorization.retrofit.AuthorizationViewModel
import com.sisyphe.authorization.retrofit.request.CheckForgetPasswordMessageForOriginRequest
import com.sisyphe.authorization.retrofit.request.GeettestParams
import com.sisyphe.authorization.retrofit.request.MessageLoginRequest
import com.sisyphe.authorization.retrofit.request.SendMessageRequest
import com.sisyphe.framework.databinding.LibLoginActivitySmsCodeBinding
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.login.event.ForgetSetupSuccessEvent
import com.sisyphe.login.event.LoginBindPhoneEvent
import com.sisyphe.login.event.LoginInfoEvent
import com.sisyphe.login.event.LoginResultEvent
import com.sisyphe.login.event.SmsLoginSuccessEvent
import com.sisyphe.login.util.GeetestUtils
import com.sisyphe.login.util.LoginInvalidInterceptor
import com.sisyphe.login.util.PhoneNumUtils
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.login.widget.LoginBindPhoneNotifyDialog
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import com.sisyphe.ui.OneKeyLoginUtils.loginInfoCheck
import com.sisyphe.ui.ThirdPartUtils
import kotlinx.coroutines.Runnable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import org.json.JSONObject


@Route(path = LoginRouter.smsCode, name = "验证码验证")
class SmsCodeActivity : AppCompatActivity(), Runnable, GeetestUtils.GeettestAPIListener, GeetestUtils.SimpleRequest2PassGeettestListener, IGeettestApi by GeettestApiImpl() {

    private lateinit var binding: LibLoginActivitySmsCodeBinding

    @Autowired(name = CommonConstant.BundleKey.LOGIN_AREA_CODE)
    lateinit var areaCode: String

    @Autowired(name = CommonConstant.BundleKey.LOGIN_PHONE_NUMBER)
    lateinit var phoneNumber: String

    @Autowired(name = CommonConstant.BundleKey.SCENE)
    lateinit var scene: Scene

    @Autowired(name = CommonConstant.BundleKey.CODE)
    lateinit var thirdPartId: String

    /**
     * 短息验证码
     */
    private var smsCode = ""

    private val handler by lazy { Handler(Looper.getMainLooper()) }

    private var duration = 60L

    private val viewModel: AuthorizationViewModel by viewModels()

    private val geetestUtils by lazy { GeetestUtils() }

    /**
     * 用于极验API2的参数封装
     */
    private var validateTwice2SmsLoginRequest: GeettestParams? = null

    private var validateTwice2PasswordLoginRequest: GeettestParams? = null

    enum class Scene {
        LOGIN,
        FORGET_PASSWORD,
        BIND_PHONE
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibLoginActivitySmsCodeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ARouter.getInstance().inject(this)

        EventBus.getDefault().register(this)

        setStatusBarColor(android.R.color.transparent)
        statusBarLightModeFullScreen()

        binding.libFrameworkFragmentLoginClose.apply {
            layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                setMargins(16.roundPx(), statusBarHeight() + 20.roundPx(), 0, 0)
            }
            setOnClickListener {
                finish()
            }
        }

        binding.libFrameworkFragmentLoginTips.text = String.format("\u0020%s\u0020%s", areaCode.replace("+", "0"), phoneNumber.splitWithBlank(areaCode = areaCode))

        startCountDownTimer()

        binding.libLoginActivitySmsCodeCountDown.setRepeatClickListener {
            geettestUtilsInit()
            when (scene) {
                Scene.LOGIN, Scene.BIND_PHONE -> {
                    geetestUtils.setDealType(SmsCode.LOGIN)
                }

                Scene.FORGET_PASSWORD -> {
                    geetestUtils.setDealType(SmsCode.FORGET_PASSWORD)
                }
            }
            GeetestUtils.requestGeetestShow(geetestUtils, this)
        }

        binding.libLoginModelSmsVerificationSms.listener = { code, isFinish ->
            // 监听输入的验证码
            if (isFinish) {
                // 验证码输入结束，校验短信验证码
                smsCode = code
                checkInputCompletionListener()
            }
        }

    }


    override fun onResume() {
        super.onResume()
        binding.libLoginModelSmsVerificationSms.requestEditeFocus()
    }

    private fun checkInputCompletionListener() {
        when (scene) {
            Scene.LOGIN -> {
                doSmsCodeLogin()
            }

            Scene.FORGET_PASSWORD -> {
                requestVerificationSms()
            }

            Scene.BIND_PHONE -> {
                doBindPhone()
            }
        }
    }

    private fun geettestUtilsInit() {
        geetestUtils.geetestInit(this, this)
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(any: Any) {
        when (any) {
            is ForgetSetupSuccessEvent -> {
                finish()
            }
        }
    }

    /**
     * 启动倒计时
     */
    private fun startCountDownTimer() {
        handler.postDelayed(this, 0)
    }

    override fun run() {
        duration--
        if (0L < duration) {
            binding.libLoginActivitySmsCodeCountDown.apply {
                text = String.format("%d秒", duration)
                if (isEnabled) {
                    isEnabled = false
                }
            }
            binding.libLoginActivitySmsCodeCountDownSuffix.visibility = View.VISIBLE
            handler.postDelayed(this, 1000)
        } else {
            duration = 60L
            binding.libLoginActivitySmsCodeCountDown.apply {
                text = String.format("重新获取验证码")
                if (!isEnabled) {
                    isEnabled = true
                }
            }
            binding.libLoginActivitySmsCodeCountDownSuffix.visibility = View.GONE
            handler.removeCallbacks(this)
        }
    }


    /**
     * 清理全部验证码
     */
    private fun cleanAllInputData() {
        binding.libLoginModelSmsVerificationSms.clear()
    }

    /**
     * 手机号按照334隔开
     */
    private fun String.splitWithBlank(areaCode: String): String {
        return if (areaCode == "+86") {
            if (11 == this.length) {
                val charList = this.toList()
                val sb = StringBuffer()
                charList.forEachIndexed { index, char ->
                    if (3 == index || 7 == index) {
                        sb.append("\u0020")
                    }
                    sb.append(char)
                }
                sb.toString()
            } else {
                this
            }
        } else {
            this
        }
    }

    override fun onDestroy() {
        binding.libLoginModelSmsVerificationSms.clearFocus()
        handler.removeCallbacks(this)
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }


    /**
     * 验证码登录（通过短信验证码，注册并登录）
     */
    private fun doSmsCodeLogin() {
        PhoneNumUtils.trimPhoneNum(phoneNumber)?.let { phone ->
            PhoneNumUtils.areaCode2Enum(areaCode)?.let { area ->
                viewModel.messageLogin(MessageLoginRequest(phoneAreaCode = area.code, phone = phone, verificationCode = smsCode)).observe(this) { response ->
                    response.response?.let {
                        dealLoginResult()
                        EventBus.getDefault().post(SmsLoginSuccessEvent())
                    } ?: response.errorResponse?.let {
                        cleanAllInputData()
                        toast(it.errorMessage)
                        EventBus.getDefault().post(LoginResultEvent(-1, CommonConstant.LoginType.SMS, null))
                    }
                }
            }
        }
    }

    /**
     * 验证密码
     */
    private fun requestVerificationSms() {
        val checkForgetPasswordMessageForOriginRequest = CheckForgetPasswordMessageForOriginRequest()
        checkForgetPasswordMessageForOriginRequest.codeType = "RETRIEVE_PASSWORD"
        checkForgetPasswordMessageForOriginRequest.verificationCode = smsCode
        val sendAreaCode = areaCode.replace("+", "00")
        checkForgetPasswordMessageForOriginRequest.phoneAreaCode = sendAreaCode
        val sendPhoneNumber = phoneNumber.replace("\\s".toRegex(), "")
        checkForgetPasswordMessageForOriginRequest.phone = sendPhoneNumber
        viewModel.checkForgetPasswordMessageForOrigin(checkForgetPasswordMessageForOriginRequest).observe(this) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {
                    toast(response.errorResponse?.errorMessage)
                    val code = response.errorResponse?.errorType
                    if (code == 401 || code == 403) {
                        LoginInvalidInterceptor.invalidLoginInterceptorDeal(String.format("%d", code))
                    }
                    cleanAllInputData()
                }

                is RemoteWrapResponse.Success -> {
                    checkForgetPasswordSmsCode(response.response?.data)
                }
            }
        }
    }


    /**
     * 校验忘记密码的验证码
     */
    private fun checkForgetPasswordSmsCode(token: String?) {
        token?.let {
            ARouter.getInstance().build(LoginRouter.setupPassword)
                .withString(CommonConstant.BundleKey.LOGIN_AREA_CODE, areaCode)
                .withString(CommonConstant.BundleKey.LOGIN_PHONE_NUMBER, phoneNumber)
                .withString(CommonConstant.BundleKey.SMS_CODE, smsCode)
                .withString(CommonConstant.BundleKey.SMS_CODE_TOKEN, token)
                .navigation()
            finish()
        }
    }

    private fun doBindPhone() {
        PhoneNumUtils.trimPhoneNum(phoneNumber)?.let { phone ->
            PhoneNumUtils.areaCode2Enum(areaCode)?.let { area ->
                ThirdPartUtils.smsBind(phone, area, smsCode, thirdPartId,
                    success = {
                        EventBus.getDefault().postSticky(LoginBindPhoneEvent(phoneNumber, areaCode, CommonConstant.LoginType.THIRD_WX))
                        finish()
                    },
                    failure = { code, message ->
                        cleanAllInputData()
                        toast(message)
                        when (code) {
                            CommonConstant.LoginErrorCode.AUTHORIZATION_ERRO, CommonConstant.LoginErrorCode.AUTHORIZATION_LOGINED_ERRO -> {
                                //强制退出
                                LoginInvalidInterceptor.invalidLoginInterceptorDeal(code)
                            }

                            CommonConstant.LoginErrorCode.BANDED_PHONE_ERROR -> {
                                // 该手机号已绑定其他微信账号
                                LoginBindPhoneNotifyDialog.show(context = this) {
                                    EventBus.getDefault().post(LoginResultEvent(-1, CommonConstant.LoginType.THIRD_WX, null))
                                    finish()
                                }
                            }

                            else -> {
                                EventBus.getDefault().post(LoginResultEvent(-1, CommonConstant.LoginType.THIRD_WX, null))
                            }
                        }
                    })
            }
        }
    }

    /**
     * 处理登录结果
     */
    private fun dealLoginResult() {
        Poseidon.putString(CommonConstant.SpKey.AUTHORIZATION, Authorization.token)
        Poseidon.putString(CommonConstant.SpKey.PHONE, phoneNumber)
        Poseidon.putString(CommonConstant.SpKey.AREA_CODE, areaCode)

        // 第一次登录，跳转用户信息编辑页
        loginInfoCheck(
            success = {
                val isFirstLogin = it.data.isFirstLogin
                if (isFirstLogin) {
                    EventBus.getDefault().postSticky(LoginInfoEvent(CommonConstant.LoginType.SMS))
                    finish()
                } else {
                    //直接登录，跳转APP首页
                    EventBus.getDefault().post(LoginResultEvent(0, CommonConstant.LoginType.SMS, null))
                    finish()
                }
            },
            failure = { _, _ ->
                //直接登录，跳转APP首页
                EventBus.getDefault().post(LoginResultEvent(0, CommonConstant.LoginType.SMS, null))
                finish()
            }
        )
    }

    override fun getAPI1Params() {
        val scene = geetestUtils.geettestType?.code
        if (null != scene) {
            doRequestGeetestParams(scene)
        }
    }

    /**
     * 请求极验参数
     */
    private fun doRequestGeetestParams(scene: String) {
        geettestParams(CommonConstant.GeettestValue.DEVICE_TYPE, CommonConstant.GeettestValue.REQUEST_TYPE, scene,
            success = {
                val jsonStr: String = Json.encodeToString(it)
                JSONObject(jsonStr).apply {
                    geetestUtils.gt3ConfigBean?.api1Json = this
                    geetestUtils.gt3GeetestUtils?.getGeetest()
                }
            },
            failure = { _, msg ->
                toast(msg)
                geetestUtils.gt3GeetestUtils?.showFailedDialog()
            })

    }

    override fun getAPI2Params(challenge: String, seccode: String, validate: String) {
        when (val scene = geetestUtils.geettestType?.code) {
            SmsCode.LOGIN.code -> {
                validateTwice2SmsLoginRequest = GeettestParams(
                    CommonConstant.GeettestValue.DEVICE_TYPE,
                    challenge,
                    CommonConstant.GeettestValue.REQUEST_TYPE,
                    scene,
                    seccode,
                    validate
                )
                doRequestSmsCode()
            }

            SmsCode.FORGET_PASSWORD.code -> {
                validateTwice2PasswordLoginRequest = GeettestParams(
                    CommonConstant.GeettestValue.DEVICE_TYPE,
                    challenge,
                    CommonConstant.GeettestValue.REQUEST_TYPE,
                    scene,
                    seccode,
                    validate
                )
                doRequestForgetPasswordSmsCode()
            }

            else -> {
            }
        }
    }

    override fun requestLogic2PassGeettest() {
        when (scene) {
            Scene.LOGIN, Scene.BIND_PHONE -> {
                doRequestSmsCode()
            }

            Scene.FORGET_PASSWORD -> {
                doRequestForgetPasswordSmsCode()
            }
        }
    }

    /**
     * 短信登录验证码
     */
    private fun doRequestSmsCode() {
        PhoneNumUtils.trimPhoneNum(phoneNumber)?.let { phone ->
            PhoneNumUtils.areaCode2Enum(areaCode)?.let { area ->
                viewModel.sendMessage(
                    SendMessageRequest(
                        codeType = SmsCode.LOGIN.code,
                        phoneAreaCode = area.code,
                        phone = phone,
                        validateTwiceRequest = validateTwice2SmsLoginRequest
                    )
                ).observe(this) { response ->
                    response.response?.let {
                        LoginHelper.startCountDown()
                        startCountDownTimer()
                    } ?: response.errorResponse?.let {
                        toast(it.errorMessage)
                    }
                }
            }
        }
    }

    /**
     * 忘记密码验证码
     */
    private fun doRequestForgetPasswordSmsCode() {
        PhoneNumUtils.trimPhoneNum(phoneNumber)?.let {
            PhoneNumUtils.areaCode2Enum(areaCode)?.let { it1 ->
                viewModel.sendMessage(
                    SendMessageRequest(
                        codeType = SmsCode.FORGET_PASSWORD.code,
                        phoneAreaCode = it1.code,
                        phone = it,
                        validateTwiceRequest = validateTwice2PasswordLoginRequest
                    )
                ).observe(this) { response ->
                    response.response?.let {
                        LoginHelper.startCountDown()
                        startCountDownTimer()
                    } ?: response.errorResponse?.let {
                        toast(it.errorMessage)
                    }
                }
            }
        }
    }

}