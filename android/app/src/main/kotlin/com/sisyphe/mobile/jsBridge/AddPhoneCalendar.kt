package com.sisyphe.mobile.jsBridge

import android.Manifest
import android.content.pm.PackageManager
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.js.register.annotation.JsRegister
import com.poseidon.Poseidon
import com.sisyphe.CalendarEntity
import com.sisyphe.framework.dialog.PermissionDescriptionDialog
import com.sisyphe.framework.dialog.PermissionDescriptionDialogHelper
import com.sisyphe.framework.jsBridge.JsBridgeAbsRequest
import com.sisyphe.framework.jsBridge.decodeParamObj
import com.sisyphe.framework.jsBridge.fail
import com.sisyphe.framework.jsBridge.finish
import com.sisyphe.framework.jsBridge.toJsonString
import com.sisyphe.market.home.view.grid.CalendarReminderUtils
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

/**
 * 添加系统日历事件
 */
@JsRegister
class AddPhoneCalendar : JsApi() {

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        CoroutineScope(Dispatchers.IO).launch {
            jsCallParam.decodeParamObj<T, S, CalendarEntity>(webView, true)?.let { calendarEntity ->
                withContext(Dispatchers.Main) {
                    if (webView.context is com.sisyphe.mobile.view.ActivityWebActivity) {
                        joinPhoneCalendarConfig(calendarEntity, webView, jsCallParam)
                    } else {
                        jsCallParam.fail(webView)
                    }
                }
            }
        }
    }

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }

    private fun<T : View, S> joinPhoneCalendarConfig(calendarEntity: CalendarEntity?, webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        val checkSelfPermission = ActivityCompat.checkSelfPermission(webView.context, Manifest.permission.WRITE_CALENDAR)
        val read = ActivityCompat.checkSelfPermission(webView.context, Manifest.permission.READ_CALENDAR)
        if (PackageManager.PERMISSION_GRANTED == checkSelfPermission && PackageManager.PERMISSION_GRANTED == read) {
            dynamicJoinCalendar(calendarEntity, webView, jsCallParam)
        } else {
            webView.context.apply {
                if (this is AppCompatActivity) {
                    PermissionDescriptionDialogHelper.showPermissionDescription(
                        fragmentManager = supportFragmentManager,
                        permissionType = PermissionDescriptionDialog.CALENDAR_TYPE,
                    ) { type ->
                        if (type == 1) {
                            requestPermissions(
                                arrayOf(Manifest.permission.WRITE_CALENDAR, Manifest.permission.READ_CALENDAR),
                                CommonConstant.Permission.PERMISSION_REQUEST_CALENDAR_WRITE
                            )
                        } else {
                            onRequestPermissionsResult(
                                CommonConstant.Permission.PERMISSION_REQUEST_CALENDAR_WRITE,
                                arrayOf(""),
                                IntArray(1).apply {
                                    set(0, -1)
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    private fun<T : View, S> dynamicJoinCalendar(calendarEntity: CalendarEntity?, webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        calendarEntity?.let {
            val remindTimeStamp = it.startTime.toString()
            val remindEndTimeStamp = it.endTime.toString()
            val previousMinutes = calendarEntity.alarmOffset / 60
            if (remindTimeStamp.isNotEmpty()) {
                CoroutineScope(Dispatchers.IO).launch {
                    val mill = remindTimeStamp.toLong() * 1000
                    val endMill = remindEndTimeStamp.toLong() * 1000
                    CalendarReminderUtils.addCalendarForActivityEvent(
                        webView.context,
                        calendarEntity.title,
                        calendarEntity.description,
                        mill, endMill,
                        previousMinutes.toInt()
                    ) { type, calId ->
                        if (type == 0) {
                            /* 加入日历提醒回调 */
                            Poseidon.putString(calendarEntity.id, calId)
                            jsCallParam.finish(webView, JsBridgeAbsRequest(CallBackData("200")).toJsonString())
                        } else {
                            /* 没权限 */
                            jsCallParam.finish(webView, JsBridgeAbsRequest(CallBackData("500")).toJsonString())
                        }
                    }
                }
            }
        }
    }

    @Serializable
    internal data class CallBackData(
        var code: String = ""
    )
}



