package com.sisyphe.login

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.Editable
import android.text.InputFilter
import android.text.InputType
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.TextWatcher
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.view.KeyEvent
import android.view.View
import android.view.animation.Animation
import android.view.animation.LinearInterpolator
import android.view.animation.TranslateAnimation
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.widget.addTextChangedListener
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.statusBarHeight
import com.poseidon.Poseidon
import com.sisyphe.authorization.Authorization
import com.sisyphe.authorization.PhoneAreaCode
import com.sisyphe.authorization.SmsCode
import com.sisyphe.authorization.api.IGeettestApi
import com.sisyphe.authorization.api.ILoginApi
import com.sisyphe.authorization.impl.GeettestApiImpl
import com.sisyphe.authorization.impl.LoginApiImpl
import com.sisyphe.authorization.retrofit.AuthorizationViewModel
import com.sisyphe.authorization.retrofit.request.CheckPhoneFormatRequest
import com.sisyphe.authorization.retrofit.request.GeettestParams
import com.sisyphe.authorization.retrofit.request.SendMessageRequest
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibLoginActivityLoginBinding
import com.sisyphe.framework.databinding.LibLoginFragmentLoginModelPasswordBinding
import com.sisyphe.framework.databinding.LibLoginFragmentLoginModelPhoneBinding
import com.sisyphe.framework.databinding.LibLoginFragmentLoginThirdBinding
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.utils.SoftKeyBoardListener
import com.sisyphe.framework.utils.VibratorUtils
import com.sisyphe.login.LoginHelper.CountdownCallback
import com.sisyphe.login.adapter.LoginAreaCodeAdapter
import com.sisyphe.login.event.LoginBindPhoneEvent
import com.sisyphe.login.event.LoginInfoEvent
import com.sisyphe.login.event.LoginResultEvent
import com.sisyphe.login.event.SmsLoginSuccessEvent
import com.sisyphe.login.util.GeetestUtils
import com.sisyphe.login.util.PhoneNumUtils
import com.sisyphe.login.util.SoftKeyBoardUtils
import com.sisyphe.login.util.getUserPrivacy
import com.sisyphe.login.util.getUserProtocol
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.login.widget.AreaCodeSlidDialogFragment
import com.sisyphe.login.widget.PhoneNumberEditText
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.animateHide
import com.sisyphe.toolkit.animateShow
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import com.sisyphe.ui.OneKeyLoginUtils
import com.sisyphe.ui.ThirdPartEvent
import com.sisyphe.ui.ThirdPartUtils
import com.sisyphe.ui.util.get25VipProtocol
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import org.json.JSONObject

/**
 * 登录
 */
@Route(path = LoginRouter.login, name = "登录")
class LoginActivity : AppCompatActivity(), GeetestUtils.GeettestAPIListener, GeetestUtils.SimpleRequest2PassGeettestListener, ILoginApi by LoginApiImpl(), IGeettestApi by GeettestApiImpl() {

    /**
     * 主模块
     */
    private lateinit var binding: LibLoginActivityLoginBinding

    /**
     * 短信登录模块
     */
    private lateinit var smsLoginBinding: LibLoginFragmentLoginModelPhoneBinding

    /**
     * 密码登录模块
     */
    private lateinit var passwordLoginBinding: LibLoginFragmentLoginModelPasswordBinding

    /**
     * 第三方登录模块
     */
    private lateinit var thirdLoginBinding: LibLoginFragmentLoginThirdBinding

    private val viewModel: AuthorizationViewModel by viewModels()

    /**
     * 登录模式
     */
    private var loginType: LoginType = LoginType.SMS_LOGIN

    private var isAllowRun = false//防止溢栈

    private var isAllowKey = false

    private val geetestUtils by lazy { GeetestUtils() }

    /**
     * 用于极验API2的参数封装
     */
    private var validateTwice2SmsLoginRequest: GeettestParams? = null

    private var validateTwice2PasswordLoginRequest: GeettestParams? = null

    /**
     * 是否处理第一次注册登录编辑用户信息
     * 待用户中心确认接口修改即可放开该项功能（2022.04.11）
     */
    private val isDealUserInfoEditor = true

    private val imei by lazy {
        Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID) ?: ""
    }

    private enum class LoginType {
        SMS_LOGIN,
        PASSWORD_LOGIN
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibLoginActivityLoginBinding.inflate(layoutInflater)
        smsLoginBinding = LibLoginFragmentLoginModelPhoneBinding.bind(binding.root)
        passwordLoginBinding = LibLoginFragmentLoginModelPasswordBinding.bind(binding.root)
        thirdLoginBinding = LibLoginFragmentLoginThirdBinding.bind(binding.root)
        setContentView(binding.root)

        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)

        setStatusBarColor(android.R.color.transparent)
        statusBarLightModeFullScreen()

        binding.libFrameworkFragmentLoginClose.apply {
            setOnClickListener {
                LoginHelper.hideKeyBord(this@LoginActivity)
                finish()
            }
            layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                setMargins(16.roundPx(), statusBarHeight() + 20.roundPx(), 0, 0)
            }
        }

        /* 忘记密码 */
        binding.libLoginActivityLoginForgetPassword.apply {
            visibility = View.GONE
            setOnClickListener {
                ARouter.getInstance().build(LoginRouter.forgetPassword).navigation()
            }
        }

        /* 切换到密码登录 */
        smsLoginBinding.libLoginActivityPasswordLogin.apply {
            setOnClickListener {
                toggleLoginType(LoginType.PASSWORD_LOGIN)
                // 焦点切换到密码登录手机号输入框
                passwordLoginBinding.libLoginModelPasswordEditorPhone.requestFocus()
                showSoftInput(passwordLoginBinding.libLoginModelPasswordEditorPhone)
            }
        }

        /* 切换到短信登录 */
        passwordLoginBinding.libLoginActivitySmsLogin.apply {
            setOnClickListener {
                toggleLoginType(LoginType.SMS_LOGIN)
                // 焦点切换到短信登录手机号输入框
                smsLoginBinding.libLoginModelPhone.requestFocus()
                showSoftInput(smsLoginBinding.libLoginModelPhone)
            }
        }

        iniVerificationView()
        initThirdView()
        setClickListener()

        smsLoginBinding.libLoginModelPhone.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                smsLoginBinding.libLoginModelPhoneEditorLine.setColor(color = Color.parseColor("#046626"))
            } else {
                smsLoginBinding.libLoginModelPhoneEditorLine.setColor(color = Color.parseColor("#FFF0F0F0"), animated = false)
            }
        }

        passwordLoginBinding.libLoginModelPasswordEditorPhone.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                passwordLoginBinding.libLoginModelPasswordEditorLine.setColor(color = Color.parseColor("#046626"))
            } else {
                passwordLoginBinding.libLoginModelPasswordEditorLine.setColor(color = Color.parseColor("#FFF0F0F0"), animated = false)
            }
        }

        passwordLoginBinding.libLoginModelPasswordPwdEditor.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                passwordLoginBinding.libLoginModelPasswordPwdEditorLine.setColor(color = Color.parseColor("#046626"))
            } else {
                passwordLoginBinding.libLoginModelPasswordPwdEditorLine.setColor(color = Color.parseColor("#FFF0F0F0"), animated = false)
            }
        }

        val phoneNum = smsLoginBinding.libLoginModelPhone.text?.toString()?.trim()
        if ("" == phoneNum) {
            smsLoginBinding.libLoginModelPhoneSend.setBackgroundResource(R.drawable.lib_login_gray_commit)
            smsLoginBinding.libLoginModelPhoneSend.isEnabled = false
        } else {
            smsLoginBinding.libLoginModelPhoneSend.setBackgroundResource(R.drawable.lib_login_green_commit)
            smsLoginBinding.libLoginModelPhoneSend.isEnabled = true
        }

        overrideActivityTransition()

        setKeyboardHeightListener()
    }

    private fun setKeyboardHeightListener() {
        SoftKeyBoardListener.setListener(this, object : SoftKeyBoardListener.OnSoftKeyBoardChangeListener {
            override fun keyBoardShow(height: Int) {

            }

            override fun keyBoardHide(height: Int) {
                if (height > 0) {
                    if (smsLoginBinding.libLoginModelPhone.isFocused) {
                        smsLoginBinding.libLoginModelPhone.clearFocus()
                    } else {
                        //因为涉及同屏的两个输入框切换，所以延迟处理
                        val handler = Handler(Looper.getMainLooper())
                        handler.postDelayed({
                            if (SoftKeyBoardUtils.isShowKeyboard(this@LoginActivity)) {
                                return@postDelayed
                            }
                            if (passwordLoginBinding.libLoginModelPasswordEditorPhone.isFocused) {
                                passwordLoginBinding.libLoginModelPasswordEditorPhone.clearFocus()
                            } else if (passwordLoginBinding.libLoginModelPasswordPwdEditor.isFocused) {
                                passwordLoginBinding.libLoginModelPasswordPwdEditor.clearFocus()
                            }
                        }, 200)
                    }
                }
            }
        })
    }

    override fun finish() {
        super.finish()
        overrideActivityTransition()
    }

    private fun overrideActivityTransition() {
        overridePendingTransition(
            R.anim.lib_framework_slide_in_bottom,
            R.anim.lib_framework_slide_out_top
        )
    }

    /**
     * 初始化极体验（在每次请求时初始化，防止业务类型混乱）
     */
    private fun geettestUtilsInit() {
        geetestUtils.geetestInit(this, this)
    }

    private fun setClickListener() {
        /* 短信登录切换区号 */
        smsLoginBinding.libLoginModelPhoneArea.setRepeatClickListener {
            dealAreaCode(
                areaView = smsLoginBinding.libLoginModelPhoneArea,
                phoneView = smsLoginBinding.libLoginModelPhone
            )
        }
        /* 密码登录切换区号 */
        passwordLoginBinding.libLoginModelPasswordPhoneArea.setRepeatClickListener {
            dealAreaCode(
                areaView = passwordLoginBinding.libLoginModelPasswordPhoneArea,
                phoneView = passwordLoginBinding.libLoginModelPasswordEditorPhone
            )
        }
        /* 短信登录清除手机号 */
        smsLoginBinding.libLoginModelPhoneClear.setRepeatClickListener {
            smsLoginBinding.libLoginModelPhone.setText("")
        }
        /* 密码登录清除手机号 */
        passwordLoginBinding.libLoginModelPasswordEditorPhoneClear.setRepeatClickListener {
            passwordLoginBinding.libLoginModelPasswordEditorPhone.setText("")
        }
        /* 短信登录发送验证码 */
        smsLoginBinding.libLoginModelPhoneSend.setRepeatClickListener {
            if (LoginHelper.getCanClickGetSmsBtn()) {
                checkProtocolIsChecked {
                    geetestAndSendSms()
                }
            }
        }
        /* 密码登录确定按钮 */
        passwordLoginBinding.libLoginModelPasswordCommit.setRepeatClickListener {
            checkProtocolIsChecked {
                validateTwice2PasswordLoginRequest = null
                dealPasswordLogin()
            }
        }
        /* 密码登录密码可见性切换 */
        passwordLoginBinding.libLoginModelPasswordPwdEditorShow.setRepeatClickListener {
            val isPwdShow: String = passwordLoginBinding.libLoginModelPasswordPwdEditorShow.tag as String
            if ("0" == isPwdShow) {
                passwordLoginBinding.libLoginModelPasswordPwdEditorShow.tag = "1"
                passwordLoginBinding.libLoginModelPasswordPwdEditor.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                passwordLoginBinding.libLoginModelPasswordPwdEditor.text?.length?.let {
                    passwordLoginBinding.libLoginModelPasswordPwdEditor.setSelection(it)
                }
                passwordLoginBinding.libLoginModelPasswordPwdEditorShow.setImageResource(R.drawable.lib_login_model_editor_password_show)
            } else {
                passwordLoginBinding.libLoginModelPasswordPwdEditorShow.tag = "0"
                passwordLoginBinding.libLoginModelPasswordPwdEditor.inputType = InputType.TYPE_TEXT_VARIATION_PASSWORD or InputType.TYPE_CLASS_TEXT
                passwordLoginBinding.libLoginModelPasswordPwdEditor.text?.length?.let {
                    passwordLoginBinding.libLoginModelPasswordPwdEditor.setSelection(it)
                }
                passwordLoginBinding.libLoginModelPasswordPwdEditorShow.setImageResource(R.drawable.lib_login_model_editor_password_hide)
            }
        }
        /* 微信登录按钮 */
        thirdLoginBinding.libLoginFragmentBottomThirdWechat.setRepeatClickListener {
            isAllowThirdPartyLogin2Agreement {
                doOtherWXLogin()
            }
        }
        /* 一键登录 */
        thirdLoginBinding.libLoginFragmentBottomThirdPhone.setRepeatClickListener {
            OneKeyLoginUtils.isPreGetTokenResult {
                if (it) {
                    LoginJumpUtils.oneKeyLogin(this)
                }
            }
        }
    }

    /**
     * 初始化手机校验码登录
     */
    private fun iniVerificationView() {
        when (loginType) {
            LoginType.SMS_LOGIN -> {
                echoPhone(
                    smsLoginBinding.libLoginModelPhoneArea,
                    smsLoginBinding.libLoginModelPhone,
                    smsLoginBinding.libLoginModelPhoneClear,
                    smsLoginBinding.libLoginModelPhoneSend
                )

                verificationLogin(
                    smsLoginBinding.libLoginModelPhone,
                    smsLoginBinding.libLoginModelPhoneClear,
                    smsLoginBinding.libLoginModelPhoneSend
                )

                dealAgreement()
            }

            LoginType.PASSWORD_LOGIN -> {
                echoPhone(
                    passwordLoginBinding.libLoginModelPasswordPhoneArea,
                    passwordLoginBinding.libLoginModelPasswordEditorPhone,
                    passwordLoginBinding.libLoginModelPasswordEditorPhoneClear,
                    passwordLoginBinding.libLoginModelPasswordCommit
                )

                verificationPassword(
                    passwordLoginBinding.libLoginModelPasswordEditorPhone,
                    passwordLoginBinding.libLoginModelPasswordEditorPhoneClear,
                    passwordLoginBinding.libLoginModelPasswordCommit,
                    passwordLoginBinding.libLoginModelPasswordPwdEditor
                )

                dealAgreement()
            }
        }
    }

    /**
     * 初始化其他登录
     */
    private fun initThirdView() {
        OneKeyLoginUtils.isPreGetTokenResult {
            if (it) {
                thirdLoginBinding.libLoginFragmentBottomThirdPhone.visibility = View.VISIBLE
                thirdLoginBinding.libLoginFragmentLoginThirdPhoneAlert.visibility = View.VISIBLE
            } else {
                thirdLoginBinding.libLoginFragmentBottomThirdPhone.visibility = View.GONE
                thirdLoginBinding.libLoginFragmentLoginThirdPhoneAlert.visibility = View.GONE
            }
        }
    }

    private fun echoPhone(areaView: TextView, phoneView: EditText, clearView: ImageView, commitView: Button) {
        val areaCode = Poseidon.getString(CommonConstant.SpKey.LOGIN_AREA_CODE, "+86")
        val phoneNum = Poseidon.getString(CommonConstant.SpKey.LOGIN_PHONE, "")

        areaView.text = areaCode
        if ("+86" == areaCode) {
            formatEditTextInhibitInput(phoneView)
        } else {
            setEditTextInhibitInputSpace(phoneView)
        }

        phoneView.setText(phoneNum)

        val isPhoneNumValid = isPhoneNumValid(areaCode, phoneNum)


        if (isPhoneNumValid && commitView.id == R.id.lib_login_model_password_commit) {
            clearView.visibility = View.VISIBLE
            if (passwordLoginBinding.libLoginModelPasswordPwdEditor.text.toString().length >= 6) {
                commitView.setBackgroundResource(R.drawable.lib_login_green_commit)
                commitView.isEnabled = true
            }
        } else if (isPhoneNumValid) {
            commitView.setBackgroundResource(R.drawable.lib_login_green_commit)
            clearView.visibility = View.VISIBLE
            commitView.isEnabled = true
        }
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
     * 登录处理协议
     */
    private fun dealAgreement() {
        when (loginType) {
            LoginType.SMS_LOGIN -> {
                smsLoginBinding.libLoginModelPhoneAgreement.text = SpannableString("未注册的手机号验证通过后将自动为你注册，我已阅读并同意《用户协议》《会员章程》和《隐私政策》").apply {
                    setSpan(
                        ForegroundColorSpan(Color.parseColor("#FF999999")),
                        0,
                        27,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                    setSpan(
                        ForegroundColorSpan(Color.parseColor("#FF046626")),
                        27,
                        33,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    )

                    setSpan(
                        ForegroundColorSpan(Color.parseColor("#FF046626")),
                        33,
                        39,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    )

                    setSpan(
                        ForegroundColorSpan(Color.parseColor("#FF999999")),
                        39,
                        40,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                    setSpan(
                        ForegroundColorSpan(Color.parseColor("#FF046626")),
                        40,
                        46,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                    setSpan(object : ClickableSpan() {
                        override fun onClick(widget: View) {
                            // 用户协议(WebsiteActivity)
                            ARouter.getInstance().build(LoginRouter.agreement)
                                .withString(CommonConstant.BundleKey.TITLE, "西西弗APP用户协议")
                                .withString(CommonConstant.BundleKey.TURN_URL, getUserProtocol())
                                .navigation()
                        }

                        override fun updateDrawState(ds: TextPaint) {
                            ds.isUnderlineText = false
                        }

                    }, 27, 33, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    setSpan(object : ClickableSpan() {
                        override fun onClick(widget: View) {
                            // 用户隐私(WebsiteActivity)
                            ARouter.getInstance().build(LoginRouter.agreement)
                                .withString(CommonConstant.BundleKey.TITLE, "会员章程")
                                .withString(CommonConstant.BundleKey.TURN_URL, get25VipProtocol())
                                .navigation()
                        }

                        override fun updateDrawState(ds: TextPaint) {
                            ds.isUnderlineText = false
                        }
                    }, 33, 39, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    setSpan(object : ClickableSpan() {
                        override fun onClick(widget: View) {
                            // 用户隐私(WebsiteActivity)
                            ARouter.getInstance().build(LoginRouter.agreement)
                                .withString(CommonConstant.BundleKey.TITLE, "西西弗APP隐私政策")
                                .withString(CommonConstant.BundleKey.TURN_URL, getUserPrivacy())
                                .navigation()
                        }

                        override fun updateDrawState(ds: TextPaint) {
                            ds.isUnderlineText = false
                        }
                    }, 40, 46, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                }
                smsLoginBinding.libLoginModelPhoneAgreement.movementMethod = LinkMovementMethod.getInstance()
            }

            LoginType.PASSWORD_LOGIN -> {
                passwordLoginBinding.libLoginModelPasswordAgreement.text = SpannableString("我已阅读并同意《用户协议》《会员章程》和《隐私政策》").apply {
                    setSpan(
                        ForegroundColorSpan(Color.parseColor("#FF999999")),
                        0,
                        7,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                    setSpan(
                        ForegroundColorSpan(Color.parseColor("#FF046626")),
                        7,
                        13,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                    setSpan(
                        ForegroundColorSpan(Color.parseColor("#FF046626")),
                        13,
                        19,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                    setSpan(
                        ForegroundColorSpan(Color.parseColor("#FF999999")),
                        19,
                        19,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                    setSpan(
                        ForegroundColorSpan(Color.parseColor("#FF046626")),
                        20,
                        26,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                    setSpan(object : ClickableSpan() {
                        override fun onClick(widget: View) {
                            // 用户协议(WebsiteActivity)
                            ARouter.getInstance().build(LoginRouter.agreement)
                                .withString(CommonConstant.BundleKey.TITLE, "西西弗APP用户协议")
                                .withString(CommonConstant.BundleKey.TURN_URL, getUserProtocol())
                                .navigation()
                        }

                        override fun updateDrawState(ds: TextPaint) {
                            ds.isUnderlineText = false
                        }

                    }, 7, 13, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    setSpan(object : ClickableSpan() {
                        override fun onClick(widget: View) {
                            ARouter.getInstance().build(LoginRouter.agreement)
                                .withString(CommonConstant.BundleKey.TITLE, "会员章程")
                                .withString(CommonConstant.BundleKey.TURN_URL, get25VipProtocol())
                                .navigation()
                        }

                        override fun updateDrawState(ds: TextPaint) {
                            ds.isUnderlineText = false
                        }
                    }, 13, 19, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    setSpan(object : ClickableSpan() {
                        override fun onClick(widget: View) {
                            // 用户隐私(WebsiteActivity)
                            ARouter.getInstance().build(LoginRouter.agreement)
                                .withString(CommonConstant.BundleKey.TITLE, "西西弗APP隐私政策")
                                .withString(CommonConstant.BundleKey.TURN_URL, getUserPrivacy())
                                .navigation()
                        }

                        override fun updateDrawState(ds: TextPaint) {
                            ds.isUnderlineText = false
                        }
                    }, 20, 26, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

                }
                passwordLoginBinding.libLoginModelPasswordAgreement.movementMethod = LinkMovementMethod.getInstance()
            }
        }
    }

    /**
     * 短信登录注册
     */
    private fun verificationLogin(phoneNum: EditText, clearView: ImageView, commitView: Button) {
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

                smsLoginBinding.libLoginModelPhoneEditorLine.setColor(color = Color.parseColor("#046626"))

                smsLoginBinding.libLoginActivityErrorView.apply {
                    text = ""
                    visibility = View.GONE
                }

                val phoneNumString = s.toString()
                val areaCodeString = smsLoginBinding.libLoginModelPhoneArea.text.toString()
                val isPhoneNumValid = isPhoneNumValid(areaCodeString, phoneNumString)

                if (isPhoneNumValid) {
                    if (LoginHelper.getCanClickGetSmsBtn()) {
                        commitView.setBackgroundResource(R.drawable.lib_login_green_commit)
                    }
                    commitView.isEnabled = true
                } else {
                    commitView.setBackgroundResource(R.drawable.lib_login_gray_commit)
                    commitView.isEnabled = false
                }
            }
        })
    }

    /**
     * 密码登录注册
     */
    private fun verificationPassword(phoneNum: EditText, clearView: ImageView, commitView: Button, passwordView: EditText) {
        phoneNum.addTextChangedListener(
            onTextChanged = { _, _, _, _ ->
                if (isAllowRun) {
                    //这几句要加，不然每输入一个值都会执行两次onTextChanged()，导致堆栈溢出，原因不明
                    isAllowRun = false
                    return@addTextChangedListener
                }
                isAllowRun = true
            },
            afterTextChanged = {
                if (true == it?.trim()?.isNotEmpty()) {
                    clearView.visibility = View.VISIBLE
                } else {
                    clearView.visibility = View.GONE
                }

                val isPhoneNumValid = isPhoneNumValid(
                    passwordLoginBinding.libLoginModelPasswordPhoneArea.text.toString(),
                    phoneNum.text.toString()
                )

                if (passwordView.text.isNotEmpty() && isPhoneNumValid) {
                    commitView.setBackgroundResource(R.drawable.lib_login_green_commit)
                    commitView.isEnabled = true
                } else {
                    commitView.setBackgroundResource(R.drawable.lib_login_gray_commit)
                    commitView.isEnabled = false
                }
            }
        )

        passwordView.addTextChangedListener(
            onTextChanged = { _, _, _, _ ->
                if (isAllowRun) {
                    //这几句要加，不然每输入一个值都会执行两次onTextChanged()，导致堆栈溢出，原因不明
                    isAllowRun = false
                    return@addTextChangedListener
                }
                isAllowRun = true
            },
            afterTextChanged = {

                val isPhoneNumValid = isPhoneNumValid(
                    passwordLoginBinding.libLoginModelPasswordPhoneArea.text.toString(),
                    phoneNum.text.toString()
                )

                if (it?.length in 1..24 && isPhoneNumValid) {
                    commitView.setBackgroundResource(R.drawable.lib_login_green_commit)
                    commitView.isEnabled = true
                } else {
                    commitView.setBackgroundResource(R.drawable.lib_login_gray_commit)
                    commitView.isEnabled = false
                }
            }
        )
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

                focusLogin()
            }

            override fun onCancel() {
            }

        }).show(supportFragmentManager, null)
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

    /**
     * 短信登录验证码
     */
    private fun doRequestSmsCode(areaCode: String, phoneNum: String) {
        PhoneNumUtils.trimPhoneNum(phoneNum)?.let { phone ->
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
                        ARouter.getInstance().build(LoginRouter.smsCode)
                            .withString(CommonConstant.BundleKey.LOGIN_AREA_CODE, areaCode)
                            .withString(CommonConstant.BundleKey.LOGIN_PHONE_NUMBER, phoneNum)
                            .withSerializable(CommonConstant.BundleKey.SCENE, SmsCodeActivity.Scene.LOGIN)
                            .navigation()
                    } ?: response.errorResponse?.let {
                        smsLoginBinding.libLoginActivityErrorView.apply {
                            text = String.format("%s", it.errorMessage)
                            visibility = View.VISIBLE
                        }
                        smsLoginBinding.libLoginModelPhoneEditorLine.setColor(color = Color.parseColor("#F43434"), animated = false)
                    }
                }
            }
        }
    }

    /**
     * 请求短信登录验证码
     */
    private fun doRequestVerifyPhone(areaCode: PhoneAreaCode, phoneNum: String) {
        viewModel.checkPhoneFormat(CheckPhoneFormatRequest(phoneAreaCode = areaCode.code, phone = phoneNum.replace(" ", ""))).observe(this) { response ->
            response.response?.let {
                geetestUtils.setDealType(SmsCode.LOGIN)
                GeetestUtils.requestGeetestShow(geetestUtils, this)
            } ?: response.errorResponse?.let {
                smsLoginBinding.libLoginActivityErrorView.apply {
                    text = String.format("%s", it.errorMessage)
                    visibility = View.VISIBLE
                }
                smsLoginBinding.libLoginModelPhoneEditorLine.setColor(color = Color.parseColor("#F43434"), animated = false)
            }
        }
    }

    /**
     * 密码登录
     */
    private fun doPwdLogin(areaCode: String, phoneNum: String, password: String) {
        PhoneNumUtils.areaCode2Enum(areaCode)?.let { area ->
            viewModel.passwordLogin(
                com.sisyphe.authorization.retrofit.request.PasswordLoginRequest(
                    phoneAreaCode = area.code,
                    phone = phoneNum.replace(" ", ""),
                    plainTextPassword = password,
                    imei = imei,
                    validateTwiceRequest = validateTwice2PasswordLoginRequest
                )
            ).observe(this) { response ->
                response.response?.let {
                    dealLoginResult(areaCode = areaCode, phoneNum = phoneNum, loginType = CommonConstant.LoginType.PWD)
                } ?: response.errorResponse?.let {
                    val code = it.errorType
                    if (code == CommonConstant.LoginErrorCode.LOGIN_MORE_GEETTEST_ERROR) {
                        //3次密码错误将唤起极验
                        geetestUtils.setDealType(SmsCode.PASSWORD_LOGIN)
                        GeetestUtils.requestGeetestShow(geetestUtils, this)
                    } else {
                        toast(it.errorMessage)
                        EventBus.getDefault().post(LoginResultEvent(-1, CommonConstant.LoginType.PWD, null))
                    }
                }
            }
        }
    }

    /**
     * 微信登录
     */
    private fun doOtherWXLogin() {
        ThirdPartUtils.thirdPartLogin { _, msg ->
            toast(msg)
        }
    }

    /**
     * 处理登录结果
     */
    private fun dealLoginResult(areaCode: String, phoneNum: String, loginType: Int) {
        OneKeyLoginUtils.closeOneKeyDialog(this)

        SoftKeyBoardUtils.hideSoftInput(this)
        Poseidon.putString(CommonConstant.SpKey.AUTHORIZATION, Authorization.token)
        Poseidon.putString(CommonConstant.SpKey.PHONE, phoneNum)
        Poseidon.putString(CommonConstant.SpKey.AREA_CODE, areaCode)

        if (isDealUserInfoEditor) {
            // 第一次登录，跳转用户信息编辑页
            loginInfoCheck(
                success = {
                    val isFirstLogin = it.data.isFirstLogin
                    if (isFirstLogin) {
                        EventBus.getDefault().postSticky(LoginInfoEvent(loginType))
                        finish()
                    } else {
                        //直接登录，跳转APP首页
                        jumpHomePage2CloseCurrent(loginType)
                    }
                },
                failure = { _, _ ->
                    //直接登录，跳转APP首页
                    jumpHomePage2CloseCurrent(loginType)
                }
            )
        } else {
            //直接登录，跳转APP首页
            jumpHomePage2CloseCurrent(loginType)
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any) {
        when (event) {
            is ThirdPartEvent -> {
                if (event.code == CommonConstant.LoginErrorCode.COMMON_SUCCESS) {
                    Poseidon.putString(CommonConstant.SpKey.AUTHORIZATION, Authorization.token)
                    EventBus.getDefault().post(LoginResultEvent(0, CommonConstant.LoginType.THIRD_WX, null))
                    OneKeyLoginUtils.closeOneKeyDialog(this)
                    finish()
                } else if (event.code == CommonConstant.LoginErrorCode.UN_BAND_PHONE_ERROR) {
                    ARouter.getInstance().build(LoginRouter.bindPhone)
                        .withString(CommonConstant.BundleKey.CODE, event.message)
                        .navigation()
                }
            }

            is LoginBindPhoneEvent -> {
                dealLoginResult(areaCode = event.areaCode, phoneNum = event.phoneNum, loginType = event.type)
            }

            is SmsLoginSuccessEvent -> {
                finish()
            }
        }
    }

    /**
     * 跳转首页并关闭当前页
     */
    private fun jumpHomePage2CloseCurrent(loginType: Int) {
        //直接登录，跳转APP首页
        EventBus.getDefault().post(LoginResultEvent(0, loginType, null))
        finish()
    }

    /**
     * 切换登陆模式
     */
    private fun toggleLoginType(loginType: LoginType) {
        if (this.loginType != loginType) {
            this.loginType = loginType
            when (loginType) {
                LoginType.SMS_LOGIN -> {
                    binding.libLoginFragmentLoginModelPhoneView.root.animateShow(animationDuration = 200)
                    binding.libLoginFragmentLoginModelPasswordView.root.animateHide(animationDuration = 200)
                    binding.libLoginActivityLoginForgetPassword.animateHide(animationDuration = 200)

                    iniVerificationView()
                }

                LoginType.PASSWORD_LOGIN -> {
                    binding.libLoginFragmentLoginModelPhoneView.root.animateHide(animationDuration = 200)
                    binding.libLoginFragmentLoginModelPasswordView.root.animateShow(animationDuration = 200)
                    binding.libLoginActivityLoginForgetPassword.animateShow(animationDuration = 200)

                    iniVerificationView()
                }
            }
        }
    }

    /**
     * 校验协议是否允许三方登录
     */
    private fun isAllowThirdPartyLogin2Agreement(block: () -> Unit) {
        when (loginType) {
            LoginType.SMS_LOGIN -> {
                if (smsLoginBinding.libLoginModelPhoneCheckBox.isChecked) {
                    block()
                } else {
                    smsLoginBinding.libLoginActivitySmsProtocolView.shake()
                }
            }

            LoginType.PASSWORD_LOGIN -> {
                if (passwordLoginBinding.libLoginModelPasswordCheckBox.isChecked) {
                    block()
                } else {
                    passwordLoginBinding.libLoginActivityPasswordProtocolView.shake()
                }
            }
        }
    }

    /**
     * 处理密码登录
     */
    private fun dealPasswordLogin() {
        geettestUtilsInit()

        val areaCode = passwordLoginBinding.libLoginModelPasswordPhoneArea.text.toString().trim()
        val phoneNum = passwordLoginBinding.libLoginModelPasswordEditorPhone.text.toString()
        val password = passwordLoginBinding.libLoginModelPasswordPwdEditor.text.toString()

        Poseidon.putString(CommonConstant.SpKey.LOGIN_AREA_CODE, areaCode)
        Poseidon.putString(CommonConstant.SpKey.LOGIN_PHONE, phoneNum)

        doPwdLogin(areaCode = areaCode, phoneNum = phoneNum, password = password)
    }

    private fun checkProtocolIsChecked(block: () -> Unit) {
        when (loginType) {
            LoginType.SMS_LOGIN -> {
                if (smsLoginBinding.libLoginModelPhoneCheckBox.isChecked) {
                    block()
                } else {
                    smsLoginBinding.libLoginActivitySmsProtocolView.shake()
                    VibratorUtils.showSoftVibrator(context = this)
                }
            }

            LoginType.PASSWORD_LOGIN -> {
                if (passwordLoginBinding.libLoginModelPasswordCheckBox.isChecked) {
                    block()
                } else {
                    passwordLoginBinding.libLoginActivityPasswordProtocolView.shake()
                    VibratorUtils.showSoftVibrator(context = this)
                }
            }
        }
    }

    /**
     * 一起摇摆
     */
    private fun View.shake() {
        this.startAnimation(
            TranslateAnimation(
                Animation.RELATIVE_TO_SELF, -.01f, Animation.RELATIVE_TO_SELF, .01f,
                Animation.RELATIVE_TO_SELF, 0f, Animation.RELATIVE_TO_SELF, 0f,
            ).apply {
                repeatCount = 5
                repeatMode = Animation.REVERSE
                duration = 50
                interpolator = LinearInterpolator()
            }
        )
    }

    /**
     * 唤起极验，调用验证码
     */
    private fun geetestAndSendSms() {
        SoftKeyBoardUtils.hideSoftInput(this)

        geettestUtilsInit()

        val areaCode = smsLoginBinding.libLoginModelPhoneArea.text.toString()
        val phoneNum = smsLoginBinding.libLoginModelPhone.text.toString()

        Poseidon.putString(CommonConstant.SpKey.LOGIN_AREA_CODE, areaCode)
        Poseidon.putString(CommonConstant.SpKey.LOGIN_PHONE, phoneNum)

        var code = PhoneAreaCode.MAINLAND
        when {
            PhoneAreaCode.MAINLAND.alias == areaCode -> {
                code = PhoneAreaCode.MAINLAND
            }

            PhoneAreaCode.HK.alias == areaCode -> {
                code = PhoneAreaCode.HK
            }

            PhoneAreaCode.MACAO.alias == areaCode -> {
                code = PhoneAreaCode.MACAO
            }

            PhoneAreaCode.TAIWAN.alias == areaCode -> {
                code = PhoneAreaCode.TAIWAN
            }
        }
        doRequestVerifyPhone(code, phoneNum)
    }

    private fun sendSms() {
        val areaCode = smsLoginBinding.libLoginModelPhoneArea.text.toString()
        val phoneNum = smsLoginBinding.libLoginModelPhone.text.toString()
        // 计时器,请在请求发送成功后调用
        doRequestSmsCode(areaCode, phoneNum)
    }

    override fun onKeyBoard() {
    }

    override fun getAPI1Params() {
        val scene = geetestUtils.geettestType?.code
        if (null != scene) {
            doRequestGeetestParams(scene)
        }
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
                sendSms()
            }

            SmsCode.PASSWORD_LOGIN.code -> {
                validateTwice2PasswordLoginRequest = GeettestParams(
                    CommonConstant.GeettestValue.DEVICE_TYPE,
                    challenge,
                    CommonConstant.GeettestValue.REQUEST_TYPE,
                    scene,
                    seccode,
                    validate
                )
                dealPasswordLogin()
            }

            else -> {
            }
        }
    }

    override fun requestLogic2PassGeettest() {
        sendSms()
    }


    /**
     * 如果用户进入当前页面发现还不能点击，则执行
     */
    private fun resumeGetBtnStatus() {
        smsLoginBinding.libLoginModelPhoneSend.text = "获取验证码"
        LoginHelper.setCountdownCallback(object : CountdownCallback {
            override fun countTime(time: Long) {
                smsLoginBinding.libLoginModelPhoneSend.setBackgroundResource(R.drawable.lib_login_gray_commit)
                smsLoginBinding.libLoginModelPhoneSend.text = String.format("%s秒后获取", time.toString())
            }

            override fun countTimeFinish() {
                val isPhoneNumValid = isPhoneNumValid(smsLoginBinding.libLoginModelPhoneArea.text.toString(), smsLoginBinding.libLoginModelPhone.text.toString())
                if (isPhoneNumValid) {
                    smsLoginBinding.libLoginModelPhoneSend.setBackgroundResource(R.drawable.lib_login_green_commit)
                }
                smsLoginBinding.libLoginModelPhoneSend.text = "获取验证码"
            }
        })
    }


    /**
     * 将EditText输入内容限制为13位并且格式为344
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
        val filter = InputFilter { source, _, _, _, _, _ ->
            if (source == " ") {
                ""
            } else {
                null
            }
        }
        editText.filters = arrayOf(filter)
        (editText as PhoneNumberEditText).setIsChinaPhoneType(false)
    }

    override fun onResume() {
        super.onResume()
        Handler(Looper.getMainLooper()).postDelayed({ isAllowKey = true }, 500)
        focusLogin()
        resumeGetBtnStatus()
    }

    private fun focusLogin() {
        Handler(Looper.getMainLooper()).postDelayed({
            if (smsLoginBinding.libLoginModelPhone.isShown) {
                smsLoginBinding.libLoginModelPhone.requestFocus()
                showSoftInput(smsLoginBinding.libLoginModelPhone)
            } else if (passwordLoginBinding.libLoginModelPasswordEditorPhone.isShown) {
                passwordLoginBinding.libLoginModelPasswordEditorPhone.requestFocus()
                showSoftInput(passwordLoginBinding.libLoginModelPasswordEditorPhone)
            }
        }, 500)
    }

    private fun showSoftInput(editText: EditText) {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(editText, InputMethodManager.SHOW_IMPLICIT)
        editText.setSelection(editText.text.length)
    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            EventBus.getDefault().post(LoginResultEvent(1, CommonConstant.LoginType.OTHER, null))
        }
        return super.onKeyDown(keyCode, event)
    }
}