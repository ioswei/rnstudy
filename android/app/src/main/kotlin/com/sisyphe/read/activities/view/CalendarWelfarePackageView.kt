package com.sisyphe.read.activities.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.mobile.databinding.LibReadLayoutCalendarWelfarePackageBinding

class CalendarWelfarePackageView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibReadLayoutCalendarWelfarePackageBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        binding.libReadLayoutCalendarWelfarePackageCoverImage.layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT).apply {
            leftToLeft = LayoutParams.PARENT_ID
            rightToRight = LayoutParams.PARENT_ID
            topToTop = LayoutParams.PARENT_ID
        }
    }

    fun insert(couponPackageUrl: String?) {
        binding.libReadLayoutCalendarWelfarePackageCoverImage.loadSrcImage(
            url = couponPackageUrl ?: ""
        )
    }

}