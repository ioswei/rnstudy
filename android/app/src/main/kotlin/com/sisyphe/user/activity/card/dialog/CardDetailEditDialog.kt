package com.sisyphe.user.activity.card.dialog

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.text.InputFilter
import android.text.InputFilter.LengthFilter
import android.text.TextUtils
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.*
import androidx.core.content.res.ResourcesCompat
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.viewModels
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.viewModel.MoneyCardViewModel
import com.gaea.viewModel.UserViewModel
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.Cache
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.dismissLoading
import com.sisyphe.framework.showLoading
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.framework.widget.VerifySetPasswordView
import com.sisyphe.gaea.pojo.request.CardSendSMSRequest
import com.sisyphe.gaea.pojo.request.CardVerifyVerificationCodeRequest
import com.sisyphe.gaea.pojo.request.ElectronicCardBindRequest
import com.sisyphe.gaea.pojo.response.CommonResponse
import com.sisyphe.gaea.pojo.response.CommonResponseXX
import com.sisyphe.gaea.pojo.user.request.CardNumberSendSMSRequest
import com.sisyphe.gaea.pojo.user.request.VerificationCodeRequest
import com.sisyphe.gaea.pojo.valuecard.request.PasswordOldCardRequest
import com.poseidon.Poseidon
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserDialogCardEditBinding
import dagger.hilt.android.AndroidEntryPoint
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import javax.inject.Inject


/**
 * 储值卡详情-编辑弹窗
 */
@AndroidEntryPoint
class CardDetailEditDialog(
    private var showType: ShowType,
    private var verificationCode: String,
    private var clickBlock: ((ShowType) -> Unit)? = null
) : BaseDialogFragment() {

    private var binding: LibUserDialogCardEditBinding? = null

    private val userViewModel: UserViewModel by viewModels()

    private val moneyCardViewModel: MoneyCardViewModel by viewModels()

    @Inject
    lateinit var userViewModelOld: com.sisyphe.framework.viewModel.UserViewModel

    override fun onStart() {
        super.onStart()
        dialog?.window?.apply {
            setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN)
            val windowParams = attributes
            windowParams.gravity = Gravity.CENTER
            windowParams.width = WindowManager.LayoutParams.MATCH_PARENT
            windowParams.height = WindowManager.LayoutParams.WRAP_CONTENT
            attributes = windowParams
            setWindowAnimations(R.style.lib_framework_theme_dialog_scale_animation)
        }
        dialog?.setCanceledOnTouchOutside(false)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibUserDialogCardEditBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        initView()
    }

    private fun initView() {
        setSureButtonStyle(0)
        binding?.libUserDialogCardEditVerificationPhone?.text =
            String.format("%s %s", Cache.userInfo?.phoneAreaCode?.alias ?: "", dealPhone2AddStar(StringBuilder(Cache.userInfo?.phone ?: "")))
        binding?.libUserDialogCardEditVerificationCode?.addTextChangedListener {
            val codeStr = (binding?.libUserDialogCardEditVerificationCode?.text ?: "").toString()
            if (codeStr.isEmpty()) {
                setSureButtonStyle(0)
            } else {
                binding?.libUserDialogCardEditSureButton?.apply {
                    if (showType == ShowType.SHOW_PASSWORD && text.toString() == "下一步") {
                        setSureButtonStyle(1)
                    } else {
                        setSureButtonStyle(2)
                    }
                }
            }
        }
        binding?.libUserDialogCardEditCancelButton?.setRepeatClickListener {
            dismiss()
        }
        when (showType) {
            ShowType.SHOW_CARD_NUMBER -> initViewCardNumber()
            ShowType.SHOW_PASSWORD -> initViewPassword()
            ShowType.SHOW_LOSS -> initViewLoss()
            ShowType.SHOW_UN_LOSS -> initViewUnLoss()
            ShowType.SHOW_UNBIND -> initViewUnBind()
            ShowType.SHOW_UN_LOCK -> initViewUnLock()
            ShowType.BIND_E_CARD -> initViewBindECard()
            ShowType.BIND_EXCHANGE_CODE -> initViewBindExchangeCode()
        }
        val timeDifferent = getCountDownTime()
        if (timeDifferent > 0 && timeDifferent < (60 * 1000)) {
            startDownTimer()
        }
    }

    /**
     * 查看卡号
     */
    private fun initViewCardNumber() {
        binding?.libUserDialogCardEditTitle?.text = "查看完整卡号"
        binding?.libUserDialogCardEditVerification?.visibility = View.VISIBLE
        binding?.libUserDialogCardEditSendCode?.setRepeatClickListener {
            Cache.userInfo?.phone?.let { getVerificationCode() } ?: run {
                context?.toast("用户信息异常")
            }
        }
        binding?.libUserDialogCardEditSureButton?.apply {
            text = "确定"
            setRepeatClickListener {
                val verificationCode = (binding?.libUserDialogCardEditVerificationCode?.text ?: "").toString()
                if (verificationCode.length < 6) {
                    context?.toast("验证码错误")
                } else {
                    inspectVerificationCode(verificationCode)
                }
            }
        }
    }

    private var passwordNewStr = ""
    private var passwordAgainStr = ""

    /**
     * 设置密码
     */
    private fun initViewPassword() {
        binding?.libUserDialogCardEditTitle?.text = "设置新密码"
        binding?.libUserDialogCardEditVerification?.visibility = View.VISIBLE
        binding?.libUserDialogCardEditSendCode?.setRepeatClickListener {
            Cache.userInfo?.phone?.let { getVerificationCode() } ?: run {
                context?.toast("用户信息异常")
            }
        }

        /*
                binding?.libUserDialogCardEditPasswordNew?.addTextChangedListener {
                    if (passwordNewStr != binding?.libUserDialogCardEditPasswordNew?.text.toString()) {
                        passwordNewStr = binding?.libUserDialogCardEditPasswordNew?.text.toString()
                        isWritePasswordOk()
                        binding?.libUserDialogCardEditPasswordNewError?.visibility = View.GONE
                    }
                }
                binding?.libUserDialogCardEditPasswordAgain?.addTextChangedListener {
                    if (passwordAgainStr != binding?.libUserDialogCardEditPasswordAgain?.text.toString()) {
                        passwordAgainStr = binding?.libUserDialogCardEditPasswordAgain?.text.toString()
                        isWritePasswordOk()
                        binding?.libUserDialogCardEditPasswordAgainError?.visibility = View.GONE
                    }
                }
                binding?.libUserDialogCardEditPasswordNew?.apply {
                    setOnFocusChangeListener { _, hasFocus ->
                        val newPassword = (binding?.libUserDialogCardEditPasswordNew?.text ?: "").toString()
                        if (!hasFocus) {
                            if (isWritePasswordRight(true)) {
                                verifyWeakPassword(newPassword)
                            }
                        }
                    }
                }
                binding?.libUserDialogCardEditPasswordNewEye?.setRepeatClickListener {
                    if (binding?.libUserDialogCardEditPasswordNewEye?.isSelected == true) {
                        binding?.libUserDialogCardEditPasswordNewEye?.isSelected = false
                        // 隐藏密码
                        binding?.libUserDialogCardEditPasswordNew?.transformationMethod = PasswordTransformationMethod.getInstance()
                    } else {
                        binding?.libUserDialogCardEditPasswordNewEye?.isSelected = true
                        // 显示密码
                        binding?.libUserDialogCardEditPasswordNew?.transformationMethod = HideReturnsTransformationMethod.getInstance()
                    }
                    //执行上面的代码后光标会处于输入框的最前方,所以把光标位置挪到文字的最后面
                    binding?.libUserDialogCardEditPasswordNew?.setSelection(binding?.libUserDialogCardEditPasswordNew?.text.toString().length)
                }
                binding?.libUserDialogCardEditPasswordAgainEye?.setRepeatClickListener {
                    if (binding?.libUserDialogCardEditPasswordAgainEye?.isSelected == true) {
                        binding?.libUserDialogCardEditPasswordAgainEye?.isSelected = false
                        binding?.libUserDialogCardEditPasswordAgain?.transformationMethod = PasswordTransformationMethod.getInstance()
                    } else {
                        binding?.libUserDialogCardEditPasswordAgainEye?.isSelected = true
                        binding?.libUserDialogCardEditPasswordAgain?.transformationMethod = HideReturnsTransformationMethod.getInstance()
                    }
                    //执行上面的代码后光标会处于输入框的最前方,所以把光标位置挪到文字的最后面
                    binding?.libUserDialogCardEditPasswordAgain?.setSelection(binding?.libUserDialogCardEditPasswordAgain?.text.toString().length)
                }
                binding?.libUserDialogCardEditSureButton?.apply {
                    text = "下一步"
                    setRepeatClickListener {
                        if (text == "下一步") {
                            val verificationCode = (binding?.libUserDialogCardEditVerificationCode?.text ?: "").toString()
                            if (verificationCode.length < 6) {
                                context?.toast("验证码错误")
                            } else {
                                inspectVerificationCode(verificationCode)
                            }
                        } else {
                            val newPassword = (binding?.libUserDialogCardEditPasswordNew?.text ?: "").toString()
                            if (isWritePasswordRight()) {
                                binding?.libUserDialogCardEditPasswordNewError?.visibility = View.GONE
                                binding?.libUserDialogCardEditPasswordAgainError?.visibility = View.GONE
                                setPassword(newPassword)
                            }
                        }
                    }
                }
         */
        binding?.libUserDialogCardEditSureButton?.apply {
            text = "下一步"
            setRepeatClickListener {
                if (text == "下一步") {
                    val verificationCode = (binding?.libUserDialogCardEditVerificationCode?.text ?: "").toString()
                    if (verificationCode.length < 6) {
                        context?.toast("验证码错误")
                    } else {
                        inspectVerificationCode(verificationCode)
                    }
                } else {
                    val newPassword = binding?.libUserDialogCardEditPasswordSet?.getPassword()?.get("password1") ?: ""
                    setPassword(newPassword)
                }
            }
        }
        binding?.libUserDialogCardEditPasswordSet.apply {
            //52*2：dialog左右边距；16*2：布局边距；10*5：输入框间距
            this?.setComputerPasswordBoxSize(((screenWidth - (52 * 2 + 16 * 2 + 10 * 5).roundPx()) / 6))
            this?.setBlockListener { blockType, password1, password2 ->
                when (blockType) {
                    VerifySetPasswordView.BlockType.Password1InputTyping -> {
                        checkPasswordCommitEnable(password1, password2, false)
                    }

                    VerifySetPasswordView.BlockType.Password2InputTyping -> {
                        checkPasswordCommitEnable(password1, password2, false)
                    }

                    VerifySetPasswordView.BlockType.Password1InputFinish -> {
                        verifyWeakPassword(
                            password1,
                            block = { isBadPassword, errorMessage ->
                                this.setPassword1ErrorNotify(errorMessage ?: "")
                                if (!isBadPassword) {
                                    checkPasswordCommitEnable(password1, password2, true)
                                }
                            }
                        )
                    }

                    VerifySetPasswordView.BlockType.Password2InputFinish -> {
                        verifyWeakPassword(
                            password2,
                            block = { isBadPassword, errorMessage ->
                                this.setPassword2ErrorNotify(errorMessage ?: "")
                                if (!isBadPassword) {
                                    checkPasswordCommitEnable(password1, password2, true)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    /**
     * 判断密码是否输入正确
     */
    @SuppressLint("SetTextI18n")
    private fun isWritePasswordRight(justNew: Boolean = false): Boolean {
        val newPassword = (binding?.libUserDialogCardEditPasswordNew?.text ?: "").toString()
        val againPassword = (binding?.libUserDialogCardEditPasswordAgain?.text ?: "").toString()
        if (newPassword.isEmpty()) {
            binding?.libUserDialogCardEditPasswordNewError?.apply {
                visibility = View.VISIBLE
                text = "请先设置密码"
            }
            return false
        }
        if (newPassword.length < 6 || newPassword.length > 24) {
            binding?.libUserDialogCardEditPasswordNewError?.apply {
                visibility = View.VISIBLE
                text = "密码仅支持6-24位数字"
            }
            return false
        }
        if (!justNew && newPassword != againPassword) {
            binding?.libUserDialogCardEditPasswordAgainError?.apply {
                visibility = View.VISIBLE
                text = "两次密码输入不一致"
            }
            return false
        }
        return true
    }

    /**
     * 挂失
     */
    private fun initViewLoss() {
        binding?.libUserDialogCardEditTitle?.text = "挂失"
        binding?.libUserDialogCardEditLoss?.visibility = View.VISIBLE
        binding?.libUserDialogCardEditVerification?.visibility = View.VISIBLE
        binding?.libUserDialogCardEditSendCode?.setRepeatClickListener {
            Cache.userInfo?.phone?.let { getVerificationCode() } ?: run {
                context?.toast("用户信息异常")
            }
        }
        binding?.libUserDialogCardEditSureButton?.apply {
            text = "确认挂失"
            setRepeatClickListener {
                val verificationCode = (binding?.libUserDialogCardEditVerificationCode?.text ?: "").toString()
                if (verificationCode.length < 6) {
                    context?.toast("验证码错误")
                } else {
                    inspectVerificationCode(verificationCode)
                }
            }
        }
    }

    /**
     * 解除挂失
     */
    private fun initViewUnLoss() {
        binding?.libUserDialogCardEditTitle?.text = "解除挂失"
        binding?.libUserDialogCardEditVerification?.visibility = View.VISIBLE
        binding?.libUserDialogCardEditSendCode?.setRepeatClickListener {
            Cache.userInfo?.phone?.let { getVerificationCode() } ?: run {
                context?.toast("用户信息异常")
            }
        }
        binding?.libUserDialogCardEditSureButton?.apply {
            text = "确认解除挂失"
            setRepeatClickListener {
                val verificationCode = (binding?.libUserDialogCardEditVerificationCode?.text ?: "").toString()
                if (verificationCode.length < 6) {
                    context?.toast("验证码错误")
                } else {
                    inspectVerificationCode(verificationCode)
                }
            }
        }
    }

    /**
     * 解除绑定
     */
    private fun initViewUnBind() {
        binding?.libUserDialogCardEditTitle?.text = "解除绑定"
        binding?.libUserDialogCardEditVerification?.visibility = View.VISIBLE
        binding?.libUserDialogCardEditSendCode?.setRepeatClickListener {
            Cache.userInfo?.phone?.let { getVerificationCode() } ?: run {
                context?.toast("用户信息异常")
            }
        }
        binding?.libUserDialogCardEditSureButton?.apply {
            text = "确认解除绑定"
            setRepeatClickListener {
                val verificationCode = (binding?.libUserDialogCardEditVerificationCode?.text ?: "").toString()
                if (verificationCode.length < 6) {
                    context?.toast("验证码错误")
                } else {
                    inspectVerificationCode(verificationCode)
                }
            }
        }
    }

    /**
     * 解除锁定
     */
    private fun initViewUnLock() {
        binding?.libUserDialogCardEditTitle?.text = "解除锁定"
        binding?.libUserDialogCardEditVerification?.visibility = View.VISIBLE
        binding?.libUserDialogCardEditSendCode?.setRepeatClickListener {
            Cache.userInfo?.phone?.let { getVerificationCode() } ?: run {
                context?.toast("用户信息异常")
            }
        }
        binding?.libUserDialogCardEditSureButton?.apply {
            text = "确认解除锁定"
            setRepeatClickListener {
                val verificationCode = (binding?.libUserDialogCardEditVerificationCode?.text ?: "").toString()
                if (verificationCode.length < 6) {
                    context?.toast("验证码错误")
                } else {
                    inspectVerificationCode(verificationCode)
                }
            }
        }
    }

    /**
     * 绑定电子卡
     */
    private fun initViewBindECard() {
        binding?.libUserDialogCardEditTitle?.text = "立即绑定"
        binding?.libUserDialogCardEditSureButton?.text = "确认绑定"
        binding?.libUserDialogCardEditPassword?.visibility = View.VISIBLE
        binding?.libUserDialogCardEditPasswordNew?.addTextChangedListener {
            if (passwordNewStr != binding?.libUserDialogCardEditPasswordNew?.text.toString()) {
                passwordNewStr = binding?.libUserDialogCardEditPasswordNew?.text.toString()
                isWritePasswordOk()
                binding?.libUserDialogCardEditPasswordNewError?.visibility = View.GONE
            }
        }
        binding?.libUserDialogCardEditPasswordAgain?.addTextChangedListener {
            if (passwordAgainStr != binding?.libUserDialogCardEditPasswordAgain?.text.toString()) {
                passwordAgainStr = binding?.libUserDialogCardEditPasswordAgain?.text.toString()
                isWritePasswordOk()
                binding?.libUserDialogCardEditPasswordAgainError?.visibility = View.GONE
            }
        }
        binding?.libUserDialogCardEditPasswordNew?.apply {
            setOnFocusChangeListener { _, hasFocus ->
                val newPassword = (binding?.libUserDialogCardEditPasswordNew?.text ?: "").toString()
                if (!hasFocus) {
                    if (isWritePasswordRight(true)) {
                        verifyWeakPassword(newPassword, block = { isBadPassword, errorMessage ->
                            if (isBadPassword) {
                                binding?.libUserDialogCardEditPasswordNewError?.apply {
                                    visibility = View.VISIBLE
                                    text = errorMessage
                                }
                            } else {
                                binding?.libUserDialogCardEditPasswordAgain?.filters = arrayOf<InputFilter>(LengthFilter(24))
                            }
                        })
                    }
                }
            }
        }
        binding?.libUserDialogCardEditSureButton?.apply {
            setRepeatClickListener {
                val newPassword = (binding?.libUserDialogCardEditPasswordNew?.text ?: "").toString()
                if (isWritePasswordRight()) {
                    binding?.libUserDialogCardEditPasswordNewError?.visibility = View.GONE
                    binding?.libUserDialogCardEditPasswordAgainError?.visibility = View.GONE
                    setBindECard(newPassword)
                }
            }
        }
        binding?.libUserDialogCardEditPasswordNewEye?.setRepeatClickListener {
            if (binding?.libUserDialogCardEditPasswordNewEye?.isSelected == true) {
                binding?.libUserDialogCardEditPasswordNewEye?.isSelected = false
                // 隐藏密码
                binding?.libUserDialogCardEditPasswordNew?.transformationMethod = PasswordTransformationMethod.getInstance()
            } else {
                binding?.libUserDialogCardEditPasswordNewEye?.isSelected = true
                // 显示密码
                binding?.libUserDialogCardEditPasswordNew?.transformationMethod = HideReturnsTransformationMethod.getInstance()
            }
            //执行上面的代码后光标会处于输入框的最前方,所以把光标位置挪到文字的最后面
            binding?.libUserDialogCardEditPasswordNew?.setSelection(binding?.libUserDialogCardEditPasswordNew?.text.toString().length)
        }
        binding?.libUserDialogCardEditPasswordAgainEye?.setRepeatClickListener {
            if (binding?.libUserDialogCardEditPasswordAgainEye?.isSelected == true) {
                binding?.libUserDialogCardEditPasswordAgainEye?.isSelected = false
                binding?.libUserDialogCardEditPasswordAgain?.transformationMethod = PasswordTransformationMethod.getInstance()
            } else {
                binding?.libUserDialogCardEditPasswordAgainEye?.isSelected = true
                binding?.libUserDialogCardEditPasswordAgain?.transformationMethod = HideReturnsTransformationMethod.getInstance()
            }
            //执行上面的代码后光标会处于输入框的最前方,所以把光标位置挪到文字的最后面
            binding?.libUserDialogCardEditPasswordAgain?.setSelection(binding?.libUserDialogCardEditPasswordAgain?.text.toString().length)
        }
    }

    /**
     * 兑换码
     */
    private var exchangeCode: String = ""

    /**
     * 绑定兑换码
     */
    private fun initViewBindExchangeCode() {
        binding?.libUserDialogCardEditPasswordNew?.addTextChangedListener {
            if (passwordNewStr != binding?.libUserDialogCardEditPasswordNew?.text.toString()) {
                passwordNewStr = binding?.libUserDialogCardEditPasswordNew?.text.toString()
                isWritePasswordOk()
                binding?.libUserDialogCardEditPasswordNewError?.visibility = View.GONE
            }
        }
        binding?.libUserDialogCardEditPasswordAgain?.addTextChangedListener {
            if (passwordAgainStr != binding?.libUserDialogCardEditPasswordAgain?.text.toString()) {
                passwordAgainStr = binding?.libUserDialogCardEditPasswordAgain?.text.toString()
                isWritePasswordOk()
                binding?.libUserDialogCardEditPasswordAgainError?.visibility = View.GONE
            }
        }
        binding?.libUserDialogCardEditExchangeCode?.addTextChangedListener {
            if (exchangeCode != binding?.libUserDialogCardEditExchangeCode?.text.toString()) {
                binding?.libUserDialogCardEditExchangeCodeError?.visibility = View.GONE
                exchangeCode = binding?.libUserDialogCardEditExchangeCode?.text.toString().trim()
                if (exchangeCode.isNotEmpty()) {
                    setSureButtonStyle(1)
                } else {
                    setSureButtonStyle(0)
                }
            }
        }
        binding?.libUserDialogCardEditTitle?.text = "兑换码绑定"
        binding?.libUserDialogCardEditExchange?.visibility = View.VISIBLE
        setSureButtonStyle(0)

        binding?.libUserDialogCardEditPasswordNew?.apply {
            setOnFocusChangeListener { _, hasFocus ->
                val newPassword = (binding?.libUserDialogCardEditPasswordNew?.text ?: "").toString()
                if (!hasFocus) {
                    if (isWritePasswordRight(true)) {
                        verifyWeakPassword(newPassword, block = { isBadPassword, errorMessage ->
                            if (isBadPassword) {
                                binding?.libUserDialogCardEditPasswordNewError?.apply {
                                    visibility = View.VISIBLE
                                    text = errorMessage
                                }
                            } else {
                                binding?.libUserDialogCardEditPasswordAgain?.filters = arrayOf<InputFilter>(LengthFilter(24))
                            }
                        })
                    }
                }
            }
        }
        binding?.libUserDialogCardEditTitleLeft?.setRepeatClickListener {
            /*验证兑换码*/
            binding?.libUserDialogCardEditSureButton?.text = "下一步"
            binding?.libUserDialogCardEditTitleLeft?.visibility = View.GONE
            binding?.libUserDialogCardEditExchange?.visibility = View.VISIBLE
            binding?.libUserDialogCardEditPassword?.visibility = View.GONE
            setSureButtonStyle(0)
            resetViewData()
            exchangeCode = ""
        }
        binding?.libUserDialogCardEditSureButton?.apply {
            text = "下一步"
            setRepeatClickListener {
                if (text == "下一步") {
                    exchangeCode = (binding?.libUserDialogCardEditExchangeCode?.text ?: "").toString().trim()
                    inspectExchangeCode(exchangeCode)
                } else {
                    val newPassword = (binding?.libUserDialogCardEditPasswordNew?.text ?: "").toString()
                    if (isWritePasswordRight()) {
                        binding?.libUserDialogCardEditPasswordNewError?.visibility = View.GONE
                        binding?.libUserDialogCardEditPasswordAgainError?.visibility = View.GONE
                        setBindECard(newPassword)
                    }
                }
            }
        }
        binding?.libUserDialogCardEditPasswordNewEye?.setRepeatClickListener {
            if (binding?.libUserDialogCardEditPasswordNewEye?.isSelected == true) {
                binding?.libUserDialogCardEditPasswordNewEye?.isSelected = false
                // 隐藏密码
                binding?.libUserDialogCardEditPasswordNew?.transformationMethod = PasswordTransformationMethod.getInstance()
            } else {
                binding?.libUserDialogCardEditPasswordNewEye?.isSelected = true
                // 显示密码
                binding?.libUserDialogCardEditPasswordNew?.transformationMethod = HideReturnsTransformationMethod.getInstance()
            }
            //执行上面的代码后光标会处于输入框的最前方,所以把光标位置挪到文字的最后面
            binding?.libUserDialogCardEditPasswordNew?.setSelection(binding?.libUserDialogCardEditPasswordNew?.text.toString().length)
        }
        binding?.libUserDialogCardEditPasswordAgainEye?.setRepeatClickListener {
            if (binding?.libUserDialogCardEditPasswordAgainEye?.isSelected == true) {
                binding?.libUserDialogCardEditPasswordAgainEye?.isSelected = false
                binding?.libUserDialogCardEditPasswordAgain?.transformationMethod = PasswordTransformationMethod.getInstance()
            } else {
                binding?.libUserDialogCardEditPasswordAgainEye?.isSelected = true
                binding?.libUserDialogCardEditPasswordAgain?.transformationMethod = HideReturnsTransformationMethod.getInstance()
            }
            //执行上面的代码后光标会处于输入框的最前方,所以把光标位置挪到文字的最后面
            binding?.libUserDialogCardEditPasswordAgain?.setSelection(binding?.libUserDialogCardEditPasswordAgain?.text.toString().length)
        }
    }

    /**
     * 获取验证码
     */
    private fun getVerificationCode() {
        val phone = Cache.userInfo?.phone ?: ""
        val phoneAreaCode = Cache.userInfo?.phoneAreaCode?.alias ?: ""
        if (showType == ShowType.SHOW_CARD_NUMBER) {
            userViewModel.getFullCardNumberSendSMS(CardNumberSendSMSRequest(phone, phoneAreaCode)).observeForever {
                getVerificationCodeOk(it)
            }
        } else {
            userViewModel.valueCardSendSMS(CardSendSMSRequest(getBusinessType(), phone, phoneAreaCode)).observeForever {
                getVerificationCodeOk(it)
            }
        }
    }

    var countDownTimer: CountDownTimer? = null

    private fun getVerificationCodeOk(wrapResponse: RemoteWrapResponse<SuperResponse>) {
        wrapResponse.response?.let {
            startDownTimer()
            context?.toast("发送成功")
        } ?: wrapResponse.errorResponse?.let {
            context?.toast("获取验证码失败，请稍后再试")
        }
    }

    /**
     * 开启倒计时
     */
    private fun startDownTimer() {
        if (countDownTimer == null) {
            countDownTimer = object : CountDownTimer(getCountDownTime(true), 1000) {
                override fun onFinish() {
                    countDownTimer?.cancel()
                    countDownTimer = null
                    binding?.libUserDialogCardEditSendCode?.apply {
                        setBackgroundResource(R.drawable.lib_user_shape_green_line_radius_4)
                        setTextColor(ResourcesCompat.getColor(context.resources, R.color.lib_framework_theme_color, null))
                        isEnabled = true
                        text = "发送验证码"
                    }
                }

                @SuppressLint("SetTextI18n")
                override fun onTick(millisUntilFinished: Long) {
                    binding?.libUserDialogCardEditSendCode?.apply {
                        setBackgroundResource(R.drawable.lib_user_shape_gray_line_radius_4_three)
                        setTextColor(Color.parseColor("#FFC1C1C1"))
                        isEnabled = false
                        text = "${millisUntilFinished / 1000}s后重发"
                    }
                }
            }
        }
        countDownTimer?.start()
    }

    /**
     * 检查验证码
     */
    private fun inspectVerificationCode(code: String) {
        val phone = Cache.userInfo?.phone ?: ""
        val phoneAreaCode = Cache.userInfo?.phoneAreaCode?.alias ?: ""
        if (showType == ShowType.SHOW_CARD_NUMBER) {
            userViewModel.appValueCardVerificationCode(VerificationCodeRequest(phone, phoneAreaCode, code)).observeForever {
                inspectVerificationCodeOk(it)
            }
        } else {
            userViewModel.valueCardVerifyVerificationCode(CardVerifyVerificationCodeRequest(getBusinessType(), phone, phoneAreaCode, code))
                .observeForever {
                    inspectVerificationCodeOk(it)
                }
        }
        context?.showLoading()
    }

    private fun inspectVerificationCodeOk(wrapResponse: RemoteWrapResponse<CommonResponseXX>) {
        wrapResponse.response?.let { response ->
            if (response.data.toBoolean()) {
                when (showType) {
                    ShowType.SHOW_CARD_NUMBER -> {
                        clickBlock?.invoke(showType)
                        context?.dismissLoading()
                    }

                    ShowType.SHOW_PASSWORD -> {
                        context?.dismissLoading()
                        /*修改密码*/
                        binding?.libUserDialogCardEditSureButton?.text = "确认设置密码"
                        binding?.libUserDialogCardEditVerificationCode?.apply {
                            isEnabled = false
                            setTextColor(Color.parseColor("#999999"))
                        }
                        binding?.libUserDialogCardEditSendCode?.visibility = View.GONE
                        binding?.libUserDialogCardEditVerification?.visibility = View.GONE
                        binding?.libUserDialogCardEditPasswordModify?.visibility = View.VISIBLE
                        setSureButtonStyle(0)
                    }

                    ShowType.SHOW_LOSS -> setLoss()
                    ShowType.SHOW_UN_LOSS -> setUnLoss()
                    ShowType.SHOW_UNBIND -> setUnBind()
                    ShowType.SHOW_UN_LOCK -> setUnLock()
                    else -> ""
                }
            } else {
                context?.dismissLoading()
                context?.toast("验证码错误")
            }
        } ?: wrapResponse.errorResponse?.let { errorResponse ->
            context?.dismissLoading()
            context?.toast(errorResponse.errorMessage)
        }
    }

    /**
     * 检查兑换码
     */
    private fun inspectExchangeCode(code: String) {
        moneyCardViewModel.checkExchangeCode(code).observeForever {
            inspectExchangeCodeOk(it)
        }
        context?.showLoading()
    }

    /**
     * 验证兑换码完成
     */
    private fun inspectExchangeCodeOk(wrapResponse: RemoteWrapResponse<CommonResponse>) {
        wrapResponse.response?.let { response ->
            context?.dismissLoading()
            if (response.data?.get("isValid") == "true") {
                /*修改密码*/
                binding?.libUserDialogCardEditSureButton?.text = "确认绑定"
                binding?.libUserDialogCardEditTitleLeft?.visibility = View.VISIBLE
                binding?.libUserDialogCardEditExchange?.visibility = View.GONE
                binding?.libUserDialogCardEditPassword?.visibility = View.VISIBLE
                setSureButtonStyle(0)
            } else {
                binding?.libUserDialogCardEditExchangeCodeError?.apply {
                    visibility = View.VISIBLE
                    text = response.data?.get("reason") ?: "请输入正确的兑换码"
                }
            }
        } ?: wrapResponse.errorResponse?.let { errorResponse ->
            context?.dismissLoading()
            binding?.libUserDialogCardEditExchangeCodeError?.apply {
                visibility = View.VISIBLE
                text = if (errorResponse.errorType == 70003) {
                    errorResponse.errorMessage
                } else {
                    "系统繁忙，请稍后再试"
                }
            }
        }
    }

    /**
     * 验证弱密码
     */
    private fun verifyWeakPassword(passwordStr: String, block: (Boolean, String?) -> Unit) {
        val params = mutableMapOf<String, String>()
        params["certificateCode"] = verificationCode
        params["newPassword"] = passwordStr
        moneyCardViewModel.badPasswrodCheck(passwordStr).observeForever {
            it.response?.let { response ->
                if (response.data?.badPassword == true) {
                    block.invoke(true, response.data?.badPasswordReason ?: "弱密码")
                    //binding?.libUserDialogCardEditPasswordNewError?.apply {
                    //    visibility = View.VISIBLE
                    //    text = response.data?.badPasswordReason ?: "弱密码"
                    //}
                } else {
                    block.invoke(false, null)
                    //binding?.libUserDialogCardEditPasswordAgain?.setFilters(arrayOf<InputFilter>(LengthFilter(24)))
                }
            } ?: it.errorResponse?.let { errorResponse ->
                context?.toast(errorResponse.errorMessage)
            }
        }
    }

    /**
     * 设置密码
     */
    private fun setPassword(password: String) {
        val params = PasswordOldCardRequest(
            certificateCode = verificationCode,
            newPassword = password,
            passwordModifyType = "SMS_MODIFY"
        )
        moneyCardViewModel.updatePassword(params).observeForever {
            it.response?.let { response ->
                if (response.data?.isModifyPassword == true) {
                    clickBlock?.invoke(showType)
                    context?.toast("${getTypeStr()}成功")
                } else {
                    if (response.data?.badPassword == true) {
                        binding?.libUserDialogCardEditPasswordSet?.setPassword1ErrorNotify(response.data?.badPasswordReason ?: "弱密码")
                    } else {
                        context?.toast("${getTypeStr()}失败，请稍后再试")
                    }
                }
            } ?: it.errorResponse?.let { errorResponse ->
                context?.toast(errorResponse.errorMessage ?: "${getTypeStr()}失败，请稍后再试")
            }
        }
    }

    /**
     * 挂失
     */
    private fun setLoss() {
        val params = mutableMapOf<String, String>()
        params["certificateCode"] = verificationCode
        userViewModel.lossCertificate(params).observeForever {
            it.response?.let { response ->
                if (response.data.toBoolean()) {
                    clickBlock?.invoke(showType)
                    context?.toast("${getTypeStr()}成功")
                } else {
                    context?.toast("${getTypeStr()}失败，请稍后再试")
                }
            } ?: it.errorResponse?.let { errorResponse ->
                context?.toast(errorResponse.errorMessage ?: "${getTypeStr()}失败，请稍后再试")
            }
            context?.dismissLoading()
        }
    }

    /**
     * 解除挂失
     */
    private fun setUnLoss() {
        val params = mutableMapOf<String, String>()
        params["certificateCode"] = verificationCode
        userViewModel.cancelLossCertificate(params).observeForever {
            it.response?.let { response ->
                if (response.data.toBoolean()) {
                    clickBlock?.invoke(showType)
                    context?.toast("${getTypeStr()}成功")
                } else {
                    context?.toast("${getTypeStr()}失败，请稍后再试")
                }
            } ?: it.errorResponse?.let { errorResponse ->
                context?.toast(errorResponse.errorMessage ?: "${getTypeStr()}失败，请稍后再试")
            }
            context?.dismissLoading()
        }
    }

    /**
     * 解除绑定
     */
    private fun setUnBind() {
        val params = mutableMapOf<String, String>()
        params["certificateCode"] = verificationCode
        userViewModel.valueCardUnbindCertificate(params).observeForever {
            it.response?.let { response ->
                if (response.data.toBoolean()) {
                    clickBlock?.invoke(showType)
                    context?.toast("${getTypeStr()}成功")
                } else {
                    context?.toast("${getTypeStr()}失败，请稍后再试")
                }
            } ?: it.errorResponse?.let { errorResponse ->
                context?.toast(errorResponse.errorMessage ?: "${getTypeStr()}失败，请稍后再试")
            }
            context?.dismissLoading()
        }
    }

    /**
     * 解除锁定
     */
    private fun setUnLock() {
        val params = mutableMapOf<String, String>()
        params["certificateCode"] = verificationCode
        userViewModel.cancelLockCertificate(params).observeForever {
            it.response?.let { response ->
                if (response.data.toBoolean()) {
                    clickBlock?.invoke(showType)
                    context?.toast("${getTypeStr()}成功")
                } else {
                    context?.toast("${getTypeStr()}失败，请稍后再试")
                }
            } ?: it.errorResponse?.let { errorResponse ->
                context?.toast(errorResponse.errorMessage ?: "${getTypeStr()}失败，请稍后再试")
            }
            context?.dismissLoading()
        }
    }

    /**
     * 绑定电子卡
     */
    private fun setBindECard(password: String) {
        val params = ElectronicCardBindRequest()
        when (showType) {
            ShowType.BIND_E_CARD -> {
                /*电子卡绑定*/
                params.certificateCode = verificationCode
            }

            ShowType.BIND_EXCHANGE_CODE -> {
                /*兑换码绑定*/
                params.exchangeCode = exchangeCode
            }

            else -> {}
        }
        params.newPassword = password
        moneyCardViewModel.electronicCardBind(params).observeForever {
            it.response?.let { response ->
                if (response.data?.badValueCard == false) {
                    clickBlock?.invoke(showType)
                    context?.toast("绑定成功")
                } else {
                    if (response.data?.badPassword == true) {
                        binding?.libUserDialogCardEditPasswordNewError?.apply {
                            visibility = View.VISIBLE
                            text = response.data?.badPasswordReason ?: "弱密码"
                        }
                    } else {
                        context?.toast("绑定失败，请稍后再试")
                    }
                }
            } ?: it.errorResponse?.let {
                context?.toast("绑定失败，请稍后再试")
            }
        }
    }

    /**
     * 设置确定按钮样式
     * @param style 0不可点击 1白底可点击 2绿底可点击
     */
    private fun setSureButtonStyle(style: Int, isInitError: Boolean = true) {
        when (style) {
            0 -> {
                binding?.libUserDialogCardEditSureButton?.apply {
                    setTextColor(Color.parseColor("#999999"))
                    setBackgroundResource(R.drawable.lib_user_shape_gray_br_radius_8)
                    isEnabled = false
                }
            }

            1 -> {
                binding?.libUserDialogCardEditSureButton?.apply {
                    setTextColor(ResourcesCompat.getColor(resources, R.color.lib_framework_theme_color, null))
                    setBackgroundColor(Color.parseColor("#00000000"))
                    isEnabled = true
                }
            }

            2 -> {
                binding?.libUserDialogCardEditSureButton?.apply {
                    setTextColor(Color.parseColor("#FFFFFF"))
                    setBackgroundResource(R.drawable.lib_user_shape_green_br_radius_8)
                    isEnabled = true
                }
            }
        }
        if (isInitError) {
            binding?.libUserDialogCardEditPasswordNewError?.visibility = View.GONE
            binding?.libUserDialogCardEditPasswordAgainError?.visibility = View.GONE
            binding?.libUserDialogCardEditCodeError?.visibility = View.GONE
        }
    }


    /**
     * 校验密码是否一致
     */
    private fun checkPasswordCommitEnable(password1: String, password2: String, isFinish: Boolean) {
        if (password1.length == 6 && password2.length == 6 && isFinish && password1 == password2) {
            setSureButtonStyle(2, false)
        } else {
            setSureButtonStyle(0, false)
        }
    }

    /**
     * 是否输入密码完成
     */
    private fun isWritePasswordOk() {
        val newPasswordStr = (binding?.libUserDialogCardEditPasswordNew?.text ?: "").toString().trim()
        val againPasswordStr = (binding?.libUserDialogCardEditPasswordAgain?.text ?: "").toString().trim()
        if (newPasswordStr.isEmpty() || againPasswordStr.isEmpty()) {
            setSureButtonStyle(0, false)
        } else {
            setSureButtonStyle(2, false)
        }
    }

    //处理手机号隐私（星号代替中间4位数）
    private fun dealPhone2AddStar(phoneNum: java.lang.StringBuilder): String {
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

    /**
     * 重置界面数据(兑换码时用到)
     */
    private fun resetViewData() {
        binding?.libUserDialogCardEditExchangeCode?.setText("")
        binding?.libUserDialogCardEditVerificationCode?.setText("")
        binding?.libUserDialogCardEditPasswordNew?.setText("")
        binding?.libUserDialogCardEditPasswordAgain?.setText("")
    }

    private fun getTypeStr(): String {
        return when (showType) {
            ShowType.SHOW_CARD_NUMBER -> "查看完整卡号"
            ShowType.SHOW_PASSWORD -> "设置密码"
            ShowType.SHOW_LOSS -> "挂失"
            ShowType.SHOW_UN_LOSS -> "解除挂失"
            ShowType.SHOW_UNBIND -> "解除绑定"
            ShowType.SHOW_UN_LOCK -> "解除锁定"
            ShowType.BIND_E_CARD -> "绑定电子卡"
            ShowType.BIND_EXCHANGE_CODE -> "兑换码绑定"
        }
    }

    /**
     * 验证码业务类型
     */
    private fun getBusinessType(): String {
        return when (showType) {
            ShowType.SHOW_PASSWORD -> "MODIFY_PASSWORD"
            ShowType.SHOW_LOSS -> "LOSS"
            ShowType.SHOW_UN_LOSS -> "CANCEL_LOSS"
            ShowType.SHOW_UNBIND -> "UNBIND_CERTIFICATE"
            ShowType.SHOW_UN_LOCK -> "CANCEL_LOCK"
            ShowType.BIND_E_CARD -> "BIND_E_CARD"
            ShowType.BIND_EXCHANGE_CODE -> "BIND_EXCHANGE_CODE"
            else -> ""
        }
    }

    /**
     * 获取倒计时时间
     */
    private fun getCountDownTime(isStart: Boolean = false): Long {
        val countDownTimeKey = when (showType) {
            ShowType.SHOW_PASSWORD -> "MODIFY_PASSWORD"
            ShowType.SHOW_LOSS -> "LOSS"
            ShowType.SHOW_UN_LOSS -> "CANCEL_LOSS"
            ShowType.SHOW_UNBIND -> "UNBIND_CERTIFICATE"
            ShowType.SHOW_UN_LOCK -> "CANCEL_LOCK"
            ShowType.BIND_E_CARD -> "BIND_E_CARD"
            ShowType.BIND_EXCHANGE_CODE -> "BIND_EXCHANGE_CODE"
            else -> ""
        }
        val oldTimeStr = Poseidon.getString(countDownTimeKey, "00,00")
        var oldTimeList = oldTimeStr.split(",")
        if (oldTimeList.size < 2) {
            oldTimeList = mutableListOf("", "0")
        }
        // 老时间
        val oldTime = oldTimeList[1].toLong()
        // 时间差
        val timeDifference = (60 * 1000) - ((System.currentTimeMillis() / 1000L * 1000L) - oldTime)
        return if (oldTimeList[0] == "${Cache.userInfo?.userCode}${Cache.userInfo?.id}" &&
            timeDifference < (60 * 1000L) && timeDifference > 0
        ) {
            timeDifference
        } else {
            if (isStart) {
                Poseidon.putString(
                    countDownTimeKey,
                    "${Cache.userInfo?.userCode}${Cache.userInfo?.id},${(System.currentTimeMillis() / 1000L * 1000L)}"
                )
            }
            60 * 1000L
        }
    }

    enum class ShowType(var key: Int, var value: String) {
        SHOW_CARD_NUMBER(0, "查看完整卡号"),
        SHOW_PASSWORD(1, "设置密码"),
        SHOW_LOSS(2, "挂失"),
        SHOW_UN_LOSS(3, "解除挂失"),
        SHOW_UNBIND(4, "解除绑定"),
        SHOW_UN_LOCK(5, "解除锁定"),
        BIND_E_CARD(6, "绑定电子卡"),
        BIND_EXCHANGE_CODE(7, "兑换码绑定")
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
        countDownTimer = null
    }
}