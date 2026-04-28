package com.sisyphe.framework.jsBridge

import android.view.View
import com.js.register.annotation.JsRegister
import com.sisyphe.framework.event.HeavyGroupWantedStatusToggleEvent
import com.sisyphe.framework.event.WantedStatusToggleEntity
import com.sisyphe.toolkit.jsonInit
import com.sisyphe.toolkit.urlDecode
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam
import org.greenrobot.eventbus.EventBus
import org.json.JSONObject

/**
 * 聚合页点击想要
 */
@JsRegister
class OnSaleCalendarWanted : JsApi() {
    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        val params = jsCallParam.paramStr
        if (params.isNotEmpty()) {
            val decodeContent = JSONObject(params.urlDecode())
            val wantedStatusToggleEntity = jsonInit().decodeFromString<WantedStatusToggleEntity>(decodeContent.toString())
            EventBus.getDefault().post(HeavyGroupWantedStatusToggleEvent(wantedStatusToggleEntity))
        }

    }

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }
}