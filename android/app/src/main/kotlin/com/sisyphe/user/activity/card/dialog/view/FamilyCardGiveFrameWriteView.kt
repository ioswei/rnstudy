package com.sisyphe.user.activity.card.dialog.view

import android.content.Context
import android.text.Editable
import android.text.Spannable
import android.text.SpannableString
import android.text.TextWatcher
import android.text.style.ImageSpan
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.FragmentManager
import com.pocket.doraemon.screenWidth
import com.sisyphe.authorization.PhoneAreaCode
import com.sisyphe.framework.BitmapUtil
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.widget.CenterAlignImageSpan
import com.sisyphe.login.adapter.LoginAreaCodeAdapter
import com.sisyphe.login.widget.AreaCodeSlidDialogFragment
import com.sisyphe.mobile.R
import com.sisyphe.user.activity.card.TransparentData
import com.sisyphe.mobile.databinding.LibUserDialogBottomSheetFamilyCardGiveFrameWriteBinding
import dagger.hilt.android.AndroidEntryPoint
import java.util.StringTokenizer


/**
 * 赠送亲情卡-亲情卡填写
 *
 */
@AndroidEntryPoint
class FamilyCardGiveFrameWriteView(
    context: Context,
    val fragmentManager: FragmentManager,
    val transparentValue: TransparentData? = null,
    /**
     * 区号、手机号、是否开启限额、限额值
     */
    val block: (String, String, Boolean, String) -> Unit
) : ConstraintLayout(context) {

    var binding = LibUserDialogBottomSheetFamilyCardGiveFrameWriteBinding.inflate(LayoutInflater.from(context), this, true)

    private var phoneCode = "+86"
    private var phoneNumber = ""
    private var moneyLimitSwitch = false
    private var moneyLimitValue = ""


    init {
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
        initView()
    }

    private fun initView() {
        val spannableString = SpannableString("  温馨提示：赠卡成功后，对方的亲情卡将与你的这张卡余额共享，对方使用卡消费时将扣除这张卡的余额。")

        ResourcesCompat.getDrawable(context.resources, R.drawable.lib_user_family_card_notify_svg, null)?.apply {
            setBounds(0, 0, intrinsicWidth, intrinsicHeight)
        }?.let {
            spannableString.setSpan(CenterAlignImageSpan(context, BitmapUtil.drawable2Bitmap(it)), 0, 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        binding.libUserDialogBottomSheetFamilyCardGiveFrameWriteNotify.text = spannableString

        dealPhone()
        dealMoneyLimit()
        echoData()
    }

    /**
     * 限额处理
     */
    private fun dealMoneyLimit() {
        binding.libUserDialogBottomSheetFamilyCardGiveFrameWriteMoneyLimitCheck.setOnCheckedChangeListener { _, isChecked ->
            moneyLimitSwitch = isChecked
            binding.libUserDialogBottomSheetFamilyCardGiveFrameWriteMoneyLimitValue.isEnabled = isChecked

            binding.libUserDialogBottomSheetFamilyCardGiveFrameWriteMoneyLimitContainer.apply {
                visibility = if (isChecked) {
                    VISIBLE
                } else {
                    GONE
                }
            }

            block.invoke(phoneCode, phoneNumber, moneyLimitSwitch, moneyLimitValue)
        }
        binding.libUserDialogBottomSheetFamilyCardGiveFrameWriteMoneyLimitValue.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                try {
                    val editor = binding.libUserDialogBottomSheetFamilyCardGiveFrameWriteMoneyLimitValue
                    editor.removeTextChangedListener(this)
                    val inputValue = if (editor.text == null) {
                        ""
                    } else {
                        editor.text.toString()
                    }

                    //val inputValueNumber = trimComma2String(inputValue).toInt()

                    if (inputValue != "") {
                        if (inputValue.startsWith(".")) {
                            editor.setText("0.")
                        }
                        if (inputValue.startsWith("0") && !inputValue.startsWith("0.")) {
                            editor.setText("")
                        }
                        /*
                        if (inputValueNumber > 5000) {
                            editor.setText("5000")
                            context.toast("每日消费限额不能超过 5000")
                        }
                         */
                        val str: String = editor.text.toString().replace(",", "")
                        editor.setText(getDecimalFormattedString(str))
                        editor.setSelection(
                            editor.text.toString().length
                        )
                    }

                    editor.addTextChangedListener(this)

                    moneyLimitValue = trimComma2String(editor.text.toString())

                    block.invoke(phoneCode, phoneNumber, moneyLimitSwitch, moneyLimitValue)

                    if (moneyLimitValue.isNotEmpty()) {
                        binding.libUserDialogBottomSheetFamilyCardGiveFrameWriteMoneyLimitValue.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16f)
                    } else {
                        binding.libUserDialogBottomSheetFamilyCardGiveFrameWriteMoneyLimitValue.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f)
                    }
                    return
                } catch (e: Exception) {
                    e.printStackTrace()
                    binding.libUserDialogBottomSheetFamilyCardGiveFrameWriteMoneyLimitValue.addTextChangedListener(this)
                }
            }

        })
    }

    //回显数据
    private fun echoData() {
        if (transparentValue?.isEchoShow == true) {
            phoneCode = transparentValue.phoneAreaCode
            phoneNumber = transparentValue.phone
            moneyLimitValue = transparentValue.dailyLimitAmount ?: "0"
            if (moneyLimitValue == "0" || moneyLimitValue == "0.0" || moneyLimitValue == "0.00") {
                moneyLimitValue = ""
                moneyLimitSwitch = false
                binding.libUserDialogBottomSheetFamilyCardGiveFrameWriteMoneyLimitCheck.isChecked = false
            } else {
                moneyLimitSwitch = true
                binding.libUserDialogBottomSheetFamilyCardGiveFrameWriteMoneyLimitCheck.isChecked = true
                binding.libUserDialogBottomSheetFamilyCardGiveFrameWriteMoneyLimitValue.setText(moneyLimitValue)
            }

            binding.libUserDialogBottomSheetFamilyCardGiveFrameWritePhoneCode.text = dealPhoneCode(phoneCode).alias
            binding.libUserDialogBottomSheetFamilyCardGiveFrameWritePhoneNumber.setText(phoneNumber)

            //block.invoke(phoneCode, phoneNumber, moneyLimitSwitch, moneyLimitValue)
        }
    }

    /**
     * 重置数据
     */
    fun resetData() {
        //电话
        binding.libUserDialogBottomSheetFamilyCardGiveFrameWritePhoneCode.text = dealPhoneCode(PhoneAreaCode.MAINLAND.code).alias
        binding.libUserDialogBottomSheetFamilyCardGiveFrameWritePhoneNumber.setText("")
        //限额
        moneyLimitValue = ""
        moneyLimitSwitch = false
        binding.libUserDialogBottomSheetFamilyCardGiveFrameWriteMoneyLimitCheck.isChecked = false
        binding.libUserDialogBottomSheetFamilyCardGiveFrameWriteMoneyLimitValue.setText(moneyLimitValue)
    }


    /**
     * 电话处理
     */
    private fun dealPhone() {
        //电话处理
        binding.libUserDialogBottomSheetFamilyCardGiveFrameWritePhoneCode.setRepeatClickListener {
            //选择区号
            dealAreaCode(
                binding.libUserDialogBottomSheetFamilyCardGiveFrameWritePhoneCode,
                binding.libUserDialogBottomSheetFamilyCardGiveFrameWritePhoneNumber
            )
        }
        binding.libUserDialogBottomSheetFamilyCardGiveFrameWritePhoneClear.setRepeatClickListener {
            binding.libUserDialogBottomSheetFamilyCardGiveFrameWritePhoneNumber.setText("")
        }

        binding.libUserDialogBottomSheetFamilyCardGiveFrameWritePhoneNumber.addTextChangedListener { editable ->
            binding.libUserDialogBottomSheetFamilyCardGiveFrameWritePhoneClear.apply {
                visibility = if ((editable?.length ?: 0) > 0) {
                    VISIBLE
                } else {
                    GONE
                }
            }

            phoneNumber = editable.toString()

            if (phoneNumber.isNotEmpty()) {
                binding.libUserDialogBottomSheetFamilyCardGiveFrameWritePhoneNumber.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16f)
            } else {
                binding.libUserDialogBottomSheetFamilyCardGiveFrameWritePhoneNumber.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f)
            }
            block.invoke(phoneCode, phoneNumber, moneyLimitSwitch, moneyLimitValue)
        }
    }

    //区号
    private fun dealAreaCode(areaView: TextView, phoneView: EditText) {
        AreaCodeSlidDialogFragment(
            areaView.text.toString(),
            object : AreaCodeSlidDialogFragment.OnClickListener {
                override fun onConfirm(areaCode: LoginAreaCodeAdapter.AreaCode?) {
                    val originalAreaCode = areaView.text.toString()
                    val areaCodeVal = areaCode?.getAreaVal()
                    if (originalAreaCode.trim() != areaCodeVal?.trim()) {
                        phoneView.setText("")
                    }
                    phoneCode = if ("+86" == areaCodeVal) "$areaCodeVal  " else areaCodeVal ?: "+86"
                    areaView.text = phoneCode

                    block.invoke(phoneCode, phoneNumber, moneyLimitSwitch, moneyLimitValue)
                }

                override fun onCancel() {}
            }).show(
            fragmentManager,
            null
        )
    }

    /**
     *获取村数字字符
     */
    fun trimComma2String(string: String): String {
        return if (string.contains(",")) {
            string.replace(",", "")
        } else {
            string
        }
    }


    /**
     * 数字格式化
     */
    private fun getDecimalFormattedString(value: String): String? {
        val lst = StringTokenizer(value, ".")
        var str1 = value
        var str2 = ""
        if (lst.countTokens() > 1) {
            str1 = lst.nextToken()
            str2 = lst.nextToken()
        }
        var str3 = ""
        var i = 0
        var j = -1 + str1.length
        if (str1[-1 + str1.length] == '.') {
            j--
            str3 = "."
        }
        var k = j
        while (true) {
            if (k < 0) {
                if (str2.length > 0) str3 = "$str3.$str2"
                return str3
            }
            if (i == 3) {
                str3 = ",$str3"
                i = 0
            }
            str3 = str1[k].toString() + str3
            i++
            k--
        }
    }

    private fun dealPhoneCode(code: String): PhoneAreaCode {
        return when (code) {
            PhoneAreaCode.MAINLAND.code -> {
                PhoneAreaCode.MAINLAND
            }

            PhoneAreaCode.HK.code -> {
                PhoneAreaCode.HK
            }

            PhoneAreaCode.MACAO.code -> {
                PhoneAreaCode.MACAO
            }

            PhoneAreaCode.TAIWAN.code -> {
                PhoneAreaCode.TAIWAN
            }

            else -> {
                PhoneAreaCode.MAINLAND
            }
        }
    }
}