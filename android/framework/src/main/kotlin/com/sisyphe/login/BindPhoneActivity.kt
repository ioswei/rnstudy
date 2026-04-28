package com.sisyphe.login

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.InputFilter
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.authorization.PhoneAreaCode
import com.sisyphe.authorization.SmsCode
import com.sisyphe.authorization.api.IGeettestApi
import com.sisyphe.authorization.impl.GeettestApiImpl
import com.sisyphe.authorization.retrofit.AuthorizationViewModel
import com.sisyphe.authorization.retrofit.request.GeettestParams
import com.sisyphe.authorization.retrofit.request.SendMessageRequest
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibLoginActivityBindPhoneBinding
import com.sisyphe.login.adapter.LoginAreaCodeAdapter
import com.sisyphe.login.event.LoginAgainEvent
import com.sisyphe.login.util.GeetestUtils
import com.sisyphe.login.util.LoginInvalidInterceptor
import com.sisyphe.login.util.PhoneNumUtils
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.login.widget.AreaCodeSlidDialogFragment
import com.sisyphe.login.widget.PhoneNumberEditText
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.toast
import com.troy.Trojan
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import org.json.JSONObject

/**
 * 绑定手机号码（第三方登录需要）
 */
@Route(path = LoginRouter.bindPhone, name = "绑定手机号码")
class BindPhoneActivity : AppCompatActivity(), GeetestUtils.GeettestAPIListener, GeetestUtils.SimpleRequest2PassGeettestListener, IGeettestApi by GeettestApiImpl() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private val viewModel: AuthorizationViewModel by viewModels()

    private lateinit var binding: LibLoginActivityBindPhoneBinding

    private var isAllowRun = false

    @Autowired(name = CommonConstant.BundleKey.CODE)
    lateinit var thirdPartId: String

    private val geetestUtils by lazy { GeetestUtils() }

    /**
     * 用于极验API2的参数封装
     */
    private var validateTwiceRequest: GeettestParams? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibLoginActivityBindPhoneBinding.inflate(layoutInflater)
        setContentView(binding.root)

        EventBus.getDefault().register(this)
        ARouter.getInstance().inject(this)
        geetestUtils.geetestInit(this, this)

        initView()
    }

    private fun showSoftInput(editText: EditText) {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(editText, InputMethodManager.SHOW_IMPLICIT)
        editText.setSelection(editText.text.length)
    }

    override fun onDestroy() {
        super.onDestroy()
        EventBus.getDefault().unregister(this)
    }

    override fun onResume() {
        super.onResume()
        resumeGetBtnStatus()
        focusLogin()
    }

    private fun focusLogin() {
        Handler(Looper.getMainLooper()).postDelayed({
            binding.libBindPhoneNumAnim.setColor(color = Color.parseColor("#046626"))
            binding.libBindPhoneNum.requestFocus()
            showSoftInput(binding.libBindPhoneNum)
        }, 500)
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: LoginAgainEvent) {
        onBackPressed()
    }

    private fun initView() {
        verificationPhone(binding.libBindPhoneNum, binding.libBindPhoneClear)
        setOnclickListener()
        formatEditTextInhibitInput(binding.libBindPhoneNum)
        binding.libBindPhone.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.libBindPhoneNumAnim.setColor(color = Color.parseColor("#046626"))
            } else {
                binding.libBindPhoneNumAnim.setColor(color = Color.parseColor("#FFF0F0F0"), animated = false)
            }
        }
    }

    private fun setOnclickListener() {
        binding.libLoginBindPhoneTitleBack.setRepeatClickListener {
            finish()
        }

        binding.libBindPhoneArea.setRepeatClickListener {
            dealAreaCode(binding.libBindPhoneArea, binding.libBindPhoneNum)
        }

        binding.libBindPhoneClear.setRepeatClickListener {
            binding.libBindPhoneNum.setText("")
        }

        binding.libLoginBindCommit.setRepeatClickListener {
            if (LoginHelper.getCanClickGetSmsBtn()) {
                GeetestUtils.requestGeetestShow(geetestUtils, this)
            }
        }

        binding.libLoginBindAgreement.setRepeatClickListener {

        }
    }

    /**
     * 区号
     */
    private fun dealAreaCode(areaView: TextView, phoneView: EditText) {
        AreaCodeSlidDialogFragment(areaView.text.toString(), object : AreaCodeSlidDialogFragment.OnClickListener {
            override fun onConfirm(areaCode: LoginAreaCodeAdapter.AreaCode?) {
                val originalAreaCode = areaView.text.toString()
                val areaCodeVal = areaCode?.getAreaVal()
                if (originalAreaCode.trim() != areaCodeVal?.trim()) {
                    phoneView.setText("")
                }
                areaView.text = if ("+86" == areaCodeVal) {
                    formatEditTextInhibitInput(phoneView)
                    "$areaCodeVal  "
                } else {
                    setEditTextInhibitInputSpace(phoneView)
                    areaCodeVal
                }
            }

            override fun onCancel() {}
        }).show(supportFragmentManager, null)
    }

    private fun isPhoneNumValid(areaCode: String, phoneNum: String): Boolean {
        //区号是+86时，手机号11位才可点击按钮
        val phoneNumString = phoneNum.replace(" ", "")
        val areaCode = areaCode.trim()
        return if (PhoneAreaCode.MAINLAND.alias == areaCode) {
            phoneNumString.length == 11
        } else {
            phoneNumString.length >= 5
        }
    }

    /**
     * 验证码发送
     */
    private fun verificationPhone(phoneNum: EditText, clearView: ImageView) {
        setEditTextInhibitInputSpace(phoneNum)
        phoneNum.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                if (isAllowRun) {
                    //这几句要加，不然每输入一个值都会执行两次onTextChanged()，导致堆栈溢出，原因不明
                    isAllowRun = false
                    return
                }
                isAllowRun = true
            }

            override fun afterTextChanged(s: Editable) {
                if (s.trim().isNotEmpty()) {
                    clearView.visibility = View.VISIBLE
                } else {
                    clearView.visibility = View.GONE
                }

                val isPhoneNumValid = isPhoneNumValid(binding.libBindPhoneArea.text.toString(), s.trim().toString())
                if (isPhoneNumValid) {
                    binding.libLoginBindCommit.setTextColor(Color.parseColor("#FFFFFF"))
                    if (LoginHelper.getCanClickGetSmsBtn()) {
                        binding.libLoginBindCommit.setBackgroundResource(R.drawable.lib_login_green_commit)
                    }
                    binding.libLoginBindCommit.isEnabled = true
                } else {
                    binding.libLoginBindCommit.setTextColor(Color.parseColor("#FFFFFF"))
                    binding.libLoginBindCommit.setBackgroundResource(R.drawable.lib_login_gray_commit)
                    binding.libLoginBindCommit.isEnabled = false
                }
            }
        })
    }

    /**
     * 请求发送手机验证码
     */
    private fun doRequestSmsCode(areaCode: String, phoneNum: String) {
        PhoneNumUtils.trimPhoneNum(phoneNum)?.let {
            PhoneNumUtils.areaCode2Enum(areaCode)?.let { it1 ->
                viewModel.sendMessage(
                    SendMessageRequest(codeType = SmsCode.LOGIN.code, phoneAreaCode = it1.code, phone = it, validateTwiceRequest = validateTwiceRequest)
                ).observe(this) { response ->
                    response.response?.let {
                        LoginHelper.startCountDown()
                        ARouter.getInstance().build(LoginRouter.smsCode)
                            .withString(CommonConstant.BundleKey.LOGIN_AREA_CODE, areaCode)
                            .withString(CommonConstant.BundleKey.LOGIN_PHONE_NUMBER, phoneNum)
                            .withString(CommonConstant.BundleKey.CODE, thirdPartId)
                            .withSerializable(CommonConstant.BundleKey.SCENE, SmsCodeActivity.Scene.BIND_PHONE)
                            .navigation()
                        finish()
                    } ?: response.errorResponse?.let {
                        toast(it.errorMessage)
                        val code = it.errorType
                        if (code == 401 || code == 403) {
                            LoginInvalidInterceptor.invalidLoginInterceptorDeal(String.format("%d", code))
                        }
                    }
                }
            }
        }
    }


    /**
     * 如果用户进入当前页面发现还不能点击，则执行
     */
    private fun resumeGetBtnStatus() {
        LoginHelper.setCountdownCallback(object : LoginHelper.CountdownCallback {
            override fun countTime(time: Long) {
                binding.libLoginBindCommit.setBackgroundResource(R.drawable.lib_login_gray_commit)
                binding.libLoginBindCommit.text = String.format("%s秒后获取", time.toString())
            }

            override fun countTimeFinish() {
                val isPhoneNumValid = isPhoneNumValid(binding.libBindPhoneArea.text.toString(), binding.libBindPhoneNum.text.toString())
                if (isPhoneNumValid) {
                    binding.libLoginBindCommit.setBackgroundResource(R.drawable.lib_login_green_commit)
                }
                binding.libLoginBindCommit.text = "获取验证码"
            }

        })
    }

    /**
     * 将EditText输入内容限制位13位并且格式为344
     */
    private fun formatEditTextInhibitInput(editText: EditText) {
        val maxLengthFilter = InputFilter.LengthFilter(13)
        editText.filters = arrayOf(maxLengthFilter)
        (editText as PhoneNumberEditText).setIsChinaPhoneType(true)
    }

    /**
     * 禁止EditText输入空格
     */
    private fun setEditTextInhibitInputSpace(editText: EditText) {
        val filter = InputFilter { source, _, _, _, _, _ -> if (source == " ") "" else null }
        editText.filters = arrayOf(filter)
        (editText as PhoneNumberEditText).setIsChinaPhoneType(false)
    }

    private fun sendSms() {
        doRequestSmsCode(binding.libBindPhoneArea.text.toString(), binding.libBindPhoneNum.text.toString())
    }

    /**
     * 请求极验参数
     */
    private fun doRequestGeetestParams() {
        geettestParams(CommonConstant.GeettestValue.DEVICE_TYPE, CommonConstant.GeettestValue.REQUEST_TYPE, SmsCode.LOGIN.code,
            success = {
                val jsonStr: String = Json.encodeToString(it)
                trojan.warn("Geettest api1 params:$jsonStr")
                JSONObject(jsonStr).apply {
                    geetestUtils.gt3ConfigBean?.api1Json = this
                    geetestUtils.gt3GeetestUtils?.getGeetest()
                }

            },
            failure = { _, msg ->
                toast(msg)
                geetestUtils.gt3GeetestUtils?.showFailedDialog()
            }
        )
    }

    override fun getAPI1Params() {
        doRequestGeetestParams()
    }

    override fun getAPI2Params(challenge: String, seccode: String, validate: String) {
        validateTwiceRequest = GeettestParams(CommonConstant.GeettestValue.DEVICE_TYPE, challenge, CommonConstant.GeettestValue.REQUEST_TYPE, SmsCode.LOGIN.code, seccode, validate)
        sendSms()
    }

    override fun requestLogic2PassGeettest() {
        sendSms()
    }


}