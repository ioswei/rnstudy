package com.sisyphe.user.activity.card.dialog

import android.graphics.Color
import android.text.Editable
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextPaint
import android.text.TextUtils
import android.text.TextWatcher
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.StyleSpan
import android.util.TypedValue
import android.view.View
import android.view.Window
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.FragmentManager
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.Cache
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.view.SisypheFragmentDialog
import com.sisyphe.gaea.pojo.response.FamilyCardPickupGiftResponse
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.getFamilyCardServiceProtocol
import com.sisyphe.toolkit.getFamilyUseRedMeProtocol
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserLayoutFamilyCardGetNotifyDialogBinding
import com.sisyphe.mobile.databinding.LibUserLayoutFamilyCardGetSuccessNotifyDialogBinding
import com.sisyphe.mobile.databinding.LibUserLayoutFamilyCardLogoffDialogBinding
import com.sisyphe.mobile.databinding.LibUserLayoutFamilyCardLogoffNotifyDialogBinding
import com.sisyphe.mobile.databinding.LibUserLayoutFamilyCardTodayLimitDialogBinding
import com.sisyphe.user.event.CardPackagesUpdateEvent
import org.greenrobot.eventbus.EventBus
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.util.StringTokenizer


/**
 * 领取亲情卡，提示
 */
fun showFamilyCardGetNotifyDialog(
    mFragmentManager: FragmentManager,
    block: ((Boolean) -> Unit)? = null,
) {
    SisypheFragmentDialog(
        null,
        layoutRes = R.layout.lib_user_layout_family_card_get_notify_dialog,
        isCanceledOnTouchOutside = true
    ) { _, mView, mDialog ->
        val binding = LibUserLayoutFamilyCardGetNotifyDialogBinding.bind(mView)

        binding.libUserLayoutFamilyCardGetNotifyDialogAgreementCheck.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.libUserLayoutFamilyCardGetNotifyDialogOk.apply {
                    isEnabled = true
                    setBackgroundResource(R.drawable.lib_framework_shape_green_corners_4)
                    setTextColor(Color.parseColor("#FFFFFF"))
                }
            } else {
                binding.libUserLayoutFamilyCardGetNotifyDialogOk.apply {
                    isEnabled = false
                    setBackgroundResource(R.drawable.lib_framework_shape_gray_corners_4)
                    setTextColor(Color.parseColor("#999999"))
                }

            }
        }

        binding.libUserLayoutFamilyCardGetNotifyDialogDesc2.apply {
            val keyWords = "    亲情卡完整使用说明请可查看《亲情卡使用说明》"
            val positionArray = position("《亲情卡使用说明》", keyWords)
            val desc = SpannableStringBuilder(keyWords).apply {
                val span = object : StyleSpan(android.graphics.Typeface.NORMAL) {
                    override fun updateDrawState(ds: TextPaint) {
                        super.updateDrawState(ds)
                        ds.color = Color.parseColor("#046626")
                        ds.isUnderlineText = false
                        ds.clearShadowLayer()
                    }
                }
                setSpan(object : ClickableSpan() {
                    override fun onClick(view: View) {
                        ARouter.getInstance().build(Router.ActivityScope.websiteAct)
                            .withString(CommonConstant.BundleKey.TITLE, "亲情卡使用说明")
                            .withString(CommonConstant.BundleKey.TURN_URL, getFamilyUseRedMeProtocol())
                            .navigation()
                    }
                }, positionArray[0], positionArray[1], Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                setSpan(span, positionArray[0], positionArray[1], Spanned.SPAN_INCLUSIVE_INCLUSIVE)
            }

            //必写 不然点击事件无效
            movementMethod = LinkMovementMethod.getInstance()
            text = desc
        }

        binding.libUserLayoutFamilyCardGetNotifyDialogAgreementCheckDesc.apply {
            val keyWords = "勾选表示已阅读并同意《西西弗亲情卡服务协议》"
            val positionArray = position("《西西弗亲情卡服务协议》", keyWords)
            val desc = SpannableStringBuilder(keyWords).apply {
                val span = object : StyleSpan(android.graphics.Typeface.NORMAL) {
                    override fun updateDrawState(ds: TextPaint) {
                        super.updateDrawState(ds)
                        ds.color = Color.parseColor("#DFA450")
                        ds.isUnderlineText = false
                        ds.clearShadowLayer()
                    }
                }
                setSpan(object : ClickableSpan() {
                    override fun onClick(view: View) {
                        // 领取亲情卡提示协议链接跳转
                        ARouter.getInstance().build(Router.ActivityScope.websiteAct)
                            .withString(CommonConstant.BundleKey.TITLE, "西西弗亲情卡服务协议")
                            .withString(CommonConstant.BundleKey.TURN_URL, getFamilyCardServiceProtocol())
                            .navigation()
                    }
                }, positionArray[0], positionArray[1], Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
                setSpan(span, positionArray[0], positionArray[1], Spanned.SPAN_INCLUSIVE_INCLUSIVE)
            }

            //必写 不然点击事件无效
            movementMethod = LinkMovementMethod.getInstance()
            text = desc
        }

        binding.libUserLayoutFamilyCardGetNotifyDialogCancel.setRepeatClickListener {
            mDialog.dismiss()
        }

        binding.libUserLayoutFamilyCardGetNotifyDialogOk.setRepeatClickListener {
            //跳转设置支付密码
            mDialog.dismiss()
            block?.invoke(true)
        }


        val window: Window? = mDialog.dialog?.window
        window?.setWindowAnimations(R.style.lib_framework_theme_dialog_scale_animation)
    }.open(mFragmentManager)
}

/**
 * 领取亲情卡，注销提示
 */
fun showFamilyCardLogoffNotifyDialog(
    mFragmentManager: FragmentManager,
    block: ((Boolean) -> Unit)? = null,
) {
    SisypheFragmentDialog(
        null,
        layoutRes = R.layout.lib_user_layout_family_card_logoff_notify_dialog,
        isCanceledOnTouchOutside = true
    ) { _, mView, mDialog ->
        val binding = LibUserLayoutFamilyCardLogoffNotifyDialogBinding.bind(mView)

        binding.libUserLayoutFamilyCardLogoffNotifyDialogDesc1.apply {
            val keyWords = "注销操作完成后，该亲情卡将无法再使用，且无法恢复，请谨慎操作；"
            val positionArray = position("该亲情卡将无法再使用，且无法恢复", keyWords)
            val desc = SpannableStringBuilder(keyWords).apply {
                val span = object : StyleSpan(android.graphics.Typeface.BOLD) {
                    override fun updateDrawState(ds: TextPaint) {
                        super.updateDrawState(ds)
                        ds.color = Color.parseColor("#000000")
                        ds.isUnderlineText = false
                        ds.clearShadowLayer()
                    }
                }
                setSpan(span, positionArray[0], positionArray[1], Spanned.SPAN_INCLUSIVE_INCLUSIVE)
            }
            text = desc
        }

        binding.libUserLayoutFamilyCardLogoffNotifyDialogCancel.setRepeatClickListener {
            mDialog.dismiss()
        }

        binding.libUserLayoutFamilyCardLogoffNotifyDialogOk.setRepeatClickListener {
            block?.invoke(true)
            mDialog.dismiss()
        }

        val window: Window? = mDialog.dialog?.window
        window?.setWindowAnimations(R.style.lib_framework_theme_dialog_scale_animation)
    }.open(mFragmentManager)
}

/**
 * 领取亲情卡，成功提示
 */
fun showFamilyCardGetSuccessNotifyDialog(
    mFragmentManager: FragmentManager,
    bean: FamilyCardPickupGiftResponse.DataBean?
) {
    SisypheFragmentDialog(
        null,
        layoutRes = R.layout.lib_user_layout_family_card_get_success_notify_dialog,
        isCanceledOnTouchOutside = true
    ) { _, mView, mDialog ->
        val binding = LibUserLayoutFamilyCardGetSuccessNotifyDialogBinding.bind(mView)

        binding.libUserLayoutFamilyCardGetSuccessNotifyDialogCardCover.loadSrcImage(
            url = bean?.frontImgAddr ?: "",
            placeResource = R.drawable.lib_framework_card_pld,
            errorResource = R.drawable.lib_framework_card_pld
        )

        binding.libUserLayoutFamilyCardGetSuccessNotifyDialogCommit.setRepeatClickListener {
            EventBus.getDefault().post(CardPackagesUpdateEvent(bean?.certificateCode))
            mDialog.dismiss()
        }


        val window: Window? = mDialog.dialog?.window
        window?.setWindowAnimations(R.style.lib_framework_theme_dialog_scale_animation)
    }.open(mFragmentManager)

}


/**
 * 每日限额
 */
fun showFamilyCardTodayLimitDialog(
    mFragmentManager: FragmentManager,
    block: ((String, Boolean) -> Unit)?
) {
    SisypheFragmentDialog(
        null,
        layoutRes = R.layout.lib_user_layout_family_card_today_limit_dialog,
        isCanceledOnTouchOutside = true
    ) { _, mView, mDialog ->
        val binding = LibUserLayoutFamilyCardTodayLimitDialogBinding.bind(mView)

        binding.libUserLayoutFamilyCardTodayLimitDialogCheck.setOnCheckedChangeListener { _, isChecked ->
            binding.libUserLayoutFamilyCardTodayLimitDialogContainer.apply {
                visibility = if (isChecked) {
                    View.VISIBLE
                } else {
                    View.INVISIBLE
                }
            }
            binding.libUserLayoutFamilyCardTodayLimitDialogOk.apply {
                val limitValue = binding.libUserLayoutFamilyCardTodayLimitDialogValue.text.toString().trim()
                isEnabled = if (limitValue == "" && isChecked) {
                    setTextColor(Color.parseColor("#999999"))
                    false
                } else {
                    setTextColor(Color.parseColor("#046626"))
                    true
                }
            }
        }

        binding.libUserLayoutFamilyCardTodayLimitDialogValue.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                try {
                    val editor = binding.libUserLayoutFamilyCardTodayLimitDialogValue
                    editor.removeTextChangedListener(this)
                    val inputValue: String = editor.text.toString()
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

                    binding.libUserLayoutFamilyCardTodayLimitDialogOk.apply {
                        val limitValue = binding.libUserLayoutFamilyCardTodayLimitDialogValue.text.toString()
                        isEnabled = if (limitValue == "" && binding.libUserLayoutFamilyCardTodayLimitDialogCheck.isChecked) {
                            setTextColor(Color.parseColor("#999999"))
                            false
                        } else {
                            setTextColor(Color.parseColor("#046626"))
                            true
                        }
                    }

                    if (editor.text.toString().isNotEmpty()) {
                        binding.libUserLayoutFamilyCardTodayLimitDialogValue.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16f)
                    } else {
                        binding.libUserLayoutFamilyCardTodayLimitDialogValue.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f)
                    }
                    return
                } catch (e: Exception) {
                    e.printStackTrace()
                    binding.libUserLayoutFamilyCardTodayLimitDialogValue.addTextChangedListener(this)
                }
            }

        })



        binding.libUserLayoutFamilyCardTodayLimitDialogCancel.setRepeatClickListener {
            mDialog.dismiss()
        }

        binding.libUserLayoutFamilyCardTodayLimitDialogOk.apply {
            setRepeatClickListener {
                if (binding.libUserLayoutFamilyCardTodayLimitDialogCheck.isChecked) {
                    var limitValue = binding.libUserLayoutFamilyCardTodayLimitDialogValue.text.toString()
                    val limitMoney = if (limitValue == "") {
                        "0"
                    } else {
                        limitValue.replace(",", "")
                    }
                    if (limitMoney.toDouble().toInt() < 1) {
                        context.toast("每日消费限额不能低于 1 元")
                    } else if (limitMoney.toDouble().toInt() > 5000) {
                        context.toast("每日消费限额不能超过 5000 元")
                    } else {
                        block?.invoke(limitMoney, binding.libUserLayoutFamilyCardTodayLimitDialogCheck.isChecked)
                        mDialog.dismiss()
                    }
                } else {
                    block?.invoke("0", binding.libUserLayoutFamilyCardTodayLimitDialogCheck.isChecked)
                    mDialog.dismiss()
                }

            }
        }

        val window: Window? = mDialog.dialog?.window
        window?.setWindowAnimations(R.style.lib_framework_theme_dialog_scale_animation)
    }.open(mFragmentManager)
}

/**
 * 注销亲情卡身份验证
 */
fun showFamilyCardLogoffDialog(
    mFragmentManager: FragmentManager,
    block: ((Int, String?) -> Unit)?
) {
    SisypheFragmentDialog(
        null,
        layoutRes = R.layout.lib_user_layout_family_card_logoff_dialog,
        isCanceledOnTouchOutside = true
    ) { _, mView, mDialog ->
        val binding = LibUserLayoutFamilyCardLogoffDialogBinding.bind(mView)

        binding.libUserLayoutFamilyCardLogoffDialogVerificationPhone.text =
            String.format("%s %s", Cache.userInfo?.phoneAreaCode?.alias ?: "", dealPhone2AddStar(StringBuilder(Cache.userInfo?.phone ?: "")))
        binding.libUserLayoutFamilyCardLogoffDialogVerificationCode.addTextChangedListener {
            val codeStr = (binding.libUserLayoutFamilyCardLogoffDialogVerificationCode.text ?: "").toString()

            binding.libUserLayoutFamilyCardTodayLimitDialogOk.apply {
                if (codeStr.isEmpty()) {
                    this.setBackgroundResource(R.drawable.lib_framework_shape_gray_right_bottom_corners_12)
                    this.setTextColor(Color.parseColor("#999999"))
                    this.isEnabled = false
                } else {
                    this.setBackgroundResource(R.drawable.lib_framework_shape_green_right_bottom_corners_12)
                    this.setTextColor(Color.parseColor("#FFFFFF"))
                    this.isEnabled = true
                }
            }
        }

        binding.libUserLayoutFamilyCardLogoffDialogSendCode.setRepeatClickListener {
            block?.invoke(1, null)
        }

        binding.libUserLayoutFamilyCardTodayLimitDialogCancel.setRepeatClickListener {
            mDialog.dismiss()
        }

        binding.libUserLayoutFamilyCardTodayLimitDialogOk.setRepeatClickListener {
            mDialog.dismiss()
        }


        val window: Window? = mDialog.dialog?.window
        window?.setWindowAnimations(R.style.lib_framework_theme_dialog_scale_animation)
    }.open(mFragmentManager)
}

/**
 * 定位匹配字符所在的位置
 *
 * @return associatedKeyWord 在 keyWord 中的位置
 */
private fun position(associatedKeyWord: String, keyWord: String): Array<Int> {
    val array = arrayOf(0, 0)
    array[0] = keyWord.indexOf(associatedKeyWord)
    array[1] = array[0] + associatedKeyWord.length
    return array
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
 * 数字格式化
 */
fun getDecimalFormattedString(value: String): String {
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