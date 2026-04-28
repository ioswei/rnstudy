package com.sisyphe.order.widget.dialog

import android.graphics.Color
import android.graphics.Typeface
import android.text.Html
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.Window
import androidx.annotation.StyleRes
import androidx.fragment.app.FragmentManager
import com.poseidon.Poseidon
import com.sisyphe.comments.view.CustomTypefaceSpan
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.SisypheFragmentDialog
import com.sisyphe.gaea.pojo.response.OrderRetainInfoResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibOrderDialogCashierRetainBinding
import com.sisyphe.mobile.databinding.LibOrderDialogIntegralOrderRetainBinding
import com.sisyphe.mobile.databinding.LibOrderDialogOrderRetainBinding
import com.sisyphe.toolkit.CommonConstant
import java.io.File


/**
 * 显示积分订单挽留弹窗
 */
fun showIntegralOrderRetain(
    mFragmentManager: FragmentManager,
    @StyleRes
    animStyle: Int? = R.style.lib_framework_theme_dialog_scale_animation,
    block: ((Boolean) -> Unit)? = null,
) {
    SisypheFragmentDialog(
        null,
        layoutRes = R.layout.lib_order_dialog_integral_order_retain,
        isCanceledOnTouchOutside = true
    ) { _, mView, mDialog ->
        val binding = LibOrderDialogIntegralOrderRetainBinding.bind(mView)
        binding.libOrderDialogOrderRetainCancel.apply {
            setRepeatClickListener {
                mDialog.dismiss()
                block?.invoke(true)
            }
        }
        binding.libOrderDialogOrderRetainCommit.apply {
            setRepeatClickListener {
                mDialog.dismiss()
                block?.invoke(false)
            }
        }
        val window: Window? = mDialog.dialog?.window
        animStyle?.let { window?.setWindowAnimations(it) }
    }.open(mFragmentManager)
}

/**
 * 显示订单挽留弹窗
 */
fun showActivityOrderRetain(
    mFragmentManager: FragmentManager,
    @StyleRes
    animStyle: Int? = R.style.lib_framework_theme_dialog_scale_animation,
    retainInfo: OrderRetainInfoResponse.DataBean,
    block: ((Boolean) -> Unit)? = null,
) {
    SisypheFragmentDialog(
        null,
        layoutRes = R.layout.lib_order_dialog_order_retain,
        isCanceledOnTouchOutside = true
    ) { _, mView, mDialog ->
        val binding = LibOrderDialogOrderRetainBinding.bind(mView)


        binding.libOrderDialogOrderRetainText.apply {
            // 取消订单提示(本单已享限时优惠金额34.00元，取消订单将放弃该优惠，确定继续操作吗？)
            val hightLightText = retainInfo.highlight
            text = if (hightLightText.isEmpty()) {
                retainInfo.copywriting
            } else {
                val splitValArray = retainInfo.copywriting.split(hightLightText)

                val mainText1 = splitValArray[0]
                val mainText2 = splitValArray[1]

                val startPosition = mainText1.length
                val endPosition = startPosition + hightLightText.length
                val pageNumStr = "${mainText1}${hightLightText}${(mainText2)}"
                val mSpannableStringBuilder = SpannableStringBuilder(pageNumStr)
//                val mCustomFont = context.resources.getFont(R.font.lego_internal_source_han_serif_cn_bold)
                val fontPath = Poseidon.getString(CommonConstant.SpKey.NotoSerifSC_Bold, "")
                if (fontPath.isNotEmpty() && File(fontPath).exists() && File(fontPath).isFile) {
                    val mCustomFont = Typeface.createFromFile(fontPath)
                    mSpannableStringBuilder.setSpan(
                        CustomTypefaceSpan(pageNumStr, mCustomFont),
                        startPosition,
                        endPosition,
                        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                } else {
                    mSpannableStringBuilder.setSpan(
                        CustomTypefaceSpan(pageNumStr, Typeface.SERIF),
                        startPosition,
                        endPosition,
                        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                }

                mSpannableStringBuilder.setSpan(
                    ForegroundColorSpan(Color.parseColor("#C50000")),
                    startPosition,
                    endPosition,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                mSpannableStringBuilder
            }
        }
        binding.libOrderDialogOrderRetainCancel.apply {
            setRepeatClickListener {
                mDialog.dismiss()
                block?.invoke(true)
            }
        }
        binding.libOrderDialogOrderRetainCommit.apply {
            setRepeatClickListener {
                mDialog.dismiss()
                block?.invoke(false)
            }
        }
        val window: Window? = mDialog.dialog?.window
        animStyle?.let { window?.setWindowAnimations(it) }
    }.open(mFragmentManager)
}

/**
 * 显示收银台挽留弹窗
 */
fun showOrderCashierRetain(
    mFragmentManager: FragmentManager,
    @StyleRes
    animStyle: Int? = R.style.lib_framework_theme_dialog_scale_animation,
    retainInfo: OrderRetainInfoResponse.DataBean?,
    block: ((Boolean) -> Unit)? = null,
) {
    SisypheFragmentDialog(
        null,
        layoutRes = R.layout.lib_order_dialog_cashier_retain,
        isCanceledOnTouchOutside = true
    ) { _, mView, mDialog ->
        val binding = LibOrderDialogCashierRetainBinding.bind(mView)


        binding.libOrderDialogCashierRetainText.apply {
            // 取消订单提示(本单已享限时优惠金额34.00元，取消订单将放弃该优惠，确定继续操作吗？)
            if (retainInfo != null) {
                val hightLightText = retainInfo.highlight
                text = if (hightLightText.isEmpty()) {
                    retainInfo.copywriting
                } else {
                    val splitValArray = retainInfo.copywriting.split(hightLightText)

                    val mainText1 = splitValArray[0]
                    val mainText2 = splitValArray[1]
                    Html.fromHtml(
                        "<html>${mainText1} <font color=\"#C50000\">${hightLightText}</font> ${mainText2}</html>",
                        0
                    )
                }
            } else {
                text = "您的订单会保留一段时间，请尽快完成支付"
            }

        }
        binding.libOrderDialogCashierRetainCancel.apply {
            setRepeatClickListener {
                mDialog.dismiss()
                block?.invoke(true)
            }
        }
        binding.libOrderDialogCashierRetainCommit.apply {
            setRepeatClickListener {
                mDialog.dismiss()
                block?.invoke(false)
            }
        }
        val window: Window? = mDialog.dialog?.window
        animStyle?.let { window?.setWindowAnimations(it) }
    }.open(mFragmentManager)
}