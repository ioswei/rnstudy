package com.sisyphe.read.activities.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.pojo.response.CalendarEasterEggResponse
import com.sisyphe.mobile.databinding.LibReadLayoutCalendarCustomBinding

class CalendarCustomView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibReadLayoutCalendarCustomBinding.inflate(LayoutInflater.from(context), this, true)

    fun insert(textResEntity: CalendarEasterEggResponse.TextResEntity?) {
        if (null != textResEntity) {
            binding.libReadLayoutCalendarCustomMainPoster.loadSrcImage(textResEntity.imgUrl)
        }
    }

}