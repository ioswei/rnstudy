package com.sisyphe.framework.jsBridge

import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.poseidon.Poseidon
import com.sisyphe.CalendarReminderUtils
import com.sisyphe.toolkit.urlDecode
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam
import org.json.JSONObject

/**
 * 移除系统日历事件
 */
class RemovePhoneCalendar : JsApi() {
    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        val params = jsCallParam.paramStr
        if (params.isNotEmpty()) {
            val jsonObject = JSONObject(params.urlDecode())
            val id = jsonObject.getString("id")
            val key = Poseidon.getString(id)
            if (webView.context is AppCompatActivity) {
                CalendarReminderUtils.deleteCalendarEvent(webView.context, key)
            }
        }
    }

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }
}