package com.sisyphe.read.activities.delegate

import com.sisyphe.gaea.pojo.response.CalendarAnimActivityAllConfigResponse
import com.sisyphe.gaea.pojo.response.CalendarAnimGuideConfigResponse
import com.sisyphe.gaea.pojo.response.CalendarEasterEggResponse
import com.sisyphe.read.activities.dialog.CalendarBadEasterEggDialog
import com.sisyphe.read.activities.dialog.CalendarSeries

interface ICalendarAnimActivityLauncher {

    /**
     * 开启阅历彩蛋弹窗
     */
    fun openEasterEggDialog(calendarEasterEggEntity: CalendarEasterEggResponse.CalendarEasterEggEntity)

    /**
     * 开启坏彩蛋弹窗
     */
    fun openBadEasterEggDialog(badType: CalendarBadEasterEggDialog.BadType)

    /**
     * 更新阅历主题
     *
     * @param calendarSeries [CalendarSeries.NORMAL] [CalendarSeries.DRAGON]
     */
    fun updateCalendarTheme(calendarSeries: CalendarSeries)

    /**
     * 更新阅历主题
     *
     * @param isChooseFirstTheme [CalendarSeries.NORMAL] [CalendarSeries.DRAGON]
     */
    fun updateCalendarTheme(isChooseFirstTheme: Boolean)

    /**
     * 更新ui
     */
    fun updateCalendarGuideConfigTheme(data: CalendarAnimGuideConfigResponse.CalendarEasterEggEntity)

    /**
     * 阅历欢迎弹窗关闭事件
     */
    fun onCalendarWelcomeDialogDismissed()

    /**
     * 阅历时光机弹窗关闭事件
     */
    fun onCalendarTimeMachineDialogDismissed()

    /**
     * 进入阅历主页
     */
    fun initMainCalendarView()

    fun updateAllActivityConfig(data: CalendarAnimActivityAllConfigResponse.CalendarActivityAllEntity)

    /**
     * 清理文件夹
     */
    fun cleanFile()

    /**
     * 打开彩蛋成功
     */
    fun openEasterEggSuccess()

    /**
     * 打开彩蛋失败
     */
    fun openEasterEggFailed()

}