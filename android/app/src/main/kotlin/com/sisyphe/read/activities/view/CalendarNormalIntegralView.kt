package com.sisyphe.read.activities.view

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.gaea.pojo.response.CalendarEasterEggResponse
import com.sisyphe.mobile.databinding.LibReadLayoutCalendarNormalIntegralBinding

class CalendarNormalIntegralView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibReadLayoutCalendarNormalIntegralBinding.inflate(LayoutInflater.from(context), this, true)

    init {

    }

    fun insert(integralEntity: CalendarEasterEggResponse.IntegralEntity?) {
    }

}