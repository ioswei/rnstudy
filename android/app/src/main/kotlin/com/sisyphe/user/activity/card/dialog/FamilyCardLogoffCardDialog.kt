package com.sisyphe.user.activity.card.dialog

import android.annotation.SuppressLint
import android.content.DialogInterface
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.CountDownTimer
import android.text.TextUtils
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import androidx.core.content.res.ResourcesCompat
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.viewModels
import com.gaea.viewModel.UserViewModel
import com.sisyphe.framework.Cache
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.SisypheFragmentDialog
import com.sisyphe.gaea.pojo.request.CardSendSMSRequest
import com.poseidon.Poseidon
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserLayoutFamilyCardLogoffDialogBinding
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode


/**
 * 注销亲情卡身份验证
 */
class FamilyCardLogoffCardDialog @JvmOverloads constructor(
    val block: ((String, String, String) -> Unit)? = null,
) : DialogFragment() {
    private val userViewModel: UserViewModel by viewModels()
    private var binding: LibUserLayoutFamilyCardLogoffDialogBinding? = null
    private var countDownTimer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        dialog?.window?.requestFeature(Window.FEATURE_NO_TITLE)
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        dialog?.window?.apply {
            requestFeature(Window.FEATURE_NO_TITLE)
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        }

        return inflater.inflate(R.layout.lib_user_layout_family_card_logoff_dialog, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = LibUserLayoutFamilyCardLogoffDialogBinding.bind(view)
        initView()
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        dialog?.setCanceledOnTouchOutside(true)
        super.onActivityCreated(savedInstanceState)
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog?.window?.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT)
        dialog?.window?.setWindowAnimations(R.style.lib_framework_theme_dialog_scale_animation)
        dialog?.setOnKeyListener(object : DialogInterface.OnKeyListener {
            override fun onKey(dialog: DialogInterface?, keyCode: Int, event: KeyEvent?): Boolean {
                if (keyCode == KeyEvent.KEYCODE_BACK) {
                    return false
                }
                return false
            }

        })
    }

    fun open(fragmentManager: FragmentManager) {
        show(fragmentManager, SisypheFragmentDialog::class.java.simpleName)
    }


    private fun initView() {
        binding?.libUserLayoutFamilyCardLogoffDialogVerificationPhone?.text =
            String.format("%s %s", Cache.userInfo?.phoneAreaCode?.alias ?: "", dealPhone2AddStar(StringBuilder(Cache.userInfo?.phone ?: "")))
        binding?.libUserLayoutFamilyCardLogoffDialogVerificationCode?.addTextChangedListener {
            val codeStr = (binding?.libUserLayoutFamilyCardLogoffDialogVerificationCode?.text ?: "").toString()

            binding?.libUserLayoutFamilyCardTodayLimitDialogOk.apply {
                if (codeStr.isEmpty()) {
                    this?.setBackgroundResource(R.drawable.lib_framework_shape_gray_right_bottom_corners_12)
                    this?.setTextColor(Color.parseColor("#999999"))
                    this?.isEnabled = false
                } else {
                    this?.setBackgroundResource(R.drawable.lib_framework_shape_green_right_bottom_corners_12)
                    this?.setTextColor(Color.parseColor("#FFFFFF"))
                    this?.isEnabled = true
                }
            }
        }

        binding?.libUserLayoutFamilyCardLogoffDialogSendCode?.setRepeatClickListener {
            startDownTimer()
            requestSendSMS(Cache.userInfo?.phoneAreaCode?.alias ?: "", Cache.userInfo?.phone ?: "")
        }

        binding?.libUserLayoutFamilyCardTodayLimitDialogCancel?.setRepeatClickListener {
            dismiss()
        }

        binding?.libUserLayoutFamilyCardTodayLimitDialogOk?.setRepeatClickListener {
            block?.invoke(
                Cache.userInfo?.phoneAreaCode?.alias ?: "",
                Cache.userInfo?.phone ?: "",
                binding?.libUserLayoutFamilyCardLogoffDialogVerificationCode?.text.toString()
            )
        }
    }

    /**
     * 设置错误信息
     */
    private fun setErrorMessageNotify(msg: String) {
        binding?.libUserLayoutFamilyCardLogoffDialogCodeError?.apply {
            if (msg == "") {
                visibility = View.INVISIBLE
            } else {
                text = msg
                visibility = View.VISIBLE
            }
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
     * 开启倒计时
     */
    private fun startDownTimer() {
        if (countDownTimer == null) {
            countDownTimer = object : CountDownTimer(getCountDownTime(true), 1000) {
                override fun onFinish() {
                    countDownTimer?.cancel()
                    countDownTimer = null
                    binding?.libUserLayoutFamilyCardLogoffDialogSendCode?.apply {
                        setBackgroundResource(R.drawable.lib_user_shape_green_line_radius_4)
                        setTextColor(ResourcesCompat.getColor(context.resources, R.color.lib_framework_theme_color, null))
                        isEnabled = true
                        text = "发送验证码"
                    }
                }

                @SuppressLint("SetTextI18n")
                override fun onTick(millisUntilFinished: Long) {
                    binding?.libUserLayoutFamilyCardLogoffDialogSendCode?.apply {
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
     * 获取倒计时时间
     */
    private fun getCountDownTime(isStart: Boolean = false): Long {
        val oldTimeStr = Poseidon.getString("FAMILY_CANCEL_VERIFICATION_SMS", "00,00")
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
                    "FAMILY_CANCEL_VERIFICATION_SMS",
                    "${Cache.userInfo?.userCode}${Cache.userInfo?.id},${(System.currentTimeMillis() / 1000L * 1000L)}"
                )
            }
            60 * 1000L
        }
    }


    /**
     * 发送验证码
     */
    private fun requestSendSMS(phoneAreaCode: String, phoneNum: String) {
        userViewModel.valueCardSendSMS(CardSendSMSRequest("FAMILY_CANCEL_VERIFICATION_SMS", phoneNum, phoneAreaCode)).observe(this) {
            if (it.response != null) {

            } else if (it.errorResponse != null) {
                setErrorMessageNotify(it.errorResponse?.errorMessage ?: "")
            }
        }
    }

}

