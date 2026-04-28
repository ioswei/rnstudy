package com.sisyphe.read.view

import android.animation.ObjectAnimator
import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.animation.addListener
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.haibin.calendarview.CalendarView
import com.pocket.doraemon.screenHeight
import com.pocket.doraemon.statusBarHeight
import com.sisyphe.framework.append
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.getAmountFormatDay
import com.sisyphe.framework.getSpecialDayName
import com.sisyphe.framework.toWeek
import com.sisyphe.gaea.pojo.request.CalendarListRequest
import com.sisyphe.gaea.pojo.response.SpecialCalendarListResponse
import com.sisyphe.mobile.databinding.LibReadViewSolarCalendarViewBinding
import com.sisyphe.toolkit.judgeIsThisMonth
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


/**
 * 日历
 * 复制NativeCalendarActivity里面的日历
 */
class SolarCalenderView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context) {

    private val mBinding: LibReadViewSolarCalendarViewBinding
    private var todayTimestamp = 0L
    private var mClickListener: ClickListener? = null

    /**
     * 防重复点击标志位
     */
    private var mClickMillis = 0L

    /**
     * 年月周日
     */
    private val selectDate = mutableMapOf<CalendarType, String>()

    private val sdf1 by lazy { SimpleDateFormat("yyyyMMdd", Locale.CHINA) }

    private val monthSdf by lazy { SimpleDateFormat("yyyy-MM", Locale.CHINA) }

    open class CalendarType {
        object Festival : CalendarType()
        object Year : CalendarType()
        object Month : CalendarType()
        object Week : CalendarType()
        object Day : CalendarType()
    }

    init {
        mBinding = LibReadViewSolarCalendarViewBinding.inflate(LayoutInflater.from(context), this, true)
        focusCardViewViewModel.getSystemTime().observe(activity) {
            val response = it.response
            if (null != response) {
                todayTimestamp = response.data
                val todayCalendar = Calendar.getInstance(Locale.CHINA).apply {
                    timeInMillis = todayTimestamp
                }
                initDatePickerLayout(todayCalendar) { year, month, day ->
                    val selectCalendar = Calendar.getInstance(Locale.CHINA).apply {
                        this.set(year, month - 1, day)
                    }
                    mClickListener?.chooseCalender(selectCalendar)

                }
            }
        }
        mBinding.libReadViewSolarCalendarViewBg.setOnClickListener {
            animateHideDatePicker()
        }
    }


    /**
     * 初始化日期选择器
     */
    private fun initDatePickerLayout(calendar: Calendar, block: (Int, Int, Int) -> Unit) {
        setRepeatClickListener { animateHideDatePicker() }
        visibility = GONE

        with(mBinding.libReadActivityNativeCalendarDatePickerTitle) {
            layoutParams = (this.layoutParams as LayoutParams).apply {
                setMargins(0, statusBarHeight(), 0, 0)
            }
        }

        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        if (2023 == year && 1 == month) {
            mBinding.libReadActivityNativeCalendarDatePickerLeftArrow.visibility = View.GONE
        } else {
            mBinding.libReadActivityNativeCalendarDatePickerLeftArrow.visibility = View.VISIBLE
        }

        with(mBinding.libReadActivityNativeCalendarCalendarView) {
            mBinding.libReadActivityNativeCalendarDatePickerMonth.text = String.format("%d年%d月", year, month)

            setSelectStartCalendar(year, month, day)

            setRange(2023, 1, 1, year, month, day)

            setOnCalendarSelectListener(object : CalendarView.OnCalendarSelectListener {
                override fun onCalendarOutOfRange(calendar: com.haibin.calendarview.Calendar?) {
                    if (!isDoubleClick()) {
                        Toast.makeText(context, "日期还没到，先看看别的吧", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onCalendarSelect(calendar: com.haibin.calendarview.Calendar?, isClick: Boolean) {
                    val mYear = calendar?.year ?: 0
                    val mMonth = calendar?.month ?: 0
                    val mWeek = calendar?.week ?: 0
                    val mDay = calendar?.day ?: 0

                    initSelectDate(
                        festival = "${mYear}-${mMonth.append()}-${mDay.append()}".getSpecialDayName(), year = mYear.toString(),
                        month = mMonth.toString(), week = mWeek.toWeek(), day = mDay.toString()
                    )

                    block(mYear, mMonth, mDay)
                }
            })

            setOnMonthChangeListener { mYear, mMonth ->
                mBinding.libReadActivityNativeCalendarDatePickerMonth.text = String.format("%d年%d月", mYear, mMonth)

                //获取特殊日期
                getSpecialDayList(year = mYear, month = mMonth)

                if (2023 == mYear && 1 == mMonth) {
                    mBinding.libReadActivityNativeCalendarDatePickerLeftArrow.visibility = GONE
                } else {
                    mBinding.libReadActivityNativeCalendarDatePickerLeftArrow.visibility = VISIBLE
                }

                mBinding.libReadActivityNativeCalendarDatePickerRightArrow.visibility =
                    if (todayTimestamp.judgeIsThisMonth(year = mYear, month = mMonth)) GONE else VISIBLE
            }

            mBinding.libReadActivityNativeCalendarDatePickerRightArrow.visibility = GONE

            mBinding.libReadActivityNativeCalendarDatePickerLeftArrow.setRepeatClickListener {
                this.scrollToPre(true)
            }
            mBinding.libReadActivityNativeCalendarDatePickerRightArrow.setRepeatClickListener {
                this.scrollToNext(true)
            }
        }

        //获取特殊日期
        getSpecialDayList(year = year, month = month)
    }


    private fun initSelectDate(festival: String, year: String, month: String, week: String, day: String) {
        selectDate[CalendarType.Festival] = festival
        selectDate[CalendarType.Year] = year
        selectDate[CalendarType.Month] = month
        selectDate[CalendarType.Week] = week
        selectDate[CalendarType.Day] = day
    }

    /**
     * 获取某个月的特殊日
     *
     * @param month 需要请求的月
     */
    private fun getSpecialDayList(year: Int, month: Int) {
        focusCardViewViewModel.getCalendarSpecialDayList(CalendarListRequest(dateList = month.toString().getAmountFormatDay(year = year))).observe(activity) {
            val response = it.response
            if (null != response) {
                val specialDayList = response.data
                signSpecialDay(specialDayList)
            }
        }
    }

    private fun signSpecialDay(specialDayList: List<SpecialCalendarListResponse.SpecialDayEntity>) {
        val map = mutableMapOf<String, com.haibin.calendarview.Calendar>()
        specialDayList.forEach {
            if (it.whetherThereIsSpecialDay) {
                val time = sdf1.format(it.calendarDate)
                map[time] = com.haibin.calendarview.Calendar().apply {
                    year = time.substring(0..3).toInt()
                    month = time.substring(4..5).toInt()
                    day = time.substring(6..7).toInt()
                    schemeColor = Color.parseColor("#DFA450")
                    scheme = it.specialDay
                }
            }
        }

        mBinding.libReadActivityNativeCalendarCalendarView.addSchemeDate(map)
    }


    /**
     * 动画显示日期选择器
     */
    fun animateShowDatePicker(time: Long? = 0L) {
        ObjectAnimator.ofFloat(mBinding.libReadActivityNativeCalendarDatePickerView, "translationY", -screenHeight.toFloat(), 0.0F)
            .apply {
                duration = 500
                interpolator = DecelerateInterpolator()
                addListener(
                    onStart = {
                        visibility = View.VISIBLE
                    }
                )
            }
            .start()


        //滑动到选择的页面
        time?.let {
            if (time != 0L) {
                val calendar = Calendar.getInstance(Locale.CHINA).apply {
                    timeInMillis = time
                }
                scrollToTargetCalendar(calendar)
                val year = calendar[Calendar.YEAR]
                val month = calendar[Calendar.MONTH] + 1 // 月份从0开始计数，需要加1
                getSpecialDayList(year = year, month)
            }
        }
    }


    /**
     * 动画隐藏日期选择器
     */
    fun animateHideDatePicker() {
        ObjectAnimator.ofFloat(mBinding.libReadActivityNativeCalendarDatePickerView, "translationY", 0.0F, -screenHeight.toFloat())
            .apply {
                duration = 500
                interpolator = AccelerateInterpolator()
                addListener(
                    onEnd = {
                        visibility = View.GONE
                    }
                )
            }
            .start()
    }


    /**
     * 日历选择器滚动到指定日期
     * @param calendar 指定日期
     */
    private fun scrollToTargetCalendar(calendar: Calendar) {
        mBinding.libReadActivityNativeCalendarCalendarView.scrollToCalendar(
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.DATE),
            true,
        )

        mBinding.libReadActivityNativeCalendarDatePickerRightArrow.visibility = if (calendar.judgeIsThisMonth()) View.GONE else View.VISIBLE
    }


    /**
     * 判断给定的 Calendar 是否是当前月
     */
    private fun Calendar.judgeIsThisMonth(): Boolean {
        return monthSdf.format(todayTimestamp) == monthSdf.format(this.timeInMillis)
    }


    fun setCalenderClickListener(clickListener: ClickListener) {
        mClickListener = clickListener
    }

    interface ClickListener {
        fun chooseCalender(calendar: Calendar)
    }

    private fun isDoubleClick(): Boolean {
        val currentMillis = System.currentTimeMillis()
        if (currentMillis - mClickMillis < 800) {
            return true
        }
        mClickMillis = currentMillis
        return false
    }
}

