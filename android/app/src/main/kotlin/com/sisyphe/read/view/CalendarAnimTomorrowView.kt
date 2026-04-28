package com.sisyphe.read.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.gaea.entity.ContentTomorrowEntityResponse
import com.sisyphe.mobile.databinding.LibReadViewCalendarAnimTomorrowViewBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import java.util.Calendar


/**
 * 显示明天的提示
 */
class CalendarAnimTomorrowView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), CoroutineScope by MainScope() {

    private var mBinding: LibReadViewCalendarAnimTomorrowViewBinding

    init {
        mBinding = LibReadViewCalendarAnimTomorrowViewBinding.inflate(LayoutInflater.from(context), this, true)
    }


    fun setData(contentTomorrowEntity: ContentTomorrowEntityResponse) {
        val calendar = Calendar.getInstance()
        val year: Int = calendar.get(Calendar.YEAR)
        mBinding.libReadViewCalendarAnimTomorrowViewTitle.text = String.format("今天是%s年第", year)
        //当前是今年多少天
        mBinding.libReadViewCalendarAnimTomorrowViewTitleCount.text = contentTomorrowEntity.data.dayOfYear.toString()
    }


}

