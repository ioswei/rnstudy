package com.sisyphe.mobile.jsBridge

import android.view.View
import com.js.register.annotation.JsRegister
import com.sisyphe.toolkit.urlDecode
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.SISWebManager
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.json.JSONObject
import java.net.URLDecoder
import java.lang.reflect.Field

@JsRegister
class CanIUse: JsApi() {

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        val jsonObject = JSONObject(jsCallParam.paramStr.urlDecode())
        val schema = jsonObject.getString("schema").replaceFirstChar { it.uppercase() }

        val sisWebManager = SISWebManager.getInstance()
        val field: Field = SISWebManager::class.java.getDeclaredField("mJsApis")
        field.isAccessible = true
        val mJsApis = field.get(sisWebManager) as Map<String, Class<out JsApi>>
        println(mJsApis)
        val canIUse = mJsApis.containsKey(schema)

        jsCallParam.mCallback.callback(webView, Json.encodeToString(mapOf("data" to canIUse)))
    }
}