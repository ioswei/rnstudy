package com.sisyphe.read.activities.view

import android.content.Context
import android.util.AttributeSet
import android.util.TypedValue
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.gaea.pojo.response.CalendarEasterEggResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibReadLayoutCalendarDragonIntegralBinding

class CalendarDragonIntegralView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibReadLayoutCalendarDragonIntegralBinding.inflate(LayoutInflater.from(context), this, true)

    init {

    }

    fun insert(integralEntity: CalendarEasterEggResponse.IntegralEntity?, prizeTitle: String?) {
        if (null != integralEntity) {
            if (2 < integralEntity.integralStr.length) {
                binding.libReadLayoutCalendarDragonMoney.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 24f)
            } else {
                binding.libReadLayoutCalendarDragonMoney.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 32f)
            }
            binding.libReadLayoutCalendarDragonMoney.text = String.format("%s", integralEntity.integralStr)
            binding.libReadLayoutCalendarDragonIntegralIcon.setImageResource(R.mipmap.lib_read_ic_dragon_integral_bg)
            binding.libReadLayoutCalendarDragonTitle.text = String.format("%s", prizeTitle)
        }
    }

}