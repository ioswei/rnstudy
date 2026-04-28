package com.sisyphe.login

import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.InputFilter
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.authorization.PhoneAreaCode
import com.sisyphe.authorization.SmsCode
import com.sisyphe.authorization.api.IGeettestApi
import com.sisyphe.authorization.impl.GeettestApiImpl
import com.sisyphe.authorization.retrofit.AuthorizationViewModel
import com.sisyphe.authorization.retrofit.request.CheckPhoneFormatRequest
import com.sisyphe.authorization.retrofit.request.GeettestParams
import com.sisyphe.authorization.retrofit.request.SendMessageRequest
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibLoginActivityForgetPasswordBinding
import com.sisyphe.framework.utils.SoftKeyBoardListener
import com.sisyphe.login.adapter.LoginAreaCodeAdapter
import com.sisyphe.login.event.ForgetSetupSuccessEvent
import com.sisyphe.login.util.GeetestUtils
import com.sisyphe.login.util.PhoneNumUtils
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.login.widget.AreaCodeSlidDialogFragment
import com.sisyphe.login.widget.PhoneNumberEditText
import com.sisyphe.toolkit.CommonConstant
import com.troy.Trojan
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import org.json.JSONObject

/**
 * 忘记密码/重置密码（密码登录需要）
 */
@Route(path = LoginRouter.forgetPassword, name = "忘记密码/重置密码（密码登录需要）")
class ForgetPasswordActivity : AppCompatActivity(), GeetestUtils.GeettestAPIListener, GeetestUtils.SimpleRequest2PassGeettestListener, IGeettestApi by GeettestApiImpl() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private val viewModel: AuthorizationViewModel by viewModels()

    private lateinit var binding: LibLoginActivityForgetPasswordBinding

    private var isAllowRun = false

    private val geetestUtils by lazy { GeetestUtils() }

    /**
     * 用于极验API2的参数封装
     */
    private var validateTwiceRequest: GeettestParams? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibLoginActivityForgetPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)
        EventBus.getDefault().register(this)
        ARouter.getInstance().inject(this)
        geetestUtils.geetestInit(this, this)

        initView()

        focusPhoneNumberEdit()

    }

    private fun focusPhoneNumberEdit() {
        binding.libLoginForgetPasswordPhoneNum.postDelayed({
            binding.libLoginForgetPasswordPhoneNum.requestFocus()
            showSoftInput(binding.libLoginForgetPasswordPhoneNum)
        }, 300)
    }

    private fun showSoftInput(editText: EditText) {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(editText, InputMethodManager.SHOW_IMPLICIT)
        editText.setSelection(editText.text.length)
    }

    override fun onResume() {
        super.onResume()
        resumeGetBtnStatus()
    }


    /**
     * 如果用户进入当前页面发现还不能点击，则执行
     */
    private fun resumeGetBtnStatus() {
        binding.libLoginForgetPasswordCommit.text = "获取验证码"
        LoginHelper.setCountdownCallback(object : LoginHelper.CountdownCallback {
            override fun countTime(time: Long) {
                binding.libLoginForgetPasswordCommit.setBackgroundResource(R.drawable.lib_login_gray_commit)
                binding.libLoginForgetPasswordCommit.text = String.format("%s秒后获取", time.toString())
            }

            override fun countTimeFinish() {
                val isValid = isPhoneNumValid(binding.libLoginForgetPasswordPhoneArea.text.toString(), binding.libLoginForgetPasswordPhoneNum.text.toString())
                if (isValid) {
                    binding.libLoginForgetPasswordCommit.setBackgroundResource(R.drawable.lib_login_green_commit)
                }
                binding.libLoginForgetPasswordCommit.text = "获取验证码"
            }
        })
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

    override fun onDestroy() {
        super.onDestroy()
        EventBus.getDefault().unregister(this)
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(any: Any) {
        when (any) {
            is ForgetSetupSuccessEvent -> {
                finish()
            }
        }
    }

    private fun initView() {
        verificationForget(binding.libLoginForgetPasswordPhoneNum, binding.libLoginForgetPasswordPhoneClear)

        setOnclickListener()
        setOnEditorActionListener()
    }

    private fun setOnclickListener() {
        binding.libLoginForgetPasswordTitleBack.setRepeatClickListener {
            finish()
        }

        binding.libLoginForgetPasswordPhoneArea.setRepeatClickListener {
            dealAreaCode(binding.libLoginForgetPasswordPhoneArea, binding.libLoginForgetPasswordPhoneNum)
        }

        binding.libLoginForgetPasswordPhoneClear.setRepeatClickListener {
            binding.libLoginForgetPasswordPhoneNum.setText("")
        }

        binding.libLoginForgetPasswordPhoneNum.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.libLoginForgetPasswordPhoneEditorLine.setColor(color = Color.parseColor("#046626"))
            } else {
                binding.libLoginForgetPasswordPhoneEditorLine.setColor(color = Color.parseColor("#FFF0F0F0"), animated = false)
            }
        }

        binding.libLoginForgetPasswordCommit.setRepeatClickListener {
            if (!LoginHelper.getCanClickGetSmsBtn()) {
                return@setRepeatClickListener
            }

            val areaCode = binding.libLoginForgetPasswordPhoneArea.text.toString()
            val phoneNum = binding.libLoginForgetPasswordPhoneNum.text.toString()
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
    }

    private fun setOnEditorActionListener() {
        SoftKeyBoardListener.setListener(this, object : SoftKeyBoardListener.OnSoftKeyBoardChangeListener {
            override fun keyBoardShow(height: Int) {

            }

            override fun keyBoardHide(height: Int) {
                if (height > 0) {
                    if (binding.libLoginForgetPasswordPhoneNum.isFocused) {
                        binding.libLoginForgetPasswordPhoneNum.clearFocus()
                    }
                }
            }
        })
    }

    /**
     * 区号
     */
    private fun dealAreaCode(areaView: TextView, phoneView: EditText) {
        AreaCodeSlidDialogFragment(areaView.text.toString(),
            object : AreaCodeSlidDialogFragment.OnClickListener {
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

    /**
     * 验证码重置密码
     */
    private fun verificationForget(phoneNum: EditText, clearView: ImageView) {
        formatEditTextInhibitInput(phoneNum)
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

                binding.libLoginForgetPasswordPhoneEditorLine.setColor(color = Color.parseColor("#046626"))

                binding.libLoginForgetPasswordErrorView.apply {
                    text = ""
                    visibility = View.GONE
                }

                //区号是+86时，手机号11位才可点击按钮
                val phoneNum = s.toString().replace(" ", "")
                var isValid = phoneNum.isNotEmpty()
                val areaCode = binding.libLoginForgetPasswordPhoneArea.text.toString().trim()
                isValid = if (PhoneAreaCode.MAINLAND.alias == areaCode) {
                    isValid && phoneNum.length == 11
                } else {
                    isValid && phoneNum.length >= 5
                }
                if (isValid) {
                    if (LoginHelper.getCanClickGetSmsBtn()) {
                        binding.libLoginForgetPasswordCommit.setBackgroundResource(R.drawable.lib_login_green_commit)
                    }
                    binding.libLoginForgetPasswordCommit.isEnabled = true
                } else {
                    binding.libLoginForgetPasswordCommit.setBackgroundResource(R.drawable.lib_login_gray_commit)
                    binding.libLoginForgetPasswordCommit.isEnabled = false
                }
            }
        })
    }

    /**
     * 请求绑定手机验证码
     */
    private fun doRequestSmsCode(areaCode: String, phoneNum: String) {
        PhoneNumUtils.trimPhoneNum(phoneNum)?.let {
            PhoneNumUtils.areaCode2Enum(areaCode)?.let { it1 ->
                viewModel.sendMessage(
                    SendMessageRequest(
                        codeType = SmsCode.FORGET_PASSWORD.code,
                        phoneAreaCode = it1.code,
                        phone = it,
                        validateTwiceRequest = validateTwiceRequest
                    )
                ).observe(this) { response ->
                    response.response?.let {
                        LoginHelper.startCountDown()
                        ARouter.getInstance().build(LoginRouter.smsCode)
                            .withString(CommonConstant.BundleKey.LOGIN_AREA_CODE, areaCode)
                            .withString(CommonConstant.BundleKey.LOGIN_PHONE_NUMBER, phoneNum)
                            .withSerializable(CommonConstant.BundleKey.SCENE, SmsCodeActivity.Scene.FORGET_PASSWORD)
                            .navigation()
                    } ?: response.errorResponse?.let {
                        binding.libLoginForgetPasswordErrorView.apply {
                            text = String.format("%s", it.errorMessage)
                            visibility = View.VISIBLE
                        }
                        binding.libLoginForgetPasswordPhoneEditorLine.setColor(color = Color.parseColor("#F43434"), animated = false)
                    }
                }
            }
        }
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
     * 禁止 EditText 输入空格
     */
    private fun setEditTextInhibitInputSpace(editText: EditText) {
        val filter = InputFilter { source, _, _, _, _, _ -> if (source == " ") "" else null }
        editText.filters = arrayOf(filter)
        (editText as PhoneNumberEditText).setIsChinaPhoneType(false)
    }

    /**
     * 请求极验参数
     */
    private fun doRequestGeetestParams() {
        geettestParams(
            CommonConstant.GeettestValue.DEVICE_TYPE, CommonConstant.GeettestValue.REQUEST_TYPE, SmsCode.FORGET_PASSWORD.code,
            success = {
                val jsonStr: String = Json.encodeToString(it)
                trojan.warn("Geettest api1 params:$jsonStr")
                JSONObject(jsonStr).apply {
                    geetestUtils.gt3ConfigBean?.api1Json = this
                    geetestUtils.gt3GeetestUtils?.getGeetest()
                }

            },
            failure = { _, msg ->
                Toast.makeText(this.applicationContext, msg, Toast.LENGTH_SHORT).show()
                geetestUtils.gt3GeetestUtils?.showFailedDialog()
            })

    }

    private fun doRequestVerifyPhone(areaCode: PhoneAreaCode, phoneNum: String) {
        viewModel.checkPhoneFormat(CheckPhoneFormatRequest(phoneAreaCode = areaCode.code, phone = phoneNum.replace(" ", ""))).observe(this) { response ->
            response.response?.let {
                geetestUtils.setDealType(SmsCode.FORGET_PASSWORD)
                GeetestUtils.requestGeetestShow(geetestUtils, this)
            } ?: response.errorResponse?.let {
                binding.libLoginForgetPasswordErrorView.apply {
                    text = String.format("%s", it.errorMessage)
                    visibility = View.VISIBLE
                }
                binding.libLoginForgetPasswordPhoneEditorLine.setColor(color = Color.parseColor("#F43434"), animated = false)
            }
        }
    }

    private fun sendSms() {
        doRequestSmsCode(binding.libLoginForgetPasswordPhoneArea.text.toString(), binding.libLoginForgetPasswordPhoneNum.text.toString())
    }

    override fun getAPI1Params() {
        doRequestGeetestParams()
    }

    override fun getAPI2Params(challenge: String, seccode: String, validate: String) {
        validateTwiceRequest = GeettestParams(
            CommonConstant.GeettestValue.DEVICE_TYPE,
            challenge,
            CommonConstant.GeettestValue.REQUEST_TYPE,
            SmsCode.FORGET_PASSWORD.code,
            seccode,
            validate
        )
        sendSms()
    }

    override fun requestLogic2PassGeettest() {
        sendSms()
    }
}