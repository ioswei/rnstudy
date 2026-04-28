package com.sisyphe.read.activities.delegate

import com.sisyphe.read.activities.dialog.CalendarSeries
import com.sisyphe.read.activities.dialog.CalendarTimeMachineDialog

interface ICalendarAnimActivity {

    /**
     * 请求福利彩蛋数据
     */
    fun requestEasterEggData(activityId: Int, calendarType: Int)

    /**
     * 请求阅历主题
     */
    fun requestCalendarTheme()

    /**
     * 开启阅历欢迎弹窗
     *
     * @param calendarSeries 阅历类型 [CalendarSeries.NORMAL] [CalendarSeries.DRAGON]
     */
    fun openCalendarWelcomeDialog(calendarSeries: CalendarSeries)

    /**
     * 开启阅历时光机
     *
     * @param calendarTime 阅历时光机 [CalendarTimeMachineDialog.CalendarTime.PAST] [CalendarTimeMachineDialog.CalendarTime.FUTURE]
     */
    fun openCalendarTimeMachineDialog(calendarTime: CalendarTimeMachineDialog.CalendarTime)

    /**
     * 请求阅历引导配置
     */
    fun requestCalendarConfig()

    /**
     * 请求活动配置
     */
    fun requestCalendarActivityConfig()

    /**
     * 请求区域动画配置
     */
    fun requestCalendarAnimConfig()


    /**
     * 请求玩法动画全部配置
     */
    fun requestCalendarAnimActivityAllConfig()

}