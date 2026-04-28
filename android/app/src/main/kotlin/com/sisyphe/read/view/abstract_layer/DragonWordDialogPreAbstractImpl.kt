package com.sisyphe.read.view.abstract_layer

import android.content.Context
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.gaea.viewModel.ReadViewModel
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.event.CalendarLightEvent
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.gaea.pojo.request.DragonWordExplainRequest
import com.sisyphe.gaea.pojo.response.DragonWordExplainResponse
import com.sisyphe.read.activities.dialog.BufferingDialog
import com.sisyphe.read.activities.dialog.CalendarDragonWordDialog
import dagger.hilt.android.internal.managers.ViewComponentManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import java.text.SimpleDateFormat
import java.util.Locale

class DragonWordDialogPreAbstractImpl(private val context: Context) : IDragonWordDialogPreAbstract, CoroutineScope by MainScope() {

    override val appCompatActivity: AppCompatActivity by lazy {
        try {
            when (context) {
                is AppCompatActivity -> {
                    context
                }

                is ViewComponentManager.FragmentContextWrapper -> {
                    context.baseContext as AppCompatActivity
                }

                is androidx.appcompat.view.ContextThemeWrapper -> {
                    context.baseContext as AppCompatActivity
                }

                is android.view.ContextThemeWrapper -> {
                    context.baseContext as AppCompatActivity
                }

                else -> {
                    context as AppCompatActivity
                }
            }
        } catch (exception: ClassCastException) {
            throw ClassCastException("context could not cast to AppCompatActivity")
        }
    }

    private val readViewModel: ReadViewModel by appCompatActivity.viewModels()

    private val dateSdfForRequest by lazy { SimpleDateFormat("yyyy-MM-dd", Locale.CHINA) }

    override fun requestCalendarDragonWordExplain(isUnlocked: Boolean, axis: IntArray, calendarDate: String) {
        if (isUnlocked) {
            readViewModel.requestDragonWordExplainUnlocked(DragonWordExplainRequest(calendarDate = calendarDate)).observe(appCompatActivity) { response ->
                BufferingDialog.close()
                response?.response?.let {
                    CalendarDragonWordDialog(sceneType = CalendarDragonWordDialog.SceneType.CALENDAR_MAIN, axis = axis, calendarDate = calendarDate, isLitUp = true, dragonWordExplainEntity = it.data)
                        .open(appCompatActivity.supportFragmentManager)
                } ?: response?.errorResponse?.let {
                    if (ErrorType.LOGIN_EXPIRE.code == it.errorType) {
                        LoginJumpUtils.oneKeyLogin(context)
                    }
                }
            }
        } else {
            readViewModel.requestDragonWordExplainNoLitUp(DragonWordExplainRequest(calendarDate = calendarDate)).observe(appCompatActivity) { response ->
                BufferingDialog.close()
                response?.response?.let {
                    CalendarDragonWordDialog(sceneType = CalendarDragonWordDialog.SceneType.CALENDAR_MAIN, axis = axis, calendarDate = calendarDate, isLitUp = false, dragonWordExplainEntity = it.data)
                        .open(appCompatActivity.supportFragmentManager)
                }
            }
        }
    }

    override fun unlockDragonWordAchievement(axis: IntArray, calendarDate: Long) {
        readViewModel.unlockDragonWordAchievement().observe(appCompatActivity) { response ->
            BufferingDialog.close()
            response?.response?.let {
                EventBus.getDefault().post(CalendarLightEvent(data = calendarDate, isLight = true))
                val calendarDateStr = dateSdfForRequest.format(calendarDate)
                openDragonWordDialog(axis = axis, calendarDateStr, dragonWordExplainEntity = it.data)
            } ?: response?.errorResponse?.let {
                if (ErrorType.LOGIN_EXPIRE.code == it.errorType) {
                    LoginJumpUtils.oneKeyLogin(context)
                }
            }
        }
    }

    private fun openDragonWordDialog(axis: IntArray, calendarDate: String, dragonWordExplainEntity: DragonWordExplainResponse.DragonWordExplainEntity) {
        BufferingDialog.close()
        CalendarDragonWordDialog(
            sceneType = CalendarDragonWordDialog.SceneType.CALENDAR_MAIN,
            axis = axis,
            calendarDate = calendarDate,
            isLitUp = true,
            dragonWordExplainEntity = dragonWordExplainEntity
        ).open(appCompatActivity.supportFragmentManager)
    }

    override suspend fun View.calculateAxis(): IntArray {
        return withContext(Dispatchers.IO) {
            val axis = com.sisyphe.toolkit.calculateAxis(this@calculateAxis)
            withContext(Dispatchers.Main) {
                axis
            }
        }
    }

    override fun openDragonWordDialog(axis: IntArray, unlocked: Boolean, calendarDate: Long, isToday: Boolean) {
        BufferingDialog.open(appCompatActivity.supportFragmentManager)
        val calendarDateStr = dateSdfForRequest.format(calendarDate)
        if (isToday) {
            if (unlocked) {
                /* 已点亮，查询龙字登录态解释文案接口 */
                requestCalendarDragonWordExplain(true, axis, calendarDateStr)
            } else {
                /* 未点亮 */
                if (LoginJumpUtils.isLoginJump(context, false)) {
                    /* 已登录，则点亮龙字 */
                    unlockDragonWordAchievement(axis, calendarDate)
                } else {
                    /* 未登录，查询非登录态龙字解释文案接口 */
                    requestCalendarDragonWordExplain(false, axis, calendarDateStr)
                }
            }
        } else {
            requestCalendarDragonWordExplain(unlocked, axis, calendarDateStr)
        }
    }
}