package com.sisyphe.framework.view

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.widget.TextView
import com.haibin.calendarview.WeekBar
import com.sisyphe.framework.R

class FootprintCalendarWeekBar(context: Context?) : WeekBar(context) {

    init {
        LayoutInflater.from(context).inflate(R.layout.lib_framework_native_calendar_week_bar, this, true);
        setBackgroundColor(Color.parseColor("#F7F7F7"))
    }

    /**
     * 当周起始发生变化，使用自定义布局需要重写这个方法，避免出问题
     *
     * @param weekStart 周起始
     */
    override fun onWeekStartChange(weekStart: Int) {
        for (i in 0 until childCount) {
            (getChildAt(i) as TextView).text = getWeekString(i, weekStart)
        }
    }

    /**
     * 或者周文本，这个方法仅供父类使用
     *
     * @param index     index
     * @param weekStart weekStart
     * @return 或者周文本
     */
    private fun getWeekString(index: Int, weekStart: Int): String {
        val weeks = mutableListOf("周日", "周一", "周二", "周三", "周四", "周五", "周六")
        if (weekStart == 1) {
            return weeks[index]
        }
        return if (weekStart == 2) {
            weeks[if (index == 6) 0 else index + 1]
        } else weeks[if (index == 0) 6 else index - 1]
    }
}