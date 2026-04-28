package com.sisyphe.framework.jsBridge

import android.view.View
import com.js.register.annotation.JsRegister
import com.sisyphe.toolkit.jsonInit
import com.sisyphe.toolkit.versionName
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import java.util.UUID

@JsRegister
class GetSystemInfo : JsApi() {

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        val systemInfo = JsBridgeAbsRequest(
            data = SystemInfoData(
                version = webView.context.versionName(splitSymbol = "."),
                uuid = UUID.randomUUID().toString()
            )
        )
        jsCallParam.mCallback.callback(webView, jsonInit().encodeToString(systemInfo))
    }

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }
}

@Serializable
internal data class SystemInfoData(
    val version: String = "",
    val uuid: String = ""
)
