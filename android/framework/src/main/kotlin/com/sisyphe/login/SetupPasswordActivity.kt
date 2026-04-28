package com.sisyphe.login

import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.authorization.api.IGeettestApi
import com.sisyphe.authorization.impl.GeettestApiImpl
import com.sisyphe.authorization.retrofit.AuthorizationViewModel
import com.sisyphe.authorization.retrofit.request.ForgetPasswordRequest
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibLoginActivitySetupPasswordBinding
import com.sisyphe.framework.utils.SoftKeyBoardListener
import com.sisyphe.login.event.ForgetSetupSuccessEvent
import com.sisyphe.login.util.LoginInvalidInterceptor
import com.sisyphe.login.util.PhoneNumUtils
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.toast
import org.greenrobot.eventbus.EventBus

/**
 * 忘记密码/重置密码（密码登录需要）
 */
@Route(path = LoginRouter.setupPassword, name = "设置密码")
class SetupPasswordActivity : AppCompatActivity(), IGeettestApi by GeettestApiImpl() {

    @Autowired(name = CommonConstant.BundleKey.LOGIN_AREA_CODE)
    lateinit var areaCode: String

    @Autowired(name = CommonConstant.BundleKey.LOGIN_PHONE_NUMBER)
    lateinit var phoneNumber: String

    @Autowired(name = CommonConstant.BundleKey.SMS_CODE)
    lateinit var smsCode: String


    @Autowired(name = CommonConstant.BundleKey.SMS_CODE_TOKEN)
    lateinit var smsCodeToken: String


    private val viewModel: AuthorizationViewModel by viewModels()

    private lateinit var binding: LibLoginActivitySetupPasswordBinding

    private var isAllowRun = false//防止溢栈

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibLoginActivitySetupPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        systemBarAppearance {
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
            statusBarColor(android.graphics.Color.WHITE)
            navigationBarColor(android.graphics.Color.WHITE)
        }

        ARouter.getInstance().inject(this)

        initView()
    }

    private fun initView() {
        binding.libLoginSetupPasswordSuffix.text = String.format("\u0020%s\u0020%s", areaCode.replace("+", "0"), phoneNumber.splitWithBlank(areaCode = areaCode))
        verificationPassword(binding.libLoginPasswordEditor, binding.libLoginPasswordConfirmEditor)

        setOnclickListener()
        setOnEditorActionListener()

        focusPasswordEditor()
    }


    private fun focusPasswordEditor() {
        binding.libLoginPasswordEditor.postDelayed({
            binding.libLoginPasswordEditor.requestFocus()
            showSoftInput(binding.libLoginPasswordEditor)
        }, 150)
    }

    private fun showSoftInput(editText: EditText) {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(editText, InputMethodManager.SHOW_IMPLICIT)
        editText.setSelection(editText.text.length)
    }


    private fun setOnEditorActionListener(){
        SoftKeyBoardListener.setListener(this, object : SoftKeyBoardListener.OnSoftKeyBoardChangeListener {
            override fun keyBoardShow(height: Int) {

            }

            override fun keyBoardHide(height: Int) {
                if (height > 0) {
                    if (binding.libLoginPasswordConfirmEditor.isFocused) {
                        binding.libLoginPasswordConfirmEditor.clearFocus()
                    } else if (binding.libLoginPasswordEditor.isFocused) {
                        binding.libLoginPasswordEditor.clearFocus()
                    }
                }
            }
        })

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

    private fun setOnclickListener() {
        binding.libLoginForgetPasswordTitleBack.setRepeatClickListener {
            finish()
        }

        binding.libLoginPasswordEditorShow.setRepeatClickListener {
            showPassword(binding.libLoginPasswordEditor, binding.libLoginPasswordEditorShow)
        }

        binding.libLoginPasswordConfirmEditorShow.setRepeatClickListener {
            showPassword(binding.libLoginPasswordConfirmEditor, binding.libLoginPasswordConfirmEditorShow)
        }

        binding.libLoginForgetPasswordCommit.setRepeatClickListener {
            if (binding.libLoginPasswordEditor.text.toString() != binding.libLoginPasswordConfirmEditor.text.toString()) {
                toast("两次密码不一致")
                return@setRepeatClickListener
            }

            doRequestRestPwd(binding.libLoginPasswordEditor.text.toString())
        }
    }

    private fun verificationPassword(passwordEditor: EditText, passwordConfirmEditor: EditText) {
        passwordEditor.addTextChangedListener(object : TextWatcher {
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
                if ((passwordEditor.text.toString().length in 6..24) && (passwordConfirmEditor.text.toString().length in 6..24)) {
                    binding.libLoginForgetPasswordCommit.setBackgroundResource(R.drawable.lib_login_green_commit)
                    binding.libLoginForgetPasswordCommit.isEnabled = true
                } else {
                    binding.libLoginForgetPasswordCommit.setBackgroundResource(R.drawable.lib_login_gray_commit)
                    binding.libLoginForgetPasswordCommit.isEnabled = false
                }
            }
        })
        passwordConfirmEditor.addTextChangedListener(object : TextWatcher {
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
                if ((passwordEditor.text.toString().length in 6..24) && (passwordConfirmEditor.text.toString().length in 6..24)) {
                    binding.libLoginForgetPasswordCommit.setBackgroundResource(R.drawable.lib_login_green_commit)
                    binding.libLoginForgetPasswordCommit.isEnabled = true
                } else {
                    binding.libLoginForgetPasswordCommit.setBackgroundResource(R.drawable.lib_login_gray_commit)
                    binding.libLoginForgetPasswordCommit.isEnabled = false
                }
            }
        })
    }

    private fun showPassword(passwordEditor: EditText, passwordEditorShow: ImageView) {
        val isPwdShow: String = passwordEditorShow.tag as String
        if ("0" == isPwdShow) {
            passwordEditorShow.tag = "1"
            passwordEditor.inputType = InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            passwordEditor.text?.length?.let {
                passwordEditor.setSelection(it)
            }
            passwordEditorShow.setImageResource(R.drawable.lib_login_model_editor_password_show)
        } else {
            passwordEditorShow.tag = "0"
            passwordEditor.inputType = InputType.TYPE_TEXT_VARIATION_PASSWORD or InputType.TYPE_CLASS_TEXT
            passwordEditor.text?.length?.let {
                passwordEditor.setSelection(it)
            }
            passwordEditorShow.setImageResource(R.drawable.lib_login_model_editor_password_hide)
        }
    }

    /**
     * 忘记密码
     */
    private fun doRequestRestPwd(password: String) {
        PhoneNumUtils.trimPhoneNum(phoneNumber)?.let {
            PhoneNumUtils.areaCode2Enum(areaCode)?.let { it1 ->
                viewModel.forgetPassword(ForgetPasswordRequest(password = password, token = smsCodeToken)).observe(this) { response ->
                    response.response?.let {
                        toast("重置成功")
                        EventBus.getDefault().post(ForgetSetupSuccessEvent())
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

}