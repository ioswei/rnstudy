package com.sisyphe.read.activities.delegate

import androidx.activity.viewModels
import com.gaea.viewModel.FocusCardViewViewModel
import com.gaea.viewModel.ReadViewModel
import com.poseidon.Poseidon
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.gaea.pojo.request.CalendarEasterEggRequest
import com.sisyphe.read.activities.CalendarAnimActivity
import com.sisyphe.read.activities.dialog.CalendarBadEasterEggDialog
import com.sisyphe.read.activities.dialog.CalendarEasterEggTipsDialog
import com.sisyphe.read.activities.dialog.CalendarSeries
import com.sisyphe.read.activities.dialog.CalendarTimeMachineDialog
import com.sisyphe.toolkit.CommonConstant

class CalendarAnimActivityDelegate(private val delegate: CalendarAnimActivity, private val calendarAnimActivityLauncher: ICalendarAnimActivityLauncher) : ICalendarAnimActivity {

    private val readViewModel: ReadViewModel by delegate.viewModels()

    private val mFocusCardViewModel: FocusCardViewViewModel by delegate.viewModels()

    override fun requestEasterEggData(activityId: Int, calendarType: Int) {
        readViewModel.requestEasterEggContent(CalendarEasterEggRequest(activityId = activityId, calendarType = calendarType)).observe(delegate) { response ->
            response?.response?.let {
                delegate.openEasterEggSuccess()
                calendarAnimActivityLauncher.openEasterEggDialog(it.data)
            } ?: response?.errorResponse?.let {
                delegate.openEasterEggFailed()
                when (it.errorType) {
                    ErrorType.EASTER_EGG_REPEAT.code -> {
                        calendarAnimActivityLauncher.openBadEasterEggDialog(CalendarBadEasterEggDialog.BadType.REPEAT)
                    }

                    ErrorType.EASTER_EGG_EMPTY.code -> {
                        calendarAnimActivityLauncher.openBadEasterEggDialog(CalendarBadEasterEggDialog.BadType.EMPTY)
                    }
                }
            }
        }
    }

    override fun requestCalendarTheme() {
    }

    override fun openCalendarWelcomeDialog(calendarSeries: CalendarSeries) {
        when (calendarSeries) {
            CalendarSeries.NORMAL -> {
                CalendarEasterEggTipsDialog(CalendarSeries.NORMAL) {
                    calendarAnimActivityLauncher.onCalendarWelcomeDialogDismissed()
                }.open(delegate.supportFragmentManager)
            }

            CalendarSeries.DRAGON -> {
                CalendarEasterEggTipsDialog(CalendarSeries.DRAGON) {
                    calendarAnimActivityLauncher.onCalendarWelcomeDialogDismissed()
                }.open(delegate.supportFragmentManager)
            }
        }
    }

    override fun openCalendarTimeMachineDialog(calendarTime: CalendarTimeMachineDialog.CalendarTime) {
        CalendarTimeMachineDialog(calendarTime) {
            calendarAnimActivityLauncher.onCalendarTimeMachineDialogDismissed()
        }.open(delegate.supportFragmentManager)
    }

    override fun requestCalendarConfig() {
        readViewModel.requestGuideConfig().observe(delegate) { response ->
            response?.response?.let {
                calendarAnimActivityLauncher.updateCalendarGuideConfigTheme(it.data)
            }
        }
    }

    /**
     * 请求活动配置
     */
    override fun requestCalendarActivityConfig() {
        readViewModel.requestActivityConfig()
    }

    override fun requestCalendarAnimConfig() {
        readViewModel.requestCalenderAnimConfig()
    }

    override fun requestCalendarAnimActivityAllConfig() {
        readViewModel.requestActivityAllConfig().observe(delegate) { response ->
            response?.response?.let {
                calendarAnimActivityLauncher.updateAllActivityConfig(it.data)
            }
        }
    }
}