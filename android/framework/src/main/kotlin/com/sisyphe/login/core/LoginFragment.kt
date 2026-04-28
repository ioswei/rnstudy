package com.sisyphe.login.core

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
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
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.PopupWindow
import android.widget.TextView
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.statusBarHeight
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
import com.sisyphe.authorization.retrofit.request.MessageLoginRequest
import com.sisyphe.authorization.retrofit.request.SendMessageRequest
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibLoginFragmentLoginBinding
import com.sisyphe.framework.databinding.LibLoginFragmentLoginModelPasswordBinding
import com.sisyphe.framework.databinding.LibLoginFragmentLoginModelPhoneBinding
import com.sisyphe.framework.databinding.LibLoginFragmentLoginPastePopupBinding
import com.sisyphe.framework.databinding.LibLoginFragmentLoginThirdBinding
import com.sisyphe.login.LoginRouter
import com.sisyphe.login.adapter.LoginAreaCodeAdapter
import com.sisyphe.login.event.LoginBindPhoneEvent
import com.sisyphe.login.event.LoginInfoEvent
import com.sisyphe.login.event.LoginResultEvent
import com.sisyphe.login.util.GeetestUtils
import com.sisyphe.login.util.PhoneNumUtils
import com.sisyphe.login.util.SmsCountDownTimer
import com.sisyphe.login.util.SoftKeyBoardUtils
import com.sisyphe.login.util.getUserPrivacy
import com.sisyphe.login.util.getUserProtocol
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.login.widget.AreaCodeSlidDialogFragment
import com.sisyphe.toolkit.CommonConstant
import com.poseidon.Poseidon
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import com.sisyphe.ui.OneKeyLoginUtils
import com.sisyphe.ui.ThirdPartEvent
import com.sisyphe.ui.ThirdPartUtils
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import org.json.JSONObject

/**
 * 登录页碎片
 */
internal class LoginFragment : Fragment(), View.OnClickListener, SmsCountDownTimer.CountDownTimerCallback,
    GeetestUtils.GeettestAPIListener,
    GeetestUtils.SimpleRequest2PassGeettestListener,
    ILoginApi by LoginApiImpl(), IGeettestApi by GeettestApiImpl() {

    private val viewModel: AuthorizationViewModel by viewModels()

    private var mainBinding: LibLoginFragmentLoginBinding? = null
    private var modelPhoneBinding: LibLoginFragmentLoginModelPhoneBinding? = null
    private var modelPasswordBinding: LibLoginFragmentLoginModelPasswordBinding? = null
    private var modelThirdBinding: LibLoginFragmentLoginThirdBinding? = null
    private var modelPopupBinding: LibLoginFragmentLoginPastePopupBinding? = null
    private var isAllowRun = false//防止溢栈
    private var countDownTimer: SmsCountDownTimer? = null
    private var currentCountDownTimerView: TextView? = null

    private val SMS_CODE_NORMAL = "0"//默认：发送验证码要重置为0
    private val SMS_CODE_ERROR = "1"//验证码输入错误，提示错误，防止被倒计时覆盖提示信息

    private var isAllowKey = false

    private var geetestUtils: GeetestUtils? = null

    //登录模式：0：验证码登录模式，1：短信验证，2：密码登录模式
    private var loginModel: Int = 0

    //用于极验API2的参数封装
    private var validateTwice2SmsLoginRequest: GeettestParams? = null
    private var validateTwice2PasswordLoginRequest: GeettestParams? = null

    /**
     * 是否处理第一次注册登录编辑用户信息
     * 待用户中心确认接口修改即可放开该项功能（2022.04.11）
     */
    private val isDealUserInfoEditor = true

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        mainBinding = LibLoginFragmentLoginBinding.inflate(inflater, container, false)
        val rootView = mainBinding?.root
        if (null != rootView) {
            modelPhoneBinding = LibLoginFragmentLoginModelPhoneBinding.bind(rootView)
            modelPasswordBinding = LibLoginFragmentLoginModelPasswordBinding.bind(rootView)
            modelThirdBinding = LibLoginFragmentLoginThirdBinding.bind(rootView)
            modelPopupBinding = LibLoginFragmentLoginPastePopupBinding.inflate(layoutInflater)
        }

        mainBinding?.libFrameworkFragmentLoginClose?.apply {
            layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                setMargins(0, statusBarHeight() + 10.roundPx(), 0, 0)
            }
        }
        return rootView
    }

    private val imei by lazy {
        Settings.Secure.getString(context?.contentResolver, Settings.Secure.ANDROID_ID) ?: ""
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        EventBus.getDefault().register(this)

        iniVerificationView()
        initSmsView()
        initPasteView()
        initThirdView()
        setClickListener()

        val phoneNum = modelPhoneBinding?.libLoginModelPhone?.text?.toString()?.trim()
        if ("" == phoneNum) {
            modelPhoneBinding?.libLoginModelPhoneSend?.setBackgroundResource(R.drawable.lib_login_gray_commit)
            modelPhoneBinding?.libLoginModelPhoneSend?.isEnabled = false
        } else {
            if (true == modelPhoneBinding?.libLoginModelPhoneCheckBox?.isChecked) {
                modelPhoneBinding?.libLoginModelPhoneSend?.setBackgroundResource(R.drawable.lib_login_green_commit)
                modelPhoneBinding?.libLoginModelPhoneSend?.isEnabled = true
            } else {
                modelPhoneBinding?.libLoginModelPhoneSend?.setBackgroundResource(R.drawable.lib_login_gray_commit)
                modelPhoneBinding?.libLoginModelPhoneSend?.isEnabled = false
            }
        }
    }

    override fun onResume() {
        super.onResume()
        Handler().postDelayed({ isAllowKey = true }, 500)
    }

    override fun onDestroy() {
        super.onDestroy()

        EventBus.getDefault().unregister(this)
    }

    /**
     * 初始化极体验（在每次请求时初始化，防止业务类型混乱）
     */
    private fun geettestUtilsInit() {
        geetestUtils = GeetestUtils()
        context?.let { mContext -> geetestUtils?.geetestInit(mContext, this) }
    }

    private fun setClickListener() {
        modelPhoneBinding?.libLoginModelPhoneArea?.setRepeatClickListener(this)
        modelPasswordBinding?.libLoginModelPasswordPhoneArea?.setRepeatClickListener(this)

        modelPhoneBinding?.libLoginModelPhoneClear?.setRepeatClickListener(this)
        modelPasswordBinding?.libLoginModelPasswordEditorPhoneClear?.setRepeatClickListener(this)

        modelPhoneBinding?.libLoginModelPhoneSend?.setRepeatClickListener(this)
        modelPasswordBinding?.libLoginModelPasswordCommit?.setRepeatClickListener(this)

        modelPasswordBinding?.libLoginModelPasswordPwdEditorShow?.setRepeatClickListener(this)

        modelThirdBinding?.libLoginFragmentBottomThirdWechat?.setRepeatClickListener(this)
        modelThirdBinding?.libLoginFragmentBottomThirdPhone?.setRepeatClickListener(this)


        modelPhoneBinding?.libLoginModelPhoneCheckBox?.setOnCheckedChangeListener { _, isChecked ->
            val phone = modelPhoneBinding?.libLoginModelPhone?.text?.toString()?.trim()
            if (isChecked) {
                if (true == phone?.isNotEmpty()) {
                    modelPhoneBinding?.libLoginModelPhoneSend?.setBackgroundResource(R.drawable.lib_login_green_commit)
                    modelPhoneBinding?.libLoginModelPhoneSend?.isEnabled = true
                }
            } else {
                modelPhoneBinding?.libLoginModelPhoneSend?.setBackgroundResource(R.drawable.lib_login_gray_commit)
                modelPhoneBinding?.libLoginModelPhoneSend?.isEnabled = false
            }
        }

        modelPasswordBinding?.libLoginModelPasswordCheckBox?.setOnCheckedChangeListener { _, isChecked ->
            val phone =
                modelPasswordBinding?.libLoginModelPasswordEditorPhone?.text?.toString()?.trim()
            val password =
                modelPasswordBinding?.libLoginModelPasswordPwdEditor?.text?.toString()?.trim()
            if (isChecked) {
                if (true == phone?.isNotEmpty() && true == password?.isNotEmpty()) {
                    modelPasswordBinding?.libLoginModelPasswordCommit?.setBackgroundResource(R.drawable.lib_login_green_commit)
                    modelPasswordBinding?.libLoginModelPasswordCommit?.isEnabled = true
                }
            } else {
                modelPasswordBinding?.libLoginModelPasswordCommit?.setBackgroundResource(R.drawable.lib_login_gray_commit)
                modelPasswordBinding?.libLoginModelPasswordCommit?.isEnabled = false
            }
        }
    }

    //初始化手机校验码登录
    private fun iniVerificationView() {
        echoPhone(
            modelPhoneBinding?.libLoginModelPhoneArea,
            modelPhoneBinding?.libLoginModelPhone,
            modelPhoneBinding?.libLoginModelPhoneClear,
            modelPhoneBinding?.libLoginModelPhoneSend
        )

        verificationLogin(
            modelPhoneBinding?.libLoginModelPhone,
            modelPhoneBinding?.libLoginModelPhoneClear,
            modelPhoneBinding?.libLoginModelPhoneSend
        )
        dealAgreement()
    }

    private fun initSmsView() {
//        modelSmsBinding?.libLoginModelSmsVerificationSms?.setEditorBackground(R.drawable.lib_login_sms_editor_selector)

        smsListener()
    }

    private fun initPasteView() {
        val popupPaste = PopupWindow(modelPopupBinding?.root, 80.roundPx(), 40.roundPx(), true)
        popupPaste.isOutsideTouchable = true

//        modelPopupBinding?.root?.let { mView ->
//            modelSmsBinding?.libLoginModelSmsVerificationSms?.setPasteBox(popupPaste, mView)
//        }
    }

    //初始化其他登录
    private fun initThirdView() {
        OneKeyLoginUtils.isPreGetTokenResult {
            if (it) {
                modelThirdBinding?.libLoginFragmentBottomThirdPhone?.visibility = View.VISIBLE
            } else {
                modelThirdBinding?.libLoginFragmentBottomThirdPhone?.visibility = View.GONE
            }
        }
    }

    private fun echoPhone(areaView: TextView?, phoneView: EditText?, clearView: ImageView?, commitView: Button?) {
        val areaCode = Poseidon.getString(CommonConstant.SpKey.LOGIN_AREA_CODE, "+86")
        val phoneNum = Poseidon.getString(CommonConstant.SpKey.LOGIN_PHONE, "")

        areaView?.text = areaCode
        phoneView?.setText(phoneNum)

        if (phoneView?.text.toString().trim().isNotEmpty() && commitView?.id == R.id.lib_login_model_password_commit) {
            clearView?.visibility = View.VISIBLE
            if (modelPasswordBinding?.libLoginModelPasswordPwdEditor?.text.toString().length >= 6) {
                commitView.setBackgroundResource(R.drawable.lib_login_green_commit)
                commitView.isEnabled = true
            }
        } else if (phoneView?.text.toString().trim().isNotEmpty()) {
            commitView?.setBackgroundResource(R.drawable.lib_login_green_commit)
            clearView?.visibility = View.VISIBLE
            commitView?.isEnabled = true
        }
    }

    /**
     * 登录失败提示
     */
    private fun passwordErrorNotify(isErrorShow: Boolean) {
        if (isErrorShow) {
            modelPasswordBinding?.libLoginModelPasswordEditorLine?.setBackgroundColor(Color.parseColor("#FFFF0000"))
        } else {
            modelPasswordBinding?.libLoginModelPasswordEditorLine?.setBackgroundColor(Color.parseColor("#FFDFDFDF"))
        }
    }

    //登录处理协议
    private fun dealAgreement() {
        val agreementText = "未注册的手机号验证通过后将自动为你注册，我已阅读并同意" + "《用户协议》" + "和" + "《隐私政策》"
        val spannableString = SpannableString(agreementText)
        spannableString.setSpan(
            ForegroundColorSpan(Color.parseColor("#FF999999")),
            0,
            27,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        spannableString.setSpan(
            ForegroundColorSpan(Color.parseColor("#FF046626")),
            27,
            33,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        spannableString.setSpan(
            ForegroundColorSpan(Color.parseColor("#FF999999")),
            33,
            33,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        spannableString.setSpan(
            ForegroundColorSpan(Color.parseColor("#FF046626")),
            34,
            40,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        spannableString.setSpan(object : ClickableSpan() {
            override fun onClick(widget: View) {
                // 用户协议(WebsiteActivity)
                ARouter.getInstance().build(LoginRouter.agreement)
                    .withString(CommonConstant.BundleKey.TITLE, "西西弗APP用户协议")
                    .withString(CommonConstant.BundleKey.TURN_URL, context?.getUserProtocol())
                    .navigation()
            }

            override fun updateDrawState(ds: TextPaint) {
                ds.isUnderlineText = false
            }

        }, 27, 33, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

        spannableString.setSpan(object : ClickableSpan() {
            override fun onClick(widget: View) {
                // 用户隐私(WebsiteActivity)
                ARouter.getInstance().build(LoginRouter.agreement)
                    .withString(CommonConstant.BundleKey.TITLE, "西西弗APP隐私政策")
                    .withString(CommonConstant.BundleKey.TURN_URL, context?.getUserPrivacy())
                    .navigation()
            }

            override fun updateDrawState(ds: TextPaint) {
                ds.isUnderlineText = false
            }
        }, 34, 40, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        modelPhoneBinding?.libLoginModelPhoneAgreement?.text = spannableString
        modelPhoneBinding?.libLoginModelPhoneAgreement?.movementMethod =
            LinkMovementMethod.getInstance()

        modelPasswordBinding?.libLoginModelPasswordAgreement?.text = spannableString
        modelPasswordBinding?.libLoginModelPasswordAgreement?.movementMethod =
            LinkMovementMethod.getInstance()
    }

    //验证码登录注册
    private fun verificationLogin(phoneNum: EditText?, clearView: ImageView?, commitView: Button?) {
        phoneNum?.let { setEditTextInhibitInputSpace(it) }
        phoneNum?.addTextChangedListener(object : TextWatcher {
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
                    clearView?.visibility = View.VISIBLE
                } else {
                    clearView?.visibility = View.GONE
                }

                if (s.trim()
                        .isNotEmpty() && true == modelPhoneBinding?.libLoginModelPhoneCheckBox?.isChecked
                ) {
                    commitView?.setBackgroundResource(R.drawable.lib_login_green_commit)
                    commitView?.isEnabled = true
                } else {
                    commitView?.setBackgroundResource(R.drawable.lib_login_gray_commit)
                    commitView?.isEnabled = false
                }
            }
        })
    }

    //密码登录注册
    private fun verificationPassword(phoneNum: EditText?, clearView: ImageView?, commitView: Button?, passwordView: EditText?) {
        phoneNum?.let { setEditTextInhibitInputSpace(it) }
        phoneNum?.addTextChangedListener(object : TextWatcher {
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
                passwordErrorNotify(false)
                if (s.trim().isNotEmpty()) {
                    clearView?.visibility = View.VISIBLE
                } else {
                    clearView?.visibility = View.GONE
                }
                if (passwordView == null) {
                    return
                }
                if (passwordView.text.length in 6..24 && s.trim()
                        .isNotEmpty() && true == modelPasswordBinding?.libLoginModelPasswordCheckBox?.isChecked
                ) {
                    commitView?.setBackgroundResource(R.drawable.lib_login_green_commit)
                    commitView?.isEnabled = true
                } else {
                    commitView?.setBackgroundResource(R.drawable.lib_login_gray_commit)
                    commitView?.isEnabled = false
                }
            }
        })

        passwordView?.addTextChangedListener(object : TextWatcher {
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
                passwordErrorNotify(false)
                if (phoneNum == null) {
                    return
                }
                if (s.length in 6..24 && phoneNum.text.trim().isNotEmpty() && true == modelPasswordBinding?.libLoginModelPasswordCheckBox?.isChecked) {
                    commitView?.setBackgroundResource(R.drawable.lib_login_green_commit)
                    commitView?.isEnabled = true
                } else {
                    commitView?.setBackgroundResource(R.drawable.lib_login_gray_commit)
                    commitView?.isEnabled = false
                }
            }
        })
    }

    //区号
    private fun dealAreaCode(areaView: TextView, phoneView: EditText) {
        activity?.supportFragmentManager?.let { manager ->
            AreaCodeSlidDialogFragment(
                areaView.text.toString(),
                object : AreaCodeSlidDialogFragment.OnClickListener {
                    override fun onConfirm(areaCode: LoginAreaCodeAdapter.AreaCode?) {
                        val originalAreaCode = areaView.text.toString()
                        val areaCodeVal = areaCode?.getAreaVal()
                        if (originalAreaCode.trim() != areaCodeVal?.trim()) {
                            phoneView.setText("")
                        }
                        areaView.text = if ("+86" == areaCodeVal) "$areaCodeVal  " else areaCodeVal
                    }

                    override fun onCancel() {}
                }).show(
                manager, null
            )
        }
    }

    // 短信验证码输入监听
    private fun smsListener() {
//        modelSmsBinding?.libLoginModelSmsVerificationSms?.setOnLongClickListener {
//            if (context?.applicationContext != null) {
//                Toast.makeText(context?.applicationContext, "剪切板调用", Toast.LENGTH_SHORT).show()
//            }
//            true
//        }

//        modelSmsBinding?.libLoginModelSmsVerificationSms?.listener = { smsCode, isFinish ->
//            if (!isFinish && smsCode.length >= 5) {
//                modelSmsBinding?.libLoginModelSmsVerificationSms?.tag = SMS_CODE_NORMAL
//                modelSmsBinding?.libLoginModelSmsVerificationSms?.setEditorBackground(R.drawable.lib_login_sms_editor_selector)
//                modelSmsBinding?.libLoginModelSmsNotify?.text = "输入6位验证码"
//                modelSmsBinding?.libLoginModelSmsNotify?.setTextColor(Color.parseColor("#FF333333"))
//            }
//
//            // 监听输入的验证码
//            if (isFinish) {
//                // 验证码输入结束，校验短信验证码
//                val areaCode = modelPhoneBinding?.libLoginModelPhoneArea?.text.toString()
//                val phoneNum = modelPhoneBinding?.libLoginModelPhone?.text.toString()
//                doSmsCodeLogin(areaCode, phoneNum, smsCode)
//            }
//        }
    }

    //请求极验参数
    private fun doRequestGeettestParams(scene: String) {
        geettestParams(CommonConstant.GeettestValue.DEVICE_TYPE,
            CommonConstant.GeettestValue.REQUEST_TYPE,
            scene,
            success = {
                val jsonStr: String = Json.encodeToString(it)
                JSONObject(jsonStr).apply {
                    geetestUtils?.gt3ConfigBean?.api1Json = this
                    geetestUtils?.gt3GeetestUtils?.getGeetest()
                }

            },
            failure = { _, msg ->
                if (context?.applicationContext != null) {
                    Toast.makeText(context?.applicationContext, msg, Toast.LENGTH_SHORT).show()
                }
                geetestUtils?.gt3GeetestUtils?.showFailedDialog()
            })

    }

    /**
     * 请求免密登录（短信登录）验证码
     */
    private fun doRequestSmsCode(areaCode: String, phoneNum: String, isAgain: Boolean) {
//        modelSmsBinding?.libLoginModelSmsVerificationSms?.tag = SMS_CODE_NORMAL
        PhoneNumUtils.trimPhoneNum(phoneNum)?.let { phone ->
            PhoneNumUtils.areaCode2Enum(areaCode)?.let { area ->
                viewModel.sendMessage(
                    SendMessageRequest(
                        codeType = SmsCode.LOGIN.code,
                        phoneAreaCode = area.code,
                        phone = phone,
                        validateTwiceRequest = validateTwice2SmsLoginRequest
                    )
                ).observe(viewLifecycleOwner) { response ->
                    response.response?.let {
                        if (isAgain) {
                            countDownTimer?.startCountDownTimer()
                        } else {
                            countDownTimer = SmsCountDownTimer()
                            countDownTimer?.fastStartCountDownTimer(this)
                        }
                        //切换到短信验证码
                        modelShow(1)

//                        modelSmsBinding?.libLoginModelSmsVerificationSms?.setEditorBackground(R.drawable.lib_login_sms_editor_selector)
//                        modelSmsBinding?.libLoginModelSmsVerificationSms?.clear()
//                        modelSmsBinding?.libLoginModelSmsVerificationSms?.requestEditeFocus()
//                        modelSmsBinding?.libLoginModelSmsVerificationSms?.let { mView ->
//                            VerificationView.clearClipboard(mView)
//                        }
                        context?.toast("验证成功，验证码已发送")
                    } ?: response.errorResponse?.let {
                        context?.toast(it.errorMessage)
                    }
                }
            }
        }
    }

    /**
     * 请求免密登录（短信登录）验证码
     */
    private fun doRequestVerifyPhone(areaCode: PhoneAreaCode, phoneNum: String) {
        viewModel.checkPhoneFormat(CheckPhoneFormatRequest(phoneAreaCode = areaCode.code, phone = phoneNum)).observe(viewLifecycleOwner) { response ->
            response.response?.let {
                geetestUtils?.setDealType(SmsCode.LOGIN)
                geetestUtils?.let { GeetestUtils.requestGeetestShow(it, this) }
            } ?: response.errorResponse?.let {
                context?.toast(it.errorMessage)
            }
        }
    }

    /**
     * 验证码登录（通过短信验证码，注册并登录）
     */
    private fun doSmsCodeLogin(areaCode: String, phoneNum: String, verificationCode: String) {
        PhoneNumUtils.trimPhoneNum(phoneNum)?.let { phone ->
            PhoneNumUtils.areaCode2Enum(areaCode)?.let { area ->
                viewModel.messageLogin(MessageLoginRequest(phoneAreaCode = area.code, phone = phone, verificationCode = verificationCode)).observe(viewLifecycleOwner) { response ->
                    response.response?.let {
                        dealLoginResult(phoneNum, areaCode, CommonConstant.LoginType.SMS)
                    } ?: response.errorResponse?.let {
//                        modelSmsBinding?.libLoginModelSmsVerificationSms?.setEditorBackground(R.drawable.lib_login_sms_error_bg)
//                        modelSmsBinding?.libLoginModelSmsNotify?.text = it.errorMessage
//                        modelSmsBinding?.libLoginModelSmsNotify?.setTextColor(Color.parseColor("#FFFF0000"))
//                        modelSmsBinding?.libLoginModelSmsVerificationSms?.tag = SMS_CODE_ERROR
                        EventBus.getDefault().post(
                            LoginResultEvent(
                                -1,
                                CommonConstant.LoginType.SMS,
                                null
                            )
                        )
                    }
                }
            }
        }
    }

    //密码登录
    private fun doPwdLogin(phoneNum: String, areaCode: String, password: String, isNormalLogin: Boolean) {
        val validateTwice = if (isNormalLogin) {
            null
        } else {
            validateTwice2PasswordLoginRequest
        }
//        PhoneNumUtils.trimPhoneNum(phoneNum)?.let { phone ->
        phoneNum.let { phone ->
            PhoneNumUtils.areaCode2Enum(areaCode)?.let { area ->
                viewModel.passwordLogin(
                    com.sisyphe.authorization.retrofit.request.PasswordLoginRequest(
                        phoneAreaCode = area.code,
                        phone = phone,
                        plainTextPassword = password,
                        imei = imei,
                        validateTwiceRequest = validateTwice
                    )
                ).observe(viewLifecycleOwner) { response ->
                    response.response?.let {
                        dealLoginResult(phoneNum, areaCode, CommonConstant.LoginType.PWD)
                    } ?: response.errorResponse?.let {
                        val code = it.errorType
                        if (code == CommonConstant.LoginErrorCode.LOGIN_MORE_GEETTEST_ERROR) {
                            //3次密码错误将唤起极体验
                            geetestUtils?.setDealType(SmsCode.PASSWORD_LOGIN)
                            geetestUtils?.let { GeetestUtils.requestGeetestShow(it, this) }
                        } else {
                            context?.toast(it.errorMessage)
                            passwordErrorNotify(true)
                            EventBus.getDefault().post(LoginResultEvent(-1, CommonConstant.LoginType.PWD, null))
                        }
                    }
                }
            }
        }
    }

    //三方登录——微信
    private fun doOtherWXLogin() {
        context?.let {
            ThirdPartUtils.thirdPartLogin(failure = { _, msg ->
                if (context?.applicationContext != null) {
                    Toast.makeText(context?.applicationContext, msg, Toast.LENGTH_SHORT).show()
                }
                //登录结果会以EventBus方式回调
            })
        }
    }

    //处理登录结果
    private fun dealLoginResult(phoneNum: String, areaCode: String, loginType: Int) {
        val mContext = context
        if (null != mContext) {
            OneKeyLoginUtils.closeOneKeyDialog(mContext)
        }

        activity?.let { SoftKeyBoardUtils.hideSoftInput(it) }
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
                        finishPage()
                    } else {
                        //直接登录，跳转APP首页
                        jumpHomePage2CloseCurrent(loginType)
                    }
                },
                failure = { _, _ ->
                    //直接登录，跳转APP首页
                    jumpHomePage2CloseCurrent(loginType)
                })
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
                    //成功
                    Poseidon.putString(CommonConstant.SpKey.AUTHORIZATION, Authorization.token)
                    EventBus.getDefault().post(LoginResultEvent(0, CommonConstant.LoginType.THIRD_WX, null))
                    val mContext = context
                    if (null != mContext) {
                        OneKeyLoginUtils.closeOneKeyDialog(mContext)
                    }
                    finishPage()
                } else if (event.code == CommonConstant.LoginErrorCode.UN_BAND_PHONE_ERROR) {
                    // 绑定手机号码
                    ARouter.getInstance().build(LoginRouter.bindPhone)
                        .withString(CommonConstant.BundleKey.CODE, event.message)
                        .navigation()
                    //finishPage()
                }
            }

            is LoginBindPhoneEvent -> {
                dealLoginResult(event.phoneNum, event.areaCode, event.type)
            }
        }
    }

    /**
     * 跳转首页并关闭当前页
     */
    private fun jumpHomePage2CloseCurrent(loginType: Int) {
        //直接登录，跳转APP首页
        EventBus.getDefault().post(LoginResultEvent(0, loginType, null))
        finishPage()
    }

    //关闭当前Activity和Dialog页面
    private fun finishPage() {
        if (context is Activity) {
            activity?.finish()
        }
    }

    private fun resetSmsLogin() {
//        modelSmsBinding?.libLoginModelSmsTimer?.text = ""
//        modelSmsBinding?.libLoginModelSmsTimer?.setTextColor(Color.parseColor("#FF999999"))
    }

    private fun modelShow(showType: Int) {
        loginModel = showType
        val modelPhoneView = mainBinding?.libLoginFragmentLoginModelPhoneView?.root
        val modelPasswordView = mainBinding?.libLoginFragmentLoginModelPasswordView?.root
        when (showType) {
            0 -> {
                //手机发送验证码MODL
                modelPhoneView?.visibility = View.VISIBLE
                modelPasswordView?.visibility = View.GONE
            }

            1 -> {
                //短信验证MODEL
                modelPhoneView?.visibility = View.GONE
                modelPasswordView?.visibility = View.GONE
            }

            2 -> {
                //密码登录MODEL
                modelPhoneView?.visibility = View.GONE
                modelPasswordView?.visibility = View.VISIBLE
            }
        }

    }

    override fun onClick(v: View?) {
        when (v?.id) {
//            R.id.lib_login_title_back -> {
//                activity?.let { SoftKeyBoardUtils.hideSoftInput(it) }
//                if (modelTitleBinding?.libLoginTitlePassword?.visibility == View.GONE) {
//                    // 回到手机登录
//                    modelShow(0)
//
//                    resetSmsLogin()
//
//                    verificationLogin(
//                        modelPhoneBinding?.libLoginModelPhone,
//                        modelPhoneBinding?.libLoginModelPhoneClear,
//                        modelPhoneBinding?.libLoginModelPhoneSend
//                    )
//                } else {
//                    EventBus.getDefault().post(
//                        LoginResultEvent(
//                            1,
//                            CommonConstant.LoginType.OTHER,
//                            null
//                        )
//                    )
//                    activity?.finish()
//                }
//            }

            R.id.lib_login_model_phone_area -> {
                //验证码登录模块，选择区号
                modelPhoneBinding?.libLoginModelPhoneArea?.let { areaView ->
                    modelPhoneBinding?.libLoginModelPhone?.let { phoneView ->
                        dealAreaCode(
                            areaView = areaView,
                            phoneView = phoneView
                        )
                    }
                }
            }

            R.id.lib_login_model_phone_clear -> {//验证码登录模块，清除验证码手机号
                modelPhoneBinding?.libLoginModelPhone?.setText("")
            }

            R.id.lib_login_model_phone_send -> {
                // 验证码登录模块，发送验证码
                activity?.let { SoftKeyBoardUtils.hideSoftInput(it) }
                //解决bug,短信登录后还能微信登录，这里目的是发送验证码后不能够在选择微信
                mainBinding?.libLoginFragmentLoginThird?.visibility = View.INVISIBLE
                geettestAndSendSms()
            }

            R.id.lib_login_model_sms_timer -> {// 验证码登录模块，重新发送验证码
                geettestAndSendSms()
            }

            R.id.lib_login_model_password_phone_area -> {
                //密码登录模块，选择区号
                modelPasswordBinding?.libLoginModelPasswordPhoneArea?.let { areaView ->
                    modelPasswordBinding?.libLoginModelPasswordEditorPhone?.let { phoneView ->
                        dealAreaCode(
                            areaView = areaView,
                            phoneView = phoneView
                        )
                    }
                }
            }

            R.id.lib_login_model_password_editor_phone_clear -> {
                //密码登录模块，清除登录手机号
                modelPasswordBinding?.libLoginModelPasswordEditorPhone?.setText("")
            }

            R.id.lib_login_model_password_pwd_editor_show -> {
                //密码登录模块，显示和隐藏密码
                val isPwdShow: String =
                    modelPasswordBinding?.libLoginModelPasswordPwdEditorShow?.tag as String
                if ("0" == isPwdShow) {
                    modelPasswordBinding?.libLoginModelPasswordPwdEditorShow?.tag = "1"
                    modelPasswordBinding?.libLoginModelPasswordPwdEditor?.inputType =
                        InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                    modelPasswordBinding?.libLoginModelPasswordPwdEditor?.text?.length?.let {
                        modelPasswordBinding?.libLoginModelPasswordPwdEditor?.setSelection(
                            it
                        )
                    }
                    modelPasswordBinding?.libLoginModelPasswordPwdEditorShow?.setImageResource(R.drawable.lib_login_model_editor_password_show)
                } else {
                    modelPasswordBinding?.libLoginModelPasswordPwdEditorShow?.tag = "0"
                    modelPasswordBinding?.libLoginModelPasswordPwdEditor?.inputType =
                        InputType.TYPE_TEXT_VARIATION_PASSWORD or InputType.TYPE_CLASS_TEXT
                    modelPasswordBinding?.libLoginModelPasswordPwdEditor?.text?.length?.let {
                        modelPasswordBinding?.libLoginModelPasswordPwdEditor?.setSelection(
                            it
                        )
                    }
                    modelPasswordBinding?.libLoginModelPasswordPwdEditorShow?.setImageResource(R.drawable.lib_login_model_editor_password_hide)
                }
            }

            R.id.lib_login_model_password_commit -> {
                dealPasswordLogin(true)
            }

//            R.id.lib_login_model_password_forget -> {
//                // 忘记密码
//                startActivity(Intent(context, ForgetPasswordActivity::class.java))
//            }

            R.id.lib_login_fragment_bottom_third_wechat -> {
                // 调用微信登录
                if (isAllowThirdPartyLogin2Agreement()) {
                    doOtherWXLogin()
                } else {
                    context?.applicationContext?.toast("请同意服务条款")
                }
            }

            R.id.lib_login_fragment_bottom_third_phone -> {
                // 一键登录
                finishPage()
            }

//            R.id.lib_login_title_password -> {
//                // 切换到密码登录模式
//                modelShow(2)
//
//                modelTitleBinding?.libLoginTitlePassword?.visibility = View.GONE
//
//                echoPhone(
//                    modelPasswordBinding?.libLoginModelPasswordPhoneArea,
//                    modelPasswordBinding?.libLoginModelPasswordEditorPhone,
//                    modelPasswordBinding?.libLoginModelPasswordEditorPhoneClear,
//                    modelPasswordBinding?.libLoginModelPasswordCommit
//                )
//                resetSmsLogin()
//
//                verificationPassword(
//                    modelPasswordBinding?.libLoginModelPasswordEditorPhone,
//                    modelPasswordBinding?.libLoginModelPasswordEditorPhoneClear,
//                    modelPasswordBinding?.libLoginModelPasswordCommit,
//                    modelPasswordBinding?.libLoginModelPasswordPwdEditor
//                )
//                activity?.let { SoftKeyBoardUtils.hideSoftInput(it) }
//            }
        }
    }

    /**
     * 校验协议是否允许三方登录
     */
    private fun isAllowThirdPartyLogin2Agreement(): Boolean {
        //登录模式：0：验证码登录模式，1：短信验证，2：密码登录模式
        return when (loginModel) {
            0 -> {
                modelPhoneBinding?.libLoginModelPhoneCheckBox?.isChecked ?: false
            }

            2 -> {
                modelPasswordBinding?.libLoginModelPasswordCheckBox?.isChecked ?: false
            }

            else -> {
                false
            }
        }
    }

    /**
     * 处理密码登录
     */
    private fun dealPasswordLogin(isNormalLogin: Boolean) {
        geettestUtilsInit()
        val areaCode = modelPasswordBinding?.libLoginModelPasswordPhoneArea?.text.toString()
        val phoneNum =
            modelPasswordBinding?.libLoginModelPasswordEditorPhone?.text.toString()
        val password = modelPasswordBinding?.libLoginModelPasswordPwdEditor?.text.toString()

        Poseidon.putString(CommonConstant.SpKey.LOGIN_AREA_CODE, areaCode)
        Poseidon.putString(CommonConstant.SpKey.LOGIN_PHONE, phoneNum)

        doPwdLogin(phoneNum, areaCode, password, isNormalLogin)
    }

    //唤起极验，调用验证码
    private fun geettestAndSendSms() {
        geettestUtilsInit()
        val areaCode = modelPhoneBinding?.libLoginModelPhoneArea?.text.toString()
        val phoneNum = modelPhoneBinding?.libLoginModelPhone?.text.toString()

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

    @SuppressLint("SetTextI18n")
    private fun sendSms() {
        val areaCode = modelPhoneBinding?.libLoginModelPhoneArea?.text.toString()
        val phoneNum = modelPhoneBinding?.libLoginModelPhone?.text.toString()

//        modelSmsBinding?.libLoginModelSmsPhoneNum?.text = areaCode + phoneNum
//        currentCountDownTimerView = modelSmsBinding?.libLoginModelSmsTimer
        // 计时器,请在请求发送成功后调用
        doRequestSmsCode(areaCode, phoneNum, false)

//        modelSmsBinding?.libLoginModelSmsVerificationSms?.tag = SMS_CODE_NORMAL
//        modelSmsBinding?.libLoginModelSmsVerificationSms?.setEditorBackground(R.drawable.lib_login_sms_editor_selector)
//        modelSmsBinding?.libLoginModelSmsNotify?.text = "输入6位验证码"
//        modelSmsBinding?.libLoginModelSmsNotify?.setTextColor(Color.parseColor("#FF333333"))
    }

    override fun onKeyBoard() {
//        if (mainBinding?.libLoginFragmentLoginModelSmsView?.root?.visibility == View.VISIBLE) {
//            modelSmsBinding?.libLoginModelSmsVerificationSms?.showInputKeyboard()
//        }
    }

    override fun getAPI1Params() {
        val scene = geetestUtils?.geettestType?.code
        if (scene == null) {
        } else {
            doRequestGeettestParams(scene)
        }
    }

    override fun getAPI2Params(challenge: String, seccode: String, validate: String) {
        when (val scene = geetestUtils?.geettestType?.code) {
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
                dealPasswordLogin(false)
            }

            else -> {
            }
        }
    }

    override fun requestLogic2PassGeettest() {
        sendSms()
    }

    @SuppressLint("SetTextI18n")
    override fun onTick(second: Long) {
        val value: String = second.toString()
        currentCountDownTimerView?.text = value + "s后重新发送"
        currentCountDownTimerView?.setTextColor(Color.parseColor("#FF999999"))
        currentCountDownTimerView?.isEnabled = false

        modelPhoneBinding?.libLoginModelPhoneSend?.text = value + "s后重新发送"
        modelPhoneBinding?.libLoginModelPhoneSend?.setBackgroundResource(R.drawable.lib_login_gray_commit)
        modelPhoneBinding?.libLoginModelPhoneSend?.isEnabled = false
    }

    override fun onFinish() {
        currentCountDownTimerView?.text = "重发验证码"
        currentCountDownTimerView?.setTextColor(Color.parseColor("#FFD7A462"))
        currentCountDownTimerView?.isEnabled = true

        modelPhoneBinding?.libLoginModelPhoneSend?.text = "发送验证码"
        modelPhoneBinding?.libLoginModelPhoneSend?.setBackgroundResource(R.drawable.lib_login_green_commit)
        modelPhoneBinding?.libLoginModelPhoneSend?.isEnabled = true
    }

    override fun onDestroyView() {
        mainBinding = null
        modelPhoneBinding = null
        modelPasswordBinding = null
        modelThirdBinding = null
        modelPopupBinding = null
        super.onDestroyView()
    }

    // 禁止EditText输入空格
    private fun setEditTextInhibitInputSpace(editText: EditText) {
        val filter = InputFilter { source, _, _, _, _, _ -> if (source == " ") "" else null }
        editText.filters = arrayOf(filter)
    }
}