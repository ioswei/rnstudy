package com.sisyphe.culture.activity.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.mobile.databinding.LibCultureLayoutCultureApplyConfirmNonRealNameBinding
import com.sisyphe.framework.Cache
import java.util.Locale

/**
 * 文化活动报名确认页添加非实名报名人 View
 */
class CultureApplyConfirmNonRealNameView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding: LibCultureLayoutCultureApplyConfirmNonRealNameBinding = LibCultureLayoutCultureApplyConfirmNonRealNameBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        binding.libCultureLayoutCultureApplyConfirmNonRealNameNumberView.visibility = View.GONE
        binding.libCultureLayoutCultureApplyConfirmNonRealNameApplyPhone.text = String.format("%s", Cache.userInfo?.phone)
    }

    fun setMaxApplyNumber(applyNumber: UInt) {
        binding.libCultureLayoutCultureApplyConfirmNonRealNameApplyNumberDescription.text = String.format(Locale.CHINA, "本次活动单ID最多可报名%d人", applyNumber.toInt())
        binding.libCultureLayoutCultureApplyConfirmNonRealNameDescription.text = String.format(Locale.CHINA, "1个ID可换\u0020%d\u0020张入场券", 1)

        if (1u < applyNumber) {
            binding.libCultureLayoutCultureApplyConfirmNonRealNameNumberView.visibility = View.VISIBLE
        }

        binding.libCultureLayoutCultureApplyConfirmNonRealNameStepView.apply {
            setMin(1)
            setMax(applyNumber.toInt())
            text(1)

            setOnCounterListener(
                onSub = {
                    binding.libCultureLayoutCultureApplyConfirmNonRealNameDescription.text = String.format(Locale.CHINA, "1个ID可换\u0020%d\u0020张入场券", it)
                },
                onAdd = {
                    binding.libCultureLayoutCultureApplyConfirmNonRealNameDescription.text = String.format(Locale.CHINA, "1个ID可换\u0020%d\u0020张入场券", it)
                }
            )
        }
    }

    fun getApplyName() = binding.libCultureLayoutCultureApplyConfirmNonRealNameApplyName.text.toString().trim()

    fun getApplyNumber() = binding.libCultureLayoutCultureApplyConfirmNonRealNameStepView.getViewVal()
}