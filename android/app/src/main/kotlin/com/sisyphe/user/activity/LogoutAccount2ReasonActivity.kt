package com.sisyphe.user.activity

import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.authorization.Authorization
import com.sisyphe.authorization.PhoneAreaCode
import com.sisyphe.authorization.SmsCode
import com.sisyphe.authorization.api.IGeettestApi
import com.sisyphe.authorization.impl.GeettestApiImpl
import com.sisyphe.authorization.retrofit.AuthorizationViewModel
import com.sisyphe.authorization.retrofit.request.GeettestParams
import com.sisyphe.authorization.retrofit.request.SendMessageRequest
import com.sisyphe.framework.Cache

import com.sisyphe.framework.desensitization
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.viewModel.UserViewModel
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.gaea.pojo.user.request.LogoutAccount2ReasonRequest
import com.sisyphe.login.util.GeetestUtils
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserActivityApplyLogoutBinding
import com.sisyphe.user.event.CloseApplyLogoutEvent
import com.sisyphe.user.util.SmsCountDownTimer
import com.troy.Trojan
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import org.json.JSONObject
import java.util.Timer
import javax.inject.Inject

@Route(path = Router.ActivityScope.logoutAccount2Reason, name = "注销账号填写原因页面")
@AndroidEntryPoint
class LogoutAccount2ReasonActivity : AppCompatActivity(), GeetestUtils.GeettestAPIListener, GeetestUtils.SimpleRequest2PassGeettestListener,
    IGeettestApi by GeettestApiImpl() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    @Inject
    lateinit var userViewModel: UserViewModel

    private val authorizationViewModel: AuthorizationViewModel by viewModels()

    private var cd = 60

    private var timer: Timer? = null

    private var countDownTimer: SmsCountDownTimer? = null

    lateinit var binding: LibUserActivityApplyLogoutBinding

    private val geetestUtils by lazy { GeetestUtils() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibUserActivityApplyLogoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(R.color.lib_user_white)
        statusBarLightModeFullScreen()

        EventBus.getDefault().register(this)

        //调取极验
        geettestUtilsInit()

        binding.libUserActivityApplyLogoutNavBack.setOnClickListener { onBackPressed() }

        val phoneAreaCode = Cache.userInfo?.phoneAreaCode
        binding.libUserActivityApplyLogoutPhoneInputView.text = String.format(
            "%s %s", phoneAreaCode?.alias, Cache.userInfo?.phone?.desensitization(phoneAreaCode ?: PhoneAreaCode.MAINLAND)
        )

        binding.libUserActivityApplyLogoutGetCode.setOnClickListener {
            val mPhone = Cache.userInfo?.phone
            if (true == mPhone?.isNotEmpty()) {
                //二次极验
                showGeettest(SmsCode.DESTROY)
            } else {
                toast("请输入手机号")
            }
        }
    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        if (null != countDownTimer) {
            countDownTimer?.endCountDownTimer()
        }
        super.onDestroy()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: CloseApplyLogoutEvent) {
        onBackPressed()
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        binding.libUserActivityApplyLogoutSubmitButton.setOnClickListener {
            val reason = binding.libUserActivityApplyLogoutReasonInputView.text.toString().trim()
            val phone = Cache.userInfo?.phone
            val code = binding.libUserActivityApplyLogoutCodeInputView.text.toString().trim()
            val areaCode = Cache.userInfo?.phoneAreaCode?.code ?: PhoneAreaCode.MAINLAND.code
            val xxfAppId = Authorization.appId

            if (reason.trim().isEmpty()) {
                toast("请输入注销原因")
                return@setOnClickListener
            }
            if (code.isEmpty()) {
                toast("请输入验证码")
                return@setOnClickListener
            }

            if (null != phone) {
                userViewModel.requestLogoutReason(
                    LogoutAccount2ReasonRequest(
                        codeType = "WRITEOFF_USER",
                        phone = phone,
                        phoneAreaCode = areaCode,
                        reason = reason,
                        verificationCode = code,
                        xxfAppId = xxfAppId
                    )
                ).observe(this) {
                    val response = it.response
                    if (null != response) {
                        ARouter.getInstance()
                            .build(Router.ActivityScope.logoutAccount2Successfully)
                            .navigation()
                        EventBus.getDefault().post(CloseApplyLogoutEvent(true))
                    } else {
                        toast(it.errorResponse?.errorMessage ?: ErrorType.OTHER.errorMessage)
                    }
                }
            }
        }

        binding.libUserActivityApplyLogoutReasonInputView.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit

            override fun afterTextChanged(s: Editable?) {
                binding.libUserActivityApplyLogoutCount.text = String.format("%s/%s", s?.toString()?.length, 200)
                changeButtonStatusImmediately()
            }
        })

        binding.libUserActivityApplyLogoutPhoneInputView.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit

            override fun afterTextChanged(s: Editable?) {
                changeButtonStatusImmediately()
            }
        })

        binding.libUserActivityApplyLogoutCodeInputView.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit

            override fun afterTextChanged(s: Editable?) {
                changeButtonStatusImmediately()
            }
        })
    }

    /**
     * 改变提交按钮状态
     */
    private fun changeButtonStatusImmediately() {
        val reason = binding.libUserActivityApplyLogoutReasonInputView.text.toString().trim()
        val code = binding.libUserActivityApplyLogoutCodeInputView.text.toString().trim()
        if (reason.trim().isNotEmpty() && 6 == code.length) {
            binding.libUserActivityApplyLogoutSubmitButton.background = ResourcesCompat.getDrawable(resources, R.drawable.lib_user_shape_green_button, null)
            binding.libUserActivityApplyLogoutSubmitButton.setTextColor(ResourcesCompat.getColor(resources, R.color.lib_framework_white, null))
            binding.libUserActivityApplyLogoutSubmitButton.isEnabled = true
        } else {
            binding.libUserActivityApplyLogoutSubmitButton.background = ResourcesCompat.getDrawable(resources, R.drawable.lib_user_shape_green_disable_button, null)
            binding.libUserActivityApplyLogoutSubmitButton.setTextColor(ResourcesCompat.getColor(resources, R.color.lib_framework_white_light, null))
            binding.libUserActivityApplyLogoutSubmitButton.isEnabled = false
        }
    }

    /**
     * 启动定时器倒计时
     */
    private fun startTimer() {
        timer = kotlin.concurrent.timer(period = 1000L) {
            lifecycleScope.launch(Dispatchers.IO) {
                withContext(Dispatchers.Main) {
                    if (1 >= cd) {
                        cd = 60
                        binding.libUserActivityApplyLogoutGetCode.apply {
                            text = "重发验证码"
                            setTextColor(Color.parseColor("#00511D"))
                        }
                        timer?.cancel()
                    } else {
                        binding.libUserActivityApplyLogoutGetCode.apply {
                            text = String.format("（%ds后重新发送）", --cd)
                            setTextColor(Color.parseColor("#BABABA"))
                        }
                    }
                }
            }
        }
    }

    private fun sendCodeMessage(challenge: String, seccode: String, validate: String) {
        val mPhone = Cache.userInfo?.phone
        authorizationViewModel.sendMessage(
            SendMessageRequest(
                codeType = SmsCode.DESTROY.code,
                phoneAreaCode = Cache.userInfo?.phoneAreaCode?.code ?: PhoneAreaCode.MAINLAND.code,
                phone = mPhone ?: "",
                validateTwiceRequest = GeettestParams(
                    scene = geetestUtils.geettestType?.code ?: "",
                    clientType = "APP",
                    challenge = challenge,
                    seccode = seccode,
                    validate = validate
                )
            )
        ).observe(this) { response ->
            response.response?.let {
                startTimer()
                toast("发送验证码成功")
            } ?: response.errorResponse?.let {
                toast(it.errorMessage)
            }
        }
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
    private fun geettestUtilsInit() {
        geetestUtils.geetestInit(this, this)
    }

    /**
     * 显示处理极验
     */
    private fun showGeettest(gettestType: SmsCode) {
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